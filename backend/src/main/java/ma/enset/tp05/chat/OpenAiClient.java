package ma.enset.tp05.chat;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class OpenAiClient {

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${tp05.openai.api-key}")
    private String apiKey;

    @Value("${tp05.openai.model}")
    private String chatModel;

    @Value("${tp05.openai.embedding-model}")
    private String embeddingModel;

    public boolean isConfigured() {
        return apiKey != null && !apiKey.isBlank();
    }

    public double[] embed(String text) {
        Map<String, Object> body = Map.of(
                "model", embeddingModel,
                "input", text
        );
        JsonNode response = post("/embeddings", body);
        JsonNode embedding = response.path("data").get(0).path("embedding");
        double[] vector = new double[embedding.size()];
        for (int i = 0; i < embedding.size(); i++) {
            vector[i] = embedding.get(i).asDouble();
        }
        return vector;
    }

    public String chat(String systemPrompt, String userMessage) {
        Map<String, Object> body = new HashMap<>();
        body.put("model", chatModel);
        body.put("messages", List.of(
                Map.of("role", "system", "content", systemPrompt),
                Map.of("role", "user", "content", userMessage)
        ));
        JsonNode response = post("/chat/completions", body);
        return response.path("choices").get(0).path("message").path("content").asText();
    }

    private JsonNode post(String path, Map<String, Object> body) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
        ResponseEntity<String> response = restTemplate.exchange(
                "https://api.openai.com/v1" + path,
                HttpMethod.POST,
                entity,
                String.class
        );
        try {
            return objectMapper.readTree(response.getBody());
        } catch (Exception e) {
            throw new IllegalStateException("Reponse OpenAI invalide", e);
        }
    }
}
