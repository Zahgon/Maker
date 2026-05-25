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

import java.io.IOException;
import java.lang.reflect.Array;
import java.util.LinkedHashMap;
import java.util.Objects;
import java.util.Map;

/**
 * @author Brian S O'Neill
 */
class TheAnnotationMaker implements AnnotationMaker {

    private final TheClassMaker mClassMaker;

    private final ConstantPool.C_UTF8 mType;

    private final Map<ConstantPool.C_UTF8, Element> mElements;

    private TheAnnotationMaker mParent;

    TheAnnotationMaker(TheClassMaker classMaker, Object annotationType) {
        mClassMaker = classMaker;
        mType = classMaker.mConstants.addUTF8(classMaker.typeFrom(annotationType).descriptor());
        mElements = new LinkedHashMap<>();
    }

    @Override
    public void put(String name, Object value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public AnnotationMaker newAnnotation(Object annotationType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    int length() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    void writeTo(BytesOut out) throws IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    static Element toElement(TheAnnotationMaker parent, ConstantPool cp, Object value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    abstract static class Element {

        private final char mTag;

        Element(char tag) {
            mTag = tag;
        }

        /**
         * Length includes the one-byte tag.
         */
        abstract int length();

        final void writeTo(BytesOut out) throws IOException {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        abstract void writeDataTo(BytesOut out) throws IOException;
    }

    static class ConstElement extends Element {

        private final ConstantPool.Constant mConstant;

        ConstElement(char tag, ConstantPool.Constant constant) {
            super(tag);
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

    static class EnumElement extends Element {

        private final ConstantPool.C_UTF8 mType;

        private final ConstantPool.C_UTF8 mName;

        EnumElement(ConstantPool.C_UTF8 type, ConstantPool.C_UTF8 name) {
            super('e');
            mType = type;
            mName = name;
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

    static class ArrayElement extends Element {

        private final Element[] mElements;

        ArrayElement(Element[] elements) {
            super('[');
            mElements = elements;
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

    static class AnnotationElement extends Element {

        private final TheAnnotationMaker mAnnotation;

        AnnotationElement(TheAnnotationMaker ann) {
            super('@');
            mAnnotation = ann;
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
}
