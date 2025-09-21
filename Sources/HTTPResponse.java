import java.io.BufferedInputStream;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

public class HTTPResponse {
    private final ReentrantLock reentrantLock = new ReentrantLock();
    private final String CRLF = "\r\n";

    private HTTPRequest httpRequest;

    public HTTPResponse(HTTPRequest httpRequest) {
        this.httpRequest = httpRequest;
    }

    ////////////////// flow level 0////////////////////////////////
    public void send(OutputStream outputStream, PrintWriter printWriter) {
        switch (httpRequest.getHTTPmethod()) {
            case "GET":
            case "POST":
            case "HEAD":
                sendResponse(outputStream, printWriter);
                break;
            case "TRACE":
                sendTraceResponse(printWriter);
                break;
            case "NOT_VALID":
                sendErrorResponse(400, printWriter);
                break;
            default:
                sendErrorResponse(501, printWriter);
                break;
        }
    }
    ///////////////////////////////////////////////////////////////////

    ////////////////// flow level 1////////////////////////////////
    private void sendResponse(OutputStream outputStream, PrintWriter printWriter) {
        reentrantLock.lock();
        try {
            // section 5 of goals - ignore the “/../” part of the request.
            String url = String.format("%s%s", Server.getRoot(),
                    httpRequest.getRequestedURL().replaceAll("/\\.\\./", "/"));
            
            

            if (url.indexOf("params_info.html") != -1) 
                createParamsInfoHtml(httpRequest.getParams(), printWriter);            

            if (url.equals(Server.getRoot() + "/"))
                url += Server.getDefaultPage();  
                
            File file = new File(url);    

            // head request but not with params_info
            if (file.exists() && httpRequest.getHTTPmethod().equals("HEAD")) {
                sendHeadResponse(printWriter, getFileContentType(file.getName()), file.length());
                return;
            }

            if (file.exists() && httpRequest.isChunked())
                sendChunkedResponse(file, outputStream, printWriter);
            else if (file.exists() && !httpRequest.isChunked())
                sendNotChunkedResponse(file, outputStream, printWriter);
            else
                sendErrorResponse(404, printWriter);

            // return params info to default
            createParamsInfoHtml(new HashMap<>(), printWriter); 
        } catch (Exception e) {
            sendErrorResponse(500, printWriter);
            System.err.println(e.getMessage());
        } finally {
            reentrantLock.unlock();
        }
    }

    private void sendTraceResponse(PrintWriter printWriter) {
        reentrantLock.lock();
        try {

            String traceResponseString = httpRequest.getRequestString();

            sendResponseHeader(printWriter,
                    String.format("HTTP/1.1 %d %s", 200, Server.getStatusCodeDescription(200)),
                    "Content-Type: message/http",
                    String.format("Content-Length: %d", traceResponseString.length()));

            printWriter.println(traceResponseString);

        } catch (Exception e) {
            System.err.println(e.getMessage());
            sendErrorResponse(500, printWriter);
        } finally {
            reentrantLock.unlock();
        }
    }

    private void sendErrorResponse(int errorCode, PrintWriter printWriter) {
        reentrantLock.lock();
        try {
            String errorHtmlString = String.format("<html><body>%d %s</body></html>", errorCode,
                    Server.getStatusCodeDescription(errorCode));

            sendResponseHeader(printWriter,
                    String.format("HTTP/1.1 %d %s", errorCode, Server.getStatusCodeDescription(errorCode)),
                    "Content-Type: text/html",
                    String.format("Content-Length: %d", errorHtmlString.length()));

            printWriter.println(errorHtmlString);

        } catch (Exception e) {
            System.err.println(e.getMessage());
        } finally {
            reentrantLock.unlock();
        }
    }
    ///////////////////////////////////////////////////////////////////

