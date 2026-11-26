package studyCase;
import motor_de_fisica.Obstaculo;
public class Level {
	public Obstaculo[] floor;
	public Obstaculo[] spike;
	public Obstaculo[] block;
	
	public Level(int n) {
		switch(n) {
		case 1:
			cargarNivel1();
			break;
		default:
			cargarNivel1();
			break;
		}
	}
	
	public void cargarNivel1() {
		this.spike = new Obstaculo[] {
				new Obstaculo(800, 390, 2,2),
				new Obstaculo(1200,390,2,2),
				new Obstaculo(1240,390,2,2),
				new Obstaculo(2300,390,2,2),
				new Obstaculo(2340,390,2,2),
				new Obstaculo(2440,390,2,2),
				new Obstaculo(2480,390,2,2),
				new Obstaculo(2520,390,2,2),
				new Obstaculo(2560,390,2,2),
				new Obstaculo(3320,390,2,2),
				new Obstaculo(3360,390,2,2),
				new Obstaculo(4100,390,2,2),
				new Obstaculo(4140,390,2,2),
				new Obstaculo(4180,390,2,2),
		};
		this.block = new Obstaculo[]{
				new Obstaculo(2380,375,2,2),
				new Obstaculo(2580,375,2,2),
				new Obstaculo(2580,335,2,2),
				new Obstaculo(2780,375,2,2),
				new Obstaculo(2780,335,2,2),
				new Obstaculo(2780,295,2,2),
				new Obstaculo(3760,375,2,2),
				new Obstaculo(3800,375,2,2),
				new Obstaculo(3840,375,2,2),
				new Obstaculo(3880,375,2,2),
				new Obstaculo(3920,375,2,2),
				new Obstaculo(3960,375,2,2),
				new Obstaculo(4000,375,2,2),
				new Obstaculo(4040,375,2,2),
				new Obstaculo(4220,375,2,2),
				new Obstaculo(4260,375,2,2),
				new Obstaculo(4300,375,2,2),
				new Obstaculo(4340,375,2,2),
				new Obstaculo(4380,375,2,2),
				new Obstaculo(4420,375,2,2),
				new Obstaculo(4460,375,2,2),
				new Obstaculo(4500,375,2,2),
		};
		this.floor = new Obstaculo[] {
				new Obstaculo(0,410,1200,2),
				new Obstaculo(2380,365,42,5),
				new Obstaculo(2580,325,42,5),
				new Obstaculo(2780,285,2,2),
				new Obstaculo(3760,365,40*8,2),
				new Obstaculo(4220,365,40*8,2)
		};
	}

}
