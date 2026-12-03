package org.threads.cinema;

/**
 * Hall implementation that synchronizes every booking with a global lock.
 */
class HallGlobalLock extends Hall {
    @Override
    public boolean tryBook(int seatNumber, String customer) {
        synchronized (seats) {
            return checkAndBook(seats[seatNumber], customer);
        }
    }

    @Override
    public boolean tryBook(int[] seatsToBook, String customer) {
        if (!validSeatGroup(seatsToBook)) return false;
        synchronized (seats) {
            for (int i : seatsToBook) {
                if (!seats[i].isFree()) return false;
            }
            for (int i : seatsToBook) {
                checkAndBook(seats[i], customer);
            }
        }
        return true;
    }
}
