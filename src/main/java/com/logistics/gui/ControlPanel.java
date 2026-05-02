package com.logistics.gui;

import com.logistics.event.*;
import com.logistics.logic.*;
import com.logistics.model.*;

import javax.swing.*;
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

    public enum OperationMode {
        SELECT("选择", "选择节点查看信息"),
        ADD_PRODUCER("添加工厂", "点击画布添加生产节点"),
        ADD_CONSUMER("添加商场", "点击画布添加消费节点"),
        ADD_HUB("添加枢纽", "点击画布添加中转枢纽"),
        ADD_EDGE("添加连接", "依次点击两个节点创建连接"),
        DELETE("删除", "点击节点或连接删除"),
        REPAIR("修复", "点击受损节点或连接进行修复");

        private final String name;
        private final String description;

        OperationMode(String name, String description) {
            this.name = name;
            this.description = description;
        }

        public String getName() { return name; }
        public String getDescription() { return description; }
    }

    public ControlPanel(GameLogic gameLogic, EventManager eventManager, GameWindow gameWindow) {
        this.gameLogic = gameLogic;
        this.eventManager = eventManager;
        this.gameWindow = gameWindow;
        this.currentMode = OperationMode.SELECT;

        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        createComponents();
    }

    public void setGameLogic(GameLogic gameLogic) {
        this.gameLogic = gameLogic;
    }

    public void setNetworkPanel(NetworkPanel networkPanel) {
        this.networkPanel = networkPanel;
    }

    private void createComponents() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        
        pauseButton = new JButton("开始");
        pauseButton.setFont(new Font("Dialog", Font.BOLD, 12));
        pauseButton.addActionListener(e -> gameWindow.togglePause());

        OperationMode[] modes = OperationMode.values();
        modeButtons = new JButton[modes.length];

        for (int i = 0; i < modes.length; i++) {
            final OperationMode mode = modes[i];
            JButton button = new JButton(mode.getName());
            button.setToolTipText(mode.getDescription());
            button.addActionListener(e -> setMode(mode));
            
            if (mode == currentMode) {
                button.setSelected(true);
                button.setBackground(new Color(200, 230, 255));
            }
            
            modeButtons[i] = button;
            buttonPanel.add(button);
        }

        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        leftPanel.add(pauseButton);
        
        add(leftPanel, BorderLayout.WEST);
        add(buttonPanel, BorderLayout.CENTER);
    }

    private void setMode(OperationMode mode) {
        this.currentMode = mode;
        
        for (int i = 0; i < modeButtons.length; i++) {
            JButton button = modeButtons[i];
            if (OperationMode.values()[i] == mode) {
                button.setSelected(true);
                button.setBackground(new Color(200, 230, 255));
            } else {
                button.setSelected(false);
                button.setBackground(UIManager.getColor("Button.background"));
            }
        }

        if (networkPanel != null) {
            networkPanel.setOperationMode(mode);
        }

        eventManager.fireEvent(new GameEvent(
            "EVT_" + System.currentTimeMillis(),
            GameEvent.EventType.NODE_GENERATED,
            "切换操作模式: " + mode.getName(),
            GameEvent.EventSeverity.INFO
        ) {});
    }

    public void updatePauseButton(boolean isRunning) {
        if (isRunning) {
            pauseButton.setText("暂停");
            pauseButton.setBackground(new Color(255, 200, 200));
        } else {
            pauseButton.setText("开始");
            pauseButton.setBackground(new Color(200, 255, 200));
        }
    }

    public OperationMode getCurrentMode() {
        return currentMode;
    }
}
