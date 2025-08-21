import java.io.*;
import java.net.*;

public class Client {

	private Socket socket = null;
	private PrintWriter socketOutput = null;
	private BufferedReader socketInput = null;
	private int portNumber = 9200;
	private String hostname = "localhost";

	public void start(String[] args) {

		// establish connection with server
		try {

			// Create socket
			socket = new Socket(hostname, portNumber);

			// Chain writing & reading stream
			socketOutput = new PrintWriter(socket.getOutputStream(), true);
			socketInput = new BufferedReader(new InputStreamReader(socket.getInputStream()));

		} catch (UnknownHostException e) {
			System.err.println("Failed to to connect to host: " + hostname);
			System.exit(-1);
		} catch (IOException e) {
			System.err.println("Couldn't get I/O for the connection to host.");
			System.exit(-1);
		}

		// call the appropriate operation
		if (args[0].equals("list")) {
			listOp();
		} else if (args[0].equals("put")) {
			putOp(args[1]);
		}

		// close the connection
		try {
			socketOutput.close();
			socketInput.close();
			socket.close();
		} catch (IOException e) {
			System.err.println("I/O exception during execution (PrintWriter/BufferedReader/Socket closing)\n");
		}
	}

	/*
	 * This function carries out a list operation with the server
	 * Arguemnt: None
	 * 
	 * Protocol:
	 * 1. Send to server, "list"
	 * 2. Read from server, number of files
	 * 3. Read from server, file names
	 */
	public void listOp() {
		try {
			socketOutput.println("list");
			socketOutput.flush();

			// Read from server, number of files
			String fileCount = socketInput.readLine();
			System.out.println("Listing " + fileCount + " file(s):");

			// Read from server, file names
			String fromServer = null;
			while ((fromServer = socketInput.readLine()) != null) {
				System.out.println(fromServer);
			}

		} catch (IOException e) {
			System.err.println("I/O exception during execution (list operation)\n");
		}
	}

	/*
	 * This function carries out a put operation with the server
	 * Arguemnt: fileName - the name of the file to be uploaded
	 * 
	 * Protocol:
	 * 1. Send to server, "put"
	 * 2. Send to server, name of file to be uploaded
	 * 3. Read from server, "ERROR" if file already exists, "OK" if file can be
	 * uploaded
	 * 4. Send to server, file content character by character
	 * 5. Send to server, -1 to indicate end of file
	 * 
	 */
	public void putOp(String fileName) {

		String fromServer;
		BufferedReader reader;

		// check if file can be open for reading
		try {
			reader = new BufferedReader(new FileReader(fileName));
			reader.close();
		} catch (IOException e) {
			System.out.println("Cannot open local file " + fileName + " for reading.");
			return;
		}

		// initiate put operation
		socketOutput.println("put");
		socketOutput.println(fileName);
		socketOutput.flush();

		try {
			// wait for server acknoledgement
			fromServer = socketInput.readLine();
			if (fromServer.equals("ERROR")) {
				System.out.println("Cannot upload file " + fileName + "; already exists on server.");
				return;
			}

			// Send file content, character by character
			int character;
			reader = new BufferedReader(new FileReader(fileName));
			while (true) {
				character = reader.read();
				socketOutput.print((char) character);
				if (character == -1) {
					break;
				}
			}
			reader.close();

			// flush the buffer
			socketOutput.flush();

		} catch (IOException e) {
			System.out.println("I/O exception during execution (put operation)");
			System.exit(-1);
		}

		// print success message
		System.out.println("Uploaded file " + fileName);

	}

	public static void main(String[] args) {

		// launch argument error checking

		// check for no arguments
		if (args.length == 0) {

			System.out.println("No arguments supplied");
			System.out.println("Usage: java Client [list | put <filename>]");

			// check for list argument
		} else if (args[0].equals("list")) {

			// check if correct number of arguments are supplied
			if (args.length >= 2) {
				System.out.println("Too many arguments supplied.");
				return;
			}

			// check for put argument
		} else if (args[0].equals("put")) {

			// check if correct number of arguments are supplied
			if (args.length >= 3) {
				System.out.println("Too many arguments supplied.");
				return;
			} else if (args.length < 2) {
				System.out.println("No file name supplied.");
				return;
			}

			// invalid argument
		} else {
			System.out.println("Invalid operation specified.");
			return;
		}

		// args error check passed, launch client
		Client client = new Client();
		client.start(args);
	}

}
