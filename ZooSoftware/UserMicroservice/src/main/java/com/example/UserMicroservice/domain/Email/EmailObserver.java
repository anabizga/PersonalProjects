package com.example.UserMicroservice.domain.Email;

import com.example.UserMicroservice.domain.dto.UtilizatorCuContacteDTO;
import org.springframework.stereotype.Component;

import java.util.Observable;
import java.util.Observer;

@Component
public class EmailObserver implements Observer {

    private final EmailService emailService;

    public EmailObserver(EmailService emailService) {
        this.emailService = emailService;
    }

    @Override
    public void update(Observable o, Object arg) {
        if (arg instanceof UtilizatorCuContacteDTO user) {
            System.out.println("🟢 EmailObserver: am fost notificat despre update-ul userului: " + user.getUtilizator().getUsername());
            emailService.sendUserUpdateEmail(user);
        }
    }
}