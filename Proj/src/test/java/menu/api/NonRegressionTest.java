package menu.api;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Teste de non-regresie: fixeaza comportamentul actual al aplicatiei pe meniul de exemplu
 * ("Meniul casei", adaugat de DataLoader). Trebuie sa treaca la fel si dupa ce baza de date
 * este mutata pe alta masina.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class NonRegressionTest extends ApiTestSupport {

    private long sampleMenuId() throws Exception {
        String json = getJson("/menus").andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        List<Number> ids = JsonPath.read(json, "$[?(@.name == 'Meniul casei')].id");
        return ids.get(0).longValue();
    }

    @Test
    void sampleMenuIsLoadedAtStartup() throws Exception {
        getJson("/menus")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].name", hasItem("Meniul casei")));
    }

    @Test
    void sampleMenuTreeIsUnchanged() throws Exception {
        getJson("/menus/" + sampleMenuId())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.categories[*].name", contains("Aperitive", "Feluri principale", "Desert")))
                .andExpect(jsonPath("$.categories[0].dishes[*].name", contains("Bruschete cu rosii", "Platou de branzeturi")))
                .andExpect(jsonPath("$.categories[1].dishes[*].name", contains("Sarmale cu mamaliguta", "Paste carbonara", "Somon la gratar")))
                .andExpect(jsonPath("$.categories[2].dishes[*].name", contains("Papanasi", "Salata de fructe")))
                // ordinea detaliilor unui preparat se pastreaza: descriere, poza, alergeni, pret
                .andExpect(jsonPath("$.categories[2].dishes[0].items[*].type",
                        contains("description", "photo", "allergen", "allergen", "allergen", "price")))
                .andExpect(jsonPath("$.categories[2].dishes[0].items[5].amount").value(28.0));
    }

    @Test
    void sampleMenuSummaryIsUnchanged() throws Exception {
        getJson("/menus/" + sampleMenuId() + "/summary")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.menuName").value("Meniul casei"))
                .andExpect(jsonPath("$.categoryCount").value(3))
                .andExpect(jsonPath("$.dishCount").value(7))
                .andExpect(jsonPath("$.dishesPerCategory.Aperitive").value(2))
                .andExpect(jsonPath("$.dishesPerCategory['Feluri principale']").value(3))
                .andExpect(jsonPath("$.dishesPerCategory.Desert").value(2))
                .andExpect(jsonPath("$.minPrice").value(19.0))
                .andExpect(jsonPath("$.cheapestDish").value("Salata de fructe"))
                .andExpect(jsonPath("$.maxPrice").value(62.0))
                .andExpect(jsonPath("$.mostExpensiveDish").value("Somon la gratar"))
                .andExpect(jsonPath("$.averagePrice").value(37.43))
                .andExpect(jsonPath("$.allergens", contains("gluten", "lactoza", "nuci", "oua", "peste")))
                .andExpect(jsonPath("$.dishesWithoutAllergens").value(1))
                .andExpect(jsonPath("$.photoCount").value(7));
    }

    @Test
    void jsonDoesNotExposeInternalFields() throws Exception {
        getJson("/menus/" + sampleMenuId())
                .andExpect(jsonPath("$.children").doesNotExist())
                .andExpect(jsonPath("$.categories[0].children").doesNotExist())
                .andExpect(jsonPath("$.hibernateLazyInitializer").doesNotExist());
    }

    @Test
    void webInterfaceIsServed() throws Exception {
        getJson("/index.html")
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
                        .content().string(containsString("Restaurant Menu Builder")));
    }
}
