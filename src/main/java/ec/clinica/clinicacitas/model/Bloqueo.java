package ec.clinica.clinicacitas.model;

import java.time.*;

import jakarta.persistence.*;

import org.openxava.annotations.*;
import org.openxava.model.*;

import lombok.*;

/**
 * Periodo en que un médico no está disponible.
 *
 * Discrepancia 1: el diagrama de clases usa datetime (inicio, fin) y el ER
 * usa fecha_inicio y fecha_fin. Decisión: LocalDateTime con los nombres del
 * diagrama de clases.
 */
@Entity @Getter @Setter
@Tab(properties = "medico.nombres, inicio, fin, motivo")
public class Bloqueo extends Identifiable {

	@ManyToOne(optional = false, fetch = FetchType.LAZY) @Required
	@DescriptionsList(descriptionProperties = "nombres")
	Medico medico;

	@Required
	LocalDateTime inicio;

	@Required
	LocalDateTime fin;

	@Column(length = 200)
	String motivo;

}
