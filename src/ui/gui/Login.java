package ui.gui;

import entidades.personas.Persona;
import entidades.sistema.RegistroLogin;
import entidades.sistema.Usuario;
import servicios.ServicioHistorialLogins;
import servicios.ServicioUsuarios;

import javax.swing.*;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.prefs.Preferences;

/**
 * Pantalla de acceso. El error se muestra dentro del propio panel, registra
 * cada intento y permite recordar el nombre de usuario (nunca la contraseña).
 */
public class Login extends JPanel {
    private static final String PLACEHOLDER_USUARIO = "Escribe tu usuario";
    private static final String CLAVE_PREFERENCIA = "ultimoUsuario";
    private static final Preferences PREFERENCIAS = Preferences.userNodeForPackage(Login.class);

    private final JPanel tarjeta = new JPanel(new GridBagLayout());
    private final JTextField user_t = new JTextField(18);
    private final CampoPasswordConPlaceholder passwd_t = new CampoPasswordConPlaceholder("Escribe tu contraseña");
    private final JToggleButton verPass_b = new JToggleButton("Ver");
    private final JCheckBox recordar_c = new JCheckBox("Recordar usuario");
    private final JLabel mensajeError = new JLabel(" ");
    private final JButton inicio_b = new JButton("Ingresar");

    private final Consumer<Persona> enExito;
    private final Runnable enFracaso;

