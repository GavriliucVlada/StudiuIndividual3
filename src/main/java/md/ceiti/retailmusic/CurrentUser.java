package md.ceiti.retailmusic;

public class CurrentUser {

    public static User user;
    public static int id;

    public static void login(User u, int userId) {
        user = u;
        id = userId;
    }

    public static void logout() {
        user = null;
        id = 0;
    }

    public static int getId() {
        return id;
    }

    public static String getUsername() {
        return user != null ? user.getUsername() : null;
    }
}
