package com.avazzy.devPortal.util;

import com.avazzy.devPortal.entity.ApiRegistration;
import com.avazzy.devPortal.service.ApiRegistryService;
import com.avazzy.devPortal.service.EmailService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ApiExpirationMonitorTest {

    @Mock
    private ApiRegistryService apiRegistryService;

    @Mock
    private EmailService emailService;

    @InjectMocks
    private ApiExpirationMonitor apiExpirationMonitor;

    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    private final PrintStream originalOut = System.out;
    private final ByteArrayOutputStream errContent = new ByteArrayOutputStream();
    private final PrintStream originalErr = System.err;

    @BeforeEach
    void setUpStreams() {
        System.setOut(new PrintStream(outContent));
        System.setErr(new PrintStream(errContent));
        outContent.reset();
        errContent.reset();
    }

    @AfterEach
    void restoreStreams() {
        System.setOut(originalOut);
        System.setErr(originalErr);
    }

    @Test
    void notifiesWhenApisExpireWithinSevenDays() {
        LocalDate today = LocalDate.now();
        ApiRegistration expiringApi = new ApiRegistration("System1", "API1", "url1", today.plusDays(3), "ACTIVE");
        ApiRegistration nonExpiringApi = new ApiRegistration("System2", "API2", "url2", today.plusDays(10), "ACTIVE");

        when(apiRegistryService.findAll()).thenReturn(List.of(expiringApi, nonExpiringApi));

        apiExpirationMonitor.checkAndNotify();

        verify(emailService).sendAlertEmail("API1", "System1", today.plusDays(3).toString());
        verify(emailService, never()).sendAlertEmail("API2", "System2", today.plusDays(10).toString());
    }

    @Test
    void doesNotNotifyWhenNoApisExpireWithinSevenDays() {
        LocalDate today = LocalDate.now();
        ApiRegistration nonExpiringApi = new ApiRegistration("System1", "API1", "url1", today.plusDays(10), "ACTIVE");

        when(apiRegistryService.findAll()).thenReturn(List.of(nonExpiringApi));

        apiExpirationMonitor.checkAndNotify();

        verify(emailService, never()).sendAlertEmail(anyString(), anyString(), anyString());
    }

    @Test
    void doesNotNotifyWhenApiExpiresExactlySevenDaysFromNow() {
        LocalDate today = LocalDate.now();
        ApiRegistration apiOnThreshold = new ApiRegistration("System1", "API1", "url1", today.plusDays(7), "ACTIVE");

        when(apiRegistryService.findAll()).thenReturn(List.of(apiOnThreshold));

        apiExpirationMonitor.checkAndNotify();

        verify(emailService, never()).sendAlertEmail(anyString(), anyString(), anyString());
    }

    @Test
    void notifiesMultipleExpiringApis() {
        LocalDate today = LocalDate.now();
        ApiRegistration expiringApi1 = new ApiRegistration("System1", "API1", "url1", today.plusDays(1), "ACTIVE");
        ApiRegistration expiringApi2 = new ApiRegistration("System2", "API2", "url2", today.plusDays(5), "ACTIVE");
        ApiRegistration nonExpiringApi = new ApiRegistration("System3", "API3", "url3", today.plusDays(8), "ACTIVE");

        when(apiRegistryService.findAll()).thenReturn(List.of(expiringApi1, expiringApi2, nonExpiringApi));

        apiExpirationMonitor.checkAndNotify();

        verify(emailService).sendAlertEmail("API1", "System1", today.plusDays(1).toString());
        verify(emailService).sendAlertEmail("API2", "System2", today.plusDays(5).toString());
        verify(emailService, never()).sendAlertEmail("API3", "System3", today.plusDays(8).toString());
    }

    @Test
    void printsAlertsForExpiringApis() {
        LocalDate today = LocalDate.now();
        ApiRegistration expiringApi = new ApiRegistration("System1", "API1", "url1", today.plusDays(3), "ACTIVE");
        ApiRegistration nonExpiringApi = new ApiRegistration("System2", "API2", "url2", today.plusDays(10), "ACTIVE");

        when(apiRegistryService.findAll()).thenReturn(List.of(expiringApi, nonExpiringApi));

        apiExpirationMonitor.checkExpiringApis();

        String output = outContent.toString();
        String errorOutput = errContent.toString();
        assert(output.contains(">>> Verficicando  integridade das APIs no catalogo..."));
        assert(errorOutput.contains("ALERTA CRÍTICO: A API 'API1' do sistema 'System1' expira em: " + today.plusDays(3)));
        assert(!errorOutput.contains("ALERTA CRÍTICO: A API 'API2'"));
    }

    @Test
    void printsNoAlertsWhenNoApisExpireWithinSevenDays() {
        LocalDate today = LocalDate.now();
        ApiRegistration nonExpiringApi = new ApiRegistration("System1", "API1", "url1", today.plusDays(10), "ACTIVE");

        when(apiRegistryService.findAll()).thenReturn(List.of(nonExpiringApi));

        apiExpirationMonitor.checkExpiringApis();

        String output = outContent.toString();
        String errorOutput = errContent.toString();
        assert(output.contains(">>> Verficicando  integridade das APIs no catalogo..."));
        assert(!errorOutput.contains("ALERTA CRÍTICO"));
    }

    @Test
    void printsAlertsForMultipleExpiringApis() {
        LocalDate today = LocalDate.now();
        ApiRegistration expiringApi1 = new ApiRegistration("System1", "API1", "url1", today.plusDays(1), "ACTIVE");
        ApiRegistration expiringApi2 = new ApiRegistration("System2", "API2", "url2", today.plusDays(5), "ACTIVE");

        when(apiRegistryService.findAll()).thenReturn(List.of(expiringApi1, expiringApi2));

        apiExpirationMonitor.checkExpiringApis();

        String output = outContent.toString();
        String errorOutput = errContent.toString();
        assert(output.contains(">>> Verficicando  integridade das APIs no catalogo..."));
        assert(errorOutput.contains("ALERTA CRÍTICO: A API 'API1' do sistema 'System1' expira em: " + today.plusDays(1)));
        assert(errorOutput.contains("ALERTA CRÍTICO: A API 'API2' do sistema 'System2' expira em: " + today.plusDays(5)));
    }

    @Test
    void doesNotPrintAlertWhenApiExpiresExactlySevenDaysFromNow() {
        LocalDate today = LocalDate.now();
        ApiRegistration apiOnThreshold = new ApiRegistration("System1", "API1", "url1", today.plusDays(7), "ACTIVE");

        when(apiRegistryService.findAll()).thenReturn(List.of(apiOnThreshold));

        apiExpirationMonitor.checkExpiringApis();

        String output = outContent.toString();
        String errorOutput = errContent.toString();
        assert(output.contains(">>> Verficicando  integridade das APIs no catalogo..."));
        assert(!errorOutput.contains("ALERTA CRÍTICO"));
    }
}
