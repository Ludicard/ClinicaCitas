package ec.clinica.clinicacitas.tools;

import java.time.*;
import java.time.format.*;
import java.util.*;

import ec.clinica.clinicacitas.logica.*;
import ec.clinica.clinicacitas.model.*;

/**
 * Ejecuta CalculadoraDisponibilidad con datos en memoria para comprobar que la
 * función se activa y responde bien en cada escenario, antes de integrarla en
 * una pantalla. No necesita la base de datos.
 *
 * Ejecutar desde el IDE (Run As > Java Application) o con:
 *   mvn compile exec:java -Dexec.mainClass=ec.clinica.clinicacitas.tools.ProbarBloquesLibres
 */
public class ProbarBloquesLibres {

	private static final LocalDate LUNES = LocalDate.of(2026, 12, 14);
	private static final LocalDate MARTES = LUNES.plusDays(1);
	private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");

	private static int fallos = 0;

	public static void main(String[] args) {
		System.out.println("Prueba de CalculadoraDisponibilidad.calcularBloquesLibres");
		System.out.println("Fecha base: lunes " + LUNES + " (diaSemana = 1)");
		System.out.println();

		Medico m;

		m = medico(EstadoMedico.ACTIVO);
		horario(m, 1, "08:00", "10:00");
		probar("E1", "Jornada de 08:00 a 10:00 sin citas", m, LUNES, "08:00, 08:30, 09:00, 09:30");

		m = medico(EstadoMedico.ACTIVO);
		horario(m, 1, "08:00", "10:00");
		cita(m, LUNES, "08:30", EstadoCita.PROGRAMADA);
		probar("E2", "Cita programada a las 08:30", m, LUNES, "08:00, 09:00, 09:30");

		m = medico(EstadoMedico.ACTIVO);
		horario(m, 1, "08:00", "10:00");
		cita(m, LUNES, "08:30", EstadoCita.CANCELADA);
		probar("E3", "Cita cancelada a las 08:30 (libera el bloque)", m, LUNES, "08:00, 08:30, 09:00, 09:30");

		m = medico(EstadoMedico.ACTIVO);
		horario(m, 1, "08:00", "10:00");
		bloqueo(m, LUNES, "09:00", "10:00");
		probar("E4", "Bloqueo de 09:00 a 10:00", m, LUNES, "08:00, 08:30");

		m = medico(EstadoMedico.INACTIVO);
		horario(m, 1, "08:00", "10:00");
		probar("E5", "Médico inactivo", m, LUNES, "");

		m = medico(EstadoMedico.ACTIVO);
		horario(m, 1, "08:00", "10:00");
		probar("E6", "Martes, el médico solo atiende los lunes", m, MARTES, "");

		m = medico(EstadoMedico.ACTIVO);
		horario(m, 1, "08:00", "09:45");
		probar("E7", "Jornada de 08:00 a 09:45 (no múltiplo de 30)", m, LUNES, "08:00, 08:30, 09:00");

		m = medico(EstadoMedico.ACTIVO);
		horario(m, 1, "10:00", "09:00");
		probar("E8", "Horario inválido: inicio después del fin", m, LUNES, "");

		m = medico(EstadoMedico.ACTIVO);
		horario(m, 1, "14:00", "15:00");
		horario(m, 1, "08:00", "09:00");
		probar("E9", "Dos jornadas el mismo día, registradas en desorden", m, LUNES, "08:00, 08:30, 14:00, 14:30");

		m = medico(EstadoMedico.ACTIVO);
		horario(m, 1, "08:00", "10:00");
		cita(m, LUNES, "08:15", EstadoCita.PROGRAMADA);
		probar("E10", "Cita fuera de la grilla a las 08:15", m, LUNES, "09:00, 09:30");

		m = medico(EstadoMedico.ACTIVO);
		horario(m, 1, "23:00", "23:59");
		probar("E11", "Jornada que termina cerca de la medianoche", m, LUNES, "23:00");

		System.out.println();
		System.out.println(fallos == 0
				? "Resultado: 11 de 11 escenarios correctos."
				: "Resultado: " + fallos + " escenario(s) con diferencias.");
		if (fallos > 0) {
			System.exit(1);
		}
	}

	private static void probar(String id, String descripcion, Medico medico, LocalDate fecha, String esperado) {
		List<LocalDateTime> bloques = CalculadoraDisponibilidad.calcularBloquesLibres(medico, fecha);
		StringJoiner obtenido = new StringJoiner(", ");
		for (LocalDateTime bloque : bloques) {
			obtenido.add(bloque.format(HORA));
		}
		boolean ok = obtenido.toString().equals(esperado);
		if (!ok) {
			fallos++;
		}
		System.out.printf("%-4s %-52s %-2d bloque(s) [%s] %s%n", id, descripcion, bloques.size(),
				obtenido, ok ? "OK" : "FALLA (esperado [" + esperado + "])");
	}

	private static Medico medico(EstadoMedico estado) {
		Medico medico = new Medico();
		medico.setNombres("Ana María Torres");
		medico.setEstado(estado);
		medico.setHorarios(new ArrayList<>());
		medico.setBloqueos(new ArrayList<>());
		medico.setCitas(new ArrayList<>());
		return medico;
	}

	private static void horario(Medico medico, int dia, String inicio, String fin) {
		Horario horario = new Horario();
		horario.setMedico(medico);
		horario.setDiaSemana(dia);
		horario.setHoraInicio(LocalTime.parse(inicio));
		horario.setHoraFin(LocalTime.parse(fin));
		medico.getHorarios().add(horario);
	}

	private static void bloqueo(Medico medico, LocalDate fecha, String inicio, String fin) {
		Bloqueo bloqueo = new Bloqueo();
		bloqueo.setMedico(medico);
		bloqueo.setInicio(fecha.atTime(LocalTime.parse(inicio)));
		bloqueo.setFin(fecha.atTime(LocalTime.parse(fin)));
		bloqueo.setMotivo("Reunión médica");
		medico.getBloqueos().add(bloqueo);
	}

	private static void cita(Medico medico, LocalDate fecha, String hora, EstadoCita estado) {
		Cita cita = new Cita();
		cita.setMedico(medico);
		cita.setFechaHora(fecha.atTime(LocalTime.parse(hora)));
		cita.setEstado(estado);
		medico.getCitas().add(cita);
	}

}
