/*
 *  Copyright 2020 Cojen.org
 *
 *  Licensed under the Apache License, Version 2.0 (the "License");
 *  you may not use this file except in compliance with the License.
 *  You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *  limitations under the License.
 */
package org.cojen.maker;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.lang.ref.WeakReference;
import java.util.Arrays;
import java.util.Map;
import java.util.Objects;
import java.util.WeakHashMap;

/**
 * Support for loading exact constants into generated classes.
 *
 * @author Brian S O'Neill
 * @hidden
 */
public abstract class ConstantsRegistry {

    private static WeakHashMap<ClassLoader, WeakReference<ConstantsRegistry>> cRegistries;

    private Map<Class, Object> mConstants;

    protected ConstantsRegistry() {
    }

    /**
     * Add an entry and return the slot assigned to it.
     *
     * @throws NullPointerException if the value is null
     */
    static int add(TheClassMaker cm, Object value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Called when the class definition is finished, to make the constants loadable.
     *
     * @param lookup can be null if class loader is a ClassInjector.Group.
     */
    static void finish(TheClassMaker cm, MethodHandles.Lookup lookup, Class clazz) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Finds the constant assigned to the given slot. This is a dynamic bootstrap method.
     *
     * @param type unused
     * @param slot if bit 31 is set, then also remove the constant
     * @throws NullPointerException if the constant isn't found
     */
    public static Object find(MethodHandles.Lookup lookup, String name, Class<?> type, int slot) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Defines a ConstantsRegistry subclass in the class loader of the given lookup. The
     * returned instance is a singleton, strongly referenced to prevent premature GC.
     */
    private static ConstantsRegistry defineRegistry(MethodHandles.Lookup lookup) {
        String className = "registry";
        String pn = lookup.lookupClass().getPackageName();
        if (!pn.isEmpty()) {
            className = pn + '.' + className;
        }
        var cm = (TheClassMaker) ClassMaker.begin(className, lookup).synthetic();
        cm.extend(ConstantsRegistry.class);
        cm.addField(ConstantsRegistry.class, "_").static_().final_().synthetic();
        cm.addConstructor().private_().synthetic();
        MethodMaker mm = cm.addClinit();
        mm.field("_").set(mm.new_(cm));
        // The hidden class must also be strongly referenced by the class loader.
        Class<?> clazz = cm.finishHidden(true).lookupClass();
        VarHandle vh;
        try {
            vh = lookup.findStaticVarHandle(clazz, "_", ConstantsRegistry.class);
        } catch (Exception e) {
            throw TheClassMaker.toUnchecked(e);
        }
        return (ConstantsRegistry) vh.get();
    }

    private static final class Entries {

        Object[] mValues;

        int mSize;

        Entries(Object first) {
            (mValues = new Object[4])[0] = first;
            mSize = 1;
        }

        int add(Object value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        void prune() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }
}
