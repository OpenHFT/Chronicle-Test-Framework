/*
 * Copyright 2013-2026 chronicle.software; SPDX-License-Identifier: Apache-2.0
 */
package net.openhft.chronicle.testframework;

import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import java.util.ArrayList;

import static java.util.stream.Collectors.toList;
import static org.junit.jupiter.api.Assertions.*;

class CombinationInputTest {

    @Test
    void collectionIsCopiedButArrayIsBorrowedUntilTraversal() {
        List<Integer> items = new ArrayList<>(Collections.singleton(1));
        Stream<Set<Integer>> copied = Combination.of(items);
        items.set(0, 2);
        assertTrue(copied.anyMatch(s -> s.contains(1)));

        Integer[] elements = {1};
        Stream<Set<Integer>> borrowed = Combination.of(elements);
        elements[0] = 2;
        assertTrue(borrowed.anyMatch(s -> s.contains(2)));
    }

    @Test
    void combinationCanStartTraversingFortyItems() {
        final Integer[] items = IntStream.range(0, 40).boxed().toArray(Integer[]::new);
        final Iterator<Set<Integer>> it = Combination.of(items).iterator();
        assertNotNull(it.next());
        assertNotNull(it.next());
    }

    @Test
    void combinationConsumesInputStreamEagerly() {
        final AtomicInteger consumed = new AtomicInteger();
        final Stream<Set<Integer>> combinations = Combination.of(Stream.of(1, 2, 3).peek(x -> consumed.incrementAndGet()));
        assertEquals(3, consumed.get());
        assertEquals(8, combinations.count());
    }

    @Test
    void combinationCollapsesDuplicatesWithinEachSet() {
        final List<Set<Integer>> actual = Combination.of(1, 1).collect(toList());
        assertEquals(4, actual.size());
        assertEquals(1, Collections.frequency(actual, Collections.emptySet()));
        assertEquals(3, Collections.frequency(actual, Collections.singleton(1)));
    }
}
