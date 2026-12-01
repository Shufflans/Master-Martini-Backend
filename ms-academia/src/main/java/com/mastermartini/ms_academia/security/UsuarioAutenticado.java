package com.mastermartini.ms_academia.security;

public record UsuarioAutenticado(
                Long usuarioId,
                String correo,
                String rol) {
}