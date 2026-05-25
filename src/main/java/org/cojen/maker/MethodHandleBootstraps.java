/*
 *  Copyright 2023 Cojen.org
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

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import static java.lang.invoke.MethodHandleInfo.*;

/**
 * Bootstrap methods for supporting method invocation on hidden classes. Ideally, these methods
 * would exist in the java.lang.invoke.ConstantBootstraps class, since the various methods for
 * obtaining VarHandles have a similar pattern.
 *
 * @author Brian S. O'Neill
 * @hidden
 */
public final class MethodHandleBootstraps {

    private MethodHandleBootstraps() {
    }

    /**
     * Condy bootstrap method for finding a MethodHandle.
     *
     * @param name the method name to find
     * @param type expected to be {@code Class<MethodHandle>}
     * @param kind see MethodHandleInfo.REF_*
     * @param declaringClass the class in which the method is declared
     * @param returnType return type of the method to find
     * @param paramTypes parameter types of the method to find
     */
    public static MethodHandle methodHandle(MethodHandles.Lookup lookup, String name, Class<MethodHandle> type, int kind, Class<?> declaringClass, Class<?> returnType, Class<?>... paramTypes) throws IllegalAccessException, NoSuchFieldException, NoSuchMethodException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private static MethodType mt(Class<?> returnType, Class<?>[] paramTypes) {
        return MethodType.methodType(returnType, paramTypes);
    }
}
