package vista;

import logica.BellmanFord;
import modelo.Arista;
import modelo.Nodo;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

// Ventana principal del algoritmo de Bellman-Ford
public class VentanaBellman extends JFrame {

    // Colores del tema oscuro (mismo estilo que KruskalMST)
    private static final Color FONDO      = new Color(0x1a1a2e);
    private static final Color HEADER     = new Color(0x16213e);
    private static final Color NODO_COL   = new Color(0x4a90d9);
    private static final Color NODO_BORDE = new Color(0x7ab3e8);
    private static final Color RUTA_COL   = new Color(0xff4444);  // rojo brillante para rutas
    private static final Color ARISTA_COL = new Color(0x555577);
    private static final Color TEXTO      = Color.WHITE;
    private static final Color BTN_AZUL   = new Color(0x1a3a6b);
    private static final Color BTN_GRIS   = new Color(0x3a3a55);

    private List<Nodo>   nodos;
    private List<Arista> aristas;
    private int[][]      pos;

    private BellmanFord   bellmanFord;
    private double[]      distancias;
    private List<Integer> rutaActual = new ArrayList<>();
    private int           origenActual = 0;

    // Componentes de la UI
    private PanelGrafoBellman panelGrafo;
    private DefaultTableModel modeloTabla;
    private JLabel            lblEstado;
    private JComboBox<String> comboOrigen;

    public VentanaBellman() {
        inicializarDatos();
        construirGUI();
        ejecutarBellmanFord(); // correr con nodo 0 por defecto
    }

    // 15 portales/estaciones de TransMilenio Bogotá — grafo DIRIGIDO bidireccional (48 aristas)
    private void inicializarDatos() {
        nodos = new ArrayList<>();
        nodos.add(new Nodo(0,  "UMB Bogotá"));
        nodos.add(new Nodo(1,  "Portal Norte"));
        nodos.add(new Nodo(2,  "Portal Sur"));
        nodos.add(new Nodo(3,  "Portal de la 80"));
        nodos.add(new Nodo(4,  "Portal Suba"));
        nodos.add(new Nodo(5,  "Portal Américas"));
        nodos.add(new Nodo(6,  "Portal El Tunal"));
        nodos.add(new Nodo(7,  "Portal Usme"));
        nodos.add(new Nodo(8,  "Portal 20 de Julio"));
        nodos.add(new Nodo(9,  "Est. San Mateo"));
        nodos.add(new Nodo(10, "Est. Banderas"));
        nodos.add(new Nodo(11, "Est. Museo Nacional"));
        nodos.add(new Nodo(12, "Portal El Dorado"));
        nodos.add(new Nodo(13, "Est. Ricaurte"));
        nodos.add(new Nodo(14, "Est. NQS Calle 75"));

        // Posiciones en el panel de dibujo (780×520) — mismas que KruskalMST
        pos = new int[][] {
            {330,  40}, // 0  UMB Bogotá
            {110, 125}, // 1  Portal Norte
            {593, 364}, // 2  Portal Sur
            {203, 395}, // 3  Portal de la 80
            { 94, 300}, // 4  Portal Suba
            {515, 405}, // 5  Portal Américas
            {671, 300}, // 6  Portal El Tunal
            {703, 218}, // 7  Portal Usme
            {624,  93}, // 8  Portal 20 de Julio
            {656, 447}, // 9  Est. San Mateo
            {452, 383}, // 10 Est. Banderas
            {374, 103}, // 11 Est. Museo Nacional
            {359, 457}, // 12 Portal El Dorado
            {437, 238}, // 13 Est. Ricaurte
            {265, 228}, // 14 Est. NQS Calle 75
        };

        Nodo[] n = nodos.toArray(new Nodo[0]);
        aristas = new ArrayList<>();
        // Cada par no dirigido de Kruskal genera dos aristas dirigidas (ida y vuelta)
        aristas.add(new Arista(n[9],  n[2],   5.0)); aristas.add(new Arista(n[2],  n[9],   5.0));
        aristas.add(new Arista(n[2],  n[13], 11.0)); aristas.add(new Arista(n[13], n[2],  11.0));
        aristas.add(new Arista(n[6],  n[13],  8.3)); aristas.add(new Arista(n[13], n[6],   8.3));
        aristas.add(new Arista(n[9],  n[12], 18.0)); aristas.add(new Arista(n[12], n[9],  18.0));
        aristas.add(new Arista(n[9],  n[1],  32.0)); aristas.add(new Arista(n[1],  n[9],  32.0));
        aristas.add(new Arista(n[10], n[13],  6.8)); aristas.add(new Arista(n[13], n[10],  6.8));
        aristas.add(new Arista(n[13], n[8],   6.4)); aristas.add(new Arista(n[8],  n[13],  6.4));
        aristas.add(new Arista(n[8],  n[11],  6.7)); aristas.add(new Arista(n[11], n[8],   6.7));
        aristas.add(new Arista(n[11], n[13],  3.5)); aristas.add(new Arista(n[13], n[11],  3.5));
        aristas.add(new Arista(n[11], n[0],   3.9)); aristas.add(new Arista(n[0],  n[11],  3.9));
        aristas.add(new Arista(n[11], n[7],  13.0)); aristas.add(new Arista(n[7],  n[11], 13.0));
        aristas.add(new Arista(n[11], n[12], 13.0)); aristas.add(new Arista(n[12], n[11], 13.0));
        aristas.add(new Arista(n[7],  n[1],  29.0)); aristas.add(new Arista(n[1],  n[7],  29.0));
        aristas.add(new Arista(n[7],  n[4],  30.0)); aristas.add(new Arista(n[4],  n[7],  30.0));
        aristas.add(new Arista(n[7],  n[12], 22.0)); aristas.add(new Arista(n[12], n[7],  22.0));
        aristas.add(new Arista(n[13], n[12], 12.0)); aristas.add(new Arista(n[12], n[13], 12.0));
        aristas.add(new Arista(n[13], n[3],  14.0)); aristas.add(new Arista(n[3],  n[13], 14.0));
        aristas.add(new Arista(n[13], n[4],  19.0)); aristas.add(new Arista(n[4],  n[13], 19.0));
        aristas.add(new Arista(n[13], n[14],  8.4)); aristas.add(new Arista(n[14], n[13],  8.4));
        aristas.add(new Arista(n[14], n[3],   6.9)); aristas.add(new Arista(n[3],  n[14],  6.9));
        aristas.add(new Arista(n[14], n[4],  11.0)); aristas.add(new Arista(n[4],  n[14], 11.0));
        aristas.add(new Arista(n[14], n[1],  11.0)); aristas.add(new Arista(n[1],  n[14], 11.0));
        aristas.add(new Arista(n[1],  n[3],  12.0)); aristas.add(new Arista(n[3],  n[1],  12.0));
        aristas.add(new Arista(n[10], n[5],   5.6)); aristas.add(new Arista(n[5],  n[10],  5.6));
    }

