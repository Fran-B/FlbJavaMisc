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
import java.util.List;

/**
 * Interface for generating a sequence of items.
 *
 * <p>
 *
 * A sequence is basically an infinite Iterator.  The concept is the
 * same as an iterator except that there is no "end" to a sequence.
 *
 * </p><p>
 *
 * Since a sequence is generally expected to be infinite, it cannot be
 * used as an Iterator because it would have no means of implementing
 * the hasNext() method required by an Iterator.  However, sequences
 * that can define a hasNext() implementation of some sort, should
 * actually implement the {@link SequenceBoundable} interface, that
 * extends this Sequence interface, with the methods needed for the
 * Iterator implementation.
 *
 * </p>
 *
 * @param <T> Type of object that the Sequence returns.
 *
 ***************************************************************************
 */
public interface Sequence<T>
{
    /**
     * Obtains the next item in this sequence.
     *
     * @return The next item in this sequence.
     *
     ***********************************************************************
     */
    public T next();

    /**
     * Obtains the next item in this sequence.
     *
     * @param size Size of list to be returned.
     *
     * @return The next item in this sequence.
     *
     * @throws IllegalArgumentException If size is negative.
     *
     ***********************************************************************
     */
    public default List<T> getList(int size)
        throws IllegalArgumentException
    {
        ArrayList<T> result = new ArrayList<>(size);
        for (int i = 0; i < size; ++i)
        {
            result.add(this.next());
        }
        return result;
    } /* getList */
}
