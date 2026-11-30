package studyCase4;
import java.awt.Container;
import javax.swing.JFrame;

public class Window extends JFrame {
    private Game game = new Game();
    public Window() {
        super("Bowmasters");

        setSize(1200, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        Container c = getContentPane();
        c.add(game);

        setVisible(true);

        game.startAnimation();
    }

    public static void main(String[] args) {
        new Window();
    }
}

