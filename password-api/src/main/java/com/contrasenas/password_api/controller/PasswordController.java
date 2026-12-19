package com.contrasenas.password_api.controller;

import com.contrasenas.password_api.dto.PasswordResponse;
import com.contrasenas.password_api.service.PasswordService;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/passwords")
public class PasswordController {

    private final PasswordService passwordService;

    public PasswordController(PasswordService passwordService) {
        this.passwordService = passwordService;
    }

    @GetMapping("/generate")
    public ResponseEntity<PasswordResponse> generatePassword(
            @RequestParam(defaultValue = "16") int length,
            @RequestParam(defaultValue = "true") boolean lower,
            @RequestParam(defaultValue = "true") boolean upper,
            @RequestParam(defaultValue = "true") boolean digits,
            @RequestParam(defaultValue = "true") boolean symbols,
            @RequestParam(defaultValue = "false") boolean excludeAmbiguous) {

        PasswordResponse response = passwordService.generatePassword(length, lower, upper, digits, symbols, excludeAmbiguous);
        // Una contraseña nunca debe quedar guardada en cachés intermedias ni del navegador
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(response);
    }
}
