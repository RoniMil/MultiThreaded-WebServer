import java.io.BufferedReader;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class HTTPRequest {
    private String HTTPmethod;
    private String requestedURL;
    private boolean isImage;
    private int contentLength;
    private String referer;
    private String userAgent;
    private boolean chunked;
    private Map<String, String> params;
    private BufferedReader bufferedReader;
    private StringBuilder requestString;

    public HTTPRequest(BufferedReader bufferedReader) {
        this.params = new HashMap<>();
        this.bufferedReader = bufferedReader;
        this.requestString = new StringBuilder();
        parse(); // start parsing the requeset
    }

    private void parse() {
        parseRequest();
        parseHeaders();
    }

    private void parseRequest() {
        try {
            String firstLine = bufferedReader.readLine();
            requestString.append(firstLine + '\n');

            String[] firstLineSplitted = firstLine.split(" ");

            // according to the rfc...
            if (firstLineSplitted.length != 3) {
                HTTPmethod = "NOT_VAlID";
                return; // perc error up to server
            }
            HTTPmethod = firstLineSplitted[0];

            String requestPath = firstLineSplitted[1];
            int index = requestPath.indexOf('?');

            if (index == -1) {
                requestedURL = requestPath;
            } else {
                requestedURL = requestPath.substring(0, index);
                parseParams(requestPath.substring(index + 1));
            }

            isImage = requestedURL.matches(".*\\.(jpg|bmp|gif|png)$");

        } catch (Exception e) {
            System.err.println(e.getMessage());
        }
    }

    private void parseParams(String paramsString) throws Exception {
        try {
            String[] paramsStringSplitted = paramsString.split("&");

            for (String part : paramsStringSplitted) {
                String[] param = part.split("=");

                if (param.length != 2)
                    continue;

                params.put(URLDecoder.decode(param[0], StandardCharsets.UTF_8.name()),
                        URLDecoder.decode(param[1], StandardCharsets.UTF_8.name()));
            }

        } catch (Exception e) {
            System.err.println(e.getMessage());
        }
    }

    private void parseHeaders() {
        try {
            String currentLine;

            while ((currentLine = bufferedReader.readLine().toLowerCase()) != null && !currentLine.isEmpty()) {
                requestString.append(currentLine + '\n');

                if (currentLine.startsWith("Content-Length:".toLowerCase())) {
                    contentLength = Integer.parseInt(currentLine.substring("Content-Length:".length()).trim());
                    continue;
                }

                if (currentLine.startsWith("Referer:".toLowerCase())) {
                    referer = currentLine.substring("Referer:".length()).trim();
                    continue;
                }

                if (currentLine.startsWith("User-Agent:".toLowerCase())) {
                    userAgent = currentLine.substring("User-Agent:".length()).trim();
                    continue;
                }

                if (currentLine.startsWith("Chunked:".toLowerCase()) && currentLine.contains("yes")) {
                    chunked = true;
                }
            }

            // will only to something for post requests
            parsePostParams();

        } catch (Exception e) {
            System.err.println(e.getMessage());
        }
    }

    private void parsePostParams() {
        try {
            if (HTTPmethod.equals("POST") && contentLength > 0) {
                char[] buffer = new char[contentLength];
                bufferedReader.read(buffer, 0, contentLength); // read body
                parseParams(new String(buffer));
            }

        } catch (Exception e) {
            System.err.println(e.getMessage());
        }
    }

    public String getHTTPmethod() {
        return HTTPmethod;
    }

    public String getRequestedURL() {
        return requestedURL;
    }

    public boolean isImage() {
        return isImage;
    }

    public int getContentLength() {
        return contentLength;
    }

    public String getReferer() {
        return referer;
    }

    public String getUserAgent() {
        return userAgent;
    }

    public boolean isChunked() {
        return chunked;
    }

    public Map<String, String> getParams() {
        return params;
    }

    public BufferedReader getBufferedReader() {
        return bufferedReader;
    }

    public String getRequestString() {
        return requestString.toString();
    }
}
