package org.example;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class StartGameListener implements ActionListener {
    private JPanel container;
    private CardLayout layout;
    private FighterBackgroundPanel game;

    public StartGameListener(JPanel container, CardLayout layout, FighterBackgroundPanel game) {
        this.container = container;
        this.layout = layout;
        this.game = game;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        layout.show(container, "game");
        game.requestFocusInWindow();
    }
}