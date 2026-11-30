package com.padel.app.security;

import com.padel.app.entities.Usuario;
import com.padel.app.entities.enums.RolUsuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;

@Service
public class JwtService {

    private static final String CLAIM_USUARIO_ID = "usuarioId";
    private static final String CLAIM_ROL = "rol";
    private static final String CLAIM_ENTRENADOR_ID = "entrenadorId";

    private final SecretKey claveFirma;
    private final long expiracionMs;

    public JwtService(
            @Value("${app.jwt.secret}") String secretoBase64,
            @Value("${app.jwt.expiration-ms:86400000}") long expiracionMs
    ) {
        this.claveFirma = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secretoBase64));
        this.expiracionMs = expiracionMs;
    }

    public String generarToken(Usuario usuario, Long entrenadorId) {
        Instant ahora = Instant.now();
        Instant expiracion = ahora.plusMillis(expiracionMs);

        JwtBuilder builder = Jwts.builder()
                .subject(usuario.getEmail())
                .claim(CLAIM_USUARIO_ID, usuario.getId())
                .claim(CLAIM_ROL, usuario.getRol().name())
                .issuedAt(Date.from(ahora))
                .expiration(Date.from(expiracion));

        if (entrenadorId != null) {
            builder.claim(CLAIM_ENTRENADOR_ID, entrenadorId);
        }

        return builder.signWith(claveFirma).compact();
    }

    public Claims validarYExtraerClaims(String token) {
        return Jwts.parser()
                .verifyWith(claveFirma)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public boolean esTokenValido(String token) {
        try {
            validarYExtraerClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException ex) {
            return false;
        }
    }

    public UsuarioAutenticado extraerUsuarioAutenticado(Claims claims) {
        String email = claims.getSubject();
        Number usuarioIdNum = claims.get(CLAIM_USUARIO_ID, Number.class);
        String rolTexto = claims.get(CLAIM_ROL, String.class);
        Number entrenadorIdNum = claims.get(CLAIM_ENTRENADOR_ID, Number.class);

        if (email == null || usuarioIdNum == null || rolTexto == null) {
            throw new JwtException("El token JWT no contiene los claims obligatorios");
        }

        return new UsuarioAutenticado(
                usuarioIdNum.longValue(),
                email,
                RolUsuario.valueOf(rolTexto),
                entrenadorIdNum != null ? entrenadorIdNum.longValue() : null
        );
    }
}
