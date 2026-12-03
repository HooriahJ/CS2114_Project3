package test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import ziplineGame.Main;

/** Smoke tests for the real entry point and its repeatable demo scenario. */
public class MainTest
    extends student.TestCase
{
    /** Normal startup displays the title and accepts an exit command. */
    public void testStartupAndExit()
    {
        String output = runMain(new String[0], "12\n");
        assertTrue(output.contains("PAPA'S ZIPLINERIA"));
        assertTrue(output.contains("Thank you for playing!"));
    }


    /** A closed input stream exits rather than crashing or looping. */
    public void testStartupWithNoInput()
    {
        assertTrue(runMain(new String[0], "").contains("Game exited."));
    }


    /** Demo riders demonstrate real, forged, and missing passes in order. */
    public void testDemoPriorityFlow()
    {
        String output = runMain(
            new String[] { "--demo" },
            "7\n1\n6\n9\n7\n1\n6\n10\n7\n1\n6\n10\n12\n");
        assertTrue(output.contains("Rider Name: Avery Pass"));
        assertTrue(output.contains("Real priority pass verified."));
        assertTrue(output.contains("Rider Name: Blake Fake"));
        assertTrue(output.contains("Fake priority pass."));
        assertTrue(output.contains("Rider Name: Casey NoPass"));
        assertTrue(output.contains("No priority pass."));
        assertTrue(output.contains("Player Rating: 20.0"));
    }


    /** Unknown launch options explain usage and do not start a game. */
    public void testUnknownLaunchOption()
    {
        String output = runMain(new String[] { "--unknown" }, "12\n");
        assertTrue(output.contains("Usage:"));
        assertFalse(output.contains("Enter your choice:"));
    }


    /** launch difficulty reaches controller scoring in either option order. */
    public void testDifficultyLaunch()
    {
        String easy = runMain(new String[] { "--difficulty", "easy", "--demo" },
            "8\n9\n12\n");
        assertTrue(easy.contains("Player Rating: 0.0"));
        assertTrue(easy.contains("Difficulty: easy"));
        String hard = runMain(new String[] { "--demo", "--difficulty", "hard" },
            "8\n9\n12\n");
        assertTrue(hard.contains("Player Rating: -10.0"));
        assertTrue(hard.contains("Difficulty: hard"));
        String normal = runMain(new String[] { "--difficulty", "normal" }, "12\n");
        assertTrue(normal.contains("Difficulty: normal"));
        assertTrue(normal.contains("Day limit: 10 riders"));
    }

    /** malformed options do not enter the menu or silently select a mode. */
    public void testMalformedLaunchOptions()
    {
        String[][] cases = {
            { "--difficulty" }, { "--difficulty", "expert" },
            { "--demo", "--demo" },
            { "--difficulty", "easy", "--difficulty", "hard" },
            { "--demo", "--unknown" }
        };
        for (String[] args : cases)
        {
            String output = runMain(args, "12\n");
            assertTrue(output.contains("Usage:"));
            assertFalse(output.contains("Enter your choice:"));
        }
    }
    /** the full demo stops after six riders and reports the actual decisions. */
    public void testCompleteDemoSummary()
    {
        String output = runMain(new String[] { "--demo" },
            "hello\n-1\n999999999999999\n8\n9\n7\n6\n9\n"
            + "7\n6\n10\n7\n6\n10\n8\n4\n9\n8\n10\n");
        assertTrue(output.contains("Day complete."));
        assertFalse(output.contains("Game exited."));
        assertTrue(output.contains("Riders served: 6 / 6"));
        assertTrue(output.contains("Correct decisions: 5"));
        assertTrue(output.contains("Incorrect decisions: 1"));
        assertTrue(output.contains("Accuracy: 83.3%"));
        assertTrue(output.contains("Final rating: 20.0"));
        assertEquals(1, output.split("Day complete\\.", -1).length - 1);
    }
    private String runMain(String[] args, String input)
    {
        InputStream originalInput = System.in;
        PrintStream originalOutput = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream captured = new PrintStream(output);
        try
        {
            System.setIn(new ByteArrayInputStream(input.getBytes()));
            System.setOut(captured);
            Main.main(args);
            captured.flush();
            return output.toString();
        }
        finally
        {
            System.setIn(originalInput);
            System.setOut(originalOutput);
            captured.close();
        }
    }
}
