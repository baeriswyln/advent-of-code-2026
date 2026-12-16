package aoc;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Collectors;

public class Day04 {

    public final static Path INPUT_FILE_NAME = Path.of("inputs/Day04.txt");

    public static int findShortestIS(String input) {
        input = input.replace('?', ' ');
        input = input.trim();

        if (input.length() <= 1) return 1;

        int nbDistinct = input.chars().filter(c  -> c != ' ').distinct().toArray().length;
        if (nbDistinct == 1) return 1;

        lengthIter:
        for (int i = nbDistinct; i <= input.length(); i++) {
            char[] solution = new char[i];

            for (int j = 0; j < input.length(); j++) {
                if (input.charAt(j) == ' ') continue;
                if(solution[j % solution.length] == 0) {
                    solution[j%solution.length] = input.charAt(j);
                } else if (input.charAt(j) != solution[j%solution.length]) continue lengthIter;
            }
            // solution OK!
            return i;
        }

        IO.println(input);
        return -1;
    }

    public static void main(String[] args) {
        System.out.println("Solving Day 4");

        try {
            var input = Files.readAllLines(INPUT_FILE_NAME);
            var result = 0;

            for (var l : input) {
                result += findShortestIS(l);
            }

            IO.println("Result: " + result);

            var reduced = String.join("", input);
            var longResult = findShortestIS(reduced);

            IO.println("Result with single barcode: " + longResult);

        } catch (IOException e){
            IO.print("File not found");
        }
    }
}
