package nl.abnamro.recipes.controller;

import nl.abnamro.recipes.dto.RecipeRequest;
import nl.abnamro.recipes.dto.RecipeResponse;
import nl.abnamro.recipes.dto.RecipeSearchCriteria;
import nl.abnamro.recipes.service.RecipeService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@RestController
@Validated
@RequestMapping("/api/v1/recipes")
@Tag(name = "Recipes", description = "Create, retrieve, update, delete, and filter recipes")
public class RecipeController {
    private final RecipeService service;

    public RecipeController(RecipeService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a recipe")
    public RecipeResponse create(@Valid @RequestBody RecipeRequest request) {
        return service.create(request);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Fetch a recipe by ID")
    public RecipeResponse get(@PathVariable @Positive Long id) {
        return service.get(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Replace a recipe")
    public RecipeResponse update(@PathVariable @Positive Long id, @Valid @RequestBody RecipeRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a recipe")
    public void delete(@PathVariable @Positive Long id) {
        service.delete(id);
    }

    @GetMapping
    @Operation(summary = "Search recipes", description = "Filters combine with AND. includeIngredients matches any listed ingredient; excludeIngredients removes recipes containing any listed ingredient.")
    public Page<RecipeResponse> search(
            @Parameter(description = "Filter on vegetarian status") @RequestParam(required = false) Boolean vegetarian,
            @Parameter(description = "Exact number of servings") @RequestParam(required = false) @Positive Integer servings,
            @Parameter(description = "Comma-separated ingredient names; matches any listed ingredient") @RequestParam(required = false) List<String> includeIngredients,
            @Parameter(description = "Comma-separated ingredient names to exclude") @RequestParam(required = false) List<String> excludeIngredients,
            @Parameter(description = "Case-insensitive text contained in the instructions") @RequestParam(required = false) String instructionSearch,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        int boundedSize = Math.min(Math.max(size, 1), 100);
        int boundedPage = Math.max(page, 0);

        RecipeSearchCriteria criteria = new RecipeSearchCriteria(vegetarian, servings, includeIngredients,
                excludeIngredients, instructionSearch);
        return service.search(criteria, PageRequest.of(boundedPage, boundedSize, Sort.by("id").ascending()));
    }
}
