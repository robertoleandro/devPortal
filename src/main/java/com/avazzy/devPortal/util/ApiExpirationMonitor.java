package com.avazzy.devPortal.util;

import com.avazzy.devPortal.entity.ApiRegistration;
import com.avazzy.devPortal.service.ApiRegistryService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
public class ApiExpirationMonitor {

    private final ApiRegistryService apiRegistryService;

    public ApiExpirationMonitor(ApiRegistryService apiRegistryService) {
        this.apiRegistryService = apiRegistryService;
    }

    @Scheduled(fixedRate = 6000)
    public void checkExpiringApis () {
        System.out.println(">>> Verficicando  integridade das APIs no catalogo...");

        List<ApiRegistration> allApis = apiRegistryService.findAll();
        LocalDate thresholdDate = LocalDate.now().plusDays(7);

        for (ApiRegistration api : allApis) {
            if (api.getExpirationDate().isBefore(thresholdDate)) {
                System.err.println("ALERTA CRÍTICO: A API '" + api.getApiName() +
                        "' do sistema '" + api.getSystemName() +
                        "' expira em: " + api.getExpirationDate());
            }
        }
    }
}

