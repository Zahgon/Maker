/*
 *  Copyright 2021 Cojen.org
 *
 *  Licensed under the Apache License, Version 2.0 (the "License");
 *  you may not use this file except in compliance with the License.
 *  You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *  limitations under the License.
 */
package org.cojen.maker;

import java.lang.invoke.VarHandle;
import java.lang.ref.WeakReference;
import java.lang.ref.ReferenceQueue;

/**
 * Simple cache of weakly referenced values.
 *
 * @author Brian S O'Neill
 */
final class WeakCache<K, V> extends ReferenceQueue<Object> {

    private Entry<K, V>[] mEntries;

    private int mSize;

    @SuppressWarnings({ "unchecked" })
    public WeakCache() {
        // Initial capacity must be a power of 2.
        mEntries = new Entry[2];
    }

    /**
     * Can be called without explicit synchronization, but entries can appear to go missing.
     * Double check with synchronization.
     */
    public V get(K key) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * @return replaced value, or null if none
     */
    @SuppressWarnings({ "unchecked" })
    public synchronized V put(K key, V value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Caller must be synchronized.
     *
     * @param ref not null
     */
    @SuppressWarnings({ "unchecked" })
    private void cleanup(Object ref) {
        var entries = mEntries;
        do {
            var cleared = (Entry<K, V>) ref;
            int ix = cleared.mHash & (entries.length - 1);
            for (Entry<K, V> e = entries[ix], prev = null; e != null; e = e.mNext) {
                if (e == cleared) {
                    if (prev == null) {
                        entries[ix] = e.mNext;
                    } else {
                        prev.mNext = e.mNext;
                    }
                    mSize--;
                    break;
                } else {
                    prev = e;
                }
            }
        } while ((ref = poll()) != null);
    }

    private static final class Entry<K, V> extends WeakReference<V> {

        final K mKey;

        final int mHash;

        Entry<K, V> mNext;

        Entry(K key, V value, int hash, WeakCache<K, V> cache) {
            super(value, cache);
            mKey = key;
            mHash = hash;
        }
    }
}
