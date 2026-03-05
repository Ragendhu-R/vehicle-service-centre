package vehicleservicecentre.model;

public class Customer {
    private int customerId;
    private String name;
    private String phone;
    private String email;
    private String address;

    // login-related fields (nullable for legacy records)
    private String username;
    private String password;
    private String userType; // "CUSTOMER" or "SERVICE"

    public Customer() {
    }

    /**
     * Constructor for basic customer info (legacy or when login not needed).
     */
    public Customer(int customerId, String name, String phone, String email, String address) {
        this.customerId = customerId;
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.address = address;
    }

    /**
     * Full constructor including login credentials and role.
     */
    public Customer(int customerId, String name, String phone, String email, String address,
                    String username, String password, String userType) {
        this.customerId = customerId;
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.address = address;
        this.username = username;
        this.password = password;
        this.userType = userType;
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getUserType() {
        return userType;
    }

    public void setUserType(String userType) {
        this.userType = userType;
    }

    @Override
    public String toString() {
        // Helpful for comboboxes
        return name + " (" + phone + ")";
    }
}
