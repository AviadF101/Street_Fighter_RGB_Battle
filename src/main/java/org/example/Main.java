package org.example;

import javax.swing.*;
import java.awt.*;

public class Main {
    public static void main(String[] args) {
        SoundManager.playBackgroundMusic("/sounds/bg_music.wav");

        JFrame frame = new JFrame("Street Fighter RGB Battle");

        CardLayout masterLayout = new CardLayout();
        JPanel mainContainer = new JPanel(masterLayout);

        FighterBackgroundPanel gamePanel = new FighterBackgroundPanel(mainContainer, masterLayout);

        StartGameListener startListener = new StartGameListener(mainContainer, masterLayout, gamePanel);

        MenuPanel menuPanel = new MenuPanel(mainContainer, startListener);

        mainContainer.add(menuPanel, "menu");
        mainContainer.add(gamePanel, "game");

        frame.add(mainContainer);
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        masterLayout.show(mainContainer, "menu");
        frame.setVisible(true);
    }
}