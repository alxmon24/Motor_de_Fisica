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
    private Personaje player = new Personaje(100, 360, 110, 150);
    private Personaje enemy = new Personaje(950, 360, 110, 150);

    // Proyectil
    private Projectile arrow = new Projectile(170, 405);

    // Posicion inicial del mouse
    private int startX;
    private int startY;

    public BowGame() {

        // Cargar imagenes
        background = loadImage("fondo.png");
        playerImage = loadImage("personaje1.png");
        enemyImage = loadImage("personaje2.png");
        arrowImage = loadImage("flecha.png");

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

                    // Colocar la flecha cerca del jugador
                    arrow.x = player.x + 70;
                    arrow.y = player.y + 45;

                    // Lanzar la flecha
                    arrow.launch(velocityX, velocityY);
                }
            }
        });
    }

    // Cargar imagenes
    public BufferedImage loadImage(String name) {

        String path = "src/images/bowmasters/" + name;

        try {
            File file = new File(path);

            if (file.exists()) {
                BufferedImage image = ImageIO.read(file);

                if (image != null) {
                    System.out.println("Imagen cargada: " + name);
                    return image;
                }

                System.out.println("Formato no reconocido: " + name);

            } else {
                System.out.println("No se encontro: " + path);
            }

        } catch (Exception e) {
            System.out.println("Error con imagen: " + name);
            e.printStackTrace();
        }

        return null;
    }

    // Dibujar el videojuego
    @Override
    public void paint(Graphics g) {
        super.paint(g);

        // Fondo
        if (background != null) {
            g.drawImage(background, 0, 0, 1200, 650, null);
        } else {
            g.setColor(Color.CYAN);
            g.fillRect(0, 0, 1200, 650);
        }

        // Jugador
        if (playerImage != null) {
            g.drawImage(playerImage,
                (int)player.x, (int)player.y,
                110, 150, null);
        } else {
            g.setColor(Color.RED);
            g.fillRect((int)player.x, (int)player.y, 110, 150);
        }

        // Enemigo
        if (enemy.isAlive()) {

            if (enemyImage != null) {
                g.drawImage(enemyImage,
                    (int)enemy.x, (int)enemy.y,
                    110, 150, null);
            } else {
                g.setColor(Color.BLUE);
                g.fillRect((int)enemy.x, (int)enemy.y, 110, 150);
            }
        }

        // Flecha
        if (arrow.active) {

            if (arrowImage != null) {
                g.drawImage(arrowImage,
                    (int)arrow.x, (int)arrow.y,
                    60, 20, null);
            } else {
                g.setColor(Color.BLACK);
                g.fillRect((int)arrow.x, (int)arrow.y, 60, 10);
            }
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
            if (arrow.y >= 490) {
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
