import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.*;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * Simple REST wrapper around BloodDonorApp.
 * - GET /api/donors       -> CSV (donors.csv format)
 * - GET /api/stock        -> CSV (blood_stock.csv format)
 * - GET /api/donations    -> CSV (donations.csv format)
 * - POST /api/recordDonation -> form-data: donorId,adminName,location,units  (returns plain text SUCCESS/FAIL)
 *
 * CORS enabled (Access-Control-Allow-Origin: *) so your index.html can fetch from the server.
 */
public class BackendServer {
    private static final int PORT = 8080;
    private final BloodDonorApp app;

    public BackendServer() {
        this.app = new BloodDonorApp();
    }

    public void start() throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
        server.createContext("/api/donors", this::handleDonors);
        server.createContext("/api/stock", this::handleStock);
        server.createContext("/api/donations", this::handleDonations);
        server.createContext("/api/recordDonation", this::handleRecordDonation);
        server.setExecutor(null);
        server.start();
        System.out.println("BackendServer running on http://localhost:" + PORT);
    }

    private void setCors(HttpExchange ex) {
        Headers h = ex.getResponseHeaders();
        h.add("Access-Control-Allow-Origin", "*");
        h.add("Access-Control-Allow-Methods", "GET,POST,OPTIONS");
        h.add("Access-Control-Allow-Headers", "Content-Type");
    }

    private void handleDonors(HttpExchange ex) throws IOException {
        setCors(ex);
        if ("OPTIONS".equalsIgnoreCase(ex.getRequestMethod())) { ex.sendResponseHeaders(204, -1); return; }
        String csv = app.exportDonorsToCSV();
        byte[] bytes = csv.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().add("Content-Type", "text/csv; charset=utf-8");
        ex.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(bytes); }
    }

    private void handleStock(HttpExchange ex) throws IOException {
        setCors(ex);
        if ("OPTIONS".equalsIgnoreCase(ex.getRequestMethod())) { ex.sendResponseHeaders(204, -1); return; }
        StringBuilder sb = new StringBuilder();
        sb.append("StockID,BloodGroup,Area,UnitsAvailable,LastUpdated\n");
        ArrayList<BloodStock> stocks = app.getBloodStock();
        for (BloodStock s : stocks) {
            String id = safe(s::getStockId);
            String bg = safe(s::getBloodGroup);
            String area = safe(s::getArea);
            String units = String.valueOf(s.getUnitsAvailable());
            String last = safe(s::getLastUpdated);
            sb.append(String.join(",", escapeCsv(id), escapeCsv(bg), escapeCsv(area), units, escapeCsv(last)));
            sb.append("\n");
        }
        byte[] bytes = sb.toString().getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().add("Content-Type", "text/csv; charset=utf-8");
        ex.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(bytes); }
    }

    private void handleDonations(HttpExchange ex) throws IOException {
        setCors(ex);
        if ("OPTIONS".equalsIgnoreCase(ex.getRequestMethod())) { ex.sendResponseHeaders(204, -1); return; }
        StringBuilder sb = new StringBuilder();
        sb.append("RecordID,DonorID,DonorName,BloodGroup,DonationDate,Location,AdminName,UnitsCollected\n");
        ArrayList<DonationRecord> records = app.getAllDonations();
        for (DonationRecord r : records) {
            String rid = safe(r::getRecordId);
            String did = safe(r::getDonorId);
            String dname = safe(r::getDonorName);
            String bg = safe(r::getBloodGroup);

            // obtain a string date safely (handles LocalDate or String)
            String date = null;
            try {
                // try formatted string if available
                date = r.getFormattedDate();
            } catch (Throwable ignore) { /* not available */ }
            if (date == null || date.isEmpty()) {
                try {
                    Object dobj = r.getDonationDate(); // may be LocalDate or String
                    date = dobj == null ? "" : dobj.toString();
                } catch (Throwable t) {
                    date = "";
                }
            }

            String loc = safe(r::getLocation);
            String admin = safe(r::getAdminName);
            String units = String.valueOf(r.getUnitsCollected());
            sb.append(String.join(",", escapeCsv(rid), escapeCsv(did), escapeCsv(dname), escapeCsv(bg), escapeCsv(date), escapeCsv(loc), escapeCsv(admin), units));
            sb.append("\n");
        }
        byte[] bytes = sb.toString().getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().add("Content-Type", "text/csv; charset=utf-8");
        ex.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(bytes); }
    }

    private void handleRecordDonation(HttpExchange ex) throws IOException {
        setCors(ex);
        if ("OPTIONS".equalsIgnoreCase(ex.getRequestMethod())) { ex.sendResponseHeaders(204, -1); return; }
        if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) {
            ex.sendResponseHeaders(405, -1);
            return;
        }

        String body = readStream(ex.getRequestBody());
        Map<String,String> form = parseForm(body);

        String donorId = form.get("donorId");
        String adminName = form.get("adminName");
        String location = form.get("location");
        String unitsStr = form.get("units");
        int units = 0;
        try { units = Integer.parseInt(unitsStr == null ? "0" : unitsStr); } catch (Exception ignored) {}

        boolean ok = false;
        if (donorId != null && adminName != null && location != null && units > 0) {
            ok = app.recordDonation(donorId, adminName, location, units);
        }

        String resp = ok ? "SUCCESS" : "FAIL";
        byte[] bytes = resp.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().add("Content-Type", "text/plain; charset=utf-8");
        ex.sendResponseHeaders(ok ? 200 : 400, bytes.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(bytes); }
    }

    private static String readStream(InputStream is) throws IOException {
        try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) sb.append(line);
            return sb.toString();
        }
    }

    private static Map<String,String> parseForm(String raw) throws UnsupportedEncodingException {
        Map<String,String> map = new HashMap<>();
        if (raw == null || raw.isEmpty()) return map;
        String[] pairs = raw.split("&");
        for (String p : pairs) {
            int idx = p.indexOf('=');
            if (idx > 0) {
                String k = URLDecoder.decode(p.substring(0, idx), "UTF-8");
                String v = URLDecoder.decode(p.substring(idx+1), "UTF-8");
                map.put(k, v);
            }
        }
        return map;
    }

    private static String escapeCsv(String s) {
        if (s == null) return "";
        if (s.contains(",") || s.contains("\"") || s.contains("\n")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }

    // safe reflection call wrapper: returns empty string on failure
    private static <T> String safe(SupplierWithException<T> supplier) {
        try {
            T val = supplier.get();
            return val == null ? "" : val.toString();
        } catch (Throwable t) {
            return "";
        }
    }

    @FunctionalInterface
    interface SupplierWithException<T> { T get() throws Exception; }

    public static void main(String[] args) throws IOException {
        new BackendServer().start();
    }
}