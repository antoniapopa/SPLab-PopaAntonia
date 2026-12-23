package menu.api;

import menu.dto.CategoryRequest;
import menu.dto.DishItemRequest;
import menu.dto.DishRequest;
import menu.dto.MenuRequest;
import menu.exception.BadRequestException;
import menu.exception.NotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Teste de validare: aplicatia porneste complet (Spring + baza de date de test)
 * si verificam raspunsurile API-ului pentru date corecte si gresite.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class MenuApiValidationTest extends ApiTestSupport {

    private long menuId;
    private long categoryId;

    @BeforeEach
    void createMenuAndCategory() throws Exception {
        menuId = createAndGetId("/menus", new MenuRequest("Meniu de test"));
        categoryId = createAndGetId("/menus/" + menuId + "/categories", new CategoryRequest("Desert"));
    }

    // ---------- add: date corecte ----------

    @Test
    void createMenuReturns201WithNameAndNoCategories() throws Exception {
        postJson("/menus", new MenuRequest("Meniu nou"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Meniu nou"))
                .andExpect(jsonPath("$.categories", hasSize(0)));
    }

    @Test
    void addDishReturnsDishWithAllItems() throws Exception {
        DishRequest request = new DishRequest("Papanasi", "cu smantana", "/img/plate.svg", List.of("gluten", "oua"), 28.0);

        postJson("/categories/" + categoryId + "/dishes", request)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Papanasi"))
                .andExpect(jsonPath("$.items", hasSize(5)))
                .andExpect(jsonPath("$.items[*].type", contains("description", "photo", "allergen", "allergen", "price")))
                .andExpect(jsonPath("$.items[4].amount").value(28.0));
    }

    @Test
    void addDishItemReturnsTheNewItem() throws Exception {
        long dishId = createAndGetId("/categories/" + categoryId + "/dishes",
                new DishRequest("Clatite", null, null, null, 20.0));

        postJson("/dishes/" + dishId + "/items", new DishItemRequest("allergen", "Nuci"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.type").value("allergen"))
                .andExpect(jsonPath("$.allergen").value("nuci"));
    }

    @Test
    void addedDataIsSavedAndVisibleInView() throws Exception {
        long dishId = createAndGetId("/categories/" + categoryId + "/dishes",
                new DishRequest("Tort", "de ciocolata", null, List.of("lactoza"), 25.0));

        getJson("/menus/" + menuId)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.categories[0].name").value("Desert"))
                .andExpect(jsonPath("$.categories[0].dishes[0].name").value("Tort"));
        getJson("/categories/" + categoryId)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dishes", hasSize(1)));
        getJson("/dishes/" + dishId)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[?(@.type == 'allergen')].allergen", contains("lactoza")));
    }

    @Test
    void summaryReflectsAddedDishes() throws Exception {
        postJson("/categories/" + categoryId + "/dishes", new DishRequest("A", null, null, List.of("gluten"), 10.0));
        postJson("/categories/" + categoryId + "/dishes", new DishRequest("B", null, null, null, 30.0));

        getJson("/menus/" + menuId + "/summary")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.categoryCount").value(1))
                .andExpect(jsonPath("$.dishCount").value(2))
                .andExpect(jsonPath("$.minPrice").value(10.0))
                .andExpect(jsonPath("$.cheapestDish").value("A"))
                .andExpect(jsonPath("$.maxPrice").value(30.0))
                .andExpect(jsonPath("$.averagePrice").value(20.0))
                .andExpect(jsonPath("$.allergens", contains("gluten")))
                .andExpect(jsonPath("$.dishesWithoutAllergens").value(1));
    }

    // ---------- add: date gresite -> 400 ----------

    @Test
    void menuWithBlankNameIsRejected() throws Exception {
        postJson("/menus", new MenuRequest("  "))
                .andExpect(status().isBadRequest())
                .andExpect(result -> assertThat(result.getResolvedException()).isInstanceOf(BadRequestException.class));
    }

    @Test
    void menuWithoutBodyIsRejected() throws Exception {
        mockMvc.perform(post("/menus").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    void categoryWithoutNameIsRejected() throws Exception {
        postJson("/menus/" + menuId + "/categories", Map.of())
                .andExpect(status().isBadRequest());
    }

    @Test
    void dishWithoutPriceIsRejected() throws Exception {
        postJson("/categories/" + categoryId + "/dishes", Map.of("name", "Fara pret"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void dishWithNegativePriceIsRejected() throws Exception {
        postJson("/categories/" + categoryId + "/dishes", new DishRequest("X", null, null, null, -1.0))
                .andExpect(status().isBadRequest());
    }

    @Test
    void dishItemWithUnknownTypeIsRejected() throws Exception {
        long dishId = createAndGetId("/categories/" + categoryId + "/dishes", new DishRequest("X", null, null, null, 5.0));

        postJson("/dishes/" + dishId + "/items", new DishItemRequest("calorii", "300"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void dishItemWithTextPriceIsRejected() throws Exception {
        long dishId = createAndGetId("/categories/" + categoryId + "/dishes", new DishRequest("X", null, null, null, 5.0));

        postJson("/dishes/" + dishId + "/items", new DishItemRequest("price", "ieftin"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectedRequestDoesNotChangeTheMenu() throws Exception {
        postJson("/categories/" + categoryId + "/dishes", new DishRequest("", null, null, null, 5.0))
                .andExpect(status().isBadRequest());

        getJson("/categories/" + categoryId)
                .andExpect(jsonPath("$.dishes", hasSize(0)));
    }

    // ---------- id inexistent -> 404 ----------

    @Test
    void unknownIdsReturn404() throws Exception {
        getJson("/menus/999999").andExpect(status().isNotFound());
        getJson("/categories/999999").andExpect(status().isNotFound());
        getJson("/dishes/999999").andExpect(status().isNotFound());
        getJson("/menus/999999/summary").andExpect(status().isNotFound());
        postJson("/menus/999999/categories", new CategoryRequest("X"))
                .andExpect(status().isNotFound())
                .andExpect(result -> assertThat(result.getResolvedException()).isInstanceOf(NotFoundException.class));
        postJson("/categories/999999/dishes", new DishRequest("X", null, null, null, 1.0))
                .andExpect(status().isNotFound());
        postJson("/dishes/999999/items", new DishItemRequest("allergen", "x"))
                .andExpect(status().isNotFound());
    }
}
