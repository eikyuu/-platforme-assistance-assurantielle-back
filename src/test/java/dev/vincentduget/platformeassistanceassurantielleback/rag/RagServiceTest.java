package dev.vincentduget.platformeassistanceassurantielleback.rag;

import dev.vincentduget.platformeassistanceassurantielleback.rag.dto.AnswerResponse;
import dev.vincentduget.platformeassistanceassurantielleback.rag.service.RagService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.vectorstore.VectorStore;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

/**
 * Test unitaire du service RAG.
 * Le ChatClient est mocké avec RETURNS_DEEP_STUBS pour permettre
 * le chaînage fluide (prompt().user().advisors().call().content())
 * sans instancier d'infrastructure réelle.
 */
@ExtendWith(MockitoExtension.class)
class RagServiceTest {

    @Mock(answer = Answers.RETURNS_DEEP_STUBS)
    ChatClient chatClient;

    @Mock
    VectorStore vectorStore;

    @InjectMocks
    RagService ragService;

    @Test
    void ask_retourneReponseGenereeParOllama() {
        // Cast explicite pour lever l'ambiguïté entre advisors(Advisor...) et advisors(List<Advisor>)
        when(chatClient.prompt()
                .user(anyString())
                .advisors((Advisor[]) any())
                .call()
                .content()
        ).thenReturn("Votre assurance couvre les dommages matériels.");

        AnswerResponse response = ragService.ask("Que couvre mon assurance ?");

        assertThat(response.answer()).isEqualTo("Votre assurance couvre les dommages matériels.");
    }
}
