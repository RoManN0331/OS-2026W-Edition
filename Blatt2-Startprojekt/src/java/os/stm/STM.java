package os.stm;

import java.util.function.Function;

public final class STM {

    private STM() { }

    /**
     * Executes body as a transaction and returns its result. The body may run several times.
     * An exception thrown by the body discards all writes and is passed on to the caller.
     */
    public static <R> R atomic(Function<? super Tx, ? extends R> body) {
        throw new UnsupportedOperationException("Aufgabe 2");
    }
}