    ////////////////// flow level 2////////////////////////////////
    private void sendChunkedResponse(File file, OutputStream outputStream, PrintWriter printWriter) {
        reentrantLock.lock();
        try (BufferedInputStream fileStream = new BufferedInputStream(new FileInputStream(file))) {

            sendResponseHeader(printWriter,
                    String.format("HTTP/1.1 %d %s", 200, Server.getStatusCodeDescription(200),
                            String.format("Content-Type: %s", getFileContentType(file.getName()))),
                    "Transfer-Encoding: chunked");

            byte[] buffer = new byte[1024];
            int bytesRead;

            while ((bytesRead = fileStream.read(buffer)) != -1) {
                outputStream.write(String.format("%s%s", Integer.toHexString(bytesRead), CRLF).getBytes());
                outputStream.write(buffer, 0, bytesRead);
                outputStream.write(CRLF.getBytes());
            }
            outputStream.write(String.format("0%s%s", CRLF, CRLF).getBytes());

        } catch (Exception e) {
            sendErrorResponse(500, printWriter);
        } finally {
            reentrantLock.unlock();
        }
    }

    private void sendNotChunkedResponse(File file, OutputStream outputStream, PrintWriter printWriter) {
        reentrantLock.lock();
        try (BufferedInputStream fileStream = new BufferedInputStream(new FileInputStream(file))) {

            sendResponseHeader(printWriter,
                    String.format("HTTP/1.1 %d %s", 200, Server.getStatusCodeDescription(200),
                            String.format("Content-Type: %s", getFileContentType(file.getName()))),
                    String.format("Content-Length: %d", file.length()));

            byte[] buffer = new byte[1024];
            int currentBytesRead;

            while ((currentBytesRead = fileStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, currentBytesRead);
            }

            printWriter.println(CRLF);

        } catch (Exception e) {
            sendErrorResponse(500, printWriter);
        } finally {
            reentrantLock.unlock();
        }
    }

    private void createParamsInfoHtml(Map<String, String> map, PrintWriter printWriter){
        reentrantLock.lock();
        StringBuilder paramsInfoHtmlString = new StringBuilder();
        paramsInfoHtmlString.append("<html><body><h2>Submitted Parameters:</h2><ol>");

        for (Map.Entry<String, String> param : map.entrySet()) {
            paramsInfoHtmlString.append(String.format("<li>%s=%s</li>", param.getKey(), param.getValue()));
        }

        paramsInfoHtmlString.append("</ol></body></html>");

        try (BufferedWriter bufferedWriter = new BufferedWriter(new FileWriter("www/lab/html/params_info.html", false))) {
            bufferedWriter.write(paramsInfoHtmlString.toString());

        } catch (Exception e) {
            sendErrorResponse(500, printWriter);
        } finally {
            reentrantLock.lock();
        }
    }

    private void sendHeadResponse(PrintWriter printWriter, String contentType, long length) {
        reentrantLock.lock();
        try {
            sendResponseHeader(printWriter,
                    String.format("HTTP/1.1 %d %s", 200, Server.getStatusCodeDescription(200),
                            String.format("Content-Type: %s", contentType)),
                    String.format("Content-Length: %d", length));

        } catch (Exception e) {
            sendErrorResponse(500, printWriter);
        } finally {
            reentrantLock.unlock();
        }
    }
    ///////////////////////////////////////////////////////////////////

    //////////////////////// miscellaneous///////////////////////////////
    private void sendResponseHeader(PrintWriter printWriter, String... headers) {
        String header = String.format("%s%s", String.join(CRLF, headers), CRLF);
        System.out.println(String.format("This is the response header: \n%s", header));
        printWriter.println(header);
    }

    private String getFileContentType(String fileName) {
        String fileExtension = fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase();

        if (httpRequest.isImage())
            return String.format("image/%s", fileExtension);

        if (fileExtension.equals("ico"))
            return "image/x-icon";

        if (fileExtension.equals("html"))
            return "text/html";

        return "application/octet-stream";
    }
}
