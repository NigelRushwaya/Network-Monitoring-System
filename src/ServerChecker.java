import java.net.HttpURLConnection;
import java.net.URL;

public class ServerChecker {

    public static void checkWebsite(String urlString) {

        try {

            URL url = new URL(urlString);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();

            connection.setRequestMethod("GET");
            connection.connect();

            int responseCode = connection.getResponseCode();

            System.out.println(urlString + " Response Code: " + responseCode);

        } catch(Exception e) {
            System.out.println("Website down: " + urlString);
        }
    }
}