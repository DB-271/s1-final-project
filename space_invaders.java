import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.AbstractAction;
import javax.swing.KeyStroke;
import javax.swing.Timer;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Random;

public class space_invaders extends JPanel {
    private int shipX = 176;
    private int shipY = 280;
    private int bulletX = shipX;
    private int bulletY = 337;
    private final ArrayList<Alien> aliens = new ArrayList<>();
    private int alienDirection = 5;
    private BufferedImage ship;
    private BufferedImage enemy;
    private BufferedImage bullet;
    private boolean bulletActive = false;
    private boolean enemyBulletActive = false;
    private int enemyBulletX;
    private int enemyBulletY;
    private final Random random = new Random();

    public space_invaders() throws IOException {
        ship = ImageIO.read(new File("Images/ship3.png"));
        enemy = ImageIO.read(new File("Images/enemy.png"));
        bullet = ImageIO.read(new File("Images/bullet.png"));
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 4; column++) {
                int x = 20 + column * (enemy.getWidth() + 10);
                int y = 20 + row * (enemy.getHeight() + 10);
                aliens.add(new Alien(x, y));
            }
        }

        getInputMap(WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke("SPACE"), "shoot");
        getActionMap().put("shoot", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                if (!bulletActive) {
                    bulletX = shipX;
                    bulletY = shipY + 16;
                    bulletActive = true;

                    Timer bulletTimer = new Timer(30, event -> {
                        bulletY -= 10;

                        Rectangle bulletBounds = new Rectangle(
                                bulletX, bulletY, bullet.getWidth(), bullet.getHeight());
                        Iterator<Alien> iterator = aliens.iterator();
                        while (iterator.hasNext()) {
                            Alien alien = iterator.next();
                            Rectangle alienBounds = new Rectangle(
                                    alien.x, alien.y, enemy.getWidth(), enemy.getHeight());
                            if (bulletBounds.intersects(alienBounds)) {
                                iterator.remove();
                                bulletActive = false;
                                ((Timer) event.getSource()).stop();
                                repaint();
                                return;
                            }
                        }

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

        Timer timer = new Timer(100, e -> {
            boolean hitEdge = false;
            for (Alien alien : aliens) {
                int nextX = alien.x + alienDirection;
                if (nextX < 0 || nextX + enemy.getWidth() >= getWidth()) {
                    hitEdge = true;
                    break;
                }
            }

            if (hitEdge) {
                alienDirection = -alienDirection;
                for (Alien alien : aliens) {
                    alien.y += 30;
                }
            }

            for (Alien alien : aliens) {
                alien.x += alienDirection;
            }

            if (!enemyBulletActive && !aliens.isEmpty() && random.nextInt(5) == 0) {
                Alien shooter = aliens.get(random.nextInt(aliens.size()));
                enemyBulletX = shooter.x + enemy.getWidth() / 2;
                enemyBulletY = shooter.y + enemy.getHeight();
                enemyBulletActive = true;

                Timer enemyBulletTimer = new Timer(30, enemyEvent -> {
                    enemyBulletY += 10;

                    Rectangle enemyBulletBounds = new Rectangle(
                            enemyBulletX, enemyBulletY,
                            bullet.getWidth(), bullet.getHeight());
                    Rectangle shipBounds = new Rectangle(
                            shipX - 43, shipY, ship.getWidth(), ship.getHeight());

                    if (enemyBulletBounds.intersects(shipBounds)) {
                        enemyBulletActive = false;
                        ((Timer) enemyEvent.getSource()).stop();
                    } else if (enemyBulletY > getHeight()) {
                        enemyBulletActive = false;
                        ((Timer) enemyEvent.getSource()).stop();
                    }
                    repaint();
                });
                enemyBulletTimer.start();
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
        if (enemyBulletActive) {
            g.drawImage(bullet, enemyBulletX, enemyBulletY, null);
        }
        g.drawImage(ship, shipX - 43, shipY, null);
        for (Alien alien : aliens) {
            g.drawImage(enemy, alien.x, alien.y, null);
        }
    }

    private static class Alien {
        private int x;
        private int y;

        private Alien(int x, int y) {
            this.x = x;
            this.y = y;
        }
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
