import org.openqa.selenium.*;
import org.openqa.selenium.firefox.*;
import org.openqa.selenium.support.ui.*;
import java.nio.file.*;
import java.time.Duration;
import java.util.*;

/**
 * Crea datos de ejemplo por la interfaz de OpenXava y toma las capturas de la Fase 4.
 * Uso: Capturar <carpetaCapturas> [datos|capturas|todo]
 */
public class Capturar {

	static final String B = "http://localhost:8080/clinicacitas";
	static FirefoxDriver d;
	static Path out;

	public static void main(String[] a) throws Exception {
		out = Path.of(a[0]);
		String modo = a.length > 1 ? a[1] : "todo";
		FirefoxOptions o = new FirefoxOptions();
		o.addArguments("-headless", "--width=1366", "--height=900");
		o.addPreference("intl.accept_languages", "es-ES, es");
		d = new FirefoxDriver(o);
		d.manage().timeouts().implicitlyWait(Duration.ofSeconds(3));
		try {
			if (modo.equals("todo") || modo.equals("capturas")) {
				d.get(B + "/"); pausa(1500); foto("01_inicio", false);
			}
			login();
			if (modo.equals("todo") || modo.equals("datos")) datos();
			if (modo.equals("datos2")) datos2();
			if (modo.equals("c21")) { lista("Cita"); foto("21_cita_guardada", true); }
			if (modo.equals("todo") || modo.equals("capturas")) capturas();
		} finally {
			d.quit();
		}
	}

	// ---------- datos de ejemplo ----------

	static void datos() throws Exception {
		nuevo("Especialidad"); texto("Especialidad", "nombre", "Cardiología"); check("Especialidad", "estado", true); guardar("Especialidad");
		nuevo("Especialidad"); texto("Especialidad", "nombre", "Pediatría"); check("Especialidad", "estado", true); guardar("Especialidad");

		usuario("ana.lopez@correo.ec", "PACIENTE", "13/11/2026 10:15");
		usuario("carlos.perez@clinica.ec", "MEDICO", null);
		usuario("maria.ruiz@clinica.ec", "MEDICO", null);
		usuario("recepcion@clinica.ec", "RECEPCIONISTA", null);

		nuevo("Paciente"); texto("Paciente", "nombres", "Ana María"); texto("Paciente", "apellidos", "López Vera");
		texto("Paciente", "cedula", "1712345678"); texto("Paciente", "telefono", "0991234567");
		desc("Paciente", "usuario", "ana.lopez@correo.ec", false); guardar("Paciente");
		nuevo("Paciente"); texto("Paciente", "nombres", "Jorge"); texto("Paciente", "apellidos", "Andrade Mora");
		texto("Paciente", "cedula", "1709876543"); guardar("Paciente");

		datos2();
	}

	static void datos2() throws Exception {
		medico("Dr. Carlos Pérez", "Cardiología", "carlos.perez@clinica.ec");
		medico("Dra. María Ruiz", "Pediatría", "maria.ruiz@clinica.ec");

		nuevo("Horario"); desc("Horario", "medico", "Dr. Carlos Pérez", false); texto("Horario", "diaSemana", "1");
		texto("Horario", "horaInicio", "08:00"); texto("Horario", "horaFin", "12:00"); guardar("Horario");
		nuevo("Horario"); desc("Horario", "medico", "Dr. Carlos Pérez", false); texto("Horario", "diaSemana", "3");
		texto("Horario", "horaInicio", "14:00"); texto("Horario", "horaFin", "18:00"); guardar("Horario");

		nuevo("Bloqueo"); desc("Bloqueo", "medico", "Dr. Carlos Pérez", false);
		texto("Bloqueo", "inicio", "24/12/2026 08:00"); texto("Bloqueo", "fin", "26/12/2026 18:00");
		texto("Bloqueo", "motivo", "Vacaciones de Navidad"); guardar("Bloqueo");

		cita("López Vera", "Dr. Carlos Pérez", "14/12/2026 09:00", "PROGRAMADA", "recepcion@clinica.ec", false);
		cita("Andrade Mora", "Dra. María Ruiz", "15/12/2026 10:30", "PROGRAMADA", null, false);

		nuevo("Bitacora"); desc("Bitacora", "usuario", "recepcion@clinica.ec", false);
		texto("Bitacora", "accion", "CREAR_CITA"); texto("Bitacora", "fecha", "06/12/2026 23:50");
		texto("Bitacora", "detalle", "Cita del 14/12/2026 09:00 para Ana María López Vera con Dr. Carlos Pérez"); guardar("Bitacora");
	}

