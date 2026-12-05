public class Admin extends Person {
    private final String username;
    private final String password;

    public Admin(String name, String contactNumber, String username, String password) {
        super(name, contactNumber);
        this.username = username;
        this.password = password;
    }

    public boolean authenticate(String username, String password) {
        return this.username.equals(username) && this.password.equals(password);
    }

    @Override public String getRole() { return "Administrator"; }

    @Override public String getDisplayInfo() {
        return getRole() + ": " + getName() + " (" + username + ")";
    }
}