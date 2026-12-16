package nl.abnamro.recipes.mapper;

import nl.abnamro.recipes.dto.RecipeRequest;
import nl.abnamro.recipes.dto.RecipeResponse;
import nl.abnamro.recipes.entity.Recipe;
import org.springframework.stereotype.Component;

import java.util.LinkedHashSet;

@Component
public class RecipeMapper {
    public Recipe toEntity(RecipeRequest request) {
        LinkedHashSet<String> ingredients = new LinkedHashSet<>();
        request.ingredients().stream()
                .map(String::trim)
                .filter(value -> !value.isEmpty())
                .forEach(ingredients::add);

        return new Recipe(request.name().trim(),
                request.vegetarian(),
                request.servings(),
                ingredients,
                request.instructions().trim());
    }

    public RecipeResponse toResponse(Recipe recipe) {
        return new RecipeResponse(
                recipe.getId(),
                recipe.getName(),
                recipe.isVegetarian(),
                recipe.getServings(),
                recipe.getIngredients(),
                recipe.getInstructions());
    }

    public void updateEntity(Recipe existingRecipe, Recipe updatedRecipe) {
        existingRecipe.update(
                updatedRecipe.getName(),
                updatedRecipe.isVegetarian(),
                updatedRecipe.getServings(),
                updatedRecipe.getIngredients(),
                updatedRecipe.getInstructions());
    }
}
