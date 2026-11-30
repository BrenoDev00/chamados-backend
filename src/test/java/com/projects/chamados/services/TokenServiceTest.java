package com.projects.chamados.services;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

import static com.projects.chamados.constants.TokenConstants.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class TokenServiceTest {
    @InjectMocks
    private TokenService tokenService;

    @Mock
    private HttpServletRequest request;

    @BeforeEach
    public void setUp() {
        ReflectionTestUtils.setField(this.tokenService, "secretKey", SECRET_KEY);
    }

    private SecretKey buildKey(String secret) {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    @Test
    public void generateAccessToken() {
        var token = this.tokenService.generateAccessToken(TECHNICIAN_EMAIL);

        assertThat(token).isNotBlank();
        // um JWT é composto por header.payload.signature
        assertThat(token.split("\\.")).hasSize(3);
    }

    @Test
    public void generateAccessTokenContainsSubjectAndExpirationOf24Hours() {
        var token = this.tokenService.generateAccessToken(TECHNICIAN_EMAIL);

        var claims = Jwts.parser().setSigningKey(this.buildKey(SECRET_KEY))
                .build()
                .parseClaimsJws(token)
                .getBody();

        var durationInSeconds = (claims.getExpiration().getTime() - claims.getIssuedAt().getTime()) / 1000;

        assertThat(claims.getSubject()).isEqualTo(TECHNICIAN_EMAIL);
        assertThat(durationInSeconds).isCloseTo(86400L, within(1L));
    }

    @Test
    public void validateAccessToken() {
        var token = this.tokenService.generateAccessToken(TECHNICIAN_EMAIL);

        var subject = this.tokenService.validateAccessToken(token);

        assertThat(subject).isEqualTo(TECHNICIAN_EMAIL);
    }

    @Test
    public void validateAccessTokenReturnsNullWhenTokenIsMalformed() {
        var subject = this.tokenService.validateAccessToken(INVALID_TOKEN);

        assertThat(subject).isNull();
    }

    @Test
    public void validateAccessTokenReturnsNullWhenTokenIsNull() {
        var subject = this.tokenService.validateAccessToken(null);

        assertThat(subject).isNull();
    }

    @Test
    public void validateAccessTokenReturnsNullWhenSignedWithAnotherKey() {
        var tokenSignedWithOtherKey = Jwts.builder()
                .setSubject(TECHNICIAN_EMAIL)
                .setIssuedAt(Date.from(Instant.now()))
                .setExpiration(Date.from(Instant.now().plusSeconds(3600)))
                .signWith(this.buildKey(OTHER_SECRET_KEY))
                .compact();

        var subject = this.tokenService.validateAccessToken(tokenSignedWithOtherKey);

        assertThat(subject).isNull();
    }

    @Test
    public void validateAccessTokenReturnsNullWhenTokenIsExpired() {
        var expiredToken = Jwts.builder()
                .setSubject(TECHNICIAN_EMAIL)
                .setIssuedAt(Date.from(Instant.now().minusSeconds(7200)))
                .setExpiration(Date.from(Instant.now().minusSeconds(3600)))
                .signWith(this.buildKey(SECRET_KEY))
                .compact();

        var subject = this.tokenService.validateAccessToken(expiredToken);

        assertThat(subject).isNull();
    }

    @Test
    public void getFormattedToken() {
        when(this.request.getHeader(AUTHORIZATION_HEADER)).thenReturn(BEARER_AUTHORIZATION);

        var formattedToken = this.tokenService.getFormattedToken(this.request);

        assertThat(formattedToken).isEqualTo(FORMATTED_TOKEN);
    }

    @Test
    public void getFormattedTokenReturnsNullWhenHeaderIsMissing() {
        when(this.request.getHeader(AUTHORIZATION_HEADER)).thenReturn(null);

        var formattedToken = this.tokenService.getFormattedToken(this.request);

        assertThat(formattedToken).isNull();
    }

    @Test
    public void getFormattedTokenReturnsNullWhenHeaderDoesNotStartWithBearer() {
        when(this.request.getHeader(AUTHORIZATION_HEADER)).thenReturn(BASIC_AUTHORIZATION);

        var formattedToken = this.tokenService.getFormattedToken(this.request);

        assertThat(formattedToken).isNull();
    }
}