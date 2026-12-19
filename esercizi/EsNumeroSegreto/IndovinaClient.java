import java.io.*;
import java.net.*;

public class IndovinaClient {

    public static void main(String[] args) throws Exception {

        // int guess = 500;
        // int lo = 0;
        // int hi = 1000;

        String msgFromServer = "";

        BufferedReader inFromUser = new BufferedReader(new InputStreamReader(System.in));
        Socket clientSocket = new Socket("localhost", IndovinaServer.PORTA);
        DataOutputStream outToServer = new DataOutputStream(clientSocket.getOutputStream());
        BufferedReader inFromServer = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));

        Thread outputThread = new Thread(() -> {
            while (true) {
                try {
                    String tentativo = inFromUser.readLine();

                    // try {
                    //     Thread.sleep(1000);
                    // } catch (InterruptedException _) {
                    // }
                    // String tentativo = "" + guess;
                    outToServer.writeBytes(tentativo + '\n');
                    outToServer.flush();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        });
        outputThread.setDaemon(true);
        outputThread.start();

        while (true) {
            msgFromServer = inFromServer.readLine();
            if (msgFromServer.equals(IndovinaServer.MSG_MINORE))
                System.out.println("Il numero segreto \u00e8 piu' basso!");
            else if (msgFromServer.equals(IndovinaServer.MSG_MAGGIORE))
                System.out.println("Il numero segreto \u00e8 piu' alto!");
            else if (msgFromServer.equals(IndovinaServer.MSG_VINTO)) {
                System.out.println("Hai vinto!");
                break;
            } else if (msgFromServer.equals(IndovinaServer.MSG_PERSO)) {
                System.out.println("Hai perso! Ha indovinato qualcun altro.");
                break;
            }
        }

        clientSocket.close();
    }
}
