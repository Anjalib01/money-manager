package com.anjali.finance.money_manager.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromMail;

    public void sendMail(String to, String subject, String body){

        try{
            SimpleMailMessage message= new SimpleMailMessage();
            message.setTo(to);
            message.setFrom(fromMail);
            message.setText(body);
            message.setSubject(subject);

            mailSender.send(message);

            log.info("Email sent successfully to={}", to);
        }catch (Exception e){
            log.error("Failed to send email to={}", to, e);
        }

    }
}
