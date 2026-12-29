package shop.collector.moderation.controle;

import java.time.Instant;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import shop.collector.moderation.evenements.ArticlePublie;
import shop.collector.moderation.evenements.ArticleRejete;
import shop.collector.moderation.evenements.ArticleSoumis;
import shop.collector.moderation.evenements.PublieurEvenements;
import shop.collector.moderation.evenements.Topics;

/**
 * Consomme article.soumis, applique les règles et publie article.publie ou article.rejete.
 * Un article déjà décidé n'est pas recontrôlé : le rejeu d'un événement (redémarrage, rattrapage) est sans effet.
 */
@Component
public class ControleAutomatique {

    private static final Logger LOG = LoggerFactory.getLogger(ControleAutomatique.class);

    private final ReglesModeration regles;
    private final DecisionRepository decisions;
    private final PublieurEvenements evenements;

    public ControleAutomatique(ReglesModeration regles, DecisionRepository decisions, PublieurEvenements evenements) {
        this.regles = regles;
        this.decisions = decisions;
        this.evenements = evenements;
    }

    @KafkaListener(topics = Topics.ARTICLE_SOUMIS)
    @Transactional
    public void controler(String message) {
        ArticleSoumis article = evenements.lire(message, ArticleSoumis.class);
        if (decisions.existsById(article.articleId())) {
            LOG.info("Article {} déjà contrôlé, événement ignoré", article.articleId());
            return;
        }
        List<String> motifs = regles.motifsDeRejet(article);
        Instant maintenant = Instant.now();
        decisions.save(new Decision(article.articleId(), article.vendeurId(), motifs, maintenant));
        String cle = article.articleId().toString();
        if (motifs.isEmpty()) {
            evenements.publier(Topics.ARTICLE_PUBLIE, cle, ArticlePublie.de(article, maintenant));
            LOG.info("Article {} publié", article.articleId());
        } else {
            evenements.publier(Topics.ARTICLE_REJETE, cle,
                new ArticleRejete(article.articleId(), article.vendeurId(), motifs, maintenant));
            LOG.info("Article {} rejeté : {}", article.articleId(), motifs);
        }
    }
}
