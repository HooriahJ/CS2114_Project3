package ziplineGame;

import java.util.ArrayList;
import java.util.Random;

// -------------------------------------------------------------------------
/**
 * Controller for Papa's Ziplineria. Mediates between the view (MainGame) and
 * the model (Queue, Rider, Player). The view only ever talks to this class: it
 * sends in user choices and gets back Strings, ints and booleans to display. It
 * never receives a Queue or Player reference, so it cannot change the model
 * directly. The ban list lives here (not in the model) because it is a rule the
 * controller enforces while evaluating a decision, not state the view reads.
 */
public class GameController
{
    // ----- Game rules / tuning values (one place to change them) -----
    /** Minimum height, in inches, to ride. Also shown in MainGame's rules. */
    public static final int MIN_HEIGHT = 48;
    /**
     * Items value meaning the rider carries nothing. Matches Rider's default.
     */
    public static final String NO_ITEMS = "None";
    /** Rating gained for a correct accept/reject decision. */
    public static final double RATING_GAIN = 5.0;
    /** normal-mode penalty; other modes use GameSettings. */
    public static final double RATING_LOSS = 10.0;
    /** Chance (0 to 1) that a new rider is actually a returning rider. */
    public static final double RETURN_CHANCE = 0.20;
    /** Number of riders pre-loaded onto the ban list. */
    public static final int STARTING_BANNED = 3;
    /** Number of options in MainGame's menu (valid choices are 1..this). */
    public static final int MENU_OPTIONS = 12;

    public static final double PRIORITY_LINE_CHANCE = 0.4;
    public static final double PRIORITY_PASS_CHANCE = 0.8;
    public static final double FAKE_PRIORITY_PASS_CHANCE = 0.05;
    private static final int MIN_RANDOM_HEIGHT = 30;
    private static final int HEIGHT_RANGE = 50;

    private static final String[] FIRST_NAMES = { "Liam", "Olivia", "Noah",
        "Emma", "Oliver", "Amelia", "Theodore", "Charlotte", "James", "Mia",
        "Henry", "Sophia", "Mateo", "Isabella", "Elijah", "Evelyn", "Lucas",
        "Ava", "William", "Sofia", "Benjamin", "Camila", "Levi", "Harper",
        "Ezra", "Luna", "Sebastian", "Eleanor", "Jack", "Violet", "Daniel",
        "Aurora", "Samuel", "Elizabeth", "Michael", "Eliana", "Grayson",
        "Hazel", "Ethan", "Chloe", "Asher", "Ellie", "John", "Nora", "Hudson",
        "Gianna", "Luca", "Lily", "Leo", "Emily", "Elias", "Aria", "Kai",
        "Scarlett", "Theo", "Willow", "Owen", "Penelope", "Alexander", "Zoe",
        "Dylan", "Ella", "Gabriel", "Avery", "Santiago", "Elena", "Mason",
        "Abigail", "Julian", "Mila", "David", "Lucy", "Joseph", "Isla",
        "Carter", "Ivy", "Matthew", "Layla", "Luke", "Delilah", "Aiden",
        "Riley", "Jackson", "Lainey", "Maverick", "Nova", "Miles", "Grace",
        "Wyatt", "Goldie", "Thomas", "Winter", "Isaac", "Arabella", "Josiah",
        "Anastasia", "Hugo", "Myla", "Arthur", "Leah" };

    private static final String[] LAST_NAMES = { "Smith", "Johnson", "Williams",
        "Brown", "Jones", "Garcia", "Miller", "Davis", "Rodriguez", "Martinez",
        "Hernandez", "Lopez", "Gonzalez", "Wilson", "Anderson", "Thomas",
        "Taylor", "Moore", "Jackson", "Martin", "Lee", "Perez", "Thompson",
        "White", "Harris", "Sanchez", "Clark", "Ramirez", "Lewis", "Robinson",
        "Walker", "Young", "Allen", "King", "Wright", "Scott", "Torres",
        "Nguyen", "Hill", "Flores", "Green", "Adams", "Nelson", "Baker", "Hall",
        "Rivera", "Campbell", "Mitchell", "Carter", "Roberts", "Gomez",
        "Phillips", "Evans", "Turner", "Diaz", "Parker", "Cruz", "Edwards",
        "Collins", "Reyes", "Stewart", "Morris", "Morales", "Murphy", "Cook",
        "Rogers", "Gutierrez", "Ortiz", "Morgan", "Cooper", "Peterson",
        "Bailey", "Reed", "Kelly", "Howard", "Ramos", "Kim", "Cox", "Ward",
        "Richardson", "Watson", "Brooks", "Chavez", "Wood", "James", "Bennett",
        "Gray", "Mendoza", "Ruiz", "Hughes", "Price", "Alvarez", "Castillo",
        "Sanders", "Patel", "Myers", "Long", "Ross", "Foster", "Jimenez" };

