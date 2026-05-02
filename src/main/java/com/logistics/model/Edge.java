package com.logistics.model;

import java.awt.*;

public class Edge {
    private String id;
    private Node from;
    private Node to;
    private double distance;
    private int capacity;
    private int currentLoad;
    private int buildCost;
    private int maintenanceCost;
    private EdgeStatus status;
    private Color color;

    public enum EdgeStatus {
        NORMAL, BLOCKED, DAMAGED
    }

    public Edge(String id, Node from, Node to) {
        this.id = id;
        this.from = from;
        this.to = to;
        this.distance = calculateDistance(from, to);
        this.capacity = 50;
        this.currentLoad = 0;
        this.buildCost = (int) (distance * 10);
        this.maintenanceCost = (int) (distance * 2);
        this.status = EdgeStatus.NORMAL;
        this.color = new Color(100, 100, 100);
    }

    private double calculateDistance(Node n1, Node n2) {
        double dx = n1.getX() - n2.getX();
        double dy = n1.getY() - n2.getY();
        return Math.sqrt(dx * dx + dy * dy);
    }

    public boolean isOperational() {
        return status == EdgeStatus.NORMAL && 
               from.isOperational() && 
               to.isOperational();
    }

    public Node getOtherNode(Node node) {
        if (node.equals(from)) return to;
        if (node.equals(to)) return from;
        return null;
    }

    public String getId() { return id; }
    public Node getFrom() { return from; }
    public Node getTo() { return to; }
    public double getDistance() { return distance; }
    public int getCapacity() { return capacity; }
    public int getCurrentLoad() { return currentLoad; }
    public void setCurrentLoad(int currentLoad) { this.currentLoad = currentLoad; }
    public int getBuildCost() { return buildCost; }
    public int getMaintenanceCost() { return maintenanceCost; }
    public EdgeStatus getStatus() { return status; }
    public void setStatus(EdgeStatus status) { this.status = status; }
    public Color getColor() { return color; }
    public void setColor(Color color) { this.color = color; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Edge edge = (Edge) o;
        return id.equals(edge.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
