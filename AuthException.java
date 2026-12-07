package com.universidade.matriculas.exception;

/** Credenciais inválidas (HTTP 401). */
public class AuthException extends RuntimeException {
    public AuthException(String mensagem) { super(mensagem); }
}
