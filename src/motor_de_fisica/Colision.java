package motor_de_fisica;

public class Colision{
	public static boolean estadoColision(Objeto a, Objeto b) {
		boolean superPoneX = a.getDerecha() >= b.getIzquierda() && a.getIzquierda() <= b.getDerecha();
		boolean superPoneY = a.getArriba() <= b.getAbajo() && a.getAbajo() >= b.getArriba(); 
		//Verifico si hay espacios entre hitboxes, si no hay dara true
		return superPoneX && superPoneY;
	}
	public static boolean estadoColisionLat(Objeto a, Objeto b) {
		if(!(estadoColision(a,b))) {
			return false;
		}
		return a.getAbajo() > b.getArriba()+10;
	}
}
