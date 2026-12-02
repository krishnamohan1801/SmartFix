package com.smartfix;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class JavaMailSenderConfigurationTest {

    @Autowired
    private JavaMailSender javaMailSender;

    @Test
    void initializesJavaMailSenderWithoutSendingEmail() {
        assertNotNull(javaMailSender);
    }
}
