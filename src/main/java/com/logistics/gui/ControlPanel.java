package com.logistics.gui;

import com.logistics.event.*;
import com.logistics.logic.*;
import com.logistics.model.*;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

public class ControlPanel extends JPanel {
    private GameLogic gameLogic;
    private EventManager eventManager;
    private GameWindow gameWindow;
    private NetworkPanel networkPanel;

    private OperationMode currentMode;
    private JButton pauseButton;
    private JButton[] modeButtons;

    private static final Color SELECTED_COLOR = new Color(70, 130, 180);
    private static final Color HOVER_COLOR = new Color(135, 206, 235);
    private static final Color DEFAULT_COLOR = new Color(240, 240, 240);
    private static final Color TEXT_COLOR = new Color(50, 50, 50);

    public enum OperationMode {
        SELECT("选择", "选择节点查看信息", new Color(100, 100, 100)),
        ADD_PRODUCER("添加工厂", "点击画布添加生产节点", new Color(34, 139, 34)),
        ADD_CONSUMER("添加商场", "点击画布添加消费节点", new Color(70, 130, 180)),
        ADD_HUB("添加枢纽", "点击画布添加中转枢纽", new Color(255, 140, 0)),
        ADD_EDGE("添加连接", "依次点击两个节点创建连接", new Color(100, 100, 100)),
        DELETE("删除", "点击节点或连接删除", new Color(220, 20, 60)),
        REPAIR("修复", "点击受损节点或连接进行修复", new Color(46, 139, 87));

        private final String name;
        private final String description;
        private final Color color;

        OperationMode(String name, String description, Color color) {
            this.name = name;
            this.description = description;
            this.color = color;
        }

        public String getName() { return name; }
        public String getDescription() { return description; }
        public Color getColor() { return color; }
    }

    public ControlPanel(GameLogic gameLogic, EventManager eventManager, GameWindow gameWindow) {
        this.gameLogic = gameLogic;
        this.eventManager = eventManager;
        this.gameWindow = gameWindow;
        this.currentMode = OperationMode.SELECT;

        setLayout(new BorderLayout(10, 0));
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        setBackground(new Color(250, 250, 250));

        createComponents();
    }

    public void setGameLogic(GameLogic gameLogic) {
        this.gameLogic = gameLogic;
    }

    public void setNetworkPanel(NetworkPanel networkPanel) {
        this.networkPanel = networkPanel;
    }

    private void createComponents() {
        JPanel leftPanel = createGameControlPanel();
        JPanel rightPanel = createModePanel();

        add(leftPanel, BorderLayout.WEST);
        add(rightPanel, BorderLayout.CENTER);
    }

    private JPanel createGameControlPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        panel.setOpaque(false);

        pauseButton = createStyledButton("开始", new Font("Microsoft YaHei", Font.BOLD, 13));
        pauseButton.setBackground(new Color(46, 139, 87));
        pauseButton.setForeground(Color.WHITE);
        pauseButton.setPreferredSize(new Dimension(90, 32));
        pauseButton.addActionListener(e -> gameWindow.togglePause());
        
        updatePauseButton(false);
        panel.add(pauseButton);

        JSeparator separator = new JSeparator(JSeparator.VERTICAL);
        separator.setPreferredSize(new Dimension(2, 30));
        panel.add(separator);

        return panel;
    }

    private JPanel createModePanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 3, 0));
        panel.setOpaque(false);

        JLabel modeLabel = new JLabel("操作模式: ");
        modeLabel.setFont(new Font("Microsoft YaHei", Font.PLAIN, 12));
        modeLabel.setForeground(TEXT_COLOR);
        panel.add(modeLabel);

        OperationMode[] modes = OperationMode.values();
        modeButtons = new JButton[modes.length];

        for (int i = 0; i < modes.length; i++) {
            final OperationMode mode = modes[i];
            JButton button = createModeButton(mode);
            
            if (mode == currentMode) {
                styleSelectedButton(button, mode.getColor());
            } else {
                styleNormalButton(button, mode.getColor());
            }

            button.addActionListener(e -> setMode(mode));
            
            modeButtons[i] = button;
            panel.add(button);
        }

        return panel;
    }

    private JButton createModeButton(OperationMode mode) {
        JButton button = new JButton(mode.getName());
        button.setToolTipText(mode.getDescription());
        button.setFont(new Font("Microsoft YaHei", Font.PLAIN, 12));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setPreferredSize(new Dimension(85, 32));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (!button.getBackground().equals(SELECTED_COLOR)) {
                    button.setBackground(HOVER_COLOR);
                }
            }
            @Override
            public void mouseExited(MouseEvent e) {
                if (!button.getBackground().equals(SELECTED_COLOR)) {
                    styleNormalButton(button, mode.getColor());
                }
            }
        });

        return button;
    }

    private JButton createStyledButton(String text, Font font) {
        JButton button = new JButton(text);
        button.setFont(font);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(new EmptyBorder(5, 15, 5, 15));
        return button;
    }

    private void styleNormalButton(JButton button, Color color) {
        button.setBackground(DEFAULT_COLOR);
        button.setForeground(TEXT_COLOR);
        button.setBorder(new CompoundBorder(
            new LineBorder(new Color(200, 200, 200), 1, true),
            new EmptyBorder(2, 8, 2, 8)
        ));
    }

    private void styleSelectedButton(JButton button, Color color) {
        button.setBackground(SELECTED_COLOR);
        button.setForeground(Color.WHITE);
        button.setBorder(new CompoundBorder(
            new LineBorder(color.darker(), 2, true),
            new EmptyBorder(1, 7, 1, 7)
        ));
    }

    private void setMode(OperationMode mode) {
        this.currentMode = mode;
        
        OperationMode[] modes = OperationMode.values();
        for (int i = 0; i < modeButtons.length; i++) {
            JButton button = modeButtons[i];
            if (modes[i] == mode) {
                styleSelectedButton(button, mode.getColor());
            } else {
                styleNormalButton(button, modes[i].getColor());
            }
        }

        if (networkPanel != null) {
            networkPanel.setOperationMode(mode);
        }
    }

    public void updatePauseButton(boolean isRunning) {
        SwingUtilities.invokeLater(() -> {
            if (isRunning) {
                pauseButton.setText("暂停");
                pauseButton.setBackground(new Color(220, 50, 50));
                pauseButton.setToolTipText("点击暂停游戏");
            } else {
                pauseButton.setText("开始");
                pauseButton.setBackground(new Color(46, 139, 87));
                pauseButton.setToolTipText("点击开始游戏");
            }
            repaint();
        });
    }

    public OperationMode getCurrentMode() {
        return currentMode;
    }
}
