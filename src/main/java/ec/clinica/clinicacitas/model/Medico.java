package ec.clinica.clinicacitas.model;

import java.util.*;

import jakarta.persistence.*;

import org.openxava.annotations.*;
import org.openxava.model.*;

import lombok.*;

/**
 * Médico de la clínica. Un usuario tiene como máximo un perfil de médico:
 * la columna usuario_id es única.
 */
@Entity @Getter @Setter
@Tab(properties = "nombres, especialidad.nombre, estado, usuario.correo")
public class Medico extends Identifiable {

	@Column(length = 120) @Required
	String nombres;

	@Enumerated(EnumType.STRING) @Column(length = 20) @Required
	EstadoMedico estado;

	@OneToOne(optional = true, fetch = FetchType.LAZY)
	@JoinColumn(name = "usuario_id", unique = true)
	@DescriptionsList(descriptionProperties = "correo")
	Usuario usuario;

	@ManyToOne(optional = false, fetch = FetchType.LAZY) @Required
	@DescriptionsList(descriptionProperties = "nombre")
	Especialidad especialidad;

	@OneToMany(mappedBy = "medico")
	@ListProperties("diaSemana, horaInicio, horaFin")
	Collection<Horario> horarios;

	@OneToMany(mappedBy = "medico")
	@ListProperties("inicio, fin, motivo")
	Collection<Bloqueo> bloqueos;

	@OneToMany(mappedBy = "medico")
	@ListProperties("fechaHora, paciente.apellidos, paciente.nombres, estado")
	Collection<Cita> citas;

}
