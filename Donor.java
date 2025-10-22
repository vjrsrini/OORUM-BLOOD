import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Donor {
    private String donorId;
    private String name;
    private String email;
    private String password;
    private String place;
    private int age;
    private String bloodGroup;
    private String phone;
    private LocalDate lastDonationDate;
    private int totalDonations;
    
    // Default Constructor
    public Donor() {
        this.totalDonations = 0;
    }
    
    // Constructor with basic info (for registration)
    public Donor(String name, String email, String password, String place, int age, String bloodGroup, String phone) {
        this.donorId = generateDonorId(email);
        this.name = name;
        this.email = email;
        this.password = password;
        this.place = place;
        this.age = age;
        this.bloodGroup = bloodGroup;
        this.phone = phone;
        this.totalDonations = 0;
        this.lastDonationDate = null;
    }
    
    // Constructor with all fields (for loading from CSV)
    public Donor(String donorId, String name, String email, String password, String place, 
                 int age, String bloodGroup, String phone, String lastDonation, int totalDonations) {
        this.donorId = donorId;
        this.name = name;
        this.email = email;
        this.password = password;
        this.place = place;
        this.age = age;
        this.bloodGroup = bloodGroup;
        this.phone = phone;
        this.totalDonations = totalDonations;
        if (lastDonation != null && !lastDonation.isEmpty() && !lastDonation.equals("null")) {
            this.lastDonationDate = LocalDate.parse(lastDonation);
        }
    }
    
    // Generate unique donor ID
    private String generateDonorId(String email) {
        return "D" + email.hashCode() + System.currentTimeMillis() % 10000;
    }
    
    // Check if donor is eligible to donate (3 months gap)
    public boolean isEligibleToDonate() {
        if (lastDonationDate == null) {
            return true;
        }
        long daysSinceLastDonation = ChronoUnit.DAYS.between(lastDonationDate, LocalDate.now());
        return daysSinceLastDonation >= 90; // 3 months = 90 days
    }
    
    // Record a new donation
    public void recordDonation() {
        this.lastDonationDate = LocalDate.now();
        this.totalDonations++;
    }
    
    // Convert to CSV format
    public String toCSV() {
        String lastDonation = (lastDonationDate != null) ? lastDonationDate.toString() : "";
        return String.format("%s,%s,%s,%s,%s,%d,%s,%s,%s,%d",
            donorId, name, email, password, place, age, bloodGroup, phone, lastDonation, totalDonations);
    }
    
    // Getters and Setters
    public String getDonorId() { return donorId; }
    public void setDonorId(String donorId) { this.donorId = donorId; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    
    public String getPlace() { return place; }
    public void setPlace(String place) { this.place = place; }
    
    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }
    
    public String getBloodGroup() { return bloodGroup; }
    public void setBloodGroup(String bloodGroup) { this.bloodGroup = bloodGroup; }
    
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    
    public LocalDate getLastDonationDate() { return lastDonationDate; }
    public void setLastDonationDate(LocalDate lastDonationDate) { this.lastDonationDate = lastDonationDate; }
    
    public int getTotalDonations() { return totalDonations; }
    public void setTotalDonations(int totalDonations) { this.totalDonations = totalDonations; }
    
    @Override
    public String toString() {
        return String.format("Donor[ID=%s, Name=%s, Blood=%s, Place=%s]", 
            donorId, name, bloodGroup, place);
    }
}