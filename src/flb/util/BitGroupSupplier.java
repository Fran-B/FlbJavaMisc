/**
 * Copyright (C) 2026 Francis L. Belliveau
 *
 * @author Francis L. Belliveau
 * @since 20260406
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
package flb.util;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import java.util.function.BooleanSupplier;
import java.util.function.Function;
import java.util.function.LongFunction;
import java.util.function.Supplier;

/**
 * Supplier of groups of bits.
 *
 * This class allows an input {@link Supplier} of {@link Number} instances
 * to be transformed into a "bit supplier" allowing the number of bits per
 * supplied "bit group" value to be changed over time.
 *
 * @param <T> Type of {@link Number} used as input for each supplied value.
 *
 * @param <V> Type of {@link Number} that this supplier outputs.
 *
 ***************************************************************************
 */
public class BitGroupSupplier<T extends Number, V extends Number>
    implements Supplier<V>, BooleanSupplier
{
    /** Default number of bits in a group is {@value} */
    public static final int DEFAULT_GROUP_SIZE = 1;

    private final Supplier<T> mSupplier;
    private final BitStreamTransformer<T, V> mStreamTransformer;

    private int mGroupSize = DEFAULT_GROUP_SIZE;
    private boolean mInputIsEmpty = false;

    /**
     * Minimal constructor for class BitGroupSupplier
     *
     * Creates a supplier of {@link DEFAULT_GROUP_SIZE} bits per group.
     *
     * @param valSrc Source {@link Supplier} of values to obtain bits from.
     *
     * @param srcBitCnt Number of significant bits per value from
     *      {@code valSrc}.
     *
     * @param longOutTransform {@link LongFunction} returning type {@code V}
     *      for transforming a primitive long value into a {@code V} instance.
     *
     * @throws IllegalArgumentException When {@code srcBitCnt} is not
     *      greater than zero.
     *
     * @throws NullPointerException when either {@code valSrc} or
     *      {@code longOutTransform} is null.
     *
     ***********************************************************************
     */
    public BitGroupSupplier(
        Supplier<T> valSrc, int srcBitCnt, LongFunction<V> longOutTransform)
        throws IllegalArgumentException, NullPointerException
    {
        this(valSrc, srcBitCnt, longOutTransform, DEFAULT_GROUP_SIZE);
    } /* BitGroupSupplier */

    /**
     * Full constructor for class BitGroupSupplier
     *
     * @param valSrc Source {@link Supplier} of values to obtain bits from.
     *
     * @param srcBitCnt Number of significant bits per value from
     *      {@code valSrc}.
     *
     * @param longOutTransform {@link LongFunction} returning type {@code V}
     *      for transforming a primitive long value into a {@code V} instance.
     *
     * @param groupSize Initial number of bits returned per group.
     *
     * @throws IllegalArgumentException When {@code srcBitCnt} is not
     *      greater than zero.
     *
     * @throws NullPointerException when either {@code valSrc} or
     *      {@code longOutTransform} is null.
     *
     ***********************************************************************
     */
    public BitGroupSupplier(
        Supplier<T> valSrc, int srcBitCnt, LongFunction<V> longOutTransform,
        int groupSize)
        throws IllegalArgumentException, NullPointerException
    {
        mGroupSize = requireValidGroupSize(groupSize);
        mSupplier =
            Objects.requireNonNull(valSrc, "'valSrc' must not be null");
        mStreamTransformer =
            new BitStreamTransformer<T, V>(
                requireValidBitCount("'srcBitCnt'", srcBitCnt),
                mGroupSize,
                longOutTransform
            );

    } /* BitGroupSupplier */

    /**
     * {@link Supplier} method to get the next group of bits of current size.
     *
     * @return Value containing the number of low-order bits specified by
     *      the current group-size.
     *
     ***********************************************************************
     */
    @Override
    public V get()
    {
        mStreamTransformer.setBitCountOutput(mGroupSize);
        return getGroupedBits();
    } /* get */

    /**
     * {@link BooleanSupplier} method that gets the next single-bit group as
     * a boolean value, without modifying the current group size.
     *
     * @return True if the next bit is one, false if zero.
     *
     ***********************************************************************
     */
    @Override
    public boolean getAsBoolean()
    {
        return (0 != this.getBitGroup(1).intValue());
    } /* getAsBoolean */

    /**
     * Gets a group of bits of given size without modifying the current
     * group size.
     *
     * @param bitCnt The number of bits to move from the supply into the
     *      returned value.
     *
     * @return Value with the low-order {@code bitCnt} bits from the supply.
     *
     * @throws IllegalArgumentException When {@code bitCnt} is not
     *      greater than zero.
     *
     ***********************************************************************
     */
    public V getBitGroup(int bitCnt)
        throws IllegalArgumentException
    {
        mStreamTransformer.setBitCountOutput(requireValidGroupSize(bitCnt));
        return getGroupedBits();
    } /* getBitGroup */

    /**
     * Gets a group of bits of from the source-stream.
     *
     * <p>
     *
     * One must first set the stream's number of output bits in order to
     * ensure the correct number of bits are returned by this function.
     *
     * </p><p>
     *
     * This will return null when the input supply runs out and not enough
     * bits are available to complete the requested group size.  Use the
     * {@link #isEmpty} method to determine if more bits exist.
     *
     * </p>
     *
     * @return A value containing the next group of bits from the input;
     *      null when no more bits exist.
     *
     ***********************************************************************
     */
    private V getGroupedBits()
    {
        V result = null;
        final boolean debug = false;

        if (debug)
        {
            System.out.printf(
                "getGB(%d), iE=%b, iF=%b...\n",
                mStreamTransformer.getBitCountOutput(),
                mStreamTransformer.isEmpty(),
                mStreamTransformer.isFull());
        }
        while (!mStreamTransformer.isFull())
        {
            T inVal = mSupplier.get();
            if (null == inVal)
            {
                // ran out of supply?
                mInputIsEmpty = true;
                if (debug)
                {
                    System.out.println("    ...supply exhausted");
                }
                break;
            }
            mStreamTransformer.input(inVal);
        }
        if (mStreamTransformer.isFull())
        {
            result = mStreamTransformer.getValue();
        }
        if (debug)
        {
            System.out.printf(
                "...getGB()->'%s', iE=%b, iF=%b\n",
                ((null == result) ? "null" : result.toString()),
                mStreamTransformer.isEmpty(),
                mStreamTransformer.isFull());
        }
        return result;
    } /* getGroupedBits */

    /**
     * Gets a list of bit-groups of the current group size.
     *
     * <p><b>Note</b> that the returned list will contain fewer than
     * {@code listSize} members when {@link #isEmpty} returns true
     * either before or during the process.
     *
     * @param listSize number of values to place in the returned list.
     *
     * @return {@link List} containing the next {@code listSize} groups.
     *
     * @throws IllegalArgumentException When {@code listSize} is negative.
     *
     ***********************************************************************
     */
    public List<V> getList(int listSize)
        throws IllegalArgumentException
    {
        ArrayList<V> result = new ArrayList<>(listSize);

        for (int i = 0; (i < listSize) && !isEmpty(); ++i)
        {
            result.add(this.get());
        }
        return result;
    } /* getList */

    /**
     * Gets a list of bit-groups of the current group size using a different
     * group-type for the list members.
     *
     * <p><b>Note</b> that the returned list will contain fewer than
     * {@code listSize} members when {@link #isEmpty} returns true
     * either before or during the process.
     *
     * @param <U> Type of object returned in the resulting list.
     *
     * @param listSize number of values to place in the returned list.
     *
     * @param valConvertFunc {@link Function} to convert the values returned
     *      by {@link #get} inth the correct type values for the list.
     *
     * @return {@link List} containing the next {@code listSize} groups.
     *
     * @throws IllegalArgumentException When {@code listSize} is negative.
     *
     ***********************************************************************
     */
    public <U> List<U> getList(int listSize, Function<V,U> valConvertFunc)
    {
        ArrayList<U> result = new ArrayList<>(listSize);

        for (int i = 0; (i < listSize) && !isEmpty(); ++i)
        {
            result.add(valConvertFunc.apply(this.get()));
        }
        return result;
    } /* getList */

    /**
     * Gets the current number of bits in a returned group.
     *
     * @return The current number of bits in a returned group.
     *
     ***********************************************************************
     */
    public int getGroupSize()
    {
        return mGroupSize;
    } /* getGroupSize */

    /**
     * Gets the {@link BitStreamTransformer} being used as an input bit
     * buffer.
     *
     * @return The {@link BitStreamTransformer} being used as an input bit
     *      buffer.
     *
     ***********************************************************************
     */
    public BitStreamTransformer<T,V> getTransformBuff()
    {
        return mStreamTransformer;
    } /* getTransformBuff */

    /**
     * Sets the current number of bits in a returned group.
     *
     * @param newSize The new value for the number of bits in a group.
     *
     * @throws IllegalArgumentException When {@code newSize} is not
     *      greater than zero.
     *
     ***********************************************************************
     */
    public void setGroupSize(int newSize)
        throws IllegalArgumentException
    {
        mGroupSize = requireValidGroupSize(newSize);
    } /* setGroupSize */

    /**
     * Determines if no more bits exist to be gotten.
     *
     * When this returns true, the {@link #get} and {@link #getBitGroup}
     * methods will return null until something causes the "input supplier"
     * to stop returning null.  However, those methods will return null when
     * this is false, if the "input supply" is exhausted, but some input
     * bits still exist to be gotten.  When that occurs, changing the group
     * size to one and get bits until null is returned will allow the caller
     * to obtain all remaining bits.
     *
     * @return True if no more bits are available, false if at least one
     *      more bit is available.
     *
     * @see isBufferEmpty
     *
     ***********************************************************************
     */
    public boolean isEmpty()
    {
        return (mInputIsEmpty && isBufferEmpty());
    } /* isEmpty */

    /**
     * Determines if the group collection buffer is empty.
     *
     * When this returns true, it means that the {@link #get} and
     *
     * {@link #getBitGroup} methods will need to obtain more bits from the
     * input source.  Therefore, it does not guarantee that they will return
     * null.  However, this can be used to determine if some source bits are
     * still available after one of those methods returns null for a group
     * larger than one.  It is expected that this will return true when a
     * group of one is returned as null.
     *
     * @return True if no more bits are available, false if at least one
     *      more bit is available.
     *
     * @see isEmpty
     *
     ***********************************************************************
     */
    public boolean isBufferEmpty()
    {
        return mStreamTransformer.isEmpty();
    } /* isBufferEmpty */

    /**
     * Checks that the supplied {@code groupSize} is a valid value, throwing
     * an exception when it is not or returning it when it is valid.
     *
     * @param groupSize Number of bits to check.
     *
     * @return {@code groupSize} when it is valid.
     *
     * @throws IllegalArgumentException When {@code groupSize} is not valid.
     *
     ***********************************************************************
     */
    protected static int requireValidGroupSize(int groupSize)
        throws IllegalArgumentException
    {
        return requireValidBitCount("Bit-group-size", groupSize);
    }

    /**
     * Checks that the supplied {@code bitCnt} is a valid value, throwing
     * an exception when it is not or returning it when it is valid.
     *
     * @param name String identifying the value being checked.
     * @param bitCnt Number of bits to check.
     *
     * @return {@code bitCnt} when it is valid.
     *
     * @throws IllegalArgumentException When {@code bitCnt} is not valid.
     *
     ***********************************************************************
     */
    protected static int requireValidBitCount(String name, int bitCnt)
        throws IllegalArgumentException
    {
        if (0 >= bitCnt)
        {
            throw new IllegalArgumentException(
                name + " must be greater than zero");
        }
        return bitCnt;
    }

}
