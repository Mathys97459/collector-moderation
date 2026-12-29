package shop.collector.moderation.controle;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import shop.collector.moderation.evenements.ArticleSoumis;

/** Règles de l'US5, testées une par une sans démarrer l'application. */
class ReglesModerationTest {

    private final ReglesModeration regles = new ReglesModeration(
        new ReglesProperties(30, List.of("contrefaçon", "réplique", "faux"), 100_000));

    private static ArticleSoumis article(String titre, String description, String prix, List<String> photos) {
        return new ArticleSoumis(UUID.randomUUID(), "v-1", UUID.randomUUID(), "Vinyles", titre, description,
            new BigDecimal(prix), new BigDecimal("5.00"), photos, Instant.now());
    }

    private static ArticleSoumis conforme() {
        return article("Vinyle Pink Floyd 1973", "Pressage original, pochette en très bon état, sans rayure.",
            "120.00", List.of("https://img.collector.test/1.jpg"));
    }

    @Test
    void unArticleConformeNaAucunMotifDeRejet() {
        assertThat(regles.motifsDeRejet(conforme())).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-5", "100000.01"})
    void unPrixNulNegatifOuHorsPlafondEstRejete(String prix) {
        ArticleSoumis a = conforme();
        assertThat(regles.motifsDeRejet(article(a.titre(), a.description(), prix, a.photos())))
            .singleElement().asString().contains("prix");
    }

    @Test
    void uneDescriptionTropCourteEstRejetee() {
        assertThat(regles.motifsDeRejet(article("Vinyle", "Très bon état", "10", List.of("https://i.test/1.jpg"))))
            .containsExactly("La description doit compter au moins 30 caractères");
    }

    @Test
    void unArticleSansPhotoEstRejete() {
        ArticleSoumis a = conforme();
        assertThat(regles.motifsDeRejet(article(a.titre(), a.description(), "10", List.of())))
            .containsExactly("Au moins une photo est obligatoire");
    }

    @ParameterizedTest
    @ValueSource(strings = {"Réplique du casque", "REPLIQUE du casque", "Superbe faux Rolex"})
    void unMotInterditEstRepereSansTenirCompteDesAccentsNiDeLaCasse(String titre) {
        ArticleSoumis a = conforme();
        assertThat(regles.motifsDeRejet(article(titre, a.description(), "10", a.photos())))
            .singleElement().asString().startsWith("Le texte contient un terme interdit");
    }

    @Test
    void unMotInterditNEstPasRepereALInterieurDUnAutreMot() {
        ArticleSoumis a = conforme();
        assertThat(regles.motifsDeRejet(article("Lot de faussets anciens", a.description(), "10", a.photos()))).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {"Écrivez-moi à jean.dupont@mail.fr pour négocier", "Appelez le 06 12 34 56 78 pour négocier"})
    void lesCoordonneesSontInterdites(String description) {
        ArticleSoumis a = conforme();
        assertThat(regles.motifsDeRejet(article(a.titre(), description + " en direct, merci", "10", a.photos())))
            .contains("Les coordonnées personnelles (email, téléphone) sont interdites dans l'annonce");
    }

    @Test
    void plusieursReglesVioleesDonnentPlusieursMotifs() {
        assertThat(regles.motifsDeRejet(article("Copie", "Court", "0", List.of()))).hasSize(3);
    }
}
