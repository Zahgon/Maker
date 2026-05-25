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

import java.io.IOException;
import java.lang.invoke.MethodHandleInfo;
import java.lang.invoke.MethodType;
import java.util.LinkedHashMap;
import java.util.Map;
import static java.lang.invoke.MethodHandleInfo.*;
import static java.util.Objects.*;

/**
 * @author Brian S O'Neill
 */
class ConstantPool {

    private final Map<Constant, Constant> mConstants;

    private int mSize;

    ConstantPool() {
        mConstants = new LinkedHashMap<>(64);
        // constant 0 is reserved
        mSize = 1;
    }

    void writeTo(BytesOut out) throws IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    C_UTF8 addUTF8(String value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    C_Integer addInteger(int value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    C_Float addFloat(float value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    C_Long addLong(long value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    C_Double addDouble(double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * @param type can be a class, an interface, or an array
     */
    C_Class addClass(BaseType type) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Add a class by name, but without a type.
     */
    C_Class addClass(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private C_Class doAddClass(BaseType type) {
        String name = type.isArray() ? type.descriptor() : type.name().replace('.', '/');
        return addConstant(new C_Class(addUTF8(name), type));
    }

    C_String addString(String value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private C_String addString(int tag, String value) {
        return addConstant(new C_String(tag, addUTF8(value)));
    }

    C_Field addField(BaseType.Field field) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * @param enclosingType must be the field's enclosingType or be a super class
     */
    C_Field addField(BaseType enclosingType, BaseType.Field field) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    C_Method addMethod(BaseType.Method method) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * @param enclosingType must be the method's enclosingType or be a super class or interface
     */
    C_Method addMethod(BaseType enclosingType, BaseType.Method method) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    C_String addMethodType(MethodType type) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    C_MethodHandle addMethodHandle(MethodHandleInfo info) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    C_MethodHandle addMethodHandle(int kind, C_MemberRef ref) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    C_Dynamic addInvokeDynamic(int bootstrapIndex, String name, String descriptor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    C_Dynamic addDynamicConstant(int bootstrapIndex, String name, BaseType type) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    C_Dynamic addDynamicConstant(int bootstrapIndex, C_UTF8 name, BaseType type) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    C_Dynamic addDynamicConstant(int bootstrapIndex, C_NameAndType nameAndType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    Constant tryAddLoadableConstant(Object value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    C_String addMethodType(String typeDesc) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    C_String addModule(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    C_String addPackage(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    C_NameAndType addNameAndType(String name, String typeDesc) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    C_NameAndType addNameAndType(C_UTF8 name, C_UTF8 typeDesc) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @SuppressWarnings("unchecked")
    private <C extends Constant> C addConstant(C constant) {
        Constant existing = mConstants.putIfAbsent(constant, constant);
        if (existing == null) {
            constant.mIndex = mSize;
            mSize++;
        } else {
            constant = (C) existing;
        }
        return constant;
    }

    static abstract class Constant {

        final int mTag;

        int mIndex;

        Constant(int tag) {
            mTag = tag;
        }

        void writeTo(BytesOut out) throws IOException {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    static final class C_UTF8 extends Constant {

        final String mValue;

        C_UTF8(String value) {
            super(1);
            mValue = value;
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
        void writeTo(BytesOut out) throws IOException {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    static final class C_Integer extends Constant {

        final int mValue;

        C_Integer(int value) {
            super(3);
            mValue = value;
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
        void writeTo(BytesOut out) throws IOException {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    static final class C_Float extends Constant {

        final float mValue;

        C_Float(float value) {
            super(4);
            mValue = value;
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
        void writeTo(BytesOut out) throws IOException {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    static final class C_Long extends Constant {

        final long mValue;

        C_Long(long value) {
            super(5);
            mValue = value;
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
        void writeTo(BytesOut out) throws IOException {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    static final class C_Double extends Constant {

        final double mValue;

        C_Double(double value) {
            super(6);
            mValue = value;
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
        void writeTo(BytesOut out) throws IOException {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    static class C_String extends Constant {

        C_UTF8 mValue;

        C_String(int tag, C_UTF8 value) {
            super(tag);
            mValue = value;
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
        void writeTo(BytesOut out) throws IOException {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    static final class C_Class extends C_String {

        final BaseType mType;

        C_Class(C_UTF8 name, BaseType type) {
            super(7, name);
            mType = type;
        }
    }

    static final class C_NameAndType extends Constant {

        final C_UTF8 mName;

        final C_UTF8 mTypeDesc;

        C_NameAndType(C_UTF8 name, C_UTF8 typeDesc) {
            super(12);
            mName = name;
            mTypeDesc = typeDesc;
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
        void writeTo(BytesOut out) throws IOException {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    static abstract class C_MemberRef extends Constant {

        final C_Class mClass;

        final C_NameAndType mNameAndType;

        C_MemberRef(int tag, C_Class clazz, C_NameAndType nameAndType) {
            super(tag);
            mClass = clazz;
            mNameAndType = nameAndType;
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
        void writeTo(BytesOut out) throws IOException {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    static final class C_Field extends C_MemberRef {

        final BaseType.Field mField;

        C_Field(C_Class clazz, C_NameAndType nameAndType, BaseType.Field field) {
            super(9, clazz, nameAndType);
            mField = field;
        }
    }

    static final class C_Method extends C_MemberRef {

        final BaseType.Method mMethod;

        C_Method(int tag, C_Class clazz, C_NameAndType nameAndType, BaseType.Method method) {
            super(tag, clazz, nameAndType);
            mMethod = method;
        }
    }

    static final class C_MethodHandle extends Constant {

        final byte mKind;

        final Constant mRef;

        C_MethodHandle(byte kind, Constant ref) {
            super(15);
            mKind = kind;
            mRef = ref;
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
        void writeTo(BytesOut out) throws IOException {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    static final class C_Dynamic extends Constant {

        final int mBootstrapIndex;

        final C_NameAndType mNameAndType;

        C_Dynamic(int tag, int bootstrapIndex, C_NameAndType nameAndType) {
            super(tag);
            mBootstrapIndex = bootstrapIndex;
            mNameAndType = nameAndType;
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
        void writeTo(BytesOut out) throws IOException {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }
}
