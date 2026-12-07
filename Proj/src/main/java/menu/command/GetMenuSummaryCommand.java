package menu.command;

import menu.dto.MenuSummary;
import menu.exception.NotFoundException;
import menu.model.Menu;
import menu.repository.MenuRepository;
import menu.visitor.SummaryVisitor;

public class GetMenuSummaryCommand implements Command<MenuSummary> {

    private final MenuRepository menuRepository;
    private final Long menuId;

    public GetMenuSummaryCommand(MenuRepository menuRepository, Long menuId) {
        this.menuRepository = menuRepository;
        this.menuId = menuId;
    }

    @Override
    public MenuSummary execute() {
        Menu menu = menuRepository.findById(menuId)
                .orElseThrow(() -> new NotFoundException("Meniul", menuId));

        SummaryVisitor visitor = new SummaryVisitor();
        menu.accept(visitor);
        return visitor.getSummary();
    }
}
