package menu.command;

import menu.exception.NotFoundException;
import menu.model.Dish;
import menu.repository.DishRepository;

public class GetDishCommand implements Command<Dish> {

    private final DishRepository dishRepository;
    private final Long dishId;

    public GetDishCommand(DishRepository dishRepository, Long dishId) {
        this.dishRepository = dishRepository;
        this.dishId = dishId;
    }

    @Override
    public Dish execute() {
        return dishRepository.findById(dishId)
                .orElseThrow(() -> new NotFoundException("Preparatul", dishId));
    }
}
