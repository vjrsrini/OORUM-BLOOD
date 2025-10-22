# 🩸 OORUM BLOOD - Blood Donor Registry System

A comprehensive Blood Donor Management System with Java backend and HTML/CSS/JavaScript frontend.

## 📋 Project Overview

OORUM BLOOD is a web-based blood donor registry system that connects donors with blood banks and lab administrators. The system maintains donor records, tracks donation history, manages blood inventory, and facilitates emergency blood requests.

## 🎯 Features

### For Donors
- ✅ User registration and login
- 📊 Personal dashboard with donation statistics
- 📜 Complete donation history
- 🎖️ Downloadable donation certificates
- 🔔 Emergency blood request notifications
- ⏰ Eligibility tracking (90-day rule)

### For Lab Admins
- ✅ Admin registration and login
- 📦 Blood stock inventory management
- 👥 Donor directory with search and filters
- 🔍 Advanced donor search (by blood group, location, eligibility)
- 📝 Donation recording and tracking
- ⚠️ Low stock alerts
- 📊 Comprehensive statistics dashboard
- 📤 CSV export functionality

## 🏗️ Project Structure

### Java Backend Classes

1. **Donor.java** - Donor model with eligibility checking
2. **LabAdmin.java** - Lab administrator model
3. **DonationRecord.java** - Individual donation record model
4. **BloodStock.java** - Blood inventory model
5. **CSVManager.java** - File I/O operations for CSV storage
6. **DonorManager.java** - CRUD operations for donors
7. **AdminManager.java** - CRUD operations for admins
8. **DonationManager.java** - Donation history management
9. **StockManager.java** - Blood inventory management
10. **BloodDonorApp.java** - Main application controller

### Frontend
- **HTML/CSS/JavaScript** - Complete web interface
- Responsive design
- Modal dialogs for forms
- Real-time filtering and searching
- Dashboard with statistics

### Data Storage (CSV Files)
- `donors.csv` - Donor records
- `admins.csv` - Lab admin records
- `donations.csv` - Donation history
- `blood_stock.csv` - Blood inventory

## 📦 CSV File Formats

### donors.csv
```csv
DonorID,Name,Email,Password,Place,Age,BloodGroup,Phone,LastDonation,TotalDonations
```

### admins.csv
```csv
AdminID,Name,Email,Password,Place,InstituteName
```

### donations.csv
```csv
RecordID,DonorID,DonorName,BloodGroup,DonationDate,Location,AdminName,UnitsCollected
```

### blood_stock.csv
```csv
StockID,BloodGroup,Area,UnitsAvailable,LastUpdated
```

## 🚀 How to Run

### Backend (Java)

1. **Compile all Java files:**
```bash
javac Donor.java LabAdmin.java DonationRecord.java BloodStock.java CSVManager.java DonorManager.java AdminManager.java DonationManager.java StockManager.java BloodDonorApp.java
```

2. **Run the application:**
```bash
java BloodDonorApp
```

### Frontend (Web Interface)

1. **Open the HTML file** in a web browser:
```bash
# Simply open the HTML file
open index.html
# or
firefox index.html
# or
chrome index.html
```

2. **Use the web interface:**
   - Choose between Donor or Lab Admin
   - Login or Register
   - Access respective dashboards

## 🔐 Test Credentials

### Donor Login
- Email: `rajesh@email.com`
- Password: `pass123`

### Admin Login
- Email: `admin@email.com`
- Password: `admin123`

## 💡 Key Java Concepts Used

### 1. Classes and Objects
- Multiple model classes (Donor, LabAdmin, DonationRecord, BloodStock)
- Object-oriented design with encapsulation

### 2. ArrayList
```java
ArrayList<Donor> donors = new ArrayList<>();
ArrayList<BloodStock> stocks = new ArrayList<>();
```

### 3. Constructor Overloading
```java
// Default constructor
public Donor() { }

// Constructor with basic info
public Donor(String name, String email, ...) { }

// Constructor with all fields
public Donor(String donorId, String name, ...) { }
```

