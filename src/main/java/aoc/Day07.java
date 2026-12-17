package aoc;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

abstract class LocNode {
    String id;
    int x;
    int y;

    abstract void solvePosition();
    abstract void prepare(Map<String, LocNode> nodes);

    @Override
    public String toString() {
        return "("+ x +"," + y +")";
    }
}

class FixedLocNode extends LocNode {
    public FixedLocNode(String line) {
        var parts = line.split(" ");
        this.id = parts[0];
        var coordinates = parts[3].split(",");
        this.x = Integer.parseInt(coordinates[0]);
        this.y = Integer.parseInt(coordinates[1]);
    }

    @Override
    void solvePosition(){}

    @Override
    void prepare(Map<String, LocNode> nodes) {}
}

class OffsetLocNode extends LocNode {
    LocNode dependency;
    String dependencyId;
    int dx;
    int dy;

    public OffsetLocNode(String line) {
        var parts = line.split(" ");
        this.id = parts[0];
        this.dependencyId = parts[4];
        var coordinates = parts[2].split(",");
        this.dx = Integer.parseInt(coordinates[0]);
        this.dy = Integer.parseInt(coordinates[1]);
    }

    @Override
    void prepare(Map<String, LocNode> nodes) {dependency = nodes.get(dependencyId);}

    @Override
    void solvePosition() {
        dependency.solvePosition();
        this.x = dependency.x + dx;
        this.y = dependency.y + dy;
    }
}

class BetweenLocNode extends LocNode {
    LocNode dependencyA;
    LocNode dependencyB;
    String dependencyIdA;
    String dependencyIdB;

    public BetweenLocNode(String line) {
        var parts = line.split(" ");
        this.id = parts[0];
        this.dependencyIdA = parts[3];
        this.dependencyIdB = parts[5];
    }

    @Override
    void solvePosition() {
        dependencyA.solvePosition();
        dependencyB.solvePosition();
        this.x = (dependencyA.x + dependencyB.x) / 2;
        this.y = (dependencyA.y + dependencyB.y) / 2;
    }

    void prepare(Map<String, LocNode> nodes) {
        dependencyA = nodes.get(dependencyIdA);
        dependencyB = nodes.get(dependencyIdB);
    }
}

public class Day07 {

    public final static Path INPUT_FILE_NAME = Path.of("inputs/Day07.txt");

    static Map<String, LocNode> parse(List<String> lines) {
        var result = new HashMap<String, LocNode>();
        for(var l : lines){
            LocNode n = null;
            if (l.contains("at")) n = new FixedLocNode(l);
            if (l.contains("from")) n = new OffsetLocNode(l);
            if (l.contains("between")) n = new BetweenLocNode(l);
            if (n == null) continue;
            result.put(n.id, n);
        }

        for(var n : result.values()) ((LocNode) n).prepare(result);

        return result;
    }


    public static void main(String[] args) {
        System.out.println("Solving Day 07");

        try {
            var input = Files.readAllLines(INPUT_FILE_NAME);
            var locations = parse(input);
            var shovel = locations.get("SHOVEL");
            shovel.solvePosition();
            IO.println("Shovel position: " + shovel);

//            var x = locations.get("X");
//            x.solvePosition();
//            IO.println("Rocks position: " + x);

        } catch (IOException e) {
            IO.println("File not found.");
        }
    }
}
