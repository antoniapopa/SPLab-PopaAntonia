package menu.controller;

import menu.command.CommandExecutor;
import menu.command.GetMenuSummaryCommand;
import menu.dto.MenuSummary;
import menu.repository.MenuRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

/**
 * Functionalitatea <summary>: rezumatul unui meniu, calculat cu SummaryVisitor.
 */
@RestController
public class MenuSummaryController {

    private final CommandExecutor executor;
    private final MenuRepository menuRepository;

    public MenuSummaryController(CommandExecutor executor, MenuRepository menuRepository) {
        this.executor = executor;
        this.menuRepository = menuRepository;
    }

    @GetMapping("/menus/{menuId}/summary")
    public MenuSummary getSummary(@PathVariable Long menuId) {
        return executor.execute(new GetMenuSummaryCommand(menuRepository, menuId));
    }
}
