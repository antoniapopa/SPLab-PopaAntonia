package menu.command;

import menu.dto.CategoryRequest;
import menu.exception.BadRequestException;
import menu.exception.NotFoundException;
import menu.model.Category;
import menu.model.Menu;
import menu.repository.MenuRepository;

public class AddCategoryCommand implements Command<Category> {

    private final MenuRepository menuRepository;
    private final Long menuId;
    private final CategoryRequest request;

    public AddCategoryCommand(MenuRepository menuRepository, Long menuId, CategoryRequest request) {
        this.menuRepository = menuRepository;
        this.menuId = menuId;
        this.request = request;
    }

    @Override
    public Category execute() {
        String name = BadRequestException.requireText(request.name(), "name");
        Menu menu = menuRepository.findById(menuId)
                .orElseThrow(() -> new NotFoundException("Meniul", menuId));

        Category category = new Category(name);
        menu.add(category);
        menuRepository.flush(); // ca sa primeasca id inainte sa fie returnata
        return category;
    }
}
