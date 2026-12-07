package menu.controller;

import menu.command.*;
import menu.model.Category;
import menu.model.Dish;
import menu.model.Menu;
import menu.repository.CategoryRepository;
import menu.repository.DishRepository;
import menu.repository.MenuRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Functionalitatea <view>: tot arborele unui meniu sau doar un nod din el.
 */
@RestController
public class MenuViewController {

    private final CommandExecutor executor;
    private final MenuRepository menuRepository;
    private final CategoryRepository categoryRepository;
    private final DishRepository dishRepository;

    public MenuViewController(CommandExecutor executor,
                              MenuRepository menuRepository,
                              CategoryRepository categoryRepository,
                              DishRepository dishRepository) {
        this.executor = executor;
        this.menuRepository = menuRepository;
        this.categoryRepository = categoryRepository;
        this.dishRepository = dishRepository;
    }

    @GetMapping("/menus")
    public List<Menu> getAllMenus() {
        return executor.execute(new GetAllMenusCommand(menuRepository));
    }

    @GetMapping("/menus/{menuId}")
    public Menu getMenu(@PathVariable Long menuId) {
        return executor.execute(new GetMenuCommand(menuRepository, menuId));
    }

    @GetMapping("/categories/{categoryId}")
    public Category getCategory(@PathVariable Long categoryId) {
        return executor.execute(new GetCategoryCommand(categoryRepository, categoryId));
    }

    @GetMapping("/dishes/{dishId}")
    public Dish getDish(@PathVariable Long dishId) {
        return executor.execute(new GetDishCommand(dishRepository, dishId));
    }
}
