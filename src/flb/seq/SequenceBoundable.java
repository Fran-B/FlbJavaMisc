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

import java.util.Iterator;

/**
 * Interface for generating a boundable sequence of items.
 *
 * <p>
 *
 * A Sequence is expected to be infinite in that its next() method can
 * be called without worry of running out of results.  Most sequences
 * simply wrap back to some previous result and repeat the implemented
 * Sequence from there.
 *
 * </p><p>
 *
 * A "boundable" sequence is one that implements the Iterator
 * interface by defining a location in the sequence that defines the
 * Iterator end-point.  All that is needed is a mechanism to set the
 * "boundary" or iteration end-point, and an implementation for
 * hasNext() that can take advantage of that "boundary".  Thus when
 * the sequence wraps back to the boundary point, hasNext() can become
 * false.
 *
 * </p><p>
 *
 * Therefore, two additional methods must be implemented in order to
 * satisfy this interface:
 * 
 * </p><ul>
 *   <li>setBoundary() must be implemented as defined by this interface.
 *   <li>hasNext() must be implemented as defined by the Iterator interface.
 * </ul><p>
 *
 * Since there is no guarantee that the caller will call the
 * {@link #setBoundary()} method, the constructor should call
 * {@link #setBoundary()} to ensure that one is properly set.
 *
 * </p><p>
 *
 * This implementation has an unusual side-effect in that the {@link #next()}
 * method may be called a number of times and then a new "iteration boundary"
 * set for use as an iterator.  Also note that this allows the implementation
 * to move the "iteration end-point" during iteration potentially causing the
 * iteratipn to become infinite.  Therefore, calling {@link #setBoundary()}
 * during iteration should be avoided except in extremely well-controlled
 * situations.
 *
 * </p><p>
 *
 * It may seem more appropriate to actually implement the Iterable interface
 * because that would allow the iterator() method to call the setBoundary()
 * method to define the iteration start/end point when the iteration begins.
 * That is not done because it is difficult to understand how a Spliterator
 * would work for a Sequence.  Therefore, implementing Iterator seems to
 * make more sense.
 *
 * </p>
 *
 * @param <T> Type of object being sequenced.
 *
 ***************************************************************************
 */
public interface SequenceBoundable<T> extends Sequence<T>, Iterator<T>
{
    /**
     * Sets the sequence location that will cause hasNext() to return false.
     *
     * It is an implementation requirement that if hasNext() is called
     * immediately after calling this method, said hasNext() call will
     * return true.
     *
     * It is allowed to simply remember the result returned by the
     * previous next() call.  Thus there is no requirement that
     * hasNext() will ever return true if next() is called multiple
     * times between calls of hasNext().
     *
     * It is acceptable that the implementation of this method throw a
     * RuntimeException for cases where a sequence implementation can detect
     * that is has been configured in a manner that is expected to never
     * terminate.  However, the implementtion of next() should never throw
     * an exception.  Thus if an iteration fails to check hasNext() it would
     * be expected to continue through the entire sequence again.
     *
     ***********************************************************************
     */
    void setBoundary();
}