    // "None" appears several times so most riders carry nothing.
    private static final String[] ITEMS =
        { NO_ITEMS, NO_ITEMS, NO_ITEMS, NO_ITEMS, NO_ITEMS, "Food", "Drink",
            "Phone", "Keys", "Wallet, Backpack" };
    // ----- Fields -----
    private Queue queue;
    private PriorityQueue priorityQueue;
    private Rider currentRider;
    private boolean currentRiderIsPriority;
    private boolean decisionScored;
    private Player player;
    private ArrayList<Rider> banList;
    private ArrayList<Rider> previousRiders;
    private Random random;
    private final GameSettings settings;
    private int arrivals;
    private int ridersServed;
    private int correctDecisions;
    private int incorrectDecisions;

    /** @return the immutable day settings */
    public GameSettings getSettings()
    {
        return settings;
    }

    /** @return arrivals still allowed today */
    public int getArrivalsRemaining()
    {
        return settings.getRiderLimit() - arrivals;
    }

    /** @return riders waiting across both lines */
    public int getWaitingRiderCount()
    {
        return queue.size() + priorityQueue.size();
    }

    /** @return whether all arrivals are exhausted and both lines are empty */
    public boolean isDayComplete()
    {
        return getArrivalsRemaining() == 0 && !hasWaitingRider();
    }

    /** @return riders removed from the lines */
    public int getRidersServed()
    {
        return ridersServed;
    }

    /** @return correct scored decisions */
    public int getCorrectDecisions()
    {
        return correctDecisions;
    }

    /** @return incorrect scored decisions */
    public int getIncorrectDecisions()
    {
        return incorrectDecisions;
    }

    /** @return percent correct, or zero before the first decision */
    public double getAccuracy()
    {
        int decisions = correctDecisions + incorrectDecisions;
        return decisions == 0 ? 0.0 : 100.0 * correctDecisions / decisions;
    }

    // ----------------------------------------------------------
    /**
     * Create a controller with its own random source.
     *
     * @param queue
     *            the line of waiting riders (must not be null)
     * @param player
     *            the player whose rating is tracked (must not be null)
     */
    public GameController(Queue queue, Player player)
    {
        this(queue, player, new Random());
    }


    // ----------------------------------------------------------
    /**
     * Create a controller with a supplied random source. Passing a seeded
     * Random makes rider generation repeatable, so tests do not depend on luck.
     *
     * @param queue
     *            the line of waiting riders (must not be null)
     * @param player
     *            the player whose rating is tracked (must not be null)
     * @param random
     *            source of randomness (must not be null)
     */
    public GameController(Queue queue, Player player, Random random)
    {
        this(queue, new PriorityQueue(), player, random);
    }


    /**
     * Creates a game with supplied lines, for fixed scenarios and repeatable
     * demos. Existing riders stay in their original FIFO order.
     *
     * @param queue
     *            regular waiting line
     * @param priorityQueue
     *            priority waiting line
     * @param player
     *            player whose rating is tracked
     * @param random
     *            random source for future arrivals
     * @throws IllegalArgumentException
     *             if any collaborator is null
     */
    public GameController(
        Queue queue,
        PriorityQueue priorityQueue,
        Player player,
        Random random)
    {
        this(queue, priorityQueue, player, random, GameSettings.NORMAL);
    }


