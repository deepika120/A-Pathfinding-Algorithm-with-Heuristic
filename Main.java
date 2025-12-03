package astar;

import java.util.Random;

public class Main {
    
    // Test Configurations
    private static final int[] SIZES = {50, 75, 100};
    private static final double[] DENSITIES = {0.1, 0.2, 0.3}; 
    private static final int TRIALS_PER_CONFIG = 10; 

    // Heuristic Definitions
    private static final Object[][] HEURISTICS = {
        {"Manhattan", (AStarSearch.HeuristicFunction) Heuristic::manhattan},
        {"Euclidean", (AStarSearch.HeuristicFunction) Heuristic::euclidean},
        {"Chebyshev (Custom)", (AStarSearch.HeuristicFunction) Heuristic::chebyshev}
    };

    public static void main(String[] args) {
        Random rand = new Random();
        
        // --- VISUAL DEMONSTRATION RUN ---
        System.out.println("--------------------------------------------------");
        System.out.println("VISUAL DEMONSTRATION: Size 50, Density 0.1, Manhattan Heuristic");

        // 1. Set up a single demonstration map
        GridMap demoMap = new GridMap(50);
        // Using fixed coordinates for a reliable path, or use rand.nextInt(50) for random
        Node demoStart = demoMap.getNode(5, 5); 
        Node demoGoal = demoMap.getNode(45, 45);
        
        demoMap.generateObstacles(0.1, demoStart, demoGoal);

        // 2. Run A* with a chosen heuristic
        AStarSearch.Result demoResult = AStarSearch.findPath(demoMap, demoStart, demoGoal, Heuristic::manhattan);

        // 3. Print the map and metrics
        if (demoResult.path != null) {
            demoMap.printMap(demoStart, demoGoal, demoResult.path);
            System.out.println("Demo Metrics: " + demoResult.metrics);
        } else {
            System.out.println("Demo failed to find a path. Try different start/goal coordinates.");
        }
        System.out.println("--------------------------------------------------");
        // --- END VISUAL DEMONSTRATION RUN ---
        
        
        // --- MAIN TEST HARNESS RUN (Data Collection) ---
        System.out.println("\n--- A* Pathfinding Heuristic Comparison - Test Harness (Averages) ---");
        System.out.printf("%-10s %-8s %-20s %-15s %-15s %s%n", 
                          "Size", "Density", "Heuristic", "Avg. Time (ms)", "Avg. Nodes", "Avg. Path Cost");
        System.out.println("--------------------------------------------------");

        for (int size : SIZES) {
            for (double density : DENSITIES) {
                for (Object[] heuristicConfig : HEURISTICS) {
                    String heuristicName = (String) heuristicConfig[0];
                    AStarSearch.HeuristicFunction heuristic = (AStarSearch.HeuristicFunction) heuristicConfig[1];

                    long totalTime = 0;
                    int totalNodes = 0;
                    double totalCost = 0;
                    int successfulTrials = 0;

                    for (int t = 0; t < TRIALS_PER_CONFIG; t++) {
                        GridMap map = new GridMap(size);
                        
                        // Select random start and goal nodes for each trial
                        Node start = map.getNode(rand.nextInt(size), rand.nextInt(size));
                        Node goal = map.getNode(rand.nextInt(size), rand.nextInt(size));
                        
                        // Generate obstacles for this specific trial
                        map.generateObstacles(density, start, goal);

                        // Run A*
                        AStarSearch.Result result = AStarSearch.findPath(map, start, goal, heuristic);
                        
                        if (result.metrics.pathCost > 0) { 
                            totalTime += result.metrics.timeTaken;
                            totalNodes += result.metrics.nodesExpanded;
                            totalCost += result.metrics.pathCost;
                            successfulTrials++;
                        }
                        
                        // IMPORTANT: After each trial, reset the state (g/h/f/parent) of all nodes 
                        // in the map if you reuse the map object. Since we create a NEW `GridMap` 
                        // object inside the loop, this step is handled automatically.
                    }

                    // Calculate and print Averages
                    if (successfulTrials > 0) {
                        double avgTime = (double) totalTime / successfulTrials;
                        double avgNodes = (double) totalNodes / successfulTrials;
                        double avgCost = totalCost / successfulTrials;
                        
                        System.out.printf("%-10d %-8.1f %-20s %-15.2f %-15.0f %.2f%n", 
                                          size, density, heuristicName, avgTime, avgNodes, avgCost);
                    } else {
                        System.out.printf("%-10d %-8.1f %-20s %-15s %-15s %s%n", 
                                          size, density, heuristicName, "N/A", "N/A", "N/A (No Path)");
                    }
                }
            }
        }
    }
}