# Java File Transfer System
Implementation of a multi-threaded server and a client application for a simple file transfer system.
## Features
### Multi-threaded Server
- Uses a fixed thread pool (ExecutorService) to handle concurrent client connections.
- Maintains a server log (log.txt) recording every client request in the format:
`date|time|client IP address|request`
### Client Application
- Supports the following commands via command-line arguments:
<br>`list` - retrieves and displays all text files stored on the server.
<br>`put <filename>` - uploads a text file to the server (with duplicate file detection).

- Provides meaningful error messages for invalid requests or missing files.

## Technologies Used

<b>Language</b>: Java (OpenJDK 8+)

<b>Networking</b>: TCP sockets

<b>Concurrency</b>: Java Executors / thread pool