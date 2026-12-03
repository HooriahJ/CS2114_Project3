package test;

import java.util.Random;
import ziplineGame.GameController;
import ziplineGame.GameSettings;
import ziplineGame.Player;
import ziplineGame.PriorityQueue;
import ziplineGame.Queue;
import ziplineGame.Rider;

/** difficulty changes penalties without weakening rider safety rules. */
public class DifficultyControllerTest extends student.TestCase
{
    /** a wrong rejection uses the chosen penalty; a correct choice earns five. */
    public void testDifficultyScoring()
    {
        checkScore(" easy ", 0.0);
        checkScore("NORMAL", -5.0);
        checkScore("hard", -10.0);
    }

    private void checkScore(String name, double expected)
    {
        Queue line = new Queue();
        line.enqueue(new Rider("Eligible", 60, "None"));
        line.enqueue(new Rider("Too Short", 47, "None"));
        Player player = new Player(5);
        GameController game = new GameController(line, new PriorityQueue(),
            player, new Random(1), GameSettings.forDifficulty(name));
        game.helpRegularQueue();
        assertFalse(game.processDecision(false));
        assertEquals(expected, player.getRating(), 0.01);
        game.helpRegularQueue();
        assertFalse(game.correctChoice());
        assertTrue(game.processDecision(false));
        assertEquals(expected + 5, player.getRating(), 0.01);
    }

    /** unsupported settings fail before a game starts. */
    public void testInvalidSettings()
    {
        try
        {
            new GameController(new Queue(), new PriorityQueue(), new Player(5),
                new Random(1), null);
            fail("null settings accepted");
        }
        catch (IllegalArgumentException expected)
        {
            // expected.
        }
        for (String value : new String[] { null, "", "expert" })
        {
            try
            {
                GameSettings.forDifficulty(value);
                fail("invalid difficulty accepted");
            }
            catch (IllegalArgumentException expected)
            {
                // expected.
            }
        }
        for (int limit : new int[] { 0, -1 })
        {
            try
            {
                GameSettings.NORMAL.withRiderLimit(limit);
                fail("invalid day length accepted");
            }
            catch (IllegalArgumentException expected)
            {
                // expected.
            }
        }
    }
}