	static void usuario(String correo, String rol, String consentimiento) throws Exception {
		nuevo("Usuario"); texto("Usuario", "correo", correo); texto("Usuario", "passwordHash", "Clave-Prueba-123");
		select("Usuario", "rol", rol); select("Usuario", "estado", "Activo");
		if (consentimiento != null) texto("Usuario", "consentimientoFecha", consentimiento);
		guardar("Usuario");
	}

	static void medico(String nombres, String especialidad, String correo) throws Exception {
		nuevo("Medico"); texto("Medico", "nombres", nombres); select("Medico", "estado", "Activo");
		desc("Medico", "especialidad", especialidad, false); desc("Medico", "usuario", correo, false); guardar("Medico");
	}

	static void cita(String paciente, String medico, String fechaHora, String estado, String creadaPor, boolean fotos) throws Exception {
		nuevo("Cita");
		desc("Cita", "paciente", paciente, fotos ? "18_cita_seleccion_paciente" : null);
		desc("Cita", "medico", medico, fotos ? "19_cita_seleccion_medico" : null);
		texto("Cita", "fechaHora", fechaHora); select("Cita", "estado", estado);
		if (creadaPor != null) desc("Cita", "creadaPorUsuario", creadaPor, false);
		if (fotos) foto("20_cita_formulario_completo", true);
		guardar("Cita");
		if (fotos) foto("21_cita_guardada", true);
	}

	// ---------- capturas ----------

	static void capturas() throws Exception {
		String[][] ent = { {"Usuario", "02", "03", "recepcion@clinica.ec"}, {"Paciente", "04", "05", "López Vera"},
			{"Medico", "06", "07", "Carlos Pérez"}, {"Especialidad", "08", "09", "Cardiología"},
			{"Horario", "10", "11", "14:00"}, {"Bloqueo", "12", "13", "Vacaciones"},
			{"Cita", "14", "15", "López Vera"}, {"Bitacora", "16", "17", "CREAR_CITA"} };
		for (String[] e : ent) {
			String m = e[0], n = m.toLowerCase();
			lista(m);
			foto(e[1] + "_" + n + "_lista", true);
			abrir(e[3]);
			foto(e[2] + "_" + n + "_detalle", true);
		}
		// Usuario: ¿viaja el valor de passwordHash en el HTML del formulario?
		lista("Usuario"); abrir("recepcion@clinica.ec");
		WebElement pw = d.findElement(By.id("ox_clinicacitas_Usuario__passwordHash"));
		System.out.println("[passwordHash] type=" + pw.getAttribute("type") + " valueAttrEnHTML=" + (d.getPageSource().contains("Clave-Prueba-123") ? "SI (texto plano)" : "no") + " value.length=" + pw.getAttribute("value").length()
			+ " listaContieneColumna=" + listaContiene("Usuario", "Password hash"));

		// Relación en uso: crear una Cita eligiendo paciente y médico desde la lista desplegable
		cita("López Vera", "Dra. María Ruiz", "18/12/2026 11:00", "PROGRAMADA", "recepcion@clinica.ec", true);

		// Error: correo repetido
		nuevo("Usuario"); texto("Usuario", "correo", "ana.lopez@correo.ec"); texto("Usuario", "passwordHash", "Otra-Clave-456");
		select("Usuario", "rol", "PACIENTE"); select("Usuario", "estado", "Activo");
		guardar("Usuario"); foto("22_usuario_correo_repetido", true);

		// Error: obligatorio vacío (correo sin llenar)
		nuevo("Usuario"); texto("Usuario", "passwordHash", "Clave-Prueba-789");
		select("Usuario", "rol", "PACIENTE"); select("Usuario", "estado", "Activo");
		guardar("Usuario"); foto("23_usuario_obligatorio_vacio", true);

		// Error adicional: cita sin paciente ni médico (referencias obligatorias)
		nuevo("Cita"); texto("Cita", "fechaHora", "20/12/2026 09:00"); select("Cita", "estado", "PROGRAMADA");
		guardar("Cita"); foto("24_cita_sin_paciente_ni_medico", true);
	}

	// ---------- utilidades ----------

