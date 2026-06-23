/**
 *
 * Copyright (C) 2026 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20260215
 *
 * Permission is hereby granted, free of charge, to any person obtaining a
 * copy of this software and associated documentation files (the "Software"),
 * to deal in the Software without restriction, including without limitation
 * the rights to use, copy, modify, merge, publish, distribute, sublicense,
 * and/or sell copies of the Software, and to permit persons to whom the
 * Software is furnished to do so, subject to the following conditions:
 * 
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 * 
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING
 * FROM, OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER
 * DEALINGS IN THE SOFTWARE.
 * 
 *
 ***************************************************************************
 */
package flb.tests.lzw;

import java.util.Objects;

import flb.util.DeltaNanoSecs;

/**
 * Container for compression data.
 *
 * @todo Add constructor from {@link flb.ConfigData} when it exists.
 * @todo Add method {@code public ConfigData toConfigData()}
 *
 ***************************************************************************
 */
public class CompressionData
{
    private final ImplementationType mTypeId;
    private final boolean mIsText;
    private final int mUncompressedByteCount;
    private int mSignificantBitsIn = 0;
    private int mMaxCodeBitCount = 0;
    private int mCompressedByteCount = 0;
    private int mResetCount = 0;
    private DeltaNanoSecs mElapsedNanos = null;

    /**
     * Constructor for class CompressionData
     *
     * @param typeId {@link ImplementationType} identifying the
     *      implementation this data is associated with.
     *
     * @param uncompressedByteCount Number of bytes input to the compression
     *      method.
     *
     * @param isText Set true to indicate content is text, false for binary.
     *
     * @throws NullPointerException When {@code typeId} is null.
     *
     * @throws IllegalArgumentException When {@code uncompressedByteCount}
     *      is not greated than zero.
     *
     ***********************************************************************
     */
    public CompressionData(
        ImplementationType typeId, int uncompressedByteCount, boolean isText)
        throws NullPointerException, IllegalArgumentException
    {
        mTypeId = Objects.requireNonNull(typeId, "'typeId' must not be null.");
        mUncompressedByteCount =
            requirePositiveCount(
                uncompressedByteCount, "uncompressedByteCount");
        mIsText = isText;
    } /* CompressionData */

    /**
     * Gets the number of bytes returned by the compression method.
     *
     * @return The number of bytes returned by the compression method.
     *
     ***********************************************************************
     */
    public int getCompressedByteCount()
    {
        return mCompressedByteCount;
    } /* getCompressedByteCount */

    /**
     * Gets the ratio of uncompressed/compressed byte counts.
     *
     * @return The ratio of uncompressed/compressed byte counts.
     *
     ***********************************************************************
     */
    public double getCompressionRatio()
    {
        return ((double)mUncompressedByteCount)
            / ((double)mCompressedByteCount);
    } /* getCompressionRatio */

    /**
     * Gets the combined number of elapsed nanoseconds for compression plus
     * decompression.
     *
     * @return The combined number of elapsed nanoseconds for compression
     *      plus decompression.
     *
     ***********************************************************************
     */
    public DeltaNanoSecs getElapsedNanos()
    {
        return mElapsedNanos;
    } /* getElapsedNanos */

    /**
     * Gets the maximum number of significant bits allowed in a compression
     * code.
     *
     * @return The maximum number of significant bits allowed in a
     *      compression code.
     *
     ***********************************************************************
     */
    public int getMaxCodeBitCount()
    {
        return mMaxCodeBitCount;
    } /* getMaxCodeBitCount */

    /**
     * Gets the number of dictionary resets that occurred during compression
     * and decompression.
     *
     * @return The number of dictionary resets that occurred during
     *      compression and decompression.
     *
     ***********************************************************************
     */
    public int getResetCount()
    {
        return mResetCount;
    } /* getResetCount */

    /**
     * Gets the number of significant bits in a compression input value.
     *
     * @return The number of significant bits in a compression input value.
     *
     ***********************************************************************
     */
    public int getSignificantBitsIn()
    {
        return mSignificantBitsIn;
    } /* getSignificantBitsIn */

    /**
     * Gets the compression type that generated this set of data.
     *
     * @return The compression type that generated this set of data.
     *
     ***********************************************************************
     */
    public ImplementationType getTypeId()
    {
        return mTypeId;
    } /* getTypeId */

    /**
     * Gets the number of uncompressed bytes input to the compression.
     *
     * @return The number of uncompressed bytes input to the compression.
     *
     ***********************************************************************
     */
    public int getUncompressedByteCount()
    {
        return mUncompressedByteCount;
    } /* getUncompressedByteCount */

