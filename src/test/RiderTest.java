package test;

import ziplineGame.Rider;

public class RiderTest
    extends student.TestCase
{
    private Rider rider;

    public void setUp()
    {
        rider = new Rider("Alex", 60, "Backpack");
    }


    // ----------------------------------------------------------
    /**
     * Tests rider get name
     */
    public void testGetName()
    {
        assertEquals("Alex", rider.getName());
    }


    // ----------------------------------------------------------
    /**
     * Tests rider get height
     */
    public void testGetHeight()
    {
        assertEquals(60, rider.getHeight());
    }


    // ----------------------------------------------------------
    /**
     * Tests rider get items
     */
    public void testGetItems()
    {
        assertEquals("Backpack", rider.getItems());
    }


    // ----------------------------------------------------------
    /**
     * Tests rider set items
     */
    public void testSetItems()
    {
        assertTrue(rider.setItems("Phone"));

        assertEquals("Phone", rider.getItems());
    }


    // ----------------------------------------------------------
    /**
     * Tests setting rider objects to null. Rider should reject this bad input.
     */
    public void testSetItemsNull()
    {
        assertFalse(rider.setItems(null));

        assertEquals("Backpack", rider.getItems());
    }


    // ----------------------------------------------------------
    /**
     * Tests setting rider objects to no input. Rider should reject this bad
     * input.
     */
    public void testSetItemsEmpty()
    {
        assertFalse(rider.setItems(""));

        assertEquals("Backpack", rider.getItems());
    }


    // ----------------------------------------------------------
    /**
     * Tests "None" working properly to be rider having no items
     */
    public void testNoItems()
    {
        Rider rider2 = new Rider("Sam", 55, "None");

        assertEquals("None", rider2.getItems());
    }


    // ----------------------------------------------------------
    /**
     * Test if hasPriority works
     */
    public void testHasPriority()
    {
        Rider priorityRider = new Rider("Alex", 60, "None", true);

        assertTrue(priorityRider.hasPriority());
    }


    // ----------------------------------------------------------
    /**
     * Rider object without priority does not crash
     */
    public void testDoesNotHavePriority()
    {
        assertFalse(rider.hasPriority());
    }


    // ----------------------------------------------------------
    /**
     * Check if verifyPriority works
     */
    public void testVerifyPriority()
    {
        Rider priorityRider = new Rider("Alex", 60, "None", true, false);

        assertTrue(priorityRider.verifyPriority());
        assertTrue(priorityRider.isPriorityVerified());
    }


    // ----------------------------------------------------------
    /**
     * Test that isPriorityVerified properly returns false on fake priority
     * passes
     */
    public void testFakePriorityPass()
    {
        Rider fakeRider = new Rider("Sam", 60, "None", true, true);

        assertFalse(fakeRider.verifyPriority());
        assertFalse(fakeRider.isPriorityVerified());
    }


    /** Whitespace cannot replace an existing item description. */
    public void testBlankItemsRejected()
    {
        assertFalse(rider.setItems("   "));
        assertEquals("Backpack", rider.getItems());
        assertEquals("None", new Rider("Sam", 60, "   ").getItems());
    }


    /** Invalid identity values are rejected before they enter a queue. */
    public void testInvalidIdentity()
    {
        assertInvalidRider(null, 60);
        assertInvalidRider("", 60);
        assertInvalidRider("   ", 60);
        assertInvalidRider("Alex", -1);
        assertInvalidRider("Alex", 0);
    }


    /** Missing and forged passes cannot become verified. */
    public void testMissingPassCannotBeVerified()
    {
        assertFalse(rider.verifyPriority());
        assertFalse(rider.isPriorityVerified());
        assertFalse(rider.hasFakePriorityPass());
        Rider valid = new Rider("Valid", 60, "None", true);
        assertTrue(valid.verifyPriority());
        assertTrue(valid.verifyPriority());
        assertTrue(valid.isPriorityVerified());
    }


    private void assertInvalidRider(String name, int height)
    {
        try
        {
            new Rider(name, height, "None");
            fail("Expected an invalid identity to be rejected");
        }
        catch (IllegalArgumentException expected)
        {
            // Expected validation failure.
        }
    }

}
