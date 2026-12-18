import java.io.*;
import java.net.*;
import java.util.*;

public class IndovinaServer {

    // public static final String MSG_INDOVINATO = "0";
    public static final String MSG_MAGGIORE = "1";
    public static final String MSG_MINORE = "2";
    public static final String MSG_ERRORE = "3";
    public static final String MSG_VINTO = "4";
    public static final String MSG_PERSO = "5";
    public static final int PORTA = 3737;

    public static int numeroSegreto;
    public static List<Socket> connessioni;

    public static void main(String[] args) throws Exception {
        ServerSocket welcomeSocket = new ServerSocket(PORTA);
        numeroSegreto = (int) (Math.random() * 1000) + 1;
        connessioni = new ArrayList<>();

        while (true) {
            System.out.println("--- In attesa di un client...");
            Socket connectionSocket = welcomeSocket.accept();
            
            synchronized(connessioni) {
                connessioni.add(connectionSocket);
            }

            System.out.println("Client connesso");

            Thread clientThread = new Thread(() -> {
                try {
                    int tentativo;
                    BufferedReader inFromClient = new BufferedReader(
                        new InputStreamReader(connectionSocket.getInputStream())
                    );
                    DataOutputStream outToClient = new DataOutputStream(connectionSocket.getOutputStream());

                    while (true) {
                        try {
                            String tentativoStringa = inFromClient.readLine(); 
                            
                            if (tentativoStringa == null) {
                                synchronized (connessioni) {
                                    connessioni.remove(connectionSocket);
                                    break;
                                }
                            }
                            
                            tentativo = Integer.parseInt(tentativoStringa);
                            
                            if (tentativo > numeroSegreto)
                                outToClient.writeBytes(MSG_MINORE + "\n");
                            else if (tentativo < numeroSegreto)
                                outToClient.writeBytes(MSG_MAGGIORE + "\n");
                            else {
                                synchronized (connessioni) {
                                    for (Socket s : connessioni) {
                                        DataOutputStream out = new DataOutputStream(s.getOutputStream());
                                        if (connectionSocket.equals(s)) {
                                            out.writeBytes(MSG_VINTO + "\n");
                                        } else {
                                            out.writeBytes(MSG_PERSO + "\n");
                                        }
                                    }
                                }
                                numeroSegreto = (int) (Math.random() * 1000) + 1;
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
