/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20250421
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

import java.util.LinkedList;
import java.util.List;

import flb.seq.SeqCollectionOrd;

/**
 * Transform step that performs an XOR with a given list of bytes.
 *
 *
 ***************************************************************************
 */
public class EncStepXor extends AbstractEncNextStep
{
    private final List<Byte> mByteList;

    /**
     * Constructor for class EncStepXor.
     *
     * @param xorByteList List of bytes to iterate over during the
     *      transform processes; minimum or two bytes required.
     *
     * @throws IllegalArgumentException When list is null or too small.
     *
     ***********************************************************************
     */
    public EncStepXor(List<Byte> xorByteList)
        throws IllegalArgumentException
    {
        super();
        mByteList = xorByteList;

        // validate byte list
        if (null == mByteList)
        {
            throw new IllegalArgumentException(
                "XOR-Byte-List not allowed to be null");
        }
        else if (mByteList.size() < 2)
        {
            throw new IllegalArgumentException(
                "XOR-Byte-List length too small, must be at least two.");
        }
    } /* EncStepXor */

    /** {@inheritDoc}
     */
    public List<Byte> encAsNotFirst(List<Byte> input)
        throws UnsupportedOperationException, EncTransformException
    {
        return performXor(input);

    } /* encAsNotFirst */

    /** {@inheritDoc}
     */
    public List<Byte> decAsNotLast(List<Byte> input)
        throws UnsupportedOperationException, EncTransformException
    {
        return performXor(input);

    } /* decAsNotLast */

    /**
     * Performs the XOR process.
     *
     * @param input {@link List} of bytes to operate upon.
     * @return {@link List} of bytes resulting from the XOR process.
     *
     ***********************************************************************
     */
    private List<Byte> performXor(List<Byte> input)
    {
        List<Byte> result = new LinkedList<>();
        SeqCollectionOrd<Byte> byteSeq = new SeqCollectionOrd<>(mByteList);

        for (Byte thisByte : input)
        {
            result.add((byte)(thisByte ^ byteSeq.next()));
        }
        return result;
    } /* performXor */
}
