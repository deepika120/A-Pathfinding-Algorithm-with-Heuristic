package astar;

public class Heuristic {
    
    // Heuristic 1: Manhattan Distance
    public static double manhattan(Node n1, Node n2) {
        return Math.abs(n1.x - n2.x) + Math.abs(n1.y - n2.y);
    }

    // Heuristic 2: Euclidean Distance
    public static double euclidean(Node n1, Node n2) {
        double dx = n1.x - n2.x;
        double dy = n1.y - n2.y;
        return Math.sqrt(dx * dx + dy * dy);
    }
    
    // Heuristic 3: Chebyshev Distance (Custom)
    public static double chebyshev(Node n1, Node n2) {
        return Math.max(Math.abs(n1.x - n2.x), Math.abs(n1.y - n2.y));
    }
}