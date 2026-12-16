package aoc;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class Day01 {

    private static int getTopElements(List<String> input, Comparator<Map.Entry< String, Long>> comparator) {
        var groups = input.stream()
                .filter(l -> (l != null && !l.isEmpty()))
                .collect(Collectors.groupingBy(l -> l, Collectors.counting()))
                .entrySet().stream().sorted(comparator).limit(3)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

        var result = 1;

        for(var entry : groups.entrySet()) {
            IO.println(entry.getKey());
            result *= Integer.parseInt(entry.getKey());
        }

        return result;
    }

    public final static Path INPUT_FILE_NAME = Path.of("inputs/Day01.txt");

    public static void main(String[] args) {

        IO.println("Solving Day 01");

        try {
            var lines = Files.readAllLines(INPUT_FILE_NAME);

            IO.println("Final result: " + getTopElements(lines, Map.Entry.comparingByValue(Comparator.reverseOrder())));
            IO.println("Final result: " + getTopElements(lines,  Map.Entry.comparingByValue()));

        } catch (Exception e){
            IO.println("File not found.");
        }

    }
}
