package menu.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import menu.visitor.MenuVisitor;

@Entity
@DiscriminatorValue("PRICE")
public class Price extends DishItem {

    // Double si nu double: in tabelul comun coloana trebuie sa poata fi null pentru celelalte tipuri
    private Double amount;

    protected Price() {
    }

    public Price(Double amount) {
        this.amount = amount;
    }

    public Double getAmount() {
        return amount;
    }

    @Override
    public String getName() {
        return "Pret";
    }

    @Override
    public String getType() {
        return "price";
    }

    @Override
    public void accept(MenuVisitor visitor) {
        visitor.visit(this);
    }
}
