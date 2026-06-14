package com.jwt.pe.model;

import jakarta.persistence.*;
import jakarta.persistence.metamodel.IdentifiableType;
import lombok.*;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.Objects;

@Table(name = "tbl_user")
@Entity
@Getter
@Setter
@NoArgsConstructor
public class User implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(unique = true)
    private String username;
    private String password;
    @Column(unique = true)
    private String email;

    @Builder
    public User(int id, String username, String password, String email) {
        Objects.requireNonNull(username, "nombre de usuario no puede ser nulo");
        Objects.requireNonNull(password, "contraseña no puede ser nulo");
        Objects.requireNonNull(email, "correo no puede ser nulo");
        this.id = id;
        this.username = username;
        this.password = password;
        this.email = email;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of();
    }

    @Override
    public @Nullable String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
    }
}
