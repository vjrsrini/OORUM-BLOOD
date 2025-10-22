import java.util.ArrayList;
import java.util.Comparator;

public class DonationManager {
    private ArrayList<DonationRecord> donations;
    
    public DonationManager() {
        this.donations = CSVManager.loadDonations();
    }
    
    // Add new donation record
    public boolean addDonation(String donorId, String donorName, String bloodGroup,
                              String location, String adminName, int unitsCollected) {
        try {
            DonationRecord record = new DonationRecord(
                donorId, donorName, bloodGroup, location, adminName, unitsCollected
            );
            donations.add(record);
            return CSVManager.saveDonation(record);
        } catch (Exception e) {
            System.err.println("Error adding donation: " + e.getMessage());
            return false;
        }
    }
    
    // Get donations by donor ID
    public ArrayList<DonationRecord> getDonationsByDonor(String donorId) {
        ArrayList<DonationRecord> result = new ArrayList<>();
        for (DonationRecord record : donations) {
            if (record.getDonorId().equals(donorId)) {
                result.add(record);
            }
        }
        // Sort by date (most recent first)
        result.sort((a, b) -> b.getDonationDate().compareTo(a.getDonationDate()));
        return result;
    }
    
    // Get all donations
    public ArrayList<DonationRecord> getAllDonations() {
        return new ArrayList<>(donations);
    }
    
    // Get donations by blood group
    public ArrayList<DonationRecord> getDonationsByBloodGroup(String bloodGroup) {
        ArrayList<DonationRecord> result = new ArrayList<>();
        for (DonationRecord record : donations) {
            if (record.getBloodGroup().equalsIgnoreCase(bloodGroup)) {
                result.add(record);
            }
        }
        return result;
    }
    
    // Get donations by location
    public ArrayList<DonationRecord> getDonationsByLocation(String location) {
        ArrayList<DonationRecord> result = new ArrayList<>();
        for (DonationRecord record : donations) {
            if (record.getLocation().toLowerCase().contains(location.toLowerCase())) {
                result.add(record);
            }
        }
        return result;
    }
    
    // Get recent donations (last N records)
    public ArrayList<DonationRecord> getRecentDonations(int count) {
        ArrayList<DonationRecord> sorted = new ArrayList<>(donations);
        sorted.sort((a, b) -> b.getDonationDate().compareTo(a.getDonationDate()));
        
        int limit = Math.min(count, sorted.size());
        return new ArrayList<>(sorted.subList(0, limit));
    }
    
    // Get total units collected
    public int getTotalUnitsCollected() {
        int total = 0;
        for (DonationRecord record : donations) {
            total += record.getUnitsCollected();
        }
        return total;
    }
    
    // Get units by blood group
    public int getUnitsByBloodGroup(String bloodGroup) {
        int total = 0;
        for (DonationRecord record : donations) {
            if (record.getBloodGroup().equalsIgnoreCase(bloodGroup)) {
                total += record.getUnitsCollected();
            }
        }
        return total;
    }
}