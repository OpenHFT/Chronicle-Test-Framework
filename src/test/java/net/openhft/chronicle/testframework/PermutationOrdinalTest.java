/*
 * Copyright 2013-2026 chronicle.software; SPDX-License-Identifier: Apache-2.0
 */
package net.openhft.chronicle.testframework;

import org.junit.jupiter.api.Test;
import java.util.Collections;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;
import java.util.stream.IntStream;
import static java.util.stream.Collectors.toList;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PermutationOrdinalTest {
    @Test
    void lastOrdinalReversesAllItems() {
        for (int size : new int[] {13, 14, 20}) {
            List<Integer> items = IntStream.range(0, size).boxed().collect(toList());
            List<Integer> result = Permutation.permutation(Permutation.factorial(size) - 1, items);
            Collections.reverse(items);
            assertEquals(items, result);
        }
    }

    @Test
    void remainderRetainsTheHighBitAtTwoToTheThirtyFirst() {
        List<Integer> items = IntStream.range(0, 14).boxed().collect(toList());
        List<Integer> result = Permutation.permutation(1L << 31, items);
        long ordinal = 0;
        for (Integer value : result) {
            int index = items.indexOf(value);
            ordinal += index * Permutation.factorial(items.size() - 1);
            items.remove(index);
        }
        assertEquals(1L << 31, ordinal);
    }
    @Test
    void permutationRejectsOutOfRangeOrdinal() {
        final List<Integer> items = Arrays.asList(1, 2, 3);
        assertThrows(IllegalArgumentException.class, () -> Permutation.permutation(-1, items));
        assertThrows(IllegalArgumentException.class, () -> Permutation.permutation(6, items));
    }

    @Test
    void permutationRejectsMoreThanTwentyItems() {
        final List<Integer> items = Collections.nCopies(21, 0);
        assertThrows(IllegalArgumentException.class, () -> Permutation.permutation(0, items));
    }

    @Test
    void permutationRejectsNullItems() {
        assertThrows(NullPointerException.class, () -> Permutation.permutation(0, null));
    }

    @Test
    void ofRejectsMoreThanTwentyItems() {
        assertThrows(IllegalArgumentException.class, () -> Permutation.of(Collections.nCopies(21, 0)));
        assertThrows(IllegalArgumentException.class, () -> Permutation.of(new Integer[21]));
        assertThrows(IllegalArgumentException.class, () -> Permutation.of(Stream.generate(() -> 0).limit(21)));
    }

    @Test
    void ofStreamRejectsNull() {
        assertThrows(NullPointerException.class, () -> Permutation.of((Stream<Object>) null));
    }

}
