import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.Color;
import javax.swing.JPanel;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

public class space_invaders {
    private int shipX = 176;
    private boolean leftPressed;
    private boolean rightPressed;
    private boolean spacePressed;
    private BufferedImage ship;
    private BufferedImage enemy;

    panel() throws IOException {
    ship = ImageIO.read(new File("Images/pixilart-drawing (1).png"));
    enemy = ImageIO.read(new File("Images/enemy.png"));
}

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(ship, shipX, 350, null);
        g.drawImage(enemy, enemyX, enemyY, null);

    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Space Invaders");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(400, 400);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
            JPanel panel = new JPanel();
            panel.setSize(380, 380);
            panel.setBackground(Color.BLACK);
            frame.add(panel);
            panel.setVisible(true);

        });
    }
}
