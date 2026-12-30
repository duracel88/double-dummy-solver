package com.example.dds.cli;

import com.example.dds.core.SolveBoardResult;
import com.example.dds.core.Solver;
import com.example.dds.core.SolverInput;
import com.example.dds.io.JsonCodec;

import java.io.IOException;

public final class Main {

    private Main() {}

    /**
     * echo '  {
     *     "hands": {
     *       "N": "AKQJT 432 432 56",
     *       "E": "432 KJT 89T 7432",
     *       "S": "987 AQ9 567 AKQT",
     *       "W": "56 8765 AKQJ J98"
     *     },
     *     "trump": "S",
     *     "leader": "E",
     *     "currentTrick": []
     *   }' | mvn -q exec:java -Dexec.mainClass=com.example.dds.cli.Main
     */

    public static void main(String[] args) {
        try {
            String input = new String(System.in.readAllBytes());
            String output = run(input);
            System.out.println(output);
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(1);
        }
    }

    public static String run(String inputJson) throws IOException {
        JsonCodec codec = new JsonCodec();
        SolverInput input = codec.parseInput(inputJson);
        boolean parallel = Boolean.getBoolean("dds.parallel");
        SolveBoardResult result = parallel
                ? Solver.solveBoardParallel(input)
                : Solver.solveBoard(input);
        return codec.formatResult(result);
    }
}
