package com.mycompany.sistemahospitalario.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mycompany.sistemahospitalario.modelo.Cita;
import com.mycompany.sistemahospitalario.modelo.EstadoCita;
import com.mycompany.sistemahospitalario.modelo.HospitalException;
import com.mycompany.sistemahospitalario.modelo.Medico;
import com.mycompany.sistemahospitalario.modelo.Paciente;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GestorHospitalarioTest {

    private GestorHospitalario gestor;
    private Paciente ana;
    private Medico carmen;

    @BeforeEach
    void preparar() {
        gestor = GestorHospitalario.getInstancia();
        gestor.reiniciar();
        ana = gestor.registrarPaciente("71234567", "Ana Torres", 34, "999111222",
                "Av. Los Angeles 120", "Victor Larco", "ana12345");
        carmen = gestor.registrarMedico("Carmen Salas", "Medicina General", "carmen123");
    }

    @Test
    void singletonDevuelveSiempreLaMismaInstancia() {
        assertSame(GestorHospitalario.getInstancia(), GestorHospitalario.getInstancia());
    }

    @Test
    void registrarPacienteAsignaIdCorrelativo() {
        assertEquals("P001", ana.getId());
        Paciente luis = gestor.registrarPaciente("45678912", "Luis Ramirez", 52, "999333444",
                "Calle Las Flores 45", "La Esperanza", "luis12345");
        assertEquals("P002", luis.getId());
    }

    @Test
    void noPermiteRegistrarPacienteDuplicado() {
        assertThrows(HospitalException.class, () -> gestor.registrarPaciente(
                "87654321", "ana  TORRES", 40, "999111222", "Otra direccion 99", "Trujillo", "ana12345"));
    }

    @Test
    void rechazaDatosInvalidosYNoConsumeElId() {
        assertThrows(HospitalException.class, () -> gestor.registrarPaciente(
                "12345678", "Pedro Gomez", 500, "999000111", "Av. Peru 123", "Trujillo", "pedro123"));

        Paciente pedro = gestor.registrarPaciente("12345678", "Pedro Gomez", 30, "999000111",
                "Av. Peru 123", "Trujillo", "pedro123");
        assertEquals("P002", pedro.getId());
    }

    @Test
    void exigeClaveDeAlMenosSeisCaracteres() {
        assertThrows(HospitalException.class, () -> gestor.registrarMedico(
                "Jorge Paredes", "Cardiologia", "123"));
    }

    @Test
    void autenticaConClaveCorrectaYRechazaLaIncorrecta() {
        assertTrue(gestor.autenticar("p001", "ana12345").isPresent());
        assertFalse(gestor.autenticar("P001", "otraClave").isPresent());
        assertFalse(gestor.autenticar("P999", "ana12345").isPresent());
    }

    @Test
    void flujoCompletoSolicitarYProgramarCita() {
        Cita cita = gestor.solicitarCita(ana.getId(), carmen.getId(), "Dolor de cabeza");
        assertEquals(EstadoCita.PENDIENTE, cita.getEstado());

        LocalDateTime fecha = LocalDateTime.now().plusDays(3).withSecond(0).withNano(0);
        gestor.programarCita(cita.getId(), carmen.getId(), fecha);

        assertEquals(EstadoCita.PROGRAMADA, cita.getEstado());
        assertEquals(fecha, cita.getFecha());
    }

    @Test
    void noPermiteProgramarEnElPasado() {
        Cita cita = gestor.solicitarCita(ana.getId(), carmen.getId(), "Control");

        assertThrows(HospitalException.class, () -> gestor.programarCita(
                cita.getId(), carmen.getId(), LocalDateTime.now().minusDays(1)));
    }

    @Test
    void noPermiteDobleReservaDelMismoMedicoALaMismaHora() {
        Paciente luis = gestor.registrarPaciente("45678912", "Luis Ramirez", 52, "999333444",
                "Calle Las Flores 45", "La Esperanza", "luis12345");
        Cita c1 = gestor.solicitarCita(ana.getId(), carmen.getId(), "Control");
        Cita c2 = gestor.solicitarCita(luis.getId(), carmen.getId(), "Chequeo");
        LocalDateTime fecha = LocalDateTime.now().plusDays(2).withSecond(0).withNano(0);

        gestor.programarCita(c1.getId(), carmen.getId(), fecha);

        assertThrows(HospitalException.class,
                () -> gestor.programarCita(c2.getId(), carmen.getId(), fecha));
    }

    @Test
    void unMedicoNoPuedeProgramarCitasDeOtroMedico() {
        Medico jorge = gestor.registrarMedico("Jorge Paredes", "Cardiologia", "jorge123");
        Cita cita = gestor.solicitarCita(ana.getId(), carmen.getId(), "Control");

        assertThrows(HospitalException.class, () -> gestor.programarCita(
                cita.getId(), jorge.getId(), LocalDateTime.now().plusDays(1)));
    }

    @Test
    void noPermiteSolicitudDuplicadaActiva() {
        gestor.solicitarCita(ana.getId(), carmen.getId(), "Dolor de cabeza");

        assertThrows(HospitalException.class,
                () -> gestor.solicitarCita(ana.getId(), carmen.getId(), "dolor de CABEZA"));
    }

    @Test
    void reportesFuncionalesCuentanYPromedian() {
        gestor.registrarPaciente("45678912", "Luis Ramirez", 52, "999333444",
                "Calle Las Flores 45", "La Esperanza", "luis12345");
        Cita c1 = gestor.solicitarCita(ana.getId(), carmen.getId(), "Control");
        gestor.solicitarCita(ana.getId(), carmen.getId(), "Chequeo");
        gestor.programarCita(c1.getId(), carmen.getId(), LocalDateTime.now().plusDays(1));

        assertEquals(43.0, gestor.edadPromedioPacientes());
        assertEquals(1L, gestor.citasPorEstado().get(EstadoCita.PROGRAMADA));
        assertEquals(1L, gestor.citasPorEstado().get(EstadoCita.PENDIENTE));
        assertEquals(2, gestor.citasDePaciente(ana.getId()).size());
    }

    @Test
    void elMedicoVeElTelefonoEnmascaradoYElAdministradorCompleto() {
        assertTrue(ana.datosParaMedico().contains("999***222"));
        assertFalse(ana.datosParaMedico().contains("999111222"));
        assertTrue(ana.datosCompletos().contains("999111222"));
    }

    // ---------- DNI ----------

    @Test
    void rechazaDniInvalidoConMensajeDeCorreccion() {
        for (String dniMalo : new String[] {"1234567", "123456789", "1234567a", "", " ", "abcdefgh"}) {
            HospitalException e = assertThrows(HospitalException.class, () -> gestor.registrarPaciente(
                    dniMalo, "Pedro Gomez", 30, "999000111", "Av. Peru 123", "Trujillo", "pedro123"));
            assertTrue(e.getMessage().contains("DNI invalido"));
            assertTrue(e.getMessage().contains("Corrija"));
        }
        assertEquals(1, gestor.listarPacientes().size());
    }

    @Test
    void noPermiteDosPacientesConElMismoDni() {
        HospitalException e = assertThrows(HospitalException.class, () -> gestor.registrarPaciente(
                "71234567", "Otra Persona", 40, "999888777", "Calle Sol 100", "Trujillo", "clave123"));
        assertTrue(e.getMessage().contains("DNI"));
    }

    @Test
    void elPacienteInicaSesionConSuDniOConSuId() {
        assertTrue(gestor.autenticar("71234567", "ana12345").isPresent());
        assertTrue(gestor.autenticar("P001", "ana12345").isPresent());
        assertTrue(gestor.autenticar("71234567", "incorrecta").isEmpty());
        assertTrue(gestor.autenticar("00000000", "ana12345").isEmpty());
    }

    @Test
    void elMedicoVeElDniEnmascarado() {
        assertTrue(ana.datosParaMedico().contains("71***567"));
        assertFalse(ana.datosParaMedico().contains("71234567"));
        assertTrue(ana.datosCompletos().contains("71234567"));
    }

    // ---------- Atencion ----------

    @Test
    void elMedicoMarcaComoAtendidaUnaCitaProgramada() {
        Cita cita = gestor.solicitarCita(ana.getId(), carmen.getId(), "Control");
        gestor.programarCita(cita.getId(), carmen.getId(), LocalDateTime.now().plusDays(1));

        gestor.marcarAtendida(cita.getId(), carmen.getId());

        assertEquals(EstadoCita.ATENDIDA, cita.getEstado());
        assertEquals(1L, gestor.citasPorEstado().get(EstadoCita.ATENDIDA));
    }

    @Test
    void noSePuedeAtenderUnaCitaPendienteNiAtenderDosVeces() {
        Cita cita = gestor.solicitarCita(ana.getId(), carmen.getId(), "Control");
        assertThrows(HospitalException.class, () -> gestor.marcarAtendida(cita.getId(), carmen.getId()));

        gestor.programarCita(cita.getId(), carmen.getId(), LocalDateTime.now().plusDays(1));
        gestor.marcarAtendida(cita.getId(), carmen.getId());
        assertThrows(HospitalException.class, () -> gestor.marcarAtendida(cita.getId(), carmen.getId()));
    }

    @Test
    void unaCitaAtendidaNoSeReprograma() {
        Cita cita = gestor.solicitarCita(ana.getId(), carmen.getId(), "Control");
        gestor.programarCita(cita.getId(), carmen.getId(), LocalDateTime.now().plusDays(1));
        gestor.marcarAtendida(cita.getId(), carmen.getId());

        assertThrows(HospitalException.class,
                () -> gestor.programarCita(cita.getId(), carmen.getId(), LocalDateTime.now().plusDays(2)));
    }

    @Test
    void soloElMedicoDeLaCitaPuedeMarcarlaAtendida() {
        Medico jorge = gestor.registrarMedico("Jorge Paredes", "Cardiologia", "jorge123");
        Cita cita = gestor.solicitarCita(ana.getId(), carmen.getId(), "Control");
        gestor.programarCita(cita.getId(), carmen.getId(), LocalDateTime.now().plusDays(1));

        assertThrows(HospitalException.class, () -> gestor.marcarAtendida(cita.getId(), jorge.getId()));
        assertEquals(EstadoCita.PROGRAMADA, cita.getEstado());
    }

    // ---------- Historial con fecha y reportes ----------

    @Test
    void elAdministradorPuedeElegirFechasPasadasYFuturas() {
        var admin = gestor.registrarAdministrador("admin", "Administrador", "admin123");
        java.time.LocalDate pasada = java.time.LocalDate.now().minusDays(10);
        java.time.LocalDate futura = java.time.LocalDate.now().plusDays(30);

        gestor.agregarHistorial(admin, ana.getId(), "Control de azucar", pasada);
        gestor.agregarHistorial(admin, ana.getId(), "Control de azucar", futura);

        assertEquals(pasada, ana.getHistorial().getRegistros().get(0).fecha());
        assertEquals(futura, ana.getHistorial().getRegistros().get(1).fecha());
        // el mismo texto en la misma fecha sigue siendo duplicado
        assertThrows(HospitalException.class,
                () -> gestor.agregarHistorial(admin, ana.getId(), "control de AZUCAR", pasada));
    }

    @Test
    void soloElAdministradorPuedeEditarLaFechaDelHistorial() {
        java.time.LocalDate fecha = java.time.LocalDate.now().minusDays(3);

        assertThrows(HospitalException.class,
                () -> gestor.agregarHistorial(carmen, ana.getId(), "Control", fecha));
        assertThrows(HospitalException.class,
                () -> gestor.agregarHistorial(ana, ana.getId(), "Control", fecha));
        assertThrows(HospitalException.class,
                () -> gestor.agregarHistorial(null, ana.getId(), "Control", fecha));
        assertEquals(0, ana.getHistorial().getRegistros().size());
    }

    @Test
    void losDatosSobrevivenAlCerrarYAbrirElPrograma() throws Exception {
        java.nio.file.Path archivo = java.nio.file.Files.createTempDirectory("hospital").resolve("hospital.dat");
        try {
            gestor.habilitarPersistencia(archivo);
            var admin = gestor.registrarAdministrador("admin", "Administrador", "admin123");
            Cita cita = gestor.solicitarCita(ana.getId(), carmen.getId(), "Control");
            gestor.programarCita(cita.getId(), carmen.getId(), LocalDateTime.now().plusDays(1));
            gestor.marcarAtendida(cita.getId(), carmen.getId());
            gestor.agregarHistorial(admin, ana.getId(), "Alergia leve", java.time.LocalDate.now().plusDays(5));
            gestor.registrarPaciente("45678912", "Luis Ramirez", 52, "999333444",
                    "Calle Las Flores 45", "La Esperanza", "luis12345");

            // "Cerrar el programa": se vacia la memoria y se vuelve a leer el archivo.
            gestor.reiniciar();
            assertEquals(0, gestor.listarPacientes().size());
            assertTrue(gestor.cargarDatos());

            assertEquals(2, gestor.listarPacientes().size());
            assertTrue(gestor.autenticar("71234567", "ana12345").isPresent());   // la clave sigue funcionando
            assertTrue(gestor.autenticar("admin", "admin123").isPresent());
            assertEquals(EstadoCita.ATENDIDA, gestor.citasDePaciente("P001").get(0).getEstado());
            assertEquals(1, gestor.buscarPaciente("P001").get().getHistorial().getRegistros().size());

            // los contadores continuan: el siguiente paciente es P003 y la siguiente cita la N. 2
            Paciente pedro = gestor.registrarPaciente("12345678", "Pedro Gomez", 30, "999000111",
                    "Av. Peru 123", "Trujillo", "pedro123");
            assertEquals("P003", pedro.getId());
            assertEquals(2, gestor.solicitarCita(pedro.getId(), carmen.getId(), "Chequeo").getId());
        } finally {
            gestor.habilitarPersistencia(null);
            java.nio.file.Files.deleteIfExists(archivo);
            java.nio.file.Files.deleteIfExists(archivo.getParent());
        }
    }

    @Test
    void unArchivoDanadoNoSeCarga() throws Exception {
        java.nio.file.Path archivo = java.nio.file.Files.createTempFile("hospital", ".dat");
        try {
            java.nio.file.Files.write(archivo, new byte[] {1, 2, 3, 4, 5});
            gestor.habilitarPersistencia(archivo);
            assertThrows(java.io.IOException.class, () -> gestor.cargarDatos());
            assertEquals(1, gestor.listarPacientes().size());   // los datos en memoria no se tocaron
        } finally {
            gestor.habilitarPersistencia(null);
            java.nio.file.Files.deleteIfExists(archivo);
        }
    }

    @Test
    void reportesParaLosGraficos() {
        gestor.registrarPaciente("45678912", "Luis Ramirez", 52, "999333444",
                "Calle Las Flores 45", "victor larco", "luis12345");
        gestor.registrarMedico("Jorge Paredes", "Cardiologia", "jorge123");
        gestor.solicitarCita(ana.getId(), carmen.getId(), "Control");

        assertEquals(1L, gestor.citasPorMedico().get("Carmen Salas"));
        assertEquals(0L, gestor.citasPorMedico().get("Jorge Paredes"));
        // "Victor Larco" y "victor larco" cuentan como el mismo distrito
        assertEquals(1, gestor.pacientesPorDistrito().size());
        assertEquals(2L, gestor.pacientesPorDistrito().values().iterator().next());
        assertEquals(1L, gestor.pacientesPorRangoEdad().get("30-44"));
        assertEquals(1L, gestor.pacientesPorRangoEdad().get("45-59"));
        assertEquals(0L, gestor.pacientesPorRangoEdad().get("60+"));
    }
}
