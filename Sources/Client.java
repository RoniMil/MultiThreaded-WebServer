import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.concurrent.locks.ReentrantLock;

public class Client extends Thread {
    private Socket clientSocket;

    public Client(Socket clientSocket) {
        this.clientSocket = clientSocket;
    }

    @Override
    public void run() {
        try (BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
                OutputStream outputStream = clientSocket.getOutputStream();
                PrintWriter printWriter = new PrintWriter(outputStream, true)) {

            // create request object
            HTTPRequest httpRequest = new HTTPRequest(bufferedReader);
            System.out.println(String.format("This is the request: \n%s", httpRequest.getRequestString()));

            // create response object
            HTTPResponse httpResponse = new HTTPResponse(httpRequest);

            // send response
            httpResponse.send(outputStream, printWriter);

        } catch (Exception e) {
            System.out.println("Client ran into a problem...");
            System.err.println(e.getMessage());
        }
    }
}
