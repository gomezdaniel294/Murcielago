import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.text.Normalizer;

/**
Geordi Daniel Gómez Salazar
 */
public class AnalizadorTexto extends JFrame {

    // ---- Clave para el cifrado murcielago: cada letra -> su posicion (0-9) ----
    private static final String CLAVE = "MURCIELAGO";

    // ---- Componentes principales ----
    private JTextArea txtPrincipal;
    private JTextArea txtMurcielago;

    // ---- Etiquetas de resultados (columna izquierda) ----
    private JLabel lblLongitudVal, lblTotalPalabrasVal, lblPrimeraLetraVal,
            lblUltimaLetraVal, lblLetraCentralVal, lblPrimeraPalabraVal,
            lblPalabraCentralVal, lblUltimaPalabraVal;

    // ---- Etiquetas de resultados (columna derecha) ----
    private JLabel lblRepAVal, lblRepEVal, lblRepIVal, lblRepOVal, lblRepUVal,
            lblParVal, lblImparVal;

    // ---- Archivo actualmente abierto (null si el texto no viene de un archivo) ----
    private File archivoActual = null;

    public AnalizadorTexto() {
        super("PROGRAMACION II");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(760, 780);
        setLocationRelativeTo(null);

        setJMenuBar(crearMenuBar());
        setContentPane(crearContenido());
    }

    // =========================================================
    //  MENU
    // =========================================================
    private JMenuBar crearMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        // ---- Menu Archivo ----
        JMenu menuArchivo = new JMenu("Archivo");
        menuArchivo.setMnemonic(KeyEvent.VK_A);

