package menu.command;

import menu.dto.DishRequest;
import menu.exception.BadRequestException;
import menu.exception.NotFoundException;
import menu.factory.DishItemFactory;
import menu.model.*;
import menu.repository.CategoryRepository;

public class AddDishCommand implements Command<Dish> {

    private final CategoryRepository categoryRepository;
    private final Long categoryId;
    private final DishRequest request;

    public AddDishCommand(CategoryRepository categoryRepository, Long categoryId, DishRequest request) {
        this.categoryRepository = categoryRepository;
        this.categoryId = categoryId;
        this.request = request;
    }

    @Override
    public Dish execute() {
        String name = BadRequestException.requireText(request.name(), "name");
        double price = DishItemFactory.checkPrice(request.price());
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new NotFoundException("Categoria", categoryId));

        Dish dish = new Dish(name);
        if (hasText(request.description())) {
            dish.add(DishItemFactory.create("description", request.description()));
        }
        if (hasText(request.photoUrl())) {
            dish.add(DishItemFactory.create("photo", request.photoUrl()));
        }
        if (request.allergens() != null) {
            for (String allergen : request.allergens()) {
                if (hasText(allergen)) {
                    dish.add(DishItemFactory.create("allergen", allergen));
                }
            }
        }
        dish.add(new Price(price));

        category.add(dish);
        categoryRepository.flush();
        return dish;
    }

    private static boolean hasText(String s) {
        return s != null && !s.isBlank();
    }
}
