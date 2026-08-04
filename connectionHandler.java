package csc2b.server;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.Socket;
import java.util.StringTokenizer;

public class ConnectionHandler {

    private Socket clientConnection;

    public ConnectionHandler(Socket connection) {
        this.clientConnection = connection;
    }


    public void run() {

        BufferedReader in = null;
        DataOutputStream out = null;

        try {

            in = new BufferedReader(
                    new InputStreamReader(
                            clientConnection.getInputStream()
                    )
            );

            out = new DataOutputStream(
                    new BufferedOutputStream(
                            clientConnection.getOutputStream()
                    )
            );


            String line = in.readLine();


            if (line != null) {

                System.out.println("Client request:\t" + line);


                if (line.startsWith("GET")) {


                    StringTokenizer st = new StringTokenizer(line);

                    st.nextToken(); // GET

                    String resource = st.nextToken();


                    String filename;


                    // Requested pages
                    if (resource.equals("/") ||
                            resource.equals("/Afrikaans")) {

                        filename = "Afrikaans.html";

                    } else if (resource.equals("/Zulu")) {

                        filename = "Zulu.html";

                    } else if (resource.equals("/ZuluWithImage")) {

                        filename = "ZuluWithImage.html";

                    } else {

                        // Other files e.g. images
                        filename = resource.substring(1);
                    }


                    // Search inside data folder
                    File file = new File(
                            "data" + File.separator + filename
                    );


                    System.out.println(
                            "Looking for file: "
                            + file.getAbsolutePath()
                    );


                    if (!file.exists()) {

                        sendErrorHeader(
                                out,
                                404,
                                "File not found"
                        );

                    } else {


                        String contentType = getContentType(filename);


                        // Send HTTP 200 response
                        out.writeBytes(
                                "HTTP/1.1 200 OK\r\n"
                        );

                        out.writeBytes(
                                "Connection: close\r\n"
                        );

                        out.writeBytes(
                                "Content-Length: "
                                + file.length()
                                + "\r\n"
                        );

                        out.writeBytes(
                                "Content-Type: "
                                + contentType
                                + "\r\n"
                        );

                        out.writeBytes("\r\n");



                        // Send file data
                        BufferedInputStream fileInput =
                                new BufferedInputStream(
                                        new FileInputStream(file)
                                );


                        byte[] buffer = new byte[4096];

                        int bytesRead;


                        while ((bytesRead =
                                fileInput.read(buffer)) != -1) {

                            out.write(
                                    buffer,
                                    0,
                                    bytesRead
                            );
                        }


                        fileInput.close();

                        out.flush();
                    }


                } else {

                    sendErrorHeader(
                            out,
                            500,
                            "Command not supported"
                    );

                }


            } else {

                sendErrorHeader(
                        out,
                        500,
                        "Invalid request"
                );

            }


            out.close();
            in.close();
            clientConnection.close();



        } catch (IOException e) {

            e.printStackTrace();

            if (out != null) {

                sendErrorHeader(
                        out,
                        500,
                        "Internal Server Error"
                );
            }
        }
    }



    private String getContentType(String filename) {


        if (filename.endsWith(".html")
                || filename.endsWith(".htm")) {

            return "text/html";

        } else if (filename.endsWith(".png")) {

            return "image/png";

        } else if (filename.endsWith(".jpg")
                || filename.endsWith(".jpeg")) {

            return "image/jpeg";

        } else if (filename.endsWith(".gif")) {

            return "image/gif";

        } else if (filename.endsWith(".css")) {

            return "text/css";

        } else if (filename.endsWith(".js")) {

            return "application/javascript";

        } else {

            return "application/octet-stream";
        }
    }



    public void sendErrorHeader(
            DataOutputStream out,
            int errorCode,
            String message) {


        String status;


        if (errorCode == 404) {

            status = "404 Not Found";

        } else {

            status = "500 Server Error";
        }


        String content =
                "<html>"
                + "<head><title>Error</title></head>"
                + "<body>"
                + "<h1>" + status + "</h1>"
                + "<p>" + message + "</p>"
                + "</body>"
                + "</html>";


        try {


            out.writeBytes(
                    "HTTP/1.1 "
                    + errorCode
                    + " "
                    + status
                    + "\r\n"
            );


            out.writeBytes(
                    "Connection: close\r\n"
            );


            out.writeBytes(
                    "Content-Type: text/html\r\n"
            );


            out.writeBytes(
                    "Content-Length: "
                    + content.getBytes().length
                    + "\r\n"
            );


            out.writeBytes("\r\n");


            out.writeBytes(content);


            out.flush();


        } catch (IOException e) {

            e.printStackTrace();

        }
    }

}