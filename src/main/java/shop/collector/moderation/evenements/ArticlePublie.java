package shop.collector.moderation.evenements;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Événement publié sur article.publie : l'article a passé le contrôle et peut entrer au catalogue. */
public record ArticlePublie(
    UUID articleId,
    String vendeurId,
    UUID categorieId,
    String categorie,
    String titre,
    String description,
    BigDecimal prix,
    BigDecimal fraisPort,
    List<String> photos,
    Instant publieLe) {

    public static ArticlePublie de(ArticleSoumis a, Instant le) {
        return new ArticlePublie(a.articleId(), a.vendeurId(), a.categorieId(), a.categorie(), a.titre(),
            a.description(), a.prix(), a.fraisPort(), a.photos(), le);
    }
}
