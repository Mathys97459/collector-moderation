package shop.collector.moderation.controle;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

import org.springframework.stereotype.Component;

import shop.collector.moderation.evenements.ArticleSoumis;

/**
 * Contrôle automatique d'un article soumis (US5). Chaque règle violée ajoute un motif lisible par le vendeur.
 * Les coordonnées (email, téléphone) sont refusées : la vente doit rester sur la plateforme.
 */
@Component
public class ReglesModeration {

    private static final Pattern EMAIL = Pattern.compile("[\\w.+-]+@[\\w-]+\\.[\\w.]+");
    private static final Pattern TELEPHONE = Pattern.compile("(?:\\+33\\s?|0)[1-9](?:[\\s.-]?\\d{2}){4}");

    private final ReglesProperties regles;

    public ReglesModeration(ReglesProperties regles) {
        this.regles = regles;
    }

    public List<String> motifsDeRejet(ArticleSoumis a) {
        List<String> motifs = new ArrayList<>();
        if (a.prix() == null || a.prix().signum() <= 0) {
            motifs.add("Le prix doit être strictement positif");
        } else if (a.prix().compareTo(BigDecimal.valueOf(regles.prixMax())) > 0) {
            motifs.add("Le prix dépasse le plafond autorisé en v1");
        }
        if (a.fraisPort() == null || a.fraisPort().signum() < 0) {
            motifs.add("Les frais de port ne peuvent pas être négatifs");
        }
        String description = a.description() == null ? "" : a.description().strip();
        if (description.length() < regles.longueurMinDescription()) {
            motifs.add("La description doit compter au moins " + regles.longueurMinDescription() + " caractères");
        }
        if (a.photos() == null || a.photos().isEmpty()) {
            motifs.add("Au moins une photo est obligatoire");
        } else if (a.photos().stream().anyMatch(p -> p == null || !p.startsWith("https://"))) {
            motifs.add("Les photos doivent être servies en HTTPS");
        }
        String texte = normaliser((a.titre() == null ? "" : a.titre()) + " " + description);
        regles.motsInterdits().stream()
            .filter(mot -> Pattern.compile("\\b" + Pattern.quote(normaliser(mot)) + "\\b").matcher(texte).find())
            .findFirst()
            .ifPresent(mot -> motifs.add("Le texte contient un terme interdit : « " + mot + " »"));
        if (EMAIL.matcher(texte).find() || TELEPHONE.matcher(texte).find()) {
            motifs.add("Les coordonnées personnelles (email, téléphone) sont interdites dans l'annonce");
        }
        return motifs;
    }

    private static String normaliser(String texte) {
        return Normalizer.normalize(texte, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
    }
}
