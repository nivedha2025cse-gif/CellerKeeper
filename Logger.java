import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * Handles file-based audit logging for compliance purposes.
 */
public class Logger {
    private String logFilePath;

    public Logger(String logFilePath) {
        this.logFilePath = logFilePath;
    }

    public void log(String message) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(logFilePath, true))) {
            pw.println(message);
        } catch (IOException e) {
            System.out.println("❌ Error writing to log file: " + e.getMessage());
        }
    }
}
