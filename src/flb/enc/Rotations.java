/**
 * Copyright (C) 2024 Francis L. Belliveau
 *
 * @author Francis L. Belliveau
 * @since 20240602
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

import java.util.List;
import java.util.Vector;

/**
 * Intertface providing static rotation methods.
 *
 *
 ***************************************************************************
 */
public interface Rotations
{
    /* *
     * Rotates an integer value a number of places.
     *
     * @param val Integer value to rotate.
     * @param places Number of bit-places to rotate.
     * @param valSize Number of bits in value to rotate.
     * @param isLeft Set true to rotate-left, false to go right.
     *
     ***********************************************************************
     * /
    private static int doRot(int val, int places, int valSize, boolean isLeft)
    {
        assertByteBitRotValid(places);

        final int baseMask = 0xff00 <<< (8 - places);
        final int shiftDist = valSize - places;
        int result = 0;

        if (isLeft)
        {
            int lostBits = (val & baseMask) >> shiftDist;
            result = (val <<< places) | lostBits;
        }
        else
        {
            int lostBits = (val & (baseMask >> shiftDist)) <<< shiftDist;
            result = (val >> places) | lostBits;
        }
        return result;
    } /* doRot */

    /**
     * Rotates a byte value a number of places.
     *
     * @param val Byte value to rotate.
     * @param places Number of bit-places to rotate.
     * @param isLeft Set true to rotate-left, false to go right.
     *
     * @return Byte containing the bits in the given {@code val} rotated as
     *      requested.
     *
     ***********************************************************************
     */
    public static byte bitRotByte(byte val, int places, boolean isLeft)
    {
        assertByteBitRotValid(places);

        final int byteMask = 0x00FF;
        final int intVal = ((int)val) & byteMask;
        int lShift = 0;
        int rShift = 0;

        if (isLeft)
        {
            lShift = places;
            rShift = 8 - places;
        }
        else
        {
            rShift = places;
            lShift = 8 - places;
        }
        int loBits = (intVal >> rShift) & byteMask;
        int hiBits = (intVal << lShift) & byteMask;
        byte result = (byte)(hiBits | loBits);

        return result;

    } /* bitRotByte */

    /**
     * Rotates a list of bytes a number of bit-places.
     *
     * Bits are shifted between each byte and its neighbors with last
     * and first being considered neighbors.
     *
     * @param byteList List of Bytes to rotate.
     * @param places Number of bit-places to rotate (0..7).
     * @param isLeft Set true to rotate-left, false to go right.
     *
     ***********************************************************************
     */
    public static void doBitRot(
        List<Byte> byteList, int places, boolean isLeft)
    {
        if (isLeft)
        {
            doBitRotLeft(byteList, places);
        }
        else
        {
            doBitRotRight(byteList, places);
        }
    } /* doBitRot */

    /**
     * Rotates a list of bytes a number of bit-places to the left.
     *
     * Bits are shifted between each byte and its neighbors with last
     * and first being considered neighbors.
     *
     * @param container List of bytes to rotate.
     * @param places Number of bit-places to rotate (0..7).
     *
     ***********************************************************************
     */
    public static void doBitRotLeft(
        List<Byte> container, int places)
    {
        assertByteBitRotValid(places);

        int lShift = places;
        int rShift = 8 - lShift;
        int last = (container.size() - 1);

        //byte valMask = (byte)(0x00FF >>> rShift);
        byte remMask = (byte)(0x00FF >>> rShift);
        byte firstRem = 0;
        byte newVal = 0;

        for (int i = 0; i < last; ++i)
        {
            byte curVal = container.get(i);
            byte nextVal = container.get(i + 1);

            if (0 == i)
            {
                firstRem = (byte)((curVal >>> rShift) & remMask);
            }
            newVal = (byte)((curVal << lShift)
                            | ((nextVal >>> rShift) & remMask));
            container.set(i, newVal);
        }
        newVal = (byte)((container.get(last) << lShift) | firstRem);
        container.set(last, newVal);

    } /* doBitRotLeft */

    /**
     * Rotates a list of bytes a number of bit-places to the right.
     *
     * Bits are shifted between each byte and its neighbors with last
     * and first being considered neighbors.
     *
     * @param container List of Bytes to rotate.
     * @param places Number of bit-places to rotate (0..7).
     *
     ***********************************************************************
     */
    public static void doBitRotRight(
        List<Byte> container, int places)
    {
        assertByteBitRotValid(places);

        int rShift = places;
        int lShift = 8 - rShift;

        byte valMask = (byte)(0x00FF >>> rShift);
        byte remMask = (byte)(0x00FF >>> lShift);
        byte newVal = 0;
        byte prevRem = 0;

        /*
        System.out.println(
            "doBitRot(" + Integer.toString(places) + "): "
            + " vm=" + jpw.tests.TestCase.byteToHexString(valMask, true)
            + " rm=" + jpw.tests.TestCase.byteToHexString(remMask, true)
            + "...");
        //*/
        for (int i = 0; i < container.size(); ++i)
        {
            byte curVal = container.get(i);
            byte remVal = (byte)((curVal & remMask) << lShift);

            newVal = (byte)(((curVal >>> rShift) & valMask) | prevRem);
            container.set(i, newVal);
            prevRem = remVal;
            /*
            System.out.println(
                "...cv=" + jpw.tests.TestCase.byteToHexString(curVal, true)
                + ", rv=" + jpw.tests.TestCase.byteToHexString(remVal, true)
                + ", nv=" + jpw.tests.TestCase.byteToHexString(newVal, true)
                + "...");
            //*/
        }
        /*
        System.out.print("...doBitRot(" + Integer.toString(places) + "): ");
        System.out.print(
            "pr=" + jpw.tests.TestCase.byteToHexString(prevRem, true));
        System.out.println("");
        //*/
        newVal = (byte)(container.get(0) | prevRem);
        container.set(0, newVal);

        //System.exit(1);
    } /* doBitRotRight */

