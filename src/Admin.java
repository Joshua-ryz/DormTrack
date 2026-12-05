/**
 * The dormitory administrator who logs in and operates the system.
 * The default account is defined in the program and is not saved to a file.
 * @author Member 5 (Termoso)
 */
public class Admin extends Person {
    private final String username;
    private final String password;

    public Admin(String name, String contactNumber, String username, String password) {
        super(name, contactNumber);
        this.username = username;
        this.password = password;
    }

    /** @return true when both the username and password match. */
    public boolean authenticate(String username, String password) {
        return this.username.equals(username) && this.password.equals(password);
    }

    @Override public String getRole() { return "Administrator"; }

    @Override public String getDisplayInfo() {
        return getRole() + ": " + getName() + " (" + username + ")";
    }
}