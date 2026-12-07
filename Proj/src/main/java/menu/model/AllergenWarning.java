package menu.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import menu.visitor.MenuVisitor;

@Entity
@DiscriminatorValue("ALLERGEN")
public class AllergenWarning extends DishItem {

    private String allergen;

    protected AllergenWarning() {
    }

    public AllergenWarning(String allergen) {
        this.allergen = allergen;
    }

    public String getAllergen() {
        return allergen;
    }

    @Override
    public String getName() {
        return "Alergen";
    }

    @Override
    public String getType() {
        return "allergen";
    }

    @Override
    public void accept(MenuVisitor visitor) {
        visitor.visit(this);
    }
}
