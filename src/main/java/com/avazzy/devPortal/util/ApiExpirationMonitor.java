package com.avazzy.devPortal.util;

import com.avazzy.devPortal.entity.ApiRegistration;
import com.avazzy.devPortal.service.ApiRegistryService;
import com.avazzy.devPortal.service.EmailService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
public class ApiExpirationMonitor {

    private final ApiRegistryService apiRegistryService;
    private final EmailService emailService;

    public ApiExpirationMonitor(ApiRegistryService apiRegistryService, EmailService emailService) {
        this.apiRegistryService = apiRegistryService;
        this.emailService = emailService;
    }

    @Scheduled(fixedRate = 6000) // Roda uma vez por dia (24h)
    public void checkAndNotify() {
        LocalDate thresholdDate = LocalDate.now().plusDays(7);

        apiRegistryService.findAll().stream()
                .filter(api -> api.getExpirationDate().isBefore(thresholdDate))
                .forEach(api -> {
                    emailService.sendAlertEmail(
                            api.getApiName(),
                            api.getSystemName(),
                            api.getExpirationDate().toString()
                    );
                });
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

