package com.logistics.gui;

import com.logistics.event.*;
import com.logistics.logic.*;
import com.logistics.model.*;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import javax.swing.text.*;
import java.awt.*;
import java.awt.geom.*;
import java.util.List;

public class InfoPanel extends JPanel implements EventManager.EventListener {
    private GameLogic gameLogic;
    private EventManager eventManager;

    private JPanel moneyLabel;
    private JPanel tickLabel;
    private JPanel nodeCountLabel;
    private JPanel edgeCountLabel;
    private JPanel successRateLabel;
    private JPanel redundancyLabel;

    private JTextPane logPane;
    private JTable demandTable;
    private DefaultTableModel demandTableModel;

    private static final String[] DEMAND_COLUMNS = {"ID", "起点", "终点", "数量", "剩余时间", "状态"};
    private static final Color PANEL_BG = new Color(248, 248, 250);
    private static final Color CARD_BG = new Color(255, 255, 255);

    public InfoPanel(GameLogic gameLogic, EventManager eventManager) {
        this.gameLogic = gameLogic;
        this.eventManager = eventManager;

        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(360, 600));
        setBackground(PANEL_BG);
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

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
        upperSplit.setResizeWeight(0.25);
        upperSplit.setBorder(null);
        upperSplit.setDividerSize(4);
        upperSplit.setBackground(PANEL_BG);

        JSplitPane mainSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, upperSplit, demandPanel);
        mainSplit.setResizeWeight(0.55);
        mainSplit.setBorder(null);
        mainSplit.setDividerSize(4);
        mainSplit.setBackground(PANEL_BG);

        add(mainSplit, BorderLayout.CENTER);
    }

    private JPanel createStatusPanel() {
        JPanel outerPanel = new JPanel(new BorderLayout());
        outerPanel.setBackground(PANEL_BG);
        outerPanel.setBorder(createTitleBorder("游戏状态"));

        JPanel innerPanel = new JPanel(new GridLayout(2, 3, 10, 10));
        innerPanel.setBackground(CARD_BG);
        innerPanel.setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));

        moneyLabel = createStatusCard("资金", "0", new Color(46, 139, 87));
        tickLabel = createStatusCard("回合", "0", new Color(70, 130, 180));
        nodeCountLabel = createStatusCard("节点数", "0", new Color(34, 139, 34));
        edgeCountLabel = createStatusCard("连接数", "0", new Color(100, 100, 120));
        successRateLabel = createStatusCard("成功率", "0%", new Color(255, 140, 0));
        redundancyLabel = createStatusCard("冗余度", "0", new Color(147, 112, 219));

        innerPanel.add(moneyLabel);
        innerPanel.add(tickLabel);
        innerPanel.add(nodeCountLabel);
        innerPanel.add(edgeCountLabel);
        innerPanel.add(successRateLabel);
        innerPanel.add(redundancyLabel);

        outerPanel.add(innerPanel, BorderLayout.CENTER);
        return outerPanel;
    }

    private JPanel createStatusCard(String title, String value, Color color) {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                int width = getWidth();
                int height = getHeight();
                
                GradientPaint gradient = new GradientPaint(
                    0, 0, color.brighter().brighter(),
                    0, height, color
                );
                g2d.setPaint(gradient);
                
                RoundRectangle2D background = new RoundRectangle2D.Double(0, 0, width - 1, height - 1, 12, 12);
                g2d.fill(background);
                
                g2d.setColor(color.darker());
                g2d.setStroke(new BasicStroke(1.5f));
                g2d.draw(background);
                
                super.paintComponent(g);
            }
        };
        
        panel.setLayout(new BorderLayout(0, 3));
        panel.setOpaque(false);
        panel.setPreferredSize(new Dimension(150, 65));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Microsoft YaHei", Font.PLAIN, 13));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setForeground(Color.WHITE);
        valueLabel.setFont(new Font("Microsoft YaHei", Font.BOLD, 20));
        valueLabel.setHorizontalAlignment(SwingConstants.CENTER);
        valueLabel.setName("valueLabel");

        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(valueLabel, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createLogPanel() {
        JPanel outerPanel = new JPanel(new BorderLayout());
        outerPanel.setBackground(PANEL_BG);
        outerPanel.setBorder(createTitleBorder("操作日志"));

        logPane = new JTextPane();
        logPane.setEditable(false);
        logPane.setBackground(CARD_BG);
        logPane.setFont(new Font("Microsoft YaHei", Font.PLAIN, 12));
        logPane.setMargin(new Insets(8, 10, 8, 10));

        JScrollPane scrollPane = new JScrollPane(logPane);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setBackground(CARD_BG);
        scrollPane.getViewport().setBackground(CARD_BG);

        JScrollBar verticalBar = scrollPane.getVerticalScrollBar();
        verticalBar.setUnitIncrement(16);
        verticalBar.setPreferredSize(new Dimension(10, Integer.MAX_VALUE));

        outerPanel.add(scrollPane, BorderLayout.CENTER);
        return outerPanel;
    }

    private JPanel createDemandPanel() {
        JPanel outerPanel = new JPanel(new BorderLayout());
        outerPanel.setBackground(PANEL_BG);
        outerPanel.setBorder(createTitleBorder("当前需求"));

        demandTableModel = new DefaultTableModel(DEMAND_COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
            
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return String.class;
            }
        };

        demandTable = new JTable(demandTableModel) {
            @Override
            public Component prepareRenderer(TableCellRenderer renderer, int row, int column) {
                Component c = super.prepareRenderer(renderer, row, column);
                
                if (isRowSelected(row)) {
                    c.setBackground(new Color(230, 240, 255));
                } else {
                    c.setBackground(row % 2 == 0 ? CARD_BG : new Color(250, 250, 252));
                }
                
                if (c instanceof JLabel) {
                    ((JLabel) c).setHorizontalAlignment(SwingConstants.CENTER);
                    ((JLabel) c).setFont(new Font("Microsoft YaHei", Font.PLAIN, 11));
                }
                
                if (column == 5) {
                    Object value = getValueAt(row, column);
                    if (value != null) {
                        String status = value.toString();
                        Color textColor = getStatusColorForTable(status);
                        c.setForeground(textColor);
                        if (c instanceof JLabel) {
                            ((JLabel) c).setFont(new Font("Microsoft YaHei", Font.BOLD, 11));
                        }
                    }
                } else {
                    c.setForeground(new Color(60, 60, 70));
                }
                
                return c;
            }
        };

        demandTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        demandTable.setRowHeight(24);
        demandTable.setShowGrid(false);
        demandTable.setIntercellSpacing(new Dimension(0, 0));
        demandTable.setBackground(CARD_BG);
        demandTable.setSelectionBackground(new Color(230, 240, 255));
        demandTable.setSelectionForeground(new Color(50, 50, 70));

        JTableHeader header = demandTable.getTableHeader();
        header.setBackground(new Color(240, 240, 245));
        header.setForeground(new Color(70, 70, 80));
        header.setFont(new Font("Microsoft YaHei", Font.BOLD, 12));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(200, 200, 210)));
        header.setReorderingAllowed(false);
        header.setResizingAllowed(true);

        TableColumnModel columnModel = demandTable.getColumnModel();
        int[] widths = {35, 55, 55, 40, 55, 50};
        for (int i = 0; i < widths.length; i++) {
            TableColumn column = columnModel.getColumn(i);
            column.setPreferredWidth(widths[i]);
            column.setMinWidth(30);
        }

        JScrollPane scrollPane = new JScrollPane(demandTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setBackground(CARD_BG);
        scrollPane.getViewport().setBackground(CARD_BG);
        scrollPane.setCorner(JScrollPane.UPPER_RIGHT_CORNER, new JPanel() {{
            setBackground(new Color(240, 240, 245));
        }});

        outerPanel.add(scrollPane, BorderLayout.CENTER);
        return outerPanel;
    }

    private TitledBorder createTitleBorder(String title) {
        TitledBorder border = BorderFactory.createTitledBorder(
            BorderFactory.createCompoundBorder(
                new LineBorder(new Color(220, 220, 230), 1, true),
                new EmptyBorder(5, 5, 5, 5)
            ),
            title
        );
        border.setTitleFont(new Font("Microsoft YaHei", Font.BOLD, 13));
        border.setTitleColor(new Color(70, 70, 80));
        border.setTitlePosition(TitledBorder.DEFAULT_POSITION);
        return border;
    }

    public void updateInfo() {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                updateStatusPanel();
                updateDemandTable();
            }
        });
    }

    private void updateStatusPanel() {
        CostManager cm = gameLogic.getCostManager();
        NetworkManager nm = gameLogic.getNetworkManager();

        int money = cm.getMoney();
        Color moneyColor = money < 0 ? Color.RED : 
                           money < 1000 ? new Color(200, 100, 0) : 
                           new Color(46, 139, 87);
        updateStatusCard(moneyLabel, "资金", String.valueOf(money), moneyColor);

        updateStatusCard(tickLabel, "回合", String.valueOf(gameLogic.getTickCount()),
            new Color(70, 130, 180));
        updateStatusCard(nodeCountLabel, "节点数", String.valueOf(nm.getNodeCount()),
            new Color(34, 139, 34));
        updateStatusCard(edgeCountLabel, "连接数", String.valueOf(nm.getEdgeCount()),
            new Color(100, 100, 120));
        
        double successRate = cm.getSuccessRate();
        Color rateColor = successRate >= 80 ? new Color(46, 139, 87) :
                          successRate >= 50 ? new Color(255, 140, 0) :
                          new Color(220, 50, 50);
        updateStatusCard(successRateLabel, "成功率", String.format("%.1f%%", successRate), rateColor);
        
        updateStatusCard(redundancyLabel, "冗余度", String.valueOf(gameLogic.getNetworkRedundancyScore()),
            new Color(147, 112, 219));
    }

    private void updateStatusCard(JPanel panel, String title, String value, Color color) {
        for (Component c : panel.getComponents()) {
            if (c instanceof JLabel) {
                JLabel child = (JLabel) c;
                if ("valueLabel".equals(child.getName())) {
                    child.setText(value);
                }
            }
        }
        panel.repaint();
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
        if (status == Demand.DemandStatus.PENDING) return "等待";
        if (status == Demand.DemandStatus.ASSIGNED) return "已分配";
        if (status == Demand.DemandStatus.IN_TRANSIT) return "运输中";
        if (status == Demand.DemandStatus.DELIVERED) return "已送达";
        if (status == Demand.DemandStatus.FAILED) return "失败";
        if (status == Demand.DemandStatus.EXPIRED) return "过期";
        return "未知";
    }

    private Color getStatusColorForTable(String status) {
        if ("等待".equals(status)) return new Color(150, 100, 0);
        if ("已分配".equals(status)) return new Color(0, 100, 200);
        if ("运输中".equals(status)) return new Color(0, 150, 0);
        if ("失败".equals(status) || "过期".equals(status)) return new Color(200, 50, 50);
        return new Color(80, 80, 80);
    }

    @Override
    public void onEvent(GameEvent event) {
        appendColoredLog(event);
        updateInfo();
    }

    private void appendColoredLog(final GameEvent event) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    StyledDocument doc = logPane.getStyledDocument();
                    
                    String time = java.time.LocalTime.now().format(
                        java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss")
                    );
                    String prefix = getSeverityPrefix(event.getSeverity());
                    String logText = "[" + time + "] " + prefix + " " + event.getDescription() + "\n";

                    StyleContext sc = StyleContext.getDefaultStyleContext();
                    AttributeSet attrs = sc.addAttribute(SimpleAttributeSet.EMPTY,
                        StyleConstants.Foreground, getSeverityColor(event.getSeverity()));
                    attrs = sc.addAttribute(attrs, StyleConstants.FontFamily, "Microsoft YaHei");
                    attrs = sc.addAttribute(attrs, StyleConstants.FontSize, 12);

                    doc.insertString(doc.getLength(), logText, attrs);
                    
                    logPane.setCaretPosition(doc.getLength());
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    private String getSeverityPrefix(GameEvent.EventSeverity severity) {
        if (severity == GameEvent.EventSeverity.SUCCESS) return "[成功]";
        if (severity == GameEvent.EventSeverity.WARNING) return "[警告]";
        if (severity == GameEvent.EventSeverity.CRITICAL) return "[严重]";
        if (severity == GameEvent.EventSeverity.ERROR) return "[错误]";
        return "[信息]";
    }

    private Color getSeverityColor(GameEvent.EventSeverity severity) {
        if (severity == GameEvent.EventSeverity.SUCCESS) return new Color(46, 139, 87);
        if (severity == GameEvent.EventSeverity.WARNING) return new Color(255, 140, 0);
        if (severity == GameEvent.EventSeverity.CRITICAL) return new Color(220, 20, 60);
        if (severity == GameEvent.EventSeverity.ERROR) return new Color(178, 34, 34);
        return new Color(70, 70, 80);
    }
}
