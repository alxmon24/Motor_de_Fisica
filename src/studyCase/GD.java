package studyCase;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import javax.swing.JPanel;
import motor_de_fisica.*;


public class GD extends JPanel{

	// Imagenes del videojuego
	private BufferedImage imgFondo,imgCubo,imgPiso, imgPincho, imgBlock;

	// Jugador (cubo)
	protected Jugador cube = new Jugador(250,350,80);

	// Angulo de rotacion del cubo
	private double theta=0;

	// Nivel y sus obstaculos
	private Level level1 = new Level(1);
	private Obstaculo[] pincho = level1.spike;
	private Obstaculo[] piso = level1.floor;
	private Obstaculo[] block = level1.block;

	// Controla si el juego sigue corriendo
	public boolean animando = true;

	// Musica del videojuego
	public Musica musica;

	// Forma actual del jugador
	private Formas forma = Formas.CUBO;

	// Posicion y velocidad del fondo
	private int fondoX = 0;
	private int velocidadFondo = 6;

	// Indica si el cubo esta sobre el piso
	public boolean inFloor = true;

	public GD() {
		// Cargar imagenes
		try {
			System.out.println("Cargando Imagenes");
			imgFondo = ImageIO.read(new File("src/images/background.png"));
			imgCubo = ImageIO.read(new File("src/images/cubo.png"));
			imgPiso = ImageIO.read(new File("src/images/difuminado.png"));
			imgPincho = ImageIO.read(new File("src/images/pincho.png"));
		}
		catch(Exception e) {
			System.out.println("Error al cargar imagenes");
			e.printStackTrace();
		}

	}

	// Dibujar el videojuego
	@Override
	public void paint(Graphics g) {
		super.paint(g);
		if(imgCubo != null && imgFondo != null) {

			// Fondo: se dibuja dos veces para que el desplazamiento no deje huecos
			g.drawImage(imgFondo, fondoX,0,1200,650,null);
			g.drawImage(imgFondo, fondoX + 1200,0,1200,650,null);

			//g.drawImage(imgCubo, (int)cube.x,(int)cube.y,80,80,null);

			// Cubo: se rota sobre su centro usando una copia de Graphics
			Graphics2D g2D = (Graphics2D) g.create();
			g2D.rotate(Math.toRadians(theta), cube.x+40,cube.y+40);
			g2D.drawImage(imgCubo, (int)cube.x,(int)cube.y,80,80,null);
			g2D.dispose();

			// Pinchos (la idea es saltarse los que estan fuera de la pantalla)
			for(Objeto p : pincho) {
				if(p.x < -50 && p.x >1250) continue;
				g.drawImage(imgPincho, (int)p.x-15, (int)p.y-20, 40,40,null );
			}

			// Bloques: cuadro negro con borde blanco (tambien se saltan los que estan fuera)
			for(Objeto p : block) {
				if(p.x < -50 && p.x >1250) continue;
				g.setColor(Color.BLACK);
				g.fillRect((int)p.x, (int)p.y-5, 40, 40);
				g.setColor(Color.WHITE);
				g.drawRect((int)p.x, (int)p.y-5, 40, 40);
			}

			// Piso
			if(forma == Formas.CUBO || forma == Formas.ROBOT) {
				g.setColor(Color.WHITE);
				g.fillRect(0, 410, 1200, 1);
				g.drawImage(imgPiso, 0,410,1200,240,null);
			}
		}
		else {
			// Si no cargaron las imagenes, pintar la pantalla de amarillo
			g.setColor(Color.YELLOW);
			g.fillRect(0, 0, 1020, 1020);
		}
	}

	//Efecto de desplazamiento
	public void desplazarMundo() {

		// Mover el fondo y reiniciarlo al completar una vuelta
		fondoX -= velocidadFondo;
		if(fondoX <= -1200) {
			fondoX = 0;
		}

		// Mover los obstaculos hacia el jugador
		for(Objeto p : pincho) {
			p.x -= velocidadFondo;
		}
		for(Objeto p : block) {
			p.x -= velocidadFondo;
		}

		// Mover los pisos (el primero se queda fijo)
		for(int i = 1; i<piso.length ; i++) {
			piso[i].x -= velocidadFondo;
		}
	}

	//Aqui va la fisica del juego
	public void update() {

		// Aplicar la fisica (gravedad y movimiento)
		cube.actualizarFisica(0.50);

		// Colision con el piso
		for(Objeto p : piso) {
			if(Colision.estadoColision(cube, p) && cube.Vy >= 0) {
				// Aterrizar sobre el piso y alinear el cubo a 90 grados
				cube.Vy = 0;
				cube.y = p.getArriba() - 60;
				theta = Math.round(theta/90)*90;
				inFloor = true;
				break;
			}
			else {
				// En el aire el cubo gira y ya no esta sobre el piso
				inFloor = false;
				theta += 1.25;
				inFloor = false;
			}
		}

		// Colision con los pinchos: el jugador pierde
		for(Objeto p: pincho) {
			if(Colision.estadoColision(cube, p)) {
				animando = false;

				//Detener la musica cuando el jugador pierde
				if (musica != null) {
					musica.detener();
				}
			}
		}

		// Colision lateral con los bloques: el jugador pierde
		for(Objeto p : block) {
			if(Colision.estadoColisionLat(cube, p)) {
				animando = false;
				musica.detener();
			}
		}

	}

	// Iniciar la animacion
	public void startAnimation() {
		Thread animation = new Thread() {
			public void run() {
				while(animando) {
					update();
					desplazarMundo();
					repaint();
					try {Thread.sleep(16);}catch(Exception e) {}
				}
			}
		};
		animation.start();
	}

	// Reiniciar la partida
	public void reiniciar() {

		// Regresar el cubo y el fondo a su posicion inicial
		cube.y = 350;
		fondoX = 0;
		animando = true;

		// Crear el nivel de nuevo
		Level level1 = new Level(1);
		pincho = level1.spike;
		piso = level1.floor;
		block = level1.block;

		//Reiniciar la musica cuando comienza otra partida
		if (musica != null) {
			musica.reproducir();
		}

		startAnimation();
	}
}