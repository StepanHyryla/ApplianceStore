package com.epam.rd.autocode.assessment.appliances.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.NoHandlerFoundException;

@ControllerAdvice
@Slf4j
public class GlobalExceptionHandler {


    @ExceptionHandler({
            ResourceNotFoundException.class,
            ApplianceNotFoundException.class,
            ClientNotFoundException.class,
            EmployeeNotFoundException.class,
            OrderNotFoundException.class
    })
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleResourceNotFoundExceptions(RuntimeException ex, Model model) {
        log.error("Resource not found exception intercepted: {}", ex.getMessage());
        model.addAttribute("errorMessage", ex.getMessage());
        return "error/404";
    }

    @ExceptionHandler(NoHandlerFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handlerPageNotFoundException(Exception ex, Model model) {

        log.error("Page not found: {}", ex.getMessage());
        model.addAttribute("errorMessage", "The page you are looking for does not exist.");
        return "error/404";
    }

    @ExceptionHandler(OrderAccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String handleOrderAccessDenied(OrderAccessDeniedException ex, Model model) {
        log.warn("Security business rule violation: {}", ex.getMessage());
        model.addAttribute("errorMessage", ex.getMessage());
        return "error/403";
    }

    @ExceptionHandler(org.springframework.security.access.AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String handleSpringSecurityAccessDenied(org.springframework.security.access.AccessDeniedException ex, Model model) {
        log.warn("Spring Security Access Denied: {}", ex.getMessage());
        model.addAttribute("errorMessage", "You do not have permission to access this page.");
        return "error/403";
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String handleGeneralException(Exception ex, Model model) {

        log.error("An unexpected system error occurred: ", ex);

        model.addAttribute("errorMessage", ex.toString());
        return "error/500";
    }
}