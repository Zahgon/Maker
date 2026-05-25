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

import java.lang.reflect.Modifier;

/**
 * @author Brian S O'Neill
 */
final class TheFieldMaker extends ClassMember implements FieldMaker, Typed {

    private final BaseType.Field mField;

    TheFieldMaker(TheClassMaker classMaker, BaseType.Field field) {
        super(classMaker, field.name(), field.type().descriptor());
        mField = field;
    }

    @Override
    public BaseType type() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public FieldMaker public_() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public FieldMaker private_() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public FieldMaker protected_() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public FieldMaker static_() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public FieldMaker final_() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public FieldMaker volatile_() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public FieldMaker transient_() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public FieldMaker synthetic() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public FieldMaker enum_() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public FieldMaker signature(Object... components) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public FieldMaker init(Object value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public FieldMaker initExact(Object value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
