package ec.clinica.clinicacitas.model;

import java.time.*;

import jakarta.persistence.*;

import org.openxava.annotations.*;
import org.openxava.model.*;

import lombok.*;

/**
 * Registro de auditoría (RNF-07).
 */
@Entity @Getter @Setter
@Tab(properties = "fecha, usuario.correo, accion, detalle", defaultOrder = "${fecha} desc")
public class Bitacora extends Identifiable {

	/** Obligatorio según el diseño. Ver la pregunta P9 sobre acciones del sistema. */
	@ManyToOne(optional = false, fetch = FetchType.LAZY) @Required
	@DescriptionsList(descriptionProperties = "correo")
	Usuario usuario;

	@Column(length = 60) @Required
	String accion;

	@Required
	LocalDateTime fecha;

	@Column(length = 500) @TextArea
	String detalle;

}
