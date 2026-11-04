package app.util;

import app.model.User;

public class Session {

    private static User currentUser;

    private Session() {
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static User requireUser() {
        if (currentUser == null) {
            throw new IllegalStateException("No user is signed in.");
        }
        return currentUser;
    }

    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    public static void clear() {
        currentUser = null;
    }
}
