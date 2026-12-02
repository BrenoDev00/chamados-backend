package com.projects.chamados.constants;

import com.projects.chamados.dtos.inputs.LoginInputDTO;
import com.projects.chamados.dtos.outputs.AccessTokenOutputDTO;

public class AuthConstants {
    public static final String LOGIN_EMAIL = "tecnico@email.com";
    public static final String LOGIN_PASSWORD = "senha123";
    public static final String ACCESS_TOKEN = "meu.token.jwt";
    public static final LoginInputDTO LOGIN_INPUT = new LoginInputDTO(LOGIN_EMAIL, LOGIN_PASSWORD);
    public static final AccessTokenOutputDTO ACCESS_TOKEN_OUTPUT = new AccessTokenOutputDTO(ACCESS_TOKEN);
}