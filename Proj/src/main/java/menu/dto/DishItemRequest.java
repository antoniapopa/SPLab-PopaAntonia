package menu.dto;

// type poate fi: description, photo, allergen, price
public record DishItemRequest(String type, String value) {
}
