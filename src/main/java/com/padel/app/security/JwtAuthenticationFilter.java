package com.padel.app.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.padel.app.config.TenantContext;
import com.padel.app.entities.enums.RolUsuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String PREFIJO_BEARER = "Bearer ";
    private static final String CABECERA_TENANT_IMPERSONATION = "X-Tenant-Id";

    private final JwtService jwtService;
    private final ObjectMapper objectMapper;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        String cabeceraAuth = request.getHeader(HttpHeaders.AUTHORIZATION);

        if (cabeceraAuth == null || !cabeceraAuth.startsWith(PREFIJO_BEARER)) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = cabeceraAuth.substring(PREFIJO_BEARER.length()).trim();
        if (token.isEmpty()) {
            escribirErrorNoAutorizado(request, response, "Token JWT vacío");
            return;
        }

        UsuarioAutenticado usuarioAutenticado;
        try {
            Claims claims = jwtService.validarYExtraerClaims(token);
            usuarioAutenticado = jwtService.extraerUsuarioAutenticado(claims);
        } catch (JwtException | IllegalArgumentException ex) {
            escribirErrorNoAutorizado(request, response, "Token JWT inválido o expirado");
            return;
        }

        Long tenantIdResuelto = resolverTenantId(usuarioAutenticado, request, response);
        if (response.isCommitted()) {
            return;
        }

        try {
            if (tenantIdResuelto != null) {
                TenantContext.setTenantId(tenantIdResuelto);
            }

            List<SimpleGrantedAuthority> authorities = List.of(
                    new SimpleGrantedAuthority("ROLE_" + usuarioAutenticado.rol().name())
            );

            UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                    usuarioAutenticado,
                    null,
                    authorities
            );
            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authentication);

            filterChain.doFilter(request, response);
        } finally {
            TenantContext.clear();
        }
    }

    private Long resolverTenantId(
            UsuarioAutenticado usuario,
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException {
        if (usuario.entrenadorId() != null) {
            return usuario.entrenadorId();
        }

        if (usuario.rol() == RolUsuario.SUPERADMIN) {
            String cabeceraImpersonation = request.getHeader(CABECERA_TENANT_IMPERSONATION);
            if (cabeceraImpersonation != null && !cabeceraImpersonation.isBlank()) {
                try {
                    Long idSuplantado = Long.parseLong(cabeceraImpersonation.trim());
                    if (idSuplantado <= 0) {
                        throw new NumberFormatException("El identificador de tenant debe ser positivo");
                    }
                    return idSuplantado;
                } catch (NumberFormatException ex) {
                    escribirErrorBadRequest(
                            request,
                            response,
                            "La cabecera " + CABECERA_TENANT_IMPERSONATION + " debe ser un identificador numérico positivo"
                    );
                }
            }
        }
        return null;
    }

    private void escribirErrorNoAutorizado(
            HttpServletRequest request,
            HttpServletResponse response,
            String detalle
    ) throws IOException {
        escribirProblemDetail(request, response, HttpStatus.UNAUTHORIZED, "No autorizado", "urn:padel:error:autenticacion", detalle);
    }

    private void escribirErrorBadRequest(
            HttpServletRequest request,
            HttpServletResponse response,
            String detalle
    ) throws IOException {
        escribirProblemDetail(request, response, HttpStatus.BAD_REQUEST, "Tenant inválido", "urn:padel:error:tenant", detalle);
    }

    private void escribirProblemDetail(
            HttpServletRequest request,
            HttpServletResponse response,
            HttpStatus status,
            String titulo,
            String tipo,
            String detalle
    ) throws IOException {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detalle);
        problem.setTitle(titulo);
        problem.setType(URI.create(tipo));
        problem.setInstance(URI.create(request.getRequestURI()));
        problem.setProperty("timestamp", Instant.now());

        response.setStatus(status.value());
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        objectMapper.writeValue(response.getWriter(), problem);
    }
}
