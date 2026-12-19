package vista;

import controlador.AdminUsuariosControlador;
import tools.Herramientas;

import javax.swing.*;
import java.awt.*;
import java.util.List;


public class VistaRevisarEjercicio extends JFrame {
    private final AdminUsuariosControlador controlador;
    private JTextArea areaEjercicios;
    private JButton btnCargarEjercicios;
    private JButton btnEliminarPorMatricula;
    private JButton btnVolver;

    public VistaRevisarEjercicio() {
        this.controlador = new AdminUsuariosControlador();
    }
    public void mostrarVentana() {

        setTitle("Menú de Administración - Ejercicios Disponibles");
        setSize(500, 550);
        setResizable(false);
        setLayout(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        Color negroAdmin = new Color(30, 30, 30);
        Color doradoAdmin = new Color(212, 175, 55);
        getContentPane().setBackground(negroAdmin);

        // 1. Barra superior
        JPanel barraSuperior = Herramientas.crearPanel(doradoAdmin, 0, 0, 500, 60);
        JLabel lblTitulo = Herramientas.crearLabels(18, "Panel de Gestión de Ejercicios", 95, 10, 320, 40);
        lblTitulo.setForeground(Color.BLACK);
        barraSuperior.add(lblTitulo);
        add(barraSuperior);

        // 2. Molde central para listar los ejercicios/rutinas de los usuarios
        areaEjercicios = new JTextArea();
        areaEjercicios.setEditable(false);
        areaEjercicios.setBackground(new Color(45, 45, 45));
        areaEjercicios.setForeground(Color.WHITE);
        areaEjercicios.setFont(new Font("Monospaced", Font.PLAIN, 12));
        areaEjercicios.setText("Presione 'Ver Ejercicios' para cargar los registros disponibles...");

        JScrollPane scrollPane = new JScrollPane(areaEjercicios);
        scrollPane.setBounds(40, 80, 420, 270);
        add(scrollPane);

        // 3. Botones de acción (esqueleto listo para conectar al controlador)
        btnCargarEjercicios = Herramientas.crearBoton(
                "Ver Ejercicios", 40, 370, 200, 40, e -> btnCargarEjerciciosAccion()
        );
        btnEliminarPorMatricula = Herramientas.crearBoton(
                "Eliminar por Matrícula", 260, 370, 200, 40, e -> btnEliminarPorMatriculaAccion()
        );
        btnVolver = Herramientas.crearBoton(
                "Volver", 150, 435, 200, 40, e -> dispose()
        );

        add(btnCargarEjercicios);
        add(btnEliminarPorMatricula);
        add(btnVolver);

        // 4.después de agregar todos los componentes
        setVisible(true);
    }

    public void btnCargarEjerciciosAccion() {
        List<String> rutinas = controlador.obtenerTodasLasRutinas();

        if (rutinas.isEmpty()) {
            areaEjercicios.setText("No hay rutinas ni ejercicios registrados en el sistema.");
            return;
        }

        StringBuilder sb = new StringBuilder("=== RUTINAS Y EJERCICIOS POR USUARIO ===\n\n");
        for (String r : rutinas) {
            sb.append(r).append("\n----------------------------------------\n");
        }
        areaEjercicios.setText(sb.toString());
    }

    public void btnEliminarPorMatriculaAccion() {
        String matricula = JOptionPane.showInputDialog(
                this,
                "Ingrese la matrícula del usuario cuyos ejercicios desea eliminar:",
                "Eliminar Ejercicios",
                JOptionPane.QUESTION_MESSAGE
        );

        if (matricula != null && !matricula.trim().isEmpty()) {
            boolean elinacion = controlador.eliminarRutina(matricula.trim());

            if (elinacion) {
                JOptionPane.showMessageDialog(this, "Rutina y ejercicios eliminados correctamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                btnCargarEjerciciosAccion(); // Refresca el visor automáticamente
            } else {
                JOptionPane.showMessageDialog(this, "El usuario con matrícula " + matricula + " no tiene ejercicios registrados.", "Sin registros", JOptionPane.WARNING_MESSAGE);
            }


        }
    }
}
