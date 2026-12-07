package com.universidade.matriculas.exception;

/** Violação de uma regra de negócio (HTTP 400). */
public class RegraNegocioException extends RuntimeException {
    public RegraNegocioException(String mensagem) { super(mensagem); }
}
