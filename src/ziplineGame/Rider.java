
package ziplineGame;

/** A rider identity with mutable items and per-visit pass verification. */
public class Rider
{
    private final String name;
    private final int height;
    private String items;
    private boolean hasPriority;
    private boolean fakePriorityPass;
    private boolean priorityVerified;

    // ----------------------------------------------------------
    /**
     * Create a new Rider object.
     * 
     * @param name
     *            - name of rider
     * @param height
     *            - height of rider
     * @param items
     *            - items rider have. "None" means no items
     */
    public Rider(String name, int height, String items)
    {
        this(name, height, items, false, false);
    }


    // ----------------------------------------------------------
    /**
     * Create a new Rider object with priority properties.
     * 
     * @param name
     *            - name of rider
     * @param height
     *            - height of rider
     * @param items
     *            - items rider have. "None" means no items
     * @param hasPriority
     *            - whether rider has priority or not
     */
    public Rider(String name, int height, String items, boolean hasPriority)
    {
        this(name, height, items, hasPriority, false);
    }


    /**
     * Creates a new visit with an initially unverified pass.
     * 
     * @param name
     *            nonblank rider name
     * @param height
     *            positive height in inches
     * @param items
     *            items carried; "None" means no items
     * @param hasPriority
     *            whether the rider carries a priority pass
     * @param fakePriorityPass
     *            whether that pass is forged
     * @throws IllegalArgumentException
     *             for an invalid name or height
     */
    public Rider(
        String name,
        int height,
        String items,
        boolean hasPriority,
        boolean fakePriorityPass)
    {
        if (name == null || name.trim().isEmpty() || height <= 0)
        {
            throw new IllegalArgumentException(
                "riders need a nonblank name and positive height");
        }
        this.name = name;
        this.height = height;

        if (items == null || items.trim().isEmpty())
        {
            this.items = "None";
        }
        else
        {
            this.items = items;
        }

        this.hasPriority = hasPriority;
        this.fakePriorityPass = fakePriorityPass;
        this.priorityVerified = false;
    }


    // ----------------------------------------------------------
    /**
     * Get name of rider
     * 
     * @return name
     */
    public String getName()
    {
        return name;
    }


    // ----------------------------------------------------------
    /**
     * Get height of rider
     * 
     * @return rider
     */
    public int getHeight()
    {
        return height;
    }


    // ----------------------------------------------------------
    /**
     * Get items of rider. "None" means no items
     * 
     * @return items
     */
    public String getItems()
    {
        return items;
    }


    /**
     * Changes carried items without changing rider identity or verification.
     * 
     * @param changeItems
     *            nonblank description, or "None" for no items
     * @return false for null/blank input, leaving existing items unchanged
     */
    public boolean setItems(String changeItems)
    {
        if (changeItems == null || changeItems.trim().isEmpty())
        {
            return false;
        }

        items = changeItems;
        return true;
    }


    // ----------------------------------------------------------
    /**
     * Get if rider has priority. True if yes, False if no
     * 
     * @return hasPriority
     */
    public boolean hasPriority()
    {
        return hasPriority;
    }


    // ----------------------------------------------------------
    /**
     * Riders may have fake priority passes. Returns true if the priority pass
     * is fake, false otherwise.
     * 
     * @return fakePriorityPass
     */
    public boolean hasFakePriorityPass()
    {
        return fakePriorityPass;
    }


    // ----------------------------------------------------------
    /**
     * Check if user has checked user priority
     * 
     * @return priorityVerified
     */
    public boolean isPriorityVerified()
    {
        return priorityVerified;
    }


    // ----------------------------------------------------------
    /**
     * Check if someone has a priority pass and that it is real
     * 
     * @return true if the person has a real priority pass, false if they don't
     *             have one or have a fake one
     */
    public boolean verifyPriority()
    {
        if (!hasPriority || fakePriorityPass)
        {
            return false;
        }

        priorityVerified = true;
        return true;
    }
}
