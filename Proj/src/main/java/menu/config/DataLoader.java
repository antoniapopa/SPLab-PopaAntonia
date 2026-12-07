package menu.config;

import menu.model.*;
import menu.repository.MenuRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Adauga un meniu de exemplu la prima pornire, ca aplicatia sa nu fie goala.
 */
@Component
public class DataLoader implements CommandLineRunner {

    private static final String PHOTO = "/img/plate.svg";

    private final MenuRepository menuRepository;

    public DataLoader(MenuRepository menuRepository) {
        this.menuRepository = menuRepository;
    }

    @Override
    public void run(String... args) {
        if (menuRepository.count() > 0) {
            return;
        }

        Menu menu = new Menu("Meniul casei");

        Category starters = new Category("Aperitive");
        starters.add(dish("Bruschete cu rosii", "Paine prajita cu rosii, busuioc si ulei de masline", 24.0, "gluten"));
        starters.add(dish("Platou de branzeturi", "Branzeturi romanesti, struguri si nuci", 48.0, "lactoza", "nuci"));

        Category mains = new Category("Feluri principale");
        mains.add(dish("Sarmale cu mamaliguta", "Sarmale in foi de varza, servite cu smantana", 42.0, "lactoza"));
        mains.add(dish("Paste carbonara", "Paste cu guanciale, ou si parmezan", 39.0, "gluten", "oua", "lactoza"));
        mains.add(dish("Somon la gratar", "File de somon cu legume la gratar", 62.0, "peste"));

        Category desserts = new Category("Desert");
        desserts.add(dish("Papanasi", "Papanasi cu smantana si dulceata de afine", 28.0, "gluten", "lactoza", "oua"));
        desserts.add(dish("Salata de fructe", "Fructe de sezon cu menta", 19.0));

        menu.add(starters);
        menu.add(mains);
        menu.add(desserts);
        menuRepository.save(menu);
    }

    private Dish dish(String name, String description, double price, String... allergens) {
        Dish dish = new Dish(name);
        dish.add(new Description(description));
        dish.add(new DishPhoto(PHOTO));
        for (String allergen : allergens) {
            dish.add(new AllergenWarning(allergen));
        }
        dish.add(new Price(price));
        return dish;
    }
}
