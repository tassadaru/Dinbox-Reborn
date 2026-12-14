package dinboxfix;

import java.util.Collections;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collector;

/**
 * fix12: stand-ins for the few static Java 8 interface methods Media3/Guava call (Comparator.comparing,
 * Function.identity, Collector.of), so the Media3 dex also loads on Android 5-7. They only run on Android 8+.
 */
public final class J8 {
    private J8() { }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static Comparator comparing(final Function key) {
        return new Comparator() {
            @Override
            public int compare(Object a, Object b) { return ((Comparable) key.apply(a)).compareTo(key.apply(b)); }
        };
    }

    @SuppressWarnings("rawtypes")
    public static Function identity() {
        return new Function() { @Override public Object apply(Object o) { return o; } };
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static Collector of(Supplier s, BiConsumer acc, BinaryOperator comb, Function fin, Collector.Characteristics... ch) {
        return new C(s, acc, comb, fin, ch);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static Collector of(Supplier s, BiConsumer acc, BinaryOperator comb, Collector.Characteristics... ch) {
        Collector.Characteristics[] all = new Collector.Characteristics[ch.length + 1];
        System.arraycopy(ch, 0, all, 0, ch.length);
        all[ch.length] = Collector.Characteristics.IDENTITY_FINISH;
        return new C(s, acc, comb, identity(), all);
    }

    @SuppressWarnings("rawtypes")
    private static final class C implements Collector {
        private final Supplier s; private final BiConsumer acc; private final BinaryOperator comb; private final Function fin; private final Set chars;

        @SuppressWarnings("unchecked")
        C(Supplier s, BiConsumer acc, BinaryOperator comb, Function fin, Collector.Characteristics[] ch) {
            this.s = s; this.acc = acc; this.comb = comb; this.fin = fin;
            EnumSet<Collector.Characteristics> set = EnumSet.noneOf(Collector.Characteristics.class);
            Collections.addAll(set, ch);
            this.chars = Collections.unmodifiableSet(set);
        }

        @Override public Supplier supplier() { return s; }
        @Override public BiConsumer accumulator() { return acc; }
        @Override public BinaryOperator combiner() { return comb; }
        @Override public Function finisher() { return fin; }
        @Override public Set characteristics() { return chars; }
    }
}
