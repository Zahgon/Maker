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
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;

/**
 * Defines an attribute, which itself can have attributes.
 *
 * @author Brian S O'Neill
 */
abstract class Attribute extends Attributed {

    private ConstantPool.C_UTF8 mAttrName;

    Attribute(ConstantPool cp, String name) {
        super(cp);
        if (name != null) {
            mAttrName = cp.addUTF8(name);
        }
    }

    Attribute(ConstantPool cp) {
        super(cp);
    }

    /**
     * @param name cannot be null
     */
    void name(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Returns the length (in bytes) of this attribute in the class file.
     */
    abstract int length();

    /**
     * This method writes the 16 bit name constant index followed by the 32 bit attribute
     * length, followed by the attribute specific data.
     */
    final void writeTo(BytesOut out) throws IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Write just the attribute specific data.
     */
    abstract void writeDataTo(BytesOut out) throws IOException;

    static class Empty extends Attribute {

        Empty(ConstantPool cp, String name) {
            super(cp, name);
        }

        @Override
        int length() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        void writeDataTo(BytesOut out) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    static class Composite extends Attribute {

        private final Attribute[] mEntries;

        /**
         * @param entries each entry must be unnamed
         */
        Composite(ConstantPool cp, String name, Attribute[] entries) {
            super(cp, name);
            mEntries = entries;
        }

        @Override
        int length() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        void writeDataTo(BytesOut out) throws IOException {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    static class Bytes extends Attribute {

        private final byte[] mBytes;

        Bytes(ConstantPool cp, String name, byte[] bytes) {
            super(cp, name);
            mBytes = bytes;
        }

        @Override
        int length() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        void writeDataTo(BytesOut out) throws IOException {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    static class Constant extends Attribute {

        private final ConstantPool.Constant mConstant;

        Constant(ConstantPool cp, String name, ConstantPool.Constant constant) {
            super(cp, name);
            mConstant = constant;
        }

        @Override
        int length() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        void writeDataTo(BytesOut out) throws IOException {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Helpful base class for attributes that contain a list of entries.
     */
    abstract static class ListAttribute<E> extends Attribute {

        private E[] mEntries;

        private int mSize;

        @SuppressWarnings("unchecked")
        ListAttribute(ConstantPool cp, String name) {
            super(cp, name);
            mEntries = (E[]) new Object[4];
        }

        int size() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        int length() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        void writeDataTo(BytesOut out) throws IOException {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        protected void addEntry(E entry) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        protected int numEntries() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        protected E entry(int i) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        protected abstract int entryLength();

        protected abstract void writeEntryTo(BytesOut out, E e) throws IOException;
    }

    static class ConstantList extends ListAttribute<ConstantPool.Constant> {

        ConstantList(ConstantPool cp, String name) {
            super(cp, name);
        }

        void add(ConstantPool.Constant member) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        protected int entryLength() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        protected void writeEntryTo(BytesOut out, ConstantPool.Constant c) throws IOException {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    static class PermittedSubclasses extends ConstantList {

        PermittedSubclasses(ConstantPool cp, Iterable<ConstantPool.C_Class> subclasses) {
            super(cp, "PermittedSubclasses");
            for (ConstantPool.C_Class subclass : subclasses) {
                add(subclass);
            }
        }
    }

    static class Code extends Attribute {

        private final int mMaxStack, mMaxLocals;

        private final byte[] mCode;

        private final int mCodeLen;

        private final List<? extends ExceptionHandler> mExceptionHandlers;

        /**
         * @param exceptionHandlers optional
         */
        Code(ConstantPool cp, int maxStack, int maxLocals, byte[] code, int codeLen, List<? extends ExceptionHandler> exceptionHandlers) {
            super(cp, "Code");
            mMaxStack = maxStack;
            mMaxLocals = maxLocals;
            mCode = code;
            mCodeLen = codeLen;
            mExceptionHandlers = exceptionHandlers;
        }

        @Override
        int length() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        void writeDataTo(BytesOut out) throws IOException {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    static class LineNumberTable extends Attribute {

        private int[] mTable;

        private int mLength;

        LineNumberTable(ConstantPool cp) {
            super(cp, "LineNumberTable");
            mTable = new int[8];
        }

        void add(int offset, int number) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        /**
         * @return false if table is empty now
         */
        boolean finish(int offset) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        int length() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        void writeDataTo(BytesOut out) throws IOException {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    static class LocalVariableTable extends ListAttribute<LocalVariableTable.Entry> {

        private int mMaxOffset;

        LocalVariableTable(ConstantPool cp, String name) {
            super(cp, name);
        }

        void add(int startOffset, int endOffset, ConstantPool.C_UTF8 name, ConstantPool.C_UTF8 type, int slot) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        /**
         * @return false if table is empty
         */
        boolean finish(int offset) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        protected int entryLength() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        protected void writeEntryTo(BytesOut out, Entry entry) throws IOException {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        static class Entry {

            final int mStartOffset, mEndOffset, mSlot;

            final ConstantPool.C_UTF8 mName, mType;

            Entry(int startOffset, int endOffset, ConstantPool.C_UTF8 name, ConstantPool.C_UTF8 type, int slot) {
                mStartOffset = startOffset;
                mEndOffset = endOffset;
                mName = name;
                mType = type;
                mSlot = slot;
            }
        }
    }

    static class BootstrapMethods extends Attribute {

        private final LinkedHashMap<Entry, Entry> mEntries;

        private int mLength;

        BootstrapMethods(ConstantPool cp) {
            super(cp, "BootstrapMethods");
            mEntries = new LinkedHashMap<>(8);
            mLength = 2;
        }

        /**
         * @return bootstrap index
         */
        int add(ConstantPool.C_MethodHandle method, ConstantPool.Constant[] args) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        int length() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        void writeDataTo(BytesOut out) throws IOException {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        static class Entry {

            final ConstantPool.C_MethodHandle mMethod;

            final ConstantPool.Constant[] mArgs;

            int mIndex;

            Entry(ConstantPool.C_MethodHandle method, ConstantPool.Constant[] args) {
                mMethod = method;
                mArgs = args;
            }

            @Override
            public int hashCode() {
                throw new UnsupportedOperationException("STUB: not implemented");
            }

            @Override
            public boolean equals(Object obj) {
                throw new UnsupportedOperationException("STUB: not implemented");
            }
        }
    }

    static class EnclosingMethod extends Attribute {

        private final ConstantPool.C_Class mHostClass;

        private final ConstantPool.C_NameAndType mHostMethod;

        EnclosingMethod(ConstantPool cp, ConstantPool.C_Class hostClass, ConstantPool.C_NameAndType hostMethod) {
            super(cp, "EnclosingMethod");
            mHostClass = hostClass;
            mHostMethod = hostMethod;
        }

        @Override
        int length() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        void writeDataTo(BytesOut out) throws IOException {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    static class InnerClasses extends ListAttribute<InnerClasses.Entry> {

        private HashMap<String, Integer> mClassNumbers;

        InnerClasses(ConstantPool cp) {
            super(cp, "InnerClasses");
        }

        int classNumberFor(String name) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        /**
         * @param innerName null for anonymous
         */
        void add(TheClassMaker inner, TheClassMaker outer, String innerName) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        protected int entryLength() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        protected void writeEntryTo(BytesOut out, Entry entry) throws IOException {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        static class Entry {

            final ConstantPool.C_Class mInnerClass;

            final ConstantPool.C_Class mOuterClass;

            final ConstantPool.C_UTF8 mInnerName;

            final TheClassMaker mInnerMaker;

            Entry(ConstantPool.C_Class inner, ConstantPool.C_Class outer, ConstantPool.C_UTF8 innerName, TheClassMaker innerMaker) {
                mInnerClass = inner;
                mOuterClass = outer;
                mInnerName = innerName;
                mInnerMaker = innerMaker;
            }
        }
    }

    static class Annotations extends ListAttribute<TheAnnotationMaker> {

        Annotations(ConstantPool cp, boolean visible) {
            this(cp, visible ? "RuntimeVisibleAnnotations" : "RuntimeInvisibleAnnotations");
        }

        Annotations(ConstantPool cp, String name) {
            super(cp, name);
        }

        void add(TheAnnotationMaker am) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        int length() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        protected int entryLength() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        protected void writeEntryTo(BytesOut out, TheAnnotationMaker am) throws IOException {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    static class TypeAnnotations extends Annotations {

        TypeAnnotations(ConstantPool cp, boolean visible) {
            super(cp, visible ? "RuntimeVisibleTypeAnnotations" : "RuntimeInvisibleTypeAnnotations");
        }
    }

    static class ParameterAnnotations extends Attribute {

        private final Entry[] mEntries;

        ParameterAnnotations(ConstantPool cp, boolean visible, int numParams) {
            super(cp, visible ? "RuntimeVisibleParameterAnnotations" : "RuntimeInvisibleParameterAnnotations");
            mEntries = new Entry[numParams];
        }

        Entry forParam(int index) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        int length() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        void writeDataTo(BytesOut out) throws IOException {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        static class Entry extends ArrayList<TheAnnotationMaker> {

            int length() {
                throw new UnsupportedOperationException("STUB: not implemented");
            }

            void writeTo(BytesOut out) throws IOException {
                throw new UnsupportedOperationException("STUB: not implemented");
            }
        }
    }

    static class AnnotationDefault extends Attribute {

        private final TheAnnotationMaker.Element mElement;

        AnnotationDefault(ConstantPool cp, TheAnnotationMaker.Element element) {
            super(cp, "AnnotationDefault");
            mElement = element;
        }

        @Override
        int length() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        void writeDataTo(BytesOut out) throws IOException {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    static class MethodParameters extends Attribute {

        private final ConstantPool.C_UTF8[] mNames;

        private final int[] mFlags;

        MethodParameters(ConstantPool cp, int numParams) {
            super(cp, "MethodParameters");
            mNames = new ConstantPool.C_UTF8[Math.min(numParams, 255)];
            mFlags = new int[mNames.length];
        }

        void setName(int index, ConstantPool.C_UTF8 name) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        void addFlag(int index, int flag) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        int length() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        void writeDataTo(BytesOut out) throws IOException {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    static class Record extends ListAttribute<Record.Entry> {

        Record(ConstantPool cp) {
            super(cp, "Record");
        }

        Entry add(TheFieldMaker field) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        /**
         * @param name record component name
         * @param descriptor record component type
         */
        Entry add(ConstantPool.C_UTF8 name, ConstantPool.C_UTF8 descriptor) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        int length() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        protected int entryLength() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        protected void writeEntryTo(BytesOut out, Entry entry) throws IOException {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        static class Entry extends Attributed {

            final ConstantPool.C_UTF8 mName, mDescriptor;

            Entry(ConstantPool cp, ConstantPool.C_UTF8 name, ConstantPool.C_UTF8 descriptor) {
                super(cp);
                mName = name;
                mDescriptor = descriptor;
            }
        }
    }
}
