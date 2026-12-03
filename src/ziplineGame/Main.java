package ziplineGame;

import java.util.Random;

/** launches a random day or a fixed demo with optional difficulty settings. */
public class Main
{
    /**
     * starts a normal game, or a repeatable game when --demo is supplied.
     *
     * @param args
     *            optional --demo and --difficulty easy|normal|hard
     */
    public static void main(String[] args)
    {
        boolean demo = false;
        boolean difficultySet = false;
        GameSettings settings = GameSettings.NORMAL;
        try
        {
            for (int i = 0; i < args.length; i++)
            {
                if ("--demo".equals(args[i]) && !demo)
                {
                    demo = true;
                }
                else if ("--difficulty".equals(args[i]) && !difficultySet
                    && i + 1 < args.length)
                {
                    settings = GameSettings.forDifficulty(args[++i]);
                    difficultySet = true;
                }
                else
                {
                    throw new IllegalArgumentException("invalid launch option");
                }
            }
        }
        catch (IllegalArgumentException exception)
        {
            System.out.println("Usage: java ziplineGame.Main [--demo]"
                + " [--difficulty easy|normal|hard]");
            return;
        }

        Queue queue = new Queue();
        PriorityQueue priority = new PriorityQueue();
        Player player = new Player(5.0);
        if (demo)
        {
            settings = settings.withRiderLimit(6);
            priority.enqueue(new Rider("Avery Pass", 48, "None", true));
            priority.enqueue(new Rider("Blake Fake", 60, "None", true, true));
            priority.enqueue(new Rider("Casey NoPass", 60, "None"));
            queue.enqueue(new Rider("Drew Regular", 60, "None"));
            queue.enqueue(new Rider("Ellis Items", 60, "Phone"));
            queue.enqueue(new Rider("Frankie Short", 47, "None"));
        }
        GameController controller = new GameController(
            queue,
            priority,
            player,
            demo ? new Random(2114) : new Random(),
            settings);
        controller.startGame();
        MainGame game = new MainGame();
        System.out.println("PAPA'S ZIPLINERIA");
        System.out.println("Difficulty: " + settings.getName());
        System.out.println("Day limit: " + settings.getRiderLimit() + " riders");
        System.out.println("Correct decision: +" + GameController.RATING_GAIN
            + "; mistake: -" + settings.getRatingLoss());
        if (demo)
        {
            System.out.println(
                "Demo: three priority riders and three regular riders.");
        }
        game.run(controller);
    }
}
