import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class CSVManager {
    private static final String DONORS_FILE = "donors.csv";
    private static final String ADMINS_FILE = "admins.csv";
    private static final String DONATIONS_FILE = "donations.csv";
    private static final String STOCK_FILE = "blood_stock.csv";
    
    // Initialize CSV files with headers if they don't exist
    public static void initializeFiles() {
        try {
            // Donors file
            File donorsFile = new File(DONORS_FILE);
            if (!donorsFile.exists()) {
                FileWriter fw = new FileWriter(DONORS_FILE);
                fw.write("DonorID,Name,Email,Password,Place,Age,BloodGroup,Phone,LastDonation,TotalDonations\n");
                fw.close();
            }
            
            // Admins file
            File adminsFile = new File(ADMINS_FILE);
            if (!adminsFile.exists()) {
                FileWriter fw = new FileWriter(ADMINS_FILE);
                fw.write("AdminID,Name,Email,Password,Place,InstituteName\n");
                fw.close();
            }
            
            // Donations file
            File donationsFile = new File(DONATIONS_FILE);
            if (!donationsFile.exists()) {
                FileWriter fw = new FileWriter(DONATIONS_FILE);
                fw.write("RecordID,DonorID,DonorName,BloodGroup,DonationDate,Location,AdminName,UnitsCollected\n");
                fw.close();
            }
            
            // Stock file
            File stockFile = new File(STOCK_FILE);
            if (!stockFile.exists()) {
                FileWriter fw = new FileWriter(STOCK_FILE);
                fw.write("StockID,BloodGroup,Area,UnitsAvailable,LastUpdated\n");
                fw.close();
            }
        } catch (IOException e) {
            System.err.println("Error initializing CSV files: " + e.getMessage());
        }
    }
    
    // Save donor to CSV
    public static boolean saveDonor(Donor donor) {
        try (FileWriter fw = new FileWriter(DONORS_FILE, true)) {
            fw.write(donor.toCSV() + "\n");
            return true;
        } catch (IOException e) {
            System.err.println("Error saving donor: " + e.getMessage());
            return false;
        }
    }
    
    // Load all donors
    public static ArrayList<Donor> loadDonors() {
        ArrayList<Donor> donors = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(DONORS_FILE))) {
            String line = br.readLine(); // Skip header
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",", -1);
                if (data.length >= 10) {
                    Donor donor = new Donor(
                        data[0], data[1], data[2], data[3], data[4],
                        Integer.parseInt(data[5]), data[6], data[7], data[8],
                        Integer.parseInt(data[9])
                    );
                    donors.add(donor);
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading donors: " + e.getMessage());
        }
        return donors;
    }
    
    // Update all donors to CSV
    public static void updateDonors(ArrayList<Donor> donors) {
        try (FileWriter fw = new FileWriter(DONORS_FILE)) {
            fw.write("DonorID,Name,Email,Password,Place,Age,BloodGroup,Phone,LastDonation,TotalDonations\n");
            for (Donor donor : donors) {
                fw.write(donor.toCSV() + "\n");
            }
        } catch (IOException e) {
            System.err.println("Error updating donors: " + e.getMessage());
        }
    }
    
    // Save admin to CSV
    public static boolean saveAdmin(LabAdmin admin) {
        try (FileWriter fw = new FileWriter(ADMINS_FILE, true)) {
            fw.write(admin.toCSV() + "\n");
            return true;
        } catch (IOException e) {
            System.err.println("Error saving admin: " + e.getMessage());
            return false;
        }
    }
    
    // Load all admins
    public static ArrayList<LabAdmin> loadAdmins() {
        ArrayList<LabAdmin> admins = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(ADMINS_FILE))) {
            String line = br.readLine(); // Skip header
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",", -1);
                if (data.length >= 6) {
                    LabAdmin admin = new LabAdmin(data[0], data[1], data[2], data[3], data[4], data[5]);
                    admins.add(admin);
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading admins: " + e.getMessage());
        }
        return admins;
    }
    
    // Save donation record
    public static boolean saveDonation(DonationRecord record) {
        try (FileWriter fw = new FileWriter(DONATIONS_FILE, true)) {
            fw.write(record.toCSV() + "\n");
            return true;
        } catch (IOException e) {
            System.err.println("Error saving donation: " + e.getMessage());
            return false;
        }
    }
    
    // Load all donations
    public static ArrayList<DonationRecord> loadDonations() {
        ArrayList<DonationRecord> donations = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(DONATIONS_FILE))) {
            String line = br.readLine(); // Skip header
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",", -1);
                if (data.length >= 8) {
                    DonationRecord record = new DonationRecord(
                        data[0], data[1], data[2], data[3], data[4], data[5], data[6],
                        Integer.parseInt(data[7])
                    );
                    donations.add(record);
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading donations: " + e.getMessage());
        }
        return donations;
    }
    
    // Save blood stock
    public static boolean saveStock(BloodStock stock) {
        try (FileWriter fw = new FileWriter(STOCK_FILE, true)) {
            fw.write(stock.toCSV() + "\n");
            return true;
        } catch (IOException e) {
            System.err.println("Error saving stock: " + e.getMessage());
            return false;
        }
    }
    
    // Load all stock
    public static ArrayList<BloodStock> loadStock() {
        ArrayList<BloodStock> stocks = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(STOCK_FILE))) {
            String line = br.readLine(); // Skip header
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",", -1);
                if (data.length >= 5) {
                    BloodStock stock = new BloodStock(
                        data[0], data[1], data[2], 
                        Integer.parseInt(data[3]), data[4]
                    );
                    stocks.add(stock);
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading stock: " + e.getMessage());
        }
        return stocks;
    }
    
    // Update all stock to CSV
    public static void updateStock(ArrayList<BloodStock> stocks) {
        try (FileWriter fw = new FileWriter(STOCK_FILE)) {
            fw.write("StockID,BloodGroup,Area,UnitsAvailable,LastUpdated\n");
            for (BloodStock stock : stocks) {
                fw.write(stock.toCSV() + "\n");
            }
        } catch (IOException e) {
            System.err.println("Error updating stock: " + e.getMessage());
        }
    }
}