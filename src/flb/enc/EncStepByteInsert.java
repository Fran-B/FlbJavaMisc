/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20250416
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

import java.util.Iterator;
import java.util.List;
import java.util.LinkedList;
import java.util.Objects;

import flb.seq.SeqCollectionOrd;
import flb.util.MinMaxCollector;
import flb.util.UniqueCollector;

/*
 * RuntimeException
 *      
 *      IllegalArgumentException
 *      IllegalStateException
 *      IndexOutOfBoundsException Array vs String
 *      java.util.NoSuchElementException
 *      NullPointerException
 *      UnsupportedOperationException
 *
 */
/**
 * Transform step that inserts bytes into the list.  This is needed after
 * steps that need to insert random information needed by their decryption
 * process.
 *
 * <p>
 *
 * There are actually two types of insertion: fixed byte count and variable
 * byte count.  The bit count is fixed when the transformation step knows
 * the number of bytes that need to be inserted when it is
 * instantiated. When the number of bytes to insert is determined during the
 * transformation step, the count must also be inserted into the output for
 * the reverse transform to use.
 *
 * </p>
 ***************************************************************************
 */
public class EncStepByteInsert extends AbstractEncNextStep
{
    private static final boolean DBG = false;
    private final ByteInsertInfoSource mInfoSource;
    private final ControlInfo mControlInfo;

    /**
     * Constructor for class EncStepByteInsert
     *
     * The given {@code distList} is used to determine how to distribute the
     * values being inserted.  The values are used as a sort of "distance"
     * between adjacent values, but said distance is adjusted by the size of
     * the destination list.  Therefore, any negative values will be made
     * positive by taking their absolute value.
     *
     * @param cfgByte Random byte used to drive the storage algorithm.
     *
     * @param infoSource {@link ByteInsertInfoSource} where information
     *      regarding bytes to insert can be obtained.
     *
     * @param distList List of integers used to determine where to store the
     *      the bytes.  At least four unique are values required.
     *      Preferably contains more than the maximum number of bytes to be
     *      stored.
     *
     ***********************************************************************
     */
    public EncStepByteInsert(
        byte cfgByte, ByteInsertInfoSource infoSource, List<Integer> distList)
    {
        super();
        mInfoSource =
            Objects.requireNonNull(
                infoSource, "'infoSource' must not be null");
        mControlInfo = new ControlInfo(cfgByte, ensureAllPositive(distList));
    } /* EncStepByteInsert */

    /** {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public List<Byte> encAsNotFirst(List<Byte> input)
        throws UnsupportedOperationException, EncTransformException
    {
        int byteCount = mInfoSource.getByteInsertionCount();
        List<Byte> byteList = mInfoSource.getBytesToInsert();

        if (DBG)
        {
            System.out.println(
                "esBI.enc(bc=" + Integer.toString(byteCount)
                + ", bl.s=" + Integer.toString(byteList.size())
                + ")...");
        }
        if ((null == byteList) && (0 < byteCount))
        {
            throw new IllegalStateException(
                "EncStepByteInsert.enc: null byteList with non-zero byte-count"
                );
        }
        else if (byteList.size() != byteCount)
        {
            throw new IllegalStateException(
                "EncStepByteInsert.enc: byte-count != byte-list size");
        }
        LinkedList<Byte> result = new LinkedList<>(input);

        mControlInfo.setInsertByteCount(byteCount);

        for (Byte thisByte : byteList)
        {
            int index =
                mControlInfo.getNextByteInsertIndex(result.size(), false);
            result.add(index, thisByte);

            if (DBG)
            {
                System.out.println(
                    " ...[" + Integer.toString(index)
                    + "]=0x" + Integer.toHexString(Byte.toUnsignedInt(thisByte))
                    + "...");
            }
        }
        if (mInfoSource.isCountInsertNeeded())
        {
            int index =
                mControlInfo.getCountInsertIndex(result.size(), false);
            byte cntVal = mControlInfo.encodeByteCount(byteCount);
            result.add(index, cntVal);

            if (DBG)
            {
                System.out.println(
                    " ...[" + Integer.toString(index)
                    + "]=0x" + Integer.toHexString(Byte.toUnsignedInt(cntVal))
                    + "(cntVal)");
            }
        }
        if (DBG)
        {
            System.out.println("...esBI.enc");
        }
        return result;

    } /* encAsNotFirst */

