package org.example;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;

public class MenuPanel extends JPanel {
    private CardLayout cardLayout = new CardLayout();
    private JPanel mainContainer;
    private ActionListener onStartGame;

    public MenuPanel(JPanel mainContainer, ActionListener onStartGame) {
        this.mainContainer = mainContainer;
        this.onStartGame = onStartGame;
        setLayout(cardLayout);

        createMainMenu();
        createInstructionsMenu();
    }

    private void createMainMenu() {
        JPanel menu = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(0, 0, Color.BLACK, 0, getHeight(), Color.DARK_GRAY);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };

        menu.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.insets = new Insets(15, 0, 15, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("STREET FIGHTER: RGB BATTLE", SwingConstants.CENTER);
        title.setFont(new Font("Impact", Font.BOLD, 65));
        title.setForeground(Color.YELLOW);
        gbc.gridy = 0;
        menu.add(title, gbc);

        JButton btnStart = new JButton("START GAME");
        btnStart.setFont(new Font("Impact", Font.PLAIN, 28));
        btnStart.setPreferredSize(new Dimension(250, 55));
        btnStart.addActionListener(onStartGame);
        gbc.gridy = 1;
        menu.add(btnStart, gbc);

        JButton btnInstructions = new JButton("INSTRUCTIONS");
        btnInstructions.setFont(new Font("Impact", Font.PLAIN, 28));
        btnInstructions.setPreferredSize(new Dimension(250, 55));
        btnInstructions.addActionListener(e -> cardLayout.show(this, "instructions"));
        gbc.gridy = 2;
        menu.add(btnInstructions, gbc);

        add(menu, "main");
    }

    private void createInstructionsMenu() {
        JPanel instructions = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(Color.BLACK);
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };

        instructions.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.insets = new Insets(15, 0, 15, 0);
        gbc.fill = GridBagConstraints.CENTER;

        JLabel title = new JLabel("HOW TO PLAY", SwingConstants.CENTER);
        title.setFont(new Font("Impact", Font.BOLD, 55));
        title.setForeground(Color.CYAN);
        gbc.gridy = 0;
        instructions.add(title, gbc);

        JTextArea txt = new JTextArea();
        txt.setText(
                "PLAYER 1 (RED):\n" +
                        "A / D - Move Left / Right\n" +
                        "W - Jump\n" +
                        "R - Punch\n" +
                        "T - Kick\n\n" +
                        "PLAYER 2 (BLUE):\n" +
                        "Arrow Keys - Move & Jump\n" +
                        "O - Punch\n" +
                        "P - Kick\n\n" +
                        "Goal: Reduce your opponent's HP to 0 to win the battle!"
        );
        txt.setFont(new Font("Consolas", Font.BOLD, 22));
        txt.setForeground(Color.WHITE);
        txt.setBackground(Color.BLACK);
        txt.setEditable(false);
        gbc.gridy = 1;
        instructions.add(txt, gbc);

        JButton btnBack = new JButton("BACK");
        btnBack.setFont(new Font("Impact", Font.PLAIN, 26));
        btnBack.setPreferredSize(new Dimension(200, 50));
        btnBack.addActionListener(e -> cardLayout.show(this, "main"));
        gbc.gridy = 2;
        instructions.add(btnBack, gbc);

        add(instructions, "instructions");
    }
}