/**
 * Copyright (C) 2025 Francis L. Belliveau
 *
 * @author Francis L. Belliveau
 * @since 20250521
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
 ***************************************************************************
 */
package flb.enc;

import java.util.LinkedList;
import java.util.List;

import flb.progressBars.ProgressIncrementer;
import flb.progressBars.ProgressIncReducer;
import flb.util.DataMethods;

/**
 * Transform step that rotates the bits in a number of sub-lists of bytes
 * from a list of bytes.
 *
 * <p>
 *
 *  This process operates on a list of bit-counts and a list of lists of
 *  index-offsets.  The encode(input byte-list) process goes something like:
 *
 * </p>
 * <ul>
 *   <li>rotLeft = rot-left-first</li>
 *   <li>
 *     for i = 0..offset-lists-size
 *     <ul>
 *       <li>offsets = offset-lists.get(i)</li>
 *       <li>bitCount = next from bit-counts-list</li>
 *       <li>
 *         for j = 0..input.size()
 *         <ul>
 *           <li>subList = bytes at each (j + offset) from input</li>
 *           <li>rotate(subList, bitCount, rotLeft)</li>
 *           <li>put bytes from subList back into input</li>
 *         </ul>
 *       </li>
 *       <li>rotLeft = !rotLeft</li>
 *     </ul>
 *   </li>
 * </ul>
 * <p>
 *
 * Thus the list of bit-counts is iterated over repeatedly until all
 * offset-lists members have been used.
 *
 * </p>
 ***************************************************************************
 */
