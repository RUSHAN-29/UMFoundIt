/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author Rushan
 */
import java.io.File;
import java.io.FileWriter;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Scanner;

public class AIHelper {

    private String apiKey = "";
    private String apiUrl = "https://api.z.ai/api/paas/v4/chat/completions";
    private String model = "glm-4-flash";

    // Constructor: loads config.txt when AIHelper is created
    public AIHelper() {
        loadConfig();
    }

    // Method 1: Read API key from config.txt using Scanner 
    private void loadConfig() {
        try {
            File file = new File("config.txt");
            if (!file.exists()) {
                return;
            }

            Scanner sc = new Scanner(file);
            while (sc.hasNextLine()) {
                String line = sc.nextLine().trim();

                if (line.startsWith("API_KEY=")) {
                    apiKey = line.substring(8).trim();
                } else if (line.startsWith("API_URL=")) {
                    apiUrl = line.substring(8).trim();
                } else if (line.startsWith("MODEL=")) {
                    model = line.substring(6).trim();
                } else if (!line.isEmpty() && apiKey.isEmpty()) {
                    apiKey = line;
                }
            }
            sc.close();
        } catch (Exception e) {
            apiKey = "";
        }
    }

    // Method 2: Mandatory portal method to ask AI and get a reply 
    public String ask(String prompt) throws AIServiceException {
        loadConfig();

        if (apiKey.isEmpty() || apiKey.equals("paste_your_ilmu_api_key_here")) {
            throw new AIServiceException("API key is missing in config.txt");
        }

        try {
            // Set up connection to the AI server
            URL url = new URL(apiUrl);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("Authorization", "Bearer " + apiKey);

            // Clean quotes/newlines and build JSON string using + 
            String cleanPrompt = prompt.replace("\"", "'").replace("\n", " ");
            String jsonInput = "{\"model\":\"" + model + "\",\"messages\":[{\"role\":\"user\",\"content\":\"" + cleanPrompt + "\"}]}";

            // Send the request
            OutputStream os = conn.getOutputStream();
            os.write(jsonInput.getBytes("UTF-8"));
            os.close();

            // Check HTTP status using simple if-else 
            int status = conn.getResponseCode();
            InputStream is;
            if (status == 200) {
                is = conn.getInputStream();
            } else {
                is = conn.getErrorStream();
            }

            // Read the response line by line using Scanner 
            Scanner sc = new Scanner(is, "UTF-8");
            String rawResponse = "";
            while (sc.hasNextLine()) {
                rawResponse = rawResponse + sc.nextLine();
            }
            sc.close();

            if (status != 200) {
                throw new AIServiceException("AI server returned error code: " + status);
            }

            // Extract just the AI reply text using indexOf and substring
            int start = rawResponse.indexOf("\"content\":\"");
            if (start == -1) {
                throw new AIServiceException("Could not find content in AI reply.");
            }
            start = start + 11;

            int end = rawResponse.indexOf("\"", start);
            while (end != -1 && rawResponse.charAt(end - 1) == '\\') {
                end = rawResponse.indexOf("\"", end + 1);
            }
            if (end == -1) {
                throw new AIServiceException("Incomplete AI response.");
            }

            String reply = rawResponse.substring(start, end);
            reply = reply.replace("\\n", "\n");
            reply = reply.replace("\\\"", "\"");

            // Save every reply to ai_log.txt
            saveLog(prompt, reply);
            return reply;

        } catch (AIServiceException e) {
            throw e;
        } catch (Exception e) {
            throw new AIServiceException("Cannot connect to AI service: " + e.getMessage());
        }
    }

    // Method 3: Save AI replies to ai_log.txt using PrintWriter
    private void saveLog(String prompt, String reply) {
        try {
            PrintWriter out = new PrintWriter(new FileWriter("ai_log.txt", true));
            out.println("PROMPT: " + prompt);
            out.println("REPLY : " + reply);
            out.println("------------------------------");
            out.close();
        } catch (Exception e) {
            // Do nothing if log fails
        }
    }

    // Method 4: Simple 1D array keyword search when AI is offline 
    public String offlineFallback(String query, String[] itemDetails, int itemCount) {
        String result = "[Offline Keyword Match Results]\n";
        String keyword = query.toLowerCase();
        boolean found = false;

        for (int i = 0; i < itemCount; i++) {
            String currentItem = itemDetails[i].toLowerCase();
            if (currentItem.contains(keyword)) {
                result = result + "- " + itemDetails[i] + "\n";
                found = true;
            }
        }

        if (!found) {
            result = result + "No matching items found offline.";
        }
        return result;
    }
}