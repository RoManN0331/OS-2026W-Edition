package os.stm;

import java.util.Optional;

/** FIFO buffer for several producers and consumers, built from transactions only. */
public final class BoundedBuffer<E> {

    public BoundedBuffer(int capacity) {
        throw new UnsupportedOperationException("Aufgabe 4");
    }

    /** Blocks while the buffer is full. Returns false if the buffer is closed. */
    public boolean put(E element) {
        throw new UnsupportedOperationException("Aufgabe 4");
    }

    /** Blocks while the buffer is empty. Returns an empty Optional once it is closed and drained. */
    public Optional<E> take() {
        throw new UnsupportedOperationException("Aufgabe 4");
    }

    public void close() {
        throw new UnsupportedOperationException("Aufgabe 4");
    }
}