    /**
     * @param queue regular line
     * @param priorityQueue priority line
     * @param player rating model
     * @param random arrival source
     * @param settings day length and scoring rules
     * @throws IllegalArgumentException for null inputs or an overfilled day
     */
    public GameController(Queue queue, PriorityQueue priorityQueue,
        Player player, Random random, GameSettings settings)
    {
        if (queue == null || priorityQueue == null || player == null
            || random == null || settings == null)
        {
            throw new IllegalArgumentException(
                "queues, player, random and settings must not be null");
        }
        arrivals = queue.size() + priorityQueue.size();
        if (arrivals > settings.getRiderLimit())
        {
            throw new IllegalArgumentException("preloaded riders exceed day limit");
        }
        this.settings = settings;
        this.queue = queue;
        this.priorityQueue = priorityQueue;
        this.currentRider = null;
        this.currentRiderIsPriority = false;
        this.player = player;
        this.random = random;
        this.banList = new ArrayList<Rider>();
        this.previousRiders = new ArrayList<Rider>();

        // Riders are generated without touching the queue, so a queue that
        // already holds riders is never disturbed by constructing a controller.
        for (int i = 0; i < STARTING_BANNED; i++)
        {
            Rider banned = generateRider();
            previousRiders.add(banned);
            addToBanList(banned);
        }
    }


    // ----------------------------------------------------------
    /**
     * Put the first rider in line. Call once before the game loop so the player
     * never starts at an empty line. Does nothing if someone is already
     * waiting.
     *
     * @return true if a rider is waiting afterwards
     */
    public boolean startGame()
    {
        if (!hasWaitingRider())
        {
            return getNewRider();
        }
        return true;
    }


    // ----------------------------------------------------------
    /**
     * Validates a menu choice typed by the user.
     *
     * @param input
     *            raw text from the view
     * @return true only if input parses as an integer from 1 to MENU_OPTIONS
     */
    public boolean isValid(String input)
    {
        if (input == null)
        {
            return false;
        }

        try
        {
            int choice = Integer.parseInt(input.trim());
            return choice >= 1 && choice <= MENU_OPTIONS;
        }
        catch (NumberFormatException e)
        {
            return false;
        }
    }


    // ----------------------------------------------------------
    /**
     * Removes the front rider from the line. A rider who breaks the rules is
     * added to the ban list on the way out, and every served rider is
     * remembered so they can return later.
     *
     * @return true if a rider was removed, false if the line was empty (the
     *             rating is never touched here)
     */
    public boolean serveNextRider()
    {
        if (currentRider == null)
        {
            return false;
        }

        if (breaksRules(currentRider))
        {
            addToBanList(currentRider);
        }

        if (currentRiderIsPriority && (!currentRider.hasPriority()
            || currentRider.hasFakePriorityPass()))
        {
            addToBanList(currentRider);
        }

        if (!previousRiders.contains(currentRider))
        {
            previousRiders.add(currentRider);
        }

        if (currentRiderIsPriority)
        {
            priorityQueue.dequeue();
        }
        else
        {
            queue.dequeue();
        }

        currentRider = null;
        currentRiderIsPriority = false;
        decisionScored = false;
        ridersServed++;

        return true;
    }


    // ----------------------------------------------------------
    /**
     * @return true if someone is waiting at the front of the line
     */
    public boolean hasWaitingRider()
    {
        return currentRider != null || !priorityQueue.isEmpty()
            || !queue.isEmpty();
    }


    // ----------------------------------------------------------
    /**
     * @return the player's current rating (read only, the view cannot set it)
     */
    public double getCurrentRating()
    {
        return player.getRating();
    }


    // ----------------------------------------------------------
    /**
     * @return the front rider's name, or "No current rider"
     */
    public String getFrontRiderName()
    {
        if (currentRider == null)
        {
            return "No rider selected.";
        }

        return currentRider.getName();
    }


    // ----------------------------------------------------------
    /**
     * @return the front rider's height in inches, or 0 if no rider is selected
     */
    public int getFrontRiderHeight()
    {
        if (currentRider == null)
        {
            return 0;
        }

        return currentRider.getHeight();
    }


    // ----------------------------------------------------------
    /**
     * @return the front rider's items, or "No current rider"
     */
    public String getFrontRiderItems()
    {
        if (currentRider == null)
        {
            return "No rider selected.";
        }

        return currentRider.getItems();
    }


    // ----------------------------------------------------------
    /**
     * @return the front rider's name, height and items, or "No riders are
     *             waiting."
     */
    public String getFrontRiderSummary()
    {
        if (currentRider == null)
        {
            return "No rider is currently being helped.";
        }

        return "Currently helping a rider.";
    }


