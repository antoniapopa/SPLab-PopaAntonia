package menu.dto;

import java.util.List;

public record DishRequest(String name, String description, String photoUrl, List<String> allergens, Double price) {
}