    private void construirGUI() {
        setTitle("Algoritmo de Bellman-Ford – Rutas Mínimas");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1150, 720);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(FONDO);

        add(crearHeader(), BorderLayout.NORTH);
        add(crearCentro(), BorderLayout.CENTER);
        add(crearBarraEstado(), BorderLayout.SOUTH);
    }

    private JPanel crearHeader() {
        JPanel h = new JPanel(new GridLayout(2, 1));
        h.setBackground(HEADER);
        h.setBorder(new EmptyBorder(14, 20, 14, 20));

        JLabel titulo = new JLabel("Algoritmo de Bellman-Ford", SwingConstants.CENTER);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titulo.setForeground(TEXTO);

        JLabel sub = new JLabel("Rutas Mínimas · Portales TransMilenio Bogotá · Grafo dirigido bidireccional", SwingConstants.CENTER);
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        sub.setForeground(new Color(0xaaaacc));

        h.add(titulo);
        h.add(sub);
        return h;
    }

    private JSplitPane crearCentro() {
        // Panel izquierdo: grafo dirigido
        panelGrafo = new PanelGrafoBellman();
        panelGrafo.setPreferredSize(new Dimension(780, 520));

        // Panel derecho: controles + tabla
        JPanel derecho = new JPanel(new BorderLayout());
        derecho.setBackground(FONDO);
        derecho.setBorder(new EmptyBorder(10, 5, 10, 10));

        derecho.add(crearPanelControles(), BorderLayout.NORTH);
        derecho.add(crearPanelTabla(),     BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, panelGrafo, derecho);
        split.setDividerLocation(780);
        split.setDividerSize(4);
        split.setBackground(FONDO);
        return split;
    }

    private JPanel crearPanelControles() {
        JPanel ctrl = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        ctrl.setBackground(HEADER);
        ctrl.setBorder(new EmptyBorder(5, 8, 5, 8));

        JLabel lbl = new JLabel("Nodo origen:");
        lbl.setForeground(new Color(0xaaaacc));
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        comboOrigen = new JComboBox<>();
        comboOrigen.setBackground(new Color(0x2a2a44));
        comboOrigen.setForeground(TEXTO);
        comboOrigen.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        for (Nodo n : nodos) comboOrigen.addItem(n.getNombre());

        JButton btnCalc = crearBoton("Calcular", BTN_AZUL);
        btnCalc.addActionListener(e -> {
            origenActual = comboOrigen.getSelectedIndex();
            rutaActual.clear();
            panelGrafo.setRuta(rutaActual);
            ejecutarBellmanFord();
        });

        ctrl.add(lbl);
        ctrl.add(comboOrigen);
        ctrl.add(btnCalc);

        // Leyenda de colores
        JPanel leyenda = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        leyenda.setBackground(HEADER);
        leyenda.add(cuadroColor(RUTA_COL, "Ruta seleccionada"));

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(HEADER);
        wrapper.add(ctrl,    BorderLayout.NORTH);
        wrapper.add(leyenda, BorderLayout.SOUTH);
        return wrapper;
    }

    private JLabel cuadroColor(Color color, String texto) {
        JLabel lbl = new JLabel("■ " + texto);
        lbl.setForeground(color);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        return lbl;
    }

    private JScrollPane crearPanelTabla() {
        // Columnas: Ciudad destino, Distancia, Ruta completa
        modeloTabla = new DefaultTableModel(new String[]{"Ciudad", "Distancia (km)", "Ruta"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable tabla = new JTable(modeloTabla);
        tabla.setBackground(new Color(0x2a2a44));
        tabla.setForeground(TEXTO);
        tabla.setSelectionBackground(new Color(0x3a3a66));
        tabla.setSelectionForeground(TEXTO);
        tabla.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tabla.getTableHeader().setBackground(HEADER);
        tabla.getTableHeader().setForeground(new Color(0xaaaacc));
        tabla.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tabla.setRowHeight(24);
        tabla.setGridColor(new Color(0x3a3a55));

        // Al seleccionar una fila, resaltar la ruta en el grafo
        tabla.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting() && tabla.getSelectedRow() >= 0) {
                    int destId = tabla.getSelectedRow(); // la fila coincide con el id del nodo
                    if (bellmanFord != null && distancias != null) {
                        rutaActual = bellmanFord.reconstruirRuta(destId);
                        panelGrafo.setRuta(rutaActual);
                        panelGrafo.repaint();
                    }
                }
            }
        });

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBackground(FONDO);
        scroll.getViewport().setBackground(new Color(0x2a2a44));
        scroll.setBorder(BorderFactory.createLineBorder(new Color(0x3a3a55)));
        return scroll;
    }

    private JPanel crearBarraEstado() {
        JPanel barra = new JPanel(new BorderLayout());
        barra.setBackground(HEADER);
        barra.setBorder(new EmptyBorder(8, 15, 8, 15));

        lblEstado = new JLabel("Nodos: " + nodos.size() + "  |  Aristas: " + aristas.size() + "  |  Origen: " + nodos.get(0).getNombre());
        lblEstado.setForeground(new Color(0xaaaacc));
        lblEstado.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        barra.add(lblEstado, BorderLayout.WEST);
        return barra;
    }

    // Ejecutar Bellman-Ford y poblar la tabla
    private void ejecutarBellmanFord() {
        bellmanFord = new BellmanFord();
        try {
            distancias = bellmanFord.calcular(nodos, aristas, origenActual);
            llenarTabla();
            lblEstado.setText("Nodos: " + nodos.size() + "  |  Aristas: " + aristas.size() +
                              "  |  Origen: " + nodos.get(origenActual).getNombre());
        } catch (IllegalStateException ex) {
            // Mostrar alerta si hay ciclo negativo
            JOptionPane.showMessageDialog(this,
                ex.getMessage(),
                "Ciclo Negativo Detectado",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void llenarTabla() {
        modeloTabla.setRowCount(0);
        for (int i = 0; i < nodos.size(); i++) {
            String dist = (distancias[i] == Double.MAX_VALUE) ? "∞ (inalcanzable)" : String.valueOf((int) distancias[i]);
            String ruta = construirTextoRuta(bellmanFord.reconstruirRuta(i));
            modeloTabla.addRow(new Object[]{nodos.get(i).getNombre(), dist, ruta});
        }
    }

    private String construirTextoRuta(List<Integer> ids) {
        if (ids.isEmpty()) return "Sin ruta";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < ids.size(); i++) {
            if (i > 0) sb.append(" → ");
            sb.append(nodos.get(ids.get(i)).getNombre());
        }
        return sb.toString();
    }

    private JButton crearBoton(String texto, Color base) {
        JButton btn = new JButton(texto);
        btn.setBackground(base);
        btn.setForeground(TEXTO);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 18, 8, 18));
        btn.setOpaque(true);
        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { btn.setBackground(base.brighter()); }
            @Override public void mouseExited (MouseEvent e) { btn.setBackground(base); }
        });
        return btn;
    }

    // ---- Panel que dibuja el grafo dirigido con flechas ----
    class PanelGrafoBellman extends JPanel {

        private List<Integer> rutaResaltada = new ArrayList<>();

        PanelGrafoBellman() {
            setBackground(FONDO);
            setPreferredSize(new Dimension(780, 520));
        }

        public void setRuta(List<Integer> ruta) {
            this.rutaResaltada = (ruta != null) ? ruta : new ArrayList<>();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            dibujarAristas(g2);
            dibujarNodos(g2);
        }

        private void dibujarAristas(Graphics2D g2) {
            int radio = 20;
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));

            for (Arista a : aristas) {
                int idU = a.getOrigen().getId();
                int idV = a.getDestino().getId();
                int x1  = pos[idU][0];
                int y1  = pos[idU][1];
                int x2  = pos[idV][0];
                int y2  = pos[idV][1];

                boolean enRuta = esAristaDeRuta(idU, idV);

                // Color según estado
                if (enRuta) {
                    g2.setColor(RUTA_COL);
                    g2.setStroke(new BasicStroke(3f));
                } else {
                    g2.setColor(ARISTA_COL);
                    g2.setStroke(new BasicStroke(1.5f));
                }

                dibujarFlecha(g2, x1, y1, x2, y2, radio);

                // Etiqueta del peso
                int mx = (x1 + x2) / 2;
                int my = (y1 + y2) / 2;
                String etiq = (int) a.getPeso() + " km";
                FontMetrics fm = g2.getFontMetrics();
                int tw = fm.stringWidth(etiq);
                g2.setColor(FONDO);
                g2.fillRect(mx - tw / 2 - 2, my - 11, tw + 4, 13);
                Color colorEtiq = enRuta ? RUTA_COL : new Color(0x9999bb);
                g2.setColor(colorEtiq);
                g2.drawString(etiq, mx - tw / 2, my);
            }
        }

        // Dibujar línea con flecha desde (x1,y1) hasta borde del nodo en (x2,y2)
        private void dibujarFlecha(Graphics2D g2, int x1, int y1, int x2, int y2, int radio) {
            double dx   = x2 - x1;
            double dy   = y2 - y1;
            double len  = Math.sqrt(dx * dx + dy * dy);
            if (len < 1) return;

            double nx = dx / len;
            double ny = dy / len;

            // Ajustar inicio y fin para que no se superpongan con el círculo del nodo
            int sx = (int) (x1 + nx * (radio + 2));
            int sy = (int) (y1 + ny * (radio + 2));
            int ex = (int) (x2 - nx * (radio + 2));
            int ey = (int) (y2 - ny * (radio + 2));

            g2.drawLine(sx, sy, ex, ey);

            // Punta de la flecha (triángulo)
            double angulo = Math.atan2(ey - sy, ex - sx);
            int    arLen  = 12;
            double arAng  = Math.PI / 6;
            int ax1 = (int) (ex - arLen * Math.cos(angulo - arAng));
            int ay1 = (int) (ey - arLen * Math.sin(angulo - arAng));
            int ax2 = (int) (ex - arLen * Math.cos(angulo + arAng));
            int ay2 = (int) (ey - arLen * Math.sin(angulo + arAng));
            g2.fillPolygon(new int[]{ex, ax1, ax2}, new int[]{ey, ay1, ay2}, 3);
        }

        private void dibujarNodos(Graphics2D g2) {
            int radio = 20;
            for (Nodo nodo : nodos) {
                int id = nodo.getId();
                int x  = pos[id][0];
                int y  = pos[id][1];

                boolean enRuta = rutaResaltada.contains(id);

                // Sombra
                g2.setColor(new Color(0, 0, 0, 90));
                g2.fillOval(x - radio + 2, y - radio + 2, radio * 2, radio * 2);

                // Nodo en la ruta = rojo, normal = azul
                g2.setColor(enRuta ? RUTA_COL : NODO_COL);
                g2.fillOval(x - radio, y - radio, radio * 2, radio * 2);

                g2.setColor(enRuta ? RUTA_COL.brighter() : NODO_BORDE);
                g2.setStroke(new BasicStroke(2f));
                g2.drawOval(x - radio, y - radio, radio * 2, radio * 2);

                // Abreviatura (3 letras)
                String abrev = nodo.getNombre().substring(0, Math.min(3, nodo.getNombre().length())).toUpperCase();
                g2.setColor(TEXTO);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 9));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(abrev, x - fm.stringWidth(abrev) / 2, y + fm.getAscent() / 2 - 2);

                // Nombre completo debajo
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 9));
                g2.setColor(new Color(0xccccee));
                fm = g2.getFontMetrics();
                String nombre = nodo.getNombre();
                g2.drawString(nombre, x - fm.stringWidth(nombre) / 2, y + radio + 12);
            }
        }

        // Verificar si la arista (u→v) hace parte de la ruta actual
        private boolean esAristaDeRuta(int u, int v) {
            for (int i = 0; i < rutaResaltada.size() - 1; i++) {
                if (rutaResaltada.get(i) == u && rutaResaltada.get(i + 1) == v) return true;
            }
            return false;
        }
    }
}
