/*
 *  Copyright 2024 Cojen.org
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

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * @author Brian S. O'Neill
 */
final class AnnotatableType extends BaseType {

    private final BaseType mBase;

    private final ArrayList<AnnMaker> mAnnotations;

    private boolean mFrozen;

    AnnotatableType(BaseType base) {
        mBase = base;
        mAnnotations = new ArrayList<>(1);
    }

    private AnnotatableType(BaseType base, AnnotatableType at) {
        mBase = base;
        synchronized (at) {
            mAnnotations = new ArrayList<>(at.mAnnotations);
        }
    }

    private AnnotatableType(BaseType base, ArrayList<AnnMaker> annotations) {
        mBase = base;
        mAnnotations = annotations;
    }

    @Override
    public String name() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String descriptor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public Class<?> classType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean isPrimitive() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean isInterface() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean isArray() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public BaseType elementType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public BaseType asArray() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public BaseType box() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public BaseType unbox() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private synchronized AnnotatableType withBaseType(BaseType base) {
        if (!mFrozen) {
            return new AnnotatableType(base, this);
        } else if (base == mBase) {
            // Can only return this instance if it's immutable/frozen.
            return this;
        } else {
            // No need to copy the array when frozen.
            var at = new AnnotatableType(base, mAnnotations);
            at.mFrozen = true;
            return at;
        }
    }

    @Override
    public Type annotatable() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public synchronized AnnotationMaker addAnnotation(Object annotationType, boolean visible) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public synchronized void freeze() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public BaseType unannotated() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    boolean isAnnotatable() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public synchronized int hashCode() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public synchronized boolean equals(Object obj) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    boolean isAssignableFrom(BaseType other) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    boolean classExists() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    int stackMapCode() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    int typeCode() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    void applyAnnotations(TheClassMaker classMaker, TypeAnnotationMaker.Target target) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    void applyAnnotations(ClassMember member, TypeAnnotationMaker.Target target) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    void applyAnnotations(Attributed dest, TheClassMaker classMaker, TypeAnnotationMaker.Target target) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private static void applyAnnotations(AnnotatableType at, Attributed dest, TheClassMaker classMaker, TypeAnnotationMaker.Target target) {
        while (true) {
            at.freeze();
            for (AnnMaker am : at.mAnnotations) {
                TypeAnnotationMaker tam = dest.addTypeAnnotationMaker(new TypeAnnotationMaker(classMaker, am.mType, target), am.mVisible);
                am.apply(tam);
            }
            BaseType elementType = at.elementType();
            if (!(elementType instanceof AnnotatableType)) {
                break;
            }
            at = (AnnotatableType) elementType;
            target = target.copy();
            target.addArrayType();
        }
    }

    @Override
    ClassMaker makerType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    boolean isHidden() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    BaseType nonHiddenBase() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    BaseType superType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    Set<BaseType> interfaces() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    void resetInherited() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    void toInterface() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    Map<String, Field> fields() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    Field defineField(int flags, BaseType type, String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    Field inventField(int flags, BaseType type, String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    Map<MethodKey, Method> methods() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    Set<Method> findMethods(String methodName, BaseType[] params, int inherit, int staticAllowed, BaseType specificReturnType, BaseType[] specificParamTypes) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    Method defineMethod(int flags, BaseType returnType, String name, BaseType... paramTypes) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    Method inventMethod(int flags, BaseType returnType, String name, BaseType... paramTypes) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private static final class AnnMaker implements AnnotationMaker {

        private final Object mType;

        private final boolean mVisible;

        private final LinkedHashMap<String, Object> mValues;

        private AnnMaker mParent;

        private boolean mFrozen;

        AnnMaker(Object type, boolean visible) {
            Objects.requireNonNull(type);
            if (type instanceof Typed typed) {
                // Avoid maintaining a long-lived reference to a ClassMaker, etc.
                type = typed.type();
            }
            mType = type;
            mVisible = visible;
            mValues = new LinkedHashMap<>();
        }

        @Override
        public synchronized void put(String name, Object value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        private static Object consume(AnnMaker parent, Object value) {
            Class<?> clazz = value.getClass();
            if (Variable.unboxedType(clazz) != null || value instanceof String || value instanceof Enum || value instanceof Class || value instanceof Typed) {
                // Okay.
            } else if (clazz.isArray()) {
                int length = java.lang.reflect.Array.getLength(value);
                for (int i = 0; i < length; i++) {
                    consume(parent, java.lang.reflect.Array.get(value, i));
                }
            } else if (value instanceof AnnMaker am) {
                if (am.mParent != parent) {
                    throw new IllegalStateException();
                }
                am.mParent = null;
            } else {
                throw new IllegalArgumentException();
            }
            return value;
        }

        @Override
        public synchronized AnnotationMaker newAnnotation(Object annotationType) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        private synchronized void freeze() {
            if (!mFrozen) {
                mFrozen = true;
                for (Object value : mValues.values()) {
                    if (value instanceof AnnMaker am) {
                        am.freeze();
                    }
                }
            }
        }

        private void apply(AnnotationMaker dest) {
            for (Map.Entry<String, Object> e : mValues.entrySet()) {
                Object value = e.getValue();
                if (value instanceof AnnMaker am) {
                    AnnotationMaker newAm = dest.newAnnotation(am.mType);
                    am.apply(newAm);
                    value = newAm;
                }
                dest.put(e.getKey(), value);
            }
        }
    }
}
