package menu.command;

import menu.exception.NotFoundException;
import menu.model.Menu;
import menu.repository.MenuRepository;

public class GetMenuCommand implements Command<Menu> {

    private final MenuRepository menuRepository;
    private final Long menuId;

    public GetMenuCommand(MenuRepository menuRepository, Long menuId) {
        this.menuRepository = menuRepository;
        this.menuId = menuId;
    }

    @Override
    public Menu execute() {
        return menuRepository.findById(menuId)
                .orElseThrow(() -> new NotFoundException("Meniul", menuId));
    }
}
