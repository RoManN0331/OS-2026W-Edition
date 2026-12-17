package os.stm;

/** A transactional reference. The values it holds must be immutable. */
public final class Ref<T> {

    public Ref(T initial) {
        throw new UnsupportedOperationException("Aufgabe 2");
    }

    /** The most recently committed value, read outside of any transaction. */
    public T value() {
        throw new UnsupportedOperationException("Aufgabe 2");
    }
}