    /** {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public List<Byte> decAsNotLast(List<Byte> input)
        throws UnsupportedOperationException, EncTransformException
    {
        LinkedList<Byte> result = new LinkedList<>(input);
        int byteCount = 0;

        if (DBG)
        {
            System.out.println("esBI.dec()...");
        }
        if (mInfoSource.isCountInsertNeeded())
        {
            int index =
                mControlInfo.getCountInsertIndex(result.size(), true);
            byte cntVal = result.remove(index);
            byteCount = mControlInfo.decodeByteCount(cntVal);

            if (DBG)
            {
                System.out.println(
                    " ...[" + Integer.toString(index)
                    + "]=0x" + Integer.toHexString(Byte.toUnsignedInt(cntVal))
                    + "(cntVal)->" + Integer.toHexString(byteCount)
                    + " ...");
            }
            mInfoSource.setByteInsertionCount(byteCount);
        }
        else
        {
            byteCount = mInfoSource.getByteInsertionCount();
        }
        mControlInfo.setInsertByteCount(byteCount);
        LinkedList<Byte> byteList = new LinkedList<>();

        for (int i = 0; i < byteCount; ++i)
        {
            int index =
                mControlInfo.getNextByteInsertIndex(result.size(), true);
            Byte thisByte = result.remove(index);

            if (DBG)
            {
                System.out.println(
                    " ...[" + Integer.toString(index)
                    + "]=0x" + Integer.toHexString(Byte.toUnsignedInt(thisByte))
                    + "...");
            }
            byteList.addFirst(thisByte);
        }
        mInfoSource.setExtractedBytes(byteList);

        if (DBG)
        {
            System.out.println("...esBI.dec()");
        }
        return result;
    } /* decAsNotLast */

    private static final int MAX_BYTE_COUNT = 0x0100;

    /**
     * Internal class allows for algorithm selection.
     ***********************************************************************
     */
    protected static class ControlInfo
    {
        /*
         * Needed is:
         *   1-bit flag indicating offset from begin versus end
         *   2-bit rotation count
         *   1-bit flag indicating rotation direction.
         *
         * Random byte list for storage locations.  Length should be greater
         * than number of bytes inserted, including count.  Algorithm needed
         * for byte distribution based on percentages of destingation length.
         *
         * Determine min and max in supplied list.  These represent modulo
         * offsets from list ends for two of the stored values.  Other values
         * are used as a percentage, within the destination, based on maximum
         * within the list.
         *
         * Each index is based on the size of the list at the time the value
         * is stored.  Thus retrieval can use size-1 to determin the index.
         *
         * When Count is stored, it is expected to be stored last and
         * retrieved first.
         */
        //private final boolean mIsCountOffsetFromStart;
        private final byte mCfgVal;
        private final int mMaxPoint;
        private final int mMinPoint;
        //private final int mCountPoint;
        private final LinkedList<Integer> mDistList;
        private LinkedList<Integer> mDistOffsetList = null;
        private Iterator<Integer> mDistIterator = null;

        /**
         * Constructor for class {@link ControlInfo}
         *
         * @param cfgVal Value containing configuration bits to control the
         *      insertion.
         *
         * @param distList {@link List} of integers defining how the
         *      inserted values should be distributed.
         *
         *******************************************************************
         */
        public ControlInfo(byte cfgVal, List<Integer> distList)
        {
            if (null == distList)
            {
                throw new NullPointerException(
                    "EncStepByteInsert: distribution-list is null");
            }
            if (4 > distList.size())
            {
                throw new IllegalArgumentException(
                    "EncStepByteInsert: distribution-list too small (min=4)");
            }
            else
            {
                UniqueCollector<Integer> uc = new UniqueCollector<>(distList);
                if (4 > uc.getCount())
                {
                    throw new IllegalArgumentException(
                        "EncStepByteInsert: distribution-list"
                        + " does not contain enough unique values (min=4)");
                }
            }
            mCfgVal = cfgVal;
            MinMaxCollector<Integer> minMax =
                new MinMaxCollector<>(Integer.MAX_VALUE, Integer.MIN_VALUE);
            minMax.considerAll(distList);

            int delta = 0;

            // guard against negative distribution values
            if (0 > minMax.getMin())
            {
                delta = 1 + (-1 * minMax.getMin());
            }
            else if (0 == minMax.getMin())
            {
                delta = 1;
            }
            mMaxPoint = minMax.getMax() + delta;
            mMinPoint = minMax.getMin() + delta;
            if (DBG)
            {
                System.out.printf(
                    "  esBIC(0x%02X): maxP=%d, minP=%d, delta=%d...\n    ",
                    Byte.toUnsignedInt(mCfgVal), mMaxPoint, mMinPoint, delta
                    );
            }
            mDistList = new LinkedList<>();

            for (Integer thisVal : distList)
            {
                mDistList.add(thisVal + delta);
                if (DBG)
                {
                    System.out.printf(" %d", thisVal);
                }
            }
            if (DBG)
            {
                System.out.println("\n  ...esBIC()");
            }

        } /* ControlInfo */

        private int getBaseSize(int buffSize, boolean isDecode)
        {
            return (isDecode ? buffSize - 1 : buffSize);

        } /* getBaseSize */

