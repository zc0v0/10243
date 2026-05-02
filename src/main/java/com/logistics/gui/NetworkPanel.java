package com.logistics.gui;

import com.logistics.model.*;
import com.logistics.logic.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class NetworkPanel extends JPanel implements MouseListener, MouseMotionListener {
    private GameLogic gameLogic;
    private GameWindow gameWindow;
    private Node selectedNode;
    private Node firstNodeForEdge;
    private ControlPanel.OperationMode operationMode;
    private Point mousePosition;
    private static final int NODE_RADIUS = 20;

    public NetworkPanel(GameLogic gameLogic, GameWindow gameWindow) {
        this.gameLogic = gameLogic;
        this.gameWindow = gameWindow;
        this.operationMode = ControlPanel.OperationMode.SELECT;
        this.selectedNode = null;
        this.firstNodeForEdge = null;
        this.mousePosition = null;

        setBackground(new Color(245, 245, 245));
        addMouseListener(this);
        addMouseMotionListener(this);
        setPreferredSize(new Dimension(800, 600));
    }

    public void setGameLogic(GameLogic gameLogic) {
        this.gameLogic = gameLogic;
        this.selectedNode = null;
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

        drawGrid(g2d);
        drawEdges(g2d);
        drawNodes(g2d);
        drawSelectionIndicator(g2d);
        drawEdgePreview(g2d);
    }

    private void drawGrid(Graphics2D g2d) {
        g2d.setColor(new Color(230, 230, 230));
        g2d.setStroke(new BasicStroke(1));
        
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
            g2d.setColor(new Color(100, 100, 100));
            g2d.setStroke(new BasicStroke(2));
        } else {
            g2d.setColor(new Color(200, 50, 50));
            g2d.setStroke(new BasicStroke(2, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{10, 5}, 0));
        }

        g2d.drawLine(x1, y1, x2, y2);

        drawEdgeInfo(g2d, edge, x1, y1, x2, y2);
    }

    private void drawEdgeInfo(Graphics2D g2d, Edge edge, int x1, int y1, int x2, int y2) {
        int midX = (x1 + x2) / 2;
        int midY = (y1 + y2) / 2;

        String info = String.format("%.0f", edge.getDistance());
        
        g2d.setColor(Color.WHITE);
        g2d.fillRect(midX - 15, midY - 10, 30, 20);
        
        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("Dialog", Font.PLAIN, 12));
        g2d.drawString(info, midX - 10, midY + 5);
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
        
        Color baseColor = node.getColor();
        
        if (!node.isOperational()) {
            baseColor = new Color(150, 150, 150);
        }

        if (node.getType() == Node.NodeType.HUB) {
            g2d.setColor(baseColor);
            g2d.setStroke(new BasicStroke(2));
            
            int[] xPoints = {x, x + NODE_RADIUS, x, x - NODE_RADIUS};
            int[] yPoints = {y - NODE_RADIUS, y, y + NODE_RADIUS, y};
            g2d.fillPolygon(xPoints, yPoints, 4);
            g2d.setColor(baseColor.darker());
            g2d.drawPolygon(xPoints, yPoints, 4);
        } else {
            g2d.setColor(baseColor);
            g2d.fillOval(x - NODE_RADIUS, y - NODE_RADIUS, NODE_RADIUS * 2, NODE_RADIUS * 2);
            g2d.setColor(baseColor.darker());
            g2d.setStroke(new BasicStroke(2));
            g2d.drawOval(x - NODE_RADIUS, y - NODE_RADIUS, NODE_RADIUS * 2, NODE_RADIUS * 2);
        }

        drawNodeStatus(g2d, node, x, y);
        drawNodeLabel(g2d, node, x, y);
    }

    private void drawNodeStatus(Graphics2D g2d, Node node, int x, int y) {
        if (!node.isOperational()) {
            g2d.setColor(new Color(255, 0, 0, 100));
            g2d.fillOval(x - NODE_RADIUS, y - NODE_RADIUS, NODE_RADIUS * 2, NODE_RADIUS * 2);
            
            g2d.setColor(Color.RED);
            g2d.setStroke(new BasicStroke(3));
            g2d.drawLine(x - NODE_RADIUS/2, y - NODE_RADIUS/2, x + NODE_RADIUS/2, y + NODE_RADIUS/2);
            g2d.drawLine(x + NODE_RADIUS/2, y - NODE_RADIUS/2, x - NODE_RADIUS/2, y + NODE_RADIUS/2);
        }
    }

    private void drawNodeLabel(Graphics2D g2d, Node node, int x, int y) {
        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("Dialog", Font.BOLD, 12));
        
        FontMetrics fm = g2d.getFontMetrics();
        int textWidth = fm.stringWidth(node.getName());
        
        g2d.drawString(node.getName(), x - textWidth/2, y + NODE_RADIUS + 15);

        String typeLabel = getTypeLabel(node.getType());
        g2d.setFont(new Font("Dialog", Font.PLAIN, 10));
        textWidth = fm.stringWidth(typeLabel);
        g2d.drawString(typeLabel, x - textWidth/2, y);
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
            
            g2d.setColor(new Color(255, 200, 0));
            g2d.setStroke(new BasicStroke(3));
            g2d.drawOval(x - NODE_RADIUS - 5, y - NODE_RADIUS - 5, 
                          NODE_RADIUS * 2 + 10, NODE_RADIUS * 2 + 10);
        }

        if (firstNodeForEdge != null) {
            int x = (int) firstNodeForEdge.getX();
            int y = (int) firstNodeForEdge.getY();
            
            g2d.setColor(new Color(0, 150, 255));
            g2d.setStroke(new BasicStroke(3));
            g2d.drawOval(x - NODE_RADIUS - 5, y - NODE_RADIUS - 5,
                          NODE_RADIUS * 2 + 10, NODE_RADIUS * 2 + 10);
        }
    }

    private void drawEdgePreview(Graphics2D g2d) {
        if (operationMode == ControlPanel.OperationMode.ADD_EDGE &&
            firstNodeForEdge != null && mousePosition != null) {
            int x1 = (int) firstNodeForEdge.getX();
            int y1 = (int) firstNodeForEdge.getY();
            
            g2d.setColor(new Color(100, 100, 100, 150));
            g2d.setStroke(new BasicStroke(2, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{5, 5}, 0));
            g2d.drawLine(x1, y1, mousePosition.x, mousePosition.y);
        }
    }

    private Node findNodeAtPosition(int x, int y) {
        NetworkManager nm = gameLogic.getNetworkManager();
        for (Node node : nm.getAllNodes()) {
            double dx = node.getX() - x;
            double dy = node.getY() - y;
            double distance = Math.sqrt(dx * dx + dy * dy);
            if (distance <= NODE_RADIUS) {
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
                "选中节点: " + clickedNode.getName(),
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
        
        String name = JOptionPane.showInputDialog(this, 
            "请输入" + typeName + "名称:", 
            typeName + (gameLogic.getNetworkManager().getNodeCount() + 1));
        
        if (name != null && !name.trim().isEmpty()) {
            Node newNode = gameLogic.addNode(name, x, y, type);
            if (newNode != null) {
                gameWindow.getEventManager().fireEvent(
                    NodeEvent.createBuiltEvent(newNode, newNode.getBuildCost()));
            } else {
                JOptionPane.showMessageDialog(this, "资金不足！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void handleAddEdge(Node clickedNode, int x, int y) {
        if (firstNodeForEdge == null) {
            if (clickedNode != null) {
                firstNodeForEdge = clickedNode;
            }
        } else {
            if (clickedNode != null && !clickedNode.equals(firstNodeForEdge)) {
                Edge newEdge = gameLogic.addEdge(firstNodeForEdge, clickedNode);
                if (newEdge != null) {
                    gameWindow.getEventManager().fireEvent(
                        EdgeEvent.createBuiltEvent(newEdge, newEdge.getBuildCost()));
                } else if (gameLogic.getNetworkManager().edgeExists(firstNodeForEdge, clickedNode)) {
                    JOptionPane.showMessageDialog(this, "连接已存在！", "提示", JOptionPane.WARNING_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "资金不足！", "错误", JOptionPane.ERROR_MESSAGE);
                }
            }
            firstNodeForEdge = null;
        }
    }

    private void handleDelete(Node clickedNode) {
        if (clickedNode != null) {
            int result = JOptionPane.showConfirmDialog(this,
                "确定要删除节点 " + clickedNode.getName() + " 及其所有连接吗？",
                "确认删除",
                JOptionPane.YES_NO_OPTION);
            
            if (result == JOptionPane.YES_OPTION) {
                gameWindow.getEventManager().fireEvent(
                    NodeEvent.createRemovedEvent(clickedNode));
                gameLogic.removeNode(clickedNode);
                selectedNode = null;
            }
        }
    }

    private void handleRepair(Node clickedNode) {
        if (clickedNode != null && !clickedNode.isOperational()) {
            int repairCost = clickedNode.getBuildCost() / 2;
            int result = JOptionPane.showConfirmDialog(this,
                "修复节点 " + clickedNode.getName() + " 需要花费 " + repairCost + "，确定修复吗？",
                "确认修复",
                JOptionPane.YES_NO_OPTION);
            
            if (result == JOptionPane.YES_OPTION) {
                boolean success = gameLogic.repairNode(clickedNode);
                if (success) {
                    gameWindow.getEventManager().fireEvent(
                        NodeEvent.createRestoredEvent(clickedNode, repairCost));
                } else {
                    JOptionPane.showMessageDialog(this, "资金不足！", "错误", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }

    @Override
    public void mousePressed(MouseEvent e) {}
    @Override
    public void mouseReleased(MouseEvent e) {}
    @Override
    public void mouseEntered(MouseEvent e) {}
    @Override
    public void mouseExited(MouseEvent e) {}

    @Override
    public void mouseDragged(MouseEvent e) {
        mousePosition = e.getPoint();
        repaint();
    }

    @Override
    public void mouseMoved(MouseEvent e) {
        mousePosition = e.getPoint();
        repaint();
    }

    public Node getSelectedNode() {
        return selectedNode;
    }
}
