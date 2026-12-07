package menu.command;

import menu.model.Menu;
import menu.repository.MenuRepository;

import java.util.List;

public class GetAllMenusCommand implements Command<List<Menu>> {

    private final MenuRepository menuRepository;

    public GetAllMenusCommand(MenuRepository menuRepository) {
        this.menuRepository = menuRepository;
    }

    @Override
    public List<Menu> execute() {
        return menuRepository.findAll();
    }
}
