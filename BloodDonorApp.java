import java.util.ArrayList;
import java.util.Scanner;

/**
 * OORUM BLOOD - Blood Donor Registry System
 * Main Application Controller
 * 
 * This class coordinates all the managers and provides the main application logic.
 * It can be used as a backend API or command-line interface.
 */
public class BloodDonorApp {
    private DonorManager donorManager;
    private AdminManager adminManager;
    private DonationManager donationManager;
    private StockManager stockManager;
    
    public BloodDonorApp() {
        // Initialize all managers
        this.donorManager = new DonorManager();
        this.adminManager = new AdminManager();
        this.donationManager = new DonationManager();
        this.stockManager = new StockManager();
    }
    
    // Donor Operations

    
    public String registerDonor(String name, String email, String password, String place,
                               int age, String bloodGroup, String phone) {
        return donorManager.registerDonor(name, email, password, place, age, bloodGroup, phone);
    }
    
    public Donor loginDonor(String email, String password) {
        return donorManager.loginDonor(email, password);
    }
    
    public ArrayList<DonationRecord> getDonorHistory(String donorId) {
        return donationManager.getDonationsByDonor(donorId);
    }
    
    public boolean isDonorEligible(String donorId) {
        Donor donor = donorManager.getDonorById(donorId);
        return donor != null && donor.isEligibleToDonate();
    }
    
    // Admin Operations
    
    public String registerAdmin(String name, String email, String password, 
                               String place, String instituteName) {
        return adminManager.registerAdmin(name, email, password, place, instituteName);
    }
    
    public LabAdmin loginAdmin(String email, String password) {
        return adminManager.loginAdmin(email, password);
    }
    
    // Donation Operations
    
    public boolean recordDonation(String donorId, String adminName, String location, int units) {
        Donor donor = donorManager.getDonorById(donorId);
        
        if (donor == null) {
            System.err.println("Donor not found");
            return false;
        }
        
        if (!donor.isEligibleToDonate()) {
            System.err.println("Donor is not eligible to donate (must wait 90 days)");
            return false;
        }
        
        // Record donation
        boolean donationRecorded = donationManager.addDonation(
            donorId, donor.getName(), donor.getBloodGroup(), 
            location, adminName, units
        );
        
        if (donationRecorded) {
            // Update donor's last donation date
            donorManager.recordDonation(donorId);
            
            // Update blood stock
            String area = donor.getPlace();
            stockManager.addStock(donor.getBloodGroup(), area, units);
            
            return true;
        }
        
        return false;
    }
    
    // Search and Filter Operations
    
    public ArrayList<Donor> searchDonors(String bloodGroup, String location) {
        return donorManager.searchDonors(bloodGroup, location);
    }
    
    public ArrayList<Donor> getEligibleDonors(String bloodGroup, String location) {
        return donorManager.getEligibleDonors(bloodGroup, location);
    }
    
    public ArrayList<Donor> getAllDonors() {
        return donorManager.getAllDonors();
    }
    
    public ArrayList<DonationRecord> getAllDonations() {
        return donationManager.getAllDonations();
    }
    // Stock Operations
    
    public boolean addBloodStock(String bloodGroup, String area, int units) {
        return stockManager.addStock(bloodGroup, area, units);
    }
    
    public boolean removeBloodStock(String bloodGroup, String area, int units) {
        return stockManager.removeStock(bloodGroup, area, units);
    }
    
    public ArrayList<BloodStock> getBloodStock() {
        return stockManager.getAllStocks();
    }
    
    public ArrayList<BloodStock> getStockByBloodGroup(String bloodGroup) {
        return stockManager.getStocksByBloodGroup(bloodGroup);
    }
    
    public ArrayList<BloodStock> getStockByArea(String area) {
        return stockManager.getStocksByArea(area);
    }
    
    public ArrayList<BloodStock> getLowStockAlerts(int threshold) {
        return stockManager.getLowStockAlerts(threshold);
    }
    
    // Statistics and Reports
    
    public int getTotalDonors() {
        return donorManager.getAllDonors().size();
    }
    
    public int getTotalAdmins() {
        return adminManager.getAllAdmins().size();
    }
    
    public int getTotalBloodUnits() {
        return stockManager.getTotalUnits();
    }
    
