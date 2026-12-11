package com.cadastro.integration;

public record EmailRequest(
        String to,
        String subject,
        String text
) {
}