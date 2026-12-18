import java.io.*;
import java.net.*;

public class IndovinaServer {

    public static final String MSG_INDOVINATO = "0";
    public static final String MSG_MAGGIORE = "1";
    public static final String MSG_MINORE = "2";
    public static final String MSG_ERRORE = "3";
    public static final int PORTA = 3737;

    public static void main(String[] args) throws Exception {
        ServerSocket welcomeSocket = new ServerSocket(PORTA);

        while (true) {
            System.out.println("--- In attesa di un client...");
            Socket connectionSocket = welcomeSocket.accept();
            System.out.println("Client connesso");
            Thread clientThread = new Thread(() -> {
                try {
                    int tentativo;
                    int numeroSegreto = (int) (Math.random() * 100) + 1;

                    BufferedReader inFromClient = new BufferedReader(
                            new InputStreamReader(connectionSocket.getInputStream()));
                    DataOutputStream outToClient = new DataOutputStream(connectionSocket.getOutputStream());

                    while (true) {
                        try {
                            tentativo = Integer.parseInt(inFromClient.readLine());

                            if (tentativo > numeroSegreto)
                                outToClient.writeBytes(MSG_MINORE + "\n");
                            else if (tentativo < numeroSegreto)
                                outToClient.writeBytes(MSG_MAGGIORE + "\n");
                            else {
                                outToClient.writeBytes(MSG_INDOVINATO + "\n");
                                break;
                            }
                        } catch (NumberFormatException e) {
                            outToClient.writeBytes(MSG_ERRORE + "\n");
                        }
                    }

                    connectionSocket.close();
                } catch (Exception e) {
                    // TODO: handle exception
                }
            });
            clientThread.start();
        }
    }
}
