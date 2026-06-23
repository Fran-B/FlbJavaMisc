/**
 *
 * Copyright (C) 2024 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20240120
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
 * Object for generating an LinearCongruentialGen ordered sequence of
 * values from a collection.
 *
 * This takes a Collection of items and and converts its entries into
 * a list that is iterated into an infinite sequence of items.
 * 
 * The items are returned in the ordered sequence "indexes" returned
 * by the LinearCongruentialGen (LCG) in use.  It is expected
 * that LCG will produce an infinite sequence of values that repeats
 * once all have been produced.  Otherwise, not all the collection
 * members will be included in the sequence.
 *
 * This implementation also provides for a "bounded" implementation so
 * that the Sequence can also be used as an Iterator.
 *
 * @param <T> Type of object held by the collection and returned by
 *      this sequence.
 *
 ***************************************************************************
 */
public class SeqCollectionLcg<T> implements SequenceBoundable<T>
{
    private final ArrayList<T> mSeqSource;
    private final LinearCongruentialGen mLcg;
    private int mLast;

    /**
     * Constructor for class SeqCollectionLcg
     *
     * This converts the collection entries into a list to be
     * "indexed" during the sequence.  Thus this will be immune to
     * changes to the original collection, but not changes to its
     * entries.
     * 
     * Likewise, the LCG will be cloned in order to create similar
     * independence.  Since the LCG will be used to produce
     * "collection indexes", its range may be modified to match the
     * size of the given collection.  When a range modification
     * occurs, the "next" value will be obtained in order to ensure
     * that a valid boundary-point can be obtained.
     *
     * @param content Collection of items that defines the sequence of
     *      results.
     *
     * @param lcg LinearCongruentialGen to use for ordering the
     *      returned items.
     *
     ***********************************************************************
     */
    public SeqCollectionLcg(
        Collection<? extends T> content, LinearCongruentialGen lcg)
    {
        mSeqSource = new ArrayList<T>(content);
        LinearCongruentialGen theLcg;
        final int collectionSize = mSeqSource.size();

        if (lcg.getRange() == collectionSize)
        {
            theLcg = lcg.clone();
        }
        else
        {
            theLcg = lcg.cloneNewRange(collectionSize);
            int unused = theLcg.next();  // ensure that seed is in range
        }
        theLcg.setOffset(0);
        mLcg = theLcg;

        setBoundary();

    } /* SeqCollectionLcg */

    /*
     ***********************************************************************
     * Method(s) defined by parent(s).
     ***********************************************************************
     */
    public T next()
    {
        Integer index = mLcg.next();

        T result = mSeqSource.get(index);
        return result;

    } /* next */

    public void setBoundary()
    {
        mLcg.setBoundary();

    } /* setBoundary */

    public boolean hasNext()
    {
        return mLcg.hasNext();

    } /* hasNext */
}