        /**
         * Sets the number of bytes to insert.
         *
         * @param val Number of bytes to insert.
         *
         *******************************************************************
         */
        public void setInsertByteCount(int val)
        {
            mDistOffsetList = new LinkedList<>();
            SeqCollectionOrd<Integer> distSeq =
                new SeqCollectionOrd<>(mDistList);
            if (DBG)
            {
                System.out.print(
                    "  esBIC.bc(" + Integer.toString(val) + "):");
                //*
                System.out.printf("\n    dl(%d)=", mDistList.size());
                for (Integer dv : mDistList)
                {
                    System.out.printf(" %d", dv);
                }
                System.out.print("\n    :");
                //*/
            }

            for (int i = 0; mDistOffsetList.size() < val; ++i)
            {
                Integer thisVal = distSeq.next();
                if (thisVal != mMaxPoint)
                {
                    mDistOffsetList.add(thisVal);
                    if (DBG)
                    {
                        System.out.print(" " + thisVal.toString());
                    }
                }
            }
            if (DBG)
            {
                System.out.println("");
            }
        } /* setInsertByteCount */

        /**
         * Gets the index where the next byte insert should occur.
         *
         * The difference between an encode and decode index is that the
         * decode buffer size includes the inserted byte so that must be
         * taken into account when determining the index to access.
         *
         * @param buffSize Number of bytes in the buffer being accessed.
         * @param isDecode Set true if the requesting process is a decode
         *      process, false for encode.
         *
         * @return The next buffer "insertion" index.
         *
         *******************************************************************
         */
        public int getNextByteInsertIndex(int buffSize, boolean isDecode)
        {
            int baseSize = getBaseSize(buffSize, isDecode);

            if ((null == mDistIterator) || !mDistIterator.hasNext())
            {
                if (isDecode)
                {
                    mDistIterator = mDistOffsetList.descendingIterator();
                }
                else
                {
                    mDistIterator = mDistOffsetList.iterator();
                }
            }
            int nextDistPoint = mDistIterator.next();
            if (nextDistPoint == mMaxPoint)// cannot happen any more
            {
                nextDistPoint = mDistIterator.next();
            }
            double ratio = ((double)nextDistPoint) / ((double) mMaxPoint);
            int result = (int)(((double)baseSize) * ratio);
            if (DBG)
            {
                System.out.println(
                    "  esBIC.gNBII("
                    + Integer.toString(buffSize)
                    + ", "
                    + Boolean.toString(isDecode)
                    + "): bs="
                    + Integer.toString(baseSize)
                    + ", nDP="
                    + Integer.toString(nextDistPoint)
                    + " -> "
                    + Integer.toString(result)
                    );
            }
            return result;

        } /* getNextByteInsertIndex */

        /**
         * Gets the insertion index for the byte-count value.
         *
         * @param buffSize Number of bytes in the buffer being accessed.
         * @param isDecode Set true if the requesting process is a decode
         *      process, false for encode.
         *
         * @return The needed buffer "insertion" index.
         *
         *******************************************************************
         */
        public int getCountInsertIndex(int buffSize, boolean isDecode)
        {
            int pointVal = ((0 == (mCfgVal & 0x010)) ? mMaxPoint : mMinPoint);
            int index = pointVal % getBaseSize(buffSize, isDecode);

            return index;
        } /* getCountInsertIndex */

        private int getRotBitCount()
        {
            // range 1..4
            return (1 + (mCfgVal & 0x003));
        }

        private boolean isEncRotLeft()
        {
            return (0 == (mCfgVal & 0x020));
        }

        /**
         * Converts a given "byte count" value into the byte value to insert.
         *
         * @param count Integer value to encode.
         *
         * @return Byte value to insert.
         * @throws IllegalStateException when byte-count exceeds allowed max.
         */
        public byte encodeByteCount(int count)
        {
            if (MAX_BYTE_COUNT < count)
            {
                throw new IllegalStateException(
                    "EncStepByteInsert.enc: byte-count exceeds allowed max");
            }
            if (0 > count)
            {
                throw new IllegalStateException(
                    "EncStepByteInsert.enc: negative byte-count not allowed.");
            }
            int encVal = ((count - 1) ^ mCfgVal) & 0x00FF;

            return Rotations.bitRotByte(
                (byte)encVal, getRotBitCount(), isEncRotLeft());
        } /* encodeByteCount */

        /**
         * Converts an extracted byte into a decoded "byte count" value.
         *
         * @param count Byte value extracted that is expected to contain the
         *      number of inserted bytes.
         *
         * @return Integer number of inserted bytes.
         */
        public int decodeByteCount(byte count)
        {
            byte unrotVal =
                Rotations.bitRotByte(count, getRotBitCount(), !isEncRotLeft());
            return 1 + ((unrotVal ^ mCfgVal) & 0x00FF);
        } /* decodeByteCount */

    }; /* class ControlInfo */

    private static List<Integer> ensureAllPositive(List<Integer> inList)
    {
        LinkedList<Integer> result = new LinkedList<>();
        for (Integer thisInt : inList)
        {
            result.add(Math.abs(thisInt));
        }
        return result;
    } /* ensureAllPositive */
}