    /**
     * Rotates a List of elements a number of entry-places (indexes).
     *
     * For example: rotate a list of 10 elements 3 places
     * <pre>{@code     Input   = 0123456789
     *    isLeft  = 3456789012
     *    !isLeft = 7890123456}</pre>
     *
     * @param container List of elements to rotate.
     * @param places Number of entry-places to rotate (0..size-1).
     * @param isLeft Set true to rotate-left, false to rotate-right.
     *
     * @param <E> Type of object in the list.
     *
     ***********************************************************************
     */
    public static <E> void doElementRot(
        List<E> container, int places, boolean isLeft)
    {
        /*
        System.out.println(
            "doEleRot(p=" + Integer.toString(places)
            + ", isL=" + (isLeft ? "T" : "R"));
        System.out.print("cont=");
        for (Byte ti : container)
        {
            System.out.print("  ");
            System.out.print(
                jpw.tests.TestCase.byteToHexString(ti.byteValue(), true));
        }
        System.out.println("...");
        //*/
        if (0 > places)
        {
            throw new IllegalArgumentException(
                "Rotation place-count " + Integer.toString(places)
                + " must be greater-than zero.");
        }
        int contSize = container.size();

        if (contSize <= places)
        {
            throw new IllegalArgumentException(
                "Rotation place-count " + Integer.toString(places)
                + " must be less-than size " + Integer.toString(contSize));
        }
        int leftCnt = 0;
        if (isLeft)
        {
            // shifting left moves [0:places-1] to end
            leftCnt = places;
        }
        else
        {
            // shifting right is same as shifting left (size - places)
            leftCnt = contSize - places;
        }
        //Vector<Byte> shiftedOut = new Vector<Byte>(places);
        Vector<E> shiftedOut = new Vector<E>(places);

        // First, copy off n left-most elements
        for (int i = 0; i < leftCnt; ++i)
        {
            shiftedOut.add(container.get(i));
        }
        // Next, move leftover (size-cnt) elements
        for (int i = 0, j = leftCnt; j < contSize; ++i, ++j)
        {
            container.set(i, container.get(j));
        }
        int fillStart = contSize - leftCnt;

        // Finally, put back those shifted-out
        for (int i = 0; i < shiftedOut.size(); ++i)
        {
            container.set((fillStart + i), shiftedOut.get(i));
        }
        /*
        System.out.print("...doEleRot(): ");
        for (Byte ti : container)
        {
            System.out.print("  ");
            System.out.print(
                jpw.tests.TestCase.byteToHexString(ti.byteValue(), true));
        }
        System.out.println("");
        //*/
    } /* doElementRot */

    /**
     * Throws an IllegalArgumentException when the number of bit-shift
     * places is outside the valid range of 1..7.
     *
     * @param places Number of bit-places to rotate (0..7).
     *
     ***********************************************************************
     */
    public static void assertByteBitRotValid(int places)
    {
        if (8 <= places)
        {
            throw new IllegalArgumentException(
                "Bit-rotation count (" + Integer.toString(places)
                + ") must be less than 8.");
        }
        else if (0 >= places)
        {
            throw new IllegalArgumentException(
                "Bit-rotation count (" + Integer.toString(places)
                + ") must be greater than zero and less than 8.");
        }
    } /* assertByteBitRotValid */

    /* *
     * Rotates an 8-byte value a number of places.
     *
     * @param val Integer value to rotate.
     * @param places Number of bit-places to rotate.
     * @param isLeft Set true to rotate-left, false to go right.
     *
     ***********************************************************************
     * /
    public static int rot8(int val, int places, boolean isLeft)
    {
        return doRot(val, places, (8 * 8), isLeft);
    } /* Rotations */

    /* *
     * Rotates a 7-byte value a number of places.
     *
     * @param val Integer value to rotate.
     * @param places Number of bit-places to rotate.
     * @param isLeft Set true to rotate-left, false to go right.
     *
     ***********************************************************************
     * /
    public static int rot7(int val, int places, boolean isLeft)
    {
        return doRot(val, places, (7 * 8), isLeft);
    } /* Rotations */

    /* *
     * Rotates a 6-byte value a number of places.
     *
     * @param val Integer value to rotate.
     * @param places Number of bit-places to rotate.
     * @param isLeft Set true to rotate-left, false to go right.
     *
     ***********************************************************************
     * /
    public static int rot6(int val, int places, boolean isLeft)
    {
        return doRot(val, places, (6 * 8), isLeft);
    } /* Rotations */

}
