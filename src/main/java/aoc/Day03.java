package aoc;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Day03 {

    public final static Path INPUT_FILE_NAME = Path.of("inputs/Day03.txt");

    public static int countRotatedSquares(boolean[][] map, int i, int j, int k){
        var nbRotatedSquares = 0;
        if (k > 1){
            for (int l = 1; l < k; l++) {
                if(
                        map[i][j]
                        && i-l >= 0 && j+k-l < map[0].length && map[i - l][j + k - l]
                        && i+k-l < map.length && j+l < map[0].length && map[i + k - l][j + l]
                        && i+k-2*l < map.length && i+k-2*l >= 0 && j+k < map[0].length && map[i + k - 2*l][j + k]
                ) nbRotatedSquares++;
            }
        }

        return nbRotatedSquares;
    }

    public static void main(String[] args) {

        try {
            var input = Files.readAllLines(INPUT_FILE_NAME);
            var map = new boolean[input.getFirst().length()][input.size()];

            for (int j = 0; j < input.size(); j++) {
                for (int i = 0; i < input.get(j).length(); i++) {
                    map[i][j] = input.get(j).charAt(i) == '#';
                }
            }

            var nbSquares = 0;
            for (int i = 0; i < map.length-1; i++) {
                for (int j = 0; j < map[0].length-1; j++) {
                    for (int k = 1; k < Math.min(map.length - i, map.length - j); k++) {
                        if (map[i][j] && map[i][j+k] && map[i+k][j] && map[i+k][j+k]) nbSquares++;
                    }
                }
            }

            IO.println("Squares found: " + nbSquares);


            for (int i = 0; i < map.length-1; i++) {
                for (int j = 0; j < map[0].length-1; j++) {
                    for (int k = 1; k <map.length; k++) {
                        nbSquares += countRotatedSquares(map, i, j, k);
                    }
                }
            }

            IO.println("Squares found (including rotations): " + nbSquares);

        } catch (IOException e) {
            IO.print("File not found");
        }
    }
}