        JMenuItem itemAbrir = new JMenuItem("Abrir");
        itemAbrir.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_A, InputEvent.CTRL_DOWN_MASK));
        itemAbrir.addActionListener(e -> abrirArchivo());

        JMenuItem itemGuardar = new JMenuItem("Guardar");
        itemGuardar.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_G, InputEvent.CTRL_DOWN_MASK));
        itemGuardar.addActionListener(e -> guardarArchivo(false));

        JMenuItem itemGuardarComo = new JMenuItem("Guardar como");
        itemGuardarComo.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F12, 0));
        itemGuardarComo.addActionListener(e -> guardarArchivo(true));

        menuArchivo.add(itemAbrir);
        menuArchivo.add(itemGuardar);
        menuArchivo.add(itemGuardarComo);

        // ---- Menu Editar ----
        JMenu menuEditar = new JMenu("Editar");
        menuEditar.setMnemonic(KeyEvent.VK_E);

        JMenuItem itemCopiar = new JMenuItem("Copiar");
        itemCopiar.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_C, InputEvent.CTRL_DOWN_MASK));
        itemCopiar.addActionListener(e -> txtPrincipal.copy());

        JMenuItem itemCortar = new JMenuItem("Cortar");
        itemCortar.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_X, InputEvent.CTRL_DOWN_MASK));
        itemCortar.addActionListener(e -> txtPrincipal.cut());

        JMenuItem itemPegar = new JMenuItem("Pegar");
        itemPegar.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_P, InputEvent.CTRL_DOWN_MASK));
        itemPegar.addActionListener(e -> txtPrincipal.paste());

        JMenuItem itemBuscar = new JMenuItem("Buscar");
        itemBuscar.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_B, InputEvent.CTRL_DOWN_MASK));
        itemBuscar.addActionListener(e -> buscarPalabra());

        JMenuItem itemReemplazar = new JMenuItem("Reemplazar");
        itemReemplazar.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_R, InputEvent.CTRL_DOWN_MASK));
        itemReemplazar.addActionListener(e -> reemplazarPalabra());

        menuEditar.add(itemCopiar);
        menuEditar.add(itemCortar);
        menuEditar.add(itemPegar);
        menuEditar.addSeparator();
        menuEditar.add(itemBuscar);
        menuEditar.add(itemReemplazar);

        menuBar.add(menuArchivo);
        menuBar.add(menuEditar);
        return menuBar;
    }

    // =========================================================
    //  CONTENIDO PRINCIPAL
    // =========================================================
    private JPanel crearContenido() {
        JPanel panelPrincipal = new JPanel(new BorderLayout(10, 10));
        panelPrincipal.setBorder(new EmptyBorder(10, 15, 10, 15));

        // ---- Titulo ----
        JLabel lblTitulo = new JLabel("MANEJO DE CADENAS", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 18));

        // ---- Area de texto principal ----
        JPanel panelTexto = new JPanel(new BorderLayout(5, 5));
        JLabel lblIndicacion = new JLabel("Ingrese un texto o abra un archivo");
        txtPrincipal = new JTextArea(8, 40);
        txtPrincipal.setLineWrap(true);
        txtPrincipal.setWrapStyleWord(true);
        JScrollPane scrollTexto = new JScrollPane(txtPrincipal);

        JButton btnProcesar = new JButton("Procesar");
        btnProcesar.addActionListener(e -> procesarTexto());
        JPanel panelBoton = new JPanel();
        panelBoton.add(btnProcesar);

        panelTexto.add(lblIndicacion, BorderLayout.NORTH);
        panelTexto.add(scrollTexto, BorderLayout.CENTER);
        panelTexto.add(panelBoton, BorderLayout.SOUTH);

        // ---- Panel de estadisticas (dos columnas) ----
        JPanel panelStats = new JPanel(new GridLayout(1, 2, 20, 0));
        panelStats.add(crearColumnaIzquierda());
        panelStats.add(crearColumnaDerecha());

        // ---- Panel Norte: titulo + texto + boton + estadisticas ----
        JPanel panelNorte = new JPanel();
        panelNorte.setLayout(new BoxLayout(panelNorte, BoxLayout.Y_AXIS));
        panelNorte.add(lblTitulo);
        panelNorte.add(Box.createVerticalStrut(8));
        panelNorte.add(panelTexto);
        panelNorte.add(Box.createVerticalStrut(10));
        panelNorte.add(panelStats);

        // ---- Panel Sur: traduccion clave murcielago ----
        JPanel panelMurcielago = new JPanel(new BorderLayout(5, 5));
        JLabel lblTituloMurcielago = new JLabel("TRADUCCION A CLAVE MURCIELAGO", SwingConstants.CENTER);
        lblTituloMurcielago.setFont(new Font("SansSerif", Font.BOLD, 16));
        txtMurcielago = new JTextArea(5, 40);
        txtMurcielago.setEditable(false);
        txtMurcielago.setLineWrap(true);
        txtMurcielago.setWrapStyleWord(true);
        JScrollPane scrollMurcielago = new JScrollPane(txtMurcielago);
        panelMurcielago.add(lblTituloMurcielago, BorderLayout.NORTH);
        panelMurcielago.add(scrollMurcielago, BorderLayout.CENTER);

        panelPrincipal.add(panelNorte, BorderLayout.CENTER);
        panelPrincipal.add(panelMurcielago, BorderLayout.SOUTH);

        return panelPrincipal;
    }

    private JPanel crearColumnaIzquierda() {
        JPanel panel = new JPanel(new GridLayout(7, 2, 5, 6));

        lblLongitudVal = new JLabel("0");
        lblTotalPalabrasVal = new JLabel("0");
        lblPrimeraLetraVal = new JLabel("-");
        lblUltimaLetraVal = new JLabel("-");
        lblLetraCentralVal = new JLabel("-");
        lblPrimeraPalabraVal = new JLabel("-");
        lblPalabraCentralVal = new JLabel("-");
        lblUltimaPalabraVal = new JLabel("-");

        panel.add(new JLabel("Longitud del texto......:"));
        panel.add(lblLongitudVal);
        panel.add(new JLabel("Total de palabras......:"));
        panel.add(lblTotalPalabrasVal);
        panel.add(new JLabel("Primer letra del texto.:"));
        panel.add(lblPrimeraLetraVal);
        panel.add(new JLabel("Ultima letra del texto:"));
        panel.add(lblUltimaLetraVal);
        panel.add(new JLabel("Letra central del texto:"));
        panel.add(lblLetraCentralVal);
        panel.add(new JLabel("Primera palabra.........:"));
        panel.add(lblPrimeraPalabraVal);
        panel.add(new JLabel("Palabra central..........:"));
        panel.add(lblPalabraCentralVal);

        // La ultima palabra la agregamos en una fila aparte (8 conceptos, 7 filas)
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(panel, BorderLayout.NORTH);

        JPanel filaExtra = new JPanel(new GridLayout(1, 2, 5, 6));
        filaExtra.add(new JLabel("Ultima palabra...........:"));
        filaExtra.add(lblUltimaPalabraVal);
        wrapper.add(filaExtra, BorderLayout.CENTER);

        return wrapper;
    }

    private JPanel crearColumnaDerecha() {
        JPanel panel = new JPanel(new GridLayout(7, 2, 5, 6));

        lblRepAVal = new JLabel("0");
        lblRepEVal = new JLabel("0");
        lblRepIVal = new JLabel("0");
        lblRepOVal = new JLabel("0");
        lblRepUVal = new JLabel("0");
        lblParVal = new JLabel("0");
        lblImparVal = new JLabel("0");

        panel.add(new JLabel("Repeticiones de \"A\",\"a\" o \"a\":"));
        panel.add(lblRepAVal);
        panel.add(new JLabel("Repeticiones de \"E\",\"e\" o \"e\":"));
        panel.add(lblRepEVal);
        panel.add(new JLabel("Repeticiones de \"I\",\"i\" o \"i\":"));
        panel.add(lblRepIVal);
        panel.add(new JLabel("Repeticiones de \"O\",\"o\" o \"o\":"));
        panel.add(lblRepOVal);
        panel.add(new JLabel("Repeticiones de \"U\",\"u\" o \"u\":"));
        panel.add(lblRepUVal);
        panel.add(new JLabel("Palabras con cant. caracteres par:"));
        panel.add(lblParVal);
        panel.add(new JLabel("Palabras con cant. caracteres impar:"));
        panel.add(lblImparVal);

        return panel;
    }

    // =========================================================
    //  LOGICA: PROCESAR TEXTO
    // =========================================================
    private void procesarTexto() {
        String texto = txtPrincipal.getText();

        int longitud = texto.length();
        String textoTrim = texto.trim();
        String[] palabras = textoTrim.isEmpty() ? new String[0] : textoTrim.split("\\s+");
        int totalPalabras = palabras.length;

        char primeraLetra = longitud > 0 ? texto.charAt(0) : ' ';
        char ultimaLetra = longitud > 0 ? texto.charAt(longitud - 1) : ' ';
        char letraCentral = longitud > 0 ? texto.charAt((longitud - 1) / 2) : ' ';

        String primeraPalabra = totalPalabras > 0 ? palabras[0] : "";
        String ultimaPalabra = totalPalabras > 0 ? palabras[totalPalabras - 1] : "";
        String palabraCentral = totalPalabras > 0 ? palabras[(totalPalabras - 1) / 2] : "";

        int repA = 0, repE = 0, repI = 0, repO = 0, repU = 0;
        for (int i = 0; i < longitud; i++) {
            char base = Character.toUpperCase(quitarAcento(texto.charAt(i)));
            switch (base) {
                case 'A': repA++; break;
                case 'E': repE++; break;
                case 'I': repI++; break;
                case 'O': repO++; break;
                case 'U': repU++; break;
                default: break;
            }
        }

        int par = 0, impar = 0;
        for (String p : palabras) {
            if (p.length() % 2 == 0) par++;
            else impar++;
        }

        // ---- Actualizar etiquetas ----
        lblLongitudVal.setText(String.valueOf(longitud));
        lblTotalPalabrasVal.setText(String.valueOf(totalPalabras));
        lblPrimeraLetraVal.setText(longitud > 0 ? String.valueOf(primeraLetra) : "-");
        lblUltimaLetraVal.setText(longitud > 0 ? String.valueOf(ultimaLetra) : "-");
        lblLetraCentralVal.setText(longitud > 0 ? String.valueOf(letraCentral) : "-");
        lblPrimeraPalabraVal.setText(primeraPalabra.isEmpty() ? "-" : primeraPalabra);
        lblPalabraCentralVal.setText(palabraCentral.isEmpty() ? "-" : palabraCentral);
        lblUltimaPalabraVal.setText(ultimaPalabra.isEmpty() ? "-" : ultimaPalabra);

        lblRepAVal.setText(String.valueOf(repA));
        lblRepEVal.setText(String.valueOf(repE));
        lblRepIVal.setText(String.valueOf(repI));
        lblRepOVal.setText(String.valueOf(repO));
        lblRepUVal.setText(String.valueOf(repU));
        lblParVal.setText(String.valueOf(par));
        lblImparVal.setText(String.valueOf(impar));

        // ---- Traduccion a clave murcielago ----
        txtMurcielago.setText(aClaveMurcielago(texto));
    }

    /**
     * Quita el acento/tilde de una letra para poder compararla sin importar
     * si el usuario escribio "a" o "a" con tilde, etc.
     */
    private char quitarAcento(char c) {
        String normalizado = Normalizer.normalize(String.valueOf(c), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return normalizado.isEmpty() ? c : normalizado.charAt(0);
    }

    /**
     * Traduce un texto a "Clave Murcielago": cada letra de la palabra
     * MURCIELAGO se reemplaza por su posicion (0-9). Las letras que no
     * pertenecen a la palabra murcielago (y los demas caracteres) se dejan
     * igual que en el texto original.
     */
    private String aClaveMurcielago(String texto) {
        StringBuilder sb = new StringBuilder();
        for (char original : texto.toCharArray()) {
            char base = Character.toUpperCase(quitarAcento(original));
            int idx = CLAVE.indexOf(base);
            if (idx >= 0) {
                sb.append(idx);
            } else {
                sb.append(original);
            }
        }
        return sb.toString();
    }

    // =========================================================
    //  LOGICA: ARCHIVO
    // =========================================================
    private void abrirArchivo() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Archivos de texto (*.txt)", "txt"));
        int resultado = chooser.showOpenDialog(this);
        if (resultado == JFileChooser.APPROVE_OPTION) {
            File archivo = chooser.getSelectedFile();
            try {
                String contenido = Files.readString(archivo.toPath(), StandardCharsets.UTF_8);
                txtPrincipal.setText(contenido);
                archivoActual = archivo;
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this,
                        "No se pudo abrir el archivo:\n" + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void guardarArchivo(boolean forzarDialogo) {
        File destino = archivoActual;

        if (forzarDialogo || destino == null) {
            JFileChooser chooser = new JFileChooser();
            chooser.setFileFilter(new FileNameExtensionFilter("Archivos de texto (*.txt)", "txt"));
            int resultado = chooser.showSaveDialog(this);
            if (resultado != JFileChooser.APPROVE_OPTION) return;

            destino = chooser.getSelectedFile();
            if (!destino.getName().toLowerCase().endsWith(".txt")) {
                destino = new File(destino.getParentFile(), destino.getName() + ".txt");
            }
        }

        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(destino), StandardCharsets.UTF_8))) {
            writer.write(txtPrincipal.getText());
            archivoActual = destino;
            JOptionPane.showMessageDialog(this, "Archivo guardado correctamente.",
                    "Guardar", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "No se pudo guardar el archivo:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // =========================================================
    //  LOGICA: BUSCAR / REEMPLAZAR
    // =========================================================
    private void buscarPalabra() {
        String palabra = JOptionPane.showInputDialog(this, "Palabra a buscar:", "Buscar", JOptionPane.QUESTION_MESSAGE);
        if (palabra == null || palabra.isEmpty()) return;

        String texto = txtPrincipal.getText();
        int desde = txtPrincipal.getCaretPosition();
        int indice = texto.indexOf(palabra, desde);
        if (indice < 0) {
            // Si no se encontro desde la posicion actual, buscar desde el inicio
            indice = texto.indexOf(palabra);
        }

        if (indice >= 0) {
            txtPrincipal.requestFocus();
            txtPrincipal.select(indice, indice + palabra.length());
        } else {
            JOptionPane.showMessageDialog(this, "No se encontro la palabra \"" + palabra + "\".",
                    "Buscar", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void reemplazarPalabra() {
        JTextField campoBuscar = new JTextField();
        JTextField campoReemplazo = new JTextField();
        JPanel panel = new JPanel(new GridLayout(2, 2, 5, 5));
        panel.add(new JLabel("Buscar:"));
        panel.add(campoBuscar);
        panel.add(new JLabel("Reemplazar por:"));
        panel.add(campoReemplazo);

        int opcion = JOptionPane.showConfirmDialog(this, panel, "Reemplazar",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (opcion == JOptionPane.OK_OPTION) {
            String buscar = campoBuscar.getText();
            String reemplazo = campoReemplazo.getText();
            if (buscar.isEmpty()) return;

            String textoActual = txtPrincipal.getText();
            if (!textoActual.contains(buscar)) {
                JOptionPane.showMessageDialog(this, "No se encontro la palabra \"" + buscar + "\".",
                        "Reemplazar", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            txtPrincipal.setText(textoActual.replace(buscar, reemplazo));
        }
    }

    // =========================================================
    //  MAIN
    // =========================================================
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) { }

        SwingUtilities.invokeLater(() -> {
            AnalizadorTexto ventana = new AnalizadorTexto();
            ventana.setVisible(true);
        });
    }
}