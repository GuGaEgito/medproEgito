package com.medpro.medpro.domain.endereco;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record DadosEndereco(
        @NotBlank String logradouro,
        @NotBlank String bairro,
        @NotBlank @Pattern(regexp = "\\d{8}", message = "deve conter 8 dígitos") String cep,
        @NotBlank String cidade,
        @NotBlank @Pattern(regexp = "[A-Za-z]{2}", message = "deve ser a sigla do estado") String uf,
        String numero,
        String complemento) {
}
