public class LabAdmin {
    private String adminId;
    private String name;
    private String email;
    private String password;
    private String place;
    private String instituteName;
    
    // Default Constructor
    public LabAdmin() {
    }
    
    // Constructor for registration
    public LabAdmin(String name, String email, String password, String place, String instituteName) {
        this.adminId = generateAdminId(email);
        this.name = name;
        this.email = email;
        this.password = password;
        this.place = place;
        this.instituteName = instituteName;
    }
    
    // Constructor for loading from CSV
    public LabAdmin(String adminId, String name, String email, String password, String place, String instituteName) {
        this.adminId = adminId;
        this.name = name;
        this.email = email;
        this.password = password;
        this.place = place;
        this.instituteName = instituteName;
    }
    
    // Generate unique admin ID
    private String generateAdminId(String email) {
        return "A" + email.hashCode() + System.currentTimeMillis() % 10000;
    }
    
    // Convert to CSV format
    public String toCSV() {
        return String.format("%s,%s,%s,%s,%s,%s",
            adminId, name, email, password, place, instituteName);
    }
    
    // Getters and Setters
    public String getAdminId() { return adminId; }
    public void setAdminId(String adminId) { this.adminId = adminId; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    
    public String getPlace() { return place; }
    public void setPlace(String place) { this.place = place; }
    
    public String getInstituteName() { return instituteName; }
    public void setInstituteName(String instituteName) { this.instituteName = instituteName; }
    
    @Override
    public String toString() {
        return String.format("LabAdmin[ID=%s, Name=%s, Institute=%s]", 
            adminId, name, instituteName);
    }
}