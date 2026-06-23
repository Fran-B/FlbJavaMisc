/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20250417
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

//import java.util.LinkedList;
import java.util.List;

/**
 * Transform step that rotates the bits in a list of bytes some
 * number of bit positions in either direction.
 * <p>
 *
 * The range of bit-count is only restricted by the maximum value of
 * an integer, and the number of bits in the list.  When the bit-count
 * is negative, the direction is reversed.
 *
 * </p><p>
 *
 * The process splits the bit-count into a number of whole bytes and
 * number of bits in a byte to rotate.  That is because each step must
 * be done separately.  When the rotation byte-count exceeds the list
 * length, the count is the remainder of the byte-count divided by
 * list-length.  However, when the remainder is zero and the
 * byte-count is not zero, the byte-count is run through a "modulo"
 * algorithm to determine a non-zero number of bytes to rotate, based
 * on the number of bytes in the list.
 *
 * </p>
 ***************************************************************************
 */
public class EncStepBitRotate extends AbstractEncNextStep
{
    private final boolean mIsLeft;
    private final int mBitCount;

    /**
     * Constructor for class EncStepBitRotate
     *
     * @param isLeft Set true to have the encoding rotation rotate/shift
     *      bits left, false to shift right.
     *
     * @param bitCount Number of bit-positions to shift the information.
     *      Negative values will invert the value of isLeft.
     *
     ***********************************************************************
     */
    public EncStepBitRotate(boolean isLeft, int bitCount)
    {
        super();
        if (0 > bitCount)
        {
            mIsLeft = !isLeft;
            mBitCount = -bitCount;
        }
        else
        {
            mIsLeft = isLeft;
            mBitCount = bitCount;
        }
    } /* EncStepBitRotate */

    /** {@inheritDoc}
     */
    public List<Byte> encAsNotFirst(List<Byte> input)
        throws UnsupportedOperationException, EncTransformException
    {
        int byteCount = getByteRotCount(input.size());
        int shiftCount = mBitCount % 8;

        List<Byte> result = input;

        if (0 != byteCount)
        {
            Rotations.doElementRot(result, byteCount, mIsLeft);
        }
        if (0 != shiftCount)
        {
            Rotations.doBitRot(result, shiftCount, mIsLeft);
        }
        return result;

    } /* encAsNotFirst */

    /** {@inheritDoc}
     */
    public List<Byte> decAsNotLast(List<Byte> input)
        throws UnsupportedOperationException, EncTransformException
    {
        int byteCount = getByteRotCount(input.size());
        int shiftCount = mBitCount % 8;

        List<Byte> result = input;

        if (0 != shiftCount)
        {
            Rotations.doBitRot(result, shiftCount, !mIsLeft);
        }
        if (0 != byteCount)
        {
            Rotations.doElementRot(result, byteCount, !mIsLeft);
        }
        return result;

    } /* decAsNotLast */

    private int getByteRotCount(int listSize)
    {
        int reqByteCount = (mBitCount / 8);
        int result = 0;

        if ((1 < listSize) && (0 != reqByteCount))
        {
            result = reqByteCount % listSize;

            if (0 == result) // adjustment is needed
            {
                int i = 2;
                int limit = listSize / 2;
 
                while ((i < limit) && (0 == result))
                {
                    int len = listSize / i;
                    result = reqByteCount % len;
                    ++i;
                }
                if (0 == result)
                {
                    result = 1;
                }
            }
        }
        return result;

    } /* getByteRotCount */
}
