package menu.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import menu.exception.BadRequestException;
import menu.visitor.MenuVisitor;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "categories")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Category implements MenuComponent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "category_id")
    @OrderColumn(name = "item_order")
    private List<Dish> dishes = new ArrayList<>();

    protected Category() {
    }

    public Category(String name) {
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    @Override
    public String getName() {
        return name;
    }

    public List<Dish> getDishes() {
        return dishes;
    }

    @Override
    public void add(MenuComponent child) {
        if (!(child instanceof Dish dish)) {
            throw new BadRequestException("Intr-o categorie se pot adauga doar preparate");
        }
        dishes.add(dish);
    }

    @Override
    @JsonIgnore
    public List<Dish> getChildren() {
        return dishes;
    }

    @Override
    public void accept(MenuVisitor visitor) {
        visitor.visit(this);
        for (Dish dish : dishes) {
            dish.accept(visitor);
        }
    }
}