    public int getTotalDonations() {
        return donationManager.getAllDonations().size();
    }
    
    public int getEligibleDonorsCount() {
        ArrayList<Donor> allDonors = donorManager.getAllDonors();
        int count = 0;
        for (Donor donor : allDonors) {
            if (donor.isEligibleToDonate()) {
                count++;
            }
        }
        return count;
    }
    
    // Export Operations
    
    public String exportDonorsToCSV() {
        ArrayList<Donor> donors = donorManager.getAllDonors();
        return donorManager.exportDonorsCSV(donors);
    }
    
    public String exportDonorsToCSV(String bloodGroup, String location) {
        ArrayList<Donor> donors = donorManager.searchDonors(bloodGroup, location);
        return donorManager.exportDonorsCSV(donors);
    }
    
    // Command Line Interface (for testing)
    public static void main(String[] args) {
        BloodDonorApp app = new BloodDonorApp();
        Scanner scanner = new Scanner(System.in);
        
        System.out.println("========================================");
        System.out.println("    OORUM BLOOD - Donor Registry");
        System.out.println("========================================\n");
        
        while (true) {
            System.out.println("\n=== Main Menu ===");
            System.out.println("1. Donor Login");
            System.out.println("2. Donor Registration");
            System.out.println("3. Admin Login");
            System.out.println("4. Admin Registration");
            System.out.println("5. View Statistics");
            System.out.println("6. Exit");
            System.out.print("Choose option: ");
            
            int choice = scanner.nextInt();
            scanner.nextLine(); // Consume newline
            
            switch (choice) {
                case 1:
                    handleDonorLogin(app, scanner);
                    break;
                case 2:
                    handleDonorRegistration(app, scanner);
                    break;
                case 3:
                    handleAdminLogin(app, scanner);
                    break;
                case 4:
                    handleAdminRegistration(app, scanner);
                    break;
                case 5:
                    showStatistics(app);
                    break;
                case 6:
                    System.out.println("Thank you for using OORUM BLOOD!");
                    scanner.close();
                    return;
                default:
                    System.out.println("Invalid option!");
            }
        }
    }
    
    private static void handleDonorLogin(BloodDonorApp app, Scanner scanner) {
        System.out.print("Email: ");
        String email = scanner.nextLine();
        System.out.print("Password: ");
        String password = scanner.nextLine();
        
        Donor donor = app.loginDonor(email, password);
        if (donor != null) {
            System.out.println("\n✓ Login successful!");
            donorMenu(app, donor, scanner);
        } else {
            System.out.println("\n✗ Invalid credentials!");
        }
    }
    
    private static void donorMenu(BloodDonorApp app, Donor donor, Scanner scanner) {
        while (true) {
            System.out.println("\n=== Donor Menu ===");
            System.out.println("Welcome, " + donor.getName() + "!");
            System.out.println("Blood Group: " + donor.getBloodGroup());
            System.out.println("Total Donations: " + donor.getTotalDonations());
            System.out.println("Eligibility: " + (donor.isEligibleToDonate() ? "Eligible" : "Not Eligible (90 days rule)"));
            
            System.out.println("\n1. View Donation History");
            System.out.println("2. Update Profile");
            System.out.println("3. Logout");
            System.out.print("Choose option: ");
            
            int choice = scanner.nextInt();
            scanner.nextLine();
            
            switch (choice) {
                case 1:
                    viewDonationHistory(app, donor);
                    break;
                case 2:
                    System.out.println("Profile update feature coming soon!");
                    break;
                case 3:
                    return;
                default:
                    System.out.println("Invalid option!");
            }
        }
    }
    
    private static void viewDonationHistory(BloodDonorApp app, Donor donor) {
        ArrayList<DonationRecord> history = app.getDonorHistory(donor.getDonorId());
        
        if (history.isEmpty()) {
            System.out.println("\nNo donation history found.");
            return;
        }
        
        System.out.println("\n=== Donation History ===");
        for (DonationRecord record : history) {
            System.out.println("-----------------------------");
            System.out.println("Date: " + record.getFormattedDate());
            System.out.println("Location: " + record.getLocation());
            System.out.println("Units: " + record.getUnitsCollected());
            System.out.println("Collected by: " + record.getAdminName());
        }
    }
    
