package ec.clinica.clinicacitas.logica;

import java.time.*;
import java.util.*;

import ec.clinica.clinicacitas.model.*;

/**
 * Calcula los bloques libres de 30 minutos de un médico en una fecha.
 *
 * Requisitos que cubre: RF 3.2 (mostrar solo horarios libres), RF 7.2
 * (dividir la jornada en bloques de 30 minutos) y RF 8.2 (no aceptar citas
 * en horarios bloqueados).
 *
 * Reglas:
 * - Si el médico no está ACTIVO, no tiene bloques libres.
 * - Solo cuentan los horarios del día de la semana de la fecha. diaSemana
 *   sigue la norma ISO de java.time.DayOfWeek: 1 = lunes ... 7 = domingo
 *   (responde la pregunta P7 de la fase anterior).
 * - Un bloque solo entra si cabe completo antes de horaFin.
 * - Un bloque está ocupado si se cruza con un bloqueo o con una cita que no
 *   esté CANCELADA. Una cita cancelada libera su horario (CU-05).
 *
 * Los intervalos son semiabiertos [inicio, fin): un bloque que termina a las
 * 10:00 no choca con un bloqueo que empieza a las 10:00.
 */
public class CalculadoraDisponibilidad {

	public static final int DURACION_BLOQUE_MIN = 30;

	private CalculadoraDisponibilidad() {
	}

	/**
	 * Devuelve, en orden, la hora de inicio de cada bloque libre del médico en
	 * la fecha indicada. Devuelve una lista vacía si no hay bloques libres.
	 */
	public static List<LocalDateTime> calcularBloquesLibres(Medico medico, LocalDate fecha) {
		Objects.requireNonNull(medico, "El médico es obligatorio");
		Objects.requireNonNull(fecha, "La fecha es obligatoria");

		List<LocalDateTime> libres = new ArrayList<>();
		if (medico.getEstado() != EstadoMedico.ACTIVO) {
			return libres;
		}

		int dia = fecha.getDayOfWeek().getValue();
		for (Horario horario : coleccion(medico.getHorarios())) {
			if (horario.getDiaSemana() != dia) {
				continue;
			}
			// Se trabaja en minutos del día para no pasar de la medianoche
			// (LocalTime.plusMinutes da la vuelta a las 00:00).
			int minuto = horario.getHoraInicio().toSecondOfDay() / 60;
			int fin = horario.getHoraFin().toSecondOfDay() / 60;
			while (minuto + DURACION_BLOQUE_MIN <= fin) {
				LocalDateTime bloque = fecha.atStartOfDay().plusMinutes(minuto);
				if (!estaOcupado(medico, bloque)) {
					libres.add(bloque);
				}
				minuto += DURACION_BLOQUE_MIN;
			}
		}
		Collections.sort(libres);
		return libres;
	}

	/**
	 * Indica si el bloque que empieza en inicioBloque se cruza con un bloqueo
	 * del médico o con una de sus citas activas.
	 */
	static boolean estaOcupado(Medico medico, LocalDateTime inicioBloque) {
		LocalDateTime finBloque = inicioBloque.plusMinutes(DURACION_BLOQUE_MIN);
		for (Bloqueo bloqueo : coleccion(medico.getBloqueos())) {
			if (seCruzan(inicioBloque, finBloque, bloqueo.getInicio(), bloqueo.getFin())) {
				return true;
			}
		}
		for (Cita cita : coleccion(medico.getCitas())) {
			LocalDateTime inicioCita = cita.getFechaHora();
			LocalDateTime finCita = inicioCita.plusMinutes(DURACION_BLOQUE_MIN);
			if (cita.getEstado() != EstadoCita.CANCELADA
					&& seCruzan(inicioBloque, finBloque, inicioCita, finCita)) {
				return true;
			}
		}
		return false;
	}

	/** Dos intervalos semiabiertos [a1, a2) y [b1, b2) se cruzan si a1 < b2 y b1 < a2. */
	private static boolean seCruzan(LocalDateTime a1, LocalDateTime a2, LocalDateTime b1, LocalDateTime b2) {
		return a1.isBefore(b2) && b1.isBefore(a2);
	}

	/** Las colecciones de una entidad nueva pueden ser null. */
	private static <T> Collection<T> coleccion(Collection<T> valores) {
		return valores == null ? Collections.emptyList() : valores;
	}

}
