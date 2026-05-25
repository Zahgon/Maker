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

import java.lang.invoke.MethodHandle;
import java.lang.invoke.VarHandle;
import java.lang.ref.SoftReference;
import java.lang.ref.WeakReference;
import java.lang.reflect.Executable;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author Brian S O'Neill
 */
abstract class BaseType implements Type, Typed {

    // Note: These codes match those used by the stack map table attribute.
    static final int SM_TOP = 0, SM_INT = 1, SM_FLOAT = 2, SM_DOUBLE = 3, SM_LONG = 4, SM_NULL = 5, SM_UNINIT_THIS = 6, SM_OBJECT = 7, SM_UNINIT = 8;

    // Note: These codes are ordered such that "cheaper" types are ordered first.
    static final int T_VOID = 1, T_BOOLEAN = 2, T_BYTE = 3, T_CHAR = 4, T_SHORT = 5, T_INT = 6, T_FLOAT = 7, T_LONG = 8, T_DOUBLE = 9, T_OBJECT = 10;

    static final BaseType BOOLEAN = new Primitive(SM_INT, T_BOOLEAN), BYTE = new Primitive(SM_INT, T_BYTE), SHORT = new Primitive(SM_INT, T_SHORT), CHAR = new Primitive(SM_INT, T_CHAR), INT = new Primitive(SM_INT, T_INT), FLOAT = new Primitive(SM_FLOAT, T_FLOAT), LONG = new Primitive(SM_LONG, T_LONG), DOUBLE = new Primitive(SM_DOUBLE, T_DOUBLE), VOID = new Primitive(SM_TOP, T_VOID);

    static final int FLAG_PUBLIC = Modifier.PUBLIC, FLAG_PRIVATE = Modifier.PRIVATE, FLAG_PROTECTED = Modifier.PROTECTED, FLAG_STATIC = Modifier.STATIC, FLAG_FINAL = Modifier.FINAL, FLAG_BRIDGE = 0x40, FLAG_VARARGS = 0x80;

    static final Object[] NO_ARGS = new Object[0];

