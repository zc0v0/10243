package com.logistics.model;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class Node {
    private String id;
    private String name;
    private double x;
    private double y;
    private NodeType type;
    private NodeStatus status;
    private int capacity;
    private int currentLoad;
    private int buildCost;
    private int maintenanceCost;
    private List<Edge> edges;
    private Color color;

    public enum NodeType {
        PRODUCER, CONSUMER, HUB
    }

    public enum NodeStatus {
        NORMAL, BLOCKED, DAMAGED
    }

    public Node(String id, String name, double x, double y, NodeType type) {
        this.id = id;
        this.name = name;
        this.x = x;
        this.y = y;
        this.type = type;
        this.status = NodeStatus.NORMAL;
        this.capacity = type == NodeType.HUB ? 100 : 50;
        this.currentLoad = 0;
        this.buildCost = type == NodeType.HUB ? 500 : 200;
        this.maintenanceCost = type == NodeType.HUB ? 50 : 20;
        this.edges = new ArrayList<>();
        this.color = getDefaultColor();
    }

    private Color getDefaultColor() {
        switch (type) {
            case PRODUCER: return new Color(34, 139, 34);
            case CONSUMER: return new Color(70, 130, 180);
            case HUB: return new Color(255, 140, 0);
            default: return Color.GRAY;
        }
    }

    public void addEdge(Edge edge) {
        if (!edges.contains(edge)) {
            edges.add(edge);
        }
    }

    public void removeEdge(Edge edge) {
        edges.remove(edge);
    }

    public boolean isOperational() {
        return status == NodeStatus.NORMAL;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public double getX() { return x; }
    public double getY() { return y; }
    public NodeType getType() { return type; }
    public NodeStatus getStatus() { return status; }
    public void setStatus(NodeStatus status) { this.status = status; }
    public int getCapacity() { return capacity; }
    public int getCurrentLoad() { return currentLoad; }
    public void setCurrentLoad(int currentLoad) { this.currentLoad = currentLoad; }
    public int getBuildCost() { return buildCost; }
    public int getMaintenanceCost() { return maintenanceCost; }
    public List<Edge> getEdges() { return edges; }
    public Color getColor() { return color; }
    public void setColor(Color color) { this.color = color; }
    public void setX(double x) { this.x = x; }
    public void setY(double y) { this.y = y; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Node node = (Node) o;
        return id.equals(node.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
