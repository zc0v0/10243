package com.logistics.gui;

import com.logistics.event.*;
import com.logistics.model.*;
import com.logistics.logic.*;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;

public class NetworkPanel extends JPanel implements MouseListener, MouseMotionListener {
    private GameLogic gameLogic;
    private GameWindow gameWindow;
    private Node selectedNode;
    private Node hoveredNode;
    private Node firstNodeForEdge;
    private ControlPanel.OperationMode operationMode;
    private Point mousePosition;
    
    private static final int NODE_RADIUS = 22;
    private static final Color GRID_COLOR = new Color(228, 228, 228);
    private static final Color BACKGROUND_COLOR = new Color(248, 248, 250);

    public NetworkPanel(GameLogic gameLogic, GameWindow gameWindow) {
        this.gameLogic = gameLogic;
        this.gameWindow = gameWindow;
        this.operationMode = ControlPanel.OperationMode.SELECT;
        this.selectedNode = null;
        this.hoveredNode = null;
        this.firstNodeForEdge = null;
        this.mousePosition = null;

        setBackground(BACKGROUND_COLOR);
        addMouseListener(this);
        addMouseMotionListener(this);
        setPreferredSize(new Dimension(800, 600));
        setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    public void setGameLogic(GameLogic gameLogic) {
        this.gameLogic = gameLogic;
        this.selectedNode = null;
        this.hoveredNode = null;
        this.firstNodeForEdge = null;
        repaint();
    }

    public void setOperationMode(ControlPanel.OperationMode mode) {
        this.operationMode = mode;
        this.firstNodeForEdge = null;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        drawBackground(g2d);
        drawGrid(g2d);
        drawEdges(g2d);
        drawEdgePreview(g2d);
        drawNodes(g2d);
        drawSelectionIndicator(g2d);
    }

    private void drawBackground(Graphics2D g2d) {
        int width = getWidth();
        int height = getHeight();
        
        GradientPaint gradient = new GradientPaint(
            0, 0, new Color(250, 250, 252),
            width, height, new Color(240, 240, 245)
        );
        g2d.setPaint(gradient);
        g2d.fillRect(0, 0, width, height);
    }

    private void drawGrid(Graphics2D g2d) {
        g2d.setColor(GRID_COLOR);
        g2d.setStroke(new BasicStroke(0.5f));
        
        int gridSize = 50;
        for (int x = 0; x < getWidth(); x += gridSize) {
            g2d.drawLine(x, 0, x, getHeight());
        }
        for (int y = 0; y < getHeight(); y += gridSize) {
            g2d.drawLine(0, y, getWidth(), y);
        }
    }

    private void drawEdges(Graphics2D g2d) {
        NetworkManager nm = gameLogic.getNetworkManager();
        for (Edge edge : nm.getAllEdges()) {
            drawEdge(g2d, edge);
        }
    }

    private void drawEdge(Graphics2D g2d, Edge edge) {
        Node from = edge.getFrom();
        Node to = edge.getTo();
        
        int x1 = (int) from.getX();
        int y1 = (int) from.getY();
        int x2 = (int) to.getX();
        int y2 = (int) to.getY();

        if (edge.isOperational()) {
            drawShadowLine(g2d, x1, y1, x2, y2);
            
            GradientPaint gradient = new GradientPaint(
                x1, y1, new Color(120, 120, 130),
                x2, y2, new Color(80, 80, 90)
            );
            g2d.setPaint(gradient);
            g2d.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2d.drawLine(x1, y1, x2, y2);
        } else {
            g2d.setColor(new Color(220, 80, 80));
            g2d.setStroke(new BasicStroke(3, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 
                0, new float[]{12, 6}, 0));
            g2d.drawLine(x1, y1, x2, y2);
        }

        drawEdgeInfo(g2d, edge, x1, y1, x2, y2);
    }

    private void drawShadowLine(Graphics2D g2d, int x1, int y1, int x2, int y2) {
        g2d.setColor(new Color(0, 0, 0, 30));
        g2d.setStroke(new BasicStroke(5, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2d.drawLine(x1 + 2, y1 + 2, x2 + 2, y2 + 2);
    }

    private void drawEdgeInfo(Graphics2D g2d, Edge edge, int x1, int y1, int x2, int y2) {
        int midX = (x1 + x2) / 2;
        int midY = (y1 + y2) / 2;

        String distanceText = String.format("%.0f", edge.getDistance());
        
        Font font = new Font("Microsoft YaHei", Font.BOLD, 11);
        FontMetrics fm = g2d.getFontMetrics(font);
        int textWidth = fm.stringWidth(distanceText);
        int textHeight = fm.getHeight();

        int boxWidth = textWidth + 16;
        int boxHeight = textHeight + 6;
        int boxX = midX - boxWidth / 2;
        int boxY = midY - boxHeight / 2;

        RoundRectangle2D box = new RoundRectangle2D.Double(boxX, boxY, boxWidth, boxHeight, 8, 8);
        
        g2d.setColor(new Color(255, 255, 255, 230));
        g2d.fill(box);
        
        g2d.setColor(new Color(180, 180, 190));
        g2d.setStroke(new BasicStroke(1));
        g2d.draw(box);

        g2d.setColor(new Color(70, 70, 80));
        g2d.setFont(font);
        g2d.drawString(distanceText, midX - textWidth / 2, midY + textHeight / 4);
    }

    private void drawNodes(Graphics2D g2d) {
        NetworkManager nm = gameLogic.getNetworkManager();
        for (Node node : nm.getAllNodes()) {
            drawNode(g2d, node);
        }
    }

    private void drawNode(Graphics2D g2d, Node node) {
        int x = (int) node.getX();
        int y = (int) node.getY();
        
        boolean isHovered = node.equals(hoveredNode);
        boolean isSelected = node.equals(selectedNode);
        boolean isFirstEdge = node.equals(firstNodeForEdge);

        Color baseColor = node.getColor();
        
        if (!node.isOperational()) {
            baseColor = new Color(160, 160, 170);
        }

        int effectiveRadius = NODE_RADIUS;
        if (isHovered || isSelected || isFirstEdge) {
            effectiveRadius = NODE_RADIUS + 3;
        }

        drawNodeShadow(g2d, x, y, effectiveRadius);

        if (node.getType() == Node.NodeType.HUB) {
            drawHubNode(g2d, node, x, y, effectiveRadius, baseColor, isHovered, isSelected, isFirstEdge);
        } else {
            drawRoundNode(g2d, node, x, y, effectiveRadius, baseColor, isHovered, isSelected, isFirstEdge);
        }

        drawNodeLabel(g2d, node, x, y, effectiveRadius);
    }

    private void drawNodeShadow(Graphics2D g2d, int x, int y, int radius) {
        int shadowOffset = 3;
        int shadowRadius = radius + 2;
        
        Ellipse2D shadow = new Ellipse2D.Double(
            x - shadowRadius + shadowOffset,
            y - shadowRadius + shadowOffset,
            shadowRadius * 2,
            shadowRadius * 2
        );
        
        g2d.setColor(new Color(0, 0, 0, 20));
        g2d.fill(shadow);
    }

    private void drawRoundNode(Graphics2D g2d, Node node, int x, int y, 
                                int radius, Color baseColor,
                                boolean isHovered, boolean isSelected, boolean isFirstEdge) {
        Ellipse2D outer = new Ellipse2D.Double(x - radius, y - radius, radius * 2, radius * 2);
        
        RadialGradientPaint gradient = new RadialGradientPaint(
            x, y, radius,
            new float[]{0.0f, 0.7f, 1.0f},
            new Color[]{
                baseColor.brighter(),
                baseColor,
                baseColor.darker()
            }
        );
        g2d.setPaint(gradient);
        g2d.fill(outer);

        Color borderColor;
        if (isSelected || isFirstEdge) {
            borderColor = new Color(70, 130, 180);
            g2d.setStroke(new BasicStroke(3));
        } else if (isHovered) {
            borderColor = new Color(100, 160, 210);
            g2d.setStroke(new BasicStroke(2));
        } else {
            borderColor = baseColor.darker().darker();
            g2d.setStroke(new BasicStroke(1.5f));
        }
        g2d.setColor(borderColor);
        g2d.draw(outer);

        if (!node.isOperational()) {
            drawDisabledOverlay(g2d, x, y, radius);
        }

        drawInnerHighlight(g2d, x, y, radius);
        drawTypeLabel(g2d, node, x, y);
    }

    private void drawHubNode(Graphics2D g2d, Node node, int x, int y,
                              int radius, Color baseColor,
                              boolean isHovered, boolean isSelected, boolean isFirstEdge) {
        int[] xPoints = {x, x + radius, x, x - radius};
        int[] yPoints = {y - radius, y, y + radius, y};

        Polygon outer = new Polygon(xPoints, yPoints, 4);

        GradientPaint gradient = new GradientPaint(
            x, y - radius, baseColor.brighter(),
            x, y + radius, baseColor.darker()
        );
        g2d.setPaint(gradient);
        g2d.fill(outer);

        Color borderColor;
        if (isSelected || isFirstEdge) {
            borderColor = new Color(70, 130, 180);
            g2d.setStroke(new BasicStroke(3));
        } else if (isHovered) {
            borderColor = new Color(100, 160, 210);
            g2d.setStroke(new BasicStroke(2));
        } else {
            borderColor = baseColor.darker().darker();
            g2d.setStroke(new BasicStroke(1.5f));
        }
        g2d.setColor(borderColor);
        g2d.draw(outer);

        if (!node.isOperational()) {
            drawDisabledOverlay(g2d, x, y, radius);
        }

        drawTypeLabel(g2d, node, x, y);
    }

    private void drawInnerHighlight(Graphics2D g2d, int x, int y, int radius) {
        int highlightRadius = (int) (radius * 0.7);
        Ellipse2D highlight = new Ellipse2D.Double(
            x - highlightRadius, 
            y - highlightRadius - 2, 
            highlightRadius * 2, 
            highlightRadius
        );
        
        g2d.setColor(new Color(255, 255, 255, 40));
        g2d.fill(highlight);
    }

    private void drawDisabledOverlay(Graphics2D g2d, int x, int y, int radius) {
        Ellipse2D overlay = new Ellipse2D.Double(x - radius, y - radius, radius * 2, radius * 2);
        
        g2d.setColor(new Color(255, 50, 50, 60));
        g2d.fill(overlay);

        g2d.setColor(new Color(220, 50, 50));
        g2d.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        
        int crossSize = radius / 2;
        g2d.drawLine(x - crossSize, y - crossSize, x + crossSize, y + crossSize);
        g2d.drawLine(x + crossSize, y - crossSize, x - crossSize, y + crossSize);
    }

    private void drawTypeLabel(Graphics2D g2d, Node node, int x, int y) {
        String typeLabel = getTypeLabel(node.getType());
        
        Font font = new Font("Microsoft YaHei", Font.BOLD, 14);
        FontMetrics fm = g2d.getFontMetrics(font);
        int textWidth = fm.stringWidth(typeLabel);
        
        g2d.setColor(Color.WHITE);
        g2d.setFont(font);
        g2d.drawString(typeLabel, x - textWidth / 2, y + 5);
    }

    private void drawNodeLabel(Graphics2D g2d, Node node, int x, int y, int radius) {
        String name = node.getName();
        
        Font font = new Font("Microsoft YaHei", Font.PLAIN, 12);
        FontMetrics fm = g2d.getFontMetrics(font);
        int textWidth = fm.stringWidth(name);
        
        int labelY = y + radius + 5 + fm.getHeight();
        
        g2d.setColor(new Color(60, 60, 70));
        g2d.setFont(font);
        g2d.drawString(name, x - textWidth / 2, labelY);

        drawStatusBadge(g2d, node, x, labelY + 5);
    }

    private void drawStatusBadge(Graphics2D g2d, Node node, int x, int y) {
        String statusText;
        Color badgeColor;
        
        if (!node.isOperational()) {
            if (node.getStatus() == Node.NodeStatus.BLOCKED) {
                statusText = "已封锁";
                badgeColor = new Color(255, 150, 50);
            } else {
                statusText = "已损坏";
                badgeColor = new Color(220, 80, 80);
            }

            Font font = new Font("Microsoft YaHei", Font.PLAIN, 10);
            FontMetrics fm = g2d.getFontMetrics(font);
            int textWidth = fm.stringWidth(statusText);
            
            int boxWidth = textWidth + 12;
            int boxHeight = fm.getHeight() + 4;
            int boxX = x - boxWidth / 2;
            int boxY = y - fm.getHeight();

            RoundRectangle2D badge = new RoundRectangle2D.Double(boxX, boxY, boxWidth, boxHeight, 6, 6);
            
            g2d.setColor(badgeColor);
            g2d.fill(badge);
            
            g2d.setColor(Color.WHITE);
            g2d.setFont(font);
            g2d.drawString(statusText, x - textWidth / 2, y - 2);
        }
    }

    private String getTypeLabel(Node.NodeType type) {
        switch (type) {
            case PRODUCER: return "产";
            case CONSUMER: return "消";
            case HUB: return "枢";
            default: return "";
        }
    }

    private void drawSelectionIndicator(Graphics2D g2d) {
        if (selectedNode != null) {
            int x = (int) selectedNode.getX();
            int y = (int) selectedNode.getY();
            
            drawPulsingRing(g2d, x, y, NODE_RADIUS + 8, new Color(255, 200, 0, 150));
        }

        if (firstNodeForEdge != null) {
            int x = (int) firstNodeForEdge.getX();
            int y = (int) firstNodeForEdge.getY();
            
            drawPulsingRing(g2d, x, y, NODE_RADIUS + 8, new Color(0, 150, 255, 150));
        }
    }

    private void drawPulsingRing(Graphics2D g2d, int x, int y, int radius, Color color) {
        Ellipse2D ring = new Ellipse2D.Double(x - radius, y - radius, radius * 2, radius * 2);
        
        g2d.setColor(color);
        g2d.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2d.draw(ring);
    }

    private void drawEdgePreview(Graphics2D g2d) {
        if (operationMode == ControlPanel.OperationMode.ADD_EDGE &&
            firstNodeForEdge != null && mousePosition != null) {
            int x1 = (int) firstNodeForEdge.getX();
            int y1 = (int) firstNodeForEdge.getY();
            
            g2d.setColor(new Color(70, 130, 180, 180));
            g2d.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 
                0, new float[]{8, 4}, 0));
            g2d.drawLine(x1, y1, mousePosition.x, mousePosition.y);

            if (mousePosition != null) {
                Node targetNode = findNodeAtPosition(mousePosition.x, mousePosition.y);
                if (targetNode != null && !targetNode.equals(firstNodeForEdge)) {
                    int tx = (int) targetNode.getX();
                    int ty = (int) targetNode.getY();
                    drawPulsingRing(g2d, tx, ty, NODE_RADIUS + 5, new Color(50, 200, 100, 150));
                }
            }
        }
    }

    private Node findNodeAtPosition(int x, int y) {
        NetworkManager nm = gameLogic.getNetworkManager();
        for (Node node : nm.getAllNodes()) {
            double dx = node.getX() - x;
            double dy = node.getY() - y;
            double distance = Math.sqrt(dx * dx + dy * dy);
            if (distance <= NODE_RADIUS + 5) {
                return node;
            }
        }
        return null;
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        if (gameWindow.isPaused() && gameLogic.isGameOver()) return;

        int x = e.getX();
        int y = e.getY();
        Node clickedNode = findNodeAtPosition(x, y);

        switch (operationMode) {
            case SELECT:
                handleSelectMode(clickedNode);
                break;
            case ADD_PRODUCER:
                handleAddNode(x, y, Node.NodeType.PRODUCER);
                break;
            case ADD_CONSUMER:
                handleAddNode(x, y, Node.NodeType.CONSUMER);
                break;
            case ADD_HUB:
                handleAddNode(x, y, Node.NodeType.HUB);
                break;
            case ADD_EDGE:
                handleAddEdge(clickedNode, x, y);
                break;
            case DELETE:
                handleDelete(clickedNode);
                break;
            case REPAIR:
                handleRepair(clickedNode);
                break;
        }
        repaint();
    }

    private void handleSelectMode(Node clickedNode) {
        selectedNode = clickedNode;
        if (clickedNode != null) {
            gameWindow.getEventManager().fireEvent(new GameEvent(
                "EVT_" + System.currentTimeMillis(),
                GameEvent.EventType.NODE_GENERATED,
                "选中节点: " + clickedNode.getName() + " (类型: " + clickedNode.getType() + ")",
                GameEvent.EventSeverity.INFO
            ) {});
        }
    }

    private void handleAddNode(int x, int y, Node.NodeType type) {
        String typeName = "";
        switch (type) {
            case PRODUCER: typeName = "工厂"; break;
            case CONSUMER: typeName = "商场"; break;
            case HUB: typeName = "枢纽"; break;
        }
        
        String defaultName = typeName + (gameLogic.getNetworkManager().getNodeCount() + 1);
        
        String name = (String) JOptionPane.showInputDialog(this,
            "请输入" + typeName + "名称:",
            "添加" + typeName,
            JOptionPane.PLAIN_MESSAGE,
            null,
            null,
            defaultName);
        
        if (name != null && !name.trim().isEmpty()) {
            Node newNode = gameLogic.addNode(name.trim(), x, y, type);
            if (newNode != null) {
                gameWindow.getEventManager().fireEvent(
                    NodeEvent.createBuiltEvent(newNode, newNode.getBuildCost()));
            } else {
                JOptionPane.showMessageDialog(this, 
                    "资金不足！\n需要: " + (type == Node.NodeType.HUB ? 500 : 200),
                    "操作失败",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void handleAddEdge(Node clickedNode, int x, int y) {
        if (firstNodeForEdge == null) {
            if (clickedNode != null) {
                firstNodeForEdge = clickedNode;
                gameWindow.getEventManager().fireEvent(new GameEvent(
                    "EVT_" + System.currentTimeMillis(),
                    GameEvent.EventType.EDGE_BUILT,
                    "已选择起点: " + clickedNode.getName() + "，请选择终点",
                    GameEvent.EventSeverity.INFO
                ) {});
            } else {
                gameWindow.getEventManager().fireEvent(new GameEvent(
                    "EVT_" + System.currentTimeMillis(),
                    GameEvent.EventType.NODE_GENERATED,
                    "请先点击一个节点作为起点",
                    GameEvent.EventSeverity.WARNING
                ) {});
            }
        } else {
            if (clickedNode != null && !clickedNode.equals(firstNodeForEdge)) {
                if (gameLogic.getNetworkManager().edgeExists(firstNodeForEdge, clickedNode)) {
                    JOptionPane.showMessageDialog(this, 
                        "连接已存在！",
                        "提示",
                        JOptionPane.WARNING_MESSAGE);
                } else {
                    Edge newEdge = gameLogic.addEdge(firstNodeForEdge, clickedNode);
                    if (newEdge != null) {
                        gameWindow.getEventManager().fireEvent(
                            EdgeEvent.createBuiltEvent(newEdge, newEdge.getBuildCost()));
                    } else {
                        JOptionPane.showMessageDialog(this, 
                            "资金不足！\n需要: " + (int)(Math.sqrt(
                                Math.pow(clickedNode.getX() - firstNodeForEdge.getX(), 2) +
                                Math.pow(clickedNode.getY() - firstNodeForEdge.getY(), 2)
                            ) * 10),
                            "操作失败",
                            JOptionPane.ERROR_MESSAGE);
                    }
                }
            } else if (clickedNode == null) {
                gameWindow.getEventManager().fireEvent(new GameEvent(
                    "EVT_" + System.currentTimeMillis(),
                    GameEvent.EventType.NODE_GENERATED,
                    "已取消选择，请重新选择起点",
                    GameEvent.EventSeverity.INFO
                ) {});
            }
            firstNodeForEdge = null;
        }
    }

    private void handleDelete(Node clickedNode) {
        if (clickedNode != null) {
            int result = JOptionPane.showConfirmDialog(this,
                "<html>确定要删除节点 <b>" + clickedNode.getName() + "</b> 及其所有连接吗？<br>" +
                "类型: " + clickedNode.getType() + "</html>",
                "确认删除",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
            
            if (result == JOptionPane.YES_OPTION) {
                gameWindow.getEventManager().fireEvent(
                    NodeEvent.createRemovedEvent(clickedNode));
                gameLogic.removeNode(clickedNode);
                selectedNode = null;
                hoveredNode = null;
            }
        } else {
            gameWindow.getEventManager().fireEvent(new GameEvent(
                "EVT_" + System.currentTimeMillis(),
                GameEvent.EventType.NODE_GENERATED,
                "请点击要删除的节点",
                GameEvent.EventSeverity.WARNING
            ) {});
        }
    }

    private void handleRepair(Node clickedNode) {
        if (clickedNode != null) {
            if (!clickedNode.isOperational()) {
                int repairCost = clickedNode.getBuildCost() / 2;
                int result = JOptionPane.showConfirmDialog(this,
                    "<html>修复节点 <b>" + clickedNode.getName() + "</b><br>" +
                    "当前状态: " + clickedNode.getStatus() + "<br>" +
                    "修复费用: <font color='red'><b>" + repairCost + "</b></font></html>",
                    "确认修复",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE);
                
                if (result == JOptionPane.YES_OPTION) {
                    boolean success = gameLogic.repairNode(clickedNode);
                    if (success) {
                        gameWindow.getEventManager().fireEvent(
                            NodeEvent.createRestoredEvent(clickedNode, repairCost));
                    } else {
                        JOptionPane.showMessageDialog(this, 
                            "资金不足！\n需要: " + repairCost,
                            "操作失败",
                            JOptionPane.ERROR_MESSAGE);
                    }
                }
            } else {
                gameWindow.getEventManager().fireEvent(new GameEvent(
                    "EVT_" + System.currentTimeMillis(),
                    GameEvent.EventType.NODE_GENERATED,
                    "该节点运行正常，无需修复",
                    GameEvent.EventSeverity.INFO
                ) {});
            }
        } else {
            gameWindow.getEventManager().fireEvent(new GameEvent(
                "EVT_" + System.currentTimeMillis(),
                GameEvent.EventType.NODE_GENERATED,
                "请点击需要修复的节点",
                GameEvent.EventSeverity.WARNING
            ) {});
        }
    }

    @Override
    public void mousePressed(MouseEvent e) {}
    @Override
    public void mouseReleased(MouseEvent e) {}
    @Override
    public void mouseEntered(MouseEvent e) {}
    @Override
    public void mouseExited(MouseEvent e) {
        hoveredNode = null;
        repaint();
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        mousePosition = e.getPoint();
        repaint();
    }

    @Override
    public void mouseMoved(MouseEvent e) {
        mousePosition = e.getPoint();
        Node newHovered = findNodeAtPosition(e.getX(), e.getY());
        
        if (newHovered != hoveredNode) {
            hoveredNode = newHovered;
            repaint();
        }
    }

    public Node getSelectedNode() {
        return selectedNode;
    }
}
