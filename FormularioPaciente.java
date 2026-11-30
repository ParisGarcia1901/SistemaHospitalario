package com.mycompany.sistemahospitalario.ui.grafica;

import com.mycompany.sistemahospitalario.modelo.Paciente;
import com.mycompany.sistemahospitalario.util.Validador;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/**
 * Formulario de datos del paciente, usado al registrarse y al actualizar datos.
 * Cada campo tiene su propio mensaje de error en rojo para que el usuario sepa
 * exactamente que corregir.
 */
final class FormularioPaciente extends JPanel {

    private static final long serialVersionUID = 1L;

    enum Modo { REGISTRO, ACTUALIZACION }

    private final Modo modo;
    private final JTextField dni = new JTextField(22);
    private final JTextField nombre = new JTextField(22);
    private final JTextField edad = new JTextField(22);
    private final JTextField telefono = new JTextField(22);
    private final JTextField direccion = new JTextField(22);
    private final JTextField distrito = new JTextField(22);
    private final JPasswordField clave = new JPasswordField(22);
    private final JPasswordField repetirClave = new JPasswordField(22);

    private final JLabel errorDni = Estilo.etiquetaError();
    private final JLabel errorNombre = Estilo.etiquetaError();
    private final JLabel errorEdad = Estilo.etiquetaError();
    private final JLabel errorTelefono = Estilo.etiquetaError();
    private final JLabel errorDireccion = Estilo.etiquetaError();
    private final JLabel errorDistrito = Estilo.etiquetaError();
    private final JLabel errorClave = Estilo.etiquetaError();
    private final JLabel errorRepetir = Estilo.etiquetaError();
    private final JLabel resumen = Estilo.etiquetaError();

    private int fila;

    FormularioPaciente(Modo modo) {
        this.modo = modo;
        setLayout(new GridBagLayout());

        agregar("DNI (8 digitos)", dni, errorDni);
        agregar("Nombres y apellidos", nombre, errorNombre);
        agregar("Edad", edad, errorEdad);
        agregar("Telefono (9 digitos)", telefono, errorTelefono);
        agregar("Direccion", direccion, errorDireccion);
        agregar("Distrito", distrito, errorDistrito);

        if (modo == Modo.REGISTRO) {
            agregar("Clave (minimo 6)", clave, errorClave);
            agregar("Repetir clave", repetirClave, errorRepetir);
            // Avisa apenas el usuario sale del campo, sin esperar al boton.
            dni.addFocusListener(new FocusAdapter() {
                @Override
                public void focusLost(FocusEvent e) {
                    String texto = dni.getText().trim();
                    if (!texto.isEmpty()) {
                        validarDni();
                    }
                }
            });
        } else {
            dni.setEditable(false);
        }

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = fila;
        c.gridwidth = 2;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(8, 4, 0, 4);
        add(resumen, c);
    }

    private void agregar(String titulo, JComponent campo, JLabel error) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = fila++;
        c.insets = new Insets(6, 4, 0, 4);
        c.anchor = GridBagConstraints.EAST;
        c.gridx = 0;
        add(new JLabel(titulo), c);

        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.WEST;
        add(campo, c);

        c.gridy = fila++;
        c.insets = new Insets(0, 4, 0, 4);
        add(error, c);
    }

    private void poner(JLabel etiqueta, String mensaje) {
        etiqueta.setText(mensaje == null ? " "
                : "<html><body style='width:320px'>" + mensaje + "</body></html>");
        ajustarVentana();
    }

    /** Si los mensajes de error agrandan el formulario, la ventana crece con ellos. */
    private void ajustarVentana() {
        revalidate();
        java.awt.Window ventana = javax.swing.SwingUtilities.getWindowAncestor(this);
        if (ventana instanceof javax.swing.JDialog) {
            ventana.pack();
        }
    }

    private boolean validarDni() {
        if (Validador.esDniValido(dni.getText().trim())) {
            poner(errorDni, null);
            return true;
        }
        poner(errorDni, Paciente.MENSAJE_DNI_INVALIDO);
        return false;
    }

    /** Revisa todos los campos y muestra un mensaje junto a cada dato incorrecto. */
    boolean validar() {
        boolean ok = true;
        poner(resumen, null);

        if (modo == Modo.REGISTRO) {
            ok &= validarDni();
        }

        String nombreTexto = nombre.getText().trim();
        if (!Validador.esNombreValido(nombreTexto) || !nombreTexto.contains(" ")) {
            poner(errorNombre, "Nombre invalido: escriba nombres y apellidos, solo letras y espacios.");
            ok = false;
        } else {
            poner(errorNombre, null);
        }

        try {
            int valor = Integer.parseInt(edad.getText().trim());
            if (Validador.esEdadValida(valor)) {
                poner(errorEdad, null);
            } else {
                poner(errorEdad, "Edad invalida: debe estar entre 1 y 120.");
                ok = false;
            }
        } catch (NumberFormatException e) {
            poner(errorEdad, "Edad invalida: ingrese un numero entero.");
            ok = false;
        }

        if (Validador.esTelefonoValido(telefono.getText().trim())) {
            poner(errorTelefono, null);
        } else {
            poner(errorTelefono, "Telefono invalido: debe tener exactamente 9 digitos.");
            ok = false;
        }

        if (Validador.esUbicacionValida(direccion.getText())) {
            poner(errorDireccion, null);
        } else {
            poner(errorDireccion, "Direccion invalida: minimo 5 caracteres y con letras.");
            ok = false;
        }

        if (Validador.esDistritoValido(distrito.getText())) {
            poner(errorDistrito, null);
        } else {
            poner(errorDistrito, "Distrito invalido: solo letras y espacios.");
            ok = false;
        }

        if (modo == Modo.REGISTRO) {
            String clave1 = new String(clave.getPassword());
            String clave2 = new String(repetirClave.getPassword());

            if (Validador.esClaveValida(clave1)) {
                poner(errorClave, null);
            } else {
                poner(errorClave, "La clave debe tener al menos 6 caracteres.");
                ok = false;
            }

            if (clave1.equals(clave2)) {
                poner(errorRepetir, null);
            } else {
                poner(errorRepetir, "Las claves no coinciden.");
                ok = false;
            }
        }

        if (!ok) {
            poner(resumen, "Hay datos invalidos. Corrijalos e intentelo nuevamente.");
        }
        return ok;
    }

    void mostrarErrorDni(String mensaje) {
        poner(errorDni, mensaje);
    }

    void mostrarResumen(String mensaje) {
        poner(resumen, mensaje);
    }

    void cargar(Paciente p) {
        dni.setText(p.getDni());
        nombre.setText(p.getNombre());
        edad.setText(String.valueOf(p.getEdad()));
        telefono.setText(p.getTelefono());
        direccion.setText(p.getUbicacion());
        distrito.setText(p.getDistrito());
    }

    String getDni() {
        return dni.getText().trim();
    }

    String getNombre() {
        return nombre.getText().trim();
    }

    int getEdad() {
        return Integer.parseInt(edad.getText().trim());
    }

    String getTelefono() {
        return telefono.getText().trim();
    }

    String getDireccion() {
        return direccion.getText().trim();
    }

    String getDistrito() {
        return distrito.getText().trim();
    }

    String getClave() {
        return new String(clave.getPassword());
    }
}