    // ----------------------------------------------------------
    /**
     * Whether the front rider SHOULD be accepted: tall enough, not banned, and
     * carrying nothing.
     *
     * @return true if accepting is the correct choice; false if the rider
     *             should be rejected or no one is waiting
     */
    public boolean correctChoice()
    {
        if (currentRider == null)
        {
            return false;
        }

        if (!isHelpingCorrectQueue())
        {
            return false;
        }

        if (breaksRules(currentRider) || isBanned(currentRider))
        {
            return false;
        }

        if (currentRiderIsPriority)
        {
            return currentRider.hasPriority()
                && !currentRider.hasFakePriorityPass()
                && currentRider.isPriorityVerified();
        }

        return true;
    }


    // ----------------------------------------------------------
    /**
     * builds a new rider and adds it to the back of the line. with probability
     * RETURN_CHANCE the rider is someone who has already been served, which
     * gives the ban list a reason to exist. stops at the day's arrival limit.
     *
     * @return true if added; false when no arrivals remain today
     */
    public boolean getNewRider()
    {
        if (arrivals >= settings.getRiderLimit())
        {
            return false;
        }
        Rider rider;

        if (!previousRiders.isEmpty() && random.nextDouble() < RETURN_CHANCE)
        {
            int index = random.nextInt(previousRiders.size());
            Rider previous = previousRiders.get(index);
            // Each visit owns its items and verification state independently.
            rider = new Rider(
                previous.getName(),
                previous.getHeight(),
                previous.getItems(),
                previous.hasPriority(),
                previous.hasFakePriorityPass());
        }
        else
        {
            rider = generateRider();
        }

        if (random.nextBoolean())
        {
            priorityQueue.enqueue(rider);
        }
        else
        {
            queue.enqueue(rider);
        }

        arrivals++;
        return true;
    }


    private Rider getNextRider()
    {
        if (!priorityQueue.isEmpty())
        {
            return priorityQueue.peek();
        }

        return queue.peek();
    }


    // ----------------------------------------------------------
    /**
     * applies the rating consequence of the player's decision on the front
     * rider: +RATING_GAIN if correct, or the settings' mistake penalty.
     * scores a selected rider only once. call before serveNextRider(), since it
     * judges the selected rider. processDecision does both in order.
     *
     * @param accepted
     *            true if the player accepted the rider, false if rejected
     * @return true if the player's decision was correct; false if it was wrong
     *             or if no unscored rider was selected (no rating change)
     */
    public boolean calculateRatingChange(boolean accepted)
    {
        if (currentRider == null || decisionScored)
        {
            return false;
        }

        decisionScored = true;
        boolean correctDecision;

        if (!isHelpingCorrectQueue())
        {
            correctDecision = false;
        }
        else
        {
            correctDecision = (accepted == correctChoice());
        }

        if (correctDecision)
        {
            player.setRating(player.getRating() + RATING_GAIN);
            correctDecisions++;
        }
        else
        {
            player.setRating(player.getRating() - settings.getRatingLoss());
            incorrectDecisions++;
        }

        return correctDecision;
    }


    // ----------------------------------------------------------
    /**
     * One full turn: judge the decision, update the rating, remove the front
     * rider, without adding another arrival. The view calls only this, so it
     * cannot get the order of those steps wrong.
     *
     * @param accept
     *            true if the player accepted the rider, false if rejected
     * @return true if the decision was correct; false if wrong or no rider was
     *             waiting (nothing changes in that case)
     */
    public boolean processDecision(boolean accept)
    {
        if (currentRider == null)
        {
            return false;
        }

        boolean correct = calculateRatingChange(accept);

        serveNextRider();

        return correct;
    }


    // ----------------------------------------------------------
    /**
     * Adds a rider to the ban list.
     *
     * @param rider
     *            rider to ban
     * @return true if added; false if rider is null or already banned
     */
    public boolean addToBanList(Rider rider)
    {
        if (rider == null || isBanned(rider))
        {
            return false;
        }
        banList.add(rider);
        return true;
    }


    // ----------------------------------------------------------
    /**
     * @return a printable list of banned rider names
     */
    public String getBanList()
    {
        if (banList.isEmpty())
        {
            return "The ban list is empty.";
        }

        StringBuilder summary = new StringBuilder("Ban List:\n");

        for (Rider banned : banList)
        {
            summary.append(banned.getName()).append("\n");
        }

        return summary.toString();
    }


    // ----------------------------------------------------------
    /**
     * Takes away the front rider's items.
     *
     * @return true if items were removed; false if no one is waiting or the
     *             rider has no items
     */
    public boolean removeRiderItems()
    {
        if (currentRider == null)
        {
            return false;
        }

        if (currentRider.getItems().equals(NO_ITEMS))
        {
            return false;
        }

        currentRider.setItems(NO_ITEMS);
        return true;
    }

