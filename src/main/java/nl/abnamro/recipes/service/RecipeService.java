package nl.abnamro.recipes.service;

import nl.abnamro.recipes.dto.RecipeRequest;
import nl.abnamro.recipes.dto.RecipeResponse;
import nl.abnamro.recipes.dto.RecipeSearchCriteria;
import nl.abnamro.recipes.entity.Recipe;
import nl.abnamro.recipes.exception.DuplicateRecipeException;
import nl.abnamro.recipes.exception.RecipeNotFoundException;
import nl.abnamro.recipes.mapper.RecipeMapper;
import nl.abnamro.recipes.repository.RecipeRepository;
import nl.abnamro.recipes.repository.RecipeSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class RecipeService {
    private final RecipeRepository recipeRepository;
    private final RecipeMapper recipeMapper;

    public RecipeService(RecipeRepository recipeRepository, RecipeMapper recipeMapper) {
        this.recipeRepository = recipeRepository;
        this.recipeMapper = recipeMapper;
    }

    public RecipeResponse create(RecipeRequest request) {
        String normalizedName = request.name().trim();
        if (recipeRepository.existsByNameIgnoreCase(normalizedName)) {
            throw new DuplicateRecipeException(normalizedName);
        }

        return recipeMapper.toResponse(recipeRepository.save(recipeMapper.toEntity(request)));
    }

    @Transactional(readOnly = true)
    public RecipeResponse get(Long id) {
        return recipeMapper.toResponse(find(id));
    }

    public RecipeResponse update(Long id, RecipeRequest request) {
        Recipe existingRecipe = recipeRepository.findById(id)
                .orElseThrow(() -> new RecipeNotFoundException(id));

        String normalizedName = request.name().trim();
        if (recipeRepository.existsByNameIgnoreCaseAndIdNot(normalizedName, id)) {
            throw new DuplicateRecipeException(normalizedName);
        }

        recipeMapper.updateEntity(existingRecipe, recipeMapper.toEntity(request));

        return recipeMapper.toResponse(recipeRepository.save(existingRecipe));
    }

    public void delete(Long id) {
        recipeRepository.delete(find(id));
    }

    @Transactional(readOnly = true)
    public Page<RecipeResponse> search(RecipeSearchCriteria criteria, Pageable pageable) {
        return recipeRepository.findAll(RecipeSpecification.matching(criteria), pageable).map(recipeMapper::toResponse);
    }

    private Recipe find(Long id) {
        return recipeRepository.findById(id).orElseThrow(() -> new RecipeNotFoundException(id));
    }
}
