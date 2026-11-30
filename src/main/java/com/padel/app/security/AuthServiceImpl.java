package com.padel.app.security;

import com.padel.app.entities.Entrenador;
import com.padel.app.entities.Usuario;
import com.padel.app.entities.enums.RolUsuario;
import com.padel.app.exceptions.NegocioException;
import com.padel.app.repositories.EntrenadorRepository;
import com.padel.app.repositories.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UsuarioRepository usuarioRepository;
    private final EntrenadorRepository entrenadorRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Override
    @Transactional
    public AuthResponse login(AuthRequest request) {
        String emailNormalizado = request.email().trim().toLowerCase();

        Usuario usuario = usuarioRepository.findByEmailAndDeletedAtIsNull(emailNormalizado)
                .orElseThrow(() -> new NegocioException("Credenciales inválidas", HttpStatus.UNAUTHORIZED));

        if (!Boolean.TRUE.equals(usuario.getActivo())
                || !passwordEncoder.matches(request.password(), usuario.getPasswordHash())) {
            throw new NegocioException("Credenciales inválidas", HttpStatus.UNAUTHORIZED);
        }

        Long entrenadorId = null;
        if (usuario.getRol() == RolUsuario.ENTRENADOR) {
            Entrenador entrenador = entrenadorRepository.findByUsuarioIdAndDeletedAtIsNull(usuario.getId())
                    .orElseThrow(() -> new NegocioException(
                            "El usuario no dispone de un perfil de entrenador activo",
                            HttpStatus.FORBIDDEN
                    ));
            entrenadorId = entrenador.getId();
        }

        usuario.setUltimoLogin(LocalDateTime.now());
        String token = jwtService.generarToken(usuario, entrenadorId);
        return new AuthResponse(token);
    }
}
