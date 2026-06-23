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

import java.util.Collection;
import java.util.Set;
import java.util.TreeMap;

/**
 * Object to contain a histogram of character occurances.
 *
 *
 ***************************************************************************
 */
public class CharHistogram
{
    private final TreeMap<Character, CharHistoEntry> mHistMap =
        new TreeMap<>();

    /**
     * Default constructor for class CharHistogram
     *
     * Creates an empty histogram.
     *
     ***********************************************************************
     */
    public CharHistogram()
    {
        // nothing needed here
    } /* CharHistogram */

    /**
     * Constructor for class CharHistogram
     *
     * Creates a histogram for the content of a given string.
     *
     * @param src String whose characters are to be counted.
     *
     ***********************************************************************
     */
    public CharHistogram(String src)
    {
        updateCounts(src);
    } /* CharHistogram */

    /**
     * Updates the collected counts according to character occurrances in
     * a given string.
     *
     * @param src String whose characters are to be counted.
     *
     ***********************************************************************
     */
    public void updateCounts(String src)
    {
        for (char ch : src.toCharArray())
        {
            updateCounts(ch);
        }
    }

    /**
     * Updates the collected count for the given character.
     *
     * @param ch Character whose count should be incremented.
     *
     ***********************************************************************
     */
    public void updateCounts(char ch)
    {
        if (mHistMap.containsKey(ch))
        {
            mHistMap.get(ch).increment();
        }
        else
        {
            CharHistoEntry newEntry = new CharHistoEntry(ch);
            newEntry.increment();
            mHistMap.put(ch, newEntry);
        }
    }

    /**
     * Obtains the currently collected count for a given character.
     *
     * @param ch Character whose count is desired.
     * @return The currently collected count for th given character.
     *
     ***********************************************************************
     */
    public int getCount(char ch)
    {
        int result = 0;
        if (mHistMap.containsKey(ch))
        {
            result = mHistMap.get(ch).getCount();
        }
        return result;
    } /* getCount */

    /**
     * Obtains the set of characters that have currently been counted.
     *
     * Any characters not in the returned set have a zero count.
     *
     * @return Set of characters that have been counted.
     *
     ***********************************************************************
     */
    public Set<Character> getCountedChar()
    {
        return mHistMap.keySet();
    } /* getCountedChars */

    /**
     * Obtains the current collection of histogram entries.
     *
     * @return The current collection of histogram entries.
     *
     ***********************************************************************
     */
    public Collection<CharHistoEntry> getEntryList()
    {
        return mHistMap.values();
    } /* getEntryList */
}