    // ----- Private helpers -----


    /** True if the rider is too short or still carrying items. */
    private boolean breaksRules(Rider rider)
    {
        return rider.getHeight() < MIN_HEIGHT
            || !rider.getItems().equals(NO_ITEMS);
    }


    /**
     * Ban check by identity of the person: name and height never change on a
     * Rider (items can), so those two fields decide whether it's the same
     * rider. This also catches a banned rider who is a different object.
     */
    private boolean isBanned(Rider rider)
    {
        for (Rider banned : banList)
        {
            if (banned.getName().equals(rider.getName())
                && banned.getHeight() == rider.getHeight())
            {
                return true;
            }
        }
        return false;
    }


    /** Builds a random rider without adding it to the queue. */
    private Rider generateRider()
    {
        String name = FIRST_NAMES[random.nextInt(FIRST_NAMES.length)] + " "
            + LAST_NAMES[random.nextInt(LAST_NAMES.length)];

        int height = random.nextInt(HEIGHT_RANGE) + MIN_RANDOM_HEIGHT;

        String items = ITEMS[random.nextInt(ITEMS.length)];

        boolean hasPriority = random.nextDouble() < PRIORITY_PASS_CHANCE;

        boolean fakePriorityPass = false;

        if (hasPriority)
        {
            fakePriorityPass = random.nextDouble() < FAKE_PRIORITY_PASS_CHANCE;
        }

        return new Rider(name, height, items, hasPriority, fakePriorityPass);
    }


    /**
     * Checks the selected priority rider without removing them.
     * 
     * @return feedback describing a missing, fake, or verified pass
     */
    public String verifyFrontPriority()
    {
        if (currentRider == null)
        {
            return "No current rider.";
        }

        if (!currentRiderIsPriority)
        {
            return "This person is not from the priority queue.";
        }

        if (!currentRider.hasPriority())
        {
            return "No priority pass.";
        }

        if (currentRider.hasFakePriorityPass())
        {
            return "Fake priority pass.";
        }

        if (currentRider.isPriorityVerified())
        {
            return "Priority pass was already verified.";
        }

        currentRider.verifyPriority();
        return "Real priority pass verified.";
    }


    /**
     * @return whether anyone is waiting in the priority line
     */
    public boolean hasPriorityQueueRider()
    {
        return !priorityQueue.isEmpty();
    }


    /**
     * @return whether the first priority-line rider has been verified
     */
    public boolean isFrontPriorityVerified()
    {
        if (priorityQueue.isEmpty())
        {
            return false;
        }

        return priorityQueue.peek().isPriorityVerified();
    }


    /**
     * @return a printable description of priority-line availability
     */
    public String getPriorityQueueSummary()
    {
        return priorityQueue.toString();
    }


    /**
     * @return whether the first priority-line rider holds a pass
     */
    public boolean frontRiderHasPriority()
    {
        if (priorityQueue.isEmpty())
        {
            return false;
        }

        return priorityQueue.peek().hasPriority();
    }


    /**
     * @return whether anyone is waiting in the regular line
     */
    public boolean hasRegularQueueRider()
    {
        return !queue.isEmpty();
    }


    /**
     * Selects the first priority rider without removing them.
     * 
     * @return false if empty or a scored rider still needs removal
     */
    public boolean helpPriorityQueue()
    {
        if (priorityQueue.isEmpty() || decisionScored)
        {
            return false;
        }

        currentRider = priorityQueue.peek();
        currentRiderIsPriority = true;

        return true;
    }


    /**
     * Selects the first regular rider without removing them.
     * 
     * @return false if empty or a scored rider still needs removal
     */
    public boolean helpRegularQueue()
    {
        if (queue.isEmpty() || decisionScored)
        {
            return false;
        }

        currentRider = queue.peek();
        currentRiderIsPriority = false;

        return true;
    }


    /**
     * @return whether the selected rider obeys priority-first order
     */
    public boolean isHelpingCorrectQueue()
    {
        if (currentRider == null)
        {
            return false;
        }

        if (currentRiderIsPriority)
        {
            return true;
        }

        return priorityQueue.isEmpty();
    }


    /**
     * @return whether a rider is selected for inspection or a decision
     */
    public boolean hasCurrentRider()
    {
        return currentRider != null;
    }
}
