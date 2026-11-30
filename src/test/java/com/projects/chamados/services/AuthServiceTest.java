package com.projects.chamados.services;

import com.projects.chamados.exceptions.UnauthorizedException;
import com.projects.chamados.utils.Constants;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import static com.projects.chamados.constants.AuthConstants.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {
    @InjectMocks
    private AuthService authService;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private TokenService tokenService;

    @Test
    public void login() {
        var authenticationRequest = new UsernamePasswordAuthenticationToken(LOGIN_EMAIL, LOGIN_PASSWORD);

        when(this.authenticationManager.authenticate(authenticationRequest)).thenReturn(authenticationRequest);
        when(this.tokenService.generateAccessToken(LOGIN_EMAIL)).thenReturn(ACCESS_TOKEN);

        var accessToken = this.authService.login(LOGIN_INPUT);

        assertThat(accessToken).isEqualTo(ACCESS_TOKEN_OUTPUT);
    }

    @Test
    public void loginThrowsExceptionInvalidCredentials() {
        var authenticationRequest = new UsernamePasswordAuthenticationToken(LOGIN_EMAIL, LOGIN_PASSWORD);

        when(this.authenticationManager.authenticate(authenticationRequest))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        assertThatThrownBy(() -> this.authService.login(LOGIN_INPUT))
                .isInstanceOf(UnauthorizedException.class)
                .hasMessage(Constants.INVALID_CREDENTIALS);

        verifyNoInteractions(this.tokenService);
    }
}