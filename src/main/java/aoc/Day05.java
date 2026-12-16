package aoc;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

class Operation {
    Day05.OperationType op;
    int oldValue;
    int value;

    Operation(Day05.OperationType op) {
        this.op = op;
    }

    Operation(Day05.OperationType op, int value) {
        this.op = op;
        this.value = value;
    }

    Operation(Day05.OperationType op, int oldValue, int value) {
        this.op = op;
        this.oldValue = oldValue;
        this.value = value;
    }

    int apply(int currentValue) {
        switch (op) {
            case NUMBER:
                return currentValue * (int) Math.pow(10, (int) Math.log(value)) + value;
            case MUL:
                return currentValue * value;
            case DIV:
                return currentValue / value;
            case REPLACE:
                return Integer.parseInt(Integer.toString(currentValue).replace(Integer.toString(oldValue), Integer.toString(value)));
            case OCT:
                return Integer.parseInt(Integer.toOctalString(currentValue));
            case BKSP:
                return currentValue / 10;
        }
        return 0;
    }
}

public class Day05 {

    public final static Path INPUT_FILE_NAME = Path.of("inputs/Day05.txt");

    enum OperationType {NUMBER, MUL, DIV, REPLACE, OCT, BKSP}

    static Operation getOperation(String label) {
        if (label.contains("bksp")) return new Operation(OperationType.BKSP);
        if (label.contains("oct")) return new Operation(OperationType.OCT);
        if (label.contains("/")) return new Operation(OperationType.DIV, Integer.parseInt(label.substring(2, label.length()-1)));
        if (label.contains("*")) return new Operation(OperationType.MUL, Integer.parseInt(label.substring(2, label.length()-1)));
        if (label.contains("->")) return new Operation(OperationType.REPLACE, Integer.parseInt(label.substring(1, label.indexOf('-'))), Integer.parseInt(label.substring(label.indexOf('>')+1, label.length()-1)));

        return new Operation(OperationType.NUMBER, Integer.parseInt(label.substring(1, label.length()-1)));
    }

    static int sumPossibleValues(int depth, List<Operation> nodes) {
        var values = new HashSet<Integer>();
        values.add(0);

        for (int i = 0; i < depth; i++) {
            var valueArray = values.toArray();

            for (var v : valueArray){
                for (var n : nodes){
                    values.add(n.apply((int) v));
                }
            }
        }

        var sum = 0;
        for (var v : values.toArray()) {
            sum += (int) v;
        }
        return sum;
    }

    static int sumPossibleValues(List<Operation> nodes) {
        var values = new HashSet<Integer>();
        values.add(0);
        var previousSize = 0;

        while (previousSize != values.size()) {
            previousSize = values.size();
            var valueArray = values.toArray();

            for (var v : valueArray){
                for (var n : nodes){
                    var newValue = n.apply((int) v);
                    if (newValue < 10000)
                        values.add(newValue);
                }
            }
        }

        var sum = 0;
        for (var v : values.toArray()) {
            sum += (int) v;
        }
        return sum;
    }

    public static void main(String[] args) {
        System.out.println("Solving Day 05");

        try {
            var input = Files.readString(INPUT_FILE_NAME);
            var nodes = new ArrayList<Operation>();
            var startingNodes = new ArrayList<Operation>();

            var commands = input.split(" ");

            for (var c : commands) {
                var nextNode = getOperation(c);
                nodes.add(nextNode);
            }

            IO.println("Result: " + sumPossibleValues(3, nodes));
            IO.println("Result no limit: " + sumPossibleValues(nodes));


        } catch (IOException e) {
            IO.println("File not found.");
        }
    }
}
