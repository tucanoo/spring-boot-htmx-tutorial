package com.tucanoo.htmxtutorial.error;

import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Global error handler that returns HTML error fragments for HTMX requests.
 *
 * ARTICLE CONCEPT: Error Handling
 *
 * In a traditional SPA, the frontend catches HTTP errors and displays messages.
 * With HTMX, the server returns error-state HTML. Combined with the response-targets
 * extension (configured in the layout template), different HTTP status codes can be
 * routed to different swap targets:
 *
 *   - 4xx errors → swapped into #error-banner
 *   - 5xx errors → swapped into #error-banner
 *   - Validation errors → re-render the form with inline messages (handled in the controller)
 *
 * This @ControllerAdvice catches unhandled exceptions and returns an error fragment.
 */
@ControllerAdvice
public class HtmxErrorHandler {

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String handleError(Exception ex, Model model) {
        model.addAttribute("errorMessage", "Something went wrong. Please try again.");
        return "fragments/error-banner";
    }
}
