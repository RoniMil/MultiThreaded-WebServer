import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.io.*;
import java.net.*;

public class Server {
    // server settings
    private static int port;
    private static int maxThreads;
    private static String root;
    private static String defaultPage;

    // supported error codes
    private static Map<Integer, String> statusCodes = new HashMap<Integer, String>() {
        {
            put(200, "OK");
            put(400, "Bad Request");
            put(404, "Not Found");
            put(501, "Not Implemented");
            put(500, "Internal Server Error");
        }
    };

    public static String getRoot() {
        return root;
    }

    public static String getStatusCodeDescription(int statusCode) {
        return statusCodes.get(statusCode);
    }

    public static String getDefaultPage() {
        return defaultPage;
    }

    public static void main(String[] args) {
        readConfig("../config.ini");
        startServer();
    }

    public static void readConfig(String filePath) {
        // put all config.ini value in this map
        Map<String, String> configMap = new HashMap<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] lineParts = line.split("=");

                if (lineParts.length != 2)
                    continue;

                configMap.put(lineParts[0], lineParts[1]);
            }

            // set server settings
            port = Integer.parseInt(configMap.get("port"));
            int index = System.getProperty("user.dir").indexOf("Sources") - 1;
            root = System.getProperty("user.dir").substring(0, index).replaceAll("\\\\", "/");
            root += "/" + configMap.get("root");
            defaultPage = configMap.get("defaultPage");
            maxThreads = Integer.parseInt(configMap.get("maxThreads"));
            

        } catch (Exception e) {
            System.err.println(e.getMessage());
        }
    }

    public static void startServer() {
        try {
            // start threadpool with maxthreads
            ExecutorService executorService = Executors.newFixedThreadPool(maxThreads);

            try (ServerSocket serverSocket = new ServerSocket(port)) {
                System.out.println(String.format("Server is listening on port %d", port));

                // accept new clients forever
                while (true) {
                    Socket clientSocket = serverSocket.accept();
                    Thread client = new Client(clientSocket);

                    synchronized (executorService) {
                        executorService.submit(client);
                    }
                }
            } catch (Exception e) {
                System.out.println("Server ran into a problem, shutting down...");
                System.err.println(e.getMessage());
            } finally {
                executorService.shutdown();
            }
        } catch (Exception e) {
            System.out.println("Thread pool ran into a problem, shutting down...");
            System.err.println(e.getMessage());
        }
    }
}