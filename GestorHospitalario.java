package com.mycompany.sistemahospitalario.servicio;

import com.mycompany.sistemahospitalario.modelo.Administrador;
import com.mycompany.sistemahospitalario.modelo.Cita;
import com.mycompany.sistemahospitalario.modelo.Credencial;
import com.mycompany.sistemahospitalario.modelo.EstadoCita;
import com.mycompany.sistemahospitalario.modelo.HospitalException;
import com.mycompany.sistemahospitalario.modelo.Medico;
import com.mycompany.sistemahospitalario.modelo.Paciente;
import com.mycompany.sistemahospitalario.modelo.Usuario;
import com.mycompany.sistemahospitalario.util.Validador;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.ObjectInputFilter;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.TreeMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Logica de negocio del hospital. Aqui no hay Scanner ni System.out:
 * solo reglas, para poder probarlas con JUnit (principio de responsabilidad unica).
 *
 * PATRON SINGLETON: existe una unica instancia que guarda todos los datos.
 * Los recorridos de colecciones usan programacion funcional (filter, map, reduce).
 */
public final class GestorHospitalario {

    private static final GestorHospitalario INSTANCIA = new GestorHospitalario();

    // AGREGACION: el gestor agrupa pacientes, medicos y citas, pero no los crea por si mismo.
    private final Map<String, Paciente> pacientes = new LinkedHashMap<>();
    private final Map<String, Medico> medicos = new LinkedHashMap<>();
    private final Map<String, Administrador> administradores = new LinkedHashMap<>();
    private final Map<Integer, Cita> citas = new LinkedHashMap<>();

    private int contadorPacientes = 1;
    private int contadorMedicos = 1;
    private int contadorCitas = 1;

    // ==========================================
    // PERSISTENCIA (los datos sobreviven al cerrar el programa)
    // ==========================================

    /** Foto de todos los datos, es lo que se escribe en el archivo. */
    private record Estado(LinkedHashMap<String, Paciente> pacientes,
                          LinkedHashMap<String, Medico> medicos,
                          LinkedHashMap<String, Administrador> administradores,
                          LinkedHashMap<Integer, Cita> citas,
                          int contadorPacientes, int contadorMedicos, int contadorCitas)
            implements Serializable {
    }

    /** Al leer el archivo solo se aceptan clases del sistema y de java.base (evita cargar objetos ajenos). */
    private static final ObjectInputFilter FILTRO = ObjectInputFilter.Config.createFilter(
            "java.base/*;com.mycompany.sistemahospitalario.**;!*");

    private Path archivoDatos;

    /** Activa el guardado automatico en ese archivo; null lo desactiva (se usa en las pruebas). */
    public void habilitarPersistencia(Path archivo) {
        this.archivoDatos = archivo;
    }

    /** Carga los datos guardados. Devuelve false si todavia no existe el archivo. */
    public boolean cargarDatos() throws IOException {
        if (archivoDatos == null || !Files.exists(archivoDatos)) {
            return false;
        }

        Estado estado;
        try (ObjectInputStream entrada = new ObjectInputStream(
                new BufferedInputStream(Files.newInputStream(archivoDatos)))) {
            entrada.setObjectInputFilter(FILTRO);
            estado = (Estado) entrada.readObject();
        } catch (ClassNotFoundException | ClassCastException e) {
            throw new IOException("El archivo de datos no es valido.", e);
        }

        pacientes.clear();
        pacientes.putAll(estado.pacientes());
        medicos.clear();
        medicos.putAll(estado.medicos());
        administradores.clear();
        administradores.putAll(estado.administradores());
        citas.clear();
        citas.putAll(estado.citas());
        contadorPacientes = estado.contadorPacientes();
        contadorMedicos = estado.contadorMedicos();
        contadorCitas = estado.contadorCitas();
        return true;
    }

