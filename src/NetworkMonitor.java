import java.net.Socket;

public class NetworkMonitor {

    public static int checkServer(String host) {

        try {

            long start = System.currentTimeMillis();

            Socket socket = new Socket(host, 80);

            long end = System.currentTimeMillis();

            socket.close();

            return (int)(end - start);

        } catch (Exception e) {

            return -1;
        }
    }
}