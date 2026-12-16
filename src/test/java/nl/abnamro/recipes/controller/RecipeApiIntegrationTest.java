package nl.abnamro.recipes.controller;

import nl.abnamro.recipes.repository.RecipeRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import tools.jackson.databind.json.JsonMapper;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class RecipeApiIntegrationTest {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16-alpine");

    @Autowired
    MockMvc mockMvc;

    @Autowired
    RecipeRepository repository;

    @BeforeEach
    void cleanDatabase() {
        repository.deleteAll();
    }

    @Test
    void supportsRecipeCrudLifecycle() throws Exception {
        String body = """
                {"name":"Potato bake","vegetarian":true,"servings":4,
                 "ingredients":["potatoes","cheese"],"instructions":"Bake in oven until golden."}
                """;
        String created = mockMvc.perform(post("/api/v1/recipes").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Potato bake"))
                .andReturn().getResponse().getContentAsString();
        long id = JsonMapper.builder().build()
                .readTree(created).get("id").asLong();

        mockMvc.perform(get("/api/v1/recipes/{id}", id))
                .andExpect(status().isOk()).andExpect(jsonPath("$.servings").value(4));

        String updated = """
                {"name":"Updated bake","vegetarian":true,"servings":2,
                 "ingredients":["potatoes"],"instructions":"Roast in oven."}
                """;
        mockMvc.perform(put("/api/v1/recipes/{id}", id).contentType(MediaType.APPLICATION_JSON).content(updated))
                .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Updated bake"));

        mockMvc.perform(delete("/api/v1/recipes/{id}", id)).andExpect(status().isNoContent());
        mockMvc.perform(get("/api/v1/recipes/{id}", id)).andExpect(status().isNotFound());
    }

    @Test
    void combinesVegetarianServingsIngredientAndInstructionFilters() throws Exception {
        create("Potato soup", true, 4, "potatoes, onion", "Simmer on the stove.");
        create("Oven potato gratin", true, 4, "potatoes, cheese", "Bake in oven until brown.");
        create("Salmon bake", false, 4, "salmon, potatoes", "Bake in oven.");

        mockMvc.perform(get("/api/v1/recipes")
                        .param("vegetarian", "true")
                        .param("servings", "4")
                        .param("includeIngredients", "potatoes")
                        .param("excludeIngredients", "salmon")
                        .param("instructionSearch", "OVEN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].name").value("Oven potato gratin"));
    }

    @Test
    void rejectsDuplicateRecipeNamesOnCreateAndUpdate() throws Exception {
        create("Potato bake", true, 4, "potatoes", "Bake in oven.");
        long secondRecipeId = create("Broccoli soup", true, 2, "broccoli", "Simmer on the stove.");

        String duplicate = """
                {"name":" POTATO BAKE ","vegetarian":true,"servings":4,
                 "ingredients":["potatoes"],"instructions":"Bake in oven."}
                """;
        mockMvc.perform(post("/api/v1/recipes").contentType(MediaType.APPLICATION_JSON).content(duplicate))
                .andExpect(status().isConflict());

        mockMvc.perform(put("/api/v1/recipes/{id}", secondRecipeId)
                        .contentType(MediaType.APPLICATION_JSON).content(duplicate))
                .andExpect(status().isConflict());
    }

    @Test
    void rejectsInvalidRecipeAndDocumentsApi() throws Exception {
        mockMvc.perform(post("/api/v1/recipes").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"vegetarian\":true,\"servings\":0,\"ingredients\":[],\"instructions\":\"\"}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/v3/api-docs")).andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(containsString("/api/v1/recipes")));
    }

    private long create(String name, boolean vegetarian, int servings, String ingredients, String instructions) throws Exception {
        String ingredientJson = java.util.Arrays.stream(ingredients.split(", "))
                .map(value -> "\"" + value + "\"").collect(java.util.stream.Collectors.joining(","));
        String body = "{\"name\":\"" + name + "\",\"vegetarian\":" + vegetarian + ",\"servings\":" + servings
                + ",\"ingredients\":[" + ingredientJson + "],\"instructions\":\"" + instructions + "\"}";
        String created = mockMvc.perform(post("/api/v1/recipes").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonMapper.builder().build()
                .readTree(created).get("id").asLong();
    }
}
