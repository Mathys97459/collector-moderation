package shop.collector.moderation.controle;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.test.web.servlet.MockMvc;

import com.jayway.jsonpath.JsonPath;

import shop.collector.moderation.EcouteKafka;
import shop.collector.moderation.EnvoiKafka;
import shop.collector.moderation.Jetons;
import shop.collector.moderation.TestDeService;
import shop.collector.moderation.evenements.Topics;

/** Critères d'acceptation de l'US5 (Mathys97459/collector-app#12), de bout en bout par Kafka. */
@TestDeService
class ControleAutomatiqueTest {

    @Autowired
    EmbeddedKafkaBroker broker;

    @Autowired
    DecisionRepository decisions;

    @Autowired
    MockMvc mvc;

    private static String soumis(UUID id, String description, String prix) {
        return """
            {"articleId":"%s","vendeurId":"v-1","categorieId":"%s","categorie":"Vinyles","titre":"Vinyle Pink Floyd 1973",
             "description":"%s","prix":%s,"fraisPort":6.5,"photos":["https://img.collector.test/1.jpg"],
             "soumisLe":"2026-12-29T10:00:00Z"}""".formatted(id, UUID.randomUUID(), description, prix);
    }

    @Test
    void unArticleConformeEstPublie() throws Exception {
        UUID id = UUID.randomUUID();
        EnvoiKafka.envoyer(broker, Topics.ARTICLE_SOUMIS, id.toString(),
            soumis(id, "Pressage original, pochette en très bon état, sans rayure.", "120"));

        String publie = EcouteKafka.attendre(broker, Topics.ARTICLE_PUBLIE, id.toString()).orElseThrow();
        assertThat(JsonPath.<String>read(publie, "$.categorie")).isEqualTo("Vinyles");
        assertThat(JsonPath.<String>read(publie, "$.publieLe")).isNotBlank();
    }

    @Test
    void unArticleNonConformeEstRejeteAvecSesMotifs() throws Exception {
        UUID id = UUID.randomUUID();
        EnvoiKafka.envoyer(broker, Topics.ARTICLE_SOUMIS, id.toString(), soumis(id, "Bon état", "0"));

        String rejete = EcouteKafka.attendre(broker, Topics.ARTICLE_REJETE, id.toString()).orElseThrow();
        assertThat(JsonPath.<List<String>>read(rejete, "$.motifs")).hasSize(2);
    }

    @Test
    void unEvenementRejoueNeProduitPasDeSecondeDecision() throws Exception {
        UUID id = UUID.randomUUID();
        String message = soumis(id, "Pressage original, pochette en très bon état, sans rayure.", "50");
        EnvoiKafka.envoyer(broker, Topics.ARTICLE_SOUMIS, id.toString(), message);
        await().atMost(Duration.ofSeconds(15)).until(() -> decisions.existsById(id));
        var premiere = decisions.findById(id).orElseThrow().getDecideLe();

        EnvoiKafka.envoyer(broker, Topics.ARTICLE_SOUMIS, id.toString(), message);
        Thread.sleep(1500);

        assertThat(decisions.findById(id).orElseThrow().getDecideLe()).isEqualTo(premiere);
    }

    @Test
    void seulLAdministrateurConsulteLesDecisions() throws Exception {
        mvc.perform(get("/api/moderation/decisions").with(Jetons.vendeur("v-1"))).andExpect(status().isForbidden());
        mvc.perform(get("/api/moderation/decisions").with(Jetons.admin()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray());
    }
}
