package menu.factory;

import menu.exception.BadRequestException;
import menu.model.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DishItemFactoryTest {

    @Test
    void createsTheRightTypeForEachKind() {
        assertThat(DishItemFactory.create("description", "cu smantana")).isInstanceOf(Description.class);
        assertThat(DishItemFactory.create("photo", "/img/plate.svg")).isInstanceOf(DishPhoto.class);
        assertThat(DishItemFactory.create("allergen", "gluten")).isInstanceOf(AllergenWarning.class);
        assertThat(DishItemFactory.create("price", "12")).isInstanceOf(Price.class);
    }

    @Test
    void typeIsCaseInsensitiveAndTrimmed() {
        assertThat(DishItemFactory.create("  PRICE ", "5")).isInstanceOf(Price.class);
    }

    @Test
    void priceAcceptsDecimalComma() {
        Price price = (Price) DishItemFactory.create("price", "12,5");
        assertThat(price.getAmount()).isEqualTo(12.5);
    }

    @Test
    void allergenIsSavedInLowerCase() {
        AllergenWarning allergen = (AllergenWarning) DishItemFactory.create("allergen", "Gluten");
        assertThat(allergen.getAllergen()).isEqualTo("gluten");
    }

    @Test
    void valueIsTrimmed() {
        Description description = (Description) DishItemFactory.create("description", "  text  ");
        assertThat(description.getText()).isEqualTo("text");
    }

    @Test
    void unknownTypeIsRejected() {
        assertThatThrownBy(() -> DishItemFactory.create("calorii", "300"))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Tip necunoscut");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void blankValueIsRejected(String value) {
        assertThatThrownBy(() -> DishItemFactory.create("description", value))
                .isInstanceOf(BadRequestException.class);
    }

    @ParameterizedTest
    @ValueSource(strings = {"abc", "12 lei", "-5"})
    void invalidPriceIsRejected(String value) {
        assertThatThrownBy(() -> DishItemFactory.create("price", value))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void checkPriceRejectsNullAndNegative() {
        assertThatThrownBy(() -> DishItemFactory.checkPrice(null)).isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> DishItemFactory.checkPrice(-1.0)).isInstanceOf(BadRequestException.class);
        assertThat(DishItemFactory.checkPrice(0.0)).isEqualTo(0.0);
    }
}
