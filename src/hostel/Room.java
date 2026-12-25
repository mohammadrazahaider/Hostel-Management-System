
package hostel;

public class Room {
    private int roomNumber;
    private int capacity;
    private int occupied;

    public Room(int roomNumber, int capacity) {
        this.roomNumber = roomNumber;
        this.capacity = capacity;
        this.occupied = 0;
    }

    public int getRoomNumber() {
        return roomNumber;
    }

    public int getCapacity() {
        return capacity;
    }

    public int getOccupied() {
        return occupied;
    }

    public int getAvailableBeds() {
        return capacity - occupied;
    }

    public boolean allocateBed() {
        if (occupied < capacity) {
            occupied++;
            return true;
        }
        return false;
    }

    public void vacateBed() {
        if (occupied > 0) {
            occupied--;
        }
    }
}

