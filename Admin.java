



public class Admin {
    private static final String USERNAME = "admin";
    private static final String PASSWORD = "ghat123";

    private boolean loggedIn = false;

    public boolean login(String user, String pass) {
        loggedIn = USERNAME.equals(user) && PASSWORD.equals(pass);
        return loggedIn;
    }

    public void logout() { loggedIn = false; }
    public boolean isLoggedIn() { return loggedIn; }
    public String getName() { return USERNAME; }
}
