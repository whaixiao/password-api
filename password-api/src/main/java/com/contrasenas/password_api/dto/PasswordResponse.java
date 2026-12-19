package com.contrasenas.password_api.dto;

/**
 * @param entropyBits bits de entropía: longitud × log2(tamaño del conjunto de caracteres)
 * @param strength    "débil", "media", "fuerte" o "muy fuerte"
 */
public record PasswordResponse(String password, int length, double entropyBits, String strength) {
}
