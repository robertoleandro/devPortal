package com.avazzy.devPortal.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.UUID;

@Entity
public class ApiRegistration{

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @NotBlank(message = "O campo do sistema é obrigatório")
    private String systemName;
    @NotBlank(message = "O nome da API é obrigatório")
    private String apiName;
    @NotBlank(message = "A URL base é obrigatória")
    private String baseUrl;
    @NotNull
    @FutureOrPresent(message = "A data de expiração deve ser hoje ou no futuro")
    private LocalDate expirationDate;
    private String status;

    public ApiRegistration() {}

    public ApiRegistration(String systemName, String apiName, String baseUrl, LocalDate expirationDate, String status) {
        this.systemName = systemName;
        this.apiName = apiName;
        this.baseUrl = baseUrl;
        this.expirationDate = expirationDate;
        this.status = status;
    }

    public UUID getId() {
        return id;
    }

    public String getSystemName() {
        return systemName;
    }

    public String getApiName() {
        return apiName;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public LocalDate getExpirationDate() {
        return expirationDate;
    }

    public String getStatus() {
        return status;
    }
}

