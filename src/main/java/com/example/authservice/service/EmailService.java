package com.example.authservice.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);

    public void sendVerificationEmail(String email, String verificationToken) {
        logger.info("Sending verification email to: {}", email);
        logger.info("Verification token: {}", verificationToken);
        logger.info("Verification URL: http://localhost:8080/api/auth/verify-email?token={}", verificationToken);
    }
}
