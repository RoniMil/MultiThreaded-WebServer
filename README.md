# Multi-threaded Web Server

A Java-based multi-threaded HTTP web server built from scratch using TCP sockets. This project implements core web server functionality with support for multiple concurrent connections and standard HTTP operations.

## Features

### Core HTTP Support

- **HTTP Methods**: GET, POST, HEAD, TRACE
- **Status Codes**: 200 OK, 404 Not Found, 501 Not Implemented, 400 Bad Request, 500 Internal Server Error
- **Content Types**: HTML, images (bmp, gif, png, jpg), icons, and octet-stream for other files
- **Parameter Parsing**: Supports URL parameters and POST data parsing

### Multi-threading

- Handles multiple concurrent client connections
- Configurable maximum thread limit
- Thread pool management to prevent resource exhaustion

### Security & Configuration

- **Directory Traversal Protection**: Prevents access outside server root directory
- **Configurable Settings**: Port, root directory, default page, and thread limits via `config.ini`
- **Error Handling**: Graceful error recovery without server crashes

### Additional Features

- **Chunked Transfer Encoding**: Supports chunked responses when client requests it
- **Favicon Support**: Serves website icons
- **Request/Response Logging**: Console output for debugging and monitoring
- **Dynamic Parameter Display**: Automatically generates `params_info.html` for parameter visualization
- **Thread Safety**: Uses ReentrantLock for concurrent access protection
- **HEAD Request Support**: Returns headers without body content

## Configuration

Create a `config.ini` file with the following format:

```ini
port=8080
root=www/lab/html
defaultPage=index.html
maxThreads=10
```

- `port`: Server listening port
- `root`: Root directory for web files
- `defaultPage`: Default file served when accessing root directory
- `maxThreads`: Maximum concurrent connection threads

## How to Run

### Compilation

```bash
chmod +x compile.sh
./compile.sh
```

### Execution

```bash
chmod +x run.sh
./run.sh
```

### Manual Compilation (if needed)

```bash
cd Sources
javac *.java
java Server
```

## Testing

1. Start the server
2. Open browser and navigate to:
   - `http://localhost:8080/` (serves default page)
   - `http://localhost:8080/index.html` (specific file)
   - `http://localhost:8080/nonexistent.html` (tests 404 error)
   - `http://localhost:8080/params_info.html?name=value&test=123` (parameter handling)
   - `http://localhost:8080/params_info.html` (POST with form data)

## Project Structure

```
├── Sources/               # Java source files
│   ├── Server.java       # Main server class
│   ├── Client.java       # Client handler thread
│   ├── HTTPRequest.java  # HTTP request parser
│   └── HTTPResponse.java # HTTP response handler
├── config.ini            # Server configuration
├── compile.sh            # Compilation script
├── run.sh                # Execution script
└── www/lab/html/         # Web root directory
    ├── index.html        # Default page
    ├── favicon.ico       # Website icon
    ├── params_info.html  # Dynamic parameter display
    └── ...               # Other web assets
```

## Technical Implementation

- **Language**: Java (up to JDK 1.7)
- **Networking**: TCP sockets with ServerSocket
- **Architecture**: Multi-threaded with main listener thread spawning worker threads
- **HTTP Parsing**: Custom HTTP request parser with parameter extraction
- **File Handling**: Binary file reading with appropriate MIME type detection

## Requirements

- Java Development Kit (JDK 1.7 or compatible)
- Linux/Unix environment for bash scripts
- Basic web files in the configured root directory

## Notes

- Server prevents directory traversal attacks (e.g., `../../../etc/passwd`)
- All exceptions are handled gracefully to maintain server stability
- Console logging shows all incoming requests and outgoing response headers
- Supports both URL-encoded parameters (GET) and form data (POST)
