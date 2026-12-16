package nl.abnamro.recipes.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "recipes")
public class Recipe {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 160)
    @Column(nullable = false, length = 160)
    private String name;

    @Column(nullable = false)
    private boolean vegetarian;

    @Positive
    @Column(nullable = false)
    private int servings;

    @NotEmpty
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "recipe_ingredients", joinColumns = @JoinColumn(name = "recipe_id"))
    @Column(name = "ingredient", nullable = false, length = 120)
    private Set<String> ingredients = new LinkedHashSet<>();

    @NotBlank
    @Size(max = 10000)
    @Column(nullable = false, length = 10000)
    private String instructions;

    protected Recipe() {
    }

    public Recipe(String name, boolean vegetarian, int servings, Set<String> ingredients, String instructions) {
        this.name = name;
        this.vegetarian = vegetarian;
        this.servings = servings;
        this.ingredients = new LinkedHashSet<>(ingredients);
        this.instructions = instructions;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public boolean isVegetarian() {
        return vegetarian;
    }

    public int getServings() {
        return servings;
    }

    public Set<String> getIngredients() {
        return new LinkedHashSet<>(ingredients);
    }

    public String getInstructions() {
        return instructions;
    }

    public void update(String name, boolean vegetarian, int servings, Set<String> ingredients, String instructions) {
        this.name = name;
        this.vegetarian = vegetarian;
        this.servings = servings;
        this.ingredients = new LinkedHashSet<>(ingredients);
        this.instructions = instructions;
    }
}
