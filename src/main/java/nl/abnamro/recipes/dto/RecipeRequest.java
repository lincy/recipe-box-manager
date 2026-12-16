package nl.abnamro.recipes.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

public record RecipeRequest(
        @NotBlank @Size(max = 160) String name,
        boolean vegetarian,
        @Positive int servings,
        @NotEmpty List<@NotBlank @Size(max = 120) String> ingredients,
        @NotBlank @Size(max = 10000) String instructions
) {
}
