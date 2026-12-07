package menu.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;

/**
 * Frunza din Composite: un detaliu al unui preparat.
 * Toate tipurile de detalii sunt salvate in acelasi tabel (SINGLE_TABLE).
 */
@Entity
@Table(name = "dish_items")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "item_type")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public abstract class DishItem implements MenuComponent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    public Long getId() {
        return id;
    }

    // tipul detaliului, folosit de interfata web: description / photo / allergen / price
    public abstract String getType();
}