### 4. File I/O
```java
FileWriter fw = new FileWriter("donors.csv", true);
BufferedReader br = new BufferedReader(new FileReader("donors.csv"));
```

### 5. Exception Handling
```java
try {
    // File operations
} catch (IOException e) {
    System.err.println("Error: " + e.getMessage());
}
```

### 6. Search Logic
```java
// Search by blood group and location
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
```

### 7. CSV Operations
```java
// Export to CSV
public String toCSV() {
    return String.format("%s,%s,%s,%s,%s,%d,%s,%s,%s,%d",
        donorId, name, email, password, place, age, bloodGroup, 
        phone, lastDonation, totalDonations);
}
```

## 🎨 Frontend Features

### Responsive Design
- Mobile-friendly interface
- Flexbox and Grid layouts
- Adaptive navigation

### Interactive Elements
- Real-time search and filtering
- Modal dialogs
- Dynamic table updates
- Toast notifications

### User Experience
- Intuitive navigation
- Clear visual hierarchy
- Loading states
- Error handling

## 📊 Business Logic

### Donor Eligibility (90-Day Rule)
Donors must wait 90 days between donations:

```java
public boolean isEligibleToDonate() {
    if (lastDonationDate == null) return true;
    long daysSinceLastDonation = ChronoUnit.DAYS.between(
        lastDonationDate, LocalDate.now()
    );
    return daysSinceLastDonation >= 90;
}
```

### Blood Stock Management
- Track inventory by blood group and area
- Low stock alerts (< 10 units)
- Automatic updates on donation

### Donation Recording
- Validates donor eligibility
- Updates donor history
- Increments blood stock
- Records complete donation details

## 🔄 Data Flow

1. **User Registration** → CSV File → In-Memory ArrayList
2. **User Login** → Validate from ArrayList → Create Session
3. **Donation Request** → Check Eligibility → Record Donation → Update Stock
4. **Search/Filter** → Query ArrayList → Return Results

## 📈 Statistics Tracked

- Total donors registered
- Eligible donors count
- Total blood units available
- Total donations made
- Low stock alerts
- Donations per blood group
- Donations per area

## 🛡️ Validation Rules

### Donor Registration
- Email format validation
- Age: 18-65 years
- Valid blood group: A+, A-, B+, B-, AB+, AB-, O+, O-
- All fields required

### Admin Registration
- Email format validation
- Institute name required
- No duplicate emails

### Donation Recording
- Donor must exist
- Donor must be eligible (90 days rule)
- Valid blood group
- Positive unit count

## 🎯 Future Enhancements

1. **Database Integration** - Replace CSV with MySQL/PostgreSQL
2. **Email Notifications** - Send automatic emails to donors
3. **SMS Alerts** - Mobile notifications for emergencies
4. **QR Code Certificates** - Digital verifiable certificates
5. **Blood Request Portal** - Public interface for requesting blood
6. **Analytics Dashboard** - Advanced reporting and insights
7. **Mobile App** - Native Android/iOS applications
8. **API Development** - RESTful API for third-party integration

## 📝 Module Breakdown

### Module 1: Donor Management
- Registration with validation
- Login authentication
- Profile management
- Eligibility tracking

### Module 2: Search & Match
- Blood group filtering
- Location-based search
- Eligibility filtering
- Advanced search combinations

### Module 3: Data Export
- CSV export of donor lists
- Donation history export
- Stock reports
- Custom filtered exports

## 🤝 Contributing

This is a educational project demonstrating:
- Core Java concepts
- File I/O operations
- Object-oriented programming
- Frontend-backend integration
- Data management

## 📄 License

This project is created for educational purposes as part of a Java learning curriculum.

## 👨‍💻 Author

OORUM BLOOD Blood Donor Registry System

---

**Save Lives, Donate Blood** 🩸

*"Every donation counts. Every donor matters."*