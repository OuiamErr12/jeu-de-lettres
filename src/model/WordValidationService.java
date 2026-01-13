package model;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class WordValidationService {

    private String apiUrl = "https://api.dictionaryapi.dev/api/v2/entries/fr/"; // Default API

    public void setApiUrl(String apiUrl) {
        this.apiUrl = apiUrl;
    }

    public boolean validateWord(String word, String category) {
        // 1. Check Local DB
        if (DatabaseService.getInstance().isWordValidated(word)) {
            System.out.println("Word found in local DB: " + word);
            return true;
        }

        // 2. Check Web API
        if (checkWebAPI(word)) {
            // 3. Save to DB
            DatabaseService.getInstance().saveValidatedWord(word, category);
            return true;
        }

        // Fallback: Check Wikipedia for proper nouns (Countries, Cities, etc.)
        if (checkWikipediaAPI(word, category)) {
            DatabaseService.getInstance().saveValidatedWord(word, category);
            return true;
        }

        return false;
    }

    private boolean checkWebAPI(String word) {
        try {
            // Simple check: if API returns 200 OK, word exists.
            URL url = new URL(apiUrl + word.toLowerCase());
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(2000);

            int responseCode = conn.getResponseCode();
            if (responseCode == 200) {
                // Should also parse JSON to ensure it matches expectations,
                // but 200 is a good proxy for "word exists" in this specific API.
                return true;
            }
        } catch (Exception e) {
            System.err.println("Dictionary API Check failed: " + e.getMessage());
        }
        return false;
    }

    private boolean checkWikipediaAPI(String word, String category) {
        try {
            String encodedWord = java.net.URLEncoder.encode(word, "UTF-8");
            // API:
            // https://fr.wikipedia.org/w/api.php?action=opensearch&search=WORD&limit=1&format=json
            URL url = new URL("https://fr.wikipedia.org/w/api.php?action=opensearch&search=" + encodedWord
                    + "&limit=1&format=json");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(3000);
            conn.setRequestProperty("User-Agent", "BacGame/1.0");

            if (conn.getResponseCode() == 200) {
                BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder content = new StringBuilder();
                String inputLine;
                while ((inputLine = in.readLine()) != null) {
                    content.append(inputLine);
                }
                in.close();

                String json = content.toString();
                // System.out.println("DEBUG API: " + json);

                // Format: ["q", ["Title"], ["Desc"], ["Link"]]
                // We want the 3rd element: ["Desc"]

                int firstSplit = json.indexOf("],[");
                if (firstSplit == -1)
                    return false; // Unexpected format

                int secondSplit = json.indexOf("],[", firstSplit + 1);
                if (secondSplit == -1)
                    return false;

                // The description array is roughly between these two splits
                // firstSplit points to the comma before Desc array essentially (actually the
                // bracket before it)
                // firstSplit is index of `],[`
                // Descriptions start at `firstSplit + 2` -> `[`
                // Descriptions end at `secondSplit + 1` -> `]`

                String descArray = json.substring(firstSplit + 2, secondSplit + 1);
                // descArray should look like `["A description string"]` or `[]` or `["Desc",
                // "Desc2"]` (limit=1 so 1)

                if (descArray.length() <= 4) { // [], [""]
                    // If description is empty or very short, accept based on title existence
                    // (permissive)
                }
                // We now accept ANY word found in Wikipedia to comply with "accept every valid
                // word"
                return true;
            }
        } catch (Exception e) {
            System.err.println("Wiki Check Fail: " + e.getMessage());
        }
        return false;
    }
}
