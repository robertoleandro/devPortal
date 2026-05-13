package com.avazzy.devPortal.service;


import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendAlertEmail(String apiName, String systemName, String expirationDate) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("devportal@avazzy.com");
        message.setTo("time-ti@empresa.com"); // E-mail do time responsável
        message.setSubject("ALERTA CRÍTICO: API Expirando - " + apiName);
        message.setText("Atenção,\n\nA API '" + apiName + "' do sistema '" + systemName +
                "' expirará em " + expirationDate + ".\n\nPor favor, renove as credenciais no DevPortal.");

        mailSender.send(message);
        System.out.println("E-mail de alerta enviado para a API: " + apiName);
    }
}
