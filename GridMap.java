package astar;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.HashSet; // Added for printMap

public class GridMap {
    public final int size;
    private final Node[][] grid;

    public GridMap(int size) {
        this.size = size;
        this.grid = new Node[size][size];
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                grid[i][j] = new Node(i, j);
            }
        }
    }

    public Node getNode(int x, int y) {
        if (x >= 0 && x < size && y >= 0 && y < size) {
            return grid[x][y];
        }
        return null;
    }

    public void generateObstacles(double density, Node start, Node goal) {
        Random rand = new Random();
        int totalCells = size * size;
        int numObstacles = (int) (totalCells * density);
        
        for (int i = 0; i < numObstacles; i++) {
            int x = rand.nextInt(size);
            int y = rand.nextInt(size);
            Node n = grid[x][y];
            
            if (n.equals(start) || n.equals(goal)) {
                i--; // Skip this iteration and try again
                continue;
            }
            n.isObstacle = true;
        }
    }

    public List<Node> getNeighbors(Node current) {
        List<Node> neighbors = new ArrayList<>();
        int[] dx = {-1, 0, 1, -1, 1, -1, 0, 1};
        int[] dy = {-1, -1, -1, 0, 0, 1, 1, 1};

        for (int i = 0; i < 8; i++) {
            int newX = current.x + dx[i];
            int newY = current.y + dy[i];

            Node neighbor = getNode(newX, newY);
            if (neighbor != null && !neighbor.isObstacle) {
                neighbors.add(neighbor);
            }
        }
        return neighbors;
    }

    // --- NEW VISUALIZATION METHOD ---
    public void printMap(Node start, Node goal, List<Node> path) {
        // Create a Set for fast path lookup
        Set<Node> pathSet = new HashSet<>();
        if (path != null) {
            pathSet.addAll(path);
        }

        System.out.println("\n--- Grid Map Visualization (S=Start, G=Goal, #=Obstacle, *=Path) ---");
        // Print coordinates for a large grid, or simplify for a small demo
        int printSize = Math.min(size, 50); // Limit output size for console readability
        
        for (int i = 0; i < printSize; i++) {
            for (int j = 0; j < printSize; j++) {
                Node n = grid[i][j];
                
                if (n.equals(start)) {
                    System.out.print(" S "); // Start Node
                } else if (n.equals(goal)) {
                    System.out.print(" G "); // Goal Node
                } else if (n.isObstacle) {
                    System.out.print(" # "); // Obstacle
                } else if (pathSet.contains(n)) {
                    System.out.print(" * "); // Path Node
                } else {
                    System.out.print(" . "); // Empty Space
                }
            }
            System.out.println();
        }
        if (size > printSize) {
             System.out.println("... Grid truncated for console output (Size was " + size + "x" + size + ")");
        }
        System.out.println("-------------------------------------------------------------------------");
    }
}