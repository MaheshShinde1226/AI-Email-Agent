package com.ai.email.agent.service;

import com.ai.email.agent.config.OpenAIConfig;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import okhttp3.*;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class OpenAIService {
    private final OpenAIConfig config;
    private final ObjectMapper mapper = new ObjectMapper();

    private final OkHttpClient client = new OkHttpClient.Builder()
            .callTimeout(Duration.ofSeconds(30))
            .build();

    public String ask(String prompt) throws Exception {

        // 1️⃣ Build request body as Map (SAFE)
        Map<String, Object> payload = new HashMap<>();
        payload.put("model", config.getModel());
        payload.put("input", prompt); // ← NO manual escaping

        // 2️⃣ Serialize safely
        String jsonBody = mapper.writeValueAsString(payload);

        Request request = new Request.Builder()
                .url("https://api.openai.com/v1/responses")
                .post(RequestBody.create(
                        jsonBody,
                        MediaType.parse("application/json")
                ))
                .addHeader("Authorization", "Bearer " + config.getApiKey())
                .addHeader("Content-Type", "application/json")
                .build();

        try (Response response = client.newCall(request).execute()) {

            String responseBody = response.body() != null
                    ? response.body().string()
                    : "";

            if (!response.isSuccessful()) {
                throw new RuntimeException(
                        "OpenAI HTTP " + response.code() + " : " + responseBody
                );
            }

            JsonNode root = mapper.readTree(responseBody);

            // 3️⃣ Extract text safely (Responses API)
            JsonNode outputText = root.path("output_text");
            if (!outputText.isArray() || outputText.isEmpty()) {
                throw new RuntimeException(
                        "Unexpected OpenAI response: " + responseBody
                );
            }

            return outputText.get(0).asText().trim();
        }
    }
}
