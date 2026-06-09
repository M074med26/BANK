public abstract class User {
    private String userID;
    private String userName;
    private String password;
    private String name;
    private String email;
    private String role;
    private String address;

    public User(String userID, String userName, String password, String name,
                String email, String role, String address) {
        this.userID = userID;
        this.userName = userName;
        this.name = name;
        this.role = role;
        this.email = email;
        this.address = address;

        setPassword(password);
    }


    public abstract boolean login(String username, String password);

    void logout() {
        System.out.println(userName + " logged out.");
    }

    public void updateProfile(String newName, String newEmail) {
        this.name = newName;
        this.email = newEmail;
        System.out.println("Profile updated successfully for " + this.userName);
    }

    // =========== GETTERS AND SETTERS ===========

    public String getUserID() { return userID; }
    public void setUserID(String userID) { this.userID = userID; }

    public String getuserName() { return userName; }
    public void setuserName(String userName) { this.userName = userName; }

    public String getPassword() { return password; }
    public void setPassword(String password) {
        if (password != null && password.length() >= 6) {
            this.password = password;
        } else {
            System.out.println("Error: Password must be at least 6 characters.");
        }
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }


    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
}
