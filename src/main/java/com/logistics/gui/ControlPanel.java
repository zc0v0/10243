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
    private JButton resetButton;
    private JButton helpButton;

    private static final Color SELECTED_COLOR = new Color(70, 130, 180);
    private static final Color HOVER_COLOR = new Color(180, 210, 240);
    private static final Color DEFAULT_COLOR = new Color(250, 250, 252);
    private static final Color TEXT_COLOR = new Color(50, 50, 60);
    private static final Color BORDER_COLOR = new Color(210, 210, 220);
    private static final Color PANEL_BG = new Color(248, 248, 252);

    public enum OperationMode {
        SELECT("选择", "选择节点查看信息", new Color(100, 100, 120)),
        ADD_PRODUCER("添加工厂", "点击画布添加生产节点", new Color(34, 139, 34)),
        ADD_CONSUMER("添加商场", "点击画布添加消费节点", new Color(70, 130, 180)),
        ADD_HUB("添加枢纽", "点击画布添加中转枢纽", new Color(255, 140, 0)),
        ADD_EDGE("添加连接", "依次点击两个节点创建连接", new Color(100, 100, 120)),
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

        setLayout(new BorderLayout(15, 0));
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(200, 200, 210)),
            BorderFactory.createEmptyBorder(12, 18, 12, 18)
        ));
        setBackground(PANEL_BG);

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
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.X_AXIS));

        JPanel buttonGroup = new JPanel(new GridLayout(1, 3, 12, 0));
        buttonGroup.setOpaque(false);

        pauseButton = createStyledButton("开始", new Font("Microsoft YaHei", Font.BOLD, 14), new Color(46, 139, 87));
        pauseButton.setPreferredSize(new Dimension(110, 45));
        pauseButton.setMaximumSize(new Dimension(110, 45));
        pauseButton.setMinimumSize(new Dimension(110, 45));
        pauseButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                gameWindow.togglePause();
            }
        });
        updatePauseButton(false);
        buttonGroup.add(pauseButton);

        resetButton = createStyledButton("重置", new Font("Microsoft YaHei", Font.BOLD, 13), new Color(255, 140, 0));
        resetButton.setPreferredSize(new Dimension(90, 45));
        resetButton.setMaximumSize(new Dimension(90, 45));
        resetButton.setMinimumSize(new Dimension(90, 45));
        resetButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int option = JOptionPane.showConfirmDialog(
                    gameWindow,
                    "确定要重置游戏吗？所有进度将丢失！",
                    "确认重置",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
                );
                if (option == JOptionPane.YES_OPTION) {
                    gameWindow.newGame();
                }
            }
        });
        buttonGroup.add(resetButton);

        helpButton = createStyledButton("帮助", new Font("Microsoft YaHei", Font.BOLD, 13), new Color(70, 130, 180));
        helpButton.setPreferredSize(new Dimension(90, 45));
        helpButton.setMaximumSize(new Dimension(90, 45));
        helpButton.setMinimumSize(new Dimension(90, 45));
        helpButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                showHelpDialog();
            }
        });
        buttonGroup.add(helpButton);

        panel.add(buttonGroup);
        panel.add(Box.createHorizontalStrut(15));

        JSeparator separator = new JSeparator(JSeparator.VERTICAL);
        separator.setPreferredSize(new Dimension(2, 50));
        separator.setMaximumSize(new Dimension(2, 50));
        panel.add(separator);

        return panel;
    }

    private void showHelpDialog() {
        JTextPane helpText = new JTextPane();
        helpText.setContentType("text/html");
        helpText.setText("<html>" +
            "<body style='font-family: Microsoft YaHei; font-size: 13px; padding: 10px;'>" +
            "<h2 style='color: #2E8B57; margin-bottom: 10px;'>物流网络统筹游戏 - 帮助说明</h2>" +
            "<hr>" +
            "<h3 style='color: #4682B4;'>操作模式</h3>" +
            "<ul style='margin-top: 5px;'>" +
            "<li><b>选择</b>：点击节点查看详细信息</li>" +
            "<li><b>添加工厂</b>：点击画布创建生产节点（绿色，产生货物）</li>" +
            "<li><b>添加商场</b>：点击画布创建消费节点（蓝色，需要货物）</li>" +
            "<li><b>添加枢纽</b>：点击画布创建中转枢纽（橙色，增加网络冗余）</li>" +
            "<li><b>添加连接</b>：依次点击两个节点创建运输路线</li>" +
            "<li><b>删除</b>：点击节点或连接进行删除</li>" +
            "<li><b>修复</b>：点击受损的节点或连接进行修复</li>" +
            "</ul>" +
            "<h3 style='color: #4682B4;'>游戏目标</h3>" +
            "<ul style='margin-top: 5px;'>" +
            "<li>构建高效的物流网络，满足不断生成的运输需求</li>" +
            "<li>合理规划枢纽和冗余路径，应对灾害事件</li>" +
            "<li>控制成本，保持高配送成功率</li>" +
            "</ul>" +
            "<h3 style='color: #DC143C;'>灾害事件</h3>" +
            "<ul style='margin-top: 5px;'>" +
            "<li>洪水、地震、风暴：会破坏随机的节点或连接</li>" +
            "<li>区域封锁：多个节点同时瘫痪</li>" +
            "<li>停电：部分枢纽无法正常工作</li>" +
            "<li>修复费用需要从资金中扣除</li>" +
            "</ul>" +
            "</body></html>");
        helpText.setEditable(false);
        helpText.setBackground(new Color(250, 250, 252));

        JScrollPane scrollPane = new JScrollPane(helpText);
        scrollPane.setPreferredSize(new Dimension(500, 400));
        scrollPane.setBorder(null);

        JOptionPane.showMessageDialog(
            gameWindow,
            scrollPane,
            "游戏帮助",
            JOptionPane.PLAIN_MESSAGE
        );
    }

    private JPanel createModePanel() {
        JPanel outerPanel = new JPanel(new BorderLayout(0, 8));
        outerPanel.setOpaque(false);

        JLabel titleLabel = new JLabel("操作模式");
        titleLabel.setFont(new Font("Microsoft YaHei", Font.BOLD, 14));
        titleLabel.setForeground(new Color(60, 60, 80));
        outerPanel.add(titleLabel, BorderLayout.NORTH);

        OperationMode[] modes = OperationMode.values();
        int rows = (modes.length + 1) / 2;

        JPanel buttonsPanel = new JPanel(new GridLayout(rows, 2, 15, 12));
        buttonsPanel.setOpaque(false);

        modeButtons = new JButton[modes.length];

        for (int i = 0; i < modes.length; i++) {
            final OperationMode mode = modes[i];
            JButton button = createModeButton(mode);
            
            if (mode == currentMode) {
                styleSelectedButton(button, mode.getColor());
            } else {
                styleNormalButton(button, mode.getColor());
            }

            button.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    setMode(mode);
                }
            });
            
            modeButtons[i] = button;
            buttonsPanel.add(button);
        }

        outerPanel.add(buttonsPanel, BorderLayout.CENTER);
        return outerPanel;
    }

    private JButton createModeButton(OperationMode mode) {
        JButton button = new JButton(mode.getName());
        button.setToolTipText(mode.getDescription());
        button.setFont(new Font("Microsoft YaHei", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setBorderPainted(true);
        button.setOpaque(true);
        button.setPreferredSize(new Dimension(130, 40));
        button.setMinimumSize(new Dimension(130, 40));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new MouseAdapter() {
            Color originalBg;
            
            @Override
            public void mouseEntered(MouseEvent e) {
                if (!button.getBackground().equals(SELECTED_COLOR)) {
                    originalBg = button.getBackground();
                    button.setBackground(HOVER_COLOR);
                }
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                if (!button.getBackground().equals(SELECTED_COLOR)) {
                    styleNormalButton(button, mode.getColor());
                }
            }
            
            @Override
            public void mousePressed(MouseEvent e) {
                if (!button.getBackground().equals(SELECTED_COLOR)) {
                    button.setBackground(mode.getColor().brighter());
                }
            }
            
            @Override
            public void mouseReleased(MouseEvent e) {
                if (!button.getBackground().equals(SELECTED_COLOR)) {
                    if (button.contains(e.getPoint())) {
                        button.setBackground(HOVER_COLOR);
                    } else {
                        styleNormalButton(button, mode.getColor());
                    }
                }
            }
        });

        return button;
    }

    private JButton createStyledButton(String text, Font font, Color baseColor) {
        final Color hoverColor = baseColor.brighter();
        final Color pressColor = baseColor.darker();
        
        JButton button = new JButton(text);
        button.setFont(font);
        button.setFocusPainted(false);
        button.setBorderPainted(true);
        button.setOpaque(true);
        button.setBackground(baseColor);
        button.setForeground(Color.WHITE);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        button.setBorder(new CompoundBorder(
            new LineBorder(baseColor.darker(), 2, true),
            new EmptyBorder(8, 12, 8, 12)
        ));

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(hoverColor);
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(baseColor);
            }
            
            @Override
            public void mousePressed(MouseEvent e) {
                button.setBackground(pressColor);
            }
            
            @Override
            public void mouseReleased(MouseEvent e) {
                if (button.contains(e.getPoint())) {
                    button.setBackground(hoverColor);
                } else {
                    button.setBackground(baseColor);
                }
            }
        });

        return button;
    }

    private void styleNormalButton(JButton button, Color color) {
        button.setBackground(DEFAULT_COLOR);
        button.setForeground(TEXT_COLOR);
        button.setBorder(new CompoundBorder(
            new LineBorder(BORDER_COLOR, 2, true),
            new EmptyBorder(7, 12, 7, 12)
        ));
    }

    private void styleSelectedButton(JButton button, Color color) {
        button.setBackground(SELECTED_COLOR);
        button.setForeground(Color.WHITE);
        button.setBorder(new CompoundBorder(
            new LineBorder(color.darker(), 2, true),
            new EmptyBorder(7, 12, 7, 12)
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
        final boolean running = isRunning;
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                if (running) {
                    pauseButton.setText("暂停");
                    pauseButton.setBackground(new Color(220, 50, 50));
                    pauseButton.setBorder(new CompoundBorder(
                        new LineBorder(new Color(180, 30, 30), 2, true),
                        new EmptyBorder(8, 12, 8, 12)
                    ));
                    pauseButton.setToolTipText("点击暂停游戏");
                } else {
                    pauseButton.setText("开始");
                    pauseButton.setBackground(new Color(46, 139, 87));
                    pauseButton.setBorder(new CompoundBorder(
                        new LineBorder(new Color(30, 100, 50), 2, true),
                        new EmptyBorder(8, 12, 8, 12)
                    ));
                    pauseButton.setToolTipText("点击开始游戏");
                }
                repaint();
            }
        });
    }

    public OperationMode getCurrentMode() {
        return currentMode;
    }
}
