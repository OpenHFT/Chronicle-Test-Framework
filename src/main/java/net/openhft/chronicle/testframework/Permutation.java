/*
 * Copyright 2013-2026 chronicle.software; SPDX-License-Identifier: Apache-2.0
 */
/*
 *
 * Copyright (c) 2006-2020, Speedment, Inc. All Rights Reserved.
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); You may not
 * use this file except in compliance with the License. You may obtain a copy of
 * the License at:
 *
 * https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS, WITHOUT
 * WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the
 * License for the specific language governing permissions and limitations under
 * the License.
 */
package net.openhft.chronicle.testframework;

import net.openhft.chronicle.testframework.internal.PermutationUtil;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.List;
import java.util.stream.Stream;

import static java.util.Objects.requireNonNull;

/**
 * Utility methods for generating permutations of small collections. Intended
 * mainly for test cases where exploring every ordering is useful.
 * <p>
 * The factorial growth of permutations means performance drops quickly as the
 * number of elements increases; in practice it is viable only for modest list
 * sizes. Consider sampling when dealing with larger collections.
 * <p>
 * General permutation support from
 * https://minborgsjavapot.blogspot.com/2015/07/java-8-master-permutations.html
 *
 * @author Per Minborg
 */
public final class Permutation {

    // Suppresses default constructor, ensuring non-instantiability.
    private Permutation() {
    }

    /**
     * Returns the factorial (n!) for the given {@code n} value.
     *
     * @param n value between 0 and 20 inclusive
     * @return the factorial (n!) for the given {@code n} value
     * @throws IllegalArgumentException if {@code n < 0} or {@code n > 20}
     */
    public static long factorial(final int n) {
        return PermutationUtil.factorial(n);
    }

    /**
     * Returns the {@code no}-th permutation of the given {@code items} as a List.
     * <p>
     * Permutations are numbered from zero, in the same order as they are produced by
     * {@link #of(Collection)}, so {@code no} must satisfy
     * {@code 0 <= no < factorial(items.size())}.
     *
     * @param no    ordinal of the permutation, from zero (inclusive) to
     *              {@code factorial(items.size())} (exclusive)
     * @param items List of at most 20 items to permute
     * @param <T>   Type of the elements
     * @return the {@code no}-th permutation of the given {@code items}
     * @throws NullPointerException     if {@code items} is {@code null}
     * @throws IllegalArgumentException if {@code no} is negative, if {@code no >= factorial(items.size())},
     *                                  or if {@code items} contains more than 20 elements
     */
    public static <T> List<T> permutation(final long no, @NotNull final List<T> items) {
        // Check if the permutation number is negative and throw an exception if it is
        if (no < 0) {
            throw new IllegalArgumentException("no is negative: " + no);
        }
        // Check if the provided items list is null
        requireNonNull(items, "items must not be null");
        // Utilise PermutationUtil to compute the permutation and return the result
        return PermutationUtil.permutation(no, items);
    }

    /**
     * Creates and returns a Stream of all permutations of the provided {@code items} array.
     * <p>
     * Note that the number of permutations increases very rapidly as the length of
     * the provided {@code items} array increases. The input may contain at most 20 items.
     *
     * @param items to create permutations for
     * @param <T>   type of the elements
     * @return a Stream of all permutations of the provided {@code items} array
     * @throws NullPointerException     if the provided {@code items} array is {@code null}.
     * @throws IllegalArgumentException if more than 20 items are supplied
     */
    @SafeVarargs
    @SuppressWarnings("varargs")
    public static <T> Stream<List<T>> of(@NotNull final T... items) {
        requireNonNull(items);
        return PermutationUtil.of(items);
    }

    /**
     * Creates and returns a Stream of all permutations of the provided {@code items} list.
     * <p>
     * This method generates a stream that contains all possible arrangements of the elements
     * within the provided {@code items} list.
     * <p>
     * Note that the number of permutations increases very rapidly as the length of
     * the provided {@code items} list increases, so use with caution with large lists.
     * The input may contain at most 20 items.
     *
     * @param items List of items to create permutations for
     * @param <T>   Type of the elements
     * @return a Stream containing all permutations of the provided {@code items} list
     * @throws NullPointerException     if the provided {@code items} list is {@code null}
     * @throws IllegalArgumentException if more than 20 items are supplied
     */
    public static <T> Stream<List<T>> of(@NotNull final Collection<T> items) {
        requireNonNull(items, "items must not be null");
        return PermutationUtil.of(items);
    }

    /**
     * Creates and returns a Stream of all permutations of the provided {@code items} stream.
     * <p>
     * This method generates a stream that contains all possible arrangements of the elements
     * within the provided {@code items} stream.
     * <p>
     * Note that the number of permutations increases very rapidly as the length of
     * the provided {@code items} stream increases, so use with caution with large streams.
     * The input may contain at most 20 items.
     * <p>
     * It is unspecified if the method lazily consumes the provided stream before providing
     * the result or not.
     *
     * @param items Stream of items to create permutations for; must not be {@code null}
     * @param <T>   Type of the elements
     * @return a Stream containing all permutations of the provided {@code items} stream
     * @throws NullPointerException     if the provided {@code items} stream is {@code null}
     * @throws IllegalArgumentException if more than 20 items are supplied
     */
    public static <T> Stream<List<T>> of(@NotNull final Stream<T> items) {
        return PermutationUtil.of(items);
    }
}
