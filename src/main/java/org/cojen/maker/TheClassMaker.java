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
import java.io.OutputStream;
import java.lang.annotation.Annotation;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.ThreadLocalRandom;
import static java.util.Objects.*;

/**
 * @author Brian S O'Neill
 */
final class TheClassMaker extends Attributed implements ClassMaker, Typed {

    static final boolean DEBUG = Boolean.getBoolean(ClassMaker.class.getName() + ".DEBUG");

    private final TheClassMaker mParent;

    private boolean mExternal;

    private final MethodHandles.Lookup mLookup;

    private final ClassInjector mInjector;

    // also accessed by ClassInjector
    ClassInjector.Group mInjectorGroup;

    final ConstantPool.C_Class mThisClass;

    private ConstantPool.C_Class mSuperClass;

    int mModifiers;

    private Set<ConstantPool.C_Class> mInterfaces;

    private LinkedHashMap<String, TheFieldMaker> mFields;

    private List<TheMethodMaker> mMethods;

    private ArrayList<TheMethodMaker> mClinitMethods;

    private Attribute.BootstrapMethods mBootstrapMethods;

    private Attribute.ConstantList mNestMembers;

    private Attribute.InnerClasses mInnerClasses;

    private Set<ConstantPool.C_Class> mPermittedSubclasses;

    private ArrayList<TheMethodMaker> mRecordCtors;

    // Accessed by ConstantsRegistry.
    Object mExactConstants;

    private IdentityHashMap<Object, Integer> mSharedExactConstants;

    // Accessed by Switcher.
    Map<Class<?>, Class<?>> mEnumMappers;

    static TheClassMaker begin(boolean external, String className, boolean explicit, ClassLoader parentLoader, Object key, MethodHandles.Lookup lookup) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private TheClassMaker(TheClassMaker parent, boolean external, String className, MethodHandles.Lookup lookup, ClassInjector injector) {
        super(new ConstantPool());
        mParent = parent;
        mExternal = external;
        mLookup = lookup;
        mInjector = injector;
        className = injector.reserve(this, className, lookup == null);
        mThisClass = mConstants.addClass(BaseType.begin(injector, this, className));
    }

    private TheClassMaker(TheClassMaker from, String className) {
        this(from, from.mExternal, className, from.mLookup, from.mInjector);
    }

    // Called by ClassInjector.Group.
    TheClassMaker(String className, ClassInjector injector, ClassInjector.Group injectorGroup) {
        this(null, false, className, null, injector);
        mInjectorGroup = injectorGroup;
    }

    @Override
    public ClassMaker another(String className) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public ClassMaker classMaker() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public ClassMaker public_() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public ClassMaker private_() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public ClassMaker protected_() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public ClassMaker static_() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public ClassMaker final_() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public ClassMaker interface_() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public ClassMaker abstract_() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public ClassMaker synthetic() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public ClassMaker enum_() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public ClassMaker annotation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    boolean isAnnotation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public ClassMaker extend(Object superClass) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private void doExtend(Object superClass) {
        BaseType superType = typeFrom(superClass);
        mSuperClass = mConstants.addClass(superType);
        type().resetInherited();
        if (superType.isAnnotatable()) {
            superType.applyAnnotations(this, new TypeAnnotationMaker.Target2(0x10, 65535));
        }
    }

    ConstantPool.C_Class superClass() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Note: Never returns null, even if this class is java.lang.Object, in which case it
     * returns the same type: java.lang.Object.
     */
    BaseType superTypeNonNull() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public ClassMaker implement(Object iface) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public ClassMaker signature(Object... components) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public ClassMaker permitSubclass(Object subclass) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * @return empty set if no interfaces
     */
    Set<BaseType> allInterfaces() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public TheFieldMaker addField(Object type, String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public TheMethodMaker addMethod(Object retType, String name, Object... paramTypes) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public TheMethodMaker addConstructor(Object... paramTypes) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private TheMethodMaker doAddMethod(Object retType, String name, Object... paramTypes) {
        // If the method already exists, defineMethod throws an exception.
        var mm = new TheMethodMaker(this, defineMethod(retType, name, paramTypes));
        doAddMethod(mm);
        return mm;
    }

    void doAddMethod(TheMethodMaker mm) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    BaseType.Method defineMethod(Object retType, String name, Object... paramTypes) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public TheMethodMaker addClinit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public MethodMaker asRecord() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public TheClassMaker addInnerClass(String className) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    TheClassMaker addInnerClass(final String className, final BaseType.Method hostMethod) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public TheClassMaker addExplicitInnerClass(String fullName, String className) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    TheClassMaker addExplicitInnerClass(String fullName, String className, BaseType.Method hostMethod) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private static TheClassMaker nestHost(TheClassMaker cm) {
        while (true) {
            cm.checkFinished();
            TheClassMaker parent = cm.mParent;
            if (parent == null) {
                return cm;
            }
            cm = parent;
        }
    }

    private void setNestHost(BaseType nestHost) {
        ConstantPool cp = mConstants;
        addAttribute(new Attribute.Constant(cp, "NestHost", cp.addClass(nestHost)));
    }

    private synchronized void addNestMember(BaseType nestMember) {
        if (mNestMembers == null) {
            mNestMembers = new Attribute.ConstantList(mConstants, "NestMembers");
            addAttribute(mNestMembers);
        }
        mNestMembers.add(mConstants.addClass(nestMember));
    }

    private void setEnclosingMethod(BaseType hostType, BaseType.Method hostMethod) {
        addAttribute(new Attribute.EnclosingMethod(mConstants, mConstants.addClass(hostType), mConstants.addNameAndType(hostMethod.name(), hostMethod.descriptor())));
    }

    private Attribute.InnerClasses innerClasses() {
        if (mInnerClasses == null) {
            mInnerClasses = new Attribute.InnerClasses(mConstants);
            addAttribute(mInnerClasses);
        }
        return mInnerClasses;
    }

    @Override
    public AnnotationMaker addAnnotation(Object annotationType, boolean visible) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public ClassMaker sourceFile(String fileName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public ClassLoader classLoader() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean installClass(Class<?> clazz) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public Set<String> unimplementedMethods() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    void toModule() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public Class<?> finish() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public MethodHandles.Lookup finishLookup() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public MethodHandles.Lookup finishHidden() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * @param strong pass true to maintain a strong reference to the class
     */
    MethodHandles.Lookup finishHidden(boolean strong) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public byte[] finishBytes() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private byte[] doFinishBytes() {
        byte[] bytes;
        try {
            var out = new BytesOut(null, 1000);
            finishTo(out);
            bytes = out.toByteArray();
        } catch (IOException e) {
            // Not expected.
            throw new RuntimeException(e);
        } finally {
            mConstants = null;
        }
        if (DEBUG) {
            DebugWriter.write(this, bytes);
        }
        return bytes;
    }

    @Override
    public void finishTo(OutputStream out) throws IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * @param hidden when true, rename the class
     */
    private void finishTo(BytesOut out) throws IOException {
        checkFinished();
        // Ensure that mSuperClass has been assigned.
        superClass();
        // Java 17.
        int version = 0x0000_003d;
        if (mRecordCtors != null) {
            TheMethodMaker.doFinish(mRecordCtors);
        }
        if (mPermittedSubclasses != null) {
            addAttribute(new Attribute.PermittedSubclasses(mConstants, mPermittedSubclasses));
        }
        TheMethodMaker.doFinish(mClinitMethods);
        checkSize(mInterfaces, 65535, "Interface");
        checkSize(mFields, 65535, "Field");
        checkSize(mMethods, 65535, "Method");
        if (mMethods != null) {
            for (TheMethodMaker method : mMethods) {
                method.doFinish();
            }
        }
        out.writeInt(0xCAFEBABE);
        out.writeInt(version);
        mConstants.writeTo(out);
        out.writeShort(mModifiers);
        out.writeShort(mThisClass.mIndex);
        out.writeShort(mSuperClass.mIndex);
        if (mInterfaces == null) {
            out.writeShort(0);
        } else {
            out.writeShort(mInterfaces.size());
            for (ConstantPool.C_Class iface : mInterfaces) {
                out.writeShort(iface.mIndex);
            }
        }
        if (mFields == null) {
            out.writeShort(0);
        } else {
            out.writeShort(mFields.size());
            for (TheFieldMaker field : mFields.values()) {
                field.writeTo(out);
            }
        }
        if (mMethods == null) {
            out.writeShort(0);
        } else {
            out.writeShort(mMethods.size());
            for (TheMethodMaker method : mMethods) {
                method.writeTo(out);
            }
        }
        writeAttributesTo(out);
    }

    static void checkSize(Map<?, ?> c, int maxSize, String desc) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    static void checkSize(Collection<?> c, int maxSize, String desc) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private void checkFinished() {
        if (mConstants == null) {
            throw new IllegalStateException("Class definition is already finished");
        }
    }

    private void noExactConstants() {
        checkFinished();
        if (mExactConstants != null) {
            throw new IllegalStateException("Class has exact constants defined");
        }
    }

    @Override
    public BaseType type() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    BaseType typeFrom(Object type) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * @return bootstrap index
     */
    int addBootstrapMethod(ConstantPool.C_MethodHandle method, ConstantPool.Constant[] args) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    boolean allowExactConstants() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * @return slot
     */
    int addExactConstant(Object value, boolean shared) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Always throws an exception.
     */
    static RuntimeException toUnchecked(Throwable e) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Define this code in a separate class such that it only loads when actually needed.
     */
    private static class AsRecord {

        private static TheMethodMaker apply(TheClassMaker cm) {
            cm.extend("java.lang.Record").final_();
            Attribute.Record recordAttr = new Attribute.Record(cm.mConstants);
            cm.addAttribute(recordAttr);
            Map<String, TheFieldMaker> fields = cm.mFields;
            if (fields == null) {
                fields = Collections.emptyMap();
            }
            Object[] paramTypes = new Object[fields.size()];
            {
                int i = 0;
                for (TheFieldMaker fm : fields.values()) {
                    Attribute.Record.Entry entry = recordAttr.add(fm);
                    paramTypes[i++] = fm;
                    if (fm.type().isAnnotatable()) {
                        fm.type().applyAnnotations(entry, cm, new TypeAnnotationMaker.Target0(0x13));
                    }
                }
            }
            TheMethodMaker ctor = cm.addConstructor(paramTypes);
            ctor.mModifiers = cm.mModifiers & (Modifier.PUBLIC | Modifier.PROTECTED | Modifier.PRIVATE);
            ctor.useReturnLabel();
            ctor.invokeSuperConstructor();
            cm.mRecordCtors = new ArrayList<TheMethodMaker>(2);
            cm.mRecordCtors.add(ctor);
            if (!fields.isEmpty()) {
                var finisher = new TheMethodMaker(ctor);
                cm.mRecordCtors.add(finisher);
                int i = 0;
                for (TheFieldMaker fm : fields.values()) {
                    finisher.field(fm.name()).set(finisher.param(i++));
                }
            }
            // Identify the methods which have already been added, and don't add them again.
            // 1: add equals, 2: add hashCode, 4: add toString
            int toAdd = 1 | 2 | 4;
            Set<String> toSkip = null;
            if (cm.mMethods != null) {
                for (TheMethodMaker mm : cm.mMethods) {
                    BaseType.Method m = mm.mMethod;
                    String name = m.name();
                    switch(name) {
                        case "equals":
                            if (m.returnType() == BaseType.BOOLEAN && m.paramTypes().length == 1 && m.paramTypes()[0] == BaseType.from(Object.class)) {
                                toAdd &= ~1;
                            }
                            continue;
                        case "hashCode":
                            if (m.returnType() == BaseType.INT && m.paramTypes().length == 0) {
                                toAdd &= ~2;
                            }
                            continue;
                        case "toString":
                            if (m.paramTypes().length == 0 && m.returnType() == BaseType.from(String.class)) {
                                toAdd &= ~4;
                            }
                            continue;
                    }
                    TheFieldMaker field = fields.get(name);
                    if (field != null && m.paramTypes().length == 0 && m.returnType() == field.type()) {
                        if (toSkip == null) {
                            toSkip = new LinkedHashSet<>();
                        }
                        toSkip.add(name);
                    }
                }
            }
            // Add the accessor methods.
            for (TheFieldMaker fm : fields.values()) {
                String name = fm.name();
                if (toSkip == null || !toSkip.contains(name)) {
                    MethodMaker mm = cm.addMethod(fm, name).public_().final_();
                    mm.return_(mm.field(name));
                }
            }
            // Add the basic Object methods.
            if ((toAdd & 1) != 0) {
                MethodMaker mm = cm.addMethod(boolean.class, "equals", Object.class).public_().final_();
                var args = new Object[2 + fields.size()];
                args[0] = mm.class_();
                // no names
                args[1] = "";
                getters(mm, fields, args, 2);
                var bootstrap = mm.var("java.lang.runtime.ObjectMethods").indy("bootstrap", args);
                mm.return_(bootstrap.invoke(boolean.class, "equals", new Object[] { cm, Object.class }, mm.this_(), mm.param(0)));
            }
            if ((toAdd & 2) != 0) {
                MethodMaker mm = cm.addMethod(int.class, "hashCode").public_().final_();
                var args = new Object[2 + fields.size()];
                args[0] = mm.class_();
                // no names
                args[1] = "";
                getters(mm, fields, args, 2);
                var bootstrap = mm.var("java.lang.runtime.ObjectMethods").indy("bootstrap", args);
                mm.return_(bootstrap.invoke(int.class, "hashCode", new Object[] { cm }, mm.this_()));
            }
            if ((toAdd & 4) != 0) {
                MethodMaker mm = cm.addMethod(String.class, "toString").public_().final_();
                var names = new StringBuilder();
                for (String name : fields.keySet()) {
                    if (!names.isEmpty()) {
                        names.append(';');
                    }
                    names.append(name);
                }
                var args = new Object[2 + fields.size()];
                args[0] = mm.class_();
                args[1] = names.toString();
                getters(mm, fields, args, 2);
                var bootstrap = mm.var("java.lang.runtime.ObjectMethods").indy("bootstrap", args);
                mm.return_(bootstrap.invoke(String.class, "toString", new Object[] { cm }, mm.this_()));
            }
            return ctor;
        }

        private static void getters(MethodMaker mm, Map<String, TheFieldMaker> fields, Object[] args, int offset) {
            for (String name : fields.keySet()) {
                args[offset++] = mm.field(name).methodHandleGet();
            }
        }
    }
}
