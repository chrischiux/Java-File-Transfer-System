import java.net.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;
import java.text.SimpleDateFormat;

public class ClientHandler extends Thread {
    private Socket socket = null;
    private PrintWriter filePrinter = null;
    private PrintWriter out = null;
    private BufferedReader in = null;

    public ClientHandler(Socket socket, File file) {

        super("ClientHandler");
        this.socket = socket;

        // Create file printer for log file
        try {
            this.filePrinter = new PrintWriter(new FileWriter(file, true));
        } catch (IOException e) {
            System.out.println("log.txt I/O exception during execution");
        }
    }

    public void run() {

        try {

            // Input and output streams to/from the client.
            this.out = new PrintWriter(socket.getOutputStream(), true);
            this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            // Read & verify request type from the client.
            String request = in.readLine();
            if (request.equals("list") || request.equals("put")) {

                // Write to log file
                Date date = new Date();
                SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy | HH:mm:ss | ");
                InetAddress inet = socket.getInetAddress();

                filePrinter.print(dateFormat.format(date) + inet.getHostAddress() + " | " + request + "\n");

                // Call request handeler
                if (request.equals("list")) {
                    listRequest();
                } else if (request.equals("put")) {
                    putRequest();
                }
            }

            // Release resources
            out.close();
            in.close();
            filePrinter.close();
            socket.close();

        } catch (IOException e) {
            System.out.println("I/O exception during execution (client handling)\n");
        }
    }

    public void listRequest() {
        try {
            // Get list of files
            List<File> fileList = Files.list(Paths.get("./serverFiles")).map(Path::toFile).filter(File::isFile)
                    .collect(Collectors.toList());

            // Send file count to client
            Integer fileCount = fileList.size();
            this.out.println(fileCount);

            // Send file names to client
            fileList.forEach(file -> this.out.println(file.getName()));

            this.out.flush();

        } catch (IOException e) {
            System.out.println("I/O exception during execution (list request)\n");
        }
    }

    public void putRequest() {
        try {

            // Get list of files
            List<File> fileList = Files.list(Paths.get("./serverFiles")).map(Path::toFile).filter(File::isFile)
                    .collect(Collectors.toList());
            List<String> fileNames = fileList.stream().map(File::getName).collect(Collectors.toList());

            // Check if file exists
            String newFileName = this.in.readLine();
            if (fileNames.contains(newFileName)) {
                this.out.println("ERROR");
                return;
            } else {
                this.out.println("OK");
            }

            // Get file content from client and write to file on server
            int character;
            char c;
            PrintWriter fileWriter = new PrintWriter(new FileWriter("./serverFiles/" + newFileName, true));

            // loop until eof is received
            while (true) {
                character = this.in.read();
                if (character == -1) {
                    break;
                }
                c = (char) character;
                fileWriter.print(c);
            }

            fileWriter.close();

        } catch (IOException e) {
            System.out.println("I/O exception during execution (put request)");
        }
    }
}