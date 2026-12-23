package menu.visitor;

import menu.dto.MenuSummary;
import menu.model.*;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SummaryVisitorTest {

    private static Dish dish(String name, double price, String... allergens) {
        Dish dish = new Dish(name);
        dish.add(new Description("descriere " + name));
        for (String allergen : allergens) {
            dish.add(new AllergenWarning(allergen));
        }
        dish.add(new Price(price));
        return dish;
    }

    private static MenuSummary summaryOf(Menu menu) {
        SummaryVisitor visitor = new SummaryVisitor();
        menu.accept(visitor);
        return visitor.getSummary();
    }

    @Test
    void computesCountsPricesAndAllergens() {
        Menu menu = new Menu("Test");
        Category starters = new Category("Aperitive");
        starters.add(dish("Bruschete", 24.0, "gluten"));
        Category desserts = new Category("Desert");
        desserts.add(dish("Papanasi", 28.0, "gluten", "oua"));
        desserts.add(dish("Salata de fructe", 19.0));
        menu.add(starters);
        menu.add(desserts);

        MenuSummary s = summaryOf(menu);

        assertThat(s.menuName()).isEqualTo("Test");
        assertThat(s.categoryCount()).isEqualTo(2);
        assertThat(s.dishCount()).isEqualTo(3);
        assertThat(s.dishesPerCategory()).containsEntry("Aperitive", 1).containsEntry("Desert", 2);
        assertThat(s.minPrice()).isEqualTo(19.0);
        assertThat(s.cheapestDish()).isEqualTo("Salata de fructe");
        assertThat(s.maxPrice()).isEqualTo(28.0);
        assertThat(s.mostExpensiveDish()).isEqualTo("Papanasi");
        assertThat(s.averagePrice()).isEqualTo(23.67);
        assertThat(s.allergens()).containsExactly("gluten", "oua");
        assertThat(s.dishesWithoutAllergens()).isEqualTo(1);
        assertThat(s.photoCount()).isZero();
    }

    @Test
    void allergensAreUniqueSortedAndLowerCase() {
        Menu menu = new Menu("Test");
        Category category = new Category("Mix");
        category.add(dish("A", 10.0, "Oua", "gluten"));
        category.add(dish("B", 10.0, "GLUTEN", "lactoza"));
        menu.add(category);

        assertThat(summaryOf(menu).allergens()).containsExactly("gluten", "lactoza", "oua");
    }

    @Test
    void emptyMenuHasZerosAndNoPrices() {
        MenuSummary s = summaryOf(new Menu("Gol"));

        assertThat(s.categoryCount()).isZero();
        assertThat(s.dishCount()).isZero();
        assertThat(s.minPrice()).isNull();
        assertThat(s.maxPrice()).isNull();
        assertThat(s.averagePrice()).isNull();
        assertThat(s.allergens()).isEmpty();
    }

    @Test
    void emptyCategoryStillAppearsWithZeroDishes() {
        Menu menu = new Menu("Test");
        menu.add(new Category("Ciorbe"));

        assertThat(summaryOf(menu).dishesPerCategory()).containsEntry("Ciorbe", 0);
    }

    @Test
    void countsPhotos() {
        Menu menu = new Menu("Test");
        Category category = new Category("Desert");
        Dish dish = dish("Papanasi", 28.0);
        dish.add(new DishPhoto("/img/plate.svg"));
        category.add(dish);
        menu.add(category);

        assertThat(summaryOf(menu).photoCount()).isEqualTo(1);
    }
}
