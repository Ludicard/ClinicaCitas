package ec.clinica.clinicacitas.model;

import java.util.*;

import jakarta.persistence.*;

import org.openxava.annotations.*;
import org.openxava.model.*;

import lombok.*;

/**
 * Especialidad médica. El nombre es único.
 */
@Entity @Getter @Setter
public class Especialidad extends Identifiable {

	@Column(length = 80, unique = true) @Required
	String nombre;

	/** En el diagrama es boolean, no un enum como en Medico (pregunta P6). */
	boolean estado;

	@OneToMany(mappedBy = "especialidad")
	@ListProperties("nombres, estado")
	Collection<Medico> medicos;

}
