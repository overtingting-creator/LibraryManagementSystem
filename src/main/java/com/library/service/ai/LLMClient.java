package com.library.service.ai;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.library.config.AppConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;

public class LLMClient {
    private static final Logger logger = LoggerFactory.getLogger(LLMClient.class);
    private final HttpClient httpClient;
    private final Gson gson;
    private final String apiKey;
    private final String apiEndpoint;
    private final String model;

    public LLMClient() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        this.gson = new Gson();

        AppConfig config = AppConfig.getInstance();
        this.apiKey = config.getProperty("ai.api.key");
        this.apiEndpoint = config.getProperty("ai.api.endpoint",
                "https://api.anthropic.com/v1/messages");
        this.model = config.getProperty("ai.model", "claude-sonnet-4-6");
    }

    public String chat(String systemPrompt, String userMessage, List<String> history) {
        try {
            JsonObject requestBody = new JsonObject();
            requestBody.addProperty("model", model);
            requestBody.addProperty("max_tokens", 1000);
            requestBody.addProperty("system", systemPrompt);

            JsonArray messages = new JsonArray();

            // Add history
            if (history != null && !history.isEmpty()) {
                for (int i = 0; i < history.size(); i += 2) {
                    JsonObject userMsg = new JsonObject();
                    userMsg.addProperty("role", "user");
                    userMsg.addProperty("content", history.get(i));
                    messages.add(userMsg);

                    if (i + 1 < history.size()) {
                        JsonObject assistantMsg = new JsonObject();
                        assistantMsg.addProperty("role", "assistant");
                        assistantMsg.addProperty("content", history.get(i + 1));
                        messages.add(assistantMsg);
                    }
                }
            }

            // Add current message
            JsonObject currentMsg = new JsonObject();
            currentMsg.addProperty("role", "user");
            currentMsg.addProperty("content", userMessage);
            messages.add(currentMsg);

            requestBody.add("messages", messages);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(apiEndpoint))
                    .header("x-api-key", apiKey)
                    .header("anthropic-version", "2023-06-01")
                    .header("content-type", "application/json")
                    .timeout(Duration.ofSeconds(30))
                    .POST(HttpRequest.BodyPublishers.ofString(gson.toJson(requestBody)))
                    .build();

            HttpResponse<String> response = httpClient.send(request,
                    HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                JsonObject responseJson = gson.fromJson(response.body(), JsonObject.class);
                JsonArray content = responseJson.getAsJsonArray("content");
                if (content != null && content.size() > 0) {
                    return content.get(0).getAsJsonObject().get("text").getAsString();
                }
            } else {
                logger.error("LLM API error: {} - {}", response.statusCode(), response.body());
            }

            return "Xin lỗi, tôi không thể xử lý yêu cầu này. Vui lòng thử lại sau.";
        } catch (Exception e) {
            logger.error("Error calling LLM API: ", e);
            return "Đã có lỗi xảy ra khi gọi AI service.";
        }
    }
}