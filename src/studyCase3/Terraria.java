package studyCase3;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import javax.swing.JPanel;
import motor_de_fisica.Colision;
import motor_de_fisica.Jugador;
import motor_de_fisica.Obstaculo;

public class Terraria extends JPanel {

    protected Jugador jugador = new Jugador(100, 100, 40);
    private Obstaculo piso = new Obstaculo(0, 480, 1000, 120);

    public boolean moviendoIzquierda = false;
    public boolean moviendoDerecha = false;
    private double velocidadCaminar = 10;

    private BufferedImage imgJugador;
    private BufferedImage imgFondo;
    private int frameWidth, frameHeight;
    private int frameActual = 0;
    private int contadorAnimacion = 0;
    private boolean mirandoDerecha = true;

    public Terraria() {
        jugador.alto = 70;
        setBackground(new Color(135, 206, 235));

        try {
            imgFondo = ImageIO.read(new File("src/images/terraria_background.png"));
            imgJugador = ImageIO.read(new File("src/images/guide.png"));
            frameWidth = imgJugador.getWidth() / 16;
            frameHeight = imgJugador.getHeight();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        g.setColor(new Color(110, 75, 40));
        g.fillRect((int) piso.x, (int) piso.y, (int) piso.ancho, (int) piso.alto);

        if (imgFondo != null) {
            g.drawImage(imgFondo, 0, 0, getWidth(), getHeight(), null);
        }

        if (imgJugador != null) {
            double cellWidth = imgJugador.getWidth() / 16.0;

            int sx1 = (int) (frameActual * cellWidth) + 2;
            int sy1 = 0;
            int sx2 = (int) ((frameActual + 1) * cellWidth) - 2;
            int sy2 = frameHeight;

            int dx1 = (int) jugador.x;
            int dy1 = (int) jugador.y;
            int dx2 = (int) (jugador.x + jugador.ancho);
            int dy2 = (int) (jugador.y + jugador.alto);

            if (mirandoDerecha) {
                g.drawImage(imgJugador, dx2, dy1, dx1, dy2, sx1, sy1, sx2, sy2, null);
            } else {
                g.drawImage(imgJugador, dx1, dy1, dx2, dy2, sx1, sy1, sx2, sy2, null);
            }
        } else {
            g.setColor(Color.RED);
            g.fillRect((int) jugador.x, (int) jugador.y, (int) jugador.ancho, (int) jugador.alto);
        }
    }

    public void update() {
        if (moviendoDerecha) {
            jugador.Vx = velocidadCaminar;
            mirandoDerecha = true;
        } else if (moviendoIzquierda) {
            jugador.Vx = -velocidadCaminar;
            mirandoDerecha = false;
        } else {
            jugador.Vx = 0;
        }
        jugador.actualizarFisica(0.5);

        if (Colision.estadoColision(jugador, piso) && jugador.Vy > 0) {
            jugador.Vy = 0;
            jugador.y = piso.getArriba() - jugador.alto;
        }

        if (jugador.x < 0) {
            jugador.x = 0;
        } else if (jugador.x + jugador.ancho > getWidth()) {
            jugador.x = getWidth() - jugador.ancho;
        }

        if (jugador.y < 0) {
            jugador.y = 0;
            jugador.Vy = 0;
        }

        if (jugador.Vy != 0) {
            frameActual = 1;
        } else if (moviendoDerecha || moviendoIzquierda) {
            contadorAnimacion++;
            if (contadorAnimacion >= 12) {
                contadorAnimacion = 0;
                frameActual++;
                if (frameActual < 2 || frameActual > 15) {
                    frameActual = 2;
                }
            }
        } else {
            frameActual = 0;
        }
    }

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