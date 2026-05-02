package com.logistics.logic;

import com.logistics.model.Edge;
import com.logistics.model.Node;
import com.logistics.model.Route;

import java.util.*;

public class PathFinder {
    private NetworkManager networkManager;
    private int routeCounter;

    public PathFinder(NetworkManager networkManager) {
        this.networkManager = networkManager;
        this.routeCounter = 0;
    }

    public Route findShortestPath(Node start, Node end) {
        if (!start.isOperational() || !end.isOperational()) {
            return null;
        }

        Map<Node, Double> distances = new HashMap<>();
        Map<Node, Node> previous = new HashMap<>();
        Set<Node> visited = new HashSet<>();
        PriorityQueue<NodeDistance> queue = new PriorityQueue<>();

        for (Node node : networkManager.getAllNodes()) {
            distances.put(node, Double.POSITIVE_INFINITY);
            previous.put(node, null);
        }

        distances.put(start, 0.0);
        queue.add(new NodeDistance(start, 0.0));

        while (!queue.isEmpty()) {
            NodeDistance current = queue.poll();
            Node currentNode = current.node;

            if (currentNode.equals(end)) {
                break;
            }

            if (visited.contains(currentNode)) {
                continue;
            }
            visited.add(currentNode);

            List<Node> neighbors = networkManager.getNeighbors(currentNode);
            for (Node neighbor : neighbors) {
                if (visited.contains(neighbor)) {
                    continue;
                }

                Edge edge = networkManager.getEdgeBetween(currentNode, neighbor);
                if (edge == null || !edge.isOperational()) {
                    continue;
                }

                double newDistance = distances.get(currentNode) + edge.getDistance();
                if (newDistance < distances.get(neighbor)) {
                    distances.put(neighbor, newDistance);
                    previous.put(neighbor, currentNode);
                    queue.add(new NodeDistance(neighbor, newDistance));
                }
            }
        }

        if (distances.get(end) == Double.POSITIVE_INFINITY) {
            return null;
        }

        return buildRoute(start, end, previous);
    }

    private Route buildRoute(Node start, Node end, Map<Node, Node> previous) {
        String id = "R" + (++routeCounter);
        Route route = new Route(id, start, end);

        List<Node> path = new ArrayList<>();
        Node current = end;

        while (current != null) {
            path.add(current);
            current = previous.get(current);
        }

        Collections.reverse(path);

        for (Node node : path) {
            route.addNode(node);
        }

        for (int i = 0; i < path.size() - 1; i++) {
            Edge edge = networkManager.getEdgeBetween(path.get(i), path.get(i + 1));
            if (edge != null) {
                route.addEdge(edge);
            }
        }

        return route;
    }

    public List<Route> findAllPaths(Node start, Node end, int maxPaths) {
        List<Route> allPaths = new ArrayList<>();
        Set<Set<Node>> visitedPaths = new HashSet<>();

        Queue<List<Node>> queue = new LinkedList<>();
        List<Node> initialPath = new ArrayList<>();
        initialPath.add(start);
        queue.add(initialPath);

        while (!queue.isEmpty() && allPaths.size() < maxPaths) {
            List<Node> currentPath = queue.poll();
            Node lastNode = currentPath.get(currentPath.size() - 1);

            if (lastNode.equals(end)) {
                Route route = buildRouteFromPath(currentPath);
                if (route != null) {
                    Set<Node> pathSet = new HashSet<>(currentPath);
                    if (!visitedPaths.contains(pathSet)) {
                        visitedPaths.add(pathSet);
                        allPaths.add(route);
                    }
                }
                continue;
            }

            List<Node> neighbors = networkManager.getNeighbors(lastNode);
            for (Node neighbor : neighbors) {
                if (!currentPath.contains(neighbor)) {
                    List<Node> newPath = new ArrayList<>(currentPath);
                    newPath.add(neighbor);
                    queue.add(newPath);
                }
            }
        }

        allPaths.sort(Comparator.comparingDouble(Route::getTotalDistance));
        return allPaths;
    }

    private Route buildRouteFromPath(List<Node> path) {
        if (path.size() < 2) {
            return null;
        }

        String id = "R" + (++routeCounter);
        Route route = new Route(id, path.get(0), path.get(path.size() - 1));

        for (Node node : path) {
            route.addNode(node);
        }

        for (int i = 0; i < path.size() - 1; i++) {
            Edge edge = networkManager.getEdgeBetween(path.get(i), path.get(i + 1));
            if (edge != null) {
                route.addEdge(edge);
            }
        }

        return route;
    }

    public Route findAlternativePath(Route originalRoute) {
        if (originalRoute == null || originalRoute.getNodes().size() < 2) {
            return null;
        }

        Node start = originalRoute.getOrigin();
        Node end = originalRoute.getDestination();

        Set<Edge> originalEdges = new HashSet<>(originalRoute.getEdges());

        for (Edge edge : originalEdges) {
            if (!edge.isOperational()) {
                continue;
            }

            Edge.EdgeStatus originalStatus = edge.getStatus();
            edge.setStatus(Edge.EdgeStatus.BLOCKED);

            Route alternative = findShortestPath(start, end);

            edge.setStatus(originalStatus);

            if (alternative != null && !alternative.equals(originalRoute)) {
                return alternative;
            }
        }

        return findShortestPath(start, end);
    }

    public int calculateNetworkRedundancy(Node start, Node end) {
        List<Route> allPaths = findAllPaths(start, end, 10);
        return allPaths.size();
    }

    private static class NodeDistance implements Comparable<NodeDistance> {
        Node node;
        double distance;

        NodeDistance(Node node, double distance) {
            this.node = node;
            this.distance = distance;
        }

        @Override
        public int compareTo(NodeDistance other) {
            return Double.compare(this.distance, other.distance);
        }
    }
}
