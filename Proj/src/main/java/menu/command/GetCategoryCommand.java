package menu.command;

import menu.exception.NotFoundException;
import menu.model.Category;
import menu.repository.CategoryRepository;

public class GetCategoryCommand implements Command<Category> {

    private final CategoryRepository categoryRepository;
    private final Long categoryId;

    public GetCategoryCommand(CategoryRepository categoryRepository, Long categoryId) {
        this.categoryRepository = categoryRepository;
        this.categoryId = categoryId;
    }

    @Override
    public Category execute() {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new NotFoundException("Categoria", categoryId));
    }
}
