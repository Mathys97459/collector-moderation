package shop.collector.moderation.evenements;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Événement lu sur article.soumis (publié par le service articles). */
public record ArticleSoumis(
    UUID articleId,
    String vendeurId,
    UUID categorieId,
    String categorie,
    String titre,
    String description,
    BigDecimal prix,
    BigDecimal fraisPort,
    List<String> photos,
    Instant soumisLe) {
}
