package com.contrasenas.password_api.service;

import com.contrasenas.password_api.dto.PasswordResponse;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class PasswordServiceTest {

    private final PasswordService service = new PasswordService();

    @Test
    void generaLaLongitudPedida() {
        assertEquals(32, service.generatePassword(32, true, true, true, true, false).password().length());
    }

    // Con 8 caracteres y 4 tipos, sin la garantía fallaría a menudo
    @RepeatedTest(200)
    void incluyeAlMenosUnCaracterDeCadaTipo() {
        String p = service.generatePassword(8, true, true, true, true, false).password();
        assertTrue(p.chars().anyMatch(Character::isLowerCase), p);
        assertTrue(p.chars().anyMatch(Character::isUpperCase), p);
        assertTrue(p.chars().anyMatch(Character::isDigit), p);
        assertTrue(p.chars().anyMatch(c -> !Character.isLetterOrDigit(c)), p);
    }

    @Test
    void respetaLosTiposSeleccionados() {
        String p = service.generatePassword(64, false, false, true, false, false).password();
        assertTrue(p.chars().allMatch(Character::isDigit), p);
    }

    @RepeatedTest(50)
    void excluyeCaracteresAmbiguos() {
        String p = service.generatePassword(128, true, true, true, true, true).password();
        assertTrue(p.chars().noneMatch(c -> "Il1O0o|".indexOf(c) >= 0), p);
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 7, 129, 99_999_999})
    void rechazaLongitudesFueraDeRango(int length) {
        assertThrows(IllegalArgumentException.class,
                () -> service.generatePassword(length, true, true, true, true, false));
    }

    @Test
    void rechazaSinTiposDeCaracter() {
        assertThrows(IllegalArgumentException.class,
                () -> service.generatePassword(16, false, false, false, false, false));
    }

    @Test
    void calculaEntropiaYFortaleza() {
        // 16 dígitos: 16 × log2(10) ≈ 53.2 bits
        PasswordResponse r = service.generatePassword(16, false, false, true, false, false);
        assertEquals(53.2, r.entropyBits(), 0.05);
        assertEquals("media", r.strength());
        assertEquals("débil", PasswordService.strengthFor(40));
        assertEquals("muy fuerte", PasswordService.strengthFor(130));
    }
}
