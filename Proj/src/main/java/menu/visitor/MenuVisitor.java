package menu.visitor;

import menu.model.*;

public interface MenuVisitor {
    void visit(Menu menu);

    void visit(Category category);

    void visit(Dish dish);

    void visit(Description description);

    void visit(DishPhoto photo);

    void visit(AllergenWarning allergenWarning);

    void visit(Price price);
}
