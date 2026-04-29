package com.avazzy.devPortal.controller;

import com.avazzy.devPortal.controller.ApiRegistryController;
import com.avazzy.devPortal.service.ApiRegistryService;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ApiRegistryController.class) // Carrega apenas a camada web
class ApiRegistryControllerTest {

    @Autowired
    private MockMvc mockMvc; // Simula requisições HTTP

    @MockitoBean
    private ApiRegistryService service; // Mock do service exigido pelo controller


    @Test
    void deveRetornarErroAoSalvarApiComDataPassada() throws Exception {
        // JSON com data de 2020 (passado)
        String jsonInvalido = """
            {
                "systemName": "Erro",
                "apiName": "Test",
                "baseUrl": "http://test.com",
                "expirationDate": "2020-01-01",
                "status": "ACTIVE"
            }
            """;

        mockMvc.perform(post("/api/v1/registries")
                        .header("X-API-KEY", "admin123") // Incluindo a chave do seu Interceptor!
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonInvalido))
                .andExpect(status().isBadRequest()); // Espera um 400 Bad Request
    }
}

