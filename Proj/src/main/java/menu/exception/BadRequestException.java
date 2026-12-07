package menu.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }

    public static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new BadRequestException("Campul '" + field + "' este obligatoriu");
        }
        return value.trim();
    }
}
