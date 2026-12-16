package nl.abnamro.recipes.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class DuplicateRecipeException extends RuntimeException {

    public DuplicateRecipeException(String name) {
        super("A recipe with name '" + name + "' already exists.");
    }
}