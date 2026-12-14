package controlador;

import datos.GestorUsuariosCSV;
import modelo.TestFisico;
import modelo.Usuario;
import modelo.Nivel;

/**
 * Coordina la validación y el guardado del test físico inicial.
 * Comprueba si el usuario tiene un nivel reconocido antes
 * de acceder a su rutina.
 */
public class TestFisicoControlador {

    private final Usuario usuario;
    private final TestFisico test = new TestFisico();
    private final GestorUsuariosCSV gestor = new GestorUsuariosCSV();

    // Vincula el test con el usuario que inició sesión.
    public TestFisicoControlador(Usuario usuario) {
        if (usuario == null) {
            throw new IllegalArgumentException(
                    "Debe existir un usuario con sesión iniciada."
            );
        }

        this.usuario = usuario;
    }

    // Comprueba si el usuario posee un nivel reconocido por el enum.
    public boolean tieneTestRealizado() {
        String nivel = usuario.getNivel();

        if (nivel == null || nivel.isBlank()) {
            return false;
        }

        try {
            Nivel.valueOf(nivel);
            return true;
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    // Valida las respuestas, calcula el nivel y guarda el resultado.
    public Nivel completarTest(
            String lagartijasTexto,
            String sentadillasTexto,
            String abdominalesTexto) {

        int lagartijas = convertirRepeticiones(lagartijasTexto);
        int sentadillas = convertirRepeticiones(sentadillasTexto);
        int abdominales = convertirRepeticiones(abdominalesTexto);

        String genero = usuario.getGenero();

        // Verifica que el género permita realizar la evaluación.
        if (!"M".equals(genero) && !"F".equals(genero)) {
            throw new IllegalArgumentException(
                    "El usuario debe tener registrado su sexo como M o F."
            );
        }

        // Solicita al modelo el cálculo del nivel físico.
        Nivel nivel = test.calcularNivel(
                lagartijas, sentadillas, abdominales, genero
        );

        // Conserva el nivel anterior antes de actualizarlo.
        String nivelAnterior = usuario.getNivel();
        usuario.setNivel(nivel.name());

        try {
            gestor.actualizarUsuario(usuario);
        } catch (RuntimeException ex) {
            // Intenta restaurar el nivel anterior si falla el guardado.
            usuario.setNivel(nivelAnterior);
            throw ex;
        }

        return nivel;
    }

    // Convierte el texto a un entero y rechaza valores negativos.
    private int convertirRepeticiones(String texto) {
        int repeticiones;

        try {
            repeticiones = Integer.parseInt(texto.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(
                    "Completa todos los campos con números enteros."
            );
        }

        if (repeticiones < 0) {
            throw new IllegalArgumentException(
                    "Las repeticiones no pueden ser negativas."
            );
        }

        return repeticiones;
    }
}