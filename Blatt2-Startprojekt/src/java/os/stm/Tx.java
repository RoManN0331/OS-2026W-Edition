package os.stm;

/** One attempt to execute a transaction. Used by a single thread only. */
public final class Tx {

    Tx() { }

    /** Reads a reference; sees the transaction's own writes. */
    public <T> T get(Ref<T> ref) {
        throw new UnsupportedOperationException("Aufgabe 2");
    }

    /** Buffers a write; it becomes visible to others at commit. */
    public <T> void set(Ref<T> ref, T value) {
        throw new UnsupportedOperationException("Aufgabe 2");
    }

    /**
     * Abandons this attempt and blocks until a reference read so far has changed.
     * Never returns normally; the result type only permits "return tx.retry();".
     */
    public <R> R retry() {
        throw new UnsupportedOperationException("Aufgabe 4");
    }
}
