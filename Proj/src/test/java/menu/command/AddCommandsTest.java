package menu.command;

import menu.dto.CategoryRequest;
import menu.dto.DishItemRequest;
import menu.dto.DishRequest;
import menu.exception.BadRequestException;
import menu.exception.NotFoundException;
import menu.model.*;
import menu.repository.CategoryRepository;
import menu.repository.DishRepository;
import menu.repository.MenuRepository;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

/**
 * Teste unitare pentru comenzi; repository-urile sunt inlocuite cu mock-uri (Mockito),
 * deci nu se foloseste baza de date.
 */
class AddCommandsTest {

    private final MenuRepository menuRepository = mock(MenuRepository.class);
    private final CategoryRepository categoryRepository = mock(CategoryRepository.class);
    private final DishRepository dishRepository = mock(DishRepository.class);

    @Test
    void addCategoryAddsItToTheMenu() {
        Menu menu = new Menu("Meniu");
        when(menuRepository.findById(1L)).thenReturn(Optional.of(menu));

        Category result = new AddCategoryCommand(menuRepository, 1L, new CategoryRequest("  Desert ")).execute();

        assertThat(result.getName()).isEqualTo("Desert");
        assertThat(menu.getCategories()).containsExactly(result);
        verify(menuRepository).flush();
    }

    @Test
    void addCategoryToMissingMenuThrowsNotFound() {
        when(menuRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> new AddCategoryCommand(menuRepository, 99L, new CategoryRequest("Desert")).execute())
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void addCategoryWithBlankNameIsRejectedBeforeLookup() {
        assertThatThrownBy(() -> new AddCategoryCommand(menuRepository, 1L, new CategoryRequest(" ")).execute())
                .isInstanceOf(BadRequestException.class);
        verifyNoInteractions(menuRepository);
    }

    @Test
    void addDishBuildsAllItems() {
        Category category = new Category("Desert");
        when(categoryRepository.findById(5L)).thenReturn(Optional.of(category));
        DishRequest request = new DishRequest("Papanasi", "cu smantana", "/img/plate.svg",
                List.of("gluten", " ", "oua"), 28.0);

        Dish dish = new AddDishCommand(categoryRepository, 5L, request).execute();

        assertThat(category.getDishes()).containsExactly(dish);
        // spatiul gol din lista de alergeni este ignorat
        assertThat(dish.getItems()).extracting(DishItem::getType)
                .containsExactly("description", "photo", "allergen", "allergen", "price");
    }

    @Test
    void addDishWithoutOptionalFieldsHasOnlyPrice() {
        Category category = new Category("Desert");
        when(categoryRepository.findById(5L)).thenReturn(Optional.of(category));

        Dish dish = new AddDishCommand(categoryRepository, 5L,
                new DishRequest("Apa", null, "", null, 8.0)).execute();

        assertThat(dish.getItems()).hasSize(1);
        assertThat(((Price) dish.getItems().get(0)).getAmount()).isEqualTo(8.0);
    }

    @Test
    void addDishWithNegativePriceIsRejected() {
        assertThatThrownBy(() -> new AddDishCommand(categoryRepository, 5L,
                new DishRequest("Apa", null, null, null, -3.0)).execute())
                .isInstanceOf(BadRequestException.class);
        verifyNoInteractions(categoryRepository);
    }

    @Test
    void addDishItemAddsItemToDish() {
        Dish dish = new Dish("Papanasi");
        when(dishRepository.findById(7L)).thenReturn(Optional.of(dish));

        DishItem item = new AddDishItemCommand(dishRepository, 7L, new DishItemRequest("allergen", "nuci")).execute();

        assertThat(item).isInstanceOf(AllergenWarning.class);
        assertThat(dish.getItems()).containsExactly(item);
    }

    @Test
    void addDishItemToMissingDishThrowsNotFound() {
        when(dishRepository.findById(7L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> new AddDishItemCommand(dishRepository, 7L,
                new DishItemRequest("allergen", "nuci")).execute())
                .isInstanceOf(NotFoundException.class);
    }
}
