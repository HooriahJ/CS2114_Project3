package ziplineGame;

// -------------------------------------------------------------------------
/**
 * Queue for rider objects
 */
public class Queue
{
    private Node front;
    private Node rear;
    private int size;

    private class Node
    {
        Rider rider;
        Node next;

        Node(Rider rider)
        {
            this.rider = rider;
            this.next = null;
        }
    }

    // ----------------------------------------------------------
    /**
     * Enqueue a rider
     * 
     * @param rider
     * @return true if successful, false if not
     */
    public boolean enqueue(Rider rider)
    {
        if (rider == null)
        {
            return false;
        }
        Node newNode = new Node(rider);
        size++;
        if (front == null)
        {
            front = newNode;
            rear = newNode;
        }
        else
        {
            rear.next = newNode;
            rear = newNode;
        }
        return true;
    }


    // ----------------------------------------------------------
    /**
     * Dequeue the rider at the front of the queue
     * 
     * @return true if successful, false if not
     */
    public boolean dequeue()
    {
        if (front == null)
        {
            return false;
        }
        front = front.next;
        size--;
        if (front == null)
        {
            rear = null;
        }
        return true;
    }


    // ----------------------------------------------------------
    /**
     * Check top of queue without removing
     * 
     * @return null if queue is empty, front rider if not
     */
    public Rider peek()
    {
        if (front == null)
        {
            return null;
        }
        return front.rider;
    }


    // ----------------------------------------------------------
    /**
     * Check if queue is empty
     * 
     * @return true if queue is empty
     */
    public boolean isEmpty()
    {
        return front == null;
    }

    /** @return the number of waiting riders */
    public int size()
    {
        return size;
    }
}
