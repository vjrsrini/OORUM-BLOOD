import java.util.ArrayList;
import java.util.stream.Collectors;

public class DonorManager {
    private ArrayList<Donor> donors;
    
    public DonorManager() {
        CSVManager.initializeFiles();
        this.donors = CSVManager.loadDonors();
    }
    
    // Register new donor
    public String registerDonor(String name, String email, String password, String place, 
                                int age, String bloodGroup, String phone) {
        try {
            // Validate inputs
            if (!validateEmail(email)) {
                return "ERROR:Invalid email format";
            }
            
            if (!validateAge(age)) {
                return "ERROR:Age must be between 18 and 65";
            }
            
            if (!validateBloodGroup(bloodGroup)) {
                return "ERROR:Invalid blood group";
            }
            
            // Check if email already exists
            if (isDonorExists(email)) {
                return "ERROR:Email already registered";
            }
            
            // Create new donor
            Donor newDonor = new Donor(name, email, password, place, age, bloodGroup, phone);
            donors.add(newDonor);
            
            // Save to CSV
            if (CSVManager.saveDonor(newDonor)) {
                return "SUCCESS:" + newDonor.getDonorId();
            } else {
                return "ERROR:Failed to save donor";
            }
        } catch (Exception e) {
            return "ERROR:" + e.getMessage();
        }
    }
    
    // Login donor
    public Donor loginDonor(String email, String password) {
        for (Donor donor : donors) {
            if (donor.getEmail().equalsIgnoreCase(email) && 
                donor.getPassword().equals(password)) {
                return donor;
            }
        }
        return null;
    }
    
    // Check if donor exists
    public boolean isDonorExists(String email) {
        for (Donor donor : donors) {
            if (donor.getEmail().equalsIgnoreCase(email)) {
                return true;
            }
        }
        return false;
    }
    
    // Get donor by ID
    public Donor getDonorById(String donorId) {
        for (Donor donor : donors) {
            if (donor.getDonorId().equals(donorId)) {
                return donor;
            }
        }
        return null;
    }
    
    // Search donors by blood group
    public ArrayList<Donor> searchByBloodGroup(String bloodGroup) {
        ArrayList<Donor> result = new ArrayList<>();
        for (Donor donor : donors) {
            if (donor.getBloodGroup().equalsIgnoreCase(bloodGroup)) {
                result.add(donor);
            }
        }
        return result;
    }
    
    // Search donors by location
    public ArrayList<Donor> searchByLocation(String location) {
        ArrayList<Donor> result = new ArrayList<>();
        for (Donor donor : donors) {
            if (donor.getPlace().toLowerCase().contains(location.toLowerCase())) {
                result.add(donor);
            }
        }
        return result;
    }
    
    // Search donors by blood group and location
    public ArrayList<Donor> searchDonors(String bloodGroup, String location) {
        ArrayList<Donor> result = new ArrayList<>();
        for (Donor donor : donors) {
            boolean bloodMatch = bloodGroup.isEmpty() || 
                                donor.getBloodGroup().equalsIgnoreCase(bloodGroup);
            boolean locationMatch = location.isEmpty() || 
                                   donor.getPlace().toLowerCase().contains(location.toLowerCase());
            
            if (bloodMatch && locationMatch) {
                result.add(donor);
            }
        }
        return result;
    }
    
    // Get eligible donors (completed 3 months since last donation)
    public ArrayList<Donor> getEligibleDonors(String bloodGroup, String location) {
        ArrayList<Donor> searchResults = searchDonors(bloodGroup, location);
        ArrayList<Donor> eligible = new ArrayList<>();
        
        for (Donor donor : searchResults) {
            if (donor.isEligibleToDonate()) {
                eligible.add(donor);
            }
        }
        return eligible;
    }
    
    // Record a donation for donor
    public boolean recordDonation(String donorId) {
        Donor donor = getDonorById(donorId);
        if (donor != null && donor.isEligibleToDonate()) {
            donor.recordDonation();
            CSVManager.updateDonors(donors);
            return true;
        }
        return false;
    }
    
    // Update donor information
    public boolean updateDonor(Donor updatedDonor) {
        for (int i = 0; i < donors.size(); i++) {
            if (donors.get(i).getDonorId().equals(updatedDonor.getDonorId())) {
                donors.set(i, updatedDonor);
                CSVManager.updateDonors(donors);
                return true;
            }
        }
        return false;
    }
    
    // Get all donors
    public ArrayList<Donor> getAllDonors() {
        return new ArrayList<>(donors);
    }
    
    // Validation methods
    private boolean validateEmail(String email) {
        return email != null && email.matches("^[A-Za-z0-9+_.-]+@(.+)$");
    }
    
    private boolean validateAge(int age) {
        return age >= 18 && age <= 65;
    }
    
    private boolean validateBloodGroup(String bloodGroup) {
        String[] validGroups = {"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};
        for (String group : validGroups) {
            if (group.equalsIgnoreCase(bloodGroup)) {
                return true;
            }
        }
        return false;
    }
    
    // Export donors to CSV (custom export)
    public String exportDonorsCSV(ArrayList<Donor> donorsList) {
        StringBuilder csv = new StringBuilder();
        csv.append("Donor ID,Name,Email,Place,Age,Blood Group,Phone,Total Donations\n");
        
        for (Donor donor : donorsList) {
            csv.append(String.format("%s,%s,%s,%s,%d,%s,%s,%d\n",
                donor.getDonorId(), donor.getName(), donor.getEmail(),
                donor.getPlace(), donor.getAge(), donor.getBloodGroup(),
                donor.getPhone(), donor.getTotalDonations()));
        }
        return csv.toString();
    }
}