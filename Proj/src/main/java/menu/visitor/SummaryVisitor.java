package menu.visitor;

import menu.dto.MenuSummary;
import menu.model.*;

import java.util.*;

/**
 * Parcurge arborele unui meniu si strange datele pentru <summary>.
 * Ordinea vizitarii: meniu -> categorie -> preparat -> detaliile preparatului.
 */
public class SummaryVisitor implements MenuVisitor {

    private Long menuId;
    private String menuName;
    private int categoryCount = 0;
    private int dishCount = 0;
    private int photoCount = 0;
    private final Map<String, Integer> dishesPerCategory = new LinkedHashMap<>();
    private final Set<String> allergens = new TreeSet<>();
    private final Set<Dish> dishesWithAllergens = Collections.newSetFromMap(new IdentityHashMap<>());

    private String currentCategory;
    private Dish currentDish;

    private double priceSum = 0;
    private int priceCount = 0;
    private Double minPrice;
    private Double maxPrice;
    private String cheapestDish;
    private String mostExpensiveDish;

    @Override
    public void visit(Menu menu) {
        menuId = menu.getId();
        menuName = menu.getName();
    }

    @Override
    public void visit(Category category) {
        categoryCount++;
        currentCategory = category.getName();
        dishesPerCategory.putIfAbsent(currentCategory, 0);
    }

    @Override
    public void visit(Dish dish) {
        dishCount++;
        currentDish = dish;
        if (currentCategory != null) {
            dishesPerCategory.merge(currentCategory, 1, Integer::sum);
        }
    }

    @Override
    public void visit(Description description) {
        // descrierea nu intra in rezumat
    }

    @Override
    public void visit(DishPhoto photo) {
        photoCount++;
    }

    @Override
    public void visit(AllergenWarning allergenWarning) {
        if (allergenWarning.getAllergen() != null) {
            allergens.add(allergenWarning.getAllergen().trim().toLowerCase());
        }
        if (currentDish != null) {
            dishesWithAllergens.add(currentDish);
        }
    }

    @Override
    public void visit(Price price) {
        Double amount = price.getAmount();
        if (amount == null) {
            return;
        }
        String dishName = currentDish != null ? currentDish.getName() : "?";
        priceSum += amount;
        priceCount++;
        if (minPrice == null || amount < minPrice) {
            minPrice = amount;
            cheapestDish = dishName;
        }
        if (maxPrice == null || amount > maxPrice) {
            maxPrice = amount;
            mostExpensiveDish = dishName;
        }
    }

    public MenuSummary getSummary() {
        Double average = priceCount == 0 ? null : Math.round(priceSum / priceCount * 100) / 100.0;
        return new MenuSummary(
                menuId,
                menuName,
                categoryCount,
                dishCount,
                dishesPerCategory,
                minPrice,
                cheapestDish,
                maxPrice,
                mostExpensiveDish,
                average,
                new ArrayList<>(allergens),
                dishCount - dishesWithAllergens.size(),
                photoCount);
    }
}
