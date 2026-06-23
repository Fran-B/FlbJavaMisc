/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20250422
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
package flb.enc;

import java.util.List;

/**
 * Abstraction for a step in a {@link Reorder} encoding step.
 * <p>
 *
 * The process of randomly reordering list members is difficult to reverse
 * so grouping a number reorder steps into a single encoding step is
 * recommended.  This abstraction allows the different types of steps to
 * collected into a list to be executed within a single encoding step.
 *
 * </p>
 ***************************************************************************
 */
public abstract class AbstractReorderEncStep
{
    /**
     * Global instance for reordering integers.  The {@link Reorder} class
     * holds no member data so a single static instance can be shared.
     */
    protected static final Reorder<Integer> mReorderInt = new Reorder<>();

    /**
     * Default constructor for class AbstractReorderEncStep; is protected
     * to enforce its abstract nature.
     *
     ***********************************************************************
     */
    protected AbstractReorderEncStep()
    {
        // nothing needed here
    } /* AbstractReorderEncStep */

    /**
     * Performs the reordering of the members of the given list.
     *
     * @param input {@link List} of integers to reorder.
     * @return Reordered {@link List} of input integers.
     *
     * @throws EncTransformException When the step execution logic detects a
     *      problem.
     *
     ***********************************************************************
     */
    public abstract List<Integer> reorder(List<Integer> input)
        throws EncTransformException;
}
