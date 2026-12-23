package menu.model;

import menu.exception.BadRequestException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Teste unitare pentru structura de arbore (Composite).
 */
class CompositeStructureTest {

    @Test
    void menuAcceptsCategories() {
        Menu menu = new Menu("Meniu");
        Category category = new Category("Desert");

        menu.add(category);

        assertThat(menu.getCategories()).containsExactly(category);
        assertThat(menu.getChildren()).containsExactly(category);
    }

    @Test
    void menuRejectsDishDirectly() {
        Menu menu = new Menu("Meniu");

        assertThatThrownBy(() -> menu.add(new Dish("Papanasi")))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("doar categorii");
        assertThat(menu.getCategories()).isEmpty();
    }

    @Test
    void categoryAcceptsOnlyDishes() {
        Category category = new Category("Desert");
        Dish dish = new Dish("Papanasi");

        category.add(dish);

        assertThat(category.getDishes()).containsExactly(dish);
        assertThatThrownBy(() -> category.add(new Category("Alta categorie")))
                .isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> category.add(new Price(10.0)))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void dishAcceptsOnlyDishItems() {
        Dish dish = new Dish("Papanasi");
        dish.add(new Description("cu smantana"));
        dish.add(new DishPhoto("/img/plate.svg"));
        dish.add(new AllergenWarning("gluten"));
        dish.add(new Price(28.0));

        assertThat(dish.getItems()).hasSize(4);
        assertThat(dish.getItems()).extracting(DishItem::getType)
                .containsExactly("description", "photo", "allergen", "price");
        assertThatThrownBy(() -> dish.add(new Dish("Alt preparat")))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void leavesCannotHaveChildren() {
        Price price = new Price(10.0);

        assertThat(price.getChildren()).isEmpty();
        assertThatThrownBy(() -> price.add(new Description("x")))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("nu poate avea elemente copil");
    }

    @Test
    void childrenKeepInsertionOrder() {
        Category category = new Category("Feluri principale");
        Dish first = new Dish("Sarmale");
        Dish second = new Dish("Paste");
        Dish third = new Dish("Somon");

        category.add(first);
        category.add(second);
        category.add(third);

        assertThat(category.getDishes()).containsExactly(first, second, third);
    }
}
