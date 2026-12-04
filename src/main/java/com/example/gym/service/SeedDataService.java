package com.example.gym.service;

import com.example.gym.entity.Actividad;
import com.example.gym.entity.Clase;
import com.example.gym.entity.Instructor;
import com.example.gym.entity.PlanSuscripcion;
import com.example.gym.entity.Sala;
import com.example.gym.entity.SuscripcionUsuario;
import com.example.gym.entity.Usuario;
import com.example.gym.entity.enums.CicloPlan;
import com.example.gym.entity.enums.EstadoSuscripcion;
import com.example.gym.repository.ActividadRepository;
import com.example.gym.repository.ClaseRepository;
import com.example.gym.repository.InstructorRepository;
import com.example.gym.repository.PlanSuscripcionRepository;
import com.example.gym.repository.SalaRepository;
import com.example.gym.repository.SuscripcionUsuarioRepository;
import com.example.gym.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

@Slf4j
@Service
@RequiredArgsConstructor
public class SeedDataService {

    private final UsuarioRepository usuarioRepository;
    private final PlanSuscripcionRepository planRepository;
    private final SuscripcionUsuarioRepository suscripcionRepository;
    private final ActividadRepository actividadRepository;
    private final SalaRepository salaRepository;
    private final InstructorRepository instructorRepository;
    private final ClaseRepository claseRepository;
    private final ResourceLoader resourceLoader;
    private final PasswordEncoder passwordEncoder;

    // Archivo de datos de usuarios: nombre,dni,email,password,pais,telefono
    @Transactional
    public int poblarUsuarios() {
        if (usuarioRepository.count() > 0) {
            return 0;
        }
        List<String> lines = readLines("classpath:seed/usuarios.csv");
        for (int i = 1; i < lines.size(); i++) {
            String[] fields = lines.get(i).split(",");
            if (fields.length < 6) {
                continue;
            }
            Usuario usuario = new Usuario();
            usuario.setNombre(fields[0].trim());
            usuario.setDni(fields[1].trim());
            usuario.setEmail(fields[2].trim());
            usuario.setPassword(passwordEncoder.encode(fields[3].trim()));
            usuario.setPais(fields[4].trim());
            usuario.setTelefono(fields[5].trim());
            usuarioRepository.save(usuario);
        }
        log.info("Usuarios iniciales cargados desde seed/usuarios.csv: {}", lines.size() - 1);
        return lines.size() - 1;
    }

    // Archivo de datos de planes: nombre,precio,ciclo,accesoSala,accesoClases,activo
    @Transactional
    public int poblarPlanes() {
        if (planRepository.count() > 0) {
            return 0;
        }
        List<String> lines = readLines("classpath:seed/planes.csv");
        for (int i = 1; i < lines.size(); i++) {
            String[] fields = lines.get(i).split(",");
            if (fields.length < 6) {
                continue;
            }
            PlanSuscripcion plan = new PlanSuscripcion();
            plan.setNombre(fields[0].trim());
            plan.setPrecio(new BigDecimal(fields[1].trim()));
            plan.setCiclo(CicloPlan.valueOf(fields[2].trim().toUpperCase()));
            plan.setAccesoSala(Boolean.parseBoolean(fields[3].trim()));
            plan.setAccesoClases(Boolean.parseBoolean(fields[4].trim()));
            plan.setActivo(Boolean.parseBoolean(fields[5].trim()));
            planRepository.save(plan);
        }
        log.info("Planes iniciales cargados desde seed/planes.csv: {}", lines.size() - 1);
        return lines.size() - 1;
    }

    // Archivo de datos de suscripciones: dniUsuario,nombrePlan,estado,fechaInicio,fechaFin
    @Transactional
    public int poblarSuscripciones() {
        if (suscripcionRepository.count() > 0) {
            return 0;
        }
        List<String> lines = readLines("classpath:seed/suscripciones.csv");
        for (int i = 1; i < lines.size(); i++) {
            String[] fields = lines.get(i).split(",");
            if (fields.length < 5) {
                continue;
            }
            String dni = fields[0].trim();
            String nombrePlan = fields[1].trim();
            String estadoStr = fields[2].trim();
            LocalDateTime fechaInicio = LocalDateTime.parse(fields[3].trim());
            LocalDateTime fechaFin = LocalDateTime.parse(fields[4].trim());

            Optional<Usuario> usuarioOpt = usuarioRepository.findByDni(dni);
            Optional<PlanSuscripcion> planOpt = planRepository.findByNombreIgnoreCase(nombrePlan);

            if (usuarioOpt.isPresent() && planOpt.isPresent()) {
                Usuario usuario = usuarioOpt.get();
                PlanSuscripcion plan = planOpt.get();

                SuscripcionUsuario suscripcion = new SuscripcionUsuario();
                suscripcion.setUsuario(usuario);
                suscripcion.setPlan(plan);
                suscripcion.setEstado(EstadoSuscripcion.valueOf(estadoStr.toUpperCase()));
                suscripcion.setFechaInicio(fechaInicio);
                suscripcion.setFechaFin(fechaFin);
                suscripcionRepository.save(suscripcion);
            }
        }
        log.info("Suscripciones iniciales cargadas desde seed/suscripciones.csv");
        return lines.size() - 1;
    }

