package com.cadastro.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UsuarioRequest(

        @NotBlank(message = "O nome é obrigatório")
        String nome,

        @NotNull(message = "O dia do aniversário é obrigatório")
        @Min(value = 1, message = "O dia deve ser entre 1 e 31")
        @Max(value = 31, message = "O dia deve ser entre 1 e 31")
        Integer diaAniversario,

        @NotNull(message = "O mês do aniversário é obrigatório")
        @Min(value = 1, message = "O mês deve ser entre 1 e 12")
        @Max(value = 12, message = "O mês deve ser entre 1 e 12")
        Integer mesAniversario
) {
}
