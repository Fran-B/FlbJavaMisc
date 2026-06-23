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

/**
 * Container for the count of character occurrances within a hostogram.
 *
 * This contains the character being counted as well as the current count.
 *
 * @see CharHistogram
 * @see CharHistoEntryComparator
 *
 ***************************************************************************
 */
public class CharHistoEntry
{
    private final Character mChar;
    private int mCount = 0;

    /**
     * Default constructor for class CharHistoEntry
     *
     * Initializes the entry with the associated character and an initial
     * count of zero.
     *
     * @param ch Character whose occurances are being counted.
     *
     ***********************************************************************
     */
    public CharHistoEntry(char ch)
    {
        mChar = ch;
    } /* CharHistoEntry */

    /**
     * Gets the character whose occurances are being counted.
     *
     * @return The character whose occurance count is held by this instance.
     *
     ***********************************************************************
     */
    public Character getChar()
    {
        return mChar;
    } /* getChar */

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
     * @return String representation of this entry.
     *
     ***********************************************************************
     */
    public String toString()
    {
        StringBuilder result = new StringBuilder();
        result.append("(");
        result.append(mChar.toString());
        result.append(", ");
        result.append(Integer.toString(mCount));
        result.append(")");

        return result.toString();
    } /* toString */
    
}
