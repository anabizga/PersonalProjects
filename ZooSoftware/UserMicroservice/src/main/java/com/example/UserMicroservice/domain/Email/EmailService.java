package com.example.UserMicroservice.domain.Email;

import com.example.UserMicroservice.domain.dto.ContactDTO;
import com.example.UserMicroservice.domain.dto.UtilizatorCuContacteDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

@Service
public class EmailService {
    @Autowired
    private JavaMailSender mailSender;

    public void sendUserUpdateEmail(UtilizatorCuContacteDTO user) {
        String username = user.getUtilizator().getNume() + " " + user.getUtilizator().getPrenume();
        String to = null;
        for(ContactDTO contactDTO: user.getContacte()){
            if(contactDTO.getTip().equals("Email")){
                to = contactDTO.getInformatie();
            }
        }
        if (to == null || to.isBlank()) {
            throw new IllegalStateException("Emailul destinatarului nu este setat!");
        }

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject("Date actualizate");
        message.setText("Salut " + username + ", un administrator ți-a modificat datele contului." + user);
        message.setFrom("clod01032003@yahoo.com");

        mailSender.send(message);
    }
}