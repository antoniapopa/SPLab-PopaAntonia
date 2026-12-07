package menu.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import menu.exception.BadRequestException;
import menu.visitor.MenuVisitor;

import java.util.List;

/**
 * Componenta din Composite: Menu, Category si Dish sunt noduri care au copii,
 * iar detaliile unui preparat (DishItem) sunt frunze.
 */
public interface MenuComponent {

    String getName();

    void accept(MenuVisitor visitor);

    default void add(MenuComponent child) {
        throw new BadRequestException(getName() + " nu poate avea elemente copil");
    }

    @JsonIgnore
    default List<? extends MenuComponent> getChildren() {
        return List.of();
    }
}
