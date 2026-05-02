package com.logistics.logic;

import com.logistics.model.Edge;
import com.logistics.model.Node;

import java.util.*;

public class NetworkManager {
    private Map<String, Node> nodes;
    private Map<String, Edge> edges;
    private int nodeCounter;
    private int edgeCounter;

    public NetworkManager() {
        this.nodes = new HashMap<>();
        this.edges = new HashMap<>();
        this.nodeCounter = 0;
        this.edgeCounter = 0;
    }

    public Node addNode(String name, double x, double y, Node.NodeType type) {
        String id = "N" + (++nodeCounter);
        Node node = new Node(id, name, x, y, type);
        nodes.put(id, node);
        return node;
    }

    public void removeNode(Node node) {
        List<Edge> edgesToRemove = new ArrayList<>(node.getEdges());
        for (Edge edge : edgesToRemove) {
            removeEdge(edge);
        }
        nodes.remove(node.getId());
    }

    public Edge addEdge(Node from, Node to) {
        if (from.equals(to)) return null;
        if (nodes.containsKey(from.getId()) && nodes.containsKey(to.getId())) {
            if (edgeExists(from, to)) return null;
            
            String id = "E" + (++edgeCounter);
            Edge edge = new Edge(id, from, to);
            edges.put(id, edge);
            from.addEdge(edge);
            to.addEdge(edge);
            return edge;
        }
        return null;
    }

    public void removeEdge(Edge edge) {
        edge.getFrom().removeEdge(edge);
        edge.getTo().removeEdge(edge);
        edges.remove(edge.getId());
    }

    public boolean edgeExists(Node from, Node to) {
        for (Edge edge : edges.values()) {
            if ((edge.getFrom().equals(from) && edge.getTo().equals(to)) ||
                (edge.getFrom().equals(to) && edge.getTo().equals(from))) {
                return true;
            }
        }
        return false;
    }

    public Node getNodeById(String id) {
        return nodes.get(id);
    }

    public Edge getEdgeById(String id) {
        return edges.get(id);
    }

    public Collection<Node> getAllNodes() {
        return nodes.values();
    }

    public Collection<Edge> getAllEdges() {
        return edges.values();
    }

    public List<Node> getOperationalNodes() {
        List<Node> operational = new ArrayList<>();
        for (Node node : nodes.values()) {
            if (node.isOperational()) {
                operational.add(node);
            }
        }
        return operational;
    }

    public List<Edge> getOperationalEdges() {
        List<Edge> operational = new ArrayList<>();
        for (Edge edge : edges.values()) {
            if (edge.isOperational()) {
                operational.add(edge);
            }
        }
        return operational;
    }

    public List<Node> getNeighbors(Node node) {
        List<Node> neighbors = new ArrayList<>();
        for (Edge edge : node.getEdges()) {
            if (edge.isOperational()) {
                Node neighbor = edge.getOtherNode(node);
                if (neighbor.isOperational()) {
                    neighbors.add(neighbor);
                }
            }
        }
        return neighbors;
    }

    public Edge getEdgeBetween(Node from, Node to) {
        for (Edge edge : edges.values()) {
            if ((edge.getFrom().equals(from) && edge.getTo().equals(to)) ||
                (edge.getFrom().equals(to) && edge.getTo().equals(from))) {
                return edge;
            }
        }
        return null;
    }

    public void blockNode(Node node) {
        node.setStatus(Node.NodeStatus.BLOCKED);
    }

    public void damageNode(Node node) {
        node.setStatus(Node.NodeStatus.DAMAGED);
    }

    public void restoreNode(Node node) {
        node.setStatus(Node.NodeStatus.NORMAL);
    }

    public void blockEdge(Edge edge) {
        edge.setStatus(Edge.EdgeStatus.BLOCKED);
    }

    public void damageEdge(Edge edge) {
        edge.setStatus(Edge.EdgeStatus.DAMAGED);
    }

    public void restoreEdge(Edge edge) {
        edge.setStatus(Edge.EdgeStatus.NORMAL);
    }

    public int getNodeCount() {
        return nodes.size();
    }

    public int getEdgeCount() {
        return edges.size();
    }
}
