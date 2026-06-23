/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20250221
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

/**
 * Configurable Comparator for CharHistoEntry instances.
 *
 * <p>
 *
 * There are various reasons for obtaining a histogram.  One reason
 * would be to determine which characters occur most often.  That
 * requires sorting the collection of histogram entries according to
 * "counts".  Instances of this class allow a comparator to be created
 * that does that, as well as defining how to order those with equal
 * counts.
 *
 * </p>
 ***************************************************************************
 */
public class CharHistoEntryComparator implements Comparator<CharHistoEntry>
{
    private boolean mIsCountPrimary;
    private boolean mIsSecondaryReversed;

    /**
     * Constructor for class CharHistoEntryComparator
     * <p>
     *
     * Generally, a "natural order" comparison would return the
     * natural order comparison of the "primary value" unless they are
     * equal in which case the "secondary value" comparison would be
     * returned.  If one wanted to sort entries in reverse, the {@link
     * #reversed} method could be used, but that would also reverse
     * the secondary comparison.  The reverse2nd argument exists to
     * provide the ability to "reverse" the secondary order comparison
     * when desired.
     *
     * </p><p>
     *
     * However, there may be a reason for ch
     *
     * </p>
     * @param compareCounts Set true to use the "count" value for primary
     *      comparison, false to use the character.
     *
     * @param reverse2nd Set true to reverse the natural order of the
     *      secondary comparison, false will keep the natural order.
     *
     *
     ***********************************************************************
     */
    public CharHistoEntryComparator(boolean compareCounts, boolean reverse2nd)
    {
        mIsCountPrimary = compareCounts;
        mIsSecondaryReversed = reverse2nd;
    } /* CharHistoEntryComparator */

    /** {@inheritDoc} */
    @Override
    public int compare(CharHistoEntry left, CharHistoEntry right)
    {
        int result = 0;
        int cmpCnt = Integer.compare(left.getCount(), right.getCount());
        int cmpCh = left.getChar().compareTo(right.getChar());

        if (mIsCountPrimary)
        {
            result = compResult(cmpCnt, cmpCh);
        }
        else // char is primary
        {
            result = compResult(cmpCh, cmpCnt);
        }
        /*
        System.out.println(
            "cCHE('" + left.toString() + ", " + right.toString()
            + ", cp=" + (mIsCountPrimary ? "T" : "F")
            + ", r2=" + (mIsSecondaryReversed ? "T" : "F")
            + ") -> ("
            + "cCnt=" + Integer.toString(cmpCnt)
            + ", cCh=" + Integer.toString(cmpCh)
            + ") = " + Integer.toString(result)
            );
        //*/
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
