package menu.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import menu.visitor.MenuVisitor;

@Entity
@DiscriminatorValue("PHOTO")
public class DishPhoto extends DishItem {

    // in baza de date se salveaza doar adresa pozei, nu imaginea
    @Column(length = 1000)
    private String url;

    protected DishPhoto() {
    }

    public DishPhoto(String url) {
        this.url = url;
    }

    public String getUrl() {
        return url;
    }

    @Override
    public String getName() {
        return "Poza";
    }

    @Override
    public String getType() {
        return "photo";
    }

    @Override
    public void accept(MenuVisitor visitor) {
        visitor.visit(this);
    }
}
