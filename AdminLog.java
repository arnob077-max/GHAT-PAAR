import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class AdminLog {
    private static final String FILE = "admin_log.txt";

    public static void write(String admin, String text) {
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        try (PrintWriter out = new PrintWriter(new FileWriter(FILE, true))) {
            out.println(time + " | " + admin + " | " + text);
        } catch (IOException e) {
           
        }
    }

    public static String read() {
        File f = new File(FILE);
        if (!f.exists()) return "No admin actions saved yet.";
        StringBuilder sb = new StringBuilder();
        try (BufferedReader in = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = in.readLine()) != null) sb.append(line).append("\n");
        } catch (IOException e) {
            return "Could not read the admin log.";
        }
        return sb.toString();
    }
}
