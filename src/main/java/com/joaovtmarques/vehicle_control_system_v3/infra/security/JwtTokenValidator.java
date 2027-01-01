package com.joaovtmarques.vehicle_control_system_v3.infra.security;

import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;

@Component
public class JwtTokenValidator {

  private final String secret;
  private final String issuer;

  public JwtTokenValidator(
      @Value("${api.security.token.secret}") String secret,
      @Value("${api.security.token.issuer:auth-api}") String issuer) {
    this.secret = secret;
    this.issuer = issuer;
  }

  public Optional<AuthenticatedUser> validateToken(String token) {
    try {
      Algorithm algorithm = Algorithm.HMAC256(secret);
      DecodedJWT decoded = JWT.require(algorithm)
          .withIssuer(issuer)
          .build()
          .verify(token);

      String userIdClaim = decoded.getClaim("userId").asString();
      String subject = userIdClaim != null ? userIdClaim : decoded.getSubject();
      String role = decoded.getClaim("role").asString();

      return Optional.of(new AuthenticatedUser(
          UUID.fromString(subject),
          role != null ? role.toUpperCase() : "USER"));
    } catch (JWTVerificationException | IllegalArgumentException e) {
      return Optional.empty();
    }
  }
}