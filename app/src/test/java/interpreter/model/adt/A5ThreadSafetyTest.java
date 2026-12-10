package interpreter.model.adt;

import interpreter.model.value.IntValue;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class A5ThreadSafetyTest {

    @Test
    void concurrentHeapAllocationsHaveUniqueAddresses()
            throws Exception {

        IHeap heap = new MyHeap();

        try (var executor = Executors.newFixedThreadPool(8)) {

            var tasks = IntStream.range(0, 2000)
                    .mapToObj(i -> (Callable<Integer>) () ->
                            heap.allocate(new IntValue(i))
                    )
                    .toList();

            var futures = executor.invokeAll(tasks);

            Set<Integer> addresses = new HashSet<>();

            for (var future : futures) {
                addresses.add(future.get());
            }

            assertEquals(2000, addresses.size());
            assertEquals(2000, heap.getContent().size());
        }
    }

    @Test
    void concurrentListAddsKeepAllValues()
            throws Exception {

        IList<Integer> list = new MyList<>();

        try (var executor = Executors.newFixedThreadPool(8)) {

            var tasks = IntStream.range(0, 2000)
                    .mapToObj(i -> (Callable<Void>) () -> {
                        list.add(i);
                        return null;
                    })
                    .toList();

            var futures = executor.invokeAll(tasks);

            for (var future : futures) {
                future.get();
            }
        }

        assertEquals(2000, list.size());
        assertEquals(2000, new HashSet<>(list.toList()).size());
    }

    @Test
    void dictionaryCopyIsIndependent()
            throws Exception {

        IDictionary<String, Integer> original =
                new MyDictionary<>();

        original.put("a", 10);

        IDictionary<String, Integer> copy = original.copy();

        assertNotSame(original, copy);
        assertEquals(10, copy.lookup("a"));

        copy.update("a", 20);
        copy.put("b", 30);

        assertEquals(10, original.lookup("a"));
        assertEquals(20, copy.lookup("a"));
        assertFalse(original.isDefined("b"));
        assertTrue(copy.isDefined("b"));
    }

    @Test
    void concurrentDictionaryPutsKeepAllEntries()
            throws Exception {

        IDictionary<Integer, Integer> dictionary =
                new MyDictionary<>();

        try (var executor = Executors.newFixedThreadPool(8)) {

            var tasks = IntStream.range(0, 2000)
                    .mapToObj(i -> (Callable<Void>) () -> {
                        dictionary.put(i, i);
                        return null;
                    })
                    .toList();

            var futures = executor.invokeAll(tasks);

            for (var future : futures) {
                future.get();
            }
        }

        assertEquals(2000, dictionary.toMap().size());
    }
}