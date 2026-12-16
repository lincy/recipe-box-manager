package nl.abnamro.recipes.dto;

import java.util.Set;

public record RecipeResponse(Long id,
                             String name,
                             boolean vegetarian,
                             int servings,
                             Set<String> ingredients,
                             String instructions) {
}
