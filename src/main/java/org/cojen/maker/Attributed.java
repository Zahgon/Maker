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

import java.lang.module.ModuleDescriptor;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * Defines an item which can have attributes.
 *
 * @author Brian S O'Neill
 */
abstract class Attributed {

    ConstantPool mConstants;

    List<Attribute> mAttributes;

    private Attribute.Annotations[] mAnnotationSets;

    Attributed(ConstantPool cp) {
        mConstants = cp;
    }

    void addAttribute(Attribute attr) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void addAttribute(String name, Object value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private static class NamedAttribute {

        // This code is in an inner class to avoid loading it eagerly.
        static Attribute make(Attributed a, ConstantPool cp, String name, Object value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    TheAnnotationMaker addAnnotationMaker(TheAnnotationMaker am, boolean visible) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    TypeAnnotationMaker addTypeAnnotationMaker(TypeAnnotationMaker tam, boolean visible) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void addSignature(Object... components) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    static String fullSignature(Object... components) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private static String resolveComponent(Object component) {
        if (component instanceof String str) {
            return str;
        }
        BaseType type;
        if (component instanceof Class clazz) {
            type = BaseType.from(clazz);
        } else if (component instanceof Typed typed) {
            type = typed.type();
        } else {
            throw new IllegalArgumentException("Unsupported component type");
        }
        return type.descriptor();
    }

    /**
     * @param first must start with a '<' character
     * @return updated components array index
     */
    private static int appendTypeArgs(int depth, StringBuilder b, String first, Object[] components, int i) {
        boolean semi = false;
        int end = b.length() - 1;
        if (end >= 0 && b.charAt(end) == ';') {
            b.setLength(end);
            semi = true;
        }
        b.append(first);
        for (++i; i < components.length; i++) {
            String component = resolveComponent(components[i]);
            if (component.startsWith("<")) {
                i = appendTypeArgs(depth + 1, b, component, components, i);
            } else {
                b.append(component);
                if (component.contains(">")) {
                    break;
                }
            }
        }
        if (semi) {
            for (int j = b.length(); --j >= end; ) {
                if (b.charAt(j) == '>') {
                    if (depth <= 0) {
                        b.insert(j + 1, ';');
                        return i;
                    }
                    depth--;
                }
            }
            // Restore the semicolon if the angle bracket syntax is wrong.
            b.insert(end, ';');
        }
        return i;
    }

    int attributesLength() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    void writeAttributesTo(BytesOut out) throws IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
