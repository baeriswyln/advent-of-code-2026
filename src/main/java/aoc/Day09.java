package aoc;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

class GridElement {
    GridElement t;
    GridElement l;
    GridElement b;
    GridElement r;

    char value;

    boolean connectsTop = false;
    boolean connectsLeft = false;
    boolean connectsBottom = false;
    boolean connectsRight = false;

    public GridElement(char value) {
        setValue(value);
    }

    private boolean canConnectLeft() {
        return l != null && l.connectsRight;
    }

    private boolean cannotConnectLeft() {
        return l == null || (l.isConstrained() && !l.connectsRight);
    }

    private boolean canConnectRight() {
        return r != null && r.connectsLeft;
    }

    private boolean cannotConnectRight() {
        return r == null || (r.isConstrained() && !r.connectsLeft);
    }

    private boolean canConnectBottom() {
        return b != null && b.connectsTop;
    }

    private boolean cannotConnectBottom() {
        return b == null || (b.isConstrained() && !b.connectsTop);
    }

    private boolean canConnectTop() {
        return t != null && t.connectsBottom;
    }

    private boolean cannotConnectTop() {
        return t == null || (t.isConstrained() && !t.connectsBottom);
    }

    public void setValue(boolean l, boolean r, boolean t, boolean b) {
        if (l&&r) setValue('-');
        if (l&&t) setValue('J');
        if (l&&b) setValue('7');
        if (r&&t) setValue('L');
        if (r&&b) setValue('F');
        if (t&&b) setValue('|');
    }

    private void setValue(char value) {
        this.value = value;
        this.connectsLeft = false;
        this.connectsRight = false;
        this.connectsTop = false;
        this.connectsBottom = false;

        switch (value) {
            case '|':
                connectsTop = true;
                connectsBottom = true;
                break;
            case '-':
                connectsLeft = true;
                connectsRight = true;
                break;
            case 'F':
                connectsBottom = true;
                connectsRight = true;
                break;
            case '7':
                connectsBottom = true;
                connectsLeft = true;
                break;
            case 'J':
                connectsTop = true;
                connectsLeft = true;
                break;
            case 'L':
                connectsTop = true;
                connectsRight = true;
                break;
        }
    }

    public boolean isConstrained() {
        return (value != '.');
    }

    public List<GridElement> constrain() {
        if (isConstrained()) return new ArrayList<>();

        if(canConnectTop()){
            if (canConnectLeft()) setValue('J');
            if (canConnectRight()) setValue('L');
            if (canConnectBottom()) setValue('|');
        }
        if (canConnectBottom()) {
            if (canConnectLeft()) setValue('7');
            if (canConnectRight()) setValue('F');
        }
        if (canConnectRight() && canConnectLeft()) setValue('-');

        if (cannotConnectTop() && cannotConnectBottom()) setValue('-');
        if (cannotConnectLeft() && cannotConnectRight()) setValue('|');

        if (cannotConnectTop()) {
            if(cannotConnectLeft()) setValue('F');
            if(cannotConnectRight()) setValue('7');
        }
        if(cannotConnectBottom()) {
            if(cannotConnectLeft()) setValue('L');
            if(cannotConnectRight()) setValue('J');
        }

        // assess which nodes can be rechecked
        return getUnconstrainedNeighbours();
    }

    public List<GridElement> getUnconstrainedNeighbours(){
        var result = new ArrayList<GridElement>();

        if (isConstrained()) {
            if(t != null && !t.isConstrained()) result.add(t);
            if(b != null && !b.isConstrained()) result.add(b);
            if(l != null && !l.isConstrained()) result.add(l);
            if(r != null && !r.isConstrained()) result.add(r);
        }

        return result;
    }
}

public class Day09 {

    public final static Path INPUT_FILE_NAME = Path.of("inputs/Day09.txt");

    public final static Map<Character, Integer> COST_LUT = new HashMap<>(Map.of(
            '|', 2,
            '-', 3,
            'F', 5,
            '7', 7,
            'L', 11,
            'J', 13,
            '.', 0,
            '#', 0
            ));

    static void simplifyGrid(GridElement[][] grid) {
        // initialize queue
        LinkedHashSet<GridElement> queue = new LinkedHashSet<>();

        for (int i = 0; i < grid.length; i++) {
            for (int j = 0; j < grid[i].length; j++) {
                queue.addAll(grid[i][j].getUnconstrainedNeighbours());
            }
        }

        while (!queue.isEmpty()) {
            var elt = queue.getFirst();
            queue.addAll(elt.constrain());
            queue.remove(elt);
        }
    }

