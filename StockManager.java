import java.util.ArrayList;
import java.util.Comparator;

public class StockManager {
    private ArrayList<BloodStock> stocks;
    
    public StockManager() {
        this.stocks = CSVManager.loadStock();
    }
    
    // Add or update stock
    public boolean addStock(String bloodGroup, String area, int units) {
        // Check if stock already exists for this blood group and area
        BloodStock existingStock = getStock(bloodGroup, area);
        
        if (existingStock != null) {
            // Update existing stock
            existingStock.addUnits(units);
            CSVManager.updateStock(stocks);
            return true;
        } else {
            // Create new stock entry
            BloodStock newStock = new BloodStock(bloodGroup, area, units);
            stocks.add(newStock);
            return CSVManager.saveStock(newStock);
        }
    }
    
    // Remove stock units
    public boolean removeStock(String bloodGroup, String area, int units) {
        BloodStock stock = getStock(bloodGroup, area);
        if (stock != null && stock.removeUnits(units)) {
            CSVManager.updateStock(stocks);
            return true;
        }
        return false;
    }
    
    // Get stock for specific blood group and area
    public BloodStock getStock(String bloodGroup, String area) {
        for (BloodStock stock : stocks) {
            if (stock.getBloodGroup().equalsIgnoreCase(bloodGroup) &&
                stock.getArea().equalsIgnoreCase(area)) {
                return stock;
            }
        }
        return null;
    }
    
    // Get all stocks
    public ArrayList<BloodStock> getAllStocks() {
        return new ArrayList<>(stocks);
    }
    
    // Get stocks by blood group
    public ArrayList<BloodStock> getStocksByBloodGroup(String bloodGroup) {
        ArrayList<BloodStock> result = new ArrayList<>();
        for (BloodStock stock : stocks) {
            if (stock.getBloodGroup().equalsIgnoreCase(bloodGroup)) {
                result.add(stock);
            }
        }
        return result;
    }
    
    // Get stocks by area
    public ArrayList<BloodStock> getStocksByArea(String area) {
        ArrayList<BloodStock> result = new ArrayList<>();
        for (BloodStock stock : stocks) {
            if (stock.getArea().equalsIgnoreCase(area)) {
                result.add(stock);
            }
        }
        return result;
    }
    
    // Sort stocks by blood group
    public ArrayList<BloodStock> sortByBloodGroup() {
        ArrayList<BloodStock> sorted = new ArrayList<>(stocks);
        sorted.sort(Comparator.comparing(BloodStock::getBloodGroup));
        return sorted;
    }
    
    // Sort stocks by area
    public ArrayList<BloodStock> sortByArea() {
        ArrayList<BloodStock> sorted = new ArrayList<>(stocks);
        sorted.sort(Comparator.comparing(BloodStock::getArea));
        return sorted;
    }
    
    // Sort stocks by units (ascending)
    public ArrayList<BloodStock> sortByUnitsAsc() {
        ArrayList<BloodStock> sorted = new ArrayList<>(stocks);
        sorted.sort(Comparator.comparing(BloodStock::getUnitsAvailable));
        return sorted;
    }
    
    // Sort stocks by units (descending)
    public ArrayList<BloodStock> sortByUnitsDesc() {
        ArrayList<BloodStock> sorted = new ArrayList<>(stocks);
        sorted.sort((a, b) -> Integer.compare(b.getUnitsAvailable(), a.getUnitsAvailable()));
        return sorted;
    }
    
    // Get low stock alerts (less than threshold)
    public ArrayList<BloodStock> getLowStockAlerts(int threshold) {
        ArrayList<BloodStock> lowStock = new ArrayList<>();
        for (BloodStock stock : stocks) {
            if (stock.getUnitsAvailable() < threshold) {
                lowStock.add(stock);
            }
        }
        return lowStock;
    }
    
    // Get total units across all stocks
    public int getTotalUnits() {
        int total = 0;
        for (BloodStock stock : stocks) {
            total += stock.getUnitsAvailable();
        }
        return total;
    }
    
    // Update stock directly
    public boolean updateStock(BloodStock updatedStock) {
        for (int i = 0; i < stocks.size(); i++) {
            if (stocks.get(i).getStockId().equals(updatedStock.getStockId())) {
                stocks.set(i, updatedStock);
                CSVManager.updateStock(stocks);
                return true;
            }
        }
        return false;
    }
}