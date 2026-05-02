package com.logistics.model;

import java.util.ArrayList;
import java.util.List;

public class Route {
    private String id;
    private Node origin;
    private Node destination;
    private List<Node> nodes;
    private List<Edge> edges;
    private double totalDistance;
    private int totalCost;
    private boolean active;

    public Route(String id, Node origin, Node destination) {
        this.id = id;
        this.origin = origin;
        this.destination = destination;
        this.nodes = new ArrayList<>();
        this.edges = new ArrayList<>();
        this.totalDistance = 0;
        this.totalCost = 0;
        this.active = true;
    }

    public void addNode(Node node) {
        nodes.add(node);
    }

    public void addEdge(Edge edge) {
        edges.add(edge);
        totalDistance += edge.getDistance();
        totalCost += edge.getBuildCost();
    }

    public boolean isValid() {
        if (nodes.size() < 2) return false;
        if (!nodes.get(0).equals(origin)) return false;
        if (!nodes.get(nodes.size() - 1).equals(destination)) return false;
        
        for (Node node : nodes) {
            if (!node.isOperational()) return false;
        }
        
        for (Edge edge : edges) {
            if (!edge.isOperational()) return false;
        }
        
        return true;
    }

    public String getId() { return id; }
    public Node getOrigin() { return origin; }
    public Node getDestination() { return destination; }
    public List<Node> getNodes() { return nodes; }
    public List<Edge> getEdges() { return edges; }
    public double getTotalDistance() { return totalDistance; }
    public int getTotalCost() { return totalCost; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
