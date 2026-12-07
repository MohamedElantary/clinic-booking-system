
package com.clinic.clinic.exception;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import com.clinic.clinic.controller.SpecializationController;

@ControllerAdvice(assignableTypes = SpecializationController.class)
public class SpecializationMvcExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public String handleNotFound(ResourceNotFoundException e) {
        return "redirect:/specializations";
    }
}