    private static void handleDonorRegistration(BloodDonorApp app, Scanner scanner) {
        System.out.println("\n=== Donor Registration ===");
        System.out.print("Full Name: ");
        String name = scanner.nextLine();
        System.out.print("Email: ");
        String email = scanner.nextLine();
        System.out.print("Password: ");
        String password = scanner.nextLine();
        System.out.print("Place/City: ");
        String place = scanner.nextLine();
        System.out.print("Age: ");
        int age = scanner.nextInt();
        scanner.nextLine();
        System.out.print("Blood Group (A+, A-, B+, B-, AB+, AB-, O+, O-): ");
        String bloodGroup = scanner.nextLine();
        System.out.print("Phone: ");
        String phone = scanner.nextLine();
        
        String result = app.registerDonor(name, email, password, place, age, bloodGroup, phone);
        
        if (result.startsWith("SUCCESS")) {
            System.out.println("\n✓ Registration successful!");
            System.out.println("Your Donor ID: " + result.split(":")[1]);
        } else {
            System.out.println("\n✗ Registration failed: " + result.split(":")[1]);
        }
    }
    
    private static void handleAdminLogin(BloodDonorApp app, Scanner scanner) {
        System.out.print("Email: ");
        String email = scanner.nextLine();
        System.out.print("Password: ");
        String password = scanner.nextLine();
        
        LabAdmin admin = app.loginAdmin(email, password);
        if (admin != null) {
            System.out.println("\n✓ Login successful!");
            adminMenu(app, admin, scanner);
        } else {
            System.out.println("\n✗ Invalid credentials!");
        }
    }
    
    private static void adminMenu(BloodDonorApp app, LabAdmin admin, Scanner scanner) {
        while (true) {
            System.out.println("\n=== Admin Menu ===");
            System.out.println("Welcome, " + admin.getName() + "!");
            System.out.println("Institute: " + admin.getInstituteName());
            
            System.out.println("\n1. View Blood Stock");
            System.out.println("2. Add Blood Stock");
            System.out.println("3. Search Donors");
            System.out.println("4. Record Donation");
            System.out.println("5. View All Donors");
            System.out.println("6. Low Stock Alerts");
            System.out.println("7. Logout");
            System.out.print("Choose option: ");
            
            int choice = scanner.nextInt();
            scanner.nextLine();
            
            switch (choice) {
                case 1:
                    viewBloodStock(app);
                    break;
                case 2:
                    addBloodStock(app, scanner);
                    break;
                case 3:
                    searchDonors(app, scanner);
                    break;
                case 4:
                    recordDonation(app, admin, scanner);
                    break;
                case 5:
                    viewAllDonors(app);
                    break;
                case 6:
                    viewLowStockAlerts(app);
                    break;
                case 7:
                    return;
                default:
                    System.out.println("Invalid option!");
            }
        }
    }
    
    private static void viewBloodStock(BloodDonorApp app) {
        ArrayList<BloodStock> stocks = app.getBloodStock();
        
        System.out.println("\n=== Blood Stock Inventory ===");
        System.out.printf("%-12s %-15s %-10s%n", "Blood Group", "Area", "Units");
        System.out.println("--------------------------------------------");
        
        for (BloodStock stock : stocks) {
            System.out.printf("%-12s %-15s %-10d%n", 
                stock.getBloodGroup(), stock.getArea(), stock.getUnitsAvailable());
        }
    }
    
    private static void addBloodStock(BloodDonorApp app, Scanner scanner) {
        System.out.print("Blood Group: ");
        String bloodGroup = scanner.nextLine();
        System.out.print("Area: ");
        String area = scanner.nextLine();
        System.out.print("Units to add: ");
        int units = scanner.nextInt();
        scanner.nextLine();
        
        if (app.addBloodStock(bloodGroup, area, units)) {
            System.out.println("✓ Stock added successfully!");
        } else {
            System.out.println("✗ Failed to add stock!");
        }
    }
    
