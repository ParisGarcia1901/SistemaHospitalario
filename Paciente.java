package com.mycompany.sistemahospitalario.modelo;

import com.mycompany.sistemahospitalario.util.Seguridad;
import com.mycompany.sistemahospitalario.util.Validador;
import java.time.LocalDate;

public final class Paciente extends Usuario {

    private final String dni;
    private int edad;
    private String telefono;
    private String ubicacion;
    private String distrito;

    // COMPOSICION: el historial nace y muere con el paciente.
    private final HistorialMedico historial = new HistorialMedico();

    public Paciente(String id, String dni, String nombre, int edad, String telefono,
                    String ubicacion, String distrito, Credencial credencial) {
        super(id, nombre, credencial);
        if (!Validador.esDniValido(dni)) {
            throw new HospitalException(MENSAJE_DNI_INVALIDO);
        }
        this.dni = dni;
        actualizarDatos(nombre, edad, telefono, ubicacion, distrito);
    }

    /** Mensaje unico para un DNI mal escrito: dice que esta mal y que hay que corregirlo. */
    public static final String MENSAJE_DNI_INVALIDO =
            "DNI invalido: debe tener exactamente 8 digitos numericos. "
            + "Corrija el DNI e intentelo nuevamente.";

    public String getDni() {
        return dni;
    }

    public int getEdad() {
        return edad;
    }

    public String getTelefono() {
        return telefono;
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public String getDistrito() {
        return distrito;
    }

    public HistorialMedico getHistorial() {
        return historial;
    }

    public final void setEdad(int edad) {
        if (!Validador.esEdadValida(edad)) {
            throw new HospitalException("La edad debe estar entre 1 y 120.");
        }
        this.edad = edad;
    }

    public final void setTelefono(String telefono) {
        if (!Validador.esTelefonoValido(telefono)) {
            throw new HospitalException("El telefono debe contener exactamente 9 digitos.");
        }
        this.telefono = telefono;
    }

    public final void setUbicacion(String ubicacion) {
        if (!Validador.esUbicacionValida(ubicacion)) {
            throw new HospitalException("Ingrese una direccion valida.");
        }
        this.ubicacion = ubicacion.trim();
    }

    public final void setDistrito(String distrito) {
        if (!Validador.esDistritoValido(distrito)) {
            throw new HospitalException("Ingrese un distrito valido.");
        }
        this.distrito = Validador.limpiar(distrito);
    }

    public final void actualizarDatos(String nombre, int edad, String telefono,
                                      String ubicacion, String distrito) {
        setNombre(nombre);
        setEdad(edad);
        setTelefono(telefono);
        setUbicacion(ubicacion);
        setDistrito(distrito);
    }

    public boolean agregarHistorial(String descripcion) {
        return historial.agregar(descripcion);
    }

    public boolean agregarHistorial(String descripcion, LocalDate fecha) {
        return historial.agregar(descripcion, fecha);
    }

    /** Vista completa: solo para el propio paciente y el administrador. */
    public String datosCompletos() {
        return "ID: " + getId() + " | DNI: " + dni + " | Nombre: " + getNombre() + " | Edad: " + edad
                + " | Telefono: " + telefono + " | Ubicacion: " + ubicacion
                + " | Distrito: " + distrito;
    }

    /** Vista reducida para el medico: telefono enmascarado y sin direccion exacta (minimizacion de datos). */
    public String datosParaMedico() {
        return "ID: " + getId() + " | DNI: " + Seguridad.enmascararDni(dni)
                + " | Nombre: " + getNombre() + " | Edad: " + edad
                + " | Telefono: " + Seguridad.enmascararTelefono(telefono)
                + " | Distrito: " + distrito;
    }

    @Override
    public String getTipo() {
        return "Paciente";
    }
}
