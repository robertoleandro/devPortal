package com.avazzy.devPortal.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmailServiceTest {

    @Mock
    private JavaMailSender mailSender;

    @InjectMocks
    private EmailService emailService;

    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    private final PrintStream originalOut = System.out;

    @Test
    @DisplayName("Deve enviar e-mail de alerta com informações corretas")
    void devePrepararEEnviarEmailComInformaçõesCorretas() {
        System.setOut(new PrintStream(outContent));

        String apiName = "Login API";
        String systemName = "Hybris";
        String expirationDate = "2026-05-15";

        emailService.sendAlertEmail(apiName, systemName, expirationDate);

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender, times(1)).send(captor.capture());

        SimpleMailMessage sentMessage = captor.getValue();
        assertThat(sentMessage.getFrom()).isEqualTo("devportal@avazzy.com");
        assertThat(sentMessage.getTo()).isNotNull();
        assertThat(sentMessage.getTo()[0]).isEqualTo("time-ti@empresa.com");
        assertThat(sentMessage.getSubject()).contains("ALERTA CRÍTICO");
        assertThat(sentMessage.getSubject()).contains("Login API");
        assertThat(sentMessage.getText()).contains("Login API");
        assertThat(sentMessage.getText()).contains("Hybris");
        assertThat(sentMessage.getText()).contains("2026-05-15");

        System.setOut(originalOut);
    }

    @Test
    @DisplayName("Deve confirmar envio imprimindo mensagem no console")
    void deveConfirmarEnvioNoConsole() {
        System.setOut(new PrintStream(outContent));

        emailService.sendAlertEmail("Payment API", "SAP", "2026-06-01");

        String output = outContent.toString();
        assertThat(output).contains("E-mail de alerta enviado para a API: Payment API");

        System.setOut(originalOut);
    }

    @Test
    @DisplayName("Deve enviar e-mail mesmo com nomes contendo caracteres especiais")
    void deveEnviarEmailComNomesEspeciais() {
        System.setOut(new PrintStream(outContent));

        emailService.sendAlertEmail("API-Pagamento/v2", "Sistema-ERP-2026", "2026-05-20");

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender, times(1)).send(captor.capture());

        SimpleMailMessage sentMessage = captor.getValue();
        assertThat(sentMessage.getText()).contains("API-Pagamento/v2");
        assertThat(sentMessage.getText()).contains("Sistema-ERP-2026");

        System.setOut(originalOut);
    }

    @Test
    @DisplayName("Deve incluir aviso para renovação de credenciais no corpo do e-mail")
    void deveIncluirAvisoRenovacaoCredenciais() {
        System.setOut(new PrintStream(outContent));

        emailService.sendAlertEmail("Auth API", "Keycloak", "2026-05-18");

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender, times(1)).send(captor.capture());

        SimpleMailMessage sentMessage = captor.getValue();
        assertThat(sentMessage.getText()).contains("renove as credenciais");
        assertThat(sentMessage.getText()).contains("DevPortal");

        System.setOut(originalOut);
    }

    @Test
    @DisplayName("Deve formatar corretamente data de expiração no assunto")
    void deveFormatarDataNoAssunto() {
        System.setOut(new PrintStream(outContent));

        String expirationDate = "2026-12-31";
        emailService.sendAlertEmail("Year-End API", "Finance", expirationDate);

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender, times(1)).send(captor.capture());

        SimpleMailMessage sentMessage = captor.getValue();
        assertThat(sentMessage.getSubject()).isEqualTo("ALERTA CRÍTICO: API Expirando - Year-End API");

        System.setOut(originalOut);
    }

    @Test
    @DisplayName("Deve enviar para o destinatário correto do time de TI")
    void deveEnviarParaDestinatarioCorreto() {
        System.setOut(new PrintStream(outContent));

        emailService.sendAlertEmail("Legacy API", "Mainframe", "2026-05-25");

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender, times(1)).send(captor.capture());

        SimpleMailMessage sentMessage = captor.getValue();
        assertThat(sentMessage.getTo()).hasSize(1);
        assertThat(sentMessage.getTo()[0]).isEqualTo("time-ti@empresa.com");

        System.setOut(originalOut);
    }

    @Test
    @DisplayName("Deve invocar mailSender uma única vez por chamada")
    void deveInvocarMailSenderUmaUnicaVez() {
        System.setOut(new PrintStream(outContent));

        emailService.sendAlertEmail("API Teste", "Sistema Teste", "2026-05-30");

        verify(mailSender, times(1)).send(any(SimpleMailMessage.class));

        System.setOut(originalOut);
    }

    @Test
    @DisplayName("Deve enviar e-mail com nomes longos")
    void deveEnviarEmailComNomesLongos() {
        System.setOut(new PrintStream(outContent));

        String longApiName = "API-Integracao-Orcamento-Financeiro-Corporativo-Sistema-Principal";
        String longSystemName = "Sistema-Gerenciamento-Recursos-Humanos-Empresa-Multinacional-2026";

        emailService.sendAlertEmail(longApiName, longSystemName, "2026-05-22");

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender, times(1)).send(captor.capture());

        SimpleMailMessage sentMessage = captor.getValue();
        assertThat(sentMessage.getText()).contains(longApiName);
        assertThat(sentMessage.getText()).contains(longSystemName);

        System.setOut(originalOut);
    }

    @Test
    @DisplayName("Deve formatar corpo do e-mail com quebras de linha apropriadas")
    void deveFormatarCorpoComQuebrasDeLinhaApropriadas() {
        System.setOut(new PrintStream(outContent));

        emailService.sendAlertEmail("Notification API", "Alert System", "2026-05-28");

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender, times(1)).send(captor.capture());

        SimpleMailMessage sentMessage = captor.getValue();
        String bodyText = sentMessage.getText();
        assertThat(bodyText).startsWith("Atenção");
        assertThat(bodyText).contains("\n");

        System.setOut(originalOut);
    }
}

