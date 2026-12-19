package com.contrasenas.password_api.controller;

import com.contrasenas.password_api.service.PasswordService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasLength;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PasswordController.class)
@Import(PasswordService.class)
class PasswordControllerTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void generaContrasenaConMetadatos() throws Exception {
        mvc.perform(get("/api/passwords/generate").param("length", "20"))
                .andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", "no-store"))
                .andExpect(jsonPath("$.password", hasLength(20)))
                .andExpect(jsonPath("$.length").value(20))
                .andExpect(jsonPath("$.strength").exists())
                .andExpect(jsonPath("$.entropyBits").isNumber());
    }

    @Test
    void longitudInvalidaDevuelve400() throws Exception {
        mvc.perform(get("/api/passwords/generate").param("length", "99999999"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void parametroNoNumericoDevuelve400() throws Exception {
        mvc.perform(get("/api/passwords/generate").param("length", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Valor no válido para el parámetro 'length'."));
    }

    @Test
    void sinTiposDeCaracterDevuelve400() throws Exception {
        mvc.perform(get("/api/passwords/generate")
                        .param("lower", "false").param("upper", "false")
                        .param("digits", "false").param("symbols", "false"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Debes seleccionar al menos un tipo de carácter."));
    }

    @Test
    void corsPermiteSoloElFrontendConfigurado() throws Exception {
        mvc.perform(get("/api/passwords/generate").header("Origin", "http://localhost:5173"))
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"));
        mvc.perform(get("/api/passwords/generate").header("Origin", "https://evil.example"))
                .andExpect(status().isForbidden());
    }
}
