/**
 * ============================================================================
 * Project       : PayPilot - Bill Management System
 * Module        : Authentication
 * Class         : EmailService
 *
 * Description   :
 * This service is responsible for sending emails.
 * It uses Spring Boot's JavaMailSender to send
 * HTML emails such as OTP and password reset messages.
 *
 * Author        : Saketh Kumar
24 July 2026
 * Version       : 1.0
 * ============================================================================
 */

package com.paypilot.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

/**
 * Handles email sending operations.
 */
/**
 * Represents the EmailService Java component.
 *
 * @author Saketh Kumar
 */

@Service
public class EmailService {

    /** Used to create and send emails. */
    @Autowired
    private JavaMailSender mailSender;

    /**
     * Sends an HTML email to the specified recipient.
     *
     * @param to Recipient's email address.
     * @param subject Subject of the email.
     * @param body HTML content of the email.
     */
    public void send(String to, String subject, String body) {

        try {

            /** Create a new email message. */
            MimeMessage message = mailSender.createMimeMessage();

            /** Configure the email details. */
            MimeMessageHelper helper =
                    new MimeMessageHelper(message, true, "UTF-8");

            /** Set recipient, subject and email content. */
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(body, true);

            /** Send the email. */
            mailSender.send(message);

        } catch (MessagingException e) {

            /** Throw an exception if sending fails. */
            throw new RuntimeException("Failed to send email", e);
        }
    }
}
