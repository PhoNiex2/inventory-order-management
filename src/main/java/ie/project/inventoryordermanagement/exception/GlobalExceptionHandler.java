
package ie.project.inventoryordermanagement.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger =
            LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // Handle duplicate resource errors
    @ExceptionHandler(DuplicateResourceException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String handleDuplicateResource(
            DuplicateResourceException exception,
            Model model) {

        logger.warn("Duplicate resource: {}", exception.getMessage());

        model.addAttribute("errorMessage", exception.getMessage());

        return "error/duplicate-resource";
    }

    // Handle resource not found errors
    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleResourceNotFound(
            ResourceNotFoundException exception,
            Model model) {

        logger.warn("Resource not found: {}", exception.getMessage());

        model.addAttribute("errorMessage", exception.getMessage());

        return "error/resource-not-found";
    }

    // Handle invalid business operations
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleIllegalArgument(
            IllegalArgumentException exception,
            Model model) {

        logger.warn("Invalid operation: {}", exception.getMessage());

        model.addAttribute("errorMessage",
                "The requested operation is invalid. Please check your input.");

        return "error/400";
    }
}
