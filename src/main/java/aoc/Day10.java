package aoc;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.PriorityQueue;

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

        IO.println(result);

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

        } catch (IOException e) {
            IO.println("File not found.");
        }
    }
}
