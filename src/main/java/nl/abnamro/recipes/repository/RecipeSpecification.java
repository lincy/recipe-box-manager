package nl.abnamro.recipes.repository;

import nl.abnamro.recipes.dto.RecipeSearchCriteria;
import nl.abnamro.recipes.entity.Recipe;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.SetJoin;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class RecipeSpecification {
    private RecipeSpecification() { }

    public static Specification<Recipe> matching(RecipeSearchCriteria criteria) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (criteria.vegetarian() != null) {
                predicates.add(cb.equal(root.get("vegetarian"), criteria.vegetarian()));
            }
            if (criteria.servings() != null) {
                predicates.add(cb.equal(root.get("servings"), criteria.servings()));
            }

            List<String> include = normalize(criteria.includeIngredients());
            if (!include.isEmpty()) predicates.add(ingredientExists(root, query, cb, include));

            List<String> exclude = normalize(criteria.excludeIngredients());
            if (!exclude.isEmpty()) predicates.add(cb.not(ingredientExists(root, query, cb, exclude)));

            if (criteria.instructionSearch() != null && !criteria.instructionSearch().isBlank()) {
                String text = criteria.instructionSearch().trim().toLowerCase(Locale.ROOT);
                String pattern = "%" + text.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%";
                predicates.add(cb.like(cb.lower(root.get("instructions")), pattern, '\\'));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }

    private static Predicate ingredientExists(Root<Recipe> root, CriteriaQuery<?> query, CriteriaBuilder cb,
                                              List<String> ingredients) {
        var subquery = query.subquery(Integer.class);
        Root<Recipe> correlated = subquery.correlate(root);
        SetJoin<Recipe, String> ingredient = correlated.joinSet("ingredients");
        subquery.select(cb.literal(1)).where(cb.lower(ingredient).in(ingredients));
        return cb.exists(subquery);
    }

    private static List<String> normalize(List<String> values) {
        if (values == null) return List.of();
        return values.stream().map(value -> value.trim().toLowerCase(Locale.ROOT))
                .filter(value -> !value.isEmpty()).distinct().toList();
    }
}