    public Login(Consumer<Persona> enExito, Runnable enFracaso) {
        this.enExito = enExito;
        this.enFracaso = enFracaso;

        setLayout(new BorderLayout());
        JPanel centro = new JPanel(new GridBagLayout());
        centro.add(tarjeta);
        add(centro, BorderLayout.CENTER);

        tarjeta.setBackground(Color.WHITE);
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(210, 210, 210)),
                BorderFactory.createEmptyBorder(24, 30, 22, 30)));

        construirFormulario();
        configurarEventos();
        limpiar();
        restaurarPreferencias();
    }

    private void construirFormulario() {
        JLabel marca = new JLabel("SISTEMA GYM", SwingConstants.CENTER);
        marca.setFont(new Font("Adwaita Sans", Font.BOLD, 13));
        marca.setForeground(new Color(70, 90, 120));
        agregar(tarjeta, marca, 0, false, true);

        JLabel titulo = new JLabel("Inicio de sesión", SwingConstants.CENTER);
        titulo.setFont(GUI.FUENTE_TITULO);
        agregar(tarjeta, titulo, 1, false, true);

        JLabel subtitulo = new JLabel("Ingresa con tu cuenta para continuar", SwingConstants.CENTER);
        subtitulo.setFont(subtitulo.getFont().deriveFont(Font.PLAIN, 12f));
        subtitulo.setForeground(Color.GRAY);
        agregar(tarjeta, subtitulo, 2, false, true);

        agregar(tarjeta, new JLabel("Usuario"), 3, false, false);
        agregar(tarjeta, user_t, 4, true, false);

        agregar(tarjeta, new JLabel("Contraseña"), 5, false, false);
        JPanel filaPassword = new JPanel(new BorderLayout(6, 0));
        filaPassword.setOpaque(false);
        filaPassword.add(passwd_t, BorderLayout.CENTER);
        filaPassword.add(verPass_b, BorderLayout.EAST);
        agregar(tarjeta, filaPassword, 6, true, false);

        agregar(tarjeta, recordar_c, 7, false, false);

        mensajeError.setForeground(new Color(180, 40, 40));
        mensajeError.setFont(mensajeError.getFont().deriveFont(Font.BOLD, 12f));
        agregar(tarjeta, mensajeError, 8, false, false);

        inicio_b.setFont(inicio_b.getFont().deriveFont(Font.BOLD, 14f));
        inicio_b.setPreferredSize(new Dimension(200, 36));
        agregar(tarjeta, inicio_b, 9, false, true);

        JPanel demo = new JPanel();
        demo.setOpaque(true);
        demo.setBackground(new Color(245, 245, 245));
        demo.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        JLabel demoTexto = new JLabel("<html><center>Credenciales de prueba<br>"
                + "<b>admin / admin</b> · <b>entrenador / entrenador</b></center></html>",
                SwingConstants.CENTER);
        demoTexto.setFont(demoTexto.getFont().deriveFont(Font.PLAIN, 11f));
        demoTexto.setForeground(new Color(90, 90, 90));
        demo.add(demoTexto);
        agregar(tarjeta, demo, 10, true, true);
    }

    private void configurarEventos() {
        aplicarPlaceholder(user_t, PLACEHOLDER_USUARIO);

        verPass_b.addActionListener(_ -> {
            boolean mostrar = verPass_b.isSelected();
            passwd_t.setEchoChar(mostrar ? (char) 0 : '•');
            verPass_b.setText(mostrar ? "Ocultar" : "Ver");
        });

        user_t.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                mensajeError.setText(" ");
            }
        });
        passwd_t.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                mensajeError.setText(" ");
            }
        });

        inicio_b.addActionListener(_ -> intentarIngresar());
    }

    private void intentarIngresar() {
        String user = textoUsuario();
        String passwd = new String(passwd_t.getPassword());
        limpiar();

        if (user.isEmpty() || passwd.isEmpty()) {
            mostrarError("Introduce usuario y contraseña");
            return;
        }

        inicio_b.setEnabled(false);
        inicio_b.setText("Ingresando...");

        SwingWorker<Optional<Persona>, Void> worker = new SwingWorker<>() {
            @Override
            protected Optional<Persona> doInBackground() {
                return ServicioUsuarios.instancia().verificar(new Usuario(user, passwd));
            }

            @Override
            protected void done() {
                try {
                    var verificacion = get();
                    if (verificacion.isEmpty()) {
                        ServicioHistorialLogins.instancia().agregar(new RegistroLogin(
                                user, false, null, "Credenciales incorrectas"));
                        mostrarError("Usuario o contraseña incorrectos");
                    } else {
                        var persona = verificacion.get();
                        ServicioHistorialLogins.instancia().agregar(new RegistroLogin(
                                user, true, persona, "Inicio de sesión correcto"));
                        guardarPreferencias(user);
                        enExito.accept(persona);
                    }
                } catch (Exception e) {
                    mostrarError("No se pudo completar el ingreso");
                    enFracaso.run();
                } finally {
                    inicio_b.setText("Ingresar");
                    inicio_b.setEnabled(true);
                }
            }
        };
        worker.execute();
    }

    /** Deja el formulario listo para el siguiente intento (lo usa el propio login). */
    public void limpiar() {
        user_t.setText(PLACEHOLDER_USUARIO);
        user_t.setForeground(Color.GRAY);
        passwd_t.setText("");
        passwd_t.setEchoChar('•');
        verPass_b.setSelected(false);
        verPass_b.setText("Ver");
        mensajeError.setText(" ");
    }

    private void mostrarError(String texto) {
        mensajeError.setText(texto);
    }

    private String textoUsuario() {
        String texto = user_t.getText().trim();
        return texto.equals(PLACEHOLDER_USUARIO) ? "" : texto;
    }

    private void aplicarPlaceholder(JTextField campo, String placeholder) {
        campo.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (placeholder.equals(campo.getText())) {
                    campo.setText("");
                    campo.setForeground(Color.BLACK);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (campo.getText().isEmpty()) {
                    campo.setText(placeholder);
                    campo.setForeground(Color.GRAY);
                }
            }
        });
    }

    private void restaurarPreferencias() {
        try {
            String usuario = PREFERENCIAS.get(CLAVE_PREFERENCIA, "");
            if (!usuario.isEmpty()) {
                user_t.setText(usuario);
                user_t.setForeground(Color.BLACK);
                recordar_c.setSelected(true);
            }
        } catch (SecurityException ignore) {
            // Si no hay permisos, simplemente no se recuerda nada.
        }
    }

    private void guardarPreferencias(String usuario) {
        try {
            if (recordar_c.isSelected())
                PREFERENCIAS.put(CLAVE_PREFERENCIA, usuario);
            else
                PREFERENCIAS.remove(CLAVE_PREFERENCIA);
        } catch (SecurityException ignore) {
            // Persistir la preferencia es opcional.
        }
    }

    private void agregar(JPanel panel, JComponent c, int fila, boolean expandir, boolean centrar) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = fila;
        g.gridwidth = 2;
        g.insets = new Insets(5, 4, 5, 4);
        g.anchor = centrar ? GridBagConstraints.CENTER : GridBagConstraints.WEST;
        if (expandir) {
            g.fill = GridBagConstraints.HORIZONTAL;
            g.weightx = 1;
        }
        panel.add(c, g);
    }

    @Override
    public void addNotify() {
        super.addNotify();
        if (getRootPane() != null)
            getRootPane().setDefaultButton(inicio_b);
    }

    /** Campo de contraseña que dibuja una pista cuando está vacío. */
    private static class CampoPasswordConPlaceholder extends JPasswordField {
        private final String placeholder;

        CampoPasswordConPlaceholder(String placeholder) {
            super(18);
            this.placeholder = placeholder;
            setEchoChar('•');
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getPassword().length > 0)
                return;

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setColor(Color.GRAY);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            Insets insets = getInsets();
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(placeholder, insets.left, insets.top + fm.getAscent());
            g2.dispose();
        }
    }
}
