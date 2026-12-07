package menu.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import menu.exception.BadRequestException;
import menu.visitor.MenuVisitor;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "menus")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Menu implements MenuComponent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "menu_id")
    @OrderColumn(name = "item_order")
    private List<Category> categories = new ArrayList<>();

    protected Menu() {
    }

    public Menu(String name) {
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    @Override
    public String getName() {
        return name;
    }

    public List<Category> getCategories() {
        return categories;
    }

    @Override
    public void add(MenuComponent child) {
        if (!(child instanceof Category category)) {
            throw new BadRequestException("Intr-un meniu se pot adauga doar categorii");
        }
        categories.add(category);
    }

    @Override
    @JsonIgnore
    public List<Category> getChildren() {
        return categories;
    }

    @Override
    public void accept(MenuVisitor visitor) {
        visitor.visit(this);
        for (Category category : categories) {
            category.accept(visitor);
        }
    }
}
