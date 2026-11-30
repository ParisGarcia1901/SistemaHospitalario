package com.mycompany.sistemahospitalario;

import com.mycompany.sistemahospitalario.modelo.Paciente;
import com.mycompany.sistemahospitalario.modelo.Usuario;
import com.mycompany.sistemahospitalario.servicio.GestorHospitalario;
import com.mycompany.sistemahospitalario.ui.Consola;
import com.mycompany.sistemahospitalario.ui.Registro;
import com.mycompany.sistemahospitalario.ui.grafica.VentanaPrincipal;
import com.mycompany.sistemahospitalario.ui.RolFactory;
import com.mycompany.sistemahospitalario.util.Validador;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.NoSuchElementException;
import java.util.Optional;

/**
 * Programa principal: solo muestra el menu inicial y delega todo lo demas.
 * Prototipo academico (UAIN1288P): todos los datos son ficticios.
 */
public class SistemaHospitalario {

    private static final int MAX_INTENTOS = 3;
    private static final Path ARCHIVO_DATOS = Path.of("datos", "hospital.dat");

    /** Sin argumentos abre la interfaz grafica; con "--consola" usa el menu de texto. */
    public static void main(String[] args) {
        GestorHospitalario gestor = GestorHospitalario.getInstancia();
        prepararDatos(gestor);

        if (args.length > 0 && args[0].equals("--consola")) {
            ejecutarConsola(gestor);
        } else {
            VentanaPrincipal.abrir();
        }
    }

    /**
     * Los datos se guardan en datos/hospital.dat (carpeta de trabajo) despues de cada cambio.
     * Solo la primera vez, cuando todavia no hay archivo, se cargan los datos de demostracion.
     */
    private static void prepararDatos(GestorHospitalario gestor) {
        gestor.habilitarPersistencia(ARCHIVO_DATOS);

        try {
            if (gestor.cargarDatos()) {
                return;
            }
        } catch (IOException e) {
            System.err.println("No se pudo leer " + ARCHIVO_DATOS + " (" + e.getMessage()
                    + "). Se conserva una copia como .corrupto y se inicia con datos nuevos.");
            try {
                Files.move(ARCHIVO_DATOS, Path.of(ARCHIVO_DATOS + ".corrupto"),
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException ignorado) {
                // Si tampoco se puede mover, el siguiente guardado lo reemplaza.
            }
        }

        cargarDatosDemo(gestor);
    }

    private static void ejecutarConsola(GestorHospitalario gestor) {
        Consola consola = new Consola();

        consola.mostrar("======================================");
        consola.mostrar("        SISTEMA HOSPITALARIO");
        consola.mostrar("======================================");
        consola.mostrar("Prototipo academico - Datos ficticios");

        try {
            menuPrincipal(consola, gestor);
        } catch (NoSuchElementException e) {
            consola.mostrar("\nEntrada finalizada. Hasta pronto.");
        }
    }

    private static void menuPrincipal(Consola consola, GestorHospitalario gestor) {
        Registro registro = new Registro(consola);
        int opcion;

        do {
            consola.mostrar("\n--- MENU PRINCIPAL ---");
            consola.mostrar("1. Iniciar sesion (paciente, medico o administrador)");
            consola.mostrar("2. Registrarme como paciente");
            consola.mostrar("3. Registrarme como medico");
            consola.mostrar("0. Salir");

            opcion = consola.leerEntero("Seleccione una opcion: ", 0, 3);

            switch (opcion) {
                case 1 -> iniciarSesion(consola, gestor);
                case 2 -> registro.registrarPaciente();
                case 3 -> registro.registrarMedico();
                default -> consola.mostrar("Gracias por utilizar el sistema.");
            }

        } while (opcion != 0);
    }

    private static void iniciarSesion(Consola consola, GestorHospitalario gestor) {
        for (int intento = 1; intento <= MAX_INTENTOS; intento++) {
            String id = consola.leerTexto("DNI (paciente) o ID de usuario (0 para cancelar): ");

            if (id.equals("0")) {
                return;
            }

            // Si solo escribio numeros, es un DNI: debe tener 8 digitos.
            if (id.matches("[0-9]+") && !Validador.esDniValido(id)) {
                consola.aviso(Paciente.MENSAJE_DNI_INVALIDO);
                continue;
            }

            String clave = consola.leerTexto("Clave: ");
            Optional<Usuario> usuario = gestor.autenticar(id, clave);

            if (usuario.isPresent()) {
                RolFactory.crear(usuario.get(), consola).menu();
                return;
            }

            // Mensaje unico: no revela si fallo el ID o la clave.
            consola.aviso("ID o clave incorrectos (intento " + intento + " de " + MAX_INTENTOS + ").");
        }

        consola.mostrar("Demasiados intentos fallidos. Volviendo al menu principal.");
    }

    /**
     * Datos ficticios de demostracion. Las claves se guardan con hash,
     * no en texto plano. Credenciales de prueba:
     *   admin / admin123, DNI 71234567 (o P001) / ana12345, M001 / carmen123
     */
    public static void cargarDatosDemo(GestorHospitalario gestor) {
        gestor.registrarAdministrador("admin", "Administrador", "admin123");

        gestor.registrarPaciente("71234567", "Ana Torres", 34, "999111222",
                "Av. Los Angeles 120", "Victor Larco Herrera", "ana12345");
        gestor.registrarPaciente("45678912", "Luis Ramirez", 52, "999333444",
                "Calle Las Flores 45", "La Esperanza", "luis12345");

        gestor.registrarMedico("Carmen Salas", "Medicina General", "carmen123");
        gestor.registrarMedico("Jorge Paredes", "Cardiologia", "jorge123");

        gestor.agregarHistorial("P001", "Control de presion arterial: valores normales (dato ficticio)");
    }
}
