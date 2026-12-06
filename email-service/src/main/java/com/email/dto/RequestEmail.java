package com.email.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record RequestEmail(
        @NotBlank(message = "O destinatário é obrigatório")
        @Email(message = "E-mail do destinatário inválido")
        String to,

        @NotBlank(message = "O assunto é obrigatório")
        String subject,

        @NotBlank(message = "O texto é obrigatório")
        String text
) {
}
