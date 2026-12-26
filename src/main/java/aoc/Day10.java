package aoc;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

record RobotCoordinate(int x, int y){}

class RobotNode {
    List<RobotCoordinate> robotPositions;

    public RobotNode(List<RobotCoordinate> robotPositions) {
        this.robotPositions = robotPositions;
    }

    @Override
    public String toString() {
        var s = "RobotNode: ";

        for (var r : robotPositions) s += r + ", ";

        return s;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        RobotNode other = (RobotNode) o;
        if (robotPositions.size() != other.robotPositions.size()) return false;

        for (int i = 0; i < robotPositions.size(); i++) {
            if (!robotPositions.get(i).equals(other.robotPositions.get(i))) return false;
        }
        return true;
    }

    @Override
    public int hashCode() {
        var code = 0;
        for (var c : robotPositions) code += Objects.hashCode(c);
        return code;
    }

    public Set<RobotNode> getNeighbors(List<String> input){
        var result = new HashSet<RobotNode>();
        var l = new ArrayList<RobotCoordinate>();
        var r = new ArrayList<RobotCoordinate>();
        var t = new ArrayList<RobotCoordinate>();
        var b = new ArrayList<RobotCoordinate>();
        for (var p : robotPositions) {
            r.add(new RobotCoordinate(input.get(p.y()).charAt(p.x()+1) != '#' ? p.x()+1 : p.x(), p.y()));
            b.add(new RobotCoordinate(p.x(), input.get(p.y()+1).charAt(p.x()) != '#' ? p.y()+1 : p.y()));
            l.add(new RobotCoordinate(input.get(p.y()).charAt(p.x()-1) != '#' ? p.x()-1 : p.x(), p.y()));
            t.add(new RobotCoordinate(p.x(), input.get(p.y()-1).charAt(p.x()) != '#' ? p.y()-1 : p.y()));
        }
        result.add(new RobotNode(b));
        result.add(new RobotNode(r));
        result.add(new RobotNode(l));
        result.add(new RobotNode(t));

        return result;
    }
}

public class Day10 {

    public final static Path INPUT_FILE_NAME = Path.of("inputs/Day10.txt");

    static int[] shortestPath(ArrayList<ArrayList<Integer>> adj, int start, int size) {
        var dist = new int[size];
        var q = new PriorityQueue<int[]>((a,b) -> Integer.compare(a[0], b[0]));

        Arrays.fill(dist, -1);

        dist[start] = 0;
        q.add(new int[]{0, start});

        while (!q.isEmpty()) {
            var elt = q.poll();
            for (var n : adj.get(elt[1])) {
                if (dist[n] == -1 || (dist[elt[1]] + 1) < dist[n]){
                    dist[n] = dist[elt[1]] + 1;
                    q.add(new int[]{dist[n], n});
                }
            }
        }

        return dist;
    }

    static int computeComplexDistance(List<String> input) {
        var start = new ArrayList<RobotCoordinate>();
        var end = new ArrayList<RobotCoordinate>();
        for (int i = 0; i < input.get(1).length(); i++) if (input.get(1).charAt(i) == '@') start.add(new RobotCoordinate(i, 1));
        for (int i = 0; i < input.get(input.size()-2).length(); i++) if (input.get(input.size()-2).charAt(i) == 'S') end.add(new RobotCoordinate(i, input.size()-2));


        var startNode = new RobotNode(start);
        var endNode = new RobotNode(end);

        IO.println(endNode);

        var queue = new LinkedHashSet<RobotNode>();
        var dist = new HashMap<RobotNode, Integer>();

        queue.add(startNode);
        dist.put(startNode, 0);

        while (!queue.isEmpty()){
            var current = queue.getFirst();
            var nextNodes = current.getNeighbors(input);
            queue.remove(current);

            for (var n : nextNodes) {
                if(n.equals(current)) continue;
                if (!dist.containsKey(n) || dist.get(n) > dist.get(current)+1) {
                    dist.put(n, dist.get(current)+1);
                    queue.add(n);
                    if(n.equals(endNode)) IO.println("New Distance: " + dist.get(endNode));
                }
            }

            if (dist.size() % 10000 == 0) IO.println(dist.size());
        }
        IO.println(dist.getOrDefault(endNode, -1));
        return dist.getOrDefault(endNode, -1);
    }

    static int solveGrid(List<String> input){
        // create graph and store starting and finishing positions
        var adj = new ArrayList<ArrayList<Integer>>();
        var starts = new ArrayList<Integer>();
        var ends = new ArrayList<Integer>();

        for (int i = 0; i < input.size(); i++) {
            var line = input.get(i);
            for (int j = 0; j < line.length(); j++) {
                adj.add(getConnections(input, i, j));
                if (line.charAt(j) == '@') starts.add(i*line.length()+j);
                if (line.charAt(j) == 'S') ends.add(i*line.length()+j);
            }
        }

        int result = 0;
        for(var s : starts){
            var dists = shortestPath(adj, s, input.size() * input.getFirst().length());
            var closestDist = adj.size();
            for (var e : ends) {
                if (dists[e] > 0 && dists[e] < closestDist) closestDist = dists[e];
            }
            result += closestDist;
        }

        return result;
    }

    static long solveAllComplexGrids(List<String> input){
        var result = 1L;
        var previousStart = 0;

        for (int i = 0; i < input.size(); i++) {
            if(input.get(i).isBlank()) {
                result *= computeComplexDistance(input.subList(previousStart, i));
                previousStart = i+1;
            }
        }
        result *= computeComplexDistance(input.subList(previousStart, input.size()));

        return result;
    }

    static long solveAllGrids(List<String> input){
        var result = 1L;
        var previousStart = 0;

        for (int i = 0; i < input.size(); i++) {
            if(input.get(i).isBlank()) {
                result *= solveGrid(input.subList(previousStart, i));
                previousStart = i+1;
            }
        }
        result *= solveGrid(input.subList(previousStart, input.size()));

        return result;
    }

    static ArrayList<Integer> getConnections(List<String> input, int i, int j) {
        var con = new ArrayList<Integer>();
        var width = input.getFirst().length();

        if (input.get(i).charAt(j) != '#'){
            if(input.get(i).charAt(j-1) != '#') con.add(i*width +     j-1);
            if(input.get(i).charAt(j+1) != '#') con.add(i*width +     j+1);
            if(input.get(i-1).charAt(j) != '#') con.add((i-1)*width + j);
            if(input.get(i+1).charAt(j) != '#') con.add((i+1)*width + j);
        }

        return con;
    }

    public static void main(String[] args) {
        System.out.println("Day 10");

        try {
            var input = Files.readAllLines(INPUT_FILE_NAME);

            IO.println("Solution Part 1: " + solveAllGrids(input));
            IO.println("Solution Part 2: " + solveAllComplexGrids(input));

        } catch (IOException e) {
            IO.println("File not found.");
        }
    }
}