    static void solveGrid(GridElement[][] grid) {
        Set<GridElement> unsolvedElements = new HashSet<>();

        // essentially, find the Hamiltonian cycle of the grid.
        var count = grid.length * grid[0].length;
        var visitableCount = 0;
        var visited = new boolean[count];
        var adj = new ArrayList<ArrayList<Integer>>();

        for (int i = 0; i < grid.length; i++) {
            for (int j = 0; j < grid[i].length; j++) {
                if (grid[i][j].value != '#') visitableCount++;
                adj.add(createNextAdj(grid[i][j], i, j, grid.length));
            }
        }

        var cycle = new int[visitableCount];

        IO.println("Found Hamiltonian cycle? " + dfs(0, 0, visitableCount, adj, visited, cycle));

        // write the cycle to the grid
        for (int k = 1; k < visitableCount-1; k++) {
            var i = cycle[k] / grid.length;
            var j = cycle[k] % grid.length;
            if (grid[i][j].value != '.') continue;

            var l = cycle[k] == cycle[k-1]+1 || cycle[k] == cycle[k+1]+1;
            var r = cycle[k] == cycle[k-1]-1 || cycle[k] == cycle[k+1]-1;
            var b = cycle[k] == cycle[k-1]-grid.length || cycle[k] == cycle[k+1]-grid.length;
            var t = cycle[k] == cycle[k-1]+grid.length || cycle[k] == cycle[k+1]+grid.length;

            grid[i][j].setValue(l, r, t, b);
        }
    }

    private static ArrayList<Integer> createNextAdj(GridElement elt, int i, int j, int width) {
        var nextAdj = new ArrayList<Integer>();

        if (elt.l != null && (elt.connectsLeft   || (elt.value == '.' && (elt.l.value == '.' || elt.l.connectsRight))))  nextAdj.add(i * width + j - 1);
        if (elt.r != null && (elt.connectsRight  || (elt.value == '.' && (elt.r.value == '.' || elt.r.connectsLeft))))   nextAdj.add(i * width + j + 1);
        if (elt.t != null && (elt.connectsTop    || (elt.value == '.' && (elt.t.value == '.' || elt.t.connectsBottom)))) nextAdj.add((i-1)* width + j);
        if (elt.b != null && (elt.connectsBottom || (elt.value == '.' && (elt.b.value == '.' || elt.b.connectsTop))))    nextAdj.add((i+1)* width + j);

        return nextAdj;
    }

    static int max = 0;
    static boolean dfs(int v, int count, int n, ArrayList<ArrayList<Integer>> adj, boolean[] visited, int[] cycle) {
        // don't recurse on paths that are fix (two adjacent vertices)
        List<Integer> visitedWithin = new ArrayList<>();
        while (true) {
            visited[v] = true;
            visitedWithin.add(v);
            cycle[count] = v;

            if (count == n - 1) return true;

            if(adj.get(v).size() != 2) break;

            if (!visited[adj.get(v).getFirst()])
                v = adj.get(v).getFirst();
            else if (!visited[adj.get(v).getLast()])
                v = adj.get(v).getLast();
            else {
                for (var i : visitedWithin)
                    visited[i] = false;
                return false;
            }
            count++;
        }

        for (int u : adj.get(v)) {
            if (!visited[u] && dfs(u, count + 1, n, adj, visited, cycle))
                return true;
        }

        for (var i : visitedWithin)
            visited[i] = false;
        return false;
    }

    static long computeCost(GridElement[][] grid) {
        long cost = 0;

        for (int i = 0; i < grid.length; i++) {
            for (int j = 0; j < grid[i].length; j++) {
                cost += COST_LUT.get(grid[i][j].value) * (1 + i + j*1000);
            }
        }

        return cost;
    }

    public static void main(String[] args) {
        System.out.println("Day 9");

        GridElement[][] grid = null;

        try {
            var input = Files.readAllLines(INPUT_FILE_NAME);
            grid = new GridElement[input.size()][input.getFirst().length()];

            for (int i = 0; i < input.size(); i++) {
                for (int j = 0; j < input.get(i).length(); j++) {
                    grid[i][j] = new GridElement(input.get(i).charAt(j));
                }
            }

            // define corners
            grid[0][0] = new GridElement('F');
            grid[input.size()-1][0] = new GridElement('L');
            grid[0][input.getFirst().length()-1] = new GridElement('7');
            grid[input.size()-1][input.getLast().length()-1] = new GridElement('J');

            // link the grid
            for (int i = 0; i < input.size(); i++) {
                for (int j = 0; j < input.get(i).length(); j++) {
                    if(i-1>=0)               grid[i][j].t = grid[i-1][j];
                    if(j-1>=0)               grid[i][j].l = grid[i][j-1];
                    if(i+1<grid.length)     grid[i][j].b = grid[i+1][j];
                    if(j+1<grid[i].length)  grid[i][j].r = grid[i][j+1];
                }
            }

            simplifyGrid(grid);
            IO.println("Partially solved cost: " + computeCost(grid));
            solveGrid(grid);
            IO.println("Fully solved cost:     " + computeCost(grid));

            for (int i = 0; i < grid.length; i++) {
                for (int j = 0; j < grid[i].length; j++) {
                    IO.print(grid[i][j].value);
                }
                IO.println();
            }

        } catch (IOException e) {
            IO.println("File not found.");
        }
    }
}
