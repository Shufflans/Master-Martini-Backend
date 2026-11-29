package com.mastermartini.ms_auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginRequest {

    @NotBlank(message = "Debe ingresar su correo.")
    @Email(message = "El formato del correo no es válido.")
    private String correo;

    @NotBlank(message = "Debe ingresar su contraseña.")
    private String contrasena;
}