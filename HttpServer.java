package csc2b.server;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Calendar;

public class HttpServer {

    private ServerSocket server;
    private boolean ready = false;
    private FileWriter logFile;

    public HttpServer(int port) {

        try {

            server = new ServerSocket(port);
            ready = true;

            try {

                File log = new File("./webserver.log");
                logFile = new FileWriter(log);

            } catch (IOException e) {

                System.err.println("Error opening log file...");
                e.printStackTrace();
            }

        } catch (IOException e) {

            System.err.println("Error starting server...");
            e.printStackTrace();

        }
    }


    // make the server actively listen for connections
    public void start() {

        if (server == null) {

            System.err.println("Server failed to start.");
            return;
        }


        log("Server started on port: " + server.getLocalPort());


        while (ready) {

            try {

                Socket client = server.accept();

                log("Client connected");


                ConnectionHandler handler = new ConnectionHandler(client);

                // Handle client request
                handler.run();


            } catch (IOException e) {

                e.printStackTrace();

            }
        }


        try {

            if (logFile != null) {
                logFile.close();
            }

        } catch (IOException ex) {

            ex.printStackTrace();

        }

    }



    synchronized void log(String message) {

        try {

            if (logFile == null) {
                return;
            }

            logFile.write(Calendar.getInstance()
                    .getTime()
                    .toString());

            logFile.write("\t");

            logFile.write(message);

            logFile.write("\r\n");

            logFile.flush();


        } catch (IOException e) {

            e.printStackTrace();

        }

    }

}