import java.net.*;
import java.io.*;
import java.util.*;
import com.google.gson.*;

public class QuizApp {

    static String BASE_URL = "https://devapigw.vidalhealthtpa.com/srm-quiz-task";
    static String REG_NO = "RA2311003011628_FINAL2"; // 

    public static void main(String[] args) throws Exception {

        Set<String> seen = new HashSet<>();
        Map<String, Integer> scores = new HashMap<>();

        int i = 0;

        //  EXACTLY 10 SUCCESSFUL POLLS
        while (i < 10) {

            System.out.println("Polling: " + i);

            String response = callAPI(i);

            if (response.contains("no available server") || !response.startsWith("{")) {
                System.out.println("Retry same poll...");
                Thread.sleep(5000);
                continue;
            }

            processResponse(response, seen, scores);

            i++;
            Thread.sleep(5000);
        }

        //  Leaderboard
        List<Map.Entry<String, Integer>> list = new ArrayList<>(scores.entrySet());
        list.sort((a, b) -> b.getValue() - a.getValue());

        int total = 0;

        System.out.println("\n Leaderboard:");
        for (Map.Entry<String, Integer> e : list) {
            System.out.println(e.getKey() + " : " + e.getValue());
            total += e.getValue();
        }

        System.out.println("Total Score: " + total);

        submitResult(list);
    }

    //  API CALL
    public static String callAPI(int poll) throws Exception {

        String urlStr = BASE_URL + "/quiz/messages?regNo=" + REG_NO + "&poll=" + poll;

        URI uri = URI.create(urlStr);
        URL url = uri.toURL();
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");

        int status = conn.getResponseCode();

        StringBuilder response = new StringBuilder();

        try (BufferedReader br = (status == 200)
                ? new BufferedReader(new InputStreamReader(conn.getInputStream()))
                : new BufferedReader(new InputStreamReader(conn.getErrorStream()))) {

            String line;
            while ((line = br.readLine()) != null) {
                response.append(line);
            }
        }

        System.out.println("Response: " + response.toString());

        return response.toString();
    }

    //  PROCESS RESPONSE
    public static void processResponse(String response, Set<String> seen, Map<String, Integer> scores) {

        try {
            JsonObject json = JsonParser.parseString(response).getAsJsonObject();

            if (!json.has("events") || json.get("events").isJsonNull()) {
                return;
            }

            JsonArray events = json.getAsJsonArray("events");

            for (JsonElement e : events) {
                JsonObject obj = e.getAsJsonObject();

                String roundId = obj.get("roundId").getAsString();
                String participant = obj.get("participant").getAsString();
                int score = obj.get("score").getAsInt();

                String key = roundId + "_" + participant;

                if (!seen.contains(key)) {
                    seen.add(key);

                    scores.put(participant,
                            scores.getOrDefault(participant, 0) + score);
                }
            }

        } catch (Exception ex) {
            System.out.println("Invalid JSON skipped");
        }
    }

    // SAFE SUBMIT
    public static void submitResult(List<Map.Entry<String, Integer>> list) throws Exception {

        URI uri = URI.create(BASE_URL + "/quiz/submit");
        URL url = uri.toURL();
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();

        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setDoOutput(true);

        JsonObject body = new JsonObject();
        body.addProperty("regNo", REG_NO);

        JsonArray leaderboard = new JsonArray();

        for (Map.Entry<String, Integer> e : list) {
            JsonObject obj = new JsonObject();
            obj.addProperty("participant", e.getKey());
            obj.addProperty("totalScore", e.getValue());
            leaderboard.add(obj);
        }

        body.add("leaderboard", leaderboard);

        try (OutputStream os = conn.getOutputStream()) {
            os.write(body.toString().getBytes());
            os.flush();
        }

        int status = conn.getResponseCode();
        System.out.println("\n📡 HTTP Status: " + status);

        InputStream is = (status >= 200 && status < 300)
                ? conn.getInputStream()
                : conn.getErrorStream();

        if (is == null) {
            System.out.println(" No response from server");
            return;
        }

        try (BufferedReader br = new BufferedReader(new InputStreamReader(is))) {
            StringBuilder response = new StringBuilder();
            String line;

            while ((line = br.readLine()) != null) {
                response.append(line);
            }

            System.out.println("\n📤 Submission Response:");
            System.out.println(response.toString());
        }
    }
}