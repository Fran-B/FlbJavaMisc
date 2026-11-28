/**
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
 ***************************************************************************
 */
package flb.util;

import java.util.Collection;
import java.util.Set;
import java.util.TreeMap;

/**
 * Object to contain a histogram of byte occurances.
 *
 *
 ***************************************************************************
 */
public class ByteHistogram
{
    private final TreeMap<Byte, ByteHistoEntry> mHistMap = new TreeMap<>();

    /**
     * Default constructor for class ByteHistogram
     *
     * Creates an empty histogram.
     *
     ***********************************************************************
     */
    public ByteHistogram()
    {
        // nothing needed here
    } /* ByteHistogram */

    /**
     * Constructor for class ByteHistogram from {@link Collection}
     *
     * Creates a histogram for the content of a given {@link Collection}.
     *
     * @param bytes {@link Collection} of Byte instances to be counted.
     *
     ***********************************************************************
     */
    public ByteHistogram(Collection<Byte> bytes)
    {
        updateCounts(bytes);
    } /* ByteHistogram */

    /**
     * Obtains the currently collected count for a given byte.
     *
     * @param b Byte whose count is desired.
     * @return The currently collected count for the given byte.
     *
     ***********************************************************************
     */
    public int getCount(byte b)
    {
        int result = 0;
        if (mHistMap.containsKey(b))
        {
            result = mHistMap.get(b).getCount();
        }
        return result;
    } /* getCount */

    /**
     * Obtains the set of bytes that have currently been counted.
     *
     * Any bytes not in the returned set have a zero count.
     *
     * @return Set of bytes that have been counted.
     *
     ***********************************************************************
     */
    public Set<Byte> getCountedBytes()
    {
        return mHistMap.keySet();
    } /* getCountedBytes */

    /**
     * Obtains the current collection of histogram entries.
     *
     * @return The current collection of histogram entries.
     *
     ***********************************************************************
     */
    public Collection<ByteHistoEntry> getEntries()
    {
        return mHistMap.values();
    } /* getEntries */

    /**
     * Gets the {@link ByteHistoEntry} for a given byte value.
     *
     * @param b byte value whose histogram entry is desired.
     *
     * @return The {@link ByteHistoEntry} for a given byte value; null
     *      when there is none.
     *
     ***********************************************************************
     */
    public ByteHistoEntry getEntry(byte b)
    {
        return mHistMap.get(b);
    } /* getEntry */

    /**
     * Updates the collected count for the given byte.
     *
     * @param b Byte whose count should be incremented.
     *
     ***********************************************************************
     */
    public void updateCount(byte b)
    {
        if (mHistMap.containsKey(b))
        {
            mHistMap.get(b).increment();
        }
        else
        {
            ByteHistoEntry newEntry = new ByteHistoEntry(b);
            newEntry.increment();
            mHistMap.put(b, newEntry);
        }
    } /* updateCount */

    /**
     * Updates the collected counts according to byte occurrances in
     * a given {@link Collection}.
     *
     * @param bytes {@link Collection} of Byte instances to be counted.
     *
     ***********************************************************************
     */
    public void updateCounts(Collection<Byte> bytes)
    {
        for (Byte b : bytes)
        {
            updateCount(b);
        }
    } /* updateCounts */
}
