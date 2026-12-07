package menu.command;

import menu.dto.MenuRequest;
import menu.exception.BadRequestException;
import menu.model.Menu;
import menu.repository.MenuRepository;

public class CreateMenuCommand implements Command<Menu> {

    private final MenuRepository menuRepository;
    private final MenuRequest request;

    public CreateMenuCommand(MenuRepository menuRepository, MenuRequest request) {
        this.menuRepository = menuRepository;
        this.request = request;
    }

    @Override
    public Menu execute() {
        String name = BadRequestException.requireText(request.name(), "name");
        return menuRepository.save(new Menu(name));
    }
}
