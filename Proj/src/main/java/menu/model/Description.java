package menu.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import menu.visitor.MenuVisitor;

@Entity
@DiscriminatorValue("DESCRIPTION")
public class Description extends DishItem {

    @Column(length = 1000)
    private String text;

    protected Description() {
    }

    public Description(String text) {
        this.text = text;
    }

    public String getText() {
        return text;
    }

    @Override
    public String getName() {
        return "Descriere";
    }

    @Override
    public String getType() {
        return "description";
    }

    @Override
    public void accept(MenuVisitor visitor) {
        visitor.visit(this);
    }
}