    /** Guarda tras cada cambio. Se escribe en un archivo temporal y luego se reemplaza el definitivo. */
    private void guardar() {
        if (archivoDatos == null) {
            return;
        }

        Estado estado = new Estado(new LinkedHashMap<>(pacientes), new LinkedHashMap<>(medicos),
                new LinkedHashMap<>(administradores), new LinkedHashMap<>(citas),
                contadorPacientes, contadorMedicos, contadorCitas);

        try {
            Path carpeta = archivoDatos.toAbsolutePath().getParent();
            Files.createDirectories(carpeta);
            Path temporal = Files.createTempFile(carpeta, "hospital", ".tmp");

            try (ObjectOutputStream salida = new ObjectOutputStream(
                    new BufferedOutputStream(Files.newOutputStream(temporal)))) {
                salida.writeObject(estado);
            }

            try {
                Files.move(temporal, archivoDatos, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporal, archivoDatos, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new HospitalException("La operacion se realizo, pero no se pudo guardar en el disco ("
                    + e.getMessage() + "). Revise los permisos de la carpeta de datos.");
        }
    }

    private GestorHospitalario() {
    }

    public static GestorHospitalario getInstancia() {
        return INSTANCIA;
    }

    /** Deja el sistema vacio. Se usa en las pruebas automatizadas. */
    public void reiniciar() {
        pacientes.clear();
        medicos.clear();
        administradores.clear();
        citas.clear();
        contadorPacientes = 1;
        contadorMedicos = 1;
        contadorCitas = 1;
    }

    // ==========================================
    // REGISTROS
    // ==========================================

    public Paciente registrarPaciente(String dni, String nombre, int edad, String telefono,
                                      String ubicacion, String distrito, String clave) {
        if (!Validador.esDniValido(dni)) {
            throw new HospitalException(Paciente.MENSAJE_DNI_INVALIDO);
        }

        if (buscarPacientePorDni(dni).isPresent()) {
            throw new HospitalException("Ya existe un paciente registrado con ese DNI.");
        }

        validarClave(clave);

        if (pacienteDuplicado(nombre, telefono, null)) {
            throw new HospitalException("El paciente ya se encuentra registrado.");
        }

        String id = String.format("P%03d", contadorPacientes);
        Paciente paciente = new Paciente(id, dni, nombre, edad, telefono,
                ubicacion, distrito, Credencial.crear(clave));

        contadorPacientes++; // solo se consume el numero si el registro fue valido
        pacientes.put(id, paciente);
        guardar();
        return paciente;
    }

    public Medico registrarMedico(String nombre, String especialidad, String clave) {
        validarClave(clave);

        boolean duplicado = medicos.values().stream()
                .anyMatch(m -> Validador.normalizar(m.getNombre()).equals(Validador.normalizar(nombre))
                        && Validador.normalizar(m.getEspecialidad())
                                .equals(Validador.normalizar(especialidad)));

        if (duplicado) {
            throw new HospitalException("El medico ya se encuentra registrado.");
        }

        String id = String.format("M%03d", contadorMedicos);
        Medico medico = new Medico(id, nombre, especialidad, Credencial.crear(clave));

        contadorMedicos++;
        medicos.put(id, medico);
        guardar();
        return medico;
    }

    public Administrador registrarAdministrador(String usuario, String nombre, String clave) {
        validarClave(clave);

        String id = usuario.trim().toLowerCase(Locale.ROOT);

        if (administradores.containsKey(id)) {
            throw new HospitalException("El usuario administrador ya existe.");
        }

        Administrador administrador = new Administrador(id, nombre, Credencial.crear(clave));
        administradores.put(id, administrador);
        guardar();
        return administrador;
    }

    public void actualizarPaciente(Paciente paciente, String nombre, int edad,
                                   String telefono, String ubicacion, String distrito) {
        if (pacienteDuplicado(nombre, telefono, paciente.getId())) {
            throw new HospitalException("Los datos coinciden con otro paciente.");
        }

        paciente.actualizarDatos(nombre, edad, telefono, ubicacion, distrito);
        guardar();
    }

    /** Registro con la fecha de hoy (uso interno: datos de demostracion y menu de consola del administrador). */
    public void agregarHistorial(String pacienteId, String descripcion) {
        Paciente paciente = buscarPaciente(pacienteId)
                .orElseThrow(() -> new HospitalException("El paciente no existe."));

        if (!paciente.agregarHistorial(descripcion, LocalDate.now())) {
            throw new HospitalException("El registro medico ya existe para esta fecha.");
        }

        guardar();
    }

    /**
     * Agrega un registro con la fecha indicada (pasada, de hoy o futura).
     * Solo el administrador puede elegir la fecha: se comprueba aqui y no solo en la pantalla.
     */
    public void agregarHistorial(Usuario autor, String pacienteId, String descripcion, LocalDate fecha) {
        if (!(autor instanceof Administrador)) {
            throw new HospitalException("Solo el administrador puede registrar historial con fecha editable.");
        }

        Paciente paciente = buscarPaciente(pacienteId)
                .orElseThrow(() -> new HospitalException("El paciente no existe."));

        if (!paciente.agregarHistorial(descripcion, fecha)) {
            throw new HospitalException("El registro medico ya existe para esta fecha.");
        }

        guardar();
    }

    // ==========================================
    // AUTENTICACION Y BUSQUEDAS
    // ==========================================

    /** Devuelve el usuario solo si el id existe y la clave coincide. */
    public Optional<Usuario> autenticar(String id, String clave) {
        return buscarUsuario(id).filter(usuario -> usuario.validarClave(clave));
    }

    private Optional<Usuario> buscarUsuario(String id) {
        String texto = id.trim();

        Usuario usuario = pacientes.get(texto.toUpperCase(Locale.ROOT));

        if (usuario == null) {
            usuario = buscarPacientePorDni(texto).orElse(null);
        }

        if (usuario == null) {
            usuario = medicos.get(texto.toUpperCase(Locale.ROOT));
        }

        if (usuario == null) {
            usuario = administradores.get(texto.toLowerCase(Locale.ROOT));
        }

        return Optional.ofNullable(usuario);
    }

    public Optional<Paciente> buscarPaciente(String id) {
        return Optional.ofNullable(pacientes.get(id.trim().toUpperCase(Locale.ROOT)));
    }

    public Optional<Paciente> buscarPacientePorDni(String dni) {
        String buscado = dni.trim();
        return pacientes.values().stream()
                .filter(p -> p.getDni().equals(buscado))
                .findFirst();
    }

    public Optional<Medico> buscarMedico(String id) {
        return Optional.ofNullable(medicos.get(id.trim().toUpperCase(Locale.ROOT)));
    }

    public List<Paciente> buscarPacientesPorNombre(String texto) {
        String buscado = Validador.normalizar(texto);

        return pacientes.values().stream()
                .filter(p -> Validador.normalizar(p.getNombre()).contains(buscado))
                .toList();
    }

    public List<Paciente> listarPacientes() {
        return List.copyOf(pacientes.values());
    }

    public List<Medico> listarMedicos() {
        return List.copyOf(medicos.values());
    }

    public List<Administrador> listarAdministradores() {
        return List.copyOf(administradores.values());
    }

    // ==========================================
    // CITAS
    // ==========================================

    public Cita solicitarCita(String pacienteId, String medicoId, String proposito) {
        if (proposito == null || proposito.isBlank()) {
            throw new HospitalException("El proposito de la consulta es obligatorio.");
        }

        Paciente paciente = buscarPaciente(pacienteId)
                .orElseThrow(() -> new HospitalException("El paciente no existe."));
        Medico medico = buscarMedico(medicoId)
                .orElseThrow(() -> new HospitalException("El medico no existe."));

        if (citaDuplicada(paciente.getId(), medico.getId(), proposito)) {
            throw new HospitalException("Ya existe una solicitud activa con esos datos.");
        }

        Cita cita = new Cita(contadorCitas++, paciente.getId(), medico.getId(), proposito.trim());
        citas.put(cita.getId(), cita);
        guardar();
        return cita;
    }

    public Cita programarCita(int citaId, String medicoId, LocalDateTime fecha) {
        Cita cita = buscarCitaDeMedico(medicoId, citaId)
                .orElseThrow(() -> new HospitalException("Cita inexistente o sin permiso de acceso."));

        if (cita.getEstado() == EstadoCita.ATENDIDA) {
            throw new HospitalException("La cita ya fue atendida y no se puede reprogramar.");
        }

        if (!fecha.isAfter(LocalDateTime.now())) {
            throw new HospitalException("La fecha debe ser futura.");
        }

        boolean ocupado = citas.values().stream()
                .filter(otra -> otra.getId() != cita.getId())
                .filter(otra -> otra.getEstado() == EstadoCita.PROGRAMADA)
                .filter(otra -> fecha.equals(otra.getFecha()))
                .anyMatch(otra -> otra.getMedicoId().equals(cita.getMedicoId())
                        || otra.getPacienteId().equals(cita.getPacienteId()));

        if (ocupado) {
            throw new HospitalException("El medico o el paciente ya tiene una cita a esa hora.");
        }

        cita.programar(fecha);
        guardar();
        return cita;
    }

    /** El medico indica que el paciente de una de sus citas ya fue atendido. */
    public Cita marcarAtendida(int citaId, String medicoId) {
        Cita cita = buscarCitaDeMedico(medicoId, citaId)
                .orElseThrow(() -> new HospitalException("Cita inexistente o sin permiso de acceso."));

        cita.marcarAtendida();
        guardar();
        return cita;
    }

    /** Un medico solo puede acceder a sus propias citas. */
    public Optional<Cita> buscarCitaDeMedico(String medicoId, int citaId) {
        return Optional.ofNullable(citas.get(citaId))
                .filter(c -> c.getMedicoId().equals(medicoId));
    }

    public List<Cita> citasDePaciente(String pacienteId) {
        return citas.values().stream()
                .filter(c -> c.getPacienteId().equals(pacienteId))
                .toList();
    }

    public List<Cita> citasDeMedico(String medicoId) {
        return citas.values().stream()
                .filter(c -> c.getMedicoId().equals(medicoId))
                .toList();
    }

    public List<Cita> listarCitas() {
        return List.copyOf(citas.values());
    }

    // ==========================================
    // REPORTES (programacion funcional)
    // ==========================================

    /** Cuenta las citas agrupadas por estado. */
    public Map<EstadoCita, Long> citasPorEstado() {
        return citas.values().stream()
                .collect(Collectors.groupingBy(
                        Cita::getEstado,
                        () -> new EnumMap<>(EstadoCita.class),
                        Collectors.counting()));
    }

    /** Citas por medico (incluye medicos sin citas, con 0). */
    public Map<String, Long> citasPorMedico() {
        Map<String, Long> conteo = citas.values().stream()
                .collect(Collectors.groupingBy(Cita::getMedicoId, Collectors.counting()));

        Map<String, Long> resultado = new LinkedHashMap<>();
        medicos.values().forEach(m -> resultado.put(m.getNombre(), conteo.getOrDefault(m.getId(), 0L)));
        return resultado;
    }

    /** Pacientes agrupados por distrito (sin distinguir mayusculas), en orden alfabetico. */
    public Map<String, Long> pacientesPorDistrito() {
        return pacientes.values().stream()
                .collect(Collectors.groupingBy(
                        Paciente::getDistrito,
                        () -> new TreeMap<>(String.CASE_INSENSITIVE_ORDER),
                        Collectors.counting()));
    }

    /** Pacientes agrupados por rango de edad (todos los rangos aparecen, aunque sean 0). */
    public Map<String, Long> pacientesPorRangoEdad() {
        Map<String, Long> rangos = new LinkedHashMap<>();
        for (String r : new String[] {"1-17", "18-29", "30-44", "45-59", "60+"}) {
            rangos.put(r, 0L);
        }

        pacientes.values().stream()
                .map(p -> rangoDeEdad(p.getEdad()))
                .forEach(r -> rangos.merge(r, 1L, Long::sum));
        return rangos;
    }

    private static String rangoDeEdad(int edad) {
        if (edad < 18) {
            return "1-17";
        } else if (edad < 30) {
            return "18-29";
        } else if (edad < 45) {
            return "30-44";
        } else if (edad < 60) {
            return "45-59";
        }
        return "60+";
    }

    /** map extrae la edad de cada paciente y reduce las suma. */
    public double edadPromedioPacientes() {
        if (pacientes.isEmpty()) {
            return 0;
        }

        int sumaEdades = pacientes.values().stream()
                .map(Paciente::getEdad)
                .reduce(0, Integer::sum);

        return (double) sumaEdades / pacientes.size();
    }

    // ==========================================
    // REGLAS INTERNAS
    // ==========================================

    private void validarClave(String clave) {
        if (!Validador.esClaveValida(clave)) {
            throw new HospitalException("La clave debe tener al menos 6 caracteres.");
        }
    }

    private boolean pacienteDuplicado(String nombre, String telefono, String excluirId) {
        return pacientes.values().stream()
                .filter(p -> !p.getId().equals(excluirId))
                .anyMatch(p -> Validador.normalizar(p.getNombre()).equals(Validador.normalizar(nombre))
                        && p.getTelefono().equals(telefono));
    }

    private boolean citaDuplicada(String pacienteId, String medicoId, String proposito) {
        LocalDateTime ahora = LocalDateTime.now();

        return citas.values().stream()
                .filter(c -> c.getPacienteId().equals(pacienteId))
                .filter(c -> c.getMedicoId().equals(medicoId))
                .filter(c -> Validador.normalizar(c.getProposito()).equals(Validador.normalizar(proposito)))
                .anyMatch(c -> c.getEstado() == EstadoCita.PENDIENTE
                        || (c.getEstado() == EstadoCita.PROGRAMADA && c.getFecha().isAfter(ahora)));
    }
}
