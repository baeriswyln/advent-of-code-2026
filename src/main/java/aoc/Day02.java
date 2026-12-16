package aoc;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.stream.Collectors;

public class Day02 {

    public final static Path INPUT_FILE_NAME = Path.of("inputs/Day02.txt");
    public final static String PROGRAM_BASE = "roygbv";
    public final static int[] INDEX_LUT = new int[PROGRAM_BASE.chars().max().orElse(0)+1];
    public final static int[][] DISTANCES = new int[PROGRAM_BASE.length()][PROGRAM_BASE.length()];

    public static void main(String[] args) {
        IO.println("Solving Day 02");

        // populate LUT
        var baseArray = PROGRAM_BASE.toCharArray();
        for (int i = 0; i < baseArray.length; i++) {
            INDEX_LUT[baseArray[i]] = i;
        }

        // populate distances
        for (int i = 0; i < DISTANCES.length; i++) {
            for (int j = 0; j < DISTANCES.length; j++) {
                DISTANCES[i][j] = j - i + (j- i <= 0 ? DISTANCES.length : 0);
            }
        }

        try {
            var program = Files.readString(INPUT_FILE_NAME).toCharArray();
            var travelledDistance = DISTANCES[0][INDEX_LUT[program[0]]];

            for (int i = 1; i < program.length; i++) {
                travelledDistance += DISTANCES[INDEX_LUT[program[i-1]]][INDEX_LUT[program[i]]];
            }

            IO.println("Distance: " + travelledDistance);

            int[] counts = new int[PROGRAM_BASE.length()];
            counts[0]++;
            for (char c : program) {
                counts[INDEX_LUT[c]]++;
            }

            var maxDistance = 0;
            var previous = 0;
            for (int i = counts.length; i > 0; i--){
                var c = counts[i%counts.length];
                if (c > 0) {
                    if (i%counts.length>0) maxDistance += DISTANCES[previous%counts.length][i%counts.length];
                    maxDistance += (c-1) * PROGRAM_BASE.length();
                    previous = i;
                }
            }


            IO.println("Distance after rearranging: " + maxDistance);

        } catch (IOException e) {
            IO.print("File not found");
        }
    }
}
