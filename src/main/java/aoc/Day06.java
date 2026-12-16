package aoc;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

class Graph {
    List<Node> corners;
    Map<Integer, Node> nodes;
    Node[][] grid;

    Graph(List<String> input){
        nodes = new HashMap<>();
        corners = new ArrayList<>();

        // first pass: create nodes
        for (var l : input){
            var id = Integer.parseInt(l.substring(0, l.indexOf('-'))) - 1;
            if (!nodes.containsKey(id)) nodes.put(id, new Node(id));

            var targets = l.substring(l.indexOf('-')+1).split(",");
            for (var t : targets){
                var tIndex = Integer.parseInt(t) - 1;
                if (!nodes.containsKey(tIndex)) nodes.put(tIndex, new Node(tIndex));
            }
        }

        // second pass: create bidirectional connections
        for (var l : input){
            var id = Integer.parseInt(l.substring(0, l.indexOf('-'))) - 1;
            var targets = l.substring(l.indexOf('-')+1).split(",");

            for (var t : targets){
                var tIndex = Integer.parseInt(t) - 1;
                nodes.get(id).addNeighbor(nodes.get(tIndex));
                nodes.get(tIndex).addNeighbor(nodes.get(id));
            }
        }

        // third pass: find corners
        for (var n : nodes.values()) {
            if (n.nbNeighbors() == 2) corners.add(n);
        }
        assert corners.size() == 4;
    }

    void constructGrid() {
        var gridSize = (int) Math.sqrt(nodes.size());
        grid = new Node[gridSize][gridSize];

        grid[0][0] = corners.getFirst();
        var n = grid[0][0].links.toArray();
        grid[0][1] = (Node) n[0];
        grid[1][0] = (Node) n[1];

        // construct borders: can be found by number of neighbors
        for (int i = 1; i < gridSize-1; i++) {
            int finalI = i-1;
            grid[0][i+1] = grid[0][i].links.stream().filter(node -> node.nbNeighbors() < 4 && node != grid[0][finalI]).findFirst().orElseThrow();
        }
        grid[1][gridSize-1] = grid[0][gridSize-1].links.stream().filter(node -> node != grid[0][gridSize-2]).findFirst().orElseThrow();
        for (int i = 1; i < gridSize-1; i++) {
            int finalI = i-1;
            grid[i+1][0] = grid[i][0].links.stream().filter(node -> node.nbNeighbors() < 4 && node != grid[finalI][0]).findFirst().orElseThrow();
            grid[i+1][gridSize-1] = grid[i][gridSize-1].links.stream().filter(node -> node.nbNeighbors() < 4 && node != grid[finalI][gridSize-1]).findFirst().orElseThrow();
        }

        grid[gridSize-1][1] = grid[gridSize-1][0].links.stream().filter(node -> node != grid[gridSize-2][0]).findFirst().orElseThrow();
        for (int i = 1; i < gridSize-2; i++) {
            int finalI = i-1;
            grid[gridSize-1][i+1] = grid[gridSize-1][i].links.stream().filter(node -> node.nbNeighbors() < 4 && node != grid[gridSize-1][finalI]).findFirst().orElseThrow();
        }

        // construct the rest of the grid: they are fully constrained by the neighbors
        for (int i = 1; i < gridSize-1; i++) {
            for (int j = 1; j < gridSize-1; j++) {
                var intersect = new HashSet<Node>(grid[i][j-1].links);
                intersect.retainAll(grid[i-1][j].links);
                int fi = i;
                int fj = j;
                grid[i][j] = intersect.stream().filter(node -> node != grid[fi-1][fj-1]).findFirst().orElseThrow();
            }
        }

        // apply coordinates to nodes
        for (int i = 0; i < gridSize; i++) {
            for (int j = 0; j < gridSize; j++) {
                grid[i][j].setCoordinates(i, j);
            }
        }
    }
}

class Node {
    Set<Node> links;
    int id;
    int x;
    int y;

    Node(int id){
        this.id = id;
        links = new HashSet<>();
    }

    int nbNeighbors(){
        return links.size();
    }

    void addNeighbor(Node node){
        links.add(node);
    }

    void setCoordinates(int x, int y){
        this.x = x; this.y = y;
    }

    Vector vectorToNode(Node other){
        return new Vector(other.x - x, other.y - y);
    }
}

class Vector {
    int dx;
    int dy;

    Vector(int dx, int dy){
        this.dx = dx;
        this.dy = dy;
    }

    Vector diff(Vector other){
        return new Vector(other.dx - dx, other.dy - dy);
    }

    @Override
    public String toString() {
        return "Vector("+dx+","+dy+")";
    }
}

public class Day06 {

    public final static Path INPUT_FILE_NAME = Path.of("inputs/Day06.txt");

    public static void main(String[] args) {
        System.out.println("Solving Day 06");

        try {
            var input = Files.readAllLines(INPUT_FILE_NAME);

            var g = new Graph(input);
            g.constructGrid();

            IO.println("Center ID: "+  (g.grid[g.grid.length/2][g.grid.length/2].id+1));
            IO.println();


            IO.println("Coordinates of light with ID 1: " + g.nodes.get(0).x + "," + g.nodes.get(0).y);
            IO.println("Coordinates of light with ID 2: " + g.nodes.get(1).x + "," + g.nodes.get(1).y);
            IO.println("Coordinates of light with ID 3: " + g.nodes.get(2).x + "," + g.nodes.get(2).y);
            IO.println();

            IO.println("Vector 1 -> 2: " + g.nodes.get(0).vectorToNode(g.nodes.get(1)));
            IO.println("Vector 1 -> 3: " + g.nodes.get(0).vectorToNode(g.nodes.get(2)));
            IO.println("Vector 2 -> 3: " + g.nodes.get(1).vectorToNode(g.nodes.get(2)));
            var v = g.nodes.get(0).vectorToNode(g.nodes.get(2025));
            IO.println("Vector 1 -> 2026: " + v);
            IO.println();

            IO.println("Expected:");
            IO.println("Vector 1 -> 2: " + (new Vector(47,30)).diff(new Vector(29,59)));
            IO.println("Vector 1 -> 3: " + (new Vector(47,30)).diff(new Vector(56,35)));
            IO.println("Vector 2 -> 3: " + (new Vector(29,59)).diff(new Vector(56,35)));
            IO.println();

            IO.println("Original Coordinates of light with ID 2026: " + g.nodes.get(2025).x + "," + g.nodes.get(2025).y);
            IO.println("Updated Coordinates of light with ID 2026: " + (47 + v.dy) + "," + (30 + v.dx));

        } catch (IOException e) {
            IO.println("File not found.");
        }
    }
}
