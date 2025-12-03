package astar;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.PriorityQueue;

public class AStarSearch {

    @FunctionalInterface
    public interface HeuristicFunction {
        double calculate(Node n1, Node n2);
    }
    
    public static class Metrics {
        public long timeTaken;
        public int nodesExpanded;
        public double pathCost; 

        @Override
        public String toString() {
            return String.format("Time: %d ms, Nodes Expanded: %d, Path Cost: %.2f", 
                                 timeTaken, nodesExpanded, pathCost);
        }
    }
    
    // --- NEW RESULT CLASS ---
    public static class Result {
        public Metrics metrics;
        public List<Node> path;
        
        public Result(Metrics metrics, List<Node> path) {
            this.metrics = metrics;
            this.path = path;
        }
    }
    // --- END NEW RESULT CLASS ---

    // Updated to return the Result object
    public static Result findPath(GridMap map, Node start, Node goal, HeuristicFunction heuristic) {
        // Reset G-scores for the start node and initialize Open Set
        start.g = 0;
        
        Metrics metrics = new Metrics();
        metrics.nodesExpanded = 0;
        
        PriorityQueue<Node> openSet = new PriorityQueue<>();
        HashSet<Node> closedSet = new HashSet<>();

        start.g = 0;
        start.h = heuristic.calculate(start, goal);
        start.calculateF();
        openSet.add(start);

        long startTime = System.nanoTime();

        while (!openSet.isEmpty()) {
            Node current = openSet.poll();
            metrics.nodesExpanded++;
            
            if (current.equals(goal)) {
                long endTime = System.nanoTime();
                
                metrics.timeTaken = (endTime - startTime) / 1_000_000; 
                metrics.pathCost = current.g;
                
                List<Node> path = reconstructPath(current);
                
                return new Result(metrics, path);
            }

            closedSet.add(current);

            for (Node neighbor : map.getNeighbors(current)) {
                if (closedSet.contains(neighbor)) {
                    continue;
                }
                
                // Edge weight: 1.0 for cardinal, sqrt(2) for diagonal
                double edgeWeight = (current.x != neighbor.x && current.y != neighbor.y) ? Math.sqrt(2) : 1.0;
                double tentativeGScore = current.g + edgeWeight;

                if (tentativeGScore < neighbor.g) {
                    // Update path
                    neighbor.parent = current;
                    neighbor.g = tentativeGScore;
                    neighbor.h = heuristic.calculate(neighbor, goal);
                    neighbor.calculateF();

                    if (!openSet.contains(neighbor)) {
                        openSet.add(neighbor);
                    }
                }
            }
        }

        long endTime = System.nanoTime();
        metrics.timeTaken = (endTime - startTime) / 1_000_000;
        metrics.pathCost = -1; // Path not found
        return new Result(metrics, null);
    }
    
    // Helper method to trace the path back from the goal node
    private static List<Node> reconstructPath(Node current) {
        List<Node> path = new ArrayList<>();
        while (current != null) {
            path.add(current);
            current = current.parent;
        }
        Collections.reverse(path);
        return path;
    }
}