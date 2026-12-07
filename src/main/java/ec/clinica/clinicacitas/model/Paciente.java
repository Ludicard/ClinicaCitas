package ec.clinica.clinicacitas.model;

import java.util.*;

import jakarta.persistence.*;

import org.openxava.annotations.*;
import org.openxava.model.*;

import lombok.*;

/**
 * Perfil de paciente. Un usuario tiene como máximo un perfil de paciente:
 * la columna usuario_id es única.
 */
@Entity @Getter @Setter
@Tab(properties = "cedula, apellidos, nombres, telefono, usuario.correo")
public class Paciente extends Identifiable {

	@Column(length = 80) @Required
	String nombres;

	@Column(length = 80) @Required
	String apellidos;

	@Column(length = 10, unique = true) @Required
	String cedula;

	@Column(length = 15)
	String telefono;

	@OneToOne(optional = true, fetch = FetchType.LAZY)
	@JoinColumn(name = "usuario_id", unique = true)
	@DescriptionsList(descriptionProperties = "correo")
	Usuario usuario;

	@OneToMany(mappedBy = "paciente")
	@ListProperties("fechaHora, medico.nombres, estado")
	Collection<Cita> citas;

}