public class EncStepScrambleBitRotate
    extends AbstractEncNextStep implements StepMgr
{
    private static final int CONTENT_PROG_COUNT = 16;
    private final List<Byte> mBitCounts;
    private final List<List<Integer>> mOffsetLists;
    private final boolean mRotLeftFirst;

    /** {@link ProgressIncrementer} to use during operations. */
    private ProgressIncrementer mProgInc = StepMgr.validIncrementer(null);

    /**
     * Constructor for class EncStepScrambleBitRotate
     *
     * @param bitCounts List of bytes indicating the number of bits to rotate
     *      in each successive iteration.
     * @param offsetLists List of integer offsets to apply to current index
     *      when generating sublists.
     * @param rotLeftFirst Set true to rotate-left on first iteration, false
     *      to rotate-right.
     *
     ***********************************************************************
     */
    public EncStepScrambleBitRotate(
        List<Byte> bitCounts,
        List<List<Integer>> offsetLists,
        boolean rotLeftFirst)
    {
        mBitCounts = bitCounts;
        mOffsetLists = offsetLists;
        mRotLeftFirst = rotLeftFirst;

    } /* EncStepScrambleBitRotate */

    private static void dumpBytes(String label, List<Byte> bytes)
    {
        //System.out.println(DataMethods.getHexByteDump(label, bytes, 8, 8));
    }

    /** {@inheritDoc}
     */
    public List<Byte> encAsNotFirst(List<Byte> input)
        throws UnsupportedOperationException, EncTransformException
    {
        List<Byte> result = input;
        final int inSize = input.size();
        final int bcSize = mBitCounts.size();
        final int olSize = mOffsetLists.size();
        boolean rotLeft = mRotLeftFirst;
        ProgressIncReducer progInc =
            new ProgressIncReducer(CONTENT_PROG_COUNT, inSize, mProgInc);
        /*
        System.out.println(
            "ESSBR.enc("
            + Integer.toString(inSize)
            + ") ols="
            + Integer.toString(olSize)
            + ", bcs="
            + Integer.toString(bcSize)
            + "..."
            );
        //*/

        for (int i = 0; i < olSize; ++i)
        {
            List<Integer> offsets = mOffsetLists.get(i);
            int bitCount =
                Byte.toUnsignedInt(
                    mBitCounts.get(createIndex(i, bcSize)));
            /*
            System.out.println(
                " ...ESSBR.enc() i="
                + Integer.toString(i)
                + ", bc="
                + Integer.toString(bitCount)
                + ", rL="
                + Boolean.toString(rotLeft)
                );
            //*/
            for (int j = 0; j < inSize; ++j)
            {
                List<Byte> thisList = getBytes(input, j, offsets);
                //dumpBytes("    [" + Integer.toString(j) + "] in", thisList);
                rotate(thisList, bitCount, rotLeft);
                //dumpBytes("    became", thisList);
                replaceBytes(input, j, offsets, thisList);
                progInc.incrementProgress();
            }
            progInc.reset();
            rotLeft = !rotLeft;
            //mProgInc.incrementProgress();
        }
        return result;

    } /* encAsNotFirst */

    /** {@inheritDoc}
     */
    public List<Byte> decAsNotLast(List<Byte> input)
        throws UnsupportedOperationException, EncTransformException
    {
        List<Byte> result = input;
        final int inSize = input.size();
        final int bcSize = mBitCounts.size();
        final int olSize = mOffsetLists.size();
        boolean rotLeft =
            (0 == (olSize & 1)) ? mRotLeftFirst : !mRotLeftFirst;
        ProgressIncReducer progInc =
            new ProgressIncReducer(CONTENT_PROG_COUNT, inSize, mProgInc);
        /*
        System.out.println(
            "ESSBR.dec("
            + Integer.toString(inSize)
            + ") ols="
            + Integer.toString(olSize)
            + ", bcs="
            + Integer.toString(bcSize)
            + "..."
            );
        //*/
        for (int i = olSize - 1; i >= 0; --i)
        {
            List<Integer> offsets = mOffsetLists.get(i);
            int bitCount =
                Byte.toUnsignedInt(
                    mBitCounts.get(createIndex(i, bcSize)));
            /*
            System.out.println(
                "...ESSBR.dec() i="
                + Integer.toString(i)
                + ", bc="
                + Integer.toString(bitCount)
                + ", rL="
                + Boolean.toString(rotLeft)
                );
            //*/
            for (int j = inSize - 1; j >= 0; --j)
            {
                List<Byte> thisList = getBytes(input, j, offsets);
                //dumpBytes("    [" + Integer.toString(j) + "] in", thisList);
                rotate(thisList, bitCount, rotLeft);
                //dumpBytes("    became", thisList);
                replaceBytes(input, j, offsets, thisList);
                progInc.incrementProgress();
            }
            progInc.reset();
            rotLeft = !rotLeft;
            //mProgInc.incrementProgress();
        }
        return result;

    } /* decAsNotLast */

    private static void rotate(
        List<Byte> theList, int bitCount, boolean isLeft)
    {
        int byteCnt = (bitCount / 8) % theList.size();
        int bitCnt = bitCount % 8;
        if (0 != byteCnt)
        {
            Rotations.doElementRot(theList, byteCnt, isLeft);
        }
        if (0 != bitCnt)
        {
            Rotations.doBitRot(theList, bitCnt, isLeft);
        }
    }
    /*
     * Important to prevent modulo from creating duplicate indexes
     */
    private static List<Integer> getIndexList(
        int indexBase, List<Integer> offsets, int inputLen)
    {
        List<Integer> result = new LinkedList<>();

        for (int i: offsets)
        {
            int index = createIndex((i + indexBase), inputLen);

            if (!result.contains(index))
            {
                result.add(index);
            }
        }
        if (4 > result.size())
        {
            throw new RuntimeException("Resulting index len less than 4");
        }
        return result;
    }
    private static List<Byte> getBytes(
        List<Byte> input, int indexBase, List<Integer> offsets)
    {
        List<Byte> result = new LinkedList<>();
        List<Integer> indexes = getIndexList(indexBase, offsets, input.size());

        for (int i : indexes)
        {
            result.add(input.get(i));
        }
        /*
        System.out.println(
            "  ESSBR.gB("
            + Integer.toString(indexBase)
            + ", "
            + Integer.toString(offsets.size())
            + ")->"
            + Integer.toString(result.size())
            );
        //*/
        return result;
    }
    private static void replaceBytes(
        List<Byte> input, int indexBase,
        List<Integer> offsets, List<Byte> vals)
    {
        List<Integer> indexes = getIndexList(indexBase, offsets, input.size());
        if (indexes.size() != vals.size())
        {
            throw new RuntimeException(
                "Index size differs from val-list size; ("
                + Integer.toString(indexes.size())
                + " != "
                + Integer.toString(vals.size())
                + ")");
        }
        int len = indexes.size();

        for (int i = 0; len > i; ++i)
        {
            input.set(indexes.get(i), vals.get(i));
        }
    }
    private static int createIndex(int val, int len)
    {
        return val % len;
    }

    /*
     ***********************************************************************
     * StepMgr implementation
     ***********************************************************************
     */
    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public int getStepCount()
    {
        return mOffsetLists.size() * CONTENT_PROG_COUNT;
    }

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public void setProgressIncrementer(ProgressIncrementer progInc)
    {
        mProgInc = StepMgr.validIncrementer(progInc);
    }
}
