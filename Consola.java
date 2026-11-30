package com.mycompany.sistemahospitalario.ui;

import com.mycompany.sistemahospitalario.modelo.Paciente;
import com.mycompany.sistemahospitalario.util.Validador;
import java.util.NoSuchElementException;
import java.util.Scanner;

/** Todo lo que lee o escribe en pantalla esta aqui; el resto del sistema no usa Scanner. */
public class Consola {

    private final Scanner scanner = new Scanner(System.in);

    public void mostrar(String texto) {
        System.out.println(texto);
    }

    public void aviso(String mensaje) {
        System.out.println("AVISO: " + mensaje);
        System.out.println("Corrija la informacion e intentelo nuevamente.");
    }

    public String leerTexto(String mensaje) {
        while (true) {
            System.out.print(mensaje);

            if (!scanner.hasNextLine()) {
                throw new NoSuchElementException("Fin de la entrada.");
            }

            String texto = scanner.nextLine().trim();

            if (!texto.isEmpty()) {
                return texto;
            }

            aviso("Este campo es obligatorio.");
        }
    }

    public String leerNombre(String mensaje) {
        while (true) {
            String nombre = leerTexto(mensaje);

            if (Validador.esNombreValido(nombre)) {
                return Validador.limpiar(nombre);
            }

            aviso("Solo se permiten letras y espacios.");
        }
    }

    public String leerNombreCompleto() {
        String nombres = leerNombre("Nombres completos: ");
        String apellidos = leerNombre("Apellidos: ");
        return nombres + " " + apellidos;
    }

    public int leerEntero(String mensaje, int minimo, int maximo) {
        while (true) {
            String texto = leerTexto(mensaje);

            try {
                int numero = Integer.parseInt(texto);

                if (numero >= minimo && numero <= maximo) {
                    return numero;
                }

                aviso("Ingrese un numero entre " + minimo + " y " + maximo + ".");

            } catch (NumberFormatException e) {
                aviso("Debe ingresar un numero entero.");
            }
        }
    }

    public String leerDni() {
        while (true) {
            String dni = leerTexto("DNI (8 digitos): ");

            if (Validador.esDniValido(dni)) {
                return dni;
            }

            aviso(Paciente.MENSAJE_DNI_INVALIDO);
        }
    }

    public String leerTelefono() {
        while (true) {
            String telefono = leerTexto("Telefono (9 digitos): ");

            if (Validador.esTelefonoValido(telefono)) {
                return telefono;
            }

            aviso("El telefono debe contener exactamente 9 digitos.");
        }
    }

    public String leerUbicacion() {
        while (true) {
            String ubicacion = leerTexto("Ubicacion o direccion: ");

            if (Validador.esUbicacionValida(ubicacion)) {
                return ubicacion;
            }

            aviso("Ingrese una direccion valida (minimo 5 caracteres, con letras).");
        }
    }

    public String leerDistrito() {
        while (true) {
            String distrito = leerTexto("Distrito: ");

            if (Validador.esDistritoValido(distrito)) {
                return distrito;
            }

            aviso("Ingrese un distrito valido.");
        }
    }

    public String leerClave(String mensaje) {
        while (true) {
            String clave = leerTexto(mensaje);

            if (Validador.esClaveValida(clave)) {
                return clave;
            }

            aviso("La clave debe tener al menos 6 caracteres.");
        }
    }
}
