package shop.collector.moderation.controle;

import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Règles de contrôle réglables sans recompiler (hypothèses du POC, à confirmer avec la MOA).
 *
 * @param longueurMinDescription nombre minimal de caractères de la description
 * @param motsInterdits          mots qui signalent une contrefaçon ou un objet interdit
 * @param prixMax                prix au-delà duquel l'article part en contrôle manuel (v2), refusé en v1
 */
@ConfigurationProperties("moderation.regles")
public record ReglesProperties(int longueurMinDescription, List<String> motsInterdits, double prixMax) {
}
