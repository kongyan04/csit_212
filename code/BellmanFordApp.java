import java.util.ArrayList;
import java.util.List;

public class BellmanFordApp {
    private static final int INF = Integer.MAX_VALUE;

    private static class Edge {
        final int u;
        final int v;
        final int weight;

        Edge(int u, int v, int weight) {
            this.u = u;
            this.v = v;
            this.weight = weight;
        }
    }

    public static void main(String[] args) {
        int vertices = 5;
        int source = 0;

        List<Edge> edges = new ArrayList<>();
        edges.add(new Edge(0, 1, 6));
        edges.add(new Edge(0, 2, 7));
        edges.add(new Edge(1, 2, 8));
        edges.add(new Edge(1, 3, 5));
        edges.add(new Edge(1, 4, -4));
        edges.add(new Edge(2, 3, -3));
        edges.add(new Edge(2, 4, 9));
        edges.add(new Edge(3, 1, -2));
        edges.add(new Edge(4, 0, 2));
        edges.add(new Edge(4, 3, 7));

        System.out.println("Bellman-Ford Algorithm");
        System.out.println("Fixed graph with source vertex " + source);
        printGraph(edges);

        int[] distances = new int[vertices];
        boolean success = bellmanFord(vertices, edges, source, distances);

        if (!success) {
            System.out.println("The graph contains a negative-weight cycle reachable from the source.");
            return;
        }

        printResult(source, distances);
    }

    private static boolean bellmanFord(int vertices, List<Edge> edges, int source, int[] distances) {
        initializeSingleSource(distances, source);

        for (int i = 1; i <= vertices - 1; i++) {
            for (Edge edge : edges) {
                relax(edge, distances);
            }
        }

        for (Edge edge : edges) {
            if (distances[edge.u] != INF && distances[edge.v] > distances[edge.u] + edge.weight) {
                return false;
            }
        }

        return true;
    }

    private static void initializeSingleSource(int[] distances, int source) {
        for (int i = 0; i < distances.length; i++) {
            distances[i] = INF;
        }
        distances[source] = 0;
    }

    private static void relax(Edge edge, int[] distances) {
        if (distances[edge.u] == INF) {
            return;
        }

        if (distances[edge.v] > distances[edge.u] + edge.weight) {
            distances[edge.v] = distances[edge.u] + edge.weight;
        }
    }

    private static void printGraph(List<Edge> edges) {
        System.out.println();
        System.out.println("Graph:");
        System.out.println("(0) --6-->  (1)");
        System.out.println("(0) --7-->  (2)");
        System.out.println("(1) --8-->  (2)");
        System.out.println("(1) --5-->  (3)");
        System.out.println("(1) ---4--> (4)");
        System.out.println("(2) ---3--> (3)");
        System.out.println("(2) --9-->  (4)");
        System.out.println("(3) ---2--> (1)");
        System.out.println("(4) --2-->  (0)");
        System.out.println("(4) --7-->  (3)");
        System.out.println();
        System.out.println("Adjacency view:");
        printEdgesFrom(edges, 0);
        printEdgesFrom(edges, 1);
        printEdgesFrom(edges, 2);
        printEdgesFrom(edges, 3);
        printEdgesFrom(edges, 4);
    }

    private static void printEdgesFrom(List<Edge> edges, int start) {
        System.out.print("(" + start + ") -> ");

        boolean first = true;
        for (Edge edge : edges) {
            if (edge.u == start) {
                if (!first) {
                    System.out.print(", ");
                }
                System.out.print("(" + edge.v + ") [" + edge.weight + "]");
                first = false;
            }
        }
        System.out.println();
    }

    private static void printResult(int source, int[] distances) {
        System.out.println();
        System.out.println("Shortest distances from source vertex " + source + ":");
        for (int vertex = 0; vertex < distances.length; vertex++) {
            System.out.print("To " + vertex + ": ");
            if (distances[vertex] == INF) {
                System.out.println("unreachable");
            } else {
                System.out.println(distances[vertex]);
            }
        }
    }
}
