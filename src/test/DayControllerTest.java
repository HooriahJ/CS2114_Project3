package test;

import java.util.Random;
import ziplineGame.GameController;
import ziplineGame.GameSettings;
import ziplineGame.Player;
import ziplineGame.PriorityQueue;
import ziplineGame.Queue;
import ziplineGame.Rider;

/** finite arrivals include both preloaded lines and cannot restart a day. */
public class DayControllerTest extends student.TestCase
{
    /** the last allowed arrival succeeds; later attempts preserve both lines. */
    public void testArrivalLimit()
    {
        Queue regular = new Queue();
        PriorityQueue priority = new PriorityQueue();
        regular.enqueue(new Rider("Regular", 60, "None"));
        priority.enqueue(new Rider("Priority", 60, "None", true));
        GameController game = new GameController(regular, priority,
            new Player(5), new Random(1), GameSettings.NORMAL.withRiderLimit(3));
        assertTrue(game.getNewRider());
        assertFalse(game.getNewRider());
        assertFalse(game.getNewRider());
        assertEquals(3, regular.size() + priority.size());
        assertEquals("Regular", regular.peek().getName());
        assertEquals("Priority", priority.peek().getName());
    }

    /** clearing the final line does not open another day. */
    public void testFinishedDayDoesNotRestart()
    {
        Queue regular = new Queue();
        regular.enqueue(new Rider("Last Rider", 60, "None"));
        GameController game = new GameController(regular, new PriorityQueue(),
            new Player(5), new Random(1), GameSettings.EASY.withRiderLimit(1));
        game.helpRegularQueue();
        assertTrue(game.processDecision(true));
        assertFalse(game.startGame());
        assertFalse(game.getNewRider());
        assertFalse(game.hasWaitingRider());
    }

    /** preloaded riders cannot silently exceed the selected day length. */
    public void testTooManyPreloadedRiders()
    {
        Queue regular = new Queue();
        regular.enqueue(new Rider("One", 60, "None"));
        regular.enqueue(new Rider("Two", 60, "None"));
        try
        {
            new GameController(regular, new PriorityQueue(), new Player(5),
                new Random(1), GameSettings.EASY.withRiderLimit(1));
            fail("overfilled day accepted");
        }
        catch (IllegalArgumentException expected)
        {
            assertEquals(2, regular.size());
        }
    }
}
