package org.threads.cinema;

import java.util.concurrent.locks.ReentrantLock;

/**
 * Hall implementation that protects each seat with its own lock.
 * Group requests (all or nothing). Lock order acquisition, to avoid deadlocks,
 * is controlled by {@code orderedGroups} flag.
 */
class HallPerSeatLock extends Hall {
    private final boolean orderedGroups;
    private final ReentrantLock[] locks;

    /**
     * Creates a hall that acquires group locks seat-number ordering.
     */
    HallPerSeatLock() {
        this(false);
    }

    /**
     * Creates a per-seat-lock hall with the requested lock-order strategy.
     *
     * @param orderedGroups {@code true} to sort seats before acquiring locks
     */
    HallPerSeatLock(boolean orderedGroups) {
        this.orderedGroups = orderedGroups;
        locks = new ReentrantLock[seats.length];
        for (int i = 0; i < locks.length; i++) {
            locks[i] = new ReentrantLock();
        }
    }

    /**
     * Books a single seat.
     *
     * @param seatNumber seat to book
     * @param customer customer name
     * @return true if seat is booked
     */
    @Override
    public boolean tryBook(int seatNumber, String customer) {
        try {
            locks[seatNumber].lock();
            return checkAndBook(seats[seatNumber], customer);
        }
        finally {
            locks[seatNumber].unlock();
        }
    }

    /**
     * Books a group of seats (all or nothing).
     * This method is used by a {@link CustomerGroupBooking} thread
     * that picks group different random seats per attempt.
     *
     * @param seatsToBook seat numbers to book
     * @param customer customer name
     * @return true if seats group is booked
     */
    @Override
    public boolean tryBook(int[] seatsToBook, String customer) {
        if (!validSeatGroup(seatsToBook)) return false;
        try {
            for (int i : seatsToBook) {
                locks[i].lock();
            }
            for (int i : seatsToBook) {
                if (!seats[i].isFree()) return false;
            }
            for (int i : seatsToBook) {
                checkAndBook(seats[i], customer);
            }
            return true;
        }
        finally {
            for (int i : seatsToBook) {
                locks[i].unlock();
            }
        }
    }
}
