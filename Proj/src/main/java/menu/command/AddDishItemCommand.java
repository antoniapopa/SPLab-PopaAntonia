package menu.command;

import menu.dto.DishItemRequest;
import menu.exception.NotFoundException;
import menu.factory.DishItemFactory;
import menu.model.Dish;
import menu.model.DishItem;
import menu.repository.DishRepository;

public class AddDishItemCommand implements Command<DishItem> {

    private final DishRepository dishRepository;
    private final Long dishId;
    private final DishItemRequest request;

    public AddDishItemCommand(DishRepository dishRepository, Long dishId, DishItemRequest request) {
        this.dishRepository = dishRepository;
        this.dishId = dishId;
        this.request = request;
    }

    @Override
    public DishItem execute() {
        Dish dish = dishRepository.findById(dishId)
                .orElseThrow(() -> new NotFoundException("Preparatul", dishId));

        DishItem item = DishItemFactory.create(request.type(), request.value());
        dish.add(item);
        dishRepository.flush();
        return item;
    }
}
