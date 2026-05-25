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

import java.lang.invoke.CallSite;
import java.lang.invoke.ConstantBootstraps;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandleInfo;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.invoke.StringConcatFactory;
import java.lang.invoke.VarHandle;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;
import static java.lang.invoke.MethodHandleInfo.*;
import static java.util.Objects.*;
import static org.cojen.maker.Opcodes.*;
import static org.cojen.maker.BaseType.*;
import static org.cojen.maker.BytesOut.*;

/**
 * @author Brian S O'Neill
 */
class TheMethodMaker extends ClassMember implements MethodMaker {

    private static final int MAX_CODE_LENGTH = 65535;

    private static final boolean OPTIMIZE = true;

    // Accessed by tests. Don't access the constant directly because changing it requires that
    // the tests be recompiled.
    static boolean optimizeEnabled() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    final BaseType.Method mMethod;

    private ParamVar[] mParams;

    private int mLineNum = -1;

    private Op mFirstOp;

    private Op mLastOp;

    private ClassVar mClassVar;

    private ParamVar mThisVar;

    private SuperVar mSuperVar;

    private List<Handler> mExceptionHandlers;

    private Lab mReturnLabel;

    // Remaining fields are only used when doFinish is called.
    private byte[] mCode;

    private int mCodeLen;

    private LocalVar[] mVars;

    private LocalVar[] mStack;

    private int mStackSize;

    private int mMaxStackSlot;

    // Count of labels which need to be positioned to define all branch targets.
    private int mUnpositionedLabels;

    private StackMapTable mStackMapTable;

    private Attribute.MethodParameters mMethodParameters;

    private Attribute.ParameterAnnotations[] mParameterAnnotationsSet;

    private Attribute.ConstantList mExceptionsThrown;

    private int mFinished;

    TheMethodMaker(TheClassMaker classMaker, BaseType.Method method) {
        super(classMaker, method.name(), method.descriptor());
        mMethod = method;
        if (method.returnType().isAnnotatable()) {
            method.returnType().applyAnnotations(this, new TypeAnnotationMaker.Target0(0x14));
        }
        BaseType[] paramTypes = method.paramTypes();
        for (int i = 0; i < paramTypes.length; i++) {
            BaseType paramType = paramTypes[i];
            if (paramType.isAnnotatable()) {
                paramType.applyAnnotations(this, new TypeAnnotationMaker.Target1(0x16, i));
            }
        }
    }

    /**
     * Append another maker, used for defining a clinit sub-method. Also call useReturnLabel.
     */
    TheMethodMaker(TheMethodMaker prev) {
        super(prev.mClassMaker, prev.mName, prev.mDescriptor);
        mMethod = prev.mMethod;
    }

    /**
     * Must call on each clinit method.
     */
    void useReturnLabel() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private void positionReturnLabel() {
        if (mReturnLabel != null) {
            mReturnLabel.here();
            mReturnLabel = null;
        }
    }

    void doFinish() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private IllegalStateException finishFail(String message) {
        return new IllegalStateException(message + " (method: \"" + name() + "\")");
    }

    /**
     * Stitch methods together and finish as one. List can be null or empty.
     */
    static void doFinish(List<TheMethodMaker> list) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Overridden by the subclass which allows standalone methods to be defined.
     */
    protected void disallowFinish(boolean disallow) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private static boolean flowsThroughEnd(Op lastOp) {
        if (lastOp instanceof BytecodeOp) {
            if (lastOp instanceof ReturnOp) {
                return false;
            } else {
                byte opcode = ((BytecodeOp) lastOp).op();
                if (opcode == GOTO || opcode == GOTO_W || opcode == ATHROW) {
                    return false;
                }
            }
        }
        return true;
    }

    @Override
    public Type getReturnType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public Type[] getParamTypes() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public MethodMaker public_() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public MethodMaker private_() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public MethodMaker protected_() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public MethodMaker static_() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public MethodMaker final_() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public MethodMaker synchronized_() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public MethodMaker abstract_() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public MethodMaker native_() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public MethodMaker synthetic() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public MethodMaker bridge() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public MethodMaker receiverType(Type type) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public MethodMaker varargs() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public MethodMaker throws_(Object type) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public MethodMaker override() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private boolean override(BaseType.Method method) {
        if (method != null && !method.isStatic() && !method.isPrivate()) {
            if (method.isFinal()) {
                throw new IllegalStateException("Cannot override a final method");
            }
            return true;
        }
        return false;
    }

    @Override
    public MethodMaker signature(Object... components) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public ClassVar class_() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public LocalVar this_() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * @return null if defining a static method
     */
    LocalVar tryThis() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public Variable super_() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public Variable super_(Object objType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public Parameter param(int index) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public int paramCount() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private ParamVar[] params() {
        ParamVar[] params = mParams;
        if (params == null) {
            initParams();
            params = mParams;
        }
        return params;
    }

    private void initParams() {
        initParams(null);
    }

    private void initParams(BaseType thisType) {
        int count = mMethod.paramTypes().length;
        int slot = 0;
        if (!Modifier.isStatic(mModifiers)) {
            if (thisType == null) {
                thisType = mClassMaker.type();
            }
            mThisVar = "<init>".equals(name()) ? new InitThisVar(thisType) : new ParamVar(thisType, 0);
            mThisVar.mSlot = 0;
            count++;
            slot = 1;
        }
        int i = 0;
        mParams = new ParamVar[count];
        if (mThisVar != null) {
            mParams[i++] = mThisVar;
        }
        for (BaseType t : mMethod.paramTypes()) {
            var param = new ParamVar(t, i);
            param.mSlot = slot;
            slot += param.slotWidth();
            mParams[i++] = param;
        }
    }

    @Override
    public LocalVar var(Object type) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void lineNum(int num) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public Label label() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void goto_(Label label) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void return_() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private void doReturn() {
        if (mReturnLabel == null) {
            addOp(new ReturnOp(RETURN, 0));
        } else {
            addOp(new BranchOp(GOTO, 0, mReturnLabel));
        }
    }

    @Override
    public void return_(Object value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public FieldVar field(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    FieldVar field(BaseType type, String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private BaseFieldVar field(LocalVar var, String name) {
        BaseType type = var.mType.box();
        BaseType.Field field = findField(type, name);
        if (field.isStatic()) {
            var = null;
        }
        return new FieldVar(var, mConstants.addField(type, field)).access();
    }

    private BaseType.Field findField(BaseType type, String name) {
        BaseType.Field field = type.findField(name);
        if (field == null) {
            String message = "Field not found in " + type.name() + ": " + name;
            if (!type.classExists()) {
                message = message + " (class not found)";
            }
            throw new IllegalStateException(message);
        }
        return field;
    }

    @Override
    public Variable invoke(String name, Object... values) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void invokeSuperConstructor(Object... values) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void invokeThisConstructor(Object... values) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private void invokeConstructor(ConstantPool.C_Class type, Object[] values) {
        if (!"<init>".equals(name())) {
            throw new IllegalStateException("Not defining a constructor");
        }
        doInvoke(type.mType, this_(), "<init>", -1, values, null, null);
        addOp(new Op() {

            @Override
            void appendTo(TheMethodMaker m) {
                throw new UnsupportedOperationException("STUB: not implemented");
            }
        });
    }

    /**
     * @param instance non-null if can invoke an instance method; null if static only
     * @param inherit -1: cannot invoke inherited method, 0: can invoke inherited method,
     * 1: can only invoke super class method
     * @param args contains constants and variables
     * @param specificReturnType optional
     * @param specificParamTypes optional
     */
    LocalVar doInvoke(BaseType type, OwnedVar instance, String methodName, int inherit, Object[] args, BaseType specificReturnType, BaseType[] specificParamTypes) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public Variable invoke(MethodHandle handle, Object... values) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public Variable new_(Object objType, Object... values) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private LocalVar doNew(BaseType type, Object[] values, BaseType[] specificParamTypes) {
        if (type.isArray()) {
            if (values == null || values.length == 0) {
                throw new IllegalArgumentException("At least one dimension is required");
            }
            int dims = type.dimensions();
            if (values.length > dims || dims > 255) {
                throw new IllegalArgumentException("Too many dimensions");
            }
            for (Object size : values) {
                addPushOp(INT, size);
            }
            if (values.length == 1) {
                BaseType elementType = type.elementType();
                if (elementType.isObject()) {
                    ConstantPool.C_Class constant = mConstants.addClass(elementType);
                    addOp(new BytecodeOp(ANEWARRAY, 0) {

                        @Override
                        void appendTo(TheMethodMaker m) {
                            throw new UnsupportedOperationException("STUB: not implemented");
                        }
                    });
                } else {
                    byte atype = switch(elementType.typeCode()) {
                        case T_BOOLEAN ->
                            4;
                        case T_CHAR ->
                            5;
                        case T_FLOAT ->
                            6;
                        case T_DOUBLE ->
                            7;
                        case T_BYTE ->
                            8;
                        case T_SHORT ->
                            9;
                        case T_INT ->
                            10;
                        case T_LONG ->
                            11;
                        default ->
                            throw new IllegalArgumentException(elementType.name());
                    };
                    addOp(new BytecodeOp(NEWARRAY, 0) {

                        @Override
                        void appendTo(TheMethodMaker m) {
                            throw new UnsupportedOperationException("STUB: not implemented");
                        }
                    });
                }
            } else {
                ConstantPool.C_Class constant = mConstants.addClass(type);
                addOp(new BytecodeOp(MULTIANEWARRAY, values.length - 1) {

                    @Override
                    void appendTo(TheMethodMaker m) {
                        throw new UnsupportedOperationException("STUB: not implemented");
                    }
                });
            }
        } else if (!type.isHidden()) {
            ConstantPool.C_Class constant = mConstants.addClass(type);
            addOp(new BytecodeOp(NEW, 0) {

                @Override
                void appendTo(TheMethodMaker m) {
                    throw new UnsupportedOperationException("STUB: not implemented");
                }
            });
            doInvoke(type, null, "<init>", -1, values, null, specificParamTypes);
        } else {
            return doInvoke(type, null, "<init>", -1, values, null, specificParamTypes);
        }
        return storeToNewVar(type);
    }

    @Override
    public Variable catch_(Label start, Label end, Object type) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private Lab startLab(Label start) {
        Lab startLab = target(start);
        if (!startLab.isPositioned()) {
            throw new IllegalStateException("Start is unpositioned");
        }
        return startLab;
    }

    private Variable catch_(Lab startLab, Lab endLab, Object type) {
        BaseType catchType;
        if (type == null) {
            catchType = BaseType.from(Throwable.class);
        } else {
            catchType = mClassMaker.typeFrom(type);
        }
        return catch_(catchType, startLab, endLab, type);
    }

    /**
     * @param type user-given catch type; is only checked if null or not
     */
    private Variable catch_(BaseType catchType, Lab startLab, Lab endLab, Object type) {
        ConstantPool.C_Class catchClass = mConstants.addClass(catchType);
        int smCatchCode = SM_OBJECT | catchClass.mIndex << 8;
        // Generated catch class should "catch all" when given type is null. Granted, it's
        // always Throwable, but it matches what's generated for finally blocks.
        if (type == null) {
            catchClass = null;
        }
        var handlerLab = new HandlerLab(catchType, smCatchCode);
        // Insert an operation at the start of the handled block, to capture the set of defined
        // local variables during flow analysis.
        Op startOp = new Op() {

            @Override
            void appendTo(TheMethodMaker m) {
                throw new UnsupportedOperationException("STUB: not implemented");
            }

            @Override
            Op flow(Flow flow, Op prev) {
                throw new UnsupportedOperationException("STUB: not implemented");
            }
        };
        Op next = startLab.mNext;
        startLab.mNext = startOp;
        startOp.mNext = next;
        if (next == null) {
            mLastOp = startOp;
        }
        handlerLab.here();
        var handler = new Handler(startLab, endLab, handlerLab, catchClass);
        if (mExceptionHandlers == null) {
            mExceptionHandlers = new ArrayList<>(4);
        }
        mExceptionHandlers.add(handler);
        return storeToNewVar(catchType);
    }

    @Override
    public Variable catch_(Label start, Label end, Object... types) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void catch_(Label start, Object type, Consumer<Variable> handler) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private static void adjustPushCount(Object value, int amt) {
        if (value instanceof OwnedVar var) {
            var.adjustPushCount(amt);
        }
    }

    /**
     * @param op an "if" opcode
     */
    private static byte flipIf(byte op) {
        /*
          Adjust the opcode to branch to the opposite target.

          ==  to  !=
          !=  to  ==
          <   to  >=
          >=  to  <
          >   to  <=
          <=  to  >
        */
        return (byte) (op >= IFNULL ? (op ^ 1) : ((op - 1) ^ 1) + 1);
    }

    private static final class Handler implements ExceptionHandler {

        final Lab mStartLab, mEndLab;

        final HandlerLab mHandlerLab;

        ConstantPool.C_Class mCatchClass;

        Handler(Lab start, Lab end, HandlerLab handler, ConstantPool.C_Class catchClass) {
            mStartLab = start;
            mEndLab = end;
            mHandlerLab = handler;
            mCatchClass = catchClass;
            start.handler();
            end.handler();
            handler.handler();
        }

        /**
         * Copy constructor.
         */
        Handler(Handler h, ConstantPool.C_Class catchClass) {
            mStartLab = h.mStartLab;
            mEndLab = h.mEndLab;
            mHandlerLab = h.mHandlerLab;
            mCatchClass = catchClass;
        }

        @Override
        public int startAddr() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public int endAddr() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public int handlerAddr() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public ConstantPool.C_Class catchClass() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    @Override
    public void finally_(Label start, Runnable handler) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Gather/modify a branch target outside a finally range.
     *
     * @param inside labels inside the finally range; can be null if empty
     * @param exits maps final targets to handler labels
     * @return new or existing target label
     */
    private Lab finallyExit(HashSet<Lab> inside, Map<Lab, Lab> exits, Lab target) {
        if (inside == null || !inside.contains(target)) {
            Lab handlerLab = exits.get(target);
            if (handlerLab == null) {
                handlerLab = new Lab();
                exits.put(target, handlerLab);
            }
            target = handlerLab;
            target.targeted();
        }
        return target;
    }

    @Override
    public Variable concat(Object... values) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public Field access(VarHandle handle, Object... values) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void nop() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public ClassMaker addInnerClass(String className) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public ClassMaker addExplicitInnerClass(String fullName, String className) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public MethodHandle finish() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Track an entry which has just been pushed to the stack.
     */
    private void stackPush(BaseType type) {
        stackPush(type, -1);
    }

    /**
     * Track an entry which has just been pushed to the stack.
     *
     * @param newOffset offset of "new" instruction; pass -1 if not pushing a new object
     */
    private void stackPush(BaseType type, int newOffset) {
        int slot;
        if (mStackSize == 0) {
            slot = 0;
        } else {
            LocalVar top = stackTop();
            slot = top.mSlot + top.slotWidth();
        }
        LocalVar top;
        if (newOffset < 0) {
            top = new LocalVar(type);
        } else {
            top = new NewVar(type, newOffset);
        }
        top.mSlot = slot;
        if (mStackSize >= mStack.length) {
            mStack = Arrays.copyOf(mStack, mStack.length << 1);
        }
        mStack[mStackSize++] = top;
        int max = slot + top.slotWidth();
        if (max > mMaxStackSlot) {
            mMaxStackSlot = max;
        }
    }

    /**
     * Remove the top stack entry.
     */
    private void stackPop() {
        byte op = switch(stackTop().mType.typeCode()) {
            default ->
                POP;
            case T_LONG, T_DOUBLE ->
                POP2;
        };
        appendOp(op, 1);
    }

    private LocalVar stackTop() {
        return mStack[mStackSize - 1];
    }

    /**
     * Push a constant to the stack.
     *
     * @param type non-null
     */
    private void pushConstant(Object value, BaseType type) {
        if (value == null) {
            appendByte(ACONST_NULL);
            stackPush(Null.THE);
        } else if (value instanceof String str) {
            pushConstant(mConstants.addString(str), type);
        } else if (value instanceof Class clazz) {
            pushConstant(mConstants.addClass(BaseType.from(clazz)), type);
        } else if (value instanceof Number) {
            if (value instanceof Integer num) {
                pushConstant(num.intValue(), type);
            } else if (value instanceof Long num) {
                pushConstant(num.longValue(), type);
            } else if (value instanceof Float num) {
                pushConstant(num.floatValue(), type);
            } else if (value instanceof Double num) {
                pushConstant(num.doubleValue(), type);
            } else if (value instanceof Byte num) {
                pushConstant(num.byteValue(), type);
            } else if (value instanceof Short num) {
                pushConstant(num.shortValue(), type);
            } else {
                throw new AssertionError();
            }
        } else if (value instanceof Boolean b) {
            pushConstant(b ? 1 : 0, type);
        } else if (value instanceof Character c) {
            pushConstant(c.charValue(), type);
        } else if (value instanceof BaseType t) {
            pushConstant(mConstants.addClass(t), type);
        } else if (value instanceof MethodType mt) {
            pushConstant(mConstants.addMethodType(mt), type);
        } else if (value instanceof MethodHandleInfo info) {
            pushConstant(mConstants.addMethodHandle(info), type);
        } else {
            throw new AssertionError();
        }
    }

    /**
     * Push a constant value to the stack.
     */
    private void pushConstant(int value, BaseType type) {
        if (value >= -1 && value <= 5) {
            appendByte(ICONST_0 + value);
        } else if (value >= -128 && value < 128) {
            appendByte(BIPUSH);
            appendByte(value);
        } else if (value >= -32768 && value < 32768) {
            appendByte(SIPUSH);
            appendShort(value);
        } else {
            pushConstant(mConstants.addInteger(value), type);
            return;
        }
        stackPush(type);
    }

    /**
     * Push a constant value to the stack.
     */
    private void pushConstant(long value, BaseType type) {
        if (value >= 0 && value <= 1) {
            appendByte((byte) (LCONST_0 + value));
        } else {
            appendByte(LDC2_W);
            appendShort(mConstants.addLong(value).mIndex);
        }
        stackPush(type);
    }

    /**
     * Push a constant value to the stack.
     */
    private void pushConstant(float value, BaseType type) {
        byte op;
        if (Float.compare(value, 0.0f) == 0) {
            // account for -0.0 constant
            op = FCONST_0;
        } else if (value == 1) {
            op = FCONST_1;
        } else if (value == 2) {
            op = FCONST_2;
        } else {
            pushConstant(mConstants.addFloat(value), type);
            return;
        }
        appendByte(op);
        stackPush(type);
    }

    /**
     * Push a constant value to the stack.
     */
    private void pushConstant(double value, BaseType type) {
        doAppend: {
            byte op;
            if (Double.compare(value, 0.0) == 0) {
                // account for -0.0 constant
                op = DCONST_0;
            } else if (value == 1) {
                op = DCONST_1;
            } else {
                appendByte(LDC2_W);
                appendShort(mConstants.addDouble(value).mIndex);
                break doAppend;
            }
            appendByte(op);
        }
        stackPush(type);
    }

    /**
     * Push a constant value to the stack. Must not be used for long or double types.
     */
    private void pushConstant(ConstantPool.Constant constant, BaseType type) {
        int index = constant.mIndex;
        if (index < 256) {
            appendByte(LDC);
            appendByte(index);
        } else {
            appendByte(LDC_W);
            appendShort(index);
        }
        stackPush(type);
    }

    /**
     * Push a local variable to the stack.
     */
    private void pushVar(LocalVar var) {
        int slot = var.mSlot;
        if (slot < 0) {
            // Must be a local variable with a slot assigned by flow analysis.
            throw new AssertionError();
        }
        doPush: {
            byte op;
            tiny: {
                switch(var.mType.stackMapCode()) {
                    default:
                        throw finishFail("Unsupported variable type: " + var.mType.name());
                    case SM_INT:
                        if (slot <= 3) {
                            op = ILOAD_0;
                            break tiny;
                        }
                        op = ILOAD;
                        break;
                    case SM_FLOAT:
                        if (slot <= 3) {
                            op = FLOAD_0;
                            break tiny;
                        }
                        op = FLOAD;
                        break;
                    case SM_DOUBLE:
                        if (slot <= 3) {
                            op = DLOAD_0;
                            break tiny;
                        }
                        op = DLOAD;
                        break;
                    case SM_LONG:
                        if (slot <= 3) {
                            op = LLOAD_0;
                            break tiny;
                        }
                        op = LLOAD;
                        break;
                    case SM_OBJECT:
                        if (slot <= 3) {
                            op = ALOAD_0;
                            break tiny;
                        }
                        op = ALOAD;
                        break;
                }
                if (slot < 256) {
                    appendByte(op);
                    appendByte(slot);
                } else {
                    appendByte(WIDE);
                    appendByte(op);
                    appendShort(slot);
                }
                break doPush;
            }
            appendByte(op + slot);
        }
        stackPush(var.mType);
    }

    /**
     * Converts the item on the top of the stack. Must call canConvert first and pass in the code.
     */
    private void convert(BaseType from, BaseType to, int code) {
        if (code <= 0) {
            return;
        }
        if (code < 7) {
            convertPrimitive(to, code);
            return;
        }
        if (code < 14) {
            code -= 7;
            BaseType primTo = convertPrimitive(to, code);
            if (primTo == null) {
                // Assume converting to Object/Number. Need something specific.
                primTo = convertPrimitive(from.box(), code);
            }
            box(primTo);
            return;
        }
        if (code < 21) {
            // See doAddConversionOp.
            throw new AssertionError();
        }
        if (code < 28) {
            unbox(from);
            convertPrimitive(to, code - 21);
            return;
        }
        throw new AssertionError();
    }

    private BaseType convertPrimitive(BaseType to, int code) {
        switch(code) {
            default:
                return to.unbox();
            case 3:
                appendOp(I2L, 1);
                to = LONG;
                break;
            case 4:
                appendOp(I2F, 1);
                to = FLOAT;
                break;
            case 5:
                appendOp(I2D, 1);
                to = DOUBLE;
                break;
            case 6:
                appendOp(F2D, 1);
                to = DOUBLE;
                break;
        }
        stackPush(to);
        return to;
    }

    /**
     * Box a primitive type on the stack, resulting in an object on the stack.
     */
    private void box(BaseType primType) {
        BaseType objType = primType.box();
        BaseType.Method method = objType.findMethod("valueOf", new BaseType[] { primType }, -1, 1, null, null);
        appendOp(INVOKESTATIC, 1);
        appendShort(mConstants.addMethod(method).mIndex);
        stackPush(objType);
    }

    /**
     * Unbox a boxed primitive type on the stack, resulting in a primitive type on the stack.
     * Can throw a NullPointerException at runtime.
     */
    private void unbox(BaseType objType) {
        BaseType primType = objType.unbox();
        BaseType.Method method = objType.findMethod(primType.name() + "Value", new BaseType[0], -1, -1, null, null);
        appendOp(INVOKEVIRTUAL, 1);
        appendShort(mConstants.addMethod(method).mIndex);
        stackPush(primType);
    }

    /**
     * Pop an item off the stack and store the result into a local variable.
     */
    private void storeVar(LocalVar var) {
        int slot = var.mSlot;
        byte op;
        tiny: {
            switch(var.mType.stackMapCode()) {
                default:
                    throw finishFail("Unsupported variable type: " + var.mType.name());
                case SM_INT:
                    if (slot <= 3) {
                        op = ISTORE_0;
                        break tiny;
                    }
                    op = ISTORE;
                    break;
                case SM_FLOAT:
                    if (slot <= 3) {
                        op = FSTORE_0;
                        break tiny;
                    }
                    op = FSTORE;
                    break;
                case SM_DOUBLE:
                    if (slot <= 3) {
                        op = DSTORE_0;
                        break tiny;
                    }
                    op = DSTORE;
                    break;
                case SM_LONG:
                    if (slot <= 3) {
                        op = LSTORE_0;
                        break tiny;
                    }
                    op = LSTORE;
                    break;
                case SM_OBJECT:
                    if (slot <= 3) {
                        op = ASTORE_0;
                        break tiny;
                    }
                    op = ASTORE;
                    break;
            }
            if (slot < 256) {
                appendOp(op, 1);
                appendByte(slot);
            } else {
                appendOp(WIDE, 1);
                appendByte(op);
                appendShort(slot);
            }
            return;
        }
        appendOp((byte) (op + slot), 1);
    }

    /**
     * @param stackPop amount of stack elements popped by this operation
     */
    private void appendOp(byte op, int stackPop) {
        appendByte(op);
        if (stackPop > 0) {
            int newSize = mStackSize - stackPop;
            if (newSize < 0) {
                throw finishFail("Stack is empty");
            }
            mStackSize = newSize;
        }
    }

    private void appendByte(int v) {
        ensureSpace(1);
        mCode[mCodeLen++] = (byte) v;
    }

    private void appendShort(int v) {
        ensureSpace(2);
        cShortArrayHandle.set(mCode, mCodeLen, (short) v);
        mCodeLen += 2;
    }

    private void appendInt(int v) {
        ensureSpace(4);
        cIntArrayHandle.set(mCode, mCodeLen, v);
        mCodeLen += 4;
    }

    private void appendPad(int pad) {
        ensureSpace(pad);
        mCodeLen += pad;
    }

    private void ensureSpace(int amt) {
        int require = mCodeLen + amt - mCode.length;
        if (require > 0) {
            growSpace(require);
        }
    }

    private void growSpace(int require) {
        int newLen = Math.max(mCode.length + require, mCode.length << 1);
        newLen = Math.min(newLen, MAX_CODE_LENGTH);
        if (newLen <= mCode.length) {
            throw finishFail("Code limit reached");
        }
        mCode = Arrays.copyOf(mCode, newLen);
    }

    private void addOp(Op op) {
        op.lineNum(mLineNum);
        Op last = mLastOp;
        if (last == null) {
            mFirstOp = op;
        } else {
            last.mNext = op;
        }
        mLastOp = op;
    }

    private void addOps(Op op, Op last) {
        if (mLastOp == null) {
            mFirstOp = op;
        } else {
            mLastOp.mNext = op;
        }
        mLastOp = last;
    }

    /**
     * Assigns next op for the previous op.
     */
    private void removeOps(Op prev, Op next) {
        if (prev == null) {
            mFirstOp = next;
        } else {
            prev.mNext = next;
        }
        if (next == null) {
            mLastOp = prev;
        }
    }

    /**
     * @param replacement a new op which isn't in the linked list
     */
    private void replaceOp(Op prev, Op original, Op replacement) {
        replacement.lineNum(original.lineNum());
        if (prev == null) {
            mFirstOp = replacement;
        } else {
            prev.mNext = replacement;
        }
        if ((replacement.mNext = original.mNext) == null) {
            mLastOp = replacement;
        }
    }

    /**
     * @param savepoint was mLastOp
     * @return start of chain which was clipped off
     */
    private Op rollback(Op savepoint) {
        if (savepoint == mLastOp) {
            // Nothing to rollback.
            return null;
        }
        Op start;
        if (savepoint == null) {
            start = mFirstOp;
            mFirstOp = null;
        } else {
            start = savepoint.mNext;
            savepoint.mNext = null;
        }
        mLastOp = savepoint;
        return start;
    }

    /**
     * Insert an object push operation immediately after a savepoint.
     *
     * @param savepoint was mLastOp
     * @param instance object instance to push
     * @return updated savepoint
     */
    private Op pushInstanceAt(Op savepoint, OwnedVar instance) {
        Op end = mLastOp;
        if (end == savepoint) {
            instance.pushObject();
            savepoint = mLastOp;
        } else {
            Op rest = rollback(savepoint);
            instance.pushObject();
            savepoint = mLastOp;
            mLastOp.mNext = rest;
            mLastOp = end;
        }
        return savepoint;
    }

    /**
     * @param stackPop amount of stack elements popped by this operation
     */
    private void addBytecodeOp(byte op, int stackPop) {
        addOp(new BytecodeOp(op, stackPop));
    }

    /**
     * Add a push constant or push variable operation, and optionally perform a conversion.
     *
     * @param type desired type of entry on the stack; pass null if anything can be pushed
     * @return actual type
     */
    private BaseType addPushOp(BaseType type, Object value) {
        Op savepoint = mLastOp;
        try {
            return doAddPushOp(type, value);
        } catch (Throwable e) {
            rollback(savepoint);
            throw e;
        }
    }

    private BaseType doAddPushOp(BaseType type, Object value) {
        if (value instanceof OwnedVar owned) {
            if (owned.tryPushTo(this)) {
                return addConversionOp(owned.type(), type);
            }
            throw new IllegalStateException("Unknown variable");
        }
        BaseType constantType;
        if (value == null) {
            if (type != null && type.isPrimitive()) {
                throw new IllegalStateException("Cannot store null into primitive variable");
            }
            constantType = Null.THE;
        } else if (value instanceof String str) {
            int utflen = BytesOut.checkUTF(str);
            if (utflen > 0) {
                throw new IllegalArgumentException("String constant is too large: " + utflen + " bytes");
            }
            constantType = BaseType.from(String.class);
        } else if (value instanceof Class clazz) {
            constantType = BaseType.from(Class.class);
            if (clazz.isPrimitive()) {
                new LocalVar(BaseType.from(clazz).box()).field("TYPE").push();
                return addConversionOp(constantType, type);
            }
        } else if (value instanceof Number) {
            if (value instanceof Integer) {
                constantType = INT;
                if (type != null) {
                    int v = (Integer) value;
                    switch(type.unboxTypeCode()) {
                        case T_BYTE:
                            if (((byte) v) == v) {
                                value = (byte) v;
                                constantType = BYTE;
                            }
                            break;
                        case T_SHORT:
                            if (((short) v) == v) {
                                value = (short) v;
                                constantType = SHORT;
                            }
                            break;
                        case T_FLOAT:
                            float fv = (float) v;
                            if ((int) fv == v && v != Integer.MAX_VALUE) {
                                value = fv;
                                constantType = FLOAT;
                            }
                            break;
                        case T_DOUBLE:
                            value = (double) v;
                            constantType = DOUBLE;
                            break;
                        case T_LONG:
                            value = (long) v;
                            constantType = LONG;
                            break;
                        case T_CHAR:
                            char cv = (char) v;
                            if ((int) cv == v) {
                                value = cv;
                                constantType = CHAR;
                            }
                            break;
                    }
                }
            } else if (value instanceof Long) {
                constantType = LONG;
                if (type != null) {
                    long v = (Long) value;
                    switch(type.unboxTypeCode()) {
                        case T_BYTE:
                            byte bv = (byte) v;
                            if ((long) bv == v) {
                                value = bv;
                                constantType = BYTE;
                            }
                            break;
                        case T_SHORT:
                            short sv = (short) v;
                            if ((long) sv == v) {
                                value = sv;
                                constantType = SHORT;
                            }
                            break;
                        case T_INT:
                            int iv = (int) v;
                            if ((long) iv == v) {
                                value = iv;
                                constantType = INT;
                            }
                            break;
                        case T_FLOAT:
                            float fv = (float) v;
                            if ((long) fv == v && v != Long.MAX_VALUE) {
                                value = fv;
                                constantType = FLOAT;
                            }
                            break;
                        case T_DOUBLE:
                            double dv = (double) v;
                            if ((long) dv == v && v != Long.MAX_VALUE) {
                                value = dv;
                                constantType = DOUBLE;
                            }
                            break;
                        case T_CHAR:
                            char cv = (char) v;
                            if ((long) cv == v) {
                                value = cv;
                                constantType = CHAR;
                            }
                            break;
                    }
                }
            } else if (value instanceof Float) {
                constantType = FLOAT;
                if (type != null) {
                    float v = (Float) value;
                    switch(type.unboxTypeCode()) {
                        case T_BYTE:
                            byte bv = (byte) v;
                            if ((float) bv == v) {
                                value = bv;
                                constantType = BYTE;
                            }
                            break;
                        case T_SHORT:
                            short sv = (short) v;
                            if ((float) sv == v) {
                                value = sv;
                                constantType = SHORT;
                            }
                            break;
                        case T_INT:
                            int iv = (int) v;
                            if ((float) iv == v && v != 0x1p31f) {
                                value = iv;
                                constantType = INT;
                            }
                            break;
                        case T_LONG:
                            long lv = (long) v;
                            if ((float) lv == v && v != 0x1p63f) {
                                value = lv;
                                constantType = LONG;
                            }
                            break;
                        case T_DOUBLE:
                            value = (double) v;
                            constantType = DOUBLE;
                            break;
                        case T_CHAR:
                            char cv = (char) v;
                            if ((float) cv == v) {
                                value = cv;
                                constantType = CHAR;
                            }
                            break;
                    }
                }
            } else if (value instanceof Double) {
                constantType = DOUBLE;
                if (type != null) {
                    double v = (Double) value;
                    switch(type.unboxTypeCode()) {
                        case T_BYTE:
                            byte bv = (byte) v;
                            if ((double) bv == v) {
                                value = bv;
                                constantType = BYTE;
                            }
                            break;
                        case T_SHORT:
                            short sv = (short) v;
                            if ((double) sv == v) {
                                value = sv;
                                constantType = SHORT;
                            }
                            break;
                        case T_INT:
                            int iv = (int) v;
                            if ((double) iv == v) {
                                value = iv;
                                constantType = INT;
                            }
                            break;
                        case T_FLOAT:
                            float fv = (float) v;
                            if (Double.doubleToRawLongBits(fv) == Double.doubleToRawLongBits(v)) {
                                value = fv;
                                constantType = FLOAT;
                            }
                            break;
                        case T_LONG:
                            long lv = (long) v;
                            if ((double) lv == v && v != 0x1p63) {
                                value = lv;
                                constantType = LONG;
                            }
                            break;
                        case T_CHAR:
                            char cv = (char) v;
                            if ((double) cv == v) {
                                value = cv;
                                constantType = CHAR;
                            }
                            break;
                    }
                }
            } else if (value instanceof Byte) {
                constantType = BYTE;
                if (type != null) {
                    byte v = (Byte) value;
                    switch(type.unboxTypeCode()) {
                        case T_SHORT:
                            value = (short) v;
                            constantType = SHORT;
                            break;
                        case T_INT:
                            value = (int) v;
                            constantType = INT;
                            break;
                        case T_FLOAT:
                            value = (float) v;
                            constantType = FLOAT;
                            break;
                        case T_LONG:
                            value = (long) v;
                            constantType = LONG;
                            break;
                        case T_DOUBLE:
                            value = (double) v;
                            constantType = DOUBLE;
                            break;
                        case T_CHAR:
                            if (v >= 0) {
                                value = (char) v;
                                constantType = CHAR;
                            }
                            break;
                    }
                }
            } else if (value instanceof Short) {
                constantType = SHORT;
                if (type != null) {
                    short v = (Short) value;
                    switch(type.unboxTypeCode()) {
                        case T_BYTE:
                            byte bv = (byte) v;
                            if ((short) bv == v) {
                                value = bv;
                                constantType = BYTE;
                            }
                            break;
                        case T_INT:
                            value = (int) v;
                            constantType = INT;
                            break;
                        case T_FLOAT:
                            value = (float) v;
                            constantType = FLOAT;
                            break;
                        case T_LONG:
                            value = (long) v;
                            constantType = LONG;
                            break;
                        case T_DOUBLE:
                            value = (double) v;
                            constantType = DOUBLE;
                            break;
                        case T_CHAR:
                            if (v >= 0) {
                                value = (char) v;
                                constantType = CHAR;
                            }
                            break;
                    }
                }
            } else {
                throw unsupportedConstant(value);
            }
        } else if (value instanceof Boolean b) {
            if (type != null && type.isObject()) {
                constantType = BaseType.from(Boolean.class);
                BaseType.Field field = constantType.findField(b ? "TRUE" : "FALSE");
                addOp(new FieldOp(GETSTATIC, 0, mConstants.addField(field)));
                return addConversionOp(constantType, type);
            }
            constantType = BOOLEAN;
        } else if (value instanceof Character) {
            constantType = CHAR;
            if (type != null) {
                char v = (Character) value;
                switch(type.unboxTypeCode()) {
                    case T_BYTE:
                        if (v < 128) {
                            value = (byte) v;
                            constantType = BYTE;
                        }
                        break;
                    case T_SHORT:
                        if (v < 32768) {
                            value = (short) v;
                            constantType = SHORT;
                        }
                        break;
                    case T_INT:
                        value = (int) v;
                        constantType = INT;
                        break;
                    case T_FLOAT:
                        value = (float) v;
                        constantType = FLOAT;
                        break;
                    case T_LONG:
                        value = (long) v;
                        constantType = LONG;
                        break;
                    case T_DOUBLE:
                        value = (double) v;
                        constantType = DOUBLE;
                        break;
                }
            }
        } else if (value instanceof BaseType actualType) {
            constantType = BaseType.from(Class.class);
            if (actualType.isPrimitive()) {
                new LocalVar(actualType.box()).field("TYPE").push();
                return addConversionOp(constantType, type);
            }
        } else if (value instanceof MethodType) {
            constantType = BaseType.from(MethodType.class);
        } else if (value instanceof MethodHandleInfo) {
            constantType = BaseType.from(MethodHandleInfo.class);
            if (type != null && type.equals(BaseType.from(MethodHandle.class))) {
                // Conversion to MethodHandle is automatic.
                constantType = type;
            }
        } else if (value instanceof Enum e) {
            constantType = BaseType.from(value.getClass());
            new LocalVar(constantType).field(e.name()).push();
            return addConversionOp(constantType, type);
        } else {
            String actualTypeDesc = ConstableSupport.toTypeDescriptor(value);
            if (actualTypeDesc != null) {
                BaseType actualType = mClassMaker.typeFrom(actualTypeDesc);
                constantType = BaseType.from(Class.class);
                if (actualType.isPrimitive()) {
                    new LocalVar(actualType.box()).field("TYPE").push();
                    return addConversionOp(constantType, type);
                }
                value = actualType;
            } else {
                ConstantVar cv = ConstableSupport.toConstantVar(this, value);
                if (cv != null) {
                    cv.push();
                    return addConversionOp(cv.type(), type);
                }
                throw unsupportedConstant(value);
            }
        }
        addOp(new BasicConstantOp(value, constantType));
        return addConversionOp(constantType, type);
    }

    /**
     * Add a conversion operation, except if the types are the same, or if "to" is null.
     *
     * @throws IllegalStateException if conversion is disallowed
     * @return actual type
     */
    private BaseType addConversionOp(BaseType from, BaseType to) {
        if (to != null && !from.equals(to)) {
            doAddConversionOp(from, to, from.canConvertTo(to));
            return to;
        }
        return from;
    }

    private void doAddConversionOp(BaseType from, BaseType to, int code) {
        if (code == Integer.MAX_VALUE) {
            throw new IllegalStateException("Automatic conversion disallowed: " + from.name() + " to " + to.name());
        }
        if (code == 0) {
            return;
        }
        if (code < 14 || code >= 21) {
            addOp(new Op() {

                @Override
                void appendTo(TheMethodMaker m) {
                    throw new UnsupportedOperationException("STUB: not implemented");
                }
            });
            return;
        }
        // Rebox without throwing NPE. Code is in the range 14..20.
        LocalVar fromVar;
        if (mLastOp instanceof PushVarOp op) {
            fromVar = op.mVar;
        } else {
            fromVar = new LocalVar(from);
            addOp(new StoreVarOp(fromVar));
            fromVar.push();
        }
        Lab nonNull = new Lab();
        addBranchOp(IFNONNULL, 1, nonNull);
        var toVar = new LocalVar(to);
        toVar.set(null);
        Lab cont = new Lab();
        goto_(cont);
        nonNull.here();
        addOp(new PushVarOp(fromVar));
        BaseType fromPrim = from.unbox();
        addConversionOp(from, fromPrim);
        addConversionOp(fromPrim, to);
        addOp(new StoreVarOp(toVar));
        cont.here();
        addOp(new PushVarOp(toVar));
    }

    /**
     * Adds a constant using the ConstantsRegistry.
     */
    private ConstantPool.C_Dynamic addExactConstant(BaseType type, Object value) {
        Set<BaseType.Method> bootstraps = BaseType.from(ConstantsRegistry.class).findMethods("find", new BaseType[] { BaseType.from(MethodHandles.Lookup.class), BaseType.from(String.class), BaseType.from(Class.class), INT }, 0, 1, null, null);
        if (bootstraps.size() != 1) {
            throw new AssertionError();
        }
        ConstantPool.C_Method ref = mConstants.addMethod(bootstraps.iterator().next());
        ConstantPool.C_MethodHandle bootHandle = mConstants.addMethodHandle(REF_invokeStatic, ref);
        // Class initialization only runs once, and so constants can be safely removed once
        // they are found. For this reason, the slots cannot be shared.
        boolean shared = !"<clinit>".equals(name());
        int slot = mClassMaker.addExactConstant(value, shared);
        if (!shared) {
            // Flip the bit to indicate that the constant can be removed once found. See the
            // clinit comment above.
            slot |= (1 << 31);
        }
        ConstantPool.Constant[] bootArgs = { addLoadableConstant(INT, slot) };
        int bi = mClassMaker.addBootstrapMethod(bootHandle, bootArgs);
        return mConstants.addDynamicConstant(bi, "_", type);
    }

    /**
     * @param type non-null
     */
    private void addExplicitConstantOp(ConstantPool.Constant constant, BaseType type) {
        addOp(new ExplicitConstantOp(constant, type));
    }

    /**
     * Intended for loading bootstrap constants, although it works in other cases too.
     *
     * @param type expected constant type; can pass null to derive from the arg itself
     */
    ConstantPool.Constant addLoadableConstant(BaseType type, Object value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private static IllegalArgumentException unsupportedConstant(Object value) {
        return new IllegalArgumentException("Unsupported constant type: " + (value == null ? "null" : value.getClass()));
    }

    /**
     * Add a store to local variable operation without checking for proper ownership.
     */
    private void addStoreOp(LocalVar var) {
        addOp(new StoreVarOp(var));
    }

    /**
     * Stores the top stack item into a new local variable.
     */
    private LocalVar storeToNewVar(BaseType type) {
        LocalVar var = new LocalVar(type);
        addStoreOp(var);
        return var;
    }

    /**
     * Add a math operation, supporting ints, longs, floats, and doubles.
     *
     * @param op IADD, ISUB, IMUL, IDIV, IREM, or INEG
     * @param value must be null for unary operation
     * @return new variable
     */
    private LocalVar addMathOp(String name, byte op, OwnedVar var, Object value) {
        final BaseType varType = var.type();
        final BaseType primType = varType.unbox();
        if (primType == null) {
            throw new IllegalStateException("Cannot '" + name + "' against a non-numeric type");
        }
        if (op != INEG && value == null) {
            throw new IllegalArgumentException("Cannot '" + name + "' against null");
        }
        byte castOp = 0;
        switch(primType.typeCode()) {
            case T_BYTE:
                castOp = I2B;
                break;
            case T_CHAR:
                castOp = I2C;
                break;
            case T_SHORT:
                castOp = I2S;
                break;
            case T_INT:
                break;
            case T_LONG:
                op += 1;
                break;
            case T_FLOAT:
                op += 2;
                break;
            case T_DOUBLE:
                op += 3;
                break;
            default:
                throw new IllegalStateException("Cannot '" + name + "' against a non-numeric type");
        }
        addPushOp(primType, var);
        int stackPop = 0;
        if (value != null) {
            addPushOp(primType, value);
            stackPop = 1;
        }
        addBytecodeOp(op, stackPop);
        if (castOp != 0) {
            addBytecodeOp(castOp, 0);
        }
        addConversionOp(primType, varType);
        return storeToNewVar(varType);
    }

    /**
     * Adds a logical operation, supporting ints and longs.
     *
     * @param op ISHL, ISHR, IUSHR, IAND, IOR, or IXOR
     * @return new variable
     */
    private LocalVar addLogicalOp(String name, byte op, OwnedVar var, Object value) {
        final BaseType varType = var.type();
        final BaseType primType = varType.unbox();
        if (primType == null) {
            throw new IllegalStateException("Cannot '" + name + "' against a non-numeric type");
        }
        if (value == null) {
            throw new IllegalArgumentException("Cannot '" + name + "' against null");
        }
        byte castOp = 0;
        int mask = 0;
        check: switch(primType.typeCode()) {
            case T_BYTE:
                castOp = I2B;
                if (op == IUSHR) {
                    mask = 0xff;
                }
                break;
            case T_CHAR:
                castOp = I2C;
                break;
            case T_SHORT:
                castOp = I2S;
                if (op == IUSHR) {
                    mask = 0xffff;
                }
                break;
            case T_INT:
                break;
            case T_LONG:
                op += 1;
                break;
            case T_FLOAT:
            case T_DOUBLE:
                throw new IllegalStateException("Cannot '" + name + "' against a non-integer type");
            case T_BOOLEAN:
                {
                    switch(op) {
                        case IAND:
                        case IOR:
                        case IXOR:
                            break check;
                    }
                    // fallthrough
                }
            default:
                throw new IllegalStateException("Cannot '" + name + "' against a non-numeric type");
        }
        addPushOp(primType, var);
        if (mask != 0) {
            addPushOp(INT, mask);
            addBytecodeOp(IAND, 1);
        }
        if ((op & 0xff) < IAND) {
            // Second argument to shift instruction is always an int. If it's long, casting it
            // to an int is fine, since only the lower 5 or 6 bits are effective.
            if (value instanceof Long v) {
                value = v.intValue();
                addOp(new BasicConstantOp(v.intValue(), INT));
            } else if (!(value instanceof OwnedVar v) || !v.cast(int.class).tryPushTo(this)) {
                addPushOp(INT, value);
            }
        } else {
            addPushOp(primType, value);
        }
        addBytecodeOp(op, 1);
        if (castOp != 0) {
            addBytecodeOp(castOp, 0);
        }
        addConversionOp(primType, varType);
        return storeToNewVar(varType);
    }

    /**
     * Add a comparison operation, supporting all primitive types.
     *
     * @param op LCMP, FCMPL, or FCMPG
     * @return new variable
     */
    private LocalVar addCompareOp(String name, byte op, OwnedVar var, Object value) {
        final BaseType varType = var.type();
        final BaseType primType = varType.unbox();
        if (primType == null) {
            throw new IllegalStateException("Cannot '" + name + "' against a non-primitive type");
        }
        if (value == null) {
            throw new IllegalArgumentException("Cannot '" + name + "' against null");
        }
        addPushOp(primType, var);
        addPushOp(primType, value);
        addOp: {
            useMethod: {
                switch(primType.typeCode()) {
                    case T_LONG:
                        op = LCMP;
                        break useMethod;
                    case T_FLOAT:
                        if (op != LCMP) {
                            break useMethod;
                        }
                        break;
                    case T_DOUBLE:
                        if (op != LCMP) {
                            op += 2;
                            break useMethod;
                        }
                        break;
                }
                BaseType boxed = primType.box();
                BaseType.Method method = boxed.findMethod("compare", new BaseType[] { primType, primType }, -1, 1, null, null);
                ConstantPool.C_Method ref = mConstants.addMethod(boxed, method);
                addOp(new InvokeOp(INVOKESTATIC, 2, ref));
                break addOp;
            }
            addOp(new CompareOp(op));
        }
        return storeToNewVar(BaseType.INT);
    }

    private void addBranchOp(byte op, int stackPop, Label label) {
        addOp(new BranchOp(op, stackPop, target(label)));
    }

    private Lab target(Label label) {
        if (label instanceof Lab lab) {
            if (lab.methodMaker() == this) {
                return lab;
            }
        }
        if (label == null) {
            throw new IllegalArgumentException("Label is null");
        }
        throw new IllegalStateException("Unknown label");
    }

    private static void sortSwitchCases(int[] cases, Label[] labels) {
        sortSwitchCases(cases, labels, 0, cases.length - 1);
    }

    private static void sortSwitchCases(int[] cases, Label[] labels, int low, int high) {
        if (low < high) {
            // move middle element to 0
            swapSwitchCases(cases, labels, low, (low + high) / 2);
            int last = low;
            for (int i = low + 1; i <= high; i++) {
                if (cases[i] < cases[low]) {
                    swapSwitchCases(cases, labels, ++last, i);
                }
            }
            swapSwitchCases(cases, labels, low, last);
            sortSwitchCases(cases, labels, low, last - 1);
            sortSwitchCases(cases, labels, last + 1, high);
        }
    }

    private static void swapSwitchCases(int[] cases, Label[] labels, int i, int j) {
        int tempInt = cases[i];
        cases[i] = cases[j];
        cases[j] = tempInt;
        Label tempLabel = labels[i];
        labels[i] = labels[j];
        labels[j] = tempLabel;
    }

    /**
     * @param defaultLabel required
     * @param cases must be sorted
     */
    private void addSwitchOp(Lab defaultLabel, int[] cases, Lab[] labels) {
        // Determine which kind of switch to use based on encoding size.
        long tSize = 12 + 4 * (((long) cases[cases.length - 1]) - cases[0] + 1);
        long lSize = 8 + 8L * cases.length;
        byte op = (tSize <= lSize) ? TABLESWITCH : LOOKUPSWITCH;
        addOp(new SwitchOp(op, defaultLabel, cases, labels));
    }

    private static boolean isHidden(Class clazz) {
        return clazz != null && clazz.isHidden();
    }

    /**
     * State tracked for flow analysis, which is used to build the StackMapTable.
     */
    final class Flow {

        // List of variables that have been visited and have a slot assigned.
        final List<LocalVar> mVarList;

        // Bits are set for variables known to be available at the current flow position.
        BitSet mVarUsage;

        // Is used to estimate the final code size.
        int mOpCount;

        private Op mRemoved;

        private int mDepth;

        private Overflow mOverflow;

        Flow(List<LocalVar> varList, BitSet varUsage) {
            mVarList = varList;
            mVarUsage = varUsage;
        }

        /**
         * Entry point for flow analysis.
         *
         * @param op always expected to be a Lab except for the very first op
         */
        void run(Op op) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        /**
         * @param op the op being removed; pass null if not the current operation
         * @param next the next op to keep
         */
        void removeOps(Op prev, Op op, Op next, int amt) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        /**
         * @param replacement a new op which isn't in the linked list
         */
        void replaceOp(Op prev, Op original, Op replacement) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        Op nextOpFor(Op op) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        Op lastOp() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        void addOps(Op op, Op last) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        int nextSlot() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    private static class Overflow {

        final Overflow mPrev;

        final Op mOp;

        final BitSet mVarUsage;

        Overflow(Overflow prev, Op op, BitSet varUsage) {
            mPrev = prev;
            mOp = op;
            mVarUsage = varUsage;
        }
    }

    abstract static class Op {

        Op mNext;

        int mState;

        abstract void appendTo(TheMethodMaker m);

        /**
         * @return -1 if undefined
         */
        int lineNum() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        /**
         * @param lineNum usually >= 0; can be -1 if undefined; other are values illegal
         */
        void lineNum(int lineNum) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        boolean isVisited() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        void markVisited() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        /**
         * Should be called before running another pass over the code.
         */
        void reset() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        /**
         * Recursively flows through unvisited operations and returns the next operation.
         * Subclasses should override this method if they have special flow patterns.
         */
        Op flow(Flow flow, Op prev) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        /**
         * Called if already visited. Return the next op if flow should continue.
         */
        Op revisit(Flow flow, Op prev) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        /**
         * Returns true if the operation doesn't pop anything off the stack and only pushes a
         * single slot to the stack.
         */
        boolean isSimplePush() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    class Lab extends Op implements Label {

        int mAddress = -1;

        private int mUsedCount;

        private int[] mTrackOffsets;

        private BranchOp[] mTrackBranches;

        private int mTrackCount;

        // Bits are set for variables known to be available at this label.
        private BitSet mVarUsage;

        Lab() {
        }

        @Override
        void reset() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public Label here() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public Label goto_() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public Label insert(Runnable body) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public MethodMaker methodMaker() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        boolean isPositioned() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        void appendTo(TheMethodMaker m) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        Op flow(Flow flow, Op prev) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        Op revisit(Flow flow, Op prev) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        /**
         * Must be called when label is used as a branch target, but never when used by an
         * exception handler.
         */
        void targeted() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        /**
         * Must be called when label is used by an exception handler.
         */
        void handler() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        /**
         * @return true if totally unused as a branch target or an exception handler.
         */
        boolean lessUsed() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        /**
         * By default, only returns true if label was reached by a branch.
         */
        boolean isTarget() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        /**
         * Must be called after a branch operation to this label has been appended. The used
         * method must have already been called when the operation was initially created.
         */
        void comesFrom(BranchOp branch, TheMethodMaker m) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        private void addTrackOffset(TheMethodMaker m, int offset) {
            if (mTrackCount == 0) {
                m.mUnpositionedLabels++;
            } else if (mTrackCount >= mTrackOffsets.length) {
                mTrackOffsets = Arrays.copyOf(mTrackOffsets, mTrackOffsets.length << 1);
            }
            mTrackOffsets[mTrackCount++] = offset;
        }

        void comesFromWide(TheMethodMaker m, int srcAddr) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        /**
         * Return the StackMapTable codes at this label.
         */
        int[] stackCodes(TheMethodMaker m) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Special label which decrements the tracked stack but doesn't actually emit a pop opcode.
     */
    class PopLab extends Lab {

        PopLab() {
        }

        @Override
        void appendTo(TheMethodMaker m) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Exception handler catch label.
     */
    class HandlerLab extends Lab {

        private final BaseType mCatchType;

        private final int mSmCatchCode;

        HandlerLab(BaseType catchType, int smCatchCode) {
            mCatchType = catchType;
            mSmCatchCode = smCatchCode;
        }

        @Override
        void appendTo(TheMethodMaker m) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        boolean isTarget() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        int[] stackCodes(TheMethodMaker m) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Simple bytecode operation.
     */
    static class BytecodeOp extends Op {

        int mCode;

        /**
         * @param stackPop amount of stack elements popped by this operation
         */
        BytecodeOp(byte op, int stackPop) {
            mCode = (stackPop << 8) | (op & 0xff);
        }

        @Override
        void appendTo(TheMethodMaker m) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        final byte op() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        final int stackPop() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        Op flow(Flow flow, Op prev) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    static class CompareOp extends BytecodeOp {

        CompareOp(byte op) {
            super(op, 2);
        }

        @Override
        void appendTo(TheMethodMaker m) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    static class ReturnOp extends BytecodeOp {

        ReturnOp(byte op, int stackPop) {
            super(op, stackPop);
        }

        @Override
        Op flow(Flow flow, Op prev) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    static final class BranchOp extends BytecodeOp {

        Lab mTarget;

        /**
         * @param stackPop amount of stack elements popped by this operation
         */
        BranchOp(byte op, int stackPop, Lab target) {
            super(op, stackPop);
            mTarget = target;
            target.targeted();
        }

        @Override
        void appendTo(TheMethodMaker m) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        Op flow(Flow flow, Op prev) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        void makeWide(TheMethodMaker m) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        /**
         * @param op an "if" opcode
         */
        private void flip(byte op) {
            mCode = (stackPop() << 8) | (flipIf(op) & 0xff);
        }
    }

    static final class SwitchOp extends BytecodeOp {

        Lab mDefault;

        final int[] mCases;

        final Lab[] mLabels;

        SwitchOp(byte op, Lab defaultLabel, int[] cases, Lab[] labels) {
            super(op, 1);
            mDefault = defaultLabel;
            mCases = cases;
            mLabels = labels;
        }

        @Override
        void appendTo(TheMethodMaker m) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        Op flow(Flow flow, Op prev) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        /**
         * Gather/modify all targets from this switch which branch outside a finally range.
         *
         * @param inside labels inside the finally range; can be null if empty
         * @param exits maps final targets to handler labels
         */
        void finallyExits(TheMethodMaker m, HashSet<Lab> inside, Map<Lab, Lab> exits) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    static final class FieldOp extends BytecodeOp {

        final ConstantPool.C_Field mFieldRef;

        FieldOp(byte op, int stackPop, ConstantPool.C_Field fieldRef) {
            super(op, stackPop);
            mFieldRef = fieldRef;
        }

        @Override
        void appendTo(TheMethodMaker m) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        boolean isSimplePush() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    static final class InvokeOp extends BytecodeOp {

        final ConstantPool.C_Method mMethodRef;

        InvokeOp(byte op, int stackPop, ConstantPool.C_Method methodRef) {
            super(op, stackPop);
            mMethodRef = methodRef;
        }

        @Override
        void appendTo(TheMethodMaker m) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
        // Note: Is never called because method invocation always stores to a local variable.
        /*
        @Override
        boolean isSimplePush() {
            return stackPop() == 0 && mMethodRef.mMethod.returnType().slotWidth() == 1;
        }
        */
    }

    static final class InvokeInterfaceOp extends BytecodeOp {

        final ConstantPool.C_Method mMethodRef;

        final int mNargs;

        InvokeInterfaceOp(int stackPop, ConstantPool.C_Method methodRef, int nargs) {
            super(INVOKEINTERFACE, stackPop);
            mMethodRef = methodRef;
            mNargs = nargs;
        }

        @Override
        void appendTo(TheMethodMaker m) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    static final class InvokeDynamicOp extends BytecodeOp {

        final ConstantPool.C_Dynamic mDynamic;

        final BaseType mReturnType;

        InvokeDynamicOp(int stackPop, ConstantPool.C_Dynamic dynamic, BaseType returnType) {
            super(INVOKEDYNAMIC, stackPop);
            mDynamic = dynamic;
            mReturnType = returnType;
        }

        @Override
        void appendTo(TheMethodMaker m) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
        // Note: Is never called because method invocation always stores to a local variable.
        /*
        @Override
        boolean isSimplePush() {
            return stackPop() == 0 && mReturnType.slotWidth() == 1;
        }
        */
    }

    /**
     * Push a constant to the stack and optionally perform a conversion.
     */
    abstract static class ConstantOp extends Op {

        final BaseType mType;

        /**
         * @param type non-null
         */
        ConstantOp(BaseType type) {
            mType = type;
        }

        @Override
        Op flow(Flow flow, Op prev) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        boolean isSimplePush() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    static final class BasicConstantOp extends ConstantOp {

        final Object mValue;

        /**
         * @param type non-null
         */
        BasicConstantOp(Object value, BaseType type) {
            super(type);
            mValue = value;
        }

        @Override
        void appendTo(TheMethodMaker m) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    static final class ExplicitConstantOp extends ConstantOp {

        final ConstantPool.Constant mConstant;

        /**
         * @param type non-null
         */
        ExplicitConstantOp(ConstantPool.Constant constant, BaseType type) {
            super(type);
            mConstant = constant;
        }

        @Override
        void appendTo(TheMethodMaker m) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Accesses a local variable.
     */
    abstract static class LocalVarOp extends Op {

        final LocalVar mVar;

        LocalVarOp(LocalVar var) {
            mVar = var;
        }

        @Override
        Op flow(Flow flow, Op prev) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Push a local variable to the stack.
     */
    static final class PushVarOp extends LocalVarOp {

        PushVarOp(LocalVar var) {
            super(var);
            var.mPushCount++;
        }

        @Override
        void appendTo(TheMethodMaker m) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        Op flow(Flow flow, Op prev) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        boolean isSimplePush() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Stores to a local variable from the stack.
     */
    static final class StoreVarOp extends LocalVarOp {

        StoreVarOp(LocalVar var) {
            super(var);
        }

        @Override
        void appendTo(TheMethodMaker m) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        Op flow(Flow flow, Op prev) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        boolean unusedVar() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Increments an integer variable.
     */
    static final class IncOp extends LocalVarOp {

        final int mAmount;

        IncOp(LocalVar var, int amount) {
            super(var);
            mAmount = amount;
            var.mPushCount++;
        }

        @Override
        void appendTo(TheMethodMaker m) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    abstract class OwnedVar implements Variable, Typed {

        @Override
        public ClassMaker makerType() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public Variable clear() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        boolean tryPushTo(TheMethodMaker mm) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        abstract void push();

        void push(BaseType type) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        void pushObject() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        abstract void adjustPushCount(int amt);

        @Override
        public Variable setExact(Object value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        /**
         * @throws IllegalArgumentException if the constant isn't defined in the same ClassMaker
         */
        Variable setConstant(ConstantVar cv) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        abstract void addStoreConstantOp(ExplicitConstantOp op);

        @Override
        public LocalVar get() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void ifTrue(Label label) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void ifFalse(Label label) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void ifEq(Object value, Label label) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void ifNe(Object value, Label label) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        private void nullCompareCheck() {
            if (type().isPrimitive()) {
                throw new IllegalStateException("Cannot compare a primitive type to null");
            }
        }

        @Override
        public void ifLt(Object value, Label label) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void ifGe(Object value, Label label) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void ifGt(Object value, Label label) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void ifLe(Object value, Label label) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        /**
         * @param eq true if performing an equality check
         * @param op normal op to use for ints
         * @param zeroOp op to use when comparing against a constant zero int
         */
        private void ifRelational(Object value, Label label, boolean eq, byte op, byte zeroOp) {
            requireNonNull(value);
            BaseType typeCmp;
            if (value instanceof LocalVar var) {
                typeCmp = comparisonType(var.mType, eq);
                push(typeCmp);
                addPushOp(typeCmp, value);
            } else {
                BaseType knownValueType = null;
                if (value instanceof Number num) {
                    BaseType valueType = BaseType.from(value.getClass());
                    if (num.longValue() == 0 && num.doubleValue() == 0 && (valueType.unboxTypeCode() != T_OBJECT)) {
                        BaseType unbox = type().unbox();
                        if (unbox != null) {
                            int code = unbox.typeCode();
                            if (T_BYTE <= code && code <= T_INT) {
                                // Simple zero comparison. Be lenient with the type. Zero is zero.
                                push(unbox);
                                addBranchOp(zeroOp, 1, label);
                                return;
                            }
                        }
                    }
                    knownValueType = valueType.unbox();
                } else if (value instanceof Boolean) {
                    BaseType unbox = type().unbox();
                    bool: if (unbox == BOOLEAN) {
                        // Simple boolean comparison.
                        if ((boolean) value) {
                            if (!eq) {
                                // Cannot flip and compare to zero, so break and compare to 1.
                                break bool;
                            }
                            zeroOp = flipIf(zeroOp);
                        }
                        push(unbox);
                        addBranchOp(zeroOp, 1, label);
                        return;
                    }
                    knownValueType = BOOLEAN;
                } else if (value instanceof Character) {
                    knownValueType = CHAR;
                }
                if (knownValueType != null) {
                    // The value is a known constant type, which might need to be converted to
                    // a common comparison type.
                    typeCmp = comparisonType(knownValueType, eq);
                    push(typeCmp);
                    addPushOp(typeCmp, value);
                } else {
                    // Need to push the value first to get the type, then swap around.
                    Op savepoint = mLastOp;
                    BaseType valueType = addPushOp(null, value);
                    typeCmp = comparisonType(valueType, eq);
                    Op end = mLastOp;
                    Op rest = rollback(savepoint);
                    push(typeCmp);
                    mLastOp.mNext = rest;
                    mLastOp = end;
                    addConversionOp(valueType, typeCmp);
                }
            }
            byte cmpOp;
            switch(typeCmp.stackMapCode()) {
                case SM_OBJECT:
                    addBranchOp((byte) (op + (IF_ACMPEQ - IF_ICMPEQ)), 2, label);
                    return;
                case SM_INT:
                    addBranchOp(op, 2, label);
                    return;
                case SM_FLOAT:
                    cmpOp = (zeroOp == IFLE || zeroOp == IFLT) ? FCMPG : FCMPL;
                    break;
                case SM_DOUBLE:
                    cmpOp = (zeroOp == IFLE || zeroOp == IFLT) ? DCMPG : DCMPL;
                    break;
                case SM_LONG:
                    cmpOp = LCMP;
                    break;
                default:
                    throw new AssertionError();
            }
            addOp(new CompareOp(cmpOp));
            addBranchOp(zeroOp, 1, label);
        }

        /**
         * @return type to use for comparison
         * @param eq true if performing an equality check
         */
        private BaseType comparisonType(BaseType other, boolean eq) {
            check: {
                BaseType thisCmp = type();
                BaseType otherCmp = other;
                if (eq && thisCmp.isObject() && otherCmp.isObject()) {
                    // Just do a plain object equality comparison.
                } else {
                    // Attempt a primitive comparison.
                    thisCmp = thisCmp.unbox();
                    otherCmp = otherCmp.unbox();
                    if (thisCmp == null || otherCmp == null) {
                        // Incomparable.
                        break check;
                    }
                }
                int cost1 = other.canConvertTo(thisCmp);
                int cost2;
                if (cost1 == 0 || cost1 < (cost2 = type().canConvertTo(otherCmp))) {
                    return thisCmp;
                } else if (cost2 != Integer.MAX_VALUE) {
                    return otherCmp;
                }
            }
            throw new IllegalStateException("Incomparable types: " + type().name() + " with " + other.name());
        }

        @Override
        public void switch_(Label defaultLabel, int[] cases, Label... labels) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        // Note: When defining new kinds of switch methods, be sure to define overrides in the
        // BaseFieldVar class, to ensure that the switch is acting upon a stable local variable
        // instead of a field. This prevents problems caused by the field value changing while
        // the switch implementation examines it multiple times.
        @Override
        public void switch_(Label defaultLabel, String[] cases, Label... labels) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void switch_(Label defaultLabel, Enum<?>[] cases, Label... labels) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void switch_(Label defaultLabel, Object[] cases, Label... labels) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public LocalVar add(Object value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public LocalVar sub(Object value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public LocalVar mul(Object value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public LocalVar div(Object value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public LocalVar rem(Object value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public LocalVar eq(Object value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public LocalVar ne(Object value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public LocalVar lt(Object value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public LocalVar ge(Object value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public LocalVar gt(Object value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public LocalVar le(Object value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        /**
         * @param eq true if performing an equality check
         * @param op normal op to use for ints
         * @param zeroOp op to use when comparing against a constant zero int
         */
        private LocalVar relational(Object val, boolean eq, byte op, byte zeroOp) {
            if (val == null) {
                nullCompareCheck();
                if (!eq) {
                    requireNonNull(val);
                }
            }
            final Object value = val;
            final LocalVar result = new LocalVar(BOOLEAN);
            // Indicate that the arguments will be used at some point, preventing premature
            // elimination of local variables.
            adjustPushCount(1);
            TheMethodMaker.adjustPushCount(value, 1);
            // Add a temporary operation which gets replaced during flow analysis.
            addOp(new Op() {

                @Override
                void appendTo(TheMethodMaker m) {
                    throw new UnsupportedOperationException("STUB: not implemented");
                }

                @Override
                Op flow(Flow flow, Op prev) {
                    throw new UnsupportedOperationException("STUB: not implemented");
                }

                private Op replace(Flow flow, Op prev) {
                    // Replace this operation with real ones.
                    // Fix the push counts. They'll get adjusted again by the new operations.
                    // This correction isn't strictly necessary, but it might help with future
                    // optimizations which reduce variable usage.
                    adjustPushCount(-1);
                    TheMethodMaker.adjustPushCount(value, -1);
                    final Op next = mNext;
                    final Op last = flow.lastOp();
                    /*
                      The straightforward implementation stores the comparison result into a
                      boolean variable, but this can result in more "if" branch operations than
                      is necessary. Try to use a direct "if" branch, discarding the boolean
                      result variable.

                      The pattern to match starts with:

                      - The boolean result is pushed only once.
                      - The next operation is the one push of the result variable.

                      In the middle, any number of unnecessary store/push operation pairs can
                      be encountered which simply propagate the result to another variable.
                      Each of these must match this pattern:

                      - Store into a variable which is pushed only once.
                      - The next operation is the one push of the previous store.

                      Finally, the last operation to match must be an appropriate branch
                      against the boolean result.

                      If the pattern doesn't fully match, but unnecessary store/push operations
                      were encountered, they'll be eliminated later by the StoreVarOp.flow
                      method.
                     */
                    direct: if (OPTIMIZE && result.mPushCount == 1 && next instanceof PushVarOp push && push.mVar == result) {
                        BranchOp branch;
                        byte branchOp;
                        Op n = push.mNext;
                        ArrayList<LocalVar> unusedVars = null;
                        while (true) {
                            if (n instanceof BranchOp) {
                                branch = (BranchOp) n;
                                branchOp = branch.op();
                                // An "if" branch operation against a boolean can only ever be
                                // IFEQ or IFNE, but check anyhow just be safe.
                                if (branchOp == IFEQ || branchOp == IFNE) {
                                    // Pattern match complete. Do a direct branch.
                                    break;
                                }
                                // Pattern doesn't match.
                                break direct;
                            } else if (n instanceof StoreVarOp store) {
                                LocalVar v = store.mVar;
                                n = store.mNext;
                                if (v.mPushCount == 1 && n instanceof PushVarOp p && p.mVar == v) {
                                    // Removing a store/pair.
                                    if (unusedVars == null) {
                                        unusedVars = new ArrayList<>(2);
                                    }
                                    unusedVars.add(v);
                                    n = p.mNext;
                                } else {
                                    // Pattern doesn't match.
                                    break direct;
                                }
                            } else {
                                // Pattern doesn't match.
                                break direct;
                            }
                        }
                        // At a minimum, three operations will be removed: this temporary
                        // operation, the first push, and the final branch against the boolean
                        // result. Additional operations are removed if unnecessary store/push
                        // pairs were encountered.
                        int toRemove = 3;
                        if (unusedVars != null) {
                            toRemove += unusedVars.size() * 2;
                            for (LocalVar v : unusedVars) {
                                // This step isn't critical, because without an associated
                                // operation, a variable slot won't be assigned anyhow.
                                v.mPushCount = 0;
                            }
                        }
                        // Remove this temporary operation, the branch, and all operations in
                        // between. Null is passed as the next op, and so all of the remaining
                        // operations are effectively removed at this point. They'll be added
                        // back when addOps is called below.
                        flow.removeOps(prev, this, null, toRemove);
                        branch.mTarget.lessUsed();
                        // Insert new operations which perform a direct "if" branch.
                        if (value == null) {
                            byte effectiveOp = (byte) (zeroOp + (IFNULL - IFEQ));
                            if (branchOp == IFEQ) {
                                effectiveOp = flipIf(effectiveOp);
                            }
                            push();
                            addBranchOp(effectiveOp, 1, branch.mTarget);
                        } else {
                            byte effectiveOp = op;
                            byte effectiveZeroOp = zeroOp;
                            if (branchOp == IFEQ) {
                                effectiveOp = flipIf(effectiveOp);
                                effectiveZeroOp = flipIf(effectiveZeroOp);
                            }
                            ifRelational(value, branch.mTarget, eq, effectiveOp, effectiveZeroOp);
                        }
                        // Add back the operations that were removed earlier.
                        flow.addOps(branch.mNext, last);
                        return flow.nextOpFor(prev);
                    }
                    // Remove this temporary operation, and then insert new operations that
                    // store to a boolean variable. Null is passed as the next op, and so all
                    // of the remaining operations are effectively removed at this point.
                    // They'll be added back when addOps is called below.
                    flow.removeOps(prev, this, null, 1);
                    PopLab match = new PopLab();
                    if (value == null) {
                        push();
                        addBranchOp((byte) (zeroOp + (IFNULL - IFEQ)), 1, match);
                    } else {
                        ifRelational(value, match, eq, op, zeroOp);
                    }
                    addOp(new BasicConstantOp(false, BOOLEAN));
                    Label cont = label();
                    goto_(cont);
                    // Uses a PopLab because the above goto is unconditional, and the
                    // logic which tracks the stack during code generation is dumb.
                    match.here();
                    addOp(new BasicConstantOp(true, BOOLEAN));
                    cont.here();
                    addStoreOp(result);
                    // Add back the operations that were removed earlier.
                    flow.addOps(next, last);
                    return flow.nextOpFor(prev);
                }
            });
            return result;
        }

        @Override
        public LocalVar instanceOf(Object clazz) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public LocalVar cast(Object clazz) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public LocalVar not() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public LocalVar and(Object value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public LocalVar or(Object value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public LocalVar xor(Object value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public LocalVar shl(Object value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public LocalVar shr(Object value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public LocalVar ushr(Object value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public LocalVar neg() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public LocalVar com() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public Variable cmp(Object value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public Variable cmpl(Object value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public Variable cmpg(Object value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public LocalVar box() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public LocalVar unbox() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public Class<?> boxedType() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public Class<?> unboxedType() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public LocalVar alength() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public LocalVar aget(Object index) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void aset(Object index, Object value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        private BaseType arrayCheck() throws IllegalStateException {
            BaseType type = type();
            if (!type.isArray()) {
                throw new IllegalStateException("Not an array type");
            }
            return type;
        }

        private byte aloadOp() {
            return switch(arrayCheck().elementType().typeCode()) {
                case T_BOOLEAN, T_BYTE ->
                    BALOAD;
                case T_CHAR ->
                    CALOAD;
                case T_SHORT ->
                    SALOAD;
                case T_INT ->
                    IALOAD;
                case T_FLOAT ->
                    FALOAD;
                case T_LONG ->
                    LALOAD;
                case T_DOUBLE ->
                    DALOAD;
                default ->
                    AALOAD;
            };
        }

        @Override
        public LocalVar invoke(String name, Object... values) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public LocalVar invoke(String name) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public LocalVar invoke(Object retType, String name, Object[] types, Object... values) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public ConstantVar methodHandle(Object retType, String name, Object... types) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        ConstantVar methodHandle(BaseType returnType, String name, BaseType... paramTypes) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        private BaseType newReturnType(BaseType returnType) {
            BaseType type = type();
            return (returnType == null || returnType == type) ? type : null;
        }

        /**
         * Called to supply the object type for method invocation.
         */
        BaseType invocationType() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        /**
         * Called to supply the inherit option for method invocation. See doInvoke.
         */
        int inherit() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public Bootstrap indy(String name, Object... args) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public Bootstrap condy(String name, Object... args) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        private Bootstrap bootstrap(boolean condy, String name, Object... args) {
            var types = new BaseType[3 + args.length];
            types[0] = BaseType.from(MethodHandles.Lookup.class);
            types[1] = BaseType.from(String.class);
            types[2] = BaseType.from(condy ? Class.class : MethodType.class);
            for (int i = 0; i < args.length; i++) {
                Object arg = args[i];
                BaseType type;
                if (arg == null) {
                    type = Null.THE;
                } else if (arg instanceof Typed typed) {
                    type = typed.type();
                } else if (arg instanceof MethodHandleInfo) {
                    // Conversion to MethodHandle is automatic.
                    type = BaseType.from(MethodHandle.class);
                } else {
                    type = ConstableSupport.toConstantDescType(TheMethodMaker.this, arg);
                    if (type == null) {
                        type = mClassMaker.typeFrom(arg.getClass());
                    }
                }
                types[3 + i] = type;
            }
            BaseType thisType = type();
            BaseType.Method bootstrap = thisType.findMethod(name, types, 0, 1, null, null);
            ConstantPool.C_Method ref = mConstants.addMethod(thisType, bootstrap);
            ConstantPool.C_MethodHandle bootHandle = mConstants.addMethodHandle(REF_invokeStatic, ref);
            BaseType[] bootTypes = bootstrap.paramTypes();
            var bootArgs = new ConstantPool.Constant[args.length];
            if (!bootstrap.isVarargs()) {
                for (int i = 0; i < args.length; i++) {
                    // +3 to skip these: Lookup caller, String name, and MethodType type
                    bootArgs[i] = addLoadableConstant(bootTypes[i + 3], args[i]);
                }
            } else {
                // Up to +3 to skip these: Lookup caller, String name, and MethodType type
                final int skip = Math.min(3, bootTypes.length - 1);
                int i = skip;
                for (; i < bootTypes.length - 1; i++) {
                    bootArgs[i - skip] = addLoadableConstant(bootTypes[i], args[i - skip]);
                }
                // Remaining args are passed as varargs.
                BaseType varargType = bootTypes[i].elementType();
                i -= skip;
                for (; i < args.length; i++) {
                    bootArgs[i] = addLoadableConstant(varargType, args[i]);
                }
            }
            int bi = mClassMaker.addBootstrapMethod(bootHandle, bootArgs);
            return new BootstrapImpl(bi, condy);
        }

        @Override
        public void throw_() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void monitorEnter() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void monitorExit() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        private void monitor(byte op) {
            if (!type().isObject()) {
                throw new IllegalStateException("Not an object type");
            }
            push();
            addBytecodeOp(op, 1);
        }

        @Override
        public void synchronized_(Runnable body) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public TheMethodMaker methodMaker() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    class LocalVar extends OwnedVar implements Variable, Comparable<LocalVar> {

        final BaseType mType;

        int mSlot = -1;

        // Updated as Op list is built.
        int mPushCount;

        private String mName, mSignature;

        LocalVar(BaseType type) {
            requireNonNull(type);
            mType = type;
        }

        @Override
        public int compareTo(LocalVar other) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        int slotWidth() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        /**
         * Needed for StackMapTable.
         *
         * @return SM code at byte 0; additional bytes are filled in for object types
         */
        int smCode() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public BaseType type() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        void push() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        void adjustPushCount(int amt) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public String name() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public LocalVar name(String name) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public Variable signature(Object... components) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public LocalVar set(Object value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        void addStoreConstantOp(ExplicitConstantOp op) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void inc(Object value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void dec(Object value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public BaseFieldVar field(String name) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Method parameter variable.
     */
    class ParamVar extends LocalVar implements Parameter {

        private final int mIndex;

        ParamVar(BaseType type, int index) {
            super(type);
            mIndex = index;
        }

        /**
         * Needed for StackMapTable. Returns the SM code at the start of the method.
         */
        int smCodeInit() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        int paramIndex() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public ParamVar name(String name) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public ParamVar signature(Object... components) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public Parameter final_() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public Parameter synthetic() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public Parameter mandated() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        private Parameter addFlag(int flag) {
            if (this != mThisVar) {
                mparams().addFlag(paramIndex(), flag);
            }
            return this;
        }

        private Attribute.MethodParameters mparams() {
            Attribute.MethodParameters mparams = mMethodParameters;
            if (mparams == null) {
                int numParams = mParams.length;
                if (mThisVar != null) {
                    numParams--;
                }
                mparams = new Attribute.MethodParameters(mConstants, numParams);
                mMethodParameters = mparams;
                addAttribute(mparams);
            }
            return mparams;
        }

        @Override
        public AnnotationMaker addAnnotation(Object annotationType, boolean visible) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Unmodifiable variable which refers to a constant.
     */
    class ConstantVar extends LocalVar {

        final ConstantPool.Constant mConstant;

        ConstantVar(BaseType type, ConstantPool.Constant constant) {
            super(type);
            mConstant = constant;
        }

        @Override
        public LocalVar set(Object value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public Variable setExact(Object value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void inc(Object value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void dec(Object value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        /**
         * @throws IllegalArgumentException if the constant isn't defined in the same ClassMaker
         */
        ConstantPool.Constant obtain(TheMethodMaker mm) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        boolean tryPushTo(TheMethodMaker mm) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        void push() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        void pushTo(TheMethodMaker mm) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Special variable which refers to the enclosing class.
     */
    final class ClassVar extends ConstantVar {

        ClassVar(BaseType type) {
            super(type, mClassMaker.mThisClass);
        }

        @Override
        public LocalVar name(String name) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Stack variable which represents an uninitialized new object.
     *
     * Note: This specialization is not currently used by anything. The smCode method is never
     * called because a label cannot be inserted between the allocation of an object and a call
     * to the constructor. In a Java program, such a pattern can be created by the ternary
     * operator or a switch expression. When using MethodMaker, these types of expressions must
     * store to a local variable first. They cannot leave results on the stack.
     */
    final class NewVar extends LocalVar {

        private final int mNewOffset;

        NewVar(BaseType type, int newOffset) {
            super(type);
            mNewOffset = newOffset;
        }

        @Override
        int smCode() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Special variable which represents "this" inside a constructor.
     */
    final class InitThisVar extends ParamVar {

        private int mSmCode;

        InitThisVar(BaseType type) {
            super(type, 0);
            mSmCode = SM_UNINIT_THIS;
        }

        @Override
        int smCode() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        int smCodeInit() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        void ready() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    class SuperVar extends OwnedVar {

        @Override
        public BaseType type() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        void push() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        void adjustPushCount(int amt) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public String name() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public LocalVar name(String name) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public Variable signature(Object... components) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public LocalVar set(Object value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        void addStoreConstantOp(ExplicitConstantOp op) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void inc(Object value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void dec(Object value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public FieldVar field(String name) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        BaseType invocationType() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        int inherit() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    final class IfaceSuperVar extends SuperVar {

        private final BaseType mSuperType;

        IfaceSuperVar(BaseType superType) {
            mSuperType = superType;
        }

        @Override
        public BaseType type() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        BaseType invocationType() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        int inherit() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    abstract class BaseFieldVar extends OwnedVar implements Field {

        @Override
        public void switch_(Label defaultLabel, String[] cases, Label... labels) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void switch_(Label defaultLabel, Enum<?>[] cases, Label... labels) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void switch_(Label defaultLabel, Object[] cases, Label... labels) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void inc(Object value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void dec(Object value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public Field field(String name) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void synchronized_(Runnable body) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public LocalVar getPlain() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void setPlain(Object value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public LocalVar getOpaque() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void setOpaque(Object value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public LocalVar getAcquire() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void setRelease(Object value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public LocalVar getVolatile() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void setVolatile(Object value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public Variable compareAndSet(Object expectedValue, Object newValue) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public Variable compareAndExchange(Object expectedValue, Object newValue) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public Variable compareAndExchangeAcquire(Object expectedValue, Object newValue) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public Variable compareAndExchangeRelease(Object expectedValue, Object newValue) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public Variable weakCompareAndSetPlain(Object expectedValue, Object newValue) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public Variable weakCompareAndSet(Object expectedValue, Object newValue) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public Variable weakCompareAndSetAcquire(Object expectedValue, Object newValue) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public Variable weakCompareAndSetRelease(Object expectedValue, Object newValue) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public Variable getAndSet(Object value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public Variable getAndSetAcquire(Object value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public Variable getAndSetRelease(Object value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public Variable getAndAdd(Object value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public Variable getAndAddAcquire(Object value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public Variable getAndAddRelease(Object value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public Variable getAndBitwiseOr(Object value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public Variable getAndBitwiseOrAcquire(Object value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public Variable getAndBitwiseOrRelease(Object value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public Variable getAndBitwiseAnd(Object value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public Variable getAndBitwiseAndAcquire(Object value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public Variable getAndBitwiseAndRelease(Object value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public Variable getAndBitwiseXor(Object value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public Variable getAndBitwiseXorAcquire(Object value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public Variable getAndBitwiseXorRelease(Object value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        abstract LocalVar vhGet(String name);

        abstract void vhSet(String name, Object value);

        abstract LocalVar vhCas(String name, BaseType retType, Object expectedValue, Object newValue);

        abstract LocalVar vhGas(String name, Object value);
    }

    /**
     * Normal static or instance field.
     */
    final class FieldVar extends BaseFieldVar {

        final LocalVar mInstance;

        final ConstantPool.C_Field mFieldRef;

        private ConstantPool.C_Dynamic mVarHandle;

        /**
         * @param instance must be null for static fields
         */
        private FieldVar(LocalVar instance, ConstantPool.C_Field fieldRef) {
            mInstance = instance;
            mFieldRef = fieldRef;
        }

        /**
         * Returns this FieldVar if the enclosing class is normal, else a HandleVar is returned
         * if the enclosing class is hidden.
         */
        BaseFieldVar access() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        private Class enclosingClass() {
            return mFieldRef.mField.enclosingType().classType();
        }

        private HandleVar toHandleVar() {
            BaseType[] coordinateTypes;
            Object[] coordinates;
            if (mInstance == null) {
                coordinateTypes = new BaseType[0];
                coordinates = NO_ARGS;
            } else {
                coordinateTypes = new BaseType[] { BaseType.from(Object.class) };
                coordinates = new Object[] { mInstance };
            }
            return new HandleVar(varHandle(), type(), coordinateTypes, coordinates);
        }

        @Override
        public BaseType type() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public String name() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public BaseFieldVar set(Object value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public ConstantVar varHandle() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public ConstantVar methodHandleSet() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public ConstantVar methodHandleGet() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        void push() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        void adjustPushCount(int amt) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        void addStoreConstantOp(ExplicitConstantOp op) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        private void addBeginStoreFieldOp() {
            if (mInstance != null) {
                addPushOp(null, mInstance);
            }
        }

        private void addFinishStoreFieldOp() {
            byte op;
            int stackPop;
            if (mInstance == null) {
                op = PUTSTATIC;
                stackPop = 1;
            } else {
                op = PUTFIELD;
                stackPop = 2;
            }
            addOp(new FieldOp(op, stackPop, mFieldRef));
        }

        @Override
        LocalVar vhGet(String name) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        void vhSet(String name, Object value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        LocalVar vhCas(String name, BaseType retType, Object expectedValue, Object newValue) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        LocalVar vhGas(String name, Object value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        private BaseType pushVarHandle() {
            BaseType vhType = BaseType.from(VarHandle.class);
            addExplicitConstantOp(vh(vhType), vhType);
            return vhType;
        }

        private ConstantPool.C_Dynamic vh(BaseType vhType) {
            if (mVarHandle == null) {
                BaseType classType = BaseType.from(Class.class);
                BaseType[] bootParams = { BaseType.from(MethodHandles.Lookup.class), BaseType.from(String.class), classType, classType, classType };
                String bootName = mInstance == null ? "staticFieldVarHandle" : "fieldVarHandle";
                ConstantPool.C_Method ref = mConstants.addMethod(BaseType.from(ConstantBootstraps.class).inventMethod(FLAG_STATIC, vhType, bootName, bootParams));
                ConstantPool.C_MethodHandle bootHandle = mConstants.addMethodHandle(REF_invokeStatic, ref);
                ConstantPool.Constant enclosingClassConstant;
                Class enclosingClass = enclosingClass();
                if (!isHidden(enclosingClass)) {
                    enclosingClassConstant = mFieldRef.mClass;
                } else {
                    enclosingClassConstant = addLoadableConstant(classType, enclosingClass);
                }
                ConstantPool.Constant[] bootArgs = { enclosingClassConstant, addLoadableConstant(null, mFieldRef.mField.type()) };
                mVarHandle = mConstants.addDynamicConstant(mClassMaker.addBootstrapMethod(bootHandle, bootArgs), mFieldRef.mNameAndType.mName, vhType);
            }
            return mVarHandle;
        }
    }

    /**
     * Pseudo field which accesses a VarHandle.
     */
    final class HandleVar extends BaseFieldVar {

        private final LocalVar mHandleVar;

        private final BaseType mType;

        private final BaseType[] mCoordinateTypes;

        private final Object[] mCoordinates;

        private Variable mHandleGet, mHandleSet;

        /**
         * @param handleVar must be of type VarHandle
         * @param type VarHandle.varType
         * @param coordinates variables and constants
         */
        HandleVar(LocalVar handleVar, BaseType type, BaseType[] coordinateTypes, Object[] coordinates) {
            mHandleVar = handleVar;
            mType = type;
            mCoordinateTypes = coordinateTypes;
            mCoordinates = coordinates;
        }

        @Override
        public BaseType type() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public String name() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public LocalVar get() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public HandleVar set(Object value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public Variable varHandle() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public Variable methodHandleGet() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public Variable methodHandleSet() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        void push() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        void adjustPushCount(int amt) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        void addStoreConstantOp(ExplicitConstantOp op) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        LocalVar vhGet(String name) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        void vhPush(String name) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        void vhSet(String name, Object value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        LocalVar vhCas(String name, BaseType retType, Object expectedValue, Object newValue) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        LocalVar vhGas(String name, Object value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    final class BootstrapImpl implements Bootstrap {

        final int mBootstrapIndex;

        final boolean mCondy;

        BootstrapImpl(int bi, boolean condy) {
            mBootstrapIndex = bi;
            mCondy = condy;
        }

        @Override
        public LocalVar invoke(Object retType, String name, Object[] types, Object... values) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }
}