    // Archivo de datos de actividades: nombre,descripcion,duracion
    @Transactional
    public int poblarActividades() {
        if (actividadRepository.count() > 0) {
            return 0;
        }
        List<String> lines = readLines("classpath:seed/actividades.csv");
        for (int i = 1; i < lines.size(); i++) {
            String[] fields = lines.get(i).split(",");
            if (fields.length < 3) {
                continue;
            }
            actividadRepository.save(Actividad.builder()
                    .nombre(fields[0].trim())
                    .descripcion(fields[1].trim())
                    .duracion(Integer.parseInt(fields[2].trim()))
                    .build());
        }
        return Math.max(0, lines.size() - 1);
    }

    // Archivo de datos de salas: nombre,capacidadTotal
    @Transactional
    public int poblarSalas() {
        if (salaRepository.count() > 0) {
            return 0;
        }
        List<String> lines = readLines("classpath:seed/salas.csv");
        for (int i = 1; i < lines.size(); i++) {
            String[] fields = lines.get(i).split(",");
            if (fields.length < 2) {
                continue;
            }
            salaRepository.save(Sala.builder()
                    .nombre(fields[0].trim())
                    .capacidadTotal(Integer.parseInt(fields[1].trim()))
                    .build());
        }
        return Math.max(0, lines.size() - 1);
    }

    // Archivo de datos de instructores: nombre,telefono,especialidades,activo
    @Transactional
    public int poblarInstructores() {
        if (instructorRepository.count() > 0) {
            return 0;
        }
        List<String> lines = readLines("classpath:seed/instructores.csv");
        for (int i = 1; i < lines.size(); i++) {
            String[] fields = lines.get(i).split(",");
            if (fields.length < 4) {
                continue;
            }
            instructorRepository.save(Instructor.builder()
                    .nombre(fields[0].trim())
                    .telefono(fields[1].trim())
                    .especialidades(fields[2].trim())
                    .activo(Boolean.parseBoolean(fields[3].trim()))
                    .build());
        }
        return Math.max(0, lines.size() - 1);
    }

    // Clases próximas de ejemplo calculadas dinámicamente a partir de mañana
    @Transactional
    public int poblarClases() {
        if (claseRepository.count() > 0) {
            return 0;
        }
        LocalDate manana = LocalDate.now().plusDays(1);
        int creadas = 0;
        creadas += crearClaseSeed("Spinning", "Sala Ciclo", "Carlos Ruiz", manana.atTime(9, 0), 15);
        creadas += crearClaseSeed("Yoga", "Sala Zen", "Elena Vega", manana.atTime(11, 0), 12);
        creadas += crearClaseSeed("CrossFit", "Box Funcional", "Marcos Díaz", manana.atTime(18, 0), 10);
        creadas += crearClaseSeed("Pilates", "Sala Zen", "Elena Vega", manana.plusDays(1).atTime(10, 0), 12);
        return creadas;
    }

    private int crearClaseSeed(String nombreActividad, String nombreSala, String nombreInstructor,
                               LocalDateTime inicio, int capacidad) {
        Optional<Actividad> actividad = actividadRepository.findByNombreIgnoreCase(nombreActividad);
        Optional<Sala> sala = salaRepository.findByNombreIgnoreCase(nombreSala);
        Optional<Instructor> instructor = instructorRepository.findByNombreIgnoreCase(nombreInstructor);
        if (actividad.isEmpty() || sala.isEmpty() || instructor.isEmpty()) {
            return 0;
        }
        claseRepository.save(Clase.builder()
                .actividad(actividad.get())
                .sala(sala.get())
                .instructor(instructor.get())
                .fechaInicio(inicio)
                .fechaFin(inicio.plusMinutes(actividad.get().getDuracion()))
                .capacidad(capacidad)
                .build());
        return 1;
    }

    private List<String> readLines(String location) {
        List<String> lines = new ArrayList<>();
        Resource resource = resourceLoader.getResource(location);
        if (!resource.exists()) {
            log.info("Seed file not found: {}", location);
            return lines;
        }
        try (InputStream stream = resource.getInputStream()) {
            Scanner scanner = new Scanner(stream, StandardCharsets.UTF_8);
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                if (!line.isEmpty() && !line.startsWith("#")) {
                    lines.add(line);
                }
            }
        } catch (java.io.IOException exception) {
            log.info("Seed file could not be read: {} - {}", location, exception.getMessage());
        }
        return lines;
    }
}
