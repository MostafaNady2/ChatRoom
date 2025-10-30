import java.io.*;
import java.net.*;
import java.util.concurrent.*;

public class Server {
    private static final int PORT = 8000;
    private final ExecutorService executor;
    private ServerSocket server;
    private volatile boolean running;
    private static final ConcurrentHashMap<String, PrintWriter> clients = new ConcurrentHashMap<>();

    public Server() {
        executor = Executors.newVirtualThreadPerTaskExecutor();
    }

    public void start() {
        try {
            server = new ServerSocket(PORT);
            running = true;
            System.out.println("Chat server started on port " + PORT);

            while (running) {
                Socket socket = server.accept();
                System.out.println("New client connected: " + socket.getInetAddress());
                executor.submit(new ClientHandler(socket));
            }

        } catch (IOException e) {
            System.out.println("Server error: " + e.getMessage());
        }
    }

    static class ClientHandler implements Runnable {
        private final Socket socket;
        private String clientName;

        public ClientHandler(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                 PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {

                out.println("Enter your Name : ");
                clientName = in.readLine();

                if (clientName == null || clientName.isEmpty()) {
                    out.println("Invalid name. Connection closed.");
                    socket.close();
                    return;
                }

                clients.put(clientName, out);
                broadcast("🟢 " + clientName + " has joined the chat!", null);

                String msg;
                while ((msg = in.readLine()) != null) {
                    if (msg.equalsIgnoreCase("exit")) {
                        break;
                    }
                    broadcast("💬 " + clientName + ": " + msg, clientName);
                }

            } catch (IOException e) {
                System.out.println("Connection lost with " + clientName);
            } finally {
                if (clientName != null) {
                    clients.remove(clientName);
                    broadcast("🔴 " + clientName + " has left the chat.", clientName);
                }
                try {
                    socket.close();
                } catch (IOException ignored) {}
            }
        }

        private void broadcast(String message, String except) {
            System.out.println(message); // show every message on server console
			Logger.logMessage(clientName, message.substring(2)); // log every message in file
            for (var client : clients.entrySet()) {
                if (!client.getKey().equals(except)) {
                    client.getValue().println(message);
                }
            }
        }
    }

    public void stop() {
        running = false;
        try {
            server.close();
            executor.shutdown();
        } catch (IOException ignored) {}
    }

    public static void main(String[] args) {
        new Server().start();
    }
}
