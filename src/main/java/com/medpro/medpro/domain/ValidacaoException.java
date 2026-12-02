package com.medpro.medpro.domain;

/**
 * Violação de regra de negócio. O TratadorDeErros converte em 400 Bad Request com {"mensagem": "..."}.
 */
public class ValidacaoException extends RuntimeException {

    public ValidacaoException(String mensagem) {
        super(mensagem);
    }
}
