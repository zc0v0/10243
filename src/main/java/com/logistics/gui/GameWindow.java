package com.logistics.gui;

import com.logistics.event.*;
import com.logistics.logic.*;
import com.logistics.model.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class GameWindow extends JFrame implements EventManager.EventListener {
    private GameLogic gameLogic;
    private EventManager eventManager;
    private NetworkPanel networkPanel;
    private InfoPanel infoPanel;
    private ControlPanel controlPanel;
    private GameTimer gameTimer;
    private boolean isPaused;

    public GameWindow() {
        this.gameLogic = new GameLogic();
        this.eventManager = new EventManager();
        this.isPaused = true;

        initializeComponents();
        setupLayout();
        setupEventListeners();
        initializeGame();

        setTitle("物流网络统筹游戏");
        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setVisible(true);

        gameTimer = new GameTimer();
        gameTimer.start();
    }

    private void initializeComponents() {
        networkPanel = new NetworkPanel(gameLogic, this);
        infoPanel = new InfoPanel(gameLogic, eventManager);
        controlPanel = new ControlPanel(gameLogic, eventManager, this);
        controlPanel.setNetworkPanel(networkPanel);
    }

    private void setupLayout() {
        JMenuBar menuBar = new JMenuBar();
        
        JMenu gameMenu = new JMenu("游戏");
        JMenuItem newGameItem = new JMenuItem("新游戏");
        JMenuItem pauseItem = new JMenuItem("暂停/继续");
        JMenuItem exitItem = new JMenuItem("退出");
        
        newGameItem.addActionListener(e -> newGame());
        pauseItem.addActionListener(e -> togglePause());
        exitItem.addActionListener(e -> System.exit(0));
        
        gameMenu.add(newGameItem);
        gameMenu.add(pauseItem);
        gameMenu.addSeparator();
        gameMenu.add(exitItem);
        
        JMenu helpMenu = new JMenu("帮助");
        JMenuItem aboutItem = new JMenuItem("关于");
        aboutItem.addActionListener(e -> showAbout());
        helpMenu.add(aboutItem);
        
        menuBar.add(gameMenu);
        menuBar.add(helpMenu);
        setJMenuBar(menuBar);

        JSplitPane mainSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        mainSplit.setResizeWeight(0.7);

        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.add(controlPanel, BorderLayout.NORTH);
        leftPanel.add(networkPanel, BorderLayout.CENTER);

        mainSplit.setLeftComponent(leftPanel);
        mainSplit.setRightComponent(infoPanel);

        add(mainSplit, BorderLayout.CENTER);
    }

    private void setupEventListeners() {
        eventManager.addEventListener(this);
        eventManager.addEventListener(infoPanel);
    }

    private void initializeGame() {
        createInitialNodes();
    }

    private void createInitialNodes() {
        Node p1 = gameLogic.addNode("工厂A", 100, 200, Node.NodeType.PRODUCER);
        if (p1 != null) {
            eventManager.fireEvent(NodeEvent.createBuiltEvent(p1, p1.getBuildCost()));
        }

        Node p2 = gameLogic.addNode("工厂B", 100, 500, Node.NodeType.PRODUCER);
        if (p2 != null) {
            eventManager.fireEvent(NodeEvent.createBuiltEvent(p2, p2.getBuildCost()));
        }

        Node c1 = gameLogic.addNode("商场X", 600, 200, Node.NodeType.CONSUMER);
        if (c1 != null) {
            eventManager.fireEvent(NodeEvent.createBuiltEvent(c1, c1.getBuildCost()));
        }

        Node c2 = gameLogic.addNode("商场Y", 600, 500, Node.NodeType.CONSUMER);
        if (c2 != null) {
            eventManager.fireEvent(NodeEvent.createBuiltEvent(c2, c2.getBuildCost()));
        }

        Node h1 = gameLogic.addNode("枢纽1", 350, 350, Node.NodeType.HUB);
        if (h1 != null) {
            eventManager.fireEvent(NodeEvent.createBuiltEvent(h1, h1.getBuildCost()));
        }

        updateUI();
    }

    private void newGame() {
        int result = JOptionPane.showConfirmDialog(this,
            "确定要开始新游戏吗？当前进度将丢失。",
            "新游戏",
            JOptionPane.YES_NO_OPTION);
        
        if (result == JOptionPane.YES_OPTION) {
            gameLogic = new GameLogic();
            networkPanel.setGameLogic(gameLogic);
            infoPanel.setGameLogic(gameLogic);
            controlPanel.setGameLogic(gameLogic);
            eventManager.clearEvents();
            initializeGame();
            updateUI();
        }
    }

    public void togglePause() {
        isPaused = !isPaused;
        controlPanel.updatePauseButton(!isPaused);
    }

    private void showAbout() {
        JOptionPane.showMessageDialog(this,
            "物流网络统筹游戏 v1.0\n\n" +
            "一个极简风格的物流网络模拟游戏\n" +
            "目标：在成本受限的情况下，设计高冗余度的物流网络\n\n" +
            "操作说明：\n" +
            "• 点击工具栏选择操作模式\n" +
            "• 在画布上点击添加节点或连接\n" +
            "• 点击已有节点可以选中并查看信息",
            "关于",
            JOptionPane.INFORMATION_MESSAGE);
    }

    @Override
    public void onEvent(GameEvent event) {
        updateUI();
    }

    public void updateUI() {
        SwingUtilities.invokeLater(() -> {
            networkPanel.repaint();
            infoPanel.updateInfo();
        });
    }

    public GameLogic getGameLogic() { return gameLogic; }
    public EventManager getEventManager() { return eventManager; }
    public boolean isPaused() { return isPaused; }

    private class GameTimer extends Thread {
        private int tickInterval = 500;

        @Override
        public void run() {
            while (!isInterrupted()) {
                try {
                    Thread.sleep(tickInterval);
                    
                    if (!isPaused && !gameLogic.isGameOver()) {
                        gameLogic.tick();
                        
                        if (gameLogic.getTickCount() % 3 == 0) {
                            Demand demand = gameLogic.generateDemand();
                            if (demand != null) {
                                eventManager.fireEvent(DemandEvent.createGeneratedEvent(demand));
                            }
                        }

                        if (gameLogic.getTickCount() % 20 == 0 && Math.random() < 0.3) {
                            triggerRandomDisaster();
                        }

                        if (gameLogic.getTickCount() % 5 == 0) {
                            for (Demand d : gameLogic.getDemands()) {
                                if (d.getStatus() == Demand.DemandStatus.ASSIGNED &&
                                    d.getAssignedRoute() != null) {
                                    if (Math.random() < 0.3) {
                                        gameLogic.completeDemand(d);
                                        int reward = gameLogic.getCostManager().calculateDeliveryReward(
                                            d, d.getAssignedRoute());
                                        eventManager.fireEvent(DemandEvent.createDeliveredEvent(
                                            d, d.getAssignedRoute(), reward));
                                    }
                                }
                            }
                        }

                        updateUI();

                        if (gameLogic.isGameOver()) {
                            SwingUtilities.invokeLater(() -> {
                                JOptionPane.showMessageDialog(GameWindow.this,
                                    "游戏结束！\n" +
                                    "总回合数: " + gameLogic.getTickCount() + "\n" +
                                    "净利润: " + gameLogic.getCostManager().getNetProfit() + "\n" +
                                    "成功配送: " + gameLogic.getCostManager().getSuccessfulDeliveries() + "\n" +
                                    "失败配送: " + gameLogic.getCostManager().getFailedDeliveries(),
                                    "游戏结束",
                                    JOptionPane.INFORMATION_MESSAGE);
                                isPaused = true;
                                controlPanel.updatePauseButton(false);
                            });
                        }
                    }
                } catch (InterruptedException e) {
                    break;
                }
            }
        }
    }

    private void triggerRandomDisaster() {
        NetworkManager nm = gameLogic.getNetworkManager();
        List<Node> operationalNodes = nm.getOperationalNodes();
        
        if (operationalNodes.isEmpty()) return;

        Node targetNode = operationalNodes.get((int)(Math.random() * operationalNodes.size()));
        
        String[] regionNames = {"北区", "南区", "东区", "西区", "中心区"};
        String regionName = regionNames[(int)(Math.random() * regionNames.length)];

        double rand = Math.random();
        if (rand < 0.4) {
            gameLogic.getNetworkManager().damageNode(targetNode);
            eventManager.fireEvent(NodeEvent.createDamagedEvent(targetNode, "自然灾害"));
            eventManager.fireEvent(DisasterEvent.createStormEvent(regionName, 
                List.of(targetNode), List.of()));
        } else if (rand < 0.7) {
            gameLogic.getNetworkManager().blockNode(targetNode);
            eventManager.fireEvent(NodeEvent.createBlockedEvent(targetNode, "区域封锁"));
            eventManager.fireEvent(DisasterEvent.createRegionBlockadeEvent(regionName,
                List.of(targetNode), List.of()));
        } else {
            List<Edge> operationalEdges = nm.getOperationalEdges();
            if (!operationalEdges.isEmpty()) {
                Edge targetEdge = operationalEdges.get((int)(Math.random() * operationalEdges.size()));
                gameLogic.getNetworkManager().damageEdge(targetEdge);
                eventManager.fireEvent(EdgeEvent.createDamagedEvent(targetEdge, "意外事故"));
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            new GameWindow();
        });
    }
}
