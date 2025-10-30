import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Logger {
	public static final String LOG_FILE = "messages.txt";
	public static final Object lock = new Object();

	public static void logMessage(String clientName, String msg) {
		File file = new File(LOG_FILE);
		String timeStamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
		String entry = String.format("[%s] %s: %s", timeStamp, clientName, msg);
		synchronized (lock) {
			try (FileWriter fw = new FileWriter(file, true);
					PrintWriter out = new PrintWriter(fw)) {
				out.println(entry);
			} catch (IOException e) {}
		}

	}
}
