package com.example.kursinis_app;

import com.example.kursinis_app.api.ApiService;
import com.example.kursinis_app.model.LoginRequest;
import com.example.kursinis_app.model.RegisterRequest;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

import okhttp3.ResponseBody;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * kursinis-api answers both auth endpoints with the bare JWT text while declaring
 * {@code Content-Type: application/json}. These guard that the app hands that text back untouched
 * instead of failing in the JSON converter, and that register sends every field the API expects.
 */
public class AuthEndpointsTest {

    private static final String JWT =
            "test-jwt";

    @Test
    public void loginReturnsRawJwtText() throws Exception {
        StringBuilder request = new StringBuilder();

        Response<ResponseBody> response = callAuth(request,
                api -> api.login(new LoginRequest("user", "pass")).execute());

        assertTrue("login should succeed, got " + response.code(), response.isSuccessful());
        try (ResponseBody body = response.body()) {
            assertEquals(JWT, body.string());
        }
    }

    @Test
    public void registerSendsEveryFieldAndReturnsRawJwtText() throws Exception {
        StringBuilder request = new StringBuilder();

        Response<ResponseBody> response = callAuth(request,
                api -> api.register(new RegisterRequest("user", "Vardas Pavardė", "user@example.com", "pass"))
                        .execute());

        assertTrue("register should succeed, got " + response.code(), response.isSuccessful());
        try (ResponseBody body = response.body()) {
            assertEquals(JWT, body.string());
        }
        String sent = request.toString();
        assertTrue(sent, sent.contains("\"username\":\"user\""));
        assertTrue(sent, sent.contains("\"fullName\":\"Vardas Pavardė\""));
        assertTrue(sent, sent.contains("\"email\":\"user@example.com\""));
        assertTrue(sent, sent.contains("\"password\":\"pass\""));
    }

    private interface AuthCall {
        Response<ResponseBody> execute(ApiService api) throws IOException;
    }

    private static Response<ResponseBody> callAuth(StringBuilder capturedRequest, AuthCall call)
            throws Exception {
        try (ServerSocket server = new ServerSocket(0, 1, InetAddress.getByName("127.0.0.1"))) {
            Thread responder = new Thread(() -> serveOnce(server, capturedRequest));
            responder.start();

            ApiService api = new Retrofit.Builder()
                    .baseUrl("http://127.0.0.1:" + server.getLocalPort() + "/")
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()
                    .create(ApiService.class);

            Response<ResponseBody> response = call.execute(api);
            responder.join(10_000);
            return response;
        }
    }

    private static void serveOnce(ServerSocket server, StringBuilder capturedRequest) {
        try (Socket socket = server.accept()) {
            InputStream in = socket.getInputStream();
            String head = readHead(in);
            int contentLength = contentLength(head);

            byte[] body = new byte[contentLength];
            int read = 0;
            while (read < contentLength) {
                int n = in.read(body, read, contentLength - read);
                if (n < 0) {
                    break;
                }
                read += n;
            }
            capturedRequest.append(head).append(new String(body, 0, read, StandardCharsets.UTF_8));

            byte[] payload = JWT.getBytes(StandardCharsets.UTF_8);
            String responseHead = "HTTP/1.1 200 OK\r\n"
                    + "Content-Type: application/json\r\n"
                    + "Content-Length: " + payload.length + "\r\n"
                    + "Connection: close\r\n\r\n";

            OutputStream out = socket.getOutputStream();
            out.write(responseHead.getBytes(StandardCharsets.UTF_8));
            out.write(payload);
            out.flush();
        } catch (IOException e) {
            throw new IllegalStateException("Test server failed", e);
        }
    }

    private static String readHead(InputStream in) throws IOException {
        byte[] terminator = {'\r', '\n', '\r', '\n'};
        ByteArrayOutputStream head = new ByteArrayOutputStream();
        int matched = 0;
        int b;
        while ((b = in.read()) != -1) {
            head.write(b);
            matched = b == terminator[matched] ? matched + 1 : (b == '\r' ? 1 : 0);
            if (matched == terminator.length) {
                break;
            }
        }
        return head.toString("UTF-8");
    }

    private static int contentLength(String head) {
        for (String line : head.split("\r\n")) {
            if (line.toLowerCase(Locale.ROOT).startsWith("content-length:")) {
                return Integer.parseInt(line.substring("content-length:".length()).trim());
            }
        }
        return 0;
    }
}
