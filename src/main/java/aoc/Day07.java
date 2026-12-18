package aoc;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

record AdjacentNode(LocNode node, int dx, int dy, boolean isBetweenLink){

}

class LocNode {
    String id;
    Set<AdjacentNode> adjacent;
    boolean solved;
    int x;
    int y;

    public LocNode(String id, boolean solved, int x, int y) {
        this.id = id;
        this.solved = solved;
        this.x = x;
        this.y = y;
        this.adjacent = new HashSet<>();
    }

    void solvePosition(Map<String, LocNode> graph, Set<LocNode> visited){
        if(!visited.add(this) || solved) return;

        for(var a : adjacent) {
            a.node().solvePosition(graph, visited);
            if(a.isBetweenLink()) continue;
            if (a.node().solved) {
                x = a.node().x + a.dx();
                y = a.node().y + a.dy();
                solved = true;
                return;
            }
        }
    }

    @Override
    public String toString() {
        return id + "@("+ x +"," + y +")";
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        LocNode locNode = (LocNode) o;
        return Objects.equals(id, locNode.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}

class BetweenLocNode extends LocNode{

    public BetweenLocNode(String id, boolean solved, int x, int y) {
        super(id, solved, x, y);

    }

    void solvePosition(Map<String, LocNode> graph, Set<LocNode> visited){
        if (!visited.add(this) || solved) return;

        var nonOrigins = adjacent.stream().filter(n -> !n.isBetweenLink() && !visited.contains(n.node())).toList();
        for (var n : nonOrigins){
            n.node().solvePosition(graph, visited);
            if (n.node().solved) {
                x = n.node().x + n.dx();
                y = n.node().y + n.dy();
                solved = true;
            }
        }

        var origins = adjacent.stream().filter(AdjacentNode::isBetweenLink).toList();
        if (origins.size() != 2) throw new RuntimeException("BetweenLocNode " + id + " not properly constrained");

        origins.forEach(a -> a.node().solvePosition(graph, visited));


        if (solved && origins.stream().filter(a  -> a.node().solved).count() == 1) {
            var known = origins.stream().filter(a  -> a.node().solved).findFirst().orElseThrow();
            var other = origins.stream().filter(a  -> !a.node().solved).findFirst().orElseThrow();

            other.node().x = x + (x - known.node().x);
            other.node().y = y + (y - known.node().y);
            other.node().solved = true;

            return;
        }

        if (solved) return;
        if (origins.stream().anyMatch(a  -> !a.node().solved)) return;

        x = (origins.getFirst().node().x + origins.getLast().node().x) / 2;
        y = (origins.getFirst().node().y + origins.getLast().node().y) / 2;
        solved = true;
    }
}


public class Day07 {

    public final static Path INPUT_FILE_NAME = Path.of("inputs/Day07.txt");

    static LocNode nodeOrNew(Map<String, LocNode> graph, String id) {
        return graph.containsKey(id) ? graph.get(id) : new LocNode(id, false, 0, 0);
    }

    static Map<String, LocNode> parse(List<String> lines) {
        var graph = new HashMap<String, LocNode>();
        for(var l : lines){
            var parts = l.split(" ");
            var id = parts[0];

            if (l.contains("at")) {
                var coordinates = parts[3].split(",");
                var x = Integer.parseInt(coordinates[0]);
                var y = Integer.parseInt(coordinates[1]);

                if (graph.containsKey(id)) {
                    var n = graph.get(id);
                    n.x = x;
                    n.y = y;
                    n.solved = true;
                } else {
                    var n = new LocNode(id, true, x, y);
                    graph.put(id, n);
                }
            }

            if (l.contains("from")) {
                var coordinates = parts[2].split(",");
                var idB = parts[4];
                var dx = Integer.parseInt(coordinates[0]);
                var dy = Integer.parseInt(coordinates[1]);

                var nodeA = nodeOrNew(graph, id);
                var nodeB = nodeOrNew(graph, idB);

                nodeA.adjacent.add(new AdjacentNode(nodeB, dx, dy, false));
                nodeB.adjacent.add(new AdjacentNode(nodeA, -dx, -dy, false));

                graph.put(id, nodeA); graph.put(idB, nodeB);
            }

            if (l.contains("between")) {
                var anchorIdA = parts[3];
                var anchorIdB = parts[5];
                var anchorId = Stream.of(anchorIdA, anchorIdB).sorted().collect(Collectors.joining("-"));


                var node = nodeOrNew(graph, id);
                var anchor = graph.containsKey(anchorId) ? graph.get(anchorId) : new BetweenLocNode(anchorId, false, 0, 0);
                var anchorA = nodeOrNew(graph, anchorIdA);
                var anchorB = nodeOrNew(graph, anchorIdB);

                node.adjacent.add(new AdjacentNode(anchor, 0, 0, false));
                anchor.adjacent.add(new AdjacentNode(node, 0, 0, false));
                anchor.adjacent.add(new AdjacentNode(anchorA, 0, 0, true));
                anchor.adjacent.add(new AdjacentNode(anchorB, 0, 0, true));
                anchorA.adjacent.add(new AdjacentNode(anchor, 0, 0, true));
                anchorB.adjacent.add(new AdjacentNode(anchor, 0, 0, true));

                graph.put(id, node); graph.put(anchorId, anchor); graph.put(anchorIdA, anchorA); graph.put(anchorIdB, anchorB);
            }
        }

        return graph;
    }


    public static void main(String[] args) {
        System.out.println("Solving Day 07");

        try {
            var input = Files.readAllLines(INPUT_FILE_NAME);
            var graph = parse(input);
            var shovel = graph.get("SHOVEL");
            var visited = new HashSet<LocNode>();
            shovel.solvePosition(graph, visited);
            IO.println("Shovel position: " + shovel);

            var x = graph.get("X");
            var i = 0;
            while(!x.solved && i < 100) {
                visited = new HashSet<LocNode>();
                x.solvePosition(graph, visited);
                i++;
                IO.println(visited.size());
            }
            IO.println("Rocks position: " + x);

        } catch (IOException e) {
            IO.println("File not found.");
        }
    }
}
