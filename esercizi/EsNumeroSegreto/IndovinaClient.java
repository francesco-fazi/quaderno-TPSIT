import java.io.*;
import java.net.*;

public class IndovinaClient {

    public static void main(String[] args) throws Exception {
        String msgFromServer = "";

        BufferedReader inFromUser = new BufferedReader(new InputStreamReader(System.in));
        Socket clientSocket = new Socket("localhost", IndovinaServer.PORTA);
        DataOutputStream outToServer = new DataOutputStream(clientSocket.getOutputStream());
        BufferedReader inFromServer = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));

        while (true) {
            String tentativo = inFromUser.readLine();
            outToServer.writeBytes(tentativo + '\n');
            msgFromServer = inFromServer.readLine();
            if (msgFromServer.equals(IndovinaServer.MSG_MINORE))
                System.out.println("Il numero segreto \u00e8 piu' basso!");
            else if (msgFromServer.equals(IndovinaServer.MSG_MAGGIORE))
                System.out.println("Il numero segreto \u00e8 piu' alto!");
            else if (msgFromServer.equals(IndovinaServer.MSG_VINTO)) {
                System.out.println("Hai vinto!");
                break;
            } else if (msgFromServer.equals(IndovinaServer.MSG_PERSO)) {
                System.out.println("Hai perso!");
                break;
            }
        }

        clientSocket.close();
    }
}
