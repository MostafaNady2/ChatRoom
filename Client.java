import java.io.*;
import java.net.Socket;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class Client {
	private final String host = "localhost";
	private final int port = 8000;
	private final BlockingQueue<String> messages = new LinkedBlockingQueue<>();
	private volatile boolean nameEntered = false; // new flag

	public void start() {
		try (Socket socket = new Socket(host, port);  // connected
				BufferedReader input = new BufferedReader(new InputStreamReader(socket.getInputStream()));
				PrintWriter output = new PrintWriter(socket.getOutputStream(), true);
				BufferedReader console = new BufferedReader(new InputStreamReader(System.in))) {

			System.out.println("Connected to chat server!");

			// Thread 1 —> listen for messages from the server
			Thread reader = new Thread(() -> {
				try {
					String msg;
					while ((msg = input.readLine()) != null) {
						if (msg.contains("Enter your Name")) {
							System.out.print(msg + " ");
							// wait for user to input their name
							String name = console.readLine();
							output.println(name);
							nameEntered = true; // now start UI refresh thread
							clearScreen();
						} else {
							messages.offer(msg);
							if (nameEntered) {
								refreshScreen();
							}
						}
					}

				} catch (IOException e) {
					System.out.println("Disconnected from server.");
				}
			});
			reader.setDaemon(true);
			reader.start();

			// Thread 2 — User input (only starts after name entered)
			while (!nameEntered) {
				Thread.sleep(100);
			}


			String message;
			while (true) {
				System.out.print("> ");
				message = console.readLine();
				if (message == null || message.equalsIgnoreCase("exit")) {
					output.println("exit");
					break;
				}
				output.println(message);
				// refreshScreen();
			}

		} catch (IOException | InterruptedException e) {
			System.out.println("Error: " + e.getMessage());
		}
	}

	private void refreshScreen() {
		clearScreen();
		System.out.println("========= Chat Room =========");
		messages.forEach(System.out::println);
		System.out.println("================================");
		System.out.print("> ");
	}

	private void clearScreen() {
		// ANSI escape sequence to clear screen + scrollback buffer
		System.out.print("\033[3J\033[H\033[2J");
		System.out.flush();
	}

}
