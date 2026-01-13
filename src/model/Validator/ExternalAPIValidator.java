package model.Validator;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class ExternalAPIValidator implements IWordValidator {
    @Override
    public boolean validate(String word) {
        // Mock implementation of an external API call
        // In a real scenario, this would call an API like dictionaryapi.dev
        System.out.println("Validating '" + word + "' via External API...");
        try {
            // For now, we simulate a delay and assuming all 5-letter words are valid to
            // avoid blocking offline usage
            // In production:
            // URL url = new URL("https://api.dictionaryapi.dev/api/v2/entries/fr/" +
            // word.toLowerCase());
            // HttpURLConnection con = (HttpURLConnection) url.openConnection();
            // con.setRequestMethod("GET");
            // int status = con.getResponseCode();
            // return status == 200;

            Thread.sleep(100); // Simulate network latency
            return word != null && word.length() == 5;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
