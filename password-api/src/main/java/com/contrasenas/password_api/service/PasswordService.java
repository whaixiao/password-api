package com.contrasenas.password_api.service;

import com.contrasenas.password_api.dto.PasswordResponse;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class PasswordService {

    public static final int MIN_LENGTH = 8;
    public static final int MAX_LENGTH = 128;

    private static final String LOWERCASE = "abcdefghijklmnopqrstuvwxyz";
    private static final String UPPERCASE = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String DIGITS = "0123456789";
    private static final String SYMBOLS = "!@#$%^&*()-_=+[]{}|;:,.<>/?";
    // Caracteres que se confunden fácilmente al leerlos o copiarlos a mano
    private static final String AMBIGUOUS = "Il1O0o|";

    // SecureRandom es thread-safe y costoso de crear: una instancia para todo el servicio
    private final SecureRandom random = new SecureRandom();

    public PasswordResponse generatePassword(int length, boolean includeLower, boolean includeUpper,
                                             boolean includeDigits, boolean includeSymbols, boolean excludeAmbiguous) {
        if (length < MIN_LENGTH || length > MAX_LENGTH) {
            throw new IllegalArgumentException(
                    "La longitud debe estar entre " + MIN_LENGTH + " y " + MAX_LENGTH + " caracteres.");
        }

        List<String> sets = new ArrayList<>();
        if (includeLower) sets.add(LOWERCASE);
        if (includeUpper) sets.add(UPPERCASE);
        if (includeDigits) sets.add(DIGITS);
        if (includeSymbols) sets.add(SYMBOLS);
        if (excludeAmbiguous) sets.replaceAll(PasswordService::withoutAmbiguous);

        if (sets.isEmpty()) {
            throw new IllegalArgumentException("Debes seleccionar al menos un tipo de carácter.");
        }

        String pool = String.join("", sets);
        List<Character> chars = new ArrayList<>(length);

        // Garantiza al menos un carácter de cada tipo seleccionado
        for (String set : sets) {
            chars.add(randomChar(set));
        }
        while (chars.size() < length) {
            chars.add(randomChar(pool));
        }
        // Baraja para que los caracteres garantizados no queden siempre al principio
        Collections.shuffle(chars, random);

        StringBuilder password = new StringBuilder(length);
        chars.forEach(password::append);

        double entropy = length * (Math.log(pool.length()) / Math.log(2));
        return new PasswordResponse(password.toString(), length, Math.round(entropy * 10) / 10.0, strengthFor(entropy));
    }

    static String strengthFor(double entropyBits) {
        if (entropyBits < 50) return "débil";
        if (entropyBits < 80) return "media";
        if (entropyBits < 120) return "fuerte";
        return "muy fuerte";
    }

    private char randomChar(String source) {
        return source.charAt(random.nextInt(source.length()));
    }

    private static String withoutAmbiguous(String set) {
        return set.chars()
                .filter(c -> AMBIGUOUS.indexOf(c) < 0)
                .collect(StringBuilder::new, StringBuilder::appendCodePoint, StringBuilder::append)
                .toString();
    }
}
