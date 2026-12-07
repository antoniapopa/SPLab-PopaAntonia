package menu.controller;

import menu.command.*;
import menu.dto.CategoryRequest;
import menu.dto.DishItemRequest;
import menu.dto.DishRequest;
import menu.dto.MenuRequest;
import menu.model.Category;
import menu.model.Dish;
import menu.model.DishItem;
import menu.model.Menu;
import menu.repository.CategoryRepository;
import menu.repository.DishRepository;
import menu.repository.MenuRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * Functionalitatea <add>: adauga noduri noi in arbore, pe fiecare nivel.
 */
@RestController
public class MenuAddController {

    private final CommandExecutor executor;
    private final MenuRepository menuRepository;
    private final CategoryRepository categoryRepository;
    private final DishRepository dishRepository;

    public MenuAddController(CommandExecutor executor,
                             MenuRepository menuRepository,
                             CategoryRepository categoryRepository,
                             DishRepository dishRepository) {
        this.executor = executor;
        this.menuRepository = menuRepository;
        this.categoryRepository = categoryRepository;
        this.dishRepository = dishRepository;
    }

    @PostMapping("/menus")
    public ResponseEntity<Menu> createMenu(@RequestBody MenuRequest request) {
        Menu menu = executor.execute(new CreateMenuCommand(menuRepository, request));
        return ResponseEntity.status(HttpStatus.CREATED).body(menu);
    }

    @PostMapping("/menus/{menuId}/categories")
    public ResponseEntity<Category> addCategory(@PathVariable Long menuId, @RequestBody CategoryRequest request) {
        Category category = executor.execute(new AddCategoryCommand(menuRepository, menuId, request));
        return ResponseEntity.status(HttpStatus.CREATED).body(category);
    }

    @PostMapping("/categories/{categoryId}/dishes")
    public ResponseEntity<Dish> addDish(@PathVariable Long categoryId, @RequestBody DishRequest request) {
        Dish dish = executor.execute(new AddDishCommand(categoryRepository, categoryId, request));
        return ResponseEntity.status(HttpStatus.CREATED).body(dish);
    }

    @PostMapping("/dishes/{dishId}/items")
    public ResponseEntity<DishItem> addDishItem(@PathVariable Long dishId, @RequestBody DishItemRequest request) {
        DishItem item = executor.execute(new AddDishItemCommand(dishRepository, dishId, request));
        return ResponseEntity.status(HttpStatus.CREATED).body(item);
    }
}
