/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20250423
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

import flb.compression.LzwBytes;

/**
 * Transform step that performs an LZW compression.
 *
 * Since multiple implementations have been created, this simply takes the
 * implementation instance to use.  Thus the compression setup is left to
 * the logic being used to define this step.
 *
 ***************************************************************************
 */
public class EncStepLzwCompress extends AbstractEncNextStep
{
    private final LzwBytes mLzw;

    /**
     * Constructor for class EncStepLzwCompress
     *
     * @param theLzw The {@link LzwBytes} instance to use for compression
     *      and decompression.
     *
     ***********************************************************************
     */
    public EncStepLzwCompress(LzwBytes theLzw)
    {
        super();
        mLzw = theLzw;
    } /* EncStepLzwCompress */

    /** {@inheritDoc}
     */
    public List<Byte> encAsNotFirst(List<Byte> input)
        throws UnsupportedOperationException, EncTransformException
    {
        return mLzw.compress(input);
    } /* encAsNotFirst */

    /** {@inheritDoc}
     */
    public List<Byte> decAsNotLast(List<Byte> input)
        throws UnsupportedOperationException, EncTransformException
    {
        return mLzw.decompress(input);
    } /* decAsNotLast */
}
