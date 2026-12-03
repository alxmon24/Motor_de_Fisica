package studyCase3;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import motor_de_fisica.Colision;
import motor_de_fisica.Jugador;
import motor_de_fisica.Obstaculo;

public class Terraria extends JPanel {

    // Tipos de bloques del mundo
    private static final int AIRE = 0;
    private static final int PASTO = 1;
    private static final int TIERRA = 2;
    private static final int MADERA = 3;

    // Tamano del mundo y velocidad del jugador
    private static final int TAM_BLOQUE = 40;
    private static final int COLUMNAS = 25;
    private static final int FILAS = 15;
    private static final double VELOCIDAD_CAMINAR = 10;

    // Jugador
    protected Jugador jugador = new Jugador(100, 100, 36);

    // Mapa de bloques solidos y mapa de paredes de fondo
    private int[][] mapa = new int[FILAS][COLUMNAS];
    private int[][] mapaParedes = new int[FILAS][COLUMNAS];

    // Controles del jugador
    public boolean moviendoIzquierda = false;
    public boolean moviendoDerecha = false;

    // Imagenes del videojuego
    private BufferedImage imgFondo, imgJugador, imgPasto, imgTierra, imgMadera, imgPared;

    // Variables de la animacion del jugador
    private double cellWidth;
    private int frameHeight;
    private int frameActual = 0;
    private int contadorAnimacion = 0;
    private boolean mirandoDerecha = true;

    public Terraria() {
        // Ajustar el alto del jugador y el color del cielo
        jugador.alto = 76;
        setBackground(new Color(135, 206, 235));

        // Preparar el videojuego
        inicializarMapa();
        cargarImagenes();
        configurarRaton();
    }

    // Crear el suelo del mundo
    private void inicializarMapa() {
        for (int c = 0; c < COLUMNAS; c++) {
            mapa[12][c] = PASTO;
            mapa[13][c] = TIERRA;
            mapa[14][c] = TIERRA;
        }
    }

    // Cargar imagenes
    private void cargarImagenes() {
        try {
            imgFondo = ImageIO.read(new File("src/images/terraria_background.png"));
            imgJugador = ImageIO.read(new File("src/images/guide.png"));
            imgPasto = ImageIO.read(new File("src/images/grass.png"));
            imgTierra = ImageIO.read(new File("src/images/dirt.png"));
            imgMadera = ImageIO.read(new File("src/images/wood.png"));
            imgPared = ImageIO.read(new File("src/images/wall.png"));

            // El sprite del jugador tiene 16 cuadros en una fila
            cellWidth = imgJugador.getWidth() / 16.0;
            frameHeight = imgJugador.getHeight();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Controlar los bloques con el mouse
    private void configurarRaton() {
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {

                // Convertir los pixeles del clic a fila y columna
                int col = e.getX() / TAM_BLOQUE;
                int fila = e.getY() / TAM_BLOQUE;

                // Ignorar clics fuera del mapa
                if (fila < 0 || fila >= FILAS || col < 0 || col >= COLUMNAS) {
                    return;
                }

                if ((SwingUtilities.isRightMouseButton(e) && e.isShiftDown()) || SwingUtilities.isMiddleMouseButton(e)) {
                    // Colocar pared de fondo
                    mapaParedes[fila][col] = 1;
                } else if (SwingUtilities.isLeftMouseButton(e)) {
                    // Destruir bloque y pared
                    mapa[fila][col] = AIRE;
                    mapaParedes[fila][col] = 0;
                } else if (SwingUtilities.isRightMouseButton(e) && mapa[fila][col] == AIRE) {
                    // Colocar madera si no choca con el jugador
                    Obstaculo nuevo = new Obstaculo(col * TAM_BLOQUE, fila * TAM_BLOQUE, TAM_BLOQUE, TAM_BLOQUE);
                    if (!Colision.estadoColision(jugador, nuevo)) {
                        mapa[fila][col] = MADERA;
                    }
                }
            }
        });
    }

    // Dibujar el videojuego
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // Fondo
        if (imgFondo != null) {
            g.drawImage(imgFondo, 0, 0, getWidth(), getHeight(), null);
        }

