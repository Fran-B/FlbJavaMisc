/**
 *
 * Copyright (C) 2026 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20260122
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

import java.util.ArrayList;
import java.util.List;
import java.util.Iterator;

import flb.function.ByteFunction;

/**
 * Interface containing various ststic methods for dealing with bytes,
 * collections thereof, etc.
 *
 * <p>
 *
 * The built-in {@link java.util.Arrays} class contains an asList() method
 * that is useful for converting arrays of objects into a list of those
 * objects; the {@link List} interface also contains some "of()" methods that
 * do the same thing.  However, those methods do not work for an array of
 * primitive values.  The {@link #asList} method provided here does
 * that while returning a modifiable list.  Also provided are some
 * "appendTo()" and "Sequence" methods that expand upon that functionality.
 *
 * </p>
 *
 ***************************************************************************
 */
public interface Bytes
{
    /**
     * Function for converting a primitive byte value into an instance of
     * Byte.
     */
    public static ByteFunction<Byte> byteToByteObj =
        b -> Byte.valueOf(b);
    /**
     * Function for converting a primitive signed byte value into an
     * instance of Integer.
     */
    public static ByteFunction<Integer> sByteToIntObj =
        b -> Integer.valueOf(Integer.valueOf((int)b));
    /**
     * Function for converting a primitive byte unsigned value into an
     * instance of Integer.
     */
    public static ByteFunction<Integer> uByteToIntObj =
        b -> Integer.valueOf(Integer.valueOf(Byte.toUnsignedInt(b)));

    /**
     * Converts an array of primitive byte values into a list of Byte
     * instances.
     *
     * @param vals Array of byte values that the given list should contain.
     * @return List of Byte instances containing the given values.
     *
     ***********************************************************************
     */
    public static List<Byte> asList(byte... vals)
    {
        return appendTo(new ArrayList<Byte>(vals.length), vals);
    } /* asList */

    /**
     * Creates a list of Byte instances in sequence from "first" to "last"
     * inclusive.  Therefore, the list will not be empty.
     *
     * @param first Value for the first element in the list.
     * @param last Value for the last element in the list.
     * @return List of Byte instances containing the given value sequence.
     *
     ***********************************************************************
     */
    public static List<Byte> createSequenceList(byte first, byte last)
    {
        /* Size math proof
         * | F | L | L-F | S
         * |---+---+-----+---
         * | 0 | 0 |  0  | 1
         * | 1 | 1 |  0  | 1
         * |-1 | 1 |  2  | 3
         * | 1 |-1 |  2  | 3
         * | 5 | 10|  5  | 6
         * |-5 |-10| -5  | 6
         * |-10|-5 |  5  | 6
         */
        int size = 1 + Math.abs(last - first);

        return appendSequence(new ArrayList<Byte>(size), first, last);
    } /* createSequenceList */

    /**
     * Appends the values from a primitive byte array to a given list of
     * bytes and returns that list.
     *
     * <p>
     *
     * The return value can be ignored when it is not needed.  However,
     * it does help simplify return statements like:
     * 
     * </p>
     * <pre>{@code    return appendTo(new ArrayList<Byte>(myArray.length), myArray);}</pre>
     *
     * @param destList List of Byte instances that argument values should be
     *      appended to.
     * @param vals Array of byte values to append.
     *
     * @return destList with argument values appended.
     *
     * @throws NullPointerException when destList is null.
     *
     ***********************************************************************
     */
    public static List<Byte> appendTo(List<Byte> destList, byte... vals)
        throws NullPointerException
    {
        return appendTo(destList, byteToByteObj, vals);
    } /* appendTo */

    /**
     * Appends the values of a primitive byte array to a given list and
     * returns that list.
     *
     * <p>
     *
     * The return value can be ignored when it is not needed.  However,
     * it does help simplify return statements like:
     * 
     * </p>
     * <pre>{@code    return appendTo(new ArrayList<Integer>(myArray.length), Bytes.uByteToIntObj, myArray);}</pre>
     *
     * @param <T> Type of members in the list.
     *
     * @param destList List of Byte instances that argument values should be
     *      appended to.
     * @param func {@link ByteFunction} that returns T to apply to each value.
     * @param vals Array of byte values to append.
     *
     * @return destList with argument values appended.
     *
     * @throws NullPointerException when destList is null.
     *
     ***********************************************************************
     */
    public static <T> List<T> appendTo(
        List<T> destList, ByteFunction<T> func, byte... vals)
        throws NullPointerException
    {
        for (byte v : vals)
        {
            destList.add(func.apply(v));
        }
        return destList;
    } /* appendTo */

    /**
     * Creates a list of Byte instances in sequence from "first" to "last"
     * inclusive and appends it to the given list.  Therefore, the list will
     * grow by at least one.
     *
     * @param destList List of Byte instances that argument values should be
     *      appended to.
     * @param first Value for the first element in the list.
     * @param last Value for the last element in the list.
     * @return List of Byte instances containing the given value sequence.
     * @throws NullPointerException when destList is null.
     *
     ***********************************************************************
     */
    public static List<Byte> appendSequence(
        List<Byte> destList, byte first, byte last)
        throws NullPointerException
    {
        return appendSequence(destList, first, last, byteToByteObj);
    } /* appendSequence */

    /**
     * Creates a list of Byte instances in sequence from "first" to "last"
     * inclusive and appends it to the given list.  Therefore, the list will
     * grow by at least one.
     *
     * <p>
     *
     * <b>Note</b> that func provides the option to expand each byte value
     * as either a signed or unsigned value.
     *
     * </p>
     *
     * @param destList List of that sequence values should be appended to.
     * @param first Value for the first element in the list.
     * @param last Value for the last element in the list.
     * @param func {@link ByteFunction} that returns the List member type.
     *
     * @param <T> Type of elements in the destList.
     *
     * @return destList with the given value sequence appended.
     * @throws NullPointerException when destList is null.
     *
     ***********************************************************************
     */
    public static <T> List<T> appendSequence(
        List<T> destList, byte first, byte last, ByteFunction<T> func)
        throws NullPointerException
    {
        byte inc = (byte)((first > last) ? -1 : 1);

        for (byte v = first ; v <= last; v += inc)
        {
            destList.add(func.apply(v));
        }
        return destList;
    } /* appendSequence */
}
