/**
 *
 * Copyright (C) 2024 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20240119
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
package flb.seq;

import java.util.ArrayList;
import java.util.Collection;

/**
 * Object for generating an ordered sequence of items from a collection.
 *
 * This takes a {@link Collection} of items and converts its entries into a
 * list that is iterated into an infinite sequence of items.  Therefore,
 * changes to the original collection are not reflected in the sequence, but
 * changes to the instances in that collection are.
 *
 * The items are returned in the ordered sequence of collection entries.
 * When the last entry is returned, the sequence will wrap back to the first
 * entry in sequence.  Thus a perfectly deterministic random sequence can be
 * provided from a List that has been populated in a deterministic random
 * order.
 *
 * This implementation also provides for a "bounded" implementation so that
 * the Sequence can also be used as an Iterator.
 *
 * @param <T> Type of object held by the collection and returned by
 *      this sequence.
 *
 ***************************************************************************
 */
public class SeqCollectionOrd<T> implements SequenceBoundable<T>
{
    private final ArrayList<T> mSeqSource;
    private int mNext = 0;
    private int mLast;

    /**
     * Constructor for class SeqCollectionOrd
     *
     * @param content Collection of items that defines the sequence of
     *      results.
     *
     ***********************************************************************
     */
    public SeqCollectionOrd(Collection<? extends T> content)
    {
        mSeqSource = new ArrayList<T>(content);
        setBoundary();

    } /* SeqCollectionOrd */

    /*
     ***********************************************************************
     * Method(s) defined by parent(s).
     ***********************************************************************
     */
    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public T next()
    {
        if (mSeqSource.size() <= mNext)
        {
            mNext = 0;
        }
        T result = mSeqSource.get(mNext++);
        /*
        System.out.printf(
            "seqColOrd(%d) -> '%s', nxt=%d\n",
            mSeqSource.size(), result.toString(), mNext);
        //*/
        return result;

    } /* next */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public void setBoundary()
    {
        if (0 == mNext)
        {
            mLast = mSeqSource.size();
        }
        else
        {
            mLast = mNext - 1;
        }
    } /* setBoundary */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public boolean hasNext()
    {
        return (mLast != mNext);

    } /* hasNext */
}
