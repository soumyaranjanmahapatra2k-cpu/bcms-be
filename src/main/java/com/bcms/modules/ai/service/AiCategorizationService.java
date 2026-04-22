package com.bcms.modules.ai.service;

import com.bcms.modules.masterdata.entity.IdeaCategory;
import com.bcms.modules.masterdata.repository.IdeaCategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Lightweight rule-based AI categorization. Production deployments would swap
 * this with an embedding-based classifier; the service interface stays stable.
 */
@Service
@RequiredArgsConstructor
public class AiCategorizationService {

    private final IdeaCategoryRepository categoryRepo;

    public record Suggestion(String categoryId, String categoryName, int confidence, List<String> matchedKeywords) {}

    public List<Suggestion> suggest(String title, String summary) {
        String text = ((title == null ? "" : title) + " " + (summary == null ? "" : summary)).toLowerCase();
        List<Suggestion> out = new ArrayList<>();
        for (IdeaCategory cat : categoryRepo.findByActiveFlagTrueOrderByCategoryName()) {
            if (cat.getKeywords() == null || cat.getKeywords().isBlank()) continue;
            List<String> matched = new ArrayList<>();
            for (String kw : cat.getKeywords().toLowerCase().split(",")) {
                String k = kw.trim();
                if (!k.isEmpty() && text.contains(k)) matched.add(k);
            }
            if (!matched.isEmpty()) {
                int conf = Math.min(99, 40 + matched.size() * 15);
                out.add(new Suggestion(cat.getCategoryId(), cat.getCategoryName(), conf, matched));
            }
        }
        out.sort(Comparator.comparingInt(Suggestion::confidence).reversed());
        return out.size() > 5 ? out.subList(0, 5) : out;
    }
}