        dibujarMapa(g);
        dibujarJugador(g);
    }

    // Dibujar los bloques y las paredes
    private void dibujarMapa(Graphics g) {
        int mitad = TAM_BLOQUE / 2;

        for (int f = 0; f < FILAS; f++) {
            for (int c = 0; c < COLUMNAS; c++) {

                // Convertir fila y columna a pixeles
                int x = c * TAM_BLOQUE;
                int y = f * TAM_BLOQUE;

                // Pared de fondo
                if (mapaParedes[f][c] == 1 && imgPared != null) {
                    g.drawImage(imgPared, x, y, TAM_BLOQUE, TAM_BLOQUE, null);
                }

                // Bloque segun su tipo
                int tipo = mapa[f][c];
                if (tipo == PASTO && imgPasto != null) {
                    g.drawImage(imgPasto, x, y, TAM_BLOQUE, TAM_BLOQUE, null);
                } else if (tipo == TIERRA && imgTierra != null) {
                    // La tierra se dibuja en 4 partes pequenas
                    g.drawImage(imgTierra, x, y, mitad, mitad, null);
                    g.drawImage(imgTierra, x + mitad, y, mitad, mitad, null);
                    g.drawImage(imgTierra, x, y + mitad, mitad, mitad, null);
                    g.drawImage(imgTierra, x + mitad, y + mitad, mitad, mitad, null);
                } else if (tipo == MADERA && imgMadera != null) {
                    g.drawImage(imgMadera, x, y, TAM_BLOQUE, TAM_BLOQUE, null);
                }
            }
        }
    }

    // Dibujar el jugador
    private void dibujarJugador(Graphics g) {

        // Si no hay imagen, dibujar un rectangulo
        if (imgJugador == null) {
            g.setColor(Color.RED);
            g.fillRect((int) jugador.x, (int) jugador.y, (int) jugador.ancho, (int) jugador.alto);
            return;
        }

        // Recortar el cuadro actual del sprite
        int sx1 = (int) (frameActual * cellWidth) + 2;
        int sx2 = (int) ((frameActual + 1) * cellWidth) - 2;

        // Ajustes para que la imagen se vea bien sobre el jugador
        int ajustePies = 8;
        int margenAncho = 4;
        int dx1 = (int) jugador.x - margenAncho;
        int dy1 = (int) jugador.y + ajustePies;
        int dx2 = (int) (jugador.x + jugador.ancho) + margenAncho;
        int dy2 = (int) (jugador.y + jugador.alto) + ajustePies;

        // Voltear la imagen segun hacia donde mira
        if (mirandoDerecha) {
            g.drawImage(imgJugador, dx2, dy1, dx1, dy2, sx1, 0, sx2, frameHeight, null);
        } else {
            g.drawImage(imgJugador, dx1, dy1, dx2, dy2, sx1, 0, sx2, frameHeight, null);
        }
    }

    // Actualizar la fisica del videojuego
    public void update() {

        // Mover el jugador segun las teclas
        if (moviendoDerecha) {
            jugador.Vx = VELOCIDAD_CAMINAR;
            mirandoDerecha = true;
        } else if (moviendoIzquierda) {
            jugador.Vx = -VELOCIDAD_CAMINAR;
            mirandoDerecha = false;
        } else {
            jugador.Vx = 0;
        }

        // Aplicar la fisica (gravedad y movimiento)
        double prevY = jugador.y;
        jugador.actualizarFisica(0.5);
        double nuevaY = jugador.y;

        // Revisar colisiones en X con la Y anterior
        jugador.y = prevY;
        resolverColisionesX();

        // Revisar colisiones en Y con la Y nueva
        jugador.y = nuevaY;
        resolverColisionesY();

        aplicarLimitesVentana();
        actualizarAnimacion();
    }

    // Detectar colisiones laterales con los bloques
    private void resolverColisionesX() {
        for (int f = 0; f < FILAS; f++) {
            for (int c = 0; c < COLUMNAS; c++) {

                // Todo lo que no es aire es solido
                if (mapa[f][c] != AIRE) {
                    Obstaculo bloque = new Obstaculo(c * TAM_BLOQUE, f * TAM_BLOQUE, TAM_BLOQUE, TAM_BLOQUE);

                    // Revisar que el jugador este a la altura del bloque
                    boolean chocaVertical = jugador.y + jugador.alto > bloque.y + 1 && jugador.y < bloque.y + bloque.alto - 1;

                    if (chocaVertical && Colision.estadoColision(jugador, bloque)) {
                        if (jugador.Vx > 0) {
                            // Choca yendo a la derecha
                            jugador.x = bloque.x - jugador.ancho;
                        } else if (jugador.Vx < 0) {
                            // Choca yendo a la izquierda
                            jugador.x = bloque.x + bloque.ancho;
                        }
                        jugador.Vx = 0;
                    }
                }
            }
        }
    }

    // Detectar colisiones con el piso y el techo
    private void resolverColisionesY() {
        for (int f = 0; f < FILAS; f++) {
            for (int c = 0; c < COLUMNAS; c++) {

                if (mapa[f][c] != AIRE) {
                    Obstaculo bloque = new Obstaculo(c * TAM_BLOQUE, f * TAM_BLOQUE, TAM_BLOQUE, TAM_BLOQUE);

                    // Revisar que el jugador este sobre o debajo del bloque
                    boolean chocaHorizontal = jugador.x + jugador.ancho > bloque.x + 1 && jugador.x < bloque.x + bloque.ancho - 1;

                    if (chocaHorizontal && Colision.estadoColision(jugador, bloque)) {
                        if (jugador.Vy > 0) {
                            // Cae sobre el bloque
                            jugador.y = bloque.y - jugador.alto;
                            jugador.Vy = 0;
                        } else if (jugador.Vy < 0) {
                            // Se golpea la cabeza
                            jugador.y = bloque.y + bloque.alto;
                            jugador.Vy = 0;
                        }
                    }
                }
            }
        }
    }

    // Evitar que el jugador salga de la ventana
    private void aplicarLimitesVentana() {
        if (jugador.x < 0) {
            jugador.x = 0;
        } else if (jugador.x + jugador.ancho > getWidth()) {
            jugador.x = getWidth() - jugador.ancho;
        }

        if (jugador.y < 0) {
            jugador.y = 0;
            jugador.Vy = 0;
        }
    }

    // Cambiar el cuadro de la animacion del jugador
    private void actualizarAnimacion() {
        if (jugador.Vy != 0) {
            // En el aire
            frameActual = 1;
        } else if (moviendoDerecha || moviendoIzquierda) {
            // Caminando: cambia de cuadro cada 12 fotogramas
            contadorAnimacion++;
            if (contadorAnimacion >= 12) {
                contadorAnimacion = 0;
                frameActual++;
                if (frameActual < 2 || frameActual > 15) {
                    frameActual = 2;
                }
            }
        } else {
            // Quieto
            frameActual = 0;
        }
    }

    // Iniciar la animacion
    public void startAnimation() {
        Thread animation = new Thread() {
            @Override
            public void run() {
                while (true) {
                    update();
                    repaint();
                    try {
                        Thread.sleep(16);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        };
        animation.start();
    }
}