package shop.collector.moderation.controle;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Back-office : l'administrateur consulte les dernières décisions du contrôle automatique. */
@RestController
@RequestMapping("/api/moderation/decisions")
public class DecisionController {

    public record DecisionVue(UUID articleId, boolean publie, List<String> motifs, Instant decideLe) {
    }

    private final DecisionRepository decisions;

    public DecisionController(DecisionRepository decisions) {
        this.decisions = decisions;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public List<DecisionVue> dernieres() {
        return decisions.findTop100ByOrderByDecideLeDesc().stream()
            .map(d -> new DecisionVue(d.getArticleId(), d.isPublie(), d.getMotifs(), d.getDecideLe()))
            .toList();
    }
}