    /**
     * Called when making a new class.
     */
    static BaseType begin(ClassLoader loader, TheClassMaker maker, String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    static BaseType from(ClassLoader loader, Object type) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * @param type class name, primitive type, or type descriptor
     */
    static BaseType from(ClassLoader loader, String type) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private static BaseType find(ClassLoader loader, String type) {
        type = type.trim();
        switch(type) {
            case "boolean":
            case "Z":
                return BOOLEAN;
            case "byte":
            case "B":
                return BYTE;
            case "short":
            case "S":
                return SHORT;
            case "char":
            case "C":
                return CHAR;
            case "int":
            case "I":
                return INT;
            case "float":
            case "F":
                return FLOAT;
            case "double":
            case "D":
                return DOUBLE;
            case "long":
            case "J":
                return LONG;
            case "void":
            case "V":
                return VOID;
            case "":
                throw new IllegalArgumentException();
        }
        if (type.endsWith("[]")) {
            return new Array(from(loader, type.substring(0, type.length() - 2)));
        }
        char first = type.charAt(0);
        if (first == '[') {
            return new Array(from(loader, type.substring(1)));
        }
        isDescriptor: if (first == 'L') {
            String desc;
            if (type.charAt(type.length() - 1) == ';') {
                desc = type.replace('.', '/');
            } else if (type.indexOf('/') > 0) {
                desc = type.replace('.', '/') + ';';
            } else {
                break isDescriptor;
            }
            return new Clazz(loader, null, desc, null);
        }
        if (type.charAt(type.length() - 1) == ';') {
            type = type.substring(0, type.length() - 1);
        }
        String name = type.replace('/', '.');
        if (name.startsWith("java.lang.")) {
            try {
                return new JavaLang(Class.forName(name, true, loader));
            } catch (ClassNotFoundException e) {
                // Ignore.
            }
        }
        return new Clazz(loader, name, null, null);
    }

    static BaseType from(Class type) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private static BaseType find(Class type) {
        if (type.isPrimitive()) {
            if (type == int.class) {
                return INT;
            } else if (type == long.class) {
                return LONG;
            } else if (type == boolean.class) {
                return BOOLEAN;
            } else if (type == double.class) {
                return DOUBLE;
            } else if (type == float.class) {
                return FLOAT;
            } else if (type == byte.class) {
                return BYTE;
            } else if (type == char.class) {
                return CHAR;
            } else if (type == short.class) {
                return SHORT;
            } else {
                return VOID;
            }
        }
        if (type.isArray()) {
            Array arr = new Array(from(type.getComponentType()));
            arr.mClass = type;
            return arr;
        }
        if (type.getPackageName().equals("java.lang")) {
            // Special type for detecting unbox types.
            return new JavaLang(type);
        }
        return new Clazz(type);
    }

    static String makeDescriptor(BaseType returnType, List<BaseType> paramTypes) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    static String makeDescriptor(BaseType returnType, BaseType[] paramTypes) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final BaseType type() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final boolean isObject() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public abstract BaseType elementType();

    @Override
    public final int dimensions() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public BaseType asArray() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * @return false if the class couldn't be found by loading it
     */
    abstract boolean classExists();

    /**
     * Returns the type code used by the stack map table attribute.
     *
     * @return SM_*
     */
    abstract int stackMapCode();

    /**
     * @return T_*
     */
    abstract int typeCode();

    int slotWidth() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public abstract BaseType box();

    @Override
    public abstract BaseType unbox();

    /**
     * @return T_* or T_OBJECT
     */
    final int unboxTypeCode() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public Type annotatable() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public AnnotationMaker addAnnotation(Object annotationType, boolean visible) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void freeze() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public BaseType unannotated() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private static Object baseType(Object obj) {
        return obj instanceof BaseType type ? type.unannotated() : obj;
    }

    /**
     * Returns true if this type might have annotations added to it.
     */
    boolean isAnnotatable() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    void applyAnnotations(TheClassMaker classMaker, TypeAnnotationMaker.Target target) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    void applyAnnotations(ClassMember member, TypeAnnotationMaker.Target target) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    void applyAnnotations(Attributed dest, TheClassMaker classMaker, TypeAnnotationMaker.Target target) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Returns true if assignment is allowed without any conversion.
     */
    abstract boolean isAssignableFrom(BaseType other);

    /**
     * Checks if a type can be converted without losing information. Lower codes have a cheaper
     * conversion cost.
     *
     *      0: Equal types.
     *   1..6: Primitive to wider primitive type (strict).
     *      7: Primitive to specific boxed instance.
     *  8..13: Primitive to converted boxed instance (wider type, Number, or Object).
     *      0: Specific instance to superclass or implemented interface (no-op cast)
     * 14..20: Reboxing to wider object type (NPE isn't possible).
     *     21: Unboxing to specific primitive type (NPE is possible).
     * 22..27: Unboxing to wider primitive type (NPE is possible).
     *    max: Disallowed.
     *
     * @return conversion code, which is max value if disallowed
     */
    final int canConvertTo(BaseType to) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    ClassMaker makerType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * If true is returned, then clazz isn't null.
     */
    boolean isHidden() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Returns the nearest parent type which isn't hidden.
     */
    BaseType nonHiddenBase() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Returns null if not applicable or unknown.
     */
    BaseType superType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Returns the set of all interfaces, or null if not applicable or unknown.
     */
    Set<BaseType> interfaces() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Resets the known inherited members, forcing them to be checked again later. Is only
     * useful for types returned from the begin method.
     */
    void resetInherited() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Set the type as being an interface, which is only applicable to types returned from the
     * begin method.
     */
    void toInterface() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Returns all fields declared in this type, never null.
     */
    Map<String, Field> fields() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Tries to find a field in this type or in a super type.
     */
    final Field findField(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * @throws IllegalStateException if type cannot have fields or if a conflict exists
     */
    Field defineField(int flags, BaseType type, String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    Field inventField(int flags, BaseType type, String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Returns all methods and constructors declared in this type, never null.
     */
    Map<MethodKey, Method> methods() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Returns all the best candidate methods that match the given criteria. Parameter type
     * conversion might be required to call any of the methods.
     *
     * @param inherit -1: cannot invoke inherited method, 0: can invoke inherited method,
     * 1: can only invoke super class method
     * @param staticAllowed -1: not static, 0: maybe static, 1: only static
     * @param specificReturnType optional
     * @param specificParamTypes optional
     * @return all matching results
     */
    Set<Method> findMethods(String methodName, BaseType[] params, int inherit, int staticAllowed, BaseType specificReturnType, BaseType[] specificParamTypes) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * See comments for findMethods above.
     *
     * @throws IllegalStateException if not exactly one matching method is found
     */
    final Method findMethod(String methodName, BaseType[] params, int inherit, int staticAllowed, BaseType specificReturnType, BaseType[] specificParamTypes) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private boolean possiblySignaturePolymorphic(String methodName) {
        Class clazz = classType();
        return (clazz == MethodHandle.class && !methodName.equals("invokeWithArguments")) || clazz == VarHandle.class;
    }

    /**
     * Verifies that the param types can be assigned by the specific types (if provided).
     * Returns null if assignment isn't allowed, or else return the actual param types to use.
     */
    private static BaseType[] verifyTypes(BaseType[] params, BaseType[] specificParamTypes) {
        if (specificParamTypes != null && params.length == specificParamTypes.length) {
            for (int i = 0; i < specificParamTypes.length; i++) {
                if (!specificParamTypes[i].isAssignableFrom(params[i])) {
                    return null;
                }
            }
            return specificParamTypes;
        }
        return params;
    }

    /**
     * @throws IllegalStateException if type cannot have methods or if a conflict exists
     */
    Method defineMethod(int flags, BaseType returnType, String name, BaseType... paramTypes) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    Method inventMethod(int flags, BaseType returnType, String name, BaseType... paramTypes) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Finds a common catch type, modifying the map as a side effect. New lists are added into
     * the map, and some map entries might be removed. Each list is the hierarchy for the type.
     */
    static BaseType commonCatchType(Map<BaseType, List<BaseType>> catchMap) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final String toString() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private static String nameOf(BaseType type) {
        return type == null ? null : type.name();
    }

    /**
     * Base class for Field and Method.
     */
    abstract class Member {

        protected int mFlags;

        private final String mName;

        Member(int flags, String name) {
            Objects.requireNonNull(name);
            mFlags = flags;
            mName = name;
        }

        final BaseType enclosingType() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        final boolean isPrivate() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        final void toPrivate() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        final boolean isPackagePrivate() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        final boolean isStatic() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        final void toStatic() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        final boolean isFinal() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        final void toFinal() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        final String name() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public int hashCode() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    final class Field extends Member {

        private final BaseType mType;

        Field(int flags, BaseType type, String name) {
            super(flags, name);
            Objects.requireNonNull(type);
            mType = type;
        }

        BaseType type() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public boolean equals(Object obj) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public String toString() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    final class Method extends Member {

        private final BaseType mReturnType;

        private final BaseType[] mParamTypes;

        private int mHash;

        private volatile String mDesc;

        Method(int flags, BaseType returnType, String name, BaseType... paramTypes) {
            super(flags, name);
            Objects.requireNonNull(returnType);
            Objects.requireNonNull(paramTypes);
            mReturnType = returnType;
            mParamTypes = paramTypes;
        }

        boolean isBridge() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        void toBridge() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        boolean isVarargs() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        void toVarargs() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        BaseType returnType() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        BaseType[] paramTypes() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        String descriptor() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        /**
         * Returns a string which matches how the method would appear in a Java source file,
         * sans parameter names.
         */
        String signature() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        /**
         * If the enclosingType of this method is hidden, attempt to find a parent overridable
         * method whose enclosingType isn't hidden. If the enclosingType of this method isn't
         * hidden, then this method is simply returned.
         */
        Method tryNonHidden() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        private boolean allowHiddenOverride() {
            // Note that package-private overrides are simply rejected. A proper check requires
            // that both classes be in the same package and ClassLoader.
            return (mFlags & (FLAG_PRIVATE | FLAG_STATIC | FLAG_FINAL)) == 0 && !isPackagePrivate() && !enclosingType().isHidden();
        }

        @Override
        public int hashCode() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public boolean equals(Object obj) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public String toString() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        private String paramsToString() {
            var b = new StringBuilder();
            appendParams(b);
            return b.toString();
        }

        private void appendParams(StringBuilder b) {
            b.append('(');
            for (int i = 0; i < mParamTypes.length; i++) {
                if (i > 0) {
                    b.append(", ");
                }
                b.append(mParamTypes[i].name());
            }
            b.append(')');
        }
    }

    static final class MethodKey {

        final BaseType returnType;

        final String name;

        final BaseType[] paramTypes;

        MethodKey(BaseType returnType, String name, BaseType... paramTypes) {
            this.returnType = returnType;
            this.name = name;
            this.paramTypes = paramTypes;
        }

        @Override
        public boolean equals(Object obj) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public int hashCode() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    private static final Map<ClassLoader, SoftReference<ConcurrentHashMap<Object, BaseType>>> cCacheMap = new WeakHashMap<>();

    private static synchronized ConcurrentHashMap<Object, BaseType> cache(ClassLoader loader) {
        SoftReference<ConcurrentHashMap<Object, BaseType>> cacheRef = cCacheMap.get(loader);
        ConcurrentHashMap<Object, BaseType> cache;
        if (cacheRef == null || (cache = cacheRef.get()) == null) {
            cache = new ConcurrentHashMap<>();
            cCacheMap.put(loader, new SoftReference<>(cache));
        }
        return cache;
    }

    private static BaseType cachePut(ConcurrentHashMap<Object, BaseType> cache, Object key, BaseType type) {
        BaseType existing = cache.putIfAbsent(key, type);
        return existing == null ? type : existing;
    }

    // Called by InjectorTest to ensure that classes get unloaded. Soft references aren't
    // typically cleared right away.
    static synchronized void clearCaches() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private static final class Primitive extends BaseType {

        private final int mStackMapCode, mTypeCode;

        private volatile SoftReference<BaseType> mBoxRef;

        private Primitive(int stackMapCode, int typeCode) {
            mStackMapCode = stackMapCode;
            mTypeCode = typeCode;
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
        public String name() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public String descriptor() {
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

        @Override
        boolean isAssignableFrom(BaseType other) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public Class<?> classType() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public boolean equals(Object obj) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public int hashCode() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    private static abstract class Obj extends BaseType {

        @Override
        public final boolean isPrimitive() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        int stackMapCode() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        final int typeCode() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public final BaseType box() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    static final class Null extends Obj {

        static final Null THE = new Null();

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
        boolean classExists() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        int stackMapCode() {
            throw new UnsupportedOperationException("STUB: not implemented");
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
        public BaseType unbox() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        boolean isAssignableFrom(BaseType other) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public Class<?> classType() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    private static final class Array extends Obj {

        private final BaseType mElementType;

        private volatile String mName;

        private volatile String mDesc;

        private volatile Class mClass;

        private Array(BaseType elementType) {
            mElementType = elementType;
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
        public String name() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public String descriptor() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public BaseType unbox() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        boolean isAssignableFrom(BaseType other) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public Class<?> classType() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        boolean classExists() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        BaseType superType() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        Set<Method> findMethods(String methodName, BaseType[] params, int inherit, int staticAllowed, BaseType specificReturnType, BaseType[] specificParamTypes) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public boolean equals(Object obj) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public int hashCode() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    private static class Clazz extends Obj {

        private final ClassLoader mLoader;

        private volatile Class mClass;

        private volatile String mName;

        private volatile String mDesc;

        protected volatile Boolean mIsInterface;

        protected volatile BaseType mSuperType;

        protected volatile Set<BaseType> mInterfaces;

        private volatile ConcurrentHashMap<String, Field> mFields;

        private volatile ConcurrentHashMap<MethodKey, Method> mMethods;

        private volatile ConcurrentHashMap<String, Map<FindKey, Set<Method>>> mFindMethods;

        Clazz(Class clazz) {
            this(clazz.getClassLoader(), clazz.getName(), null, clazz.isInterface());
            mClass = clazz;
        }

        /**
         * @param name can be null if desc isn't null
         * @param desc can be null if name isn't null
         */
        Clazz(ClassLoader loader, String name, String desc, Boolean isInterface) {
            mLoader = loader;
            mName = name;
            mDesc = desc;
            mIsInterface = isInterface;
        }

        @Override
        public final boolean isInterface() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public final boolean isArray() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public final BaseType elementType() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public final String name() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public final String descriptor() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public BaseType unbox() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        boolean isAssignableFrom(BaseType other) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public Class<?> classType() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        boolean classExists() {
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

        private static BaseType findNonHiddenBase(Class clazz) {
            do {
                clazz = clazz.getSuperclass();
            } while (clazz.isHidden());
            return BaseType.from(clazz);
        }

        @Override
        BaseType superType() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        Set<BaseType> interfaces() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        private static Set<BaseType> allInterfaces(Set<BaseType> all, Class clazz) {
            Class[] interfaces = clazz.getInterfaces();
            if (interfaces != null && interfaces.length != 0) {
                if (all == null) {
                    all = new LinkedHashSet<>(1);
                }
                for (Class iface : interfaces) {
                    all.add(BaseType.from(iface));
                }
                for (Class iface : interfaces) {
                    all = allInterfaces(all, iface);
                }
            }
            Class superclass = clazz.getSuperclass();
            if (superclass != null) {
                all = allInterfaces(all, superclass);
            }
            return all;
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

        private Field defineField(boolean invent, int flags, BaseType type, String name) {
            Field existing;
            synchronized (this) {
                Map<String, Field> fields = mFields;
                if (fields == null) {
                    fields = initFields();
                }
                if (invent) {
                    existing = fields.get(name);
                    return existing != null ? existing : new Field(flags, type, name);
                }
                var field = new Field(flags, type, name);
                existing = fields.putIfAbsent(name, field);
                if (existing == null) {
                    return field;
                }
                if (field.equals(existing)) {
                    throw new IllegalStateException("Field is already defined: " + name);
                }
            }
            throw new IllegalStateException("Conflicting field exists: " + existing);
        }

        private Map<String, Field> initFields() {
            var fields = new ConcurrentHashMap<String, Field>();
            Class clazz = classType();
            if (clazz != null) {
                for (var field : clazz.getDeclaredFields()) {
                    int flags = field.getModifiers();
                    String name = field.getName();
                    BaseType type = from(field.getType());
                    fields.put(name, new Field(flags, type, name));
                }
            }
            return mFields = fields;
        }

        @Override
        Map<MethodKey, Method> methods() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        Set<Method> findMethods(String methodName, BaseType[] params, int inherit, int staticAllowed, BaseType specificReturnType, BaseType[] specificParamTypes) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        private void uncacheFindMethod(String methodName) {
            var findMethods = mFindMethods;
            if (findMethods != null) {
                findMethods.remove(methodName);
            }
        }

        private static Set<Method> doFindMethods(BaseType type, String methodName, BaseType[] params, int inherit, int staticAllowed, BaseType specificReturnType, BaseType[] specificParamTypes) {
            if (methodName.equals("<clinit>")) {
                // Can't be invoked.
                return Collections.emptySet();
            }
            var methods = new LinkedHashSet<Method>(4);
            addMethods(methods, type, methodName, params, staticAllowed);
            if (inherit >= 0) {
                BaseType superType = type.superType();
                while (superType != null) {
                    addMethods(methods, superType, methodName, params, staticAllowed);
                    superType = superType.superType();
                }
            }
            if (inherit == 0) {
                Set<BaseType> interfaces = type.interfaces();
                if (interfaces != null) {
                    for (BaseType iface : interfaces) {
                        addMethods(methods, iface, methodName, params, staticAllowed);
                    }
                }
            }
            if (specificReturnType != null && !methods.isEmpty()) {
                methods.removeIf(m -> !specificReturnType.equals(m.returnType()));
            }
            if (specificParamTypes != null && !methods.isEmpty()) {
                methods.removeIf(m -> !Arrays.equals(specificParamTypes, m.paramTypes()));
            }
            if (methods.size() > 1) {
                Iterator<Method> it = methods.iterator();
                Method best = it.next();
                var bestSet = new LinkedHashSet<Method>(1);
                bestSet.add(best);
                while (it.hasNext()) {
                    Method candidate = it.next();
                    int cmp = Candidate.compare(params, best, candidate);
                    if (cmp >= 0) {
                        if (cmp > 0) {
                            best = candidate;
                            bestSet.clear();
                            bestSet.add(best);
                        } else {
                            bestSet.add(candidate);
                        }
                    }
                }
                methods = bestSet;
            }
            if (methods.size() > 1) {
                // If any non-bridge methods, remove the bridge methods.
                int nonBridges = 0, bridges = 0;
                for (Method m : methods) {
                    if (m.isBridge()) {
                        bridges++;
                    } else {
                        nonBridges++;
                    }
                }
                if (nonBridges > 0 && bridges > 0) {
                    methods.removeIf(Method::isBridge);
                }
            }
            if (methods.isEmpty()) {
                return Collections.emptySet();
            }
            return methods;
        }

        private static void addMethods(Set<Method> methods, BaseType type, String methodName, BaseType[] params, int staticAllowed) {
            outer: for (Method m : type.methods().values()) {
                if (!m.name().equals(methodName)) {
                    continue;
                }
                if (m.isStatic()) {
                    if (staticAllowed < 0) {
                        continue;
                    }
                } else if (staticAllowed > 0) {
                    continue;
                }
                BaseType[] actualParams = m.paramTypes();
                if (!m.isVarargs()) {
                    if (actualParams.length != params.length) {
                        continue;
                    }
                    for (int i = 0; i < params.length; i++) {
                        if (params[i].canConvertTo(actualParams[i]) == Integer.MAX_VALUE) {
                            continue outer;
                        }
                    }
                } else {
                    if (params.length < actualParams.length - 1) {
                        continue;
                    }
                    BaseType varType = actualParams[actualParams.length - 1].elementType();
                    for (int i = 0; i < params.length; i++) {
                        BaseType actual = (i < actualParams.length - 1) ? actualParams[i] : varType;
                        if (params[i].canConvertTo(actual) == Integer.MAX_VALUE) {
                            if (i == actualParams.length - 1) {
                                if (params[i].canConvertTo(actualParams[i]) != Integer.MAX_VALUE) {
                                    // Pass along array parameter as-is.
                                    break;
                                }
                            }
                            continue outer;
                        }
                    }
                }
                methods.add(m);
            }
        }

        @Override
        Method defineMethod(int flags, BaseType returnType, String name, BaseType... paramTypes) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        Method inventMethod(int flags, BaseType returnType, String name, BaseType... paramTypes) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        private Method defineMethod(boolean invent, int flags, BaseType returnType, String name, BaseType... paramTypes) {
            var key = new MethodKey(returnType, name, paramTypes);
            Method existing;
            synchronized (this) {
                Map<MethodKey, Method> methods = mMethods;
                if (methods == null) {
                    methods = initMethods();
                }
                if (invent) {
                    existing = methods.get(key);
                    return existing != null ? existing : new Method(flags, returnType, name, paramTypes);
                }
                var method = new Method(flags, returnType, name, paramTypes);
                existing = methods.putIfAbsent(key, method);
                if (existing == null) {
                    uncacheFindMethod(name);
                    return method;
                }
                if (method.equals(existing)) {
                    throw new IllegalStateException("Method is already defined: " + existing);
                }
            }
            throw new IllegalStateException("Conflicting method exists: " + existing);
        }

        private Map<MethodKey, Method> initMethods() {
            var methods = new ConcurrentHashMap<MethodKey, Method>();
            Class clazz = classType();
            if (clazz != null) {
                for (var method : clazz.getDeclaredMethods()) {
                    addMethod(methods, method.getName(), method, from(method.getReturnType()));
                }
                for (var ctor : clazz.getDeclaredConstructors()) {
                    addMethod(methods, "<init>", ctor, VOID);
                }
            }
            return mMethods = methods;
        }

        private void addMethod(Map<MethodKey, Method> methods, String name, Executable method, BaseType returnType) {
            int flags = method.getModifiers();
            Class<?>[] params = method.getParameterTypes();
            var paramTypes = new BaseType[params.length];
            for (int i = 0; i < params.length; i++) {
                paramTypes[i] = from(params[i]);
            }
            var key = new MethodKey(returnType, name, paramTypes);
            methods.put(key, new Method(flags, returnType, name, paramTypes));
        }

        @Override
        public boolean equals(Object obj) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public int hashCode() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        /**
         * Composite key used to cache the results of doFindMethods.
         */
        private static final class FindKey {

            final BaseType[] params;

            final int inherit;

            final int staticAllowed;

            final BaseType specificReturnType;

            final BaseType[] specificParamTypes;

            final int hash;

            FindKey(BaseType[] params, int inherit, int staticAllowed, BaseType specificReturnType, BaseType[] specificParamTypes) {
                this.params = params;
                this.inherit = inherit;
                this.staticAllowed = staticAllowed;
                this.specificReturnType = specificReturnType;
                this.specificParamTypes = specificParamTypes;
                int hash = Arrays.hashCode(params);
                hash = hash * 31 + Objects.hashCode(specificReturnType);
                hash = hash * 31 + Arrays.hashCode(specificParamTypes);
                hash = hash + inherit;
                hash = hash + (staticAllowed << 1);
                this.hash = hash;
            }

            @Override
            public boolean equals(Object obj) {
                throw new UnsupportedOperationException("STUB: not implemented");
            }

            @Override
            public int hashCode() {
                throw new UnsupportedOperationException("STUB: not implemented");
            }
        }
    }

    private static final class JavaLang extends Clazz {

        private volatile BaseType mUnbox;

        JavaLang(Class clazz) {
            super(clazz);
        }

        @Override
        public BaseType unbox() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    private static final class NewClazz extends Clazz {

        // Keep a weak reference to TheClassMaker because NewClazz instances can live a long
        // time as FindKey parameters. A null reference should never be observed because access
        // to NewClazz instances is only possible via classes which maintain a strong reference
        // to TheClassMaker. They are: Variable, Field, FieldMaker, and TheClassMaker itself.
        private final WeakReference<TheClassMaker> mMakerRef;

        NewClazz(ClassLoader loader, TheClassMaker maker, String name) {
            super(loader, name, null, false);
            mMakerRef = new WeakReference<>(maker);
        }

        @Override
        public Class<?> classType() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        boolean classExists() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        TheClassMaker makerType() {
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
    }
}
