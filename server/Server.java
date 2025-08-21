import java.net.*;
import java.io.*;
import java.util.concurrent.*;

public class Server {
	public static void main(String[] args) throws IOException {

		ServerSocket serverSocket = null;
		ExecutorService service = null;
		int portNumber = 9200;

		try {
			serverSocket = new ServerSocket(portNumber);

		} catch (BindException e) {
			System.out.println("Server failed to start.");
			System.err.println("Could not listen on port: " + portNumber);
			System.exit(-1);

		} catch (IOException e) {
			System.out.println("Server failed to start.");
			System.err.println("I/O error occured when opening the socket.");
			System.exit(-1);
		}

		// Create log.txt
		File logFile = new File("log.txt");
		if (!logFile.createNewFile()) {
			System.out.println("Server failed to start.");
			System.out.println("log.txt already exists.");
			System.exit(-1);
		}

		// Initialise executor with 20 threads
		service = Executors.newFixedThreadPool(20);

		// Accept client connections
		while (true) {
			Socket client = serverSocket.accept();
			service.submit(new ClientHandler(client, logFile));
		}
	}
}
