package shop.collector.moderation.controle;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "decision")
public class Decision {

    @Id
    @Column(name = "article_id")
    private UUID articleId;

    @Column(name = "vendeur_id", nullable = false)
    private String vendeurId;

    @Column(nullable = false)
    private boolean publie;

    @Column(length = 2000)
    private String motifs;

    @Column(name = "decide_le", nullable = false)
    private Instant decideLe;

    protected Decision() {
    }

    public Decision(UUID articleId, String vendeurId, List<String> motifs, Instant decideLe) {
        this.articleId = articleId;
        this.vendeurId = vendeurId;
        this.publie = motifs.isEmpty();
        this.motifs = motifs.isEmpty() ? null : String.join(" | ", motifs);
        this.decideLe = decideLe;
    }

    public UUID getArticleId() {
        return articleId;
    }

    public String getVendeurId() {
        return vendeurId;
    }

    public boolean isPublie() {
        return publie;
    }

    public List<String> getMotifs() {
        return motifs == null ? List.of() : List.of(motifs.split(" \\| "));
    }

    public Instant getDecideLe() {
        return decideLe;
    }
}
