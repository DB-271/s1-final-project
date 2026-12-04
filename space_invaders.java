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
import javax.swing.AbstractAction;
import javax.swing.KeyStroke;
import javax.swing.Timer;
import java.awt.event.ActionEvent;

public class space_invaders extends JPanel {
    private int shipX = 176;
    private int shipY = 280;
    private int bulletX = shipX;
    private int bulletY = 337;
    private int enemyX = 10;
    private int enemyY = 10;
    private boolean leftPressed;
    private boolean rightPressed;
    private boolean spacePressed;
    private BufferedImage ship;
    private BufferedImage enemy;
    private BufferedImage bullet;
    private boolean bulletActive = false;

    public space_invaders() throws IOException {
        ship = ImageIO.read(new File("Images/ship3.png"));
        enemy = ImageIO.read(new File("Images/enemy.png"));
        bullet = ImageIO.read(new File("Images/bullet.png"));

        getInputMap(WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke("SPACE"), "shoot");
        getActionMap().put("shoot", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                if (!bulletActive) {
                    bulletX = shipX;
                    bulletY = shipY+16;
                    bulletActive = true;

                    Timer bulletTimer = new Timer(30, event -> {
                        bulletY -= 10;
                        if (bulletY < 0) {
                            bulletActive = false;
                            ((Timer) event.getSource()).stop();
                        }
                        repaint();
                    });
                    bulletTimer.start();
                }
            }
        });

        getInputMap(WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke("LEFT"), "left");
        getActionMap().put("left", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                shipX = Math.max(0, shipX - 10);
                repaint();
            }
        });

        getInputMap(WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke("RIGHT"), "right");
        getActionMap().put("right", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                shipX += 10;
                repaint();
            }
        });

        Timer timer = new Timer(300, e -> {
            enemyX += 5;
            if (enemyX + enemy.getWidth() >= getWidth() || enemyX <= 0) {
                enemyX = 0;
                enemyY += 30;
            }
            repaint();
        });
        timer.start();
    }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (bulletActive) {
            g.drawImage(bullet, bulletX, bulletY, null);
        }
        g.drawImage(ship, shipX-43, shipY, null);
        g.drawImage(enemy, enemyX, enemyY, null);

    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Space Invaders");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(400, 400);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
            try {
                space_invaders game = new space_invaders();
                game.setSize(380, 380);
                game.setBackground(Color.BLACK);
                frame.add(game);
                game.setVisible(true);
            } catch (IOException e) {
                e.printStackTrace();
            }

        });
    }
}
