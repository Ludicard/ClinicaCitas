package ec.clinica.clinicacitas.tools;

import java.time.*;
import java.time.format.*;
import java.util.*;

import ec.clinica.clinicacitas.logica.*;
import ec.clinica.clinicacitas.model.*;

/**
 * Casos de prueba de caja blanca (cobertura de decisión) de
 * CalculadoraDisponibilidad.calcularBloquesLibres. Cada caso recorre uno de
 * los 6 caminos independientes del grafo de flujo (V(G) = 6).
 *
 * Ejecutar desde el IDE (Run As > Java Application). No usa la base de datos.
 */
public class ProbarCajaBlanca {

	private static final LocalDate LUNES = LocalDate.of(2026, 12, 14);
	private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");

	private static int fallos = 0;

	public static void main(String[] args) {
		System.out.println("Caja blanca: cobertura de decisión de calcularBloquesLibres");
		System.out.println("Fecha de prueba: lunes " + LUNES + " (diaSemana = 1)");
		System.out.println();

		Medico m;

		m = medico(EstadoMedico.INACTIVO);
		horario(m, 1, "08:00", "08:30");
		probar("CB1", "1-2-3-13", m, "");

		m = medico(EstadoMedico.ACTIVO);
		probar("CB2", "1-2-4-5-12-13", m, "");

		m = medico(EstadoMedico.ACTIVO);
		horario(m, 2, "08:00", "08:30");
		probar("CB3", "1-2-4-5-6-5-12-13", m, "");

		m = medico(EstadoMedico.ACTIVO);
		horario(m, 1, "08:00", "08:20");
		probar("CB4", "1-2-4-5-6-7-8-5-12-13", m, "");

		m = medico(EstadoMedico.ACTIVO);
		horario(m, 1, "08:00", "08:30");
		probar("CB5", "1-2-4-5-6-7-8-9-10-11-8-5-12-13", m, "08:00");

		m = medico(EstadoMedico.ACTIVO);
		horario(m, 1, "08:00", "08:30");
		cita(m, "08:00", EstadoCita.PROGRAMADA);
		probar("CB6", "1-2-4-5-6-7-8-9-11-8-5-12-13", m, "");

		System.out.println();
		System.out.println(fallos == 0
				? "Resultado: 6 de 6 casos correctos."
				: "Resultado: " + fallos + " caso(s) con diferencias.");
		if (fallos > 0) {
			System.exit(1);
		}
	}

	private static void probar(String id, String camino, Medico medico, String esperado) {
		List<LocalDateTime> bloques = CalculadoraDisponibilidad.calcularBloquesLibres(medico, LUNES);
		StringJoiner obtenido = new StringJoiner(", ");
		for (LocalDateTime bloque : bloques) {
			obtenido.add(bloque.format(HORA));
		}
		boolean ok = obtenido.toString().equals(esperado);
		if (!ok) {
			fallos++;
		}
		System.out.printf("%-4s camino %-34s esperado [%s] obtenido [%s] %s%n", id, camino,
				esperado, obtenido, ok ? "PASA" : "FALLA");
	}

	private static Medico medico(EstadoMedico estado) {
		Medico medico = new Medico();
		medico.setNombres("Dr. Carlos Pérez");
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

	private static void cita(Medico medico, String hora, EstadoCita estado) {
		Cita cita = new Cita();
		cita.setMedico(medico);
		cita.setFechaHora(LUNES.atTime(LocalTime.parse(hora)));
		cita.setEstado(estado);
		medico.getCitas().add(cita);
	}

}
