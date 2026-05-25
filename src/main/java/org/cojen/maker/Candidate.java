/*
 *  Copyright (C) 2019 Cojen.org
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

/**
 * Partial-order comparator for selecting the best method to bind to.
 *
 * @author Brian S O'Neill
 */
final class Candidate {

    /**
     * Compares method which have the same number of parameters, which are known to be all
     * possible candidates to bind to. For a method to be strictly "better" than another, all
     * parameter types must be better or equal based on conversion cost.
     *
     * @param params actual types supplied to the invoke method
     * @return -1 if method a is better, 1 if b is better, or 0 if neither is strictly better
     */
    public static int compare(BaseType[] params, BaseType.Method a, BaseType.Method b) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static int compare(BaseType param, BaseType aParam, BaseType bParam) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private static BaseType root(BaseType type) {
        while (true) {
            BaseType next = type.elementType();
            if (next == null) {
                return type;
            }
            type = next;
        }
    }

    private static int specialization(BaseType type) {
        int spec = 0;
        while ((type = type.superType()) != null) {
            spec++;
        }
        return spec;
    }
}