    private static void searchDonors(BloodDonorApp app, Scanner scanner) {
        System.out.print("Blood Group (or press Enter for all): ");
        String bloodGroup = scanner.nextLine();
        System.out.print("Location (or press Enter for all): ");
        String location = scanner.nextLine();
        
        ArrayList<Donor> results = app.searchDonors(bloodGroup, location);
        
        System.out.println("\n=== Search Results ===");
        System.out.printf("%-20s %-8s %-15s %-12s %-10s%n", 
            "Name", "Blood", "Place", "Phone", "Eligible");
        System.out.println("-----------------------------------------------------------------------");
        
        for (Donor donor : results) {
            String eligible = donor.isEligibleToDonate() ? "Yes" : "No";
            System.out.printf("%-20s %-8s %-15s %-12s %-10s%n",
                donor.getName(), donor.getBloodGroup(), donor.getPlace(), 
                donor.getPhone(), eligible);
        }
        
        System.out.println("\nTotal donors found: " + results.size());
    }
    
    private static void recordDonation(BloodDonorApp app, LabAdmin admin, Scanner scanner) {
        System.out.print("Donor ID: ");
        String donorId = scanner.nextLine();
        System.out.print("Collection Location: ");
        String location = scanner.nextLine();
        System.out.print("Units collected: ");
        int units = scanner.nextInt();
        scanner.nextLine();
        
        if (app.recordDonation(donorId, admin.getName(), location, units)) {
            System.out.println("✓ Donation recorded successfully!");
        } else {
            System.out.println("✗ Failed to record donation!");
        }
    }
    
    private static void viewAllDonors(BloodDonorApp app) {
        ArrayList<Donor> donors = app.getAllDonors();
        
        System.out.println("\n=== All Registered Donors ===");
        System.out.printf("%-10s %-20s %-8s %-15s %-10s%n", 
            "ID", "Name", "Blood", "Place", "Donations");
        System.out.println("--------------------------------------------------------------------");
        
        for (Donor donor : donors) {
            System.out.printf("%-10s %-20s %-8s %-15s %-10d%n",
                donor.getDonorId(), donor.getName(), donor.getBloodGroup(), 
                donor.getPlace(), donor.getTotalDonations());
        }
        
        System.out.println("\nTotal donors: " + donors.size());
    }
    
    private static void viewLowStockAlerts(BloodDonorApp app) {
        ArrayList<BloodStock> lowStock = app.getLowStockAlerts(10);
        
        System.out.println("\n=== Low Stock Alerts (< 10 units) ===");
        
        if (lowStock.isEmpty()) {
            System.out.println("No low stock alerts!");
            return;
        }
        
        System.out.printf("%-12s %-15s %-10s%n", "Blood Group", "Area", "Units");
        System.out.println("--------------------------------------------");
        
        for (BloodStock stock : lowStock) {
            System.out.printf("%-12s %-15s %-10d ⚠️%n", 
                stock.getBloodGroup(), stock.getArea(), stock.getUnitsAvailable());
        }
    }
    
    private static void handleAdminRegistration(BloodDonorApp app, Scanner scanner) {
        System.out.println("\n=== Admin Registration ===");
        System.out.print("Full Name: ");
        String name = scanner.nextLine();
        System.out.print("Email: ");
        String email = scanner.nextLine();
        System.out.print("Password: ");
        String password = scanner.nextLine();
        System.out.print("Place/City: ");
        String place = scanner.nextLine();
        System.out.print("Institute Name: ");
        String institute = scanner.nextLine();
        
        String result = app.registerAdmin(name, email, password, place, institute);
        
        if (result.startsWith("SUCCESS")) {
            System.out.println("\n✓ Registration successful!");
            System.out.println("Your Admin ID: " + result.split(":")[1]);
        } else {
            System.out.println("\n✗ Registration failed: " + result.split(":")[1]);
        }
    }
    
    private static void showStatistics(BloodDonorApp app) {
        System.out.println("\n=== OORUM BLOOD Statistics ===");
        System.out.println("Total Donors: " + app.getTotalDonors());
        System.out.println("Eligible Donors: " + app.getEligibleDonorsCount());
        System.out.println("Total Admins: " + app.getTotalAdmins());
        System.out.println("Total Blood Units: " + app.getTotalBloodUnits());
        System.out.println("Total Donations: " + app.getTotalDonations());
        
        ArrayList<BloodStock> lowStock = app.getLowStockAlerts(10);
        System.out.println("Low Stock Alerts: " + lowStock.size());
    }
}