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
    /** every difficulty admits its full quota and finishes after the last rider. */
    public void testAllDifficultyDayBoundaries()
    {
        checkDay(GameSettings.EASY, 6);
        checkDay(GameSettings.NORMAL, 10);
        checkDay(GameSettings.HARD, 15);
    }

    private void checkDay(GameSettings settings, int limit)
    {
        GameController game = new GameController(new Queue(),
            new PriorityQueue(), new Player(5), new Random(3), settings);
        assertTrue(game.startGame());
        assertTrue(game.startGame());
        assertEquals(limit - 1, game.getArrivalsRemaining());
        for (int i = 1; i < limit; i++)
        {
            assertTrue(game.getNewRider());
        }
        assertFalse(game.getNewRider());
        assertFalse(game.isDayComplete());
        assertEquals(limit, game.getWaitingRiderCount());
        for (int i = 0; i < limit; i++)
        {
            if (game.hasPriorityQueueRider())
            {
                assertTrue(game.helpPriorityQueue());
                game.verifyFrontPriority();
            }
            else
            {
                assertTrue(game.helpRegularQueue());
            }
            game.processDecision(game.correctChoice());
            assertEquals(limit - i - 1, game.getWaitingRiderCount());
            assertEquals(i == limit - 1, game.isDayComplete());
        }
        assertEquals(limit, game.getRidersServed());
        assertFalse(game.getNewRider());
        assertEquals(0, game.getArrivalsRemaining());
    }

    /** completion waits for both lines; scoring and serving count once. */
    public void testDaySummaryAndFinalRider()
    {
        Queue regular = new Queue();
        PriorityQueue priority = new PriorityQueue();
        regular.enqueue(new Rider("Regular", 60, "None"));
        priority.enqueue(new Rider("Priority", 60, "None", true));
        GameController game = new GameController(regular, priority,
            new Player(5), new Random(1), GameSettings.NORMAL.withRiderLimit(2));
        assertEquals(0, game.getArrivalsRemaining());
        assertEquals(2, game.getWaitingRiderCount());
        assertEquals(0.0, game.getAccuracy(), 0.01);
        assertFalse(game.isDayComplete());
        assertFalse(game.processDecision(true));
        game.helpPriorityQueue();
        game.verifyFrontPriority();
        assertTrue(game.calculateRatingChange(true));
        assertFalse(game.calculateRatingChange(true));
        game.serveNextRider();
        assertEquals(1, game.getRidersServed());
        assertEquals(1, game.getCorrectDecisions());
        assertEquals(0, game.getIncorrectDecisions());
        assertFalse(game.isDayComplete());
        game.helpRegularQueue();
        assertFalse(game.processDecision(false));
        assertTrue(game.isDayComplete());
        assertEquals(2, game.getRidersServed());
        assertEquals(1, game.getCorrectDecisions());
        assertEquals(1, game.getIncorrectDecisions());
        assertEquals(50.0, game.getAccuracy(), 0.01);
        assertEquals(0.0, game.getCurrentRating(), 0.01);
        assertFalse(game.processDecision(true));
        assertFalse(game.serveNextRider());
        assertEquals(2, game.getRidersServed());
        assertEquals(50.0, game.getAccuracy(), 0.01);
    }

    /** an empty line before the arrival limit is a break, not a finished day. */
    public void testEmptyDayStillAllowsArrivals()
    {
        GameController game = new GameController(new Queue(),
            new PriorityQueue(), new Player(5), new Random(1),
            GameSettings.EASY);
        assertEquals(6, game.getArrivalsRemaining());
        assertFalse(game.isDayComplete());
        assertEquals(0, game.getRidersServed());
        assertEquals(0.0, game.getAccuracy(), 0.01);
        assertTrue(game.startGame());
        assertEquals(5, game.getArrivalsRemaining());
        assertEquals(1, game.getWaitingRiderCount());
        assertEquals("easy", game.getSettings().getName());
    }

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
