package astar;
import java.util.Objects;

public class Node implements Comparable<Node> {
    public final int x, y;
    public double g; // Cost from start
    public double h; // Heuristic cost to goal
    public double f; // g + h
    public Node parent;
    public boolean isObstacle;

    public Node(int x, int y) {
        this.x = x;
        this.y = y;
        this.g = Double.MAX_VALUE;
        this.isObstacle = false;
        this.parent = null;
    }

    public void calculateF() {
        this.f = this.g + this.h;
    }

    // Used by the PriorityQueue (Min-Heap) to sort by F-score
    @Override
    public int compareTo(Node other) {
        return Double.compare(this.f, other.f);
    }

    // Required for the HashSet (Closed Set) to correctly identify nodes
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Node node = (Node) o;
        return x == node.x && y == node.y;
    }

    @Override
    public int hashCode() {
        return Objects.hash(x, y);
    }
}