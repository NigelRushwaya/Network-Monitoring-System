import java.io.FileWriter;
import java.io.IOException;

public class Logger {

    public static void log(String message) {

        try {

            FileWriter writer = new FileWriter("network_log.txt", true);
            writer.write(message + "\n");
            writer.close();

        } catch(IOException e) {
            e.printStackTrace();
        }
    }
}