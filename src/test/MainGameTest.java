
package test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.util.Random;

import ziplineGame.GameController;
import ziplineGame.MainGame;
import ziplineGame.Player;
import ziplineGame.Queue;
import ziplineGame.Rider;

// -------------------------------------------------------------------------
/**
 * Test MainGame.java
 */
public class MainGameTest
    extends student.TestCase
{
    private Queue queue;
    private Player player;
    private GameController controller;

    public void setUp()
    {
        queue = new Queue();
        queue.enqueue(new Rider("Test Rider", 60, "None"));

        player = new Player(5.0);
        controller = new GameController(queue, player, new Random(0));
    }


    // ----------------------------------------------------------
    /**
     * Test bad input case of putting white spaces around menu choices
     */
    public void testWhitespaceAroundMenuChoice()
    {
        String output = runGame(" 8 \n 1 \n 12 \n");

        assertTrue(
            output.contains(
                "You are now helping the person from the Regular Queue."));

        assertTrue(output.contains("Rider Name: Test Rider"));

        assertTrue(output.contains("Thank you for playing!"));

        assertFalse(output.contains("Invalid input."));
    }


    // ----------------------------------------------------------
    /**
     * Test input still works
     */
    public void testEndOfInput()
    {
        String output = runGame("");

        assertTrue(output.contains("Game exited."));
        assertEquals(5.0, player.getRating(), 0.01);
        assertEquals("Test Rider", queue.peek().getName());
    }


    // ----------------------------------------------------------
    /**
     * Test exiting the game after a bad input (menu options should always work)
     */
    public void testInvalidInputThenExit()
    {
        String output = runGame("hello\n12\n");

        assertTrue(output.contains("Invalid input."));
        assertTrue(output.contains("Thank you for playing!"));
        assertEquals(5.0, player.getRating(), 0.01);
    }


    // ----------------------------------------------------------
    /**
     * Test that these inputs result in the correct expected result
     */
    public void testEndOfInputAfterAction()
    {
        String output = runGame("8\n9\n");

        assertTrue(
            output.contains(
                "You are now helping the person from the Regular Queue."));

        assertTrue(output.contains("You correctly accepted the rider!"));

        assertTrue(output.contains("Game exited."));

        assertEquals(10.0, player.getRating(), 0.01);
        assertTrue(queue.isEmpty());
    }


    /** a full day rejects arrivals without displaying a false success. */
    public void testArrivalLimitFeedback()
    {
        controller = new GameController(queue, new ziplineGame.PriorityQueue(),
            player, new Random(1), ziplineGame.GameSettings.NORMAL.withRiderLimit(1));
        String output = runGame("11\n8\n9\n");
        assertTrue(output.contains("No more arrivals today."));
        assertFalse(output.contains("A new person has entered a queue!"));
        assertTrue(output.contains("Day complete."));
        assertTrue(output.contains("Riders served: 1 / 1"));
        assertEquals(1, controller.getRidersServed());
    }

    /** quitting early and end-of-input report partial progress, not completion. */
    public void testPartialDaySummary()
    {
        for (String input : new String[] { "12\n", "" })
        {
            String output = runGame(input);
            assertTrue(output.contains("Session ended before day completion."));
            assertTrue(output.contains("Riders served: 0 / 10"));
            assertTrue(output.contains("Accuracy: 0.0%"));
            assertFalse(output.contains("Day complete."));
            assertEquals(1, queue.size());
        }
    }
    /** leaving the view must not close input owned by its caller. */
    public void testExitLeavesSharedInputOpen()
    {
        final boolean[] closed = { false };
        InputStream input = new ByteArrayInputStream("12\n".getBytes())
        {
            @Override
            public void close()
            {
                closed[0] = true;
            }
        };
        InputStream originalInput = System.in;
        PrintStream originalOutput = System.out;
        PrintStream captured = new PrintStream(new ByteArrayOutputStream());
        try
        {
            System.setIn(input);
            System.setOut(captured);
            new MainGame().run(controller);
            assertFalse(closed[0]);
        }
        finally
        {
            System.setIn(originalInput);
            System.setOut(originalOutput);
            captured.close();
        }
    }
    private String runGame(String input)
    {
        InputStream oldInput = System.in;
        PrintStream oldOutput = System.out;

        ByteArrayOutputStream output = new ByteArrayOutputStream();

        try
        {
            System.setIn(new ByteArrayInputStream(input.getBytes()));
            System.setOut(new PrintStream(output));

            new MainGame().run(controller);

            return output.toString();
        }
        finally
        {
            System.setIn(oldInput);
            System.setOut(oldOutput);
        }
    }


    /** Every invalid input from the scope is recoverable without scoring. */
    public void testAllMalformedMenuInputs()
    {
        String output =
            runGame("\n   \n-1\n0\n13\n1.5\nnull\n999999999999999999999\n12\n");
        assertEquals(8, output.split("Invalid input\\.", -1).length - 1);
        assertTrue(output.contains("Thank you for playing!"));
        assertEquals(5.0, player.getRating(), 0.01);
        assertEquals("Test Rider", queue.peek().getName());
    }


    /** Inspection and decision commands survive without a selected rider. */
    public void testCommandsWithoutSelection()
    {
        String output = runGame("1\n2\n3\n4\n5\n6\n7\n9\n10\n12\n");
        assertTrue(output.contains("No current rider."));
        assertTrue(output.contains("You are not currently helping a rider."));
        assertEquals(5.0, player.getRating(), 0.01);
        assertEquals("Test Rider", queue.peek().getName());
    }


    /** Console item removal uses the model before evaluating acceptance. */
    public void testRemoveItemsAndAccept()
    {
        queue.peek().setItems("Phone");
        String output = runGame("8\n3\n4\n4\n9\n12\n");
        assertTrue(output.contains("Rider Items: Phone"));
        assertTrue(output.contains("You removed the rider's items."));
        assertTrue(output.contains("They have no items."));
        assertTrue(output.contains("You correctly accepted the rider!"));
        assertEquals(10.0, player.getRating(), 0.01);
        assertTrue(queue.isEmpty());
    }


    /** Rejecting an eligible rider is penalized through the console path. */
    public void testRejectEligibleRider()
    {
        String output = runGame("8\n10\n12\n");
        assertTrue(output.contains("You incorrectly rejected the rider."));
        assertEquals(-5.0, player.getRating(), 0.01);
        assertTrue(queue.isEmpty());
    }
}
