package com.jwt.pe.exceptions;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String > handlingValidatorExceptions(MethodArgumentNotValidException ex){
        Map<String, String > errors = new HashMap<>();

        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String variable = ((FieldError) error).getField();
            String mensaje = error.getDefaultMessage();
            errors.put(variable, mensaje);
        });
        return errors;
    }

    @ExceptionHandler(UsernameNotFoundException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, Object> handlingUserNotFoundException(UsernameNotFoundException ex, HttpServletRequest request){
        Map<String, Object> exception = new HashMap<>();

        exception.put("fecha", Instant.now());
        exception.put("mensaje", ex.getMessage());
        exception.put("metodo", request.getMethod());

        return exception;
    }

    @ExceptionHandler(RefreshTokenExpiredException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, Object> handlingRefreshTokenExpiredException(RefreshTokenExpiredException ex){
        Map<String, Object> error = new HashMap<>();

        error.put("message", ex.getMessage());
        error.put("time", Instant.now());
        return error;
    }
}
