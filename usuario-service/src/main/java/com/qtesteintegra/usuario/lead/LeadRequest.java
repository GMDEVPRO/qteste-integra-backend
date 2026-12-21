package com.qtesteintegra.usuario.lead;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record LeadRequest(
        @NotBlank @Size(max = 120) String nome,
        @NotBlank @Email @Size(max = 160) String email,
        @NotBlank @Size(max = 25) String whatsapp,
        @Size(max = 120) String empresa,
        @Size(max = 60) String provedor,
        @Size(max = 60) String interesse,
        @Size(max = 2000) String mensagem,
        @NotNull @AssertTrue(message = "É necessário aceitar a política de privacidade") Boolean aceiteLgpd) {
}