	static void login() throws Exception {
		d.get(B + "/m/SignIn"); pausa(1000);
		d.findElement(By.id("ox_clinicacitas_SignIn__user")).sendKeys("admin");
		d.findElement(By.id("ox_clinicacitas_SignIn__password")).sendKeys("admin");
		d.findElement(By.id("ox_clinicacitas_SignIn__SignIn___signIn")).click(); pausa(2500);
	}

	static void lista(String m) throws Exception {
		d.get(B + "/m/" + m); pausa(2000);
		List<WebElement> l = d.findElements(By.cssSelector("[data-action='Mode.list']"));
		if (!l.isEmpty() && l.get(0).isDisplayed()) { l.get(0).click(); pausa(2000); }
	}

	/** Abre en detalle la fila del listado que contiene el texto. */
	static void abrir(String texto) throws Exception {
		d.findElement(By.xpath("//tr[contains(normalize-space(.), '" + texto + "')]//*[@data-action='List.viewDetail']")).click();
		pausa(2000);
	}

	static boolean listaContiene(String m, String texto) throws Exception {
		lista(m);
		return d.findElement(By.tagName("body")).getText().toLowerCase().contains(texto.toLowerCase());
	}

	static void nuevo(String m) throws Exception {
		lista(m);
		d.findElement(By.cssSelector("[data-action='CRUD.new']")).click(); pausa(1800);
	}

	static String id(String m, String p) { return "ox_clinicacitas_" + m + "__" + p; }

	static void texto(String m, String p, String v) throws Exception {
		WebElement e = d.findElement(By.id(id(m, p)));
		e.clear(); e.sendKeys(v); e.sendKeys(Keys.TAB); pausa(500);
	}

	static void check(String m, String p, boolean v) throws Exception {
		WebElement e = d.findElement(By.id(id(m, p)));
		if (e.isSelected() != v) { e.click(); pausa(400); }
	}

	static void select(String m, String p, String visible) throws Exception {
		new Select(d.findElement(By.id(id(m, p)))).selectByVisibleText(visible); pausa(500);
	}

	static void desc(String m, String ref, String texto, boolean foto) throws Exception {
		if (ref != null) desc(m, ref, texto, (String) null);
	}

	/** Despliega la lista de una referencia (@DescriptionsList) y elige la opción que contiene el texto. */
	static void desc(String m, String ref, String texto, String nombreFoto) throws Exception {
		String key = id(m, ref) + "___id";
		d.findElement(By.cssSelector("a.xava_descriptions_editor_open[data-property-key='" + key + "']")).click();
		pausa(1200);
		List<WebElement> items = d.findElements(By.cssSelector("ul.ui-autocomplete li.ui-menu-item"));
		WebElement elegido = null;
		for (WebElement li : items) if (li.isDisplayed() && li.getText().toLowerCase().contains(texto.toLowerCase())) { elegido = li; break; }
		if (elegido == null) throw new IllegalStateException("No se encontró '" + texto + "' en la lista de " + m + "." + ref
			+ ". Opciones: " + items.stream().filter(WebElement::isDisplayed).map(WebElement::getText).toList());
		if (nombreFoto != null) foto(nombreFoto, false);
		elegido.click(); pausa(800);
	}

	static void guardar(String m) throws Exception {
		d.findElement(By.id(id(m, "CRUD___save"))).click(); pausa(2200);
		System.out.println("[" + m + "] " + mensajes(m));
	}

	static String mensajes(String m) {
		StringBuilder sb = new StringBuilder();
		for (String s : new String[] {"errors", "messages", "warnings", "infos"}) {
			for (WebElement e : d.findElements(By.id(id(m, s)))) {
				String t = e.getText().trim().replace('\n', ' ');
				if (!t.isEmpty()) sb.append(s).append(": ").append(t).append("  ");
			}
		}
		return sb.length() == 0 ? "(sin mensajes)" : sb.toString();
	}

	static void foto(String nombre, boolean completa) throws Exception {
		pausa(500);
		byte[] png = completa ? d.getFullPageScreenshotAs(OutputType.BYTES) : d.getScreenshotAs(OutputType.BYTES);
		Files.write(out.resolve(nombre + ".png"), png);
		System.out.println("  captura " + nombre + ".png (" + png.length + " bytes)");
	}

	static void pausa(long ms) throws InterruptedException { Thread.sleep(ms); }
}
