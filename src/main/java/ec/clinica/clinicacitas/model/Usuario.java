package ec.clinica.clinicacitas.model;

import java.time.*;
import java.util.*;

import jakarta.persistence.*;

import org.openxava.annotations.*;
import org.openxava.model.*;

import lombok.*;

/**
 * Cuenta de acceso al sistema. Su rol puede ser PACIENTE, RECEPCIONISTA,
 * MEDICO o ADMINISTRADOR.
 *
 * La clave primaria "id" (UUID de 32 caracteres) se hereda de Identifiable.
 *
 * passwordHash queda fuera del listado (@Tab), se enmascara en el formulario
 * (@Password) y no aparece en la vista "Consulta".
 */
@Entity @Getter @Setter
@Tab(properties = "correo, rol, estado, consentimientoFecha")
@View(name = "Consulta", members = "correo; rol, estado; consentimientoFecha; bitacoras")
public class Usuario extends Identifiable {

	@Column(length = 100, unique = true) @Required
	String correo;

	@Column(length = 100) @Required @Password
	String passwordHash;

	@Enumerated(EnumType.STRING) @Column(length = 20) @Required
	Rol rol;

	@Enumerated(EnumType.STRING) @Column(length = 20) @Required
	EstadoUsuario estado;

	/** Fecha del consentimiento de tratamiento de datos (LOPDP, RNF-16). */
	LocalDateTime consentimientoFecha;

	@OneToMany(mappedBy = "usuario")
	@ListProperties("fecha, accion, detalle")
	Collection<Bitacora> bitacoras;

}
