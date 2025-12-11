package client;
import java.io.*;
import java.net.Socket;
public class ClientSocket {
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private static ClientSocket instance;
    private ClientSocket() {
        try {
            socket = new Socket("localhost", 12345);
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        } catch (IOException e) { e.printStackTrace(); }
    }
    public static ClientSocket getInstance() {
        if (instance == null) instance = new ClientSocket();
        return instance;
    }
    public String sendRequest(String msg) {
        try {
            out.println(msg);
            return in.readLine();
        } catch (IOException e) { return "ERROR"; }
    }
}