package com.tonywww.foodindustrial.content.recipes.food;

import com.tonywww.foodindustrial.core.Tier;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/** Earliest tiers for a set of recipes. Only known sources can start a route, including a recycling loop. */
final class FoodRoutes {
    /** One list of alternatives per input or catalyst. Outputs sharing the same lowest device run together. */
    record Step(String id, Tier base, List<List<String>> needs, List<String> makes) {
    }

    private final Map<String, List<Step>> producers = new HashMap<>();
    private final Map<String, Tier> tiers = new HashMap<>();
    private final Map<String, String> via = new HashMap<>();

    FoodRoutes(List<Step> steps, Set<String> sources) {
        sources.forEach(id -> tiers.put(id, Tier.T0));
        for (Step step : steps) {
            for (String output : step.makes()) {
                producers.computeIfAbsent(output, key -> new ArrayList<>()).add(step);
            }
        }
        boolean changed;
        do {
            changed = false;
            for (Step step : steps) {
                Tier at = earliest(step);
                if (at == null) {
                    continue;
                }
                for (String product : step.makes()) {
                    Tier known = tiers.get(product);
                    if (known == null || !at.atLeast(known)) {
                        tiers.put(product, at);
                        via.put(product, step.id());
                        changed = true;
                    }
                }
            }
        } while (changed);
    }

    @Nullable
    Tier tier(String id) {
        String ref = id.startsWith("fluid:") ? id.substring("fluid:".length()) : id;
        if (ref.startsWith("minecraft:") || ref.startsWith("#minecraft:")) {
            return Tier.T0;
        }
        return tiers.get(id);
    }

    boolean hasRecipe(String id) {
        return producers.containsKey(id);
    }

    /** The step that makes {@code id} at its earliest tier, or {@code null} when it cannot be made. */
    @Nullable
    String via(String id) {
        return via.get(id);
    }

    @Nullable
    private Tier earliest(Step step) {
        Tier at = step.base();
        for (List<String> alternatives : step.needs()) {
            Tier best = best(alternatives);
            if (best == null) {
                return null;
            }
            if (best.atLeast(at)) {
                at = best;
            }
        }
        return at;
    }

    @Nullable
    private Tier best(List<String> alternatives) {
        Tier best = null;
        for (String id : alternatives) {
            Tier candidate = tier(id);
            if (candidate != null && (best == null || !candidate.atLeast(best))) {
                best = candidate;
                if (best == Tier.T0) {
                    break;
                }
            }
        }
        return best;
    }

    /** Look through packaging and intermediate steps to the unavailable inputs. Visit each node once. */
    String explanation(String product) {
        if (tier(product) != null) {
            return via.getOrDefault(product, "直接取得");
        }
        if (!hasRecipe(product)) {
            return "（没有配方）";
        }
        Set<String> lacking = lacking(product);
        return lacking.isEmpty() ? "（缺少起始来源）" : String.join(" / ", lacking).replace("|", "\\|");
    }

    /**
     * The unavailable inputs without a recipe found along the routes of {@code product} (the missing items of
     * {@link #explanation}); {@code product} itself when it has no recipe, empty when it can be made.
     */
    Set<String> lacking(String product) {
        Set<String> lacking = new TreeSet<>();
        if (tier(product) != null) {
            return lacking;
        }
        Set<String> seen = new HashSet<>();
        ArrayDeque<String> pending = new ArrayDeque<>();
        pending.add(product);
        while (!pending.isEmpty()) {
            String id = pending.remove();
            if (!seen.add(id)) {
                continue;
            }
            if (!hasRecipe(id)) {
                lacking.add(id);
                continue;
            }
            for (Step step : producers.get(id)) {
                for (List<String> alternatives : step.needs()) {
                    if (best(alternatives) == null) {
                        pending.addAll(alternatives);
                    }
                }
            }
        }
        return lacking;
    }
}
