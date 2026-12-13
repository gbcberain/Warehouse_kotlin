package gbc.sa.warehouse.utils;

/** Copy limits and sequential dispatch shared by both printer transports. */
final class PrintCopies {
    static final int MIN = 1, MAX = 3;
    private int count = MIN;

    int get() { return count; }
    void increase() { if (count < MAX) count++; }
    void decrease() { if (count > MIN) count--; }

    interface Copy { void send(int number) throws Exception; }

    static void send(int count, Copy copy) throws Exception {
        if (count < MIN || count > MAX) throw new IllegalArgumentException("Copies must be between 1 and 3");
        // Stop on the first error; never silently retry a partially printed copy.
        for (int number = 1; number <= count; number++) copy.send(number);
    }
}
