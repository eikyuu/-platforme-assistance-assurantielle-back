package dev.vincentduget.platformeassistanceassurantielleback.rag.service;

import dev.vincentduget.platformeassistanceassurantielleback.rag.dto.AnswerResponse;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.stereotype.Service;

/**
 * Pipeline RAG (Retrieval-Augmented Generation).
 * Pour chaque question :
 * 1. QuestionAnswerAdvisor recherche dans pgvector les chunks les plus proches (similarité cosinus)
 * 2. Ces chunks sont injectés comme contexte dans le prompt envoyé à Ollama
 * 3. Ollama génère une réponse ancrée sur les documents de l'utilisateur
 */
@Service
public class RagService {

    private final ChatClient chatClient;
    private final VectorStore vectorStore;

    public RagService(ChatClient chatClient, VectorStore vectorStore) {
        this.chatClient = chatClient;
        this.vectorStore = vectorStore;
    }

    public AnswerResponse ask(String question) {
        String answer = chatClient.prompt()
                .user(question)
                .advisors(QuestionAnswerAdvisor.builder(vectorStore).build())
                .call()
                .content();
        return new AnswerResponse(answer);
    }
}
