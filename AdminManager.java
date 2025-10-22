import java.util.ArrayList;

public class AdminManager {
    private ArrayList<LabAdmin> admins;
    
    public AdminManager() {
        this.admins = CSVManager.loadAdmins();
    }
    
    // Register new admin
    public String registerAdmin(String name, String email, String password, 
                               String place, String instituteName) {
        try {
            // Validate inputs
            if (!validateEmail(email)) {
                return "ERROR:Invalid email format";
            }
            
            if (instituteName == null || instituteName.trim().isEmpty()) {
                return "ERROR:Institute name is required";
            }
            
            // Check if email already exists
            if (isAdminExists(email)) {
                return "ERROR:Email already registered";
            }
            
            // Create new admin
            LabAdmin newAdmin = new LabAdmin(name, email, password, place, instituteName);
            admins.add(newAdmin);
            
            // Save to CSV
            if (CSVManager.saveAdmin(newAdmin)) {
                return "SUCCESS:" + newAdmin.getAdminId();
            } else {
                return "ERROR:Failed to save admin";
            }
        } catch (Exception e) {
            return "ERROR:" + e.getMessage();
        }
    }
    
    // Login admin
    public LabAdmin loginAdmin(String email, String password) {
        for (LabAdmin admin : admins) {
            if (admin.getEmail().equalsIgnoreCase(email) && 
                admin.getPassword().equals(password)) {
                return admin;
            }
        }
        return null;
    }
    
    // Check if admin exists
    public boolean isAdminExists(String email) {
        for (LabAdmin admin : admins) {
            if (admin.getEmail().equalsIgnoreCase(email)) {
                return true;
            }
        }
        return false;
    }
    
    // Get admin by ID
    public LabAdmin getAdminById(String adminId) {
        for (LabAdmin admin : admins) {
            if (admin.getAdminId().equals(adminId)) {
                return admin;
            }
        }
        return null;
    }
    
    // Get all admins
    public ArrayList<LabAdmin> getAllAdmins() {
        return new ArrayList<>(admins);
    }
    
    // Validation methods
    private boolean validateEmail(String email) {
        return email != null && email.matches("^[A-Za-z0-9+_.-]+@(.+)$");
    }
}