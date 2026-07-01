package com.github.xmaiax.ai.controller;

import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice public class ControllerErrorHandler {

  @ResponseStatus(HttpStatus.BAD_REQUEST)
  @ExceptionHandler(MethodArgumentNotValidException.class)
  public Map<String, String> handleValidationExceptions(final MethodArgumentNotValidException exception) {
    return exception.getBindingResult().getAllErrors().stream()
      .map(error -> (FieldError) error).collect(Collectors.toMap(FieldError::getField, FieldError::getDefaultMessage));
  }

}
