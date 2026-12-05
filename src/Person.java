/**
 * Member 1 - Radaza
 * Abstract base class for people represented in DormTrack.
 */
public abstract class Person {
    private String name;
    private String contactNumber;

    protected Person(String name, String contactNumber) {
        setName(name);
        setContactNumber(contactNumber);
    }

    public String getName() { return name; }
    public String getContactNumber() { return contactNumber; }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty() || name.contains("|"))
            throw new IllegalArgumentException("Name cannot be empty or contain '|'.");
        this.name = name.trim();
    }

    public void setContactNumber(String contactNumber) {
        if (contactNumber == null || contactNumber.trim().isEmpty() || contactNumber.contains("|"))
            throw new IllegalArgumentException("Contact number cannot be empty or contain '|'.");
        this.contactNumber = contactNumber.trim();
    }

    public abstract String getRole();
    public abstract String getDisplayInfo();

    @Override
    public String toString() { return getDisplayInfo(); }
}
