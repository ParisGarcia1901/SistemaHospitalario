package com.mycompany.sistemahospitalario.modelo;

import com.mycompany.sistemahospitalario.util.Validador;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class HistorialMedico implements java.io.Serializable {

    private static final long serialVersionUID = 1L;

    /** Un registro del historial (inmutable). */
    public record Registro(LocalDate fecha, String descripcion) implements java.io.Serializable {
    }

    private final List<Registro> registros = new ArrayList<>();

    /** Agrega un registro con la fecha de hoy. */
    public boolean agregar(String descripcion) {
        return agregar(descripcion, LocalDate.now());
    }

    /** Devuelve false si ya existe el mismo registro en esa fecha (puede ser pasada o futura). */
    public boolean agregar(String descripcion, LocalDate fecha) {
        if (descripcion == null || descripcion.isBlank()) {
            throw new HospitalException("El registro medico no puede estar vacio.");
        }

        if (fecha == null) {
            throw new HospitalException("Indique la fecha del registro.");
        }

        boolean repetido = registros.stream()
                .anyMatch(r -> r.fecha().equals(fecha)
                        && Validador.normalizar(r.descripcion())
                                .equals(Validador.normalizar(descripcion)));

        if (repetido) {
            return false;
        }

        registros.add(new Registro(fecha, descripcion.trim()));
        return true;
    }

    public List<Registro> getRegistros() {
        return Collections.unmodifiableList(registros);
    }
}
