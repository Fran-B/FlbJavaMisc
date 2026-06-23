/**
 *
 * Copyright (C) 2026 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20260403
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
 * Object for generating a ordered sequence of items from a collection of
 * collections.
 *
 * The {@link SeqCollectionOrd} class exists to provide a
 * 
 * {@link SequenceBoundable} for a collection of items.  That class can be
 * used to sequence through the collections in a collection.  However,
 * sequencing through the values in each of the returned collections requires
 * another layer of similar logic.  This class provides that additional layer
 * of logic.
 *
 * <p>
 *
 * This implementation creates a {@link SeqCollectionOrd} of
 * {@link SeqCollectionOrd} of objects to be returned.
 *
 * </p>
 * @param <T> Type of object returned by this sequence.
 ***************************************************************************
 */
public class SeqCollectionCollectionItem<T> implements SequenceBoundable<T>
{
    private final SeqCollectionOrd<SeqCollectionOrd<T>> mMainSeq;
    private SeqCollectionOrd<T> mSubSeq = null;

    /**
     * Constructor for class SeqCollectionCollectionItem
     *
     * @param content {@link Collection} or {@link Collection} of objects
     *      to be sequenced.
     *
     ***********************************************************************
     */
    public SeqCollectionCollectionItem(
        Collection<? extends Collection<? extends T>> content)
    {
        ArrayList<SeqCollectionOrd<T>> collectionList =
            new ArrayList<>(content.size());
        for (Collection<? extends T> thisCollection : content)
        {
            collectionList.add(new SeqCollectionOrd<T>(thisCollection));
        }
        mMainSeq = new SeqCollectionOrd<SeqCollectionOrd<T>>(collectionList);

    } /* SeqCollectionCollectionItem */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public boolean hasNext()
    {
        boolean result = true;
        if (null != mSubSeq)
        {
            if (!mMainSeq.hasNext())
            {
                result = mSubSeq.hasNext();
            }
        }
        return result;
    } /* hasNext */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public T next()
    {
        if ((null == mSubSeq) || (!mSubSeq.hasNext()))
        {
            mSubSeq = mMainSeq.next();
        }
        return mSubSeq.next();
    } /* next */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public void setBoundary()
    {
        if (null != mSubSeq)
        {
            mMainSeq.setBoundary();
            mSubSeq.setBoundary();
        }
    } /* setBoundary */
}
