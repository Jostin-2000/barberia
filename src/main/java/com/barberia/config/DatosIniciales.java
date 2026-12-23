package com.barberia.config;

import com.barberia.model.Barbero;
import com.barberia.model.Cliente;
import com.barberia.model.EstadoTurno;
import com.barberia.model.Servicio;
import com.barberia.model.Turno;
import com.barberia.repository.BarberoRepository;
import com.barberia.repository.ClienteRepository;
import com.barberia.repository.ServicioRepository;
import com.barberia.repository.TurnoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * ============================================================
 *  CAPA CONFIG
 * ============================================================
 * Clases que preparan la aplicación al arrancar.
 *
 * DatosIniciales carga datos de EJEMPLO la primera vez (cuando no hay barberos),
 * para que puedas probar todo sin escribir nada antes.
 *
 * @Component = "Spring, crea un objeto de esta clase y adminístralo" (un bean).
 *   @Service, @Repository y @RestController son variantes de @Component con un nombre
 *   que indica su papel.
 * CommandLineRunner = Spring ejecuta el método run() justo después de arrancar.
 */
@Component
public class DatosIniciales implements CommandLineRunner {

    private final BarberoRepository barberoRepository;
    private final ServicioRepository servicioRepository;
    private final ClienteRepository clienteRepository;
    private final TurnoRepository turnoRepository;

    /**
     * INYECCIÓN DE DEPENDENCIAS por constructor:
     * no hacemos "new BarberoRepository()". Spring ve que el constructor los necesita
     * y nos pasa los objetos que ya creó. Por eso los atributos pueden ser "final".
     */
    public DatosIniciales(BarberoRepository barberoRepository, ServicioRepository servicioRepository,
                          ClienteRepository clienteRepository, TurnoRepository turnoRepository) {
        this.barberoRepository = barberoRepository;
        this.servicioRepository = servicioRepository;
        this.clienteRepository = clienteRepository;
        this.turnoRepository = turnoRepository;
    }

    /**
     * @Transactional: todo lo de este método se guarda junto (o nada, si algo falla).
     */
    @Override
    @Transactional
    public void run(String... args) {
        if (barberoRepository.count() > 0) {
            return; // ya hay datos: no se crea nada otra vez
        }

        // ---------- Barberos con su horario ----------
        Barbero andres = barberoRepository.save(
                new Barbero("Andrés Molina", "Cortes clásicos", LocalTime.of(9, 0), LocalTime.of(18, 0)));
        Barbero kevin = barberoRepository.save(
                new Barbero("Kevin Ortiz", "Degradados y diseños", LocalTime.of(10, 0), LocalTime.of(19, 0)));
        Barbero luis = barberoRepository.save(
                new Barbero("Luis Herrera", "Barba y afeitado", LocalTime.of(9, 0), LocalTime.of(17, 0)));

        // ---------- Servicios (precio entre comillas para que BigDecimal sea exacto) ----------
        Servicio corte = servicioRepository.save(
                new Servicio("Corte de cabello", 30, new BigDecimal("6.00"), "Corte a tijera o máquina"));
        Servicio degradado = servicioRepository.save(
                new Servicio("Degradado (fade)", 45, new BigDecimal("8.00"), "Degradado con acabado a navaja"));
        Servicio barba = servicioRepository.save(
                new Servicio("Arreglo de barba", 20, new BigDecimal("4.00"), "Perfilado y toalla caliente"));
        servicioRepository.save(
                new Servicio("Corte + barba", 50, new BigDecimal("9.00"), "El combo completo"));
        servicioRepository.save(
                new Servicio("Corte para niño", 25, new BigDecimal("5.00"), "Hasta 12 años"));

        // ---------- Algunos turnos de ejemplo para el próximo día abierto ----------
        LocalDate dia = LocalDate.now();
        if (dia.getDayOfWeek() == DayOfWeek.SUNDAY) {
            dia = dia.plusDays(1); // los domingos está cerrado
        }
        Cliente mateo = clienteRepository.save(new Cliente("Mateo Vásquez", "0991112233"));
        Cliente sofia = clienteRepository.save(new Cliente("Sofía Cedeño", "0984445566"));
        Cliente bruno = clienteRepository.save(new Cliente("Bruno Zambrano", "0977778899"));

        Turno primero = turnoRepository.save(new Turno(mateo, andres, corte, dia, LocalTime.of(9, 30), null));
        primero.setEstado(EstadoTurno.COMPLETADO); // se guarda solo gracias a @Transactional
        turnoRepository.save(new Turno(sofia, kevin, degradado, dia, LocalTime.of(16, 0), "Degradado bajo"));
        turnoRepository.save(new Turno(bruno, luis, barba, dia, LocalTime.of(16, 30), null));
    }
}
