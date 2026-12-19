package com.example.kursinis_app.api;

import com.example.kursinis_app.model.CompanyResponse;
import com.example.kursinis_app.model.LoginRequest;
import com.example.kursinis_app.model.MessageRequest;
import com.example.kursinis_app.model.MessageResponse;
import com.example.kursinis_app.model.PasswordChangeRequest;
import com.example.kursinis_app.model.PetRequest;
import com.example.kursinis_app.model.PetResponse;
import com.example.kursinis_app.model.ProfileUpdateRequest;
import com.example.kursinis_app.model.RegisterRequest;
import com.example.kursinis_app.model.ReservationRequest;
import com.example.kursinis_app.model.ReservationResponse;
import com.example.kursinis_app.model.ReviewRequest;
import com.example.kursinis_app.model.ReviewResponse;
import com.example.kursinis_app.model.ServiceReportRequest;
import com.example.kursinis_app.model.ServiceReportResponse;
import com.example.kursinis_app.model.ServiceResponse;
import com.example.kursinis_app.model.TimeSlotResponse;
import com.example.kursinis_app.model.UserResponse;

import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface ApiService {

    @POST("auth/login")
    Call<ResponseBody> login(@Body LoginRequest request);

    @POST("auth/register")
    Call<ResponseBody> register(@Body RegisterRequest request);

    @GET("users/me")
    Call<UserResponse> getCurrentUser();

    @PUT("users/me")
    Call<UserResponse> updateProfile(@Body ProfileUpdateRequest request);

    @PUT("users/me/password")
    Call<ResponseBody> changePassword(@Body PasswordChangeRequest request);

    @GET("pets/me")
    Call<List<PetResponse>> getMyPets();

    @POST("pets")
    Call<ResponseBody> createPet(@Body PetRequest request);

    @PUT("pets/{id}")
    Call<ResponseBody> updatePet(@Path("id") int id, @Body PetRequest request);

    @DELETE("pets/{id}")
    Call<ResponseBody> deletePet(@Path("id") int id);

    @GET("companies")
    Call<List<CompanyResponse>> getCompanies();

    @GET("services")
    Call<List<ServiceResponse>> getServices();

    @GET("time-slots/service/{serviceId}")
    Call<List<TimeSlotResponse>> getTimeSlots(@Path("serviceId") int serviceId);

    @POST("reservations")
    Call<ResponseBody> createReservation(@Body ReservationRequest request);

    @GET("reservations/me")
    Call<List<ReservationResponse>> getMyReservations();

    @GET("reservations/assigned")
    Call<List<ReservationResponse>> getAssignedReservations();

    @GET("reservations/{id}")
    Call<ReservationResponse> getReservation(@Path("id") int id);

    @PUT("reservations/{id}/cancel")
    Call<ResponseBody> cancelReservation(@Path("id") int id);

    @PUT("reservations/{id}/start")
    Call<ResponseBody> startReservation(@Path("id") int id);

    @PUT("reservations/{id}/complete")
    Call<ResponseBody> completeReservation(@Path("id") int id);

    @GET("reviews/me")
    Call<List<ReviewResponse>> getMyReviews();

    @POST("reviews")
    Call<ResponseBody> createReview(@Body ReviewRequest request);

    @PUT("reviews/{id}")
    Call<ResponseBody> updateReview(@Path("id") int id, @Body ReviewRequest request);

    @GET("messages/me")
    Call<List<MessageResponse>> getMyMessages();

    @GET("messages/reservation/{reservationId}")
    Call<List<MessageResponse>> getReservationMessages(@Path("reservationId") int reservationId);

    @POST("messages")
    Call<ResponseBody> sendMessage(@Body MessageRequest request);

    @PUT("messages/{id}/read")
    Call<ResponseBody> markMessageRead(@Path("id") int id);

    @GET("reports/reservation/{reservationId}")
    Call<ServiceReportResponse> getReportByReservation(@Path("reservationId") int reservationId);

    @POST("reports")
    Call<ResponseBody> createReport(@Body ServiceReportRequest request);

    @PUT("reports/{id}")
    Call<ResponseBody> updateReport(@Path("id") int id, @Body ServiceReportRequest request);
}
