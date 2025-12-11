package server;
import server_db.DataAccessObject;
import model.User;
import java.io.*;
import java.net.*;
public class ServerEntry {
    private static final int PORT = 12345;
    public static void main(String[] args) {
        System.out.println("FitNet Server is Running...");
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("New Client Connected!");
                new ClientHandler(clientSocket).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
// ... inside ServerEntry.java, replace just the ClientHandler class ...

class ClientHandler extends Thread {
    private Socket socket;
    private DataAccessObject dao;
    private User currentUser;

    public ClientHandler(Socket socket) {
        this.socket = socket;
        this.dao = new DataAccessObject();
    }

    @Override
    public void run() {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {

            String request;
            while ((request = in.readLine()) != null) {
                String[] parts = request.split("\\|");
                String command = parts[0];

                switch (command) {
                    case "LOGIN":
                        currentUser = dao.login(parts[1], parts[2]);
                        if (currentUser != null) out.println("SUCCESS|" + currentUser.getDailyGoal());
                        else out.println("FAIL");
                        break;
                    case "REGISTER":
                        try {
                            String res = dao.register(parts[1], parts[2], Double.parseDouble(parts[3]));
                            out.println(res);
                        } catch (Exception e) { out.println("FAIL"); }
                        break;
                    case "GET_FOODS":
                        // Returns: Name:Cals;Name:Cals...
                        out.println("FOODS|" + dao.getAllFoods());
                        break;
                    case "ADD_FOOD":
                        if (currentUser != null) {
                            dao.addFoodLog(currentUser.getId(), parts[1], Double.parseDouble(parts[2]), Double.parseDouble(parts[3]));
                            out.println("ADDED");
                        }
                        break;
                    case "GET_LOGS":
                        if (currentUser != null) {
                            out.println("LOGS|" + dao.getTodayLogs(currentUser.getId()));
                        }
                        break;
                    case "END_DAY":
                        if (currentUser != null) {
                            dao.endDay(currentUser.getId());
                            out.println("DAY_ENDED");
                        }
                        break;
                    case "GET_HISTORY":
                        if (currentUser != null) {
                            out.println("HISTORY|" + dao.getHistory(currentUser.getId()));
                        }
                        break;
                    case "DELETE_LOG":
                        // Request format: DELETE_LOG|logId
                        try {
                            int idToDelete = Integer.parseInt(parts[1]);
                            dao.deleteLog(idToDelete);
                            out.println("DELETED");
                        } catch (Exception e) {
                            out.println("ERROR");
                        }
                        break;
                }
            }
        } catch (IOException e) {
            System.out.println("Client Disconnected");
        }
    }
}