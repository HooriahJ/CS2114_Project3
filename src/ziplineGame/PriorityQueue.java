
package ziplineGame;

// -------------------------------------------------------------------------
/**
 * Separate queue for priority riders
 */
public class PriorityQueue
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
     * Dequeue front rider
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
     * Check front of queue without removing
     * 
     * @return rider at front of queue. Null if queue is empty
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


    // ----------------------------------------------------------
    /**
     * toString for if riders are in the priority queue
     * 
     * @return whether priority queue is empty or if riders are in queue
     */
    public String toString()
    {
        if (front == null)
        {
            return "The priority queue is empty.";
        }

        return "There are riders waiting in the priority queue.";
    }
    /** @return the number of waiting riders */
    public int size()
    {
        return size;
    }
}
