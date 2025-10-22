public class BloodStock {
    private String stockId;
    private String bloodGroup;
    private String area;
    private int unitsAvailable;
    private String lastUpdated;
    
    // Constructor for new stock entry
    public BloodStock(String bloodGroup, String area, int unitsAvailable) {
        this.stockId = generateStockId(bloodGroup, area);
        this.bloodGroup = bloodGroup;
        this.area = area;
        this.unitsAvailable = unitsAvailable;
        this.lastUpdated = java.time.LocalDateTime.now().toString();
    }
    
    // Constructor for loading from CSV
    public BloodStock(String stockId, String bloodGroup, String area, int unitsAvailable, String lastUpdated) {
        this.stockId = stockId;
        this.bloodGroup = bloodGroup;
        this.area = area;
        this.unitsAvailable = unitsAvailable;
        this.lastUpdated = lastUpdated;
    }
    
    private String generateStockId(String bloodGroup, String area) {
        return "S_" + bloodGroup + "_" + area.replaceAll("\\s+", "");
    }
    
    // Add units to stock
    public void addUnits(int units) {
        this.unitsAvailable += units;
        this.lastUpdated = java.time.LocalDateTime.now().toString();
    }
    
    // Remove units from stock
    public boolean removeUnits(int units) {
        if (units <= unitsAvailable) {
            this.unitsAvailable -= units;
            this.lastUpdated = java.time.LocalDateTime.now().toString();
            return true;
        }
        return false;
    }
    
    // Convert to CSV format
    public String toCSV() {
        return String.format("%s,%s,%s,%d,%s",
            stockId, bloodGroup, area, unitsAvailable, lastUpdated);
    }
    
    // Getters and Setters
    public String getStockId() { return stockId; }
    public String getBloodGroup() { return bloodGroup; }
    public String getArea() { return area; }
    public int getUnitsAvailable() { return unitsAvailable; }
    public String getLastUpdated() { return lastUpdated; }
    
    public void setUnitsAvailable(int unitsAvailable) { 
        this.unitsAvailable = unitsAvailable; 
        this.lastUpdated = java.time.LocalDateTime.now().toString();
    }
    
    @Override
    public String toString() {
        return String.format("BloodStock[%s, %s, Area=%s, Units=%d]", 
            stockId, bloodGroup, area, unitsAvailable);
    }
}