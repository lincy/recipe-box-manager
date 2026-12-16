package nl.abnamro.recipes.dto;

import java.util.List;

public record RecipeSearchCriteria(Boolean vegetarian,
                                   Integer servings,
                                   List<String> includeIngredients,
                                   List<String> excludeIngredients,
                                   String instructionSearch) {
}
