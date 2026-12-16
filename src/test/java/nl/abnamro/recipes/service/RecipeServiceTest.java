package nl.abnamro.recipes.service;

import nl.abnamro.recipes.dto.RecipeRequest;
import nl.abnamro.recipes.dto.RecipeResponse;
import nl.abnamro.recipes.entity.Recipe;
import nl.abnamro.recipes.exception.DuplicateRecipeException;
import nl.abnamro.recipes.exception.RecipeNotFoundException;
import nl.abnamro.recipes.mapper.RecipeMapper;
import nl.abnamro.recipes.repository.RecipeRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RecipeServiceTest {

    @Mock
    RecipeRepository repository;

    @org.junit.jupiter.api.BeforeEach
    void setUp() {
        service = new RecipeService(repository, new RecipeMapper());
    }

    RecipeService service;

    @Test
    void createTrimsFieldsAndRemovesDuplicateIngredients() {
        RecipeRequest request = new RecipeRequest("  Potato Bake  ", true, 4,
                List.of(" potatoes ", "cheese", "potatoes"), " Bake in oven ");
        when(repository.save(any(Recipe.class))).thenAnswer(invocation -> invocation.getArgument(0));

        RecipeResponse response = service.create(request);

        ArgumentCaptor<Recipe> captor = ArgumentCaptor.forClass(Recipe.class);
        verify(repository).save(captor.capture());
        assertEquals("Potato Bake", captor.getValue().getName());
        assertEquals("Bake in oven", captor.getValue().getInstructions());
        assertEquals(2, captor.getValue().getIngredients().size());
        assertEquals("Potato Bake", response.name());
    }

    @Test
    void getThrowsMeaningfulExceptionWhenRecipeDoesNotExist() {
        when(repository.findById(42L)).thenReturn(Optional.empty());
        RecipeNotFoundException exception = assertThrows(RecipeNotFoundException.class, () -> service.get(42L));
        assertEquals("Recipe with id 42 was not found", exception.getMessage());
    }

    @Test
    void createRejectsDuplicateNameIgnoringCaseAndWhitespace() {
        RecipeRequest request = new RecipeRequest("  POTATO Bake  ", true, 4,
                List.of("potatoes"), "Bake in oven");
        when(repository.existsByNameIgnoreCase("POTATO Bake")).thenReturn(true);

        assertThrows(DuplicateRecipeException.class, () -> service.create(request));

        verify(repository).existsByNameIgnoreCase("POTATO Bake");
        verify(repository, never()).save(any(Recipe.class));
    }

    @Test
    void updateRejectsNameUsedByAnotherRecipe() {
        RecipeRequest request = new RecipeRequest(" POTATO BAKE ", true, 4,
                List.of("potatoes"), "Bake in oven");
        when(repository.findById(7L)).thenReturn(Optional.of(
                new Recipe("Broccoli soup", true, 2, java.util.Set.of("broccoli"), "Simmer")));
        when(repository.existsByNameIgnoreCaseAndIdNot("POTATO BAKE", 7L)).thenReturn(true);

        assertThrows(DuplicateRecipeException.class, () -> service.update(7L, request));

        verify(repository).existsByNameIgnoreCaseAndIdNot("POTATO BAKE", 7L);
        verify(repository, never()).save(any(Recipe.class));
    }
}
