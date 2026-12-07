package menu.dto;

import java.util.List;
import java.util.Map;

public record MenuSummary(
        Long menuId,
        String menuName,
        int categoryCount,
        int dishCount,
        Map<String, Integer> dishesPerCategory,
        Double minPrice,
        String cheapestDish,
        Double maxPrice,
        String mostExpensiveDish,
        Double averagePrice,
        List<String> allergens,
        int dishesWithoutAllergens,
        int photoCount) {
}
