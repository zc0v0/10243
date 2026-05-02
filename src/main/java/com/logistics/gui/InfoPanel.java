package com.logistics.gui;

import com.logistics.event.*;
import com.logistics.logic.*;
import com.logistics.model.*;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class InfoPanel extends JPanel implements EventManager.EventListener {
    private GameLogic gameLogic;
    private EventManager eventManager;

    private JLabel moneyLabel;
    private JLabel tickLabel;
    private JLabel nodeCountLabel;
    private JLabel edgeCountLabel;
    private JLabel successRateLabel;
    private JLabel redundancyLabel;

    private JTextArea logArea;
    private JTable demandTable;
    private DefaultTableModel demandTableModel;

    private static final String[] DEMAND_COLUMNS = {"ID", "起点", "终点", "数量", "剩余时间", "状态"};

    public InfoPanel(GameLogic gameLogic, EventManager eventManager) {
        this.gameLogic = gameLogic;
        this.eventManager = eventManager;

        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(350, 600));
        setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        createComponents();
    }

    public void setGameLogic(GameLogic gameLogic) {
        this.gameLogic = gameLogic;
        updateInfo();
    }

    private void createComponents() {
        JPanel statusPanel = createStatusPanel();
        JPanel logPanel = createLogPanel();
        JPanel demandPanel = createDemandPanel();

        JSplitPane upperSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, statusPanel, logPanel);
        upperSplit.setResizeWeight(0.3);

        JSplitPane mainSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, upperSplit, demandPanel);
        mainSplit.setResizeWeight(0.5);

        add(mainSplit, BorderLayout.CENTER);
    }

    private JPanel createStatusPanel() {
        JPanel panel = new JPanel(new GridLayout(3, 2, 5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("游戏状态"));

        moneyLabel = new JLabel("资金: 0");
        tickLabel = new JLabel("回合: 0");
        nodeCountLabel = new JLabel("节点数: 0");
        edgeCountLabel = new JLabel("连接数: 0");
        successRateLabel = new JLabel("成功率: 0%");
        redundancyLabel = new JLabel("冗余度: 0");

        moneyLabel.setFont(new Font("Dialog", Font.BOLD, 14));
        moneyLabel.setForeground(new Color(0, 150, 0));

        panel.add(moneyLabel);
        panel.add(tickLabel);
        panel.add(nodeCountLabel);
        panel.add(edgeCountLabel);
        panel.add(successRateLabel);
        panel.add(redundancyLabel);

        return panel;
    }

    private JPanel createLogPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("操作日志"));

        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 11));
        logArea.setLineWrap(true);
        logArea.setWrapStyleWord(true);

        JScrollPane scrollPane = new JScrollPane(logArea);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);

        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createDemandPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("当前需求"));

        demandTableModel = new DefaultTableModel(DEMAND_COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        demandTable = new JTable(demandTableModel);
        demandTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        demandTable.setRowHeight(20);

        TableColumnModel columnModel = demandTable.getColumnModel();
        columnModel.getColumn(0).setPreferredWidth(40);
        columnModel.getColumn(1).setPreferredWidth(60);
        columnModel.getColumn(2).setPreferredWidth(60);
        columnModel.getColumn(3).setPreferredWidth(40);
        columnModel.getColumn(4).setPreferredWidth(50);
        columnModel.getColumn(5).setPreferredWidth(50);

        JScrollPane scrollPane = new JScrollPane(demandTable);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);

        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    public void updateInfo() {
        SwingUtilities.invokeLater(() -> {
            updateStatusPanel();
            updateDemandTable();
        });
    }

    private void updateStatusPanel() {
        CostManager cm = gameLogic.getCostManager();
        NetworkManager nm = gameLogic.getNetworkManager();

        int money = cm.getMoney();
        moneyLabel.setText("资金: " + money);
        if (money < 0) {
            moneyLabel.setForeground(Color.RED);
        } else if (money < 1000) {
            moneyLabel.setForeground(new Color(200, 100, 0));
        } else {
            moneyLabel.setForeground(new Color(0, 150, 0));
        }

        tickLabel.setText("回合: " + gameLogic.getTickCount());
        nodeCountLabel.setText("节点数: " + nm.getNodeCount());
        edgeCountLabel.setText("连接数: " + nm.getEdgeCount());
        successRateLabel.setText(String.format("成功率: %.1f%%", cm.getSuccessRate()));
        redundancyLabel.setText("冗余度: " + gameLogic.getNetworkRedundancyScore());
    }

    private void updateDemandTable() {
        demandTableModel.setRowCount(0);
        List<Demand> demands = gameLogic.getDemands();

        for (Demand demand : demands) {
            Object[] row = {
                demand.getId(),
                demand.getOrigin().getName(),
                demand.getDestination().getName(),
                demand.getAmount(),
                demand.getTimeRemaining(),
                getStatusText(demand.getStatus())
            };
            demandTableModel.addRow(row);
        }
    }

    private String getStatusText(Demand.DemandStatus status) {
        switch (status) {
            case PENDING: return "等待";
            case ASSIGNED: return "已分配";
            case IN_TRANSIT: return "运输中";
            case DELIVERED: return "已送达";
            case FAILED: return "失败";
            case EXPIRED: return "过期";
            default: return "未知";
        }
    }

    @Override
    public void onEvent(GameEvent event) {
        appendLog(event);
        updateInfo();
    }

    private void appendLog(GameEvent event) {
        SwingUtilities.invokeLater(() -> {
            String prefix = getSeverityPrefix(event.getSeverity());
            String logEntry = prefix + " " + event.getDescription() + "\n";

            logArea.append(logEntry);
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }

    private String getSeverityPrefix(GameEvent.EventSeverity severity) {
        switch (severity) {
            case SUCCESS: return "[成功]";
            case WARNING: return "[警告]";
            case CRITICAL: return "[严重]";
            case ERROR: return "[错误]";
            default: return "[信息]";
        }
    }
}
