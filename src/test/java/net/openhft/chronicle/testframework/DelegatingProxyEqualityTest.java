/*
 * Copyright 2013-2026 chronicle.software; SPDX-License-Identifier: Apache-2.0
 */
package net.openhft.chronicle.testframework;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DelegatingProxyEqualityTest {

    interface DeskList extends List<String> {
    }

    public interface Named {
        boolean equals(Named other);
    }

    @Test
    void runnableProxyIsEqualToItself() {
        AtomicInteger calls = new AtomicInteger();
        Runnable delegate = calls::incrementAndGet;
        Runnable proxy = Delegation.of(delegate).as(Runnable.class).build();
        Runnable other = Delegation.of((Runnable) () -> {
        }).as(Runnable.class).build();

        assertTrue(proxy.equals(proxy));
        assertFalse(proxy.equals(other));
        assertFalse(proxy.equals(null));
        assertEquals(delegate.hashCode(), proxy.hashCode());

        Set<Runnable> set = new HashSet<>();
        Map<Runnable, String> map = new HashMap<>();
        set.add(proxy);
        map.put(proxy, "active");
        assertTrue(set.contains(proxy));
        assertEquals("active", map.get(proxy));

        proxy.run();
        assertEquals(1, calls.get());
    }

    @Test
    void listProxyRemainsInterchangeableWithEqualListsAsMapAndSetKey() {
        List<String> values = Collections.singletonList("London");
        DeskList proxy = Delegation.of(values).as(DeskList.class).toStringFunction(list -> "desks").build();
        List<String> copy = new ArrayList<>(values);
        List<String> different = Collections.singletonList("Paris");

        assertEquals("desks", proxy.toString());
        assertTrue(proxy.equals(proxy));
        assertTrue(proxy.equals(copy));
        assertTrue(copy.equals(proxy));
        assertFalse(proxy.equals(different));
        assertEquals(copy.hashCode(), proxy.hashCode());

        Map<List<?>, String> lookup = new HashMap<>();
        lookup.put(proxy, "active");
        assertEquals("active", lookup.get(copy));
        assertEquals("active", lookup.get(proxy));
        lookup.clear();
        lookup.put(copy, "active");
        assertEquals("active", lookup.get(proxy));

        Set<List<?>> set = new HashSet<>();
        set.add(proxy);
        assertTrue(set.contains(copy));
        assertTrue(set.contains(proxy));
        assertFalse(set.contains(different));
    }

    @Test
    void anInterfaceOverloadOfEqualsStillCallsTheDelegate() {
        Named delegate = other -> false;
        Named proxy = Delegation.of(delegate).as(Named.class).build();
        assertFalse(proxy.equals(proxy));
    }
}
