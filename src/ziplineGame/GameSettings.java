package ziplineGame;

import java.util.Locale;

/** fixed day length and mistake penalty, shared by the controller and view. */
public final class GameSettings
{
    /** shorter day with a smaller mistake penalty. */
    public static final GameSettings EASY = new GameSettings("easy", 6, 5);
    /** original scoring rules. */
    public static final GameSettings NORMAL = new GameSettings("normal", 10, 10);
    /** longer day with a larger mistake penalty. */
    public static final GameSettings HARD = new GameSettings("hard", 15, 15);

    private final String name;
    private final int riderLimit;
    private final double ratingLoss;

    private GameSettings(String name, int riderLimit, double ratingLoss)
    {
        this.name = name;
        this.riderLimit = riderLimit;
        this.ratingLoss = ratingLoss;
    }

    /**
     * @param input easy, normal, or hard; surrounding spaces are ignored
     * @return the matching settings
     * @throws IllegalArgumentException for an unknown or missing difficulty
     */
    public static GameSettings forDifficulty(String input)
    {
        if (input != null)
        {
            switch (input.trim().toLowerCase(Locale.ROOT))
            {
                case "easy":
                    return EASY;
                case "normal":
                    return NORMAL;
                case "hard":
                    return HARD;
                default:
                    break;
            }
        }
        throw new IllegalArgumentException("choose easy, normal, or hard");
    }

    /**
     * @param limit positive number of arrivals, including preloaded riders
     * @return settings for a fixed scenario with the same scoring rules
     */
    public GameSettings withRiderLimit(int limit)
    {
        if (limit <= 0)
        {
            throw new IllegalArgumentException("day limit must be positive");
        }
        return new GameSettings(name, limit, ratingLoss);
    }

    /** @return the display name */
    public String getName()
    {
        return name;
    }

    /** @return the maximum arrivals for one day */
    public int getRiderLimit()
    {
        return riderLimit;
    }

    /** @return the rating points lost for an incorrect decision */
    public double getRatingLoss()
    {
        return ratingLoss;
    }
}
