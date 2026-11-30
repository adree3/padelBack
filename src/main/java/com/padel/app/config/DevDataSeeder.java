package com.padel.app.config;

import com.padel.app.entities.Alumno;
import com.padel.app.entities.Club;
import com.padel.app.entities.Entrenador;
import com.padel.app.entities.Pista;
import com.padel.app.entities.Servicio;
import com.padel.app.entities.Usuario;
import com.padel.app.entities.enums.ModalidadPago;
import com.padel.app.entities.enums.RolUsuario;
import com.padel.app.entities.enums.SuperficiePista;
import com.padel.app.entities.enums.TipoFacturacion;
import com.padel.app.entities.enums.TipoPared;
import com.padel.app.repositories.AlumnoRepository;
import com.padel.app.repositories.ClubRepository;
import com.padel.app.repositories.EntrenadorRepository;
import com.padel.app.repositories.PistaRepository;
import com.padel.app.repositories.ServicioRepository;
import com.padel.app.repositories.UsuarioRepository;
import com.padel.app.security.UsuarioAutenticado;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Component
@Profile("dev")
@RequiredArgsConstructor
public class DevDataSeeder implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final EntrenadorRepository entrenadorRepository;
    private final ClubRepository clubRepository;
    private final PistaRepository pistaRepository;
    private final ServicioRepository servicioRepository;
    private final AlumnoRepository alumnoRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        if (usuarioRepository.count() > 0) {
            log.info("DevDataSeeder: la base de datos ya contiene usuarios. Omitiendo carga inicial.");
            return;
        }

        log.info("DevDataSeeder: poblando base de datos de desarrollo con datos semilla...");

        try {
            TenantContext.setTenantId(1L);

            Usuario usuarioTino = new Usuario();
            usuarioTino.setDni("12345678A");
            usuarioTino.setNombre("Tino");
            usuarioTino.setApellidos("Enoges");
            usuarioTino.setEmail("tino@enoges.es");
            usuarioTino.setPasswordHash(passwordEncoder.encode("123"));
            usuarioTino.setTelefono("600111222");
            usuarioTino.setRol(RolUsuario.ENTRENADOR);
            usuarioTino.setActivo(Boolean.TRUE);
            usuarioTino = usuarioRepository.save(usuarioTino);

            Entrenador entrenadorTino = new Entrenador();
            entrenadorTino.setUsuario(usuarioTino);
            entrenadorTino.setNombreComercial("Padel Enoges");
            entrenadorTino.setIbanCobros("ES9121000418450200051332");
            entrenadorTino.setHorasAntelacionCancelacion(24);
            entrenadorTino.setMoneda("EUR");
            entrenadorTino = entrenadorRepository.save(entrenadorTino);

            TenantContext.setTenantId(entrenadorTino.getId());
            establecerContextoAuditoria(usuarioTino, entrenadorTino.getId());

            Club club = new Club();
            club.setEntrenador(entrenadorTino);
            club.setNombre("Padel Enoges");
            club.setDireccion("Av. del Pádel, 10");
            club.setNotas("Club principal de la escuela");
            club.setColorHex("#16A34A");
            club = clubRepository.save(club);

            Pista pistaCristal = new Pista();
            pistaCristal.setClub(club);
            pistaCristal.setEntrenador(entrenadorTino);
            pistaCristal.setNombre("Pista 1 - Cristal Cubierta");
            pistaCristal.setEsCubierta(Boolean.TRUE);
            pistaCristal.setSuperficie(SuperficiePista.MOQUETA_AZUL);
            pistaCristal.setTipoPared(TipoPared.CRISTAL);
            pistaCristal.setCapacidadMaxima(4);

            Pista pistaMuro = new Pista();
            pistaMuro.setClub(club);
            pistaMuro.setEntrenador(entrenadorTino);
            pistaMuro.setNombre("Pista 2 - Muro Exterior");
            pistaMuro.setEsCubierta(Boolean.FALSE);
            pistaMuro.setSuperficie(SuperficiePista.MOQUETA_VERDE);
            pistaMuro.setTipoPared(TipoPared.MURO);
            pistaMuro.setCapacidadMaxima(4);

            pistaRepository.saveAll(List.of(pistaCristal, pistaMuro));

            Servicio claseSuelta = new Servicio();
            claseSuelta.setEntrenador(entrenadorTino);
            claseSuelta.setNombre("Clase Suelta");
            claseSuelta.setDescripcion("Sesión suelta de entrenamiento");
            claseSuelta.setTipoFacturacion(TipoFacturacion.CLASE_SUELTA);
            claseSuelta.setPrecio(new BigDecimal("15.00"));
            claseSuelta.setActivo(Boolean.TRUE);

            Servicio bono10 = new Servicio();
            bono10.setEntrenador(entrenadorTino);
            bono10.setNombre("Bono 10 Clases");
            bono10.setDescripcion("Bono prepago de 10 clases");
            bono10.setTipoFacturacion(TipoFacturacion.BONO_CLASES);
            bono10.setPrecio(new BigDecimal("120.00"));
            bono10.setNumeroClasesIncluidas(10);
            bono10.setDiasCaducidad(90);
            bono10.setActivo(Boolean.TRUE);

            servicioRepository.saveAll(List.of(claseSuelta, bono10));

            Alumno adrian = new Alumno();
            adrian.setEntrenador(entrenadorTino);
            adrian.setNombre("Adrián");
            adrian.setApellidos("Alonso");
            adrian.setApodo("Adri");
            adrian.setDni("87654321B");
            adrian.setTelefono("600333444");
            adrian.setEmail("adrian.alonso@enoges.es");
            adrian.setNivelJuego("3.5");
            adrian.setModalidadPagoDefecto(ModalidadPago.BONO);
            adrian.setSaldoActual(BigDecimal.ZERO);
            adrian.setClasesRecuperarDisponibles(0);
            adrian = alumnoRepository.save(adrian);

            Alumno serafin = new Alumno();
            serafin.setEntrenador(entrenadorTino);
            serafin.setNombre("Serafín");
            serafin.setApellidos("Alonso");
            serafin.setApodo("Sera");
            serafin.setTelefono("600555666");
            serafin.setNivelJuego("2.5");
            serafin.setModalidadPagoDefecto(ModalidadPago.POR_CLASE);
            serafin.setSaldoActual(BigDecimal.ZERO);
            serafin.setClasesRecuperarDisponibles(0);
            serafin.setPagadorHabitualNombre("Adrián Alonso");
            serafin.setResponsablePago(adrian);
            alumnoRepository.save(serafin);

            log.info("DevDataSeeder: datos semilla cargados correctamente (entrenadorId={}, login=tino@enoges.es).",
                    entrenadorTino.getId());
        } finally {
            TenantContext.clear();
            SecurityContextHolder.clearContext();
        }
    }

    private void establecerContextoAuditoria(Usuario usuario, Long entrenadorId) {
        UsuarioAutenticado principal = new UsuarioAutenticado(
                usuario.getId(),
                usuario.getEmail(),
                usuario.getRol(),
                entrenadorId
        );
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                principal,
                null,
                List.of(new SimpleGrantedAuthority("ROLE_" + usuario.getRol().name()))
        );
        SecurityContextHolder.getContext().setAuthentication(auth);
    }
}
