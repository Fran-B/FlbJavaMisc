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
 * A "step" for use in an {@link EncStepReorder} process that performs a
 * "mix" operation.
 *
 * The performed {@link #reorder} operation is {@link Reorder#mix} using the
 *
 * {@code offsets} and {@code firstLoc} provided during construction.
 * Therefore, the number of segments fanned together is defined by the
 * size of the provided {@code segmentOrder}
 *
 *
 ***************************************************************************
 */
public class ReorderMixEncStep extends AbstractReorderEncStep
{
    /*
     * Note that a sequence is not supported to prevent the same sequence
     * from being used by multiple instances and thereby causing problems.
     */
    private final List<Integer> mOffsets;
    private final int mFirstLoc;

    /**
     * Constructor for class ReorderMixEncStep
     *
     * @param offsets {@link List} of integers representing the offsets
     *      to apply to the "index location" when generating indexes
     *      into the input list.
     *
     * @param firstLoc First "index location" for the algorithm.
     *
     ***********************************************************************
     */
    public ReorderMixEncStep(final List<Integer> offsets, int firstLoc)
    {
        super();
        mOffsets = offsets;
        mFirstLoc = firstLoc;
    } /* ReorderMixEncStep */

    /** {@inheritDoc}
     */
    public List<Integer> reorder(List<Integer> input)
        throws EncTransformException
    {
        return mReorderInt.mix(input, mOffsets, mFirstLoc);
    } /* reorder */
}
