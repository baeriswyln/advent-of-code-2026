package aoc;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class Day08 {

    public final static Path INPUT_FILE_NAME = Path.of("inputs/Day08.txt");

    public final static List<Long> LUT = new ArrayList<>(List.of(1L));

    static void extendNTable(long value) {
        while (LUT.getLast() <= value) {
            LUT.add(LUT.getLast()+LUT.size()+1);
        }
    }

    static char findOriginIndex(String seed, long n, long i) {
        long index = n + i;
        int seedLength = seed.length();

        extendNTable(index-seedLength);
        if (index < seedLength) return seed.charAt((int) index);

        int j = 0;
        for (j = 0; j < LUT.size(); j++) {
            if (LUT.get(j) > (index-seedLength)) break;
        }

        return findOriginIndex(seed, j, (LUT.get(j)-1-(index-seedLength)));
    }

    static String findPassword(String seed, long startIndex, long length) {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < length; i++) {
            result.append(findOriginIndex(seed, startIndex, i));
        }

        return result.toString();
    }

    static String findPasswordFromFileContent(List<String> content, boolean withOffset) {
        String seed = content.get(0).split(" ")[1];
        long startIndex = Integer.parseInt(content.get(1).split(" ")[2]);
        int length = Integer.parseInt(content.get(2).split(" ")[2]);

        if (withOffset) startIndex += 100000000000000L;

        return findPassword(seed, startIndex-1, length);
    }

    public static void main(String[] args) {
        System.out.println("Day 8");

        try {
            var input = Files.readAllLines(INPUT_FILE_NAME);
            IO.println(findPasswordFromFileContent(input, false));
            IO.println(findPasswordFromFileContent(input, true));
        } catch (IOException e) {
            IO.println("File not found.");
        }


    }
}
