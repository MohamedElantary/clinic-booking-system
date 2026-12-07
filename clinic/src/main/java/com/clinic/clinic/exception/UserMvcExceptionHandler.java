
package com.clinic.clinic.exception;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import com.clinic.clinic.controller.UserController;

@ControllerAdvice(assignableTypes = UserController.class)
public class UserMvcExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public String handleNotFound(ResourceNotFoundException e) {
        return "redirect:/users";
    }
}
