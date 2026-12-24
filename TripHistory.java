import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;


public class TripHistory {
    private static final String FILE = "trips.txt";

    public static void save(Ferry ferry) throws IOException {
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        try (PrintWriter out = new PrintWriter(new FileWriter(FILE, true))) {
            out.println("Trip ended: " + time);
            for (Vehicle v : ferry.getVehicles()) {
                out.println("  - " + v.getType() + " | " + v.getPlate() + " | "
                        + v.getDriver() + " | zone " + v.getZone() + " | " + v.getWeight() + " kg | " + v.getToll() + " Tk");
            }
            out.println("  Balance: " + ferry.getBalanceMessage());
            out.println("  Vehicles: " + ferry.getVehicleCount()
                    + " | Load: " + ferry.getCurrentWeight() + " kg"
                    + " | Total toll: " + ferry.getTotalToll() + " Tk");
            out.println("------------------------------------------");
        }
    }


    
    public static String read() {
        File f = new File(FILE);
        if (!f.exists()) return "No trips saved yet.";
        StringBuilder sb = new StringBuilder();
        try (BufferedReader in = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = in.readLine()) != null) sb.append(line).append("\n");
        } catch (IOException e) {
            return "Could not read history.";
        }
        return sb.toString();
    }
}
