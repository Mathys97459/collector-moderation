package shop.collector.moderation.evenements;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Événement publié sur article.rejete, avec les motifs affichés au vendeur. */
public record ArticleRejete(UUID articleId, String vendeurId, List<String> motifs, Instant rejeteLe) {
}
