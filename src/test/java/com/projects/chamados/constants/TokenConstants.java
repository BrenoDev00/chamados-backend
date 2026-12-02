package com.projects.chamados.constants;

public class TokenConstants {
    // HS256 exige chave com pelo menos 32 bytes
    public static final String SECRET_KEY = "chave-secreta-de-teste-com-mais-de-32-caracteres";
    public static final String OTHER_SECRET_KEY = "outra-chave-secreta-de-teste-com-mais-de-32-caracteres";
    public static final String TECHNICIAN_EMAIL = "tecnico@email.com";

    public static final String AUTHORIZATION_HEADER = "Authorization";
    public static final String FORMATTED_TOKEN = "meu.token.jwt";
    public static final String BEARER_AUTHORIZATION = "Bearer " + FORMATTED_TOKEN;
    public static final String BASIC_AUTHORIZATION = "Basic " + FORMATTED_TOKEN;
    public static final String INVALID_TOKEN = "token-invalido";
}