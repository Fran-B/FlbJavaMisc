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

import java.util.Comparator;
import java.util.function.BiFunction;

/**
 * Configurable Comparator for ByteHistoEntry instances.
 *
 * <p>
 *
 * There are various reasons for obtaining a histogram.  One reason would be
 * to determine which items occur most, or least, often.  That requires
 * sorting the collection of histogram entries according to "counts".
 * Another might be to determine how often one item occurs compared to
 * another threby needing an "item" ordering.  Then, the need for least
 * versus most determine the need for ascending versus decending order.
 *
 * </p><p>
 *
 * The "items" being bytes complicates things further since there are
 * reasons to order the bytes as signed versus unsigned values during the
 * sort comparison.
 *
 * </p><p>
 *
 * Instances of this class allow a comparator to be created that does all of
 * that, as well as defining how to order those with equal counts.  It also
 * provides for the comparison controls to be changed after instantiation
 * thus allowing for different sort schemes using the same instance.
 *
 * </p>
 ***************************************************************************
 */
public class ByteHistoEntryComparator implements Comparator<ByteHistoEntry>
{
    private final boolean mIsCountPrimary;
    private final boolean mIsSecondaryReversed;
    private final BiFunction<Byte, Byte, Integer> mByteCompare;

    /** Byte comparison flag = {@value} */
    public static final int CFG_BYTE_IS_SIGNED = 1;
    /** Byte comparison flag = {@value} */
    public static final int CFG_BYTE_IS_UNSIGNED = 0;
    /** Primary comparison flag = {@value} */
    public static final int CFG_COUNT_IS_PRIMARY = CFG_BYTE_IS_SIGNED << 1;
    /** primary comparison flag = {@value} */
    public static final int CFG_COUNT_IS_SECONDARY = 0;
    /** Secondary comparison flag = {@value} */
    public static final int CFG_SECONDARY_IS_NORMAL = 0;
    /** Secondary comparison flag = {@value} */
    public static final int CFG_SECONDARY_IS_REVERSED =
        CFG_COUNT_IS_PRIMARY << 1;

    /**
     * Default constructor for class ByteHistoEntryComparator uses all zero
     * configuration control values.
     *
     ***********************************************************************
     */
    public ByteHistoEntryComparator()
    {
        this(0);
    } /* ByteHistoEntryComparator */

    /**
     * Constructor for class ByteHistoEntryComparator uses a given
     * configuration control value.
     *
     * The configuration control value {@code configFlags} is the bitwise-or
     * (|) of the public static CFG_ values defined within this class.
     *
     * @param configFlags The bitwise-or of the public CFG_ values that
     *      properly configure the comparison as desired.
     *
     ***********************************************************************
     */
    public ByteHistoEntryComparator(int configFlags)
    {
        mIsCountPrimary = (0 != (configFlags & CFG_COUNT_IS_PRIMARY));
        mIsSecondaryReversed =
            (0 != (configFlags & CFG_SECONDARY_IS_REVERSED));
        mByteCompare =
            ((0 != (configFlags & CFG_BYTE_IS_SIGNED))
             ? (t,u)->t.compareTo(u)
             : (t,u)->Byte.compareUnsigned(t,u)
             );
    } /* ByteHistoEntryComparator */

    /** {@inheritDoc} */
    @Override
    public int compare(ByteHistoEntry left, ByteHistoEntry right)
    {
        int result = 0;
        int cmpCnt = Integer.compare(left.getCount(), right.getCount());
        int cmpByte = mByteCompare.apply(left.getByte(), right.getByte());

        if (mIsCountPrimary)
        {
            result = compResult(cmpCnt, cmpByte);
        }
        else // count is secondary
        {
            result = compResult(cmpByte, cmpCnt);
        }
        return result;
    } /* compare */

    private int compResult(int primary, int secondary)
    {
        int result = primary;

        if (0 == primary)
        {
            if (mIsSecondaryReversed)
            {
                result = -secondary;
            }
            else
            {
                result = secondary;
            }
        }
        return result;
    } /* compResult */

}
