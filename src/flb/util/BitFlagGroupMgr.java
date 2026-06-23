/**
 *
 * Copyright (C) 2026 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20260410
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
package flb.util;

import java.util.HashMap;

/**
 * Class of object for managing a value containing groups of bit flags.
 *
 * <p>
 *
 * When dealing with a need to pack/unpack groups of bits/flags into a
 * value, there is a need to mask and shift values in order to access
 * them.  This class provides the ability to abstract those operations
 * in order to set and/or get the various values as needed.  It uses a
 * primitive long value to maximize the available number of bits
 * without needing to resort to a larger {@link Number} type.
 * However, primitive integer values are used for everything else.
 * Therefore, the maximum size of a group is the number of bits in an
 * integer, and the maximum shift is one less than the number of bits
 * in a long.
 *
 * </p><p>
 *
 * <b>Note</b> that there is no reason that different overlapping groups of
 * bits cannot exist; that allows for groups of groups.  However, setting
 * and getting overlapping values may require additional management due to
 * how those operations will interact with each other.
 *
 * </p>
 * @param <T> Type of object used to identify bit groups being managed.
 *
 ***************************************************************************
 */
public class BitFlagGroupMgr<T>
{
    private long mFlagStore = 0;
    private final HashMap<T, GroupDef> mGroupDefs = new HashMap<>();

    /**
     * Default constructor for class BitFlagGroupMgr
     *
     * Creates an empty manager without any defined groups being managed
     * and an initial packed value of zero.
     *
     ***********************************************************************
     */
    public BitFlagGroupMgr()
    {
        // nothing needed here
    } /* BitFlagGroupMgr */

    /**
     * Defines a group of bits and where to strore them in the packed value.
     *
     * @param id Identifier for this group of bits.
     *
     * @param lsbShift Number of bits to left-shift the group value before
     *      packing it into packed-value.
     *
     * @param bitCount Number of bits in the group.
     *
     * @throws RuntimeException When {@code lsbShift} or {@code bitCount}
     *      are not valid, or if group {@code id} already is already defined.
     *
     ***********************************************************************
     */
    public void defGroup(T id, int lsbShift, int bitCount)
        throws RuntimeException
    {
        GroupDef def = new GroupDef(bitCount, lsbShift);
        if (mGroupDefs.containsKey(id))
        {
            throw new RuntimeException(
                "Bit-group '" + id.toString() + "' is already defined.");
        }
        mGroupDefs.put(id, def);
    } /* defGroup */

    /**
     * Gets an identified group of bits from the current packed value.
     *
     * @param id Identifier for the group to get.
     *
     * @return Integer containing the group value in its lowest "bit-count"
     *      bits.
     *
     * @throws RuntimeException When no definition exists for the {@code id}.
     *
     ***********************************************************************
     */
    public int getGroup(T id)
        throws RuntimeException
    {
        if (!mGroupDefs.containsKey(id))
        {
            throw new RuntimeException(
                "Group to get not defined; " + id.toString());
        }
        return mGroupDefs.get(id).getBits(mFlagStore);
    } /* getGroup */

    /**
     * Gets the packed value of all defined bit groups.
     *
     * @return The packed value of all defined bit groups.
     *
     ***********************************************************************
     */
    public long getPackedValue()
    {
        return mFlagStore;
    } /* getPackedValue */

    /**
     * Sets the value for an identified group of bits.
     *
     * @param id Identifier for the group to get.
     *
     * @param newVal Integer with the new value for the group in its least
     *      significant "bit-count" bits.
     *
     ***********************************************************************
     */
    public void setGroup(T id, int newVal)
    {
        if (!mGroupDefs.containsKey(id))
        {
            throw new RuntimeException(
                "Group to set not defined; " + id.toString());
        }
        mFlagStore = mGroupDefs.get(id).setBits(mFlagStore, newVal);
    } /* setGroup */

    /**
     * Sets the packed value of all defined bit groups.
     *
     * @param newVal New value for the packed value of all defined bit groups.
     *
     ***********************************************************************
     */
    public void setPackedValue(long newVal)
    {
        mFlagStore = newVal;
    } /* getPackedValue */

    /**
     * Internal class for defining a group of bits.
     *
     ***********************************************************************
     */
    private static class GroupDef
    {
        private final int mBitCount;
        private final int mLsbShift;
        private final long mBitMask;

        public GroupDef(int bitCount, int lsbShift)
        {
            /*
            System.out.printf("BFGDef(bc=%d, s=%d)...\n", bitCount, lsbShift);
            //*/
            mBitCount = validateSize("bitCount", bitCount);
            mLsbShift = validateShift("lsbShift", lsbShift);
            mBitMask = ~(~((long)0) << mBitCount);
            //System.out.println("...success");
        } /* GroupDef */

        public int getBits(long fromVal)
        {
            return (int)((fromVal >>> mLsbShift) & mBitMask);
        } /* getBits */

        public long setBits(long intoVal, int newVal)
        {
            long cleared = intoVal & ~(mBitMask << mLsbShift);
            return cleared | ((newVal & mBitMask) << mLsbShift);

        } /* getBits */

        protected static int requireGeZero(String id, int val)
        {
            if (0 > val)
            {
                throw new RuntimeException(
                    "'" + id + "' must be zero or greater");
            }
            return val;
        } /* requireGeZero */

        protected static int requireGtZero(String id, int val)
        {
            if (0 >= val)
            {
                throw new RuntimeException(
                    "'" + id + "' must be greater than zero");
            }
            return val;
        } /* requireGtZero */

        protected static int validateSize(String id, int val)
        {
            if (Integer.SIZE < requireGtZero(id, val))
            {
                throw new RuntimeException(
                    "'" + id + "' must not exceed "
                    + Integer.toString(Integer.SIZE));
            }
            return val;
        } /* validateSize */

        protected static int validateShift(String id, int val)
        {
            if (Long.SIZE <= requireGeZero(id, val))
            {
                throw new RuntimeException(
                    "'" + id + "' must be less than "
                    + Integer.toString(Long.SIZE));
            }
            return val;
        } /* validateShift */
    } /* class GroupDef */
}
