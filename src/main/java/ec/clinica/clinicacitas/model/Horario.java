package ec.clinica.clinicacitas.model;

import java.time.*;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import org.openxava.annotations.*;
import org.openxava.model.*;

import lombok.*;

/**
 * Jornada semanal de un médico.
 */
@Entity @Getter @Setter
@Tab(properties = "medico.nombres, diaSemana, horaInicio, horaFin")
public class Horario extends Identifiable {

	@ManyToOne(optional = false, fetch = FetchType.LAZY) @Required
	@DescriptionsList(descriptionProperties = "nombres")
	Medico medico;

	/** De 1 a 7. Falta definir qué día es el 1 (pregunta P7). */
	@Min(1) @Max(7)
	int diaSemana;

	@Required
	LocalTime horaInicio;

	@Required
	LocalTime horaFin;

}
