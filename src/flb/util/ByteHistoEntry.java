/**
 *
 * Copyright (C) 2026 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20260413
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
package flb.util;

/**
 * Container for the count of byte occurrances within a hostogram.
 *
 * This contains the byte being counted as well as the current count.
 *
 * @see ByteHistogram
 * @see ByteHistoEntryComparator
 *
 ***************************************************************************
 */
public class ByteHistoEntry
{
    private final Byte mByte;
    private int mCount = 0;

    /**
     * Default constructor for class ByteHistoEntry
     *
     * Initializes the entry with the associated byte and an initial
     * count of zero.
     *
     * @param b Primative byte whose occurances are being counted.
     *
     ***********************************************************************
     */
    public ByteHistoEntry(byte b)
    {
        mByte = b;
    } /* ByteHistoEntry */

    /**
     * Gets the byte whose occurances are being counted.
     *
     * @return The byte whose occurance count is held by this instance.
     *
     ***********************************************************************
     */
    public Byte getByte()
    {
        return mByte;
    } /* getByte */

    /**
     * Gets the byte whose occurances are being counted in upper-case
     * hexadecmal string form with '0x' prefix.
     *
     * Since a byte only requires two hex digits, the returned string will
     * have a fixed length of four.
     *
     * @return String containing a hexadecimal representation of the byte
     *      whose occurance count is held by this instance.
     *
     ***********************************************************************
     */
    public String getByteHexString()
    {
        String byteStr =
            Integer.toHexString(Byte.toUnsignedInt(mByte)).toUpperCase();
        StringBuilder result = new StringBuilder();
        result.append("(0x");
        if (1 == byteStr.length())
        {
            result.append('0');
        }
        result.append(byteStr);
        return result.toString();
    } /* getByte */

    /**
     * Gets the current count.
     *
     * @return The current integer count.
     *
     ***********************************************************************
     */
    public int getCount()
    {
        return mCount;
    } /* getCount */

    /**
     * Adds one to the current count.
     *
     ***********************************************************************
     */
    public void increment()
    {
        ++mCount;
    } /* increment */

    /**
     * Provides a string representation of this entry.
     *
     * The form of the result is something like:
     * <pre>{@code    (hex, count)}</pre>
     * Where hex is the string returned by {@link #getByteHexString}.
     *
     * @return String representation of this entry.
     *
     ***********************************************************************
     */
    public String toString()
    {
        StringBuilder result = new StringBuilder();
        result.append("(");
        result.append(getByteHexString());
        result.append(", ");
        result.append(Integer.toString(mCount));
        result.append(")");

        return result.toString();
    } /* toString */
}
