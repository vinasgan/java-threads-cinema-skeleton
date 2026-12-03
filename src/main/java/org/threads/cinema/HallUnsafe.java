package org.threads.cinema;

/**
 * Hall implementation without synchronization.
 * It demonstrates races in concurrent seat booking.
 */
class HallUnsafe extends Hall {
    @Override
    public boolean tryBook(int seatNumber, String customer) {
        return checkAndBook(seats[seatNumber], customer);
    }

    @Override
    public boolean tryBook(int[] seatsToBook, String customer) {
        if (!validSeatGroup(seatsToBook)) return false;
        for (int i : seatsToBook) {
            if (!seats[i].isFree()) return false;
        }
        for (int i : seatsToBook) {
            checkAndBook(seats[i], customer);
        }
        return true;
    }
}
