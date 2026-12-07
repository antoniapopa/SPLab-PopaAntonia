package menu.factory;

import menu.exception.BadRequestException;
import menu.model.*;

/**
 * Creeaza detaliul potrivit al unui preparat in functie de tipul primit din request.
 */
public class DishItemFactory {

    private DishItemFactory() {
    }

    public static DishItem create(String type, String value) {
        String text = BadRequestException.requireText(value, "value");
        String itemType = type == null ? "" : type.trim().toLowerCase();

        return switch (itemType) {
            case "description" -> new Description(text);
            case "photo" -> new DishPhoto(text);
            case "allergen" -> new AllergenWarning(text.toLowerCase());
            case "price" -> new Price(parsePrice(text));
            default -> throw new BadRequestException(
                    "Tip necunoscut: '" + type + "'. Tipuri valide: description, photo, allergen, price");
        };
    }

    public static double checkPrice(Double price) {
        if (price == null || price < 0) {
            throw new BadRequestException("Pretul trebuie sa fie un numar pozitiv");
        }
        return price;
    }

    private static double parsePrice(String text) {
        try {
            return checkPrice(Double.parseDouble(text.replace(',', '.')));
        } catch (NumberFormatException e) {
            throw new BadRequestException("Pretul trebuie sa fie un numar, nu '" + text + "'");
        }
    }
}
