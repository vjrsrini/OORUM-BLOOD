import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class DonationRecord {
    private String recordId;
    private String donorId;
    private String donorName;
    private String bloodGroup;
    private LocalDate donationDate;
    private String location;
    private String adminName;
    private int unitsCollected;
    
    // Constructor for new donation
    public DonationRecord(String donorId, String donorName, String bloodGroup, 
                          String location, String adminName, int unitsCollected) {
        this.recordId = generateRecordId();
        this.donorId = donorId;
        this.donorName = donorName;
        this.bloodGroup = bloodGroup;
        this.donationDate = LocalDate.now();
        this.location = location;
        this.adminName = adminName;
        this.unitsCollected = unitsCollected;
    }
    
    // Constructor for loading from CSV
    public DonationRecord(String recordId, String donorId, String donorName, String bloodGroup,
                          String donationDate, String location, String adminName, int unitsCollected) {
        this.recordId = recordId;
        this.donorId = donorId;
        this.donorName = donorName;
        this.bloodGroup = bloodGroup;
        this.donationDate = LocalDate.parse(donationDate);
        this.location = location;
        this.adminName = adminName;
        this.unitsCollected = unitsCollected;
    }
    
    private String generateRecordId() {
        return "R" + System.currentTimeMillis();
    }
    
    // Convert to CSV format
    public String toCSV() {
        return String.format("%s,%s,%s,%s,%s,%s,%s,%d",
            recordId, donorId, donorName, bloodGroup, 
            donationDate.toString(), location, adminName, unitsCollected);
    }
    
    // Get formatted date for display
    public String getFormattedDate() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMM yyyy");
        return donationDate.format(formatter);
    }
    
    // Getters and Setters
    public String getRecordId() { return recordId; }
    public String getDonorId() { return donorId; }
    public String getDonorName() { return donorName; }
    public String getBloodGroup() { return bloodGroup; }
    public LocalDate getDonationDate() { return donationDate; }
    public String getLocation() { return location; }
    public String getAdminName() { return adminName; }
    public int getUnitsCollected() { return unitsCollected; }
    
    public void setUnitsCollected(int unitsCollected) { this.unitsCollected = unitsCollected; }
}