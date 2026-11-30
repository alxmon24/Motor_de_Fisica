package studyCase4;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import javax.imageio.ImageIO;
import javax.swing.JPanel;
import motor_de_fisica.Colision;

public class BowGame extends JPanel {

    // Imagenes del videojuego
    private BufferedImage background;
    private BufferedImage playerImage;
    private BufferedImage enemyImage;
    private BufferedImage arrowImage;

    // Personajes
    private Personaje player = new Personaje(100, 350, 80, 120);
    private Personaje enemy = new Personaje(950, 350, 80, 120);

    // Proyectil
    private Projectile arrow = new Projectile(210, 390);

    // Posicion inicial del mouse
    private int startX;
    private int startY;

    public BowGame() {

        // Cargar imagenes
        try {
            background = ImageIO.read(new File("src/images/bowmasters/fondo.png"));
            playerImage = ImageIO.read(new File("src/images/bowmasters/personaje1.png"));
            enemyImage = ImageIO.read(new File("src/images/bowmasters/personaje2.png"));
            arrowImage = ImageIO.read(new File("src/images/bowmasters/flecha.png"));

        } catch (Exception e) {
            System.out.println("Error al cargar imagenes");
            e.printStackTrace();
        }

        // Controlar el lanzamiento con el mouse
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                startX = e.getX();
                startY = e.getY();
            }
            @Override
            public void mouseReleased(MouseEvent e) {
                if (arrow.active == false && enemy.isAlive()) {
                    // Calcular la fuerza del lanzamiento
                    double velocityX = (startX - e.getX()) / 5.0;
                    double velocityY = (startY - e.getY()) / 5.0;

                    // Limitar las velocidades
                    if (velocityX < 5) {
                        velocityX = 5;
                    }

                    if (velocityX > 45) {
                        velocityX = 45;
                    }

                    if (velocityY > -8) {
                        velocityY = -8;
                    }

                    if (velocityY < -40) {
                        velocityY = -40;
                    }

                    // Colocar la flecha junto al jugador
                    arrow.x = 210;
                    arrow.y = 390;

                    // Lanzar la flecha
                    arrow.launch(velocityX, velocityY);
                }
            }
        });
    }

    @Override
    public void paint(Graphics g) {
        super.paint(g);

        // Fondo
        if (background != null) {
            g.drawImage(background, 0, 0, 1200, 650, null);
        }

        // Jugador
        if (playerImage != null) {
            g.drawImage(playerImage,
                (int)player.x, (int)player.y,
                80, 120, null);
        }

        // Enemigo
        if (enemyImage != null && enemy.isAlive()) {
            g.drawImage(enemyImage,
                (int)enemy.x, (int)enemy.y,
                80, 120, null);
        }

        // Flecha
        if (arrowImage != null && arrow.active) {
            g.drawImage(arrowImage,
                (int)arrow.x, (int)arrow.y,
                60, 20, null);
        }

        // Mostrar la vida
        g.setColor(Color.BLACK);
        g.drawString("Player: " + player.life, 100, 320);
        g.drawString("Enemy: " + enemy.life, 950, 320);

        // Mostrar cuando gana el jugador
        if (enemy.isAlive() == false) {
            g.drawString("YOU WIN!", 550, 200);
        }
    }

    // Actualizar la fisica del videojuego
    public void update() {

        if (arrow.active) {
            // Aplicar movimiento parabolico
            arrow.actualizarFisica(0.5);
            // Detectar colision con el enemigo
            if (Colision.estadoColision(arrow, enemy)) {
                enemy.getHurt(25);
                arrow.stop();
            }
            // Detectar si la flecha toca el suelo
            if (arrow.y >= 470) {
                arrow.stop();
            }
            // Detectar si sale de la pantalla
            if (arrow.x > 1200 || arrow.x < 0) {
                arrow.stop();
            }
        }
    }

    // Iniciar la animacion
    public void startAnimation() {
        Thread animation = new Thread() {
            public void run() {
                while (true) {
                    update();
                    repaint();

                    try {
                        Thread.sleep(16);
                    } catch (Exception e) {
                    }
                }
            }
        };

        animation.start();
    }
}
