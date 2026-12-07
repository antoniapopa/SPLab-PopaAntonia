package menu.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import menu.exception.BadRequestException;
import menu.visitor.MenuVisitor;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "dishes")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Dish implements MenuComponent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    // detaliile preparatului: descriere, poza, alergeni, pret
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "dish_id")
    @OrderColumn(name = "item_order")
    private List<DishItem> items = new ArrayList<>();

    protected Dish() {
    }

    public Dish(String name) {
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    @Override
    public String getName() {
        return name;
    }

    public List<DishItem> getItems() {
        return items;
    }

    @Override
    public void add(MenuComponent child) {
        if (!(child instanceof DishItem item)) {
            throw new BadRequestException("La un preparat se pot adauga doar detalii (descriere, poza, alergen, pret)");
        }
        items.add(item);
    }

    @Override
    @JsonIgnore
    public List<DishItem> getChildren() {
        return items;
    }

    @Override
    public void accept(MenuVisitor visitor) {
        visitor.visit(this);
        for (DishItem item : items) {
            item.accept(visitor);
        }
    }
}