    /**
     * Determines if the input bytes represented text.
     *
     * @return True if the input bytes represented text, false when not.
     *
     ***********************************************************************
     */
    public boolean isText()
    {
        return mIsText;
    } /* isText */

    /**
     * Checks that a given integer argument is not negative throwing an
     * exception when it is less than zero.
     *
     * The message in the exception will be of the form:<pre>{@code
     *     "'valId' must be not be negatve, not..."
     * }</pre>
     * Where the given {@code valId} is substituted where indicated and the
     * given value is appended.
     *
     * @param val Integer value to check.
     * @param valId String used to identify the value in the exception.
     *
     * @return The value checked.
     *
     * @throws IllegalArgumentException when {@code val} is negative.
     *
     ***********************************************************************
     */
    public static int requireNonNegativeCount(int val, String valId)
        throws IllegalArgumentException
    {
        if (0 > val)
        {
            throw new IllegalArgumentException(
                "'"
                + valId
                + "' must not be negative; got "
                + Integer.toString(val));
        }
        return val;
    } /* requireNonNegativeCount */

    /**
     * Checks that a given integer argument is greater than zero throwing an
     * exception when it is not.
     *
     * The message in the exception will be of the form:<pre>{@code
     *     "'valId' must be greater than zero, not..."
     * }</pre>
     * Where the given {@code valId} is substituted where indicated and the
     * given value is appended.
     *
     * @param val Integer value to check.
     * @param valId String used to identify the value in the exception.
     *
     * @return The value checked.
     *
     * @throws IllegalArgumentException when {@code val} is not greater than
     *      zero.
     *
     ***********************************************************************
     */
    public static int requirePositiveCount(int val, String valId)
        throws IllegalArgumentException
    {
        if (0 >= val)
        {
            throw new IllegalArgumentException(
                "'"
                + valId
                + "' must be greater than zero, not "
                + Integer.toString(val));
        }
        return val;
    } /* requirePositiveCount */

    /**
     * Sets the number of bytes returned by the compression method.
     *
     * @param val The new value for the number of bytes returned by the
     *      compression method.
     *
     * @throws IllegalArgumentException When {@code val} is not greater than
     *      zero.
     *
     ***********************************************************************
     */
    public void setCompressedByteCount(int val)
        throws IllegalArgumentException
    {
        mCompressedByteCount = requirePositiveCount(val, "val");
    } /* setCompressedByteCount */

    /**
     * Sets the combined number of elapsed nanoseconds for compression plus
     * decompression.
     *
     * @param val The new value for the combined number of elapsed
     *      nanoseconds for compression plus decompression.
     *
     * @throws NullPointerException When {@code}| is null.
     *
     ***********************************************************************
     */
    public void setElapsedNanos(DeltaNanoSecs val)
        throws NullPointerException
    {
        mElapsedNanos = Objects.requireNonNull(val, "'val' must not be null");
    } /* setElapsedNanos */

    /**
     * Sets the maximum number of significant bits allowed in a compression
     * code.
     *
     * @param val The new value for the maximum number of significant bits
     *      allowed in a compression code.
     *
     * @throws IllegalArgumentException When {@code val} is not greater than
     *      zero.
     *
     ***********************************************************************
     */
    public void setMaxCodeBitCount(int val)
        throws IllegalArgumentException
    {
        mMaxCodeBitCount = requirePositiveCount(val, "val");
    } /* setMaxCodeBitCount */

    /**
     * Sets the number of dictionary resets that occurred during compression
     * and decompression.
     *
     * @param val The new value for the number of dictionary resets that
     *      occurred during compression and decompression.
     *
     * @throws IllegalArgumentException When {@code val} is less than zero.
     *
     ***********************************************************************
     */
    public void setResetCount(int val)
        throws IllegalArgumentException
    {
        mResetCount = requireNonNegativeCount(val, "val");
    } /* setResetCount */

    /**
     * Sets the number of significant bits in a compression input value.
     *
     * @param val The new value for the number of significant bits in a
     *      compression input value.
     *
     * @throws IllegalArgumentException When {@code val} is not greater than
     *      zero.
     *
     ***********************************************************************
     */
    public void setSignificantBitsIn(int val)
        throws IllegalArgumentException
    {
        mSignificantBitsIn = requirePositiveCount(val, "val");
    } /* setSignificantBitsIn */
}
