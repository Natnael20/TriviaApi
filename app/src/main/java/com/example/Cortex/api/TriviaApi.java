package com.example.Cortex.api;

import com.example.Cortex.util.Constants;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import com.example.Cortex.util.Constants;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import com.example.Cortex.listener.Callback;
import java.util.*;

/**
 * Fetches trivia questions from the Open Trivia DB API. 
 * 1. fetches the questions
 * 2. handles the connection
 * 3. builds the url in runtime
 * 4. gets the category
 * 5. closes the quiz by shutdown
 * @author Natnael Yonas Weldetensae
 */
public class TriviaApi {

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private Callback callback;

    /**
     * Fetches trivia questions from the Open Trivia Database API using the supplied
     * filter parameters and notifies the callback with either the raw JSON response or
     * an error message.
     * 
     * @param amount the number of questions to request
     * @param category the category name to filter by, or {@code null} to use the default
     * @param difficulty the difficulty level to filter by, or {@code null} to use the default
     * @param type the question type filter, or {@code null} to use the default
     * @param callback the callback invoked with the API response or an error
     */
    public void fetchQuestions(int amount, String category, String difficulty,
                               String type, Callback callback) {
        executor.execute(() -> {
            HttpURLConnection connection = null;
            try {
                String url = buildUrl(amount, category, difficulty, type);

                URL requestUrl =
                 new URL(url);
                connection = (HttpURLConnection) requestUrl.openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(10000);
                connection.setReadTimeout(10000);

                int responseCode = connection.getResponseCode();

                if (responseCode == HttpURLConnection.HTTP_OK) {
                    BufferedReader reader = new BufferedReader(
                        new InputStreamReader(connection.getInputStream()));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        sb.append(line);
                    }
                    reader.close();
                    callback.onSuccess(sb.toString());
                } else {
                    callback.onError("Server returned code: " + responseCode);
                }
            } catch (Exception e) {
                e.printStackTrace();
                callback.onError("Network error: " + e.getMessage());
            } finally {
                if (connection != null) connection.disconnect();
            }
        });
    }

    /**
     * Builds the full API URL from amount + category + difficulty + type.
     * @param amount :  the amount of questions
     * @param category : the category to select
     * @param difficulty : could be easy, medium, or hard
     * @param type : either multiple answers or true or false
     */
    private String buildUrl(int amount, String category, String difficulty, String type) {
        StringBuilder url = new StringBuilder(Constants.BASE_URL);
        url.append("?amount=").append(amount);

        // Category
        if (category != null && !category.equals(Constants.DEFAULT_CATEGORY)) {
            String id = getCategoryId(category);
            if (!id.isEmpty()) {
                url.append("&category=").append(id);
            }
        }

        // Difficulty
        if (difficulty != null && !difficulty.equals(Constants.DEFAULT_DIFFICULTY)) {
            String diff = difficulty.trim().toLowerCase();
            if (diff.equals(Constants.DIFFICULTY_EASY) || diff.equals(Constants.DIFFICULTY_MEDIUM) || diff.equals(Constants.DIFFICULTY_HARD)) {
                url.append("&difficulty=").append(diff);
            }
        }

        // Type
        if (type != null && !type.equals(Constants.DEFAULT_TYPE)) {
            if (type.equals(Constants.LABEL_MULTIPLE)) {
                url.append("&type=multiple");
            } else if (type.equals(Constants.LABEL_TRUE_FALSE)) {
                url.append("&type=boolean");
            }
        }

        // Encoding — every text field comes back Base64-encoded
        url.append("&encode=").append(Constants.ENCODE);

        return url.toString();
    }

    /**
     * the helper method fetches the id of the category and gets called in the buildUrl
     * it turns them also into string¨
     * @param category : the id of the category
     * @return converts the integer into a string 
     */
    private String getCategoryId(String category) {
        Integer id = CATEGORY_IDS.get(category);
        return String.valueOf(id);
    }

    /**
     * Maps each supported trivia category name to its Open Trivia 
     * Database category ID.This lookup is used when constructing 
     * API requests for a selected category.
     */
    private static final Map<String, Integer> CATEGORY_IDS = new HashMap<String, Integer>() {{
        put("Any Category", 0);
        put("General Knowledge", 9);
        put("Books", 10);
        put("Film", 11);
        put("Music", 12);
        put("Musicals & Theatres", 13);
        put("Television", 14);
        put("Video Games", 15);
        put("Board Games", 16);
        put("Science & Nature", 17);
        put("Computers", 18);
        put("Mathematics", 19);
        put("Mythology", 20);
        put("Sports", 21);
        put("Geography", 22);
        put("History", 23);
        put("Politics", 24);
        put("Art", 25);
        put("Celebrities", 26);
        put("Animals", 27);
        put("Vehicles", 28);
        put("Comics", 29);
        put("Gadgets", 30);
        put("Anime & Manga", 31);
        put("Cartoon & Animations", 32);
    }};

    /**
     * Shuts down the background executor used for API requests.
     * This stops any queued or in-flight trivia fetch tasks.
     */
    public void shutdown() {
        executor.shutdown();
    }
}