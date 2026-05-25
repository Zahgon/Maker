/*
 *  Copyright 2020 Cojen.org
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

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.nio.ByteOrder;
import java.io.IOException;
import java.io.OutputStream;
import java.util.Arrays;

/**
 * Simple buffer/stream for writing ClassFile output.
 *
 * @author Brian S O'Neill
 */
final class BytesOut {

    static final VarHandle cShortArrayHandle;

    static final VarHandle cIntArrayHandle;

    static final VarHandle cLongArrayHandle;

    static {
        try {
            cShortArrayHandle = MethodHandles.byteArrayViewVarHandle(short[].class, ByteOrder.BIG_ENDIAN);
            cIntArrayHandle = MethodHandles.byteArrayViewVarHandle(int[].class, ByteOrder.BIG_ENDIAN);
            cLongArrayHandle = MethodHandles.byteArrayViewVarHandle(long[].class, ByteOrder.BIG_ENDIAN);
        } catch (Throwable e) {
            throw new ExceptionInInitializerError();
        }
    }

    private final OutputStream mOut;

    private byte[] mBuffer;

    private int mSize;

    /**
     * Pass an OutputStream instance to behave like BufferedOutputStream, or pass null to act
     * like ByteArrayOutputStream.
     *
     * @param bufferSize at least 8 when given an OutputStream
     */
    BytesOut(OutputStream out, int bufferSize) {
        mOut = out;
        mBuffer = new byte[bufferSize];
    }

    public int size() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void writeByte(int v) throws IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void writeShort(int v) throws IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void writeInt(int v) throws IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void writeLong(long v) throws IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void writeFloat(float v) throws IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void writeDouble(double v) throws IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void write(byte[] b, int off, int len) throws IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void writeUTF(String str) throws IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * @return 0 if not too large, or else the number of bytes required
     */
    public static int checkUTF(String str) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private static int fullCheckUTF(String str) {
        final int length = str.length();
        int utflen = 0;
        for (int i = 0; i < length; i++) {
            int c = str.charAt(i);
            if (c < 0x80 && c != 0) {
                utflen++;
            } else if (c < 0x800) {
                utflen += 2;
            } else {
                utflen += 3;
            }
        }
        return utflen <= 65535 ? 0 : utflen;
    }

    public void write(BytesOut out) throws IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void flush() throws IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public byte[] toByteArray() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * @param amt must not be more than the minimum buffer size (8)
     */
    private void ensureCapacity(int amt) throws IOException {
        if (mSize + amt > mBuffer.length) {
            flushOrExpand(amt);
        }
    }

    /**
     * @param amt can be any amount
     */
    private void strictEnsureCapacity(int amt) throws IOException {
        if (mSize + amt > mBuffer.length) {
            flushAndExpand(amt);
        }
    }

    private void ensureCapacityNoFlush(int amt) {
        if (mSize + amt > mBuffer.length) {
            expand(amt);
        }
    }

    private void flushOrExpand(int amt) throws IOException {
        if (mOut != null) {
            mOut.write(mBuffer, 0, mSize);
            mSize = 0;
        } else {
            expand(amt);
        }
    }

    private void flushAndExpand(int amt) throws IOException {
        if (mOut != null) {
            mOut.write(mBuffer, 0, mSize);
            mSize = 0;
        }
        expand(amt);
    }

    private void expand(int amt) {
        mBuffer = Arrays.copyOf(mBuffer, Math.max(mSize + amt, mSize << 1));
    }
}
