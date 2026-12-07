package ec.clinica.clinicacitas.model;

import java.time.*;

import jakarta.persistence.*;

import org.openxava.annotations.*;
import org.openxava.model.*;

import lombok.*;

/**
 * Cita de un paciente con un médico.
 *
 * Discrepancia 2: creadaPorUsuario está en el ER pero no en el diagrama de
 * clases. Se incluye como relación opcional.
 *
 * Discrepancia 4: la regla "no hay dos citas activas para el mismo médico y
 * la misma fechaHora" necesita un índice único parcial
 * (WHERE estado <> 'CANCELADA'). No se puede expresar con anotaciones JPA ni
 * OpenXava, así que no se implementa en esta fase.
 */
@Entity @Getter @Setter
@Tab(properties = "fechaHora, paciente.apellidos, paciente.nombres, medico.nombres, estado",
	defaultOrder = "${fechaHora} desc")
public class Cita extends Identifiable {

	@ManyToOne(optional = false, fetch = FetchType.LAZY) @Required
	@DescriptionsList(descriptionProperties = "apellidos, nombres")
	Paciente paciente;

	@ManyToOne(optional = false, fetch = FetchType.LAZY) @Required
	@DescriptionsList(descriptionProperties = "nombres")
	Medico medico;

	@Required
	LocalDateTime fechaHora;

	@Enumerated(EnumType.STRING) @Column(length = 20) @Required
	EstadoCita estado;

	@ManyToOne(optional = true, fetch = FetchType.LAZY)
	@JoinColumn(name = "creada_por_usuario_id")
	@DescriptionsList(descriptionProperties = "correo")
	Usuario creadaPorUsuario;

}
