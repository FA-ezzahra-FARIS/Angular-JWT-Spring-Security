package ma.enset.tp05.chat;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.enset.tp05.exceptions.BusinessException;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class RagService {

    private final OpenAiClient openAiClient;
    private final List<KnowledgeChunk> knowledgeBase = new ArrayList<>();

    @PostConstruct
    public void init() {
        if (!openAiClient.isConfigured()) {
            log.warn("OpenAI API key non configuree - le chatbot RAG fonctionnera en mode limite");
            return;
        }
        try {
            String content = new ClassPathResource("rag/knowledge.txt")
                    .getContentAsString(StandardCharsets.UTF_8);
            String[] chunks = content.split("\n\n");
            for (String chunk : chunks) {
                if (!chunk.isBlank()) {
                    knowledgeBase.add(new KnowledgeChunk(chunk.trim(), openAiClient.embed(chunk.trim())));
                }
            }
            log.info("Base de connaissances RAG chargee: {} chunks", knowledgeBase.size());
        } catch (IOException e) {
            log.error("Impossible de charger la base RAG", e);
        }
    }

    public String ask(String question) {
        if (!openAiClient.isConfigured()) {
            return "Le chatbot AI n'est pas configure. Definissez OPENAI_API_KEY dans application-local.properties.";
        }
        List<KnowledgeChunk> relevant = retrieve(question, 3);
        String context = relevant.stream()
                .map(KnowledgeChunk::text)
                .reduce((a, b) -> a + "\n---\n" + b)
                .orElse("Aucun contexte disponible");

        String systemPrompt = """
                Tu es un assistant bancaire expert pour l'application TP05 Banking.
                Reponds en francais de maniere claire et concise.
                Utilise uniquement le contexte fourni et tes connaissances bancaires generales.
                Si tu ne sais pas, dis-le honnetement.

                Contexte:
                %s
                """.formatted(context);

        try {
            return openAiClient.chat(systemPrompt, question);
        } catch (Exception e) {
            throw new BusinessException("Erreur lors de la generation de la reponse AI: " + e.getMessage());
        }
    }

    private List<KnowledgeChunk> retrieve(String question, int topK) {
        if (knowledgeBase.isEmpty()) {
            return List.of();
        }
        double[] queryVector = openAiClient.embed(question);
        return knowledgeBase.stream()
                .sorted(Comparator.comparingDouble(chunk -> -cosineSimilarity(queryVector, chunk.embedding())))
                .limit(topK)
                .toList();
    }

    private double cosineSimilarity(double[] a, double[] b) {
        double dot = 0, normA = 0, normB = 0;
        for (int i = 0; i < a.length; i++) {
            dot += a[i] * b[i];
            normA += a[i] * a[i];
            normB += b[i] * b[i];
        }
        return dot / (Math.sqrt(normA) * Math.sqrt(normB));
    }

    private record KnowledgeChunk(String text, double[] embedding) {}
}
