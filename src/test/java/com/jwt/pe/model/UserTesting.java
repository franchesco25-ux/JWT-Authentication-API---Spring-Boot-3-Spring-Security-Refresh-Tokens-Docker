package com.jwt.pe.model;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class UserTesting {
    @Test
    void usernameMustntBeNull(){
        NullPointerException exception = assertThrows(NullPointerException.class, () ->
                User.builder()
                        .password("fernandito")
                        .email("fernando@fernanito.com")
                        .build());
        assertEquals("nombre de usuario no puede ser nulo", exception.getMessage());
    }

    @Test
    void passwordMustntBeNull(){
        NullPointerException exception = assertThrows(NullPointerException.class, () ->
                User.builder()
                        .username("fernando")
                        .email("fernando@fernandito.com")
                        .build());

        assertEquals("contraseña no puede ser nulo", exception.getMessage());
    }

    @Test
    void emailMustnBeNull(){
        NullPointerException exception = assertThrows(NullPointerException.class, () ->
                User.builder()
                        .username("fernando")
                        .password("password")
                        .build()
        );

        assertEquals("correo no puede ser nulo", exception.getMessage());
    }
}
