package studyCase4;

import motor_de_fisica.ObjetoTiroParabolico;

public class Projectile extends ObjetoTiroParabolico {

    public boolean active = false;

    public Projectile(double x, double y) {
        super(x, y, 20);
    }

    // Lanza la flecha con una velocidad inicial
    public void launch(double velocityX, double velocityY) {
        Vx = velocityX;
        Vy = velocityY;
        active = true;
    }

    // Actualiza el movimiento de la flecha
    @Override
    public void actualizarFisica(double dt) {
        if (active) {
            aceleracion(0, 3);
            super.actualizarFisica(dt);
        }
    }

    // Detiene la flecha
    public void stop() {
        Vx = 0;
        Vy = 0;
        active = false;
    }
}
