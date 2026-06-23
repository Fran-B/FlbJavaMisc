/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20250316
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
package flb.ascii;

import flb.seq.LinearCongruentialGen;
import flb.seq.SequenceBoundable;

/**
 * Generates a random 8-bit character sequence.
 *
 ***************************************************************************
 */
public class RandomCharSeq implements SequenceBoundable<Character>
{
    private final LinearCongruentialGen mRandGen;
    private final int mValMask;

    /**
     * Constructor for class RandomCharSeq
     *
     * @param p1 First LinearCongruentialGen equation parameter.
     * @param p2 Second LinearCongruentialGen equation parameter.
     * @param x0 Initial value to use for X in the LinearCongruentialGen.
     * @param asciiOnly Set true to reduce output to 7-bit ASCII values.
     *
     * @see LinearCongruentialGen
     *
     ***********************************************************************
     */
    public RandomCharSeq(int p1, int p2, int x0, boolean asciiOnly)
    {
        mRandGen = new LinearCongruentialGen(p1, p2, 128, x0);
        mValMask = (asciiOnly ? 0x07F : 0x0FF);
    } /* RandomCharSeq */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    public Character next()
    {
        return (char)(mRandGen.next().byteValue() & mValMask);

    } /* next */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    public boolean hasNext()
    {
        return mRandGen.hasNext();

    } /* hasNext */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    public void setBoundary()
    {
        mRandGen.setBoundary();

    } /* setBoundary */

}
