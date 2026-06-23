/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20250422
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

import flb.util.CrcByteAccum;

/**
 * This represents an {@link AbstractEncNextStep} transform that implements
 * the {@link ByteInsertInfoSource} interface in order to insert and extract
 * check-sum and/or CRC values into/from an encoded list of bytes.  This is
 * useful to detect both file corruption, and/or incorrect password.
 *
 * <p>
 *
 * The total number of bytes inserted is one more than the number of bytes
 * of check-sum plus the number of bytes of CRC being generated.
 *
 * </p><p>
 *
 * The {@link #encAsNotFirst} method iterates over the provided bytes to
 * obtain both a check-sum and CRC of requested size.  Both values are then
 * stored as member data to be inserted into the byte array by the
 * associated {@link EncStepByteInsert} instance.
 *
 * When the decode method of the associated {@link EncStepByteInsert}
 * instance is executed, that same member data is set when the 
 *
 * {@link #setExtractedBytes} method is called.
 *
 * Then the {@link #decAsNotLast} method can iterate over the provided bytes
 * to obtain both a check-sum and CRC of requested size and compare them to
 * the member data values.  A {@link EncTransformException} is thrown by the
 * decode step when the computed values do not match the extracted ones.
 *
 * </p><p>
 *
 *
 * The encoding script generator will need to:
 * </p>
 * <ul>
 *  <li>
 *    Either implement {@link CrcPatternSupplier} or contain a member that
 *    does.  This class can then be instantiated with just that as an
 *    argument.<br/>
 *    Potentially the "supplier" may use different patterns for each
 *    "size" depending on something like password information.
 *  </li>
 *  <li>
 *    Follow the instance of this class within the encoding script, by an
 *    instance of {@link EncStepByteInsert} with the instance of this step
 *    as its "byte source".
 *  </li>
 * </ul>
 * <p>
 *
 * Expected {@code EncMgr.encode()} process:
 * </p>
 * <ul>
 *  <li>
 *    Determine/set total byte count (CrcByteCount + ChecksumByteCount),
 *    likely based on document size.<br/>
 *    <b>Note</b> that {@link setTotalByteCount} must be used, <b>not</b>
 *    {@link setByteInsertionCount}, in order to ensure the correct number
 *    of bytes are used.
 *  </li>
 *  <li>
 *    Determine the desired size of the CRC, again likely based on document
 *    size, and set it.  <b>Note</b> that this call will use the given
 *    {@link CrcPatternSupplier} to determine the CRC-Pattern to use.<br/>
 *    See {@link #setCrcSize}
 *  </li>
 *  <li>Execute the process steps.</li>
 * </ul>
 * <p>
 *
 * Expected {@code EncMgr.decode()} process:
 * </p>
 * <ul>
 *  <li>
 *    The "script generator" must configure the {@link CrcPatternSupplier}
 *    exactly as is done for the {@code EncMgr.encode()} process.
 *  </li>
 *  <li>
 *    Nothing else should be needed since this instance should be configured
 *    properly by the {@link EncStepByteInsert} step when it executes.
 *  </li>
 * </ul>
 *
 ***************************************************************************
 */
public class EncStepCheckVals
    extends AbstractEncNextStep implements ByteInsertInfoSource
{
    // A max of 8 is temporary until parity, and/or CRC-64 is supported.
    // Adding a parity check will need to be done in a manner that is
    // backward compatible.
    /**
     * Maximum number of allowed "value" bytes is currently {@value}.
     *
     * This restriction exists because at most 4 bytes of check-sum and 4
     * bytes of CRC are currently supported.
     *
     * @see CrcByteAccum
     */
    public static final int MAX_ALLOWED_VALUE_BYTES = 8;
    private final CrcPatternSupplier mCrcPatternSupplier;
    private int mCrcPattern = 0;
    private int mCrcSize = 0;
    private int mChecksumSize = 0;
    private int mTotalByteCount = 0;
    private int mChecksumVal = 0;
    private int mCrcVal = 0;
    private List<Byte> mChecksumBytes = null;
    private List<Byte> mCrcBytes = null;

    /**
     * Constructor for class EncStepCheckVals whose "byte count" and CRC
     * pattern are determned by a {@link CrcPatternSupplier}.
     *
     * @param crcPatternSupplier {@link CrcPatternSupplier} to use for
     *      defining byte count and CRC parameters.
     *
     ***********************************************************************
     */
    public EncStepCheckVals(CrcPatternSupplier crcPatternSupplier)
    {
        super();
        mCrcPatternSupplier = crcPatternSupplier;
    } /* EncStepCheckVals */

    /* *
     * Constructor for class EncStepCheckVals.
     *
     * The crcPattern defines the number of bytes consumed by the CRC
     * portion of the check values.  Zero would mean no CRC is defined.
     *
     * @param crcPattern Pattern to use to drive the CRC value.
     *      See {@link CrcByteAccum} for details.
     *
     * @throws EncTransformException if pattern is zero.
     *
     ***********************************************************************
     * /
    public EncStepCheckVals(
        CrcPatternSupplier crcPatternSupplier, int crcPattern)
        throws EncTransformException
    {
        this(crcPatternSupplier);
        setCrcPattern(crcPattern);

    } /* EncStepCheckVals */

    /* *
     * Full parameter constructor for class EncStepCheckVals.
     *
     * The crcPattern defines the number of bytes consumed by the CRC
     * portion of the check values.  Zero would mean no CRC is defined.
     *
     * @param crcPattern Pattern to use to drive the CRC value.
     *      See {@link CrcByteAccum} for details.
     *
     * @param totalByteCount Total number of bytes that the "check values"
     *      should occupy (CrcByteCount + ChecksumByteCount).
     *
     * @throws EncTransformException if pattern is zero.
     *
     ***********************************************************************
     * /
    public EncStepCheckVals(
        CrcPatternSupplier crcPatternSupplier,
        int crcPattern,
        int totalByteCount)
        throws EncTransformException
    {
        this(crcPatternSupplier, crcPattern);
        mTotalByteCount = totalByteCount;
    } /* EncStepCheckVals */

    /**
     * Sets the pattern to be used for generating the CRC thus identifying
     * the number of bytes used for CRC any remainder therefore being used
     * for the check-sum.
     *
     * @param pattern Pattern value to use for generating the CRC.
     *
     * @throws IllegalArgumentException when pattern is zero.
     *
     * @throws EncTransformException when CRC-size has previously been set
     *      to something different that what the pattern requires.
     *
     * @deprecated by setCrcSize
     *
     ***********************************************************************
     */
    @Deprecated
    protected void setCrcPatternD(int pattern)
        throws IllegalArgumentException, EncTransformException
    {
        if (0 == pattern)
        {
            throw new IllegalArgumentException(
                "CRC generator pattern cannot be set to zero."
                );
        }
        int byteCnt = CrcByteAccum.patternByteCount(pattern);

        if (0 != mCrcSize)
        {
            if (byteCnt != mCrcSize)
            {
                throw new EncTransformException(
                    "CRC pattern size ("
                    + Integer.toString(byteCnt)
                    + ") does not match preset size of "
                    + Integer.toString(mCrcSize)
                    );
            }
        }
        mCrcSize = byteCnt;
        mCrcPattern = pattern;
    } /* setCrcPattern */

    /**
     * Sets the pattern to be used for generating the CRC, based on byte
     * count; any remainder from the total bytes are then used for the
     * check-sum.
     *
     * @param byteCnt number of CRC bytes to be generated.
     *
     * @throws IllegalArgumentException when the "supplier" returns a pattern
     *      that is zero.
     *
     * @throws EncTransformException when CRC-size has previously been set
     *      to something different that what the pattern requires.
     *
     ***********************************************************************
     */
    public void setCrcSize(int byteCnt)
        throws IllegalArgumentException, EncTransformException
    {
        assertCrcSizeOkay(byteCnt);

        if (0 >= byteCnt)
        {
            mCrcSize = 0;
            mCrcPattern = 0;
        }
        else
        {
            mCrcSize = byteCnt;
            mCrcPattern = mCrcPatternSupplier.getCrcPattern(mCrcSize);
            final int crcByteCnt = CrcByteAccum.patternByteCount(mCrcPattern);

            if (crcByteCnt != mCrcSize)
            {
                throw new EncTransformException(
                    "Supplied CRC pattern size ("
                    + Integer.toString(crcByteCnt)
                    + ") does not match preset size of "
                    + Integer.toString(mCrcSize)
                    );
            }
        }
    } /* setCrcSize */

    /**
     * Sets the total number of bytes for the check values
     * (CrcByteCount + ChecksumByteCount).
     *
     * @param totalByteCount Total number of bytes to use
     *      (CrcByteCount + ChecksumByteCount).
     *
     * @throws IllegalArgumentException when value is less than or equal to
     *      zero.
     *
     ***********************************************************************
     */
    public void setTotalByteCount(int totalByteCount)
    {
        if (0 >= totalByteCount)
        {
            throw new IllegalArgumentException(
                "Total-byte-count cannot be less than or equal to zero."
                );
        }
        mTotalByteCount = totalByteCount;
    }

    /** {@inheritDoc}
     */
    public List<Byte> encAsNotFirst(List<Byte> input)
        throws UnsupportedOperationException, EncTransformException
    {
        validateSizes();
        calcValues(input);
        return input;

    } /* encAsNotFirst */

    /** {@inheritDoc}
     */
    public List<Byte> decAsNotLast(List<Byte> input)
        throws UnsupportedOperationException, EncTransformException
    {
        validateSizes();
        calcValues(input);
        /*
        private List<Byte> mChecksumBytes = null;
        private List<Byte> mCrcBytes = null;
        public int  = 0;
        public int mCrcVal = 0;
        */
        if (null == mCrcBytes)
        {
            if (0 != mCrcSize)
            {
                throw new EncTransformException("CRC not extracted.");
            }
        }
        else if (!mCrcBytes.equals(intToByteList(mCrcVal, mCrcSize)))
        {
            throw new EncTransformException("CRC match failed.");
        }
        if (null == mChecksumBytes)
        {
            if (0 != mChecksumSize)
            {
                throw new EncTransformException("Checksum not extracted.");
            }
        }
        else if (
            !mChecksumBytes.equals(
                intToByteList(mChecksumVal, mChecksumSize)))
        {
            throw new EncTransformException("Checksum match failed.");
        }
        return input;

    } /* decAsNotLast */

    /** {@inheritDoc}
     */
    public boolean isCountInsertNeeded()
    {
        // always stored when not zero
        return (0 != getByteInsertionCount());
    } /* isCountInsertNeeded */

    /** {@inheritDoc}
     */
    public int getByteInsertionCount()
    {
        // need one extra for encoded sizes
        int result = (mTotalByteCount + 1);
        /*
        System.out.println(
            "  esCV.tbc=" + Integer.toString(mTotalByteCount)
            + ", bic=" + Integer.toString(result));
        //*/
        return result;
    } /* getByteInsertionCount */

    /** {@inheritDoc}
     */
    public List<Byte> getBytesToInsert()
        throws EncTransformException
    {
        List<Byte> result = new LinkedList<>();

        result.add(getEncodedSizes());
        result.addAll(intToByteList(mChecksumVal, mChecksumSize));
        result.addAll(intToByteList(mCrcVal, mCrcSize));

        return result;
    } /* getBytesToInsert */

    /** {@inheritDoc}
     */
    public void setByteInsertionCount(int val)
        throws EncTransformException
    {
        // must add one to allow for encoded counts
        final int maxAllowedInsert = MAX_ALLOWED_VALUE_BYTES + 1;
        final int minReqByteCount = 1 + ((0 == mCrcSize) ? 1 : mCrcSize);

        if (minReqByteCount > val)
        {
            throw new EncTransformException(
                "CheckVals byte-count cannot be less than "
                + Integer.toString(minReqByteCount));
        }
        if (maxAllowedInsert < val)
        {
            throw new EncTransformException(
                "CheckVals inserted byte-count cannot exceed "
                + Integer.toString(maxAllowedInsert));
        }
        // subtract 1 for encoded sizes
        mTotalByteCount = val - 1;

    } /* setByteInsertionCount */

    /** {@inheritDoc}
     */
    public void setExtractedBytes(List<Byte> byteList)
        throws EncTransformException
    {
        // split into multiple lists
        mChecksumBytes = new LinkedList<>();
        mCrcBytes = new LinkedList<>();
        int byteCnt = 0;

        for (Byte thisByte : byteList)
        {
            if (0 == byteCnt)
            {
                decodeAndSetSizes(thisByte);
            }
            else if (mChecksumBytes.size() < mChecksumSize)
            {
                mChecksumBytes.add(thisByte);
            }
            else if (mCrcBytes.size() < mCrcSize)
            {
                mCrcBytes.add(thisByte);
            }
            else
            {
                throw new EncTransformException(
                    "Extracted byte list longer than expected; "
                    + Integer.toString(byteList.size())
                    + " > "
                    + Integer.toString(getByteInsertionCount()));
            }
            ++byteCnt;
        }
    } /* setExtractedBytes */

    /*
     * CRC poly values:
     *   8:       0xA7 or       0xD5
     *  16:     0xA028 or     0xC867
     *  24:   0x864CFB or   0x800063
     *  32: 0x04C11DB7 or 0x1EDC6F41
     *  see: https://en.wikipedia.org/wiki/Cyclic_redundancy_check
     */
    private void calcValues(List<Byte> input)
        throws EncTransformException
    {
        if ((0 == mChecksumSize) && (0 == mCrcSize))
        {
            throw new EncTransformException("Zero Check-Size not allowed.");
        }
        if (0 < mChecksumSize)
        {
            int cksum = 0;

            for (Byte thisByte : input)
            {
                int thisVal = thisByte.toUnsignedInt(thisByte);
                cksum += thisVal;
            }
            mChecksumVal = cksum;
        }

        if (0 < mCrcSize)
        {
            CrcByteAccum crcAccum = new CrcByteAccum(mCrcPattern);
            crcAccum.accum(input);
            mCrcVal = crcAccum.getCrc();
        }
    } /* calcValues */

    private Byte getEncodedSizes()
        throws EncTransformException
    {
        Byte result = null;

        assertCrcSizeOkay(mCrcSize);
        assertChecksumSizeOkay(mChecksumSize);
        /*
         * Allocate low-order 4 bits to accept CRC size of 0..8 bytes.
         * Allocate next 3 bits for checksum size 0..4 bytes.
         * Last bit is flag indicating additional check is present.
         */
        result = (byte)((mChecksumSize << 4) | mCrcSize);

        return result;

    } /* getEncodedSizes */

    private void decodeAndSetSizes(byte encodedByte)
        throws EncTransformException
    {
        int crcSize = encodedByte & 0x0F;
        int checksumSize = (encodedByte >> 4) & 0x07;

        assertCrcSizeOkay(crcSize);
        assertChecksumSizeOkay(checksumSize);

        //mCrcSize = crcSize;
        mChecksumSize = checksumSize;
        setCrcSize(crcSize);
        // mOtherSize = mTotalByteCount - (mCrcSize + mChecksumSize);
    } /* decodeAndSetSizes */

    private void assertCrcSizeOkay(int theSize)
        throws EncTransformException
    {
        if (0 > theSize)
        {
            throw new EncTransformException(
                "CRC size cannot be negative");
        }
        else if (CrcByteAccum.MAX_CRC_BYTE_CNT < theSize)
        {
            throw new EncTransformException(
                "CRC size greater than max allowed "
                + Integer.toString(theSize)
                + " > "
                + Integer.toString(CrcByteAccum.MAX_CRC_BYTE_CNT));
        }
    } /* assertCrcSizeOkay */

    private void assertChecksumSizeOkay(int theSize)
        throws EncTransformException
    {
        if (0 > theSize)
        {
            throw new EncTransformException(
                "Checksum size cannot be negative");
        }
        else if (4 < theSize)
        {
            throw new EncTransformException(
                "Checksum size greater than max allowed "
                + Integer.toString(theSize)
                + " > 4");
        }
    } /* assertChecksumSizeOkay */

    private void validateSizes()
        throws EncTransformException
    {
        if (0 < mCrcSize)
        {
            if (0 >= mTotalByteCount)
            {
                mTotalByteCount = mCrcSize + mChecksumSize;
            }
        }
        if (0 >= mTotalByteCount)
        {
            throw new EncTransformException(
                "Total Check-Vals byte count must be greater than zero");
        }
        else
        {
            if (mTotalByteCount > mCrcSize)
            {
                mChecksumSize = mTotalByteCount - mCrcSize;
            }
        }
        /*
        System.out.println(
            "  esCV.vs: crcSz="
            + Integer.toString(mCrcSize)
            + ", chkSz="
            + Integer.toString(mChecksumSize)
            + ", tbc="
            + Integer.toString(mTotalByteCount));
        //*/
    } /* validateSizes */

    /**
     * Converts an integer into a {@link List} of {@link Byte} instances
     * ordered least significant byte first.
     *
     * @param intVal Integer value to be converted.
     * @param byteCount Number of bytes expected to be returned.
     *
     * @return {@link List} of {@link Byte} instances representing the
     *      given {@code intVal} ordered least significant byte first.
     *
     ***********************************************************************
     */
    public static List<Byte> intToByteList(int intVal, int byteCount)
    {
        LinkedList<Byte> result = new LinkedList<>();

        for (int i = 1; i <= byteCount; ++i)
        {
            byte thisByte = (byte)(intVal >>> ((byteCount - i) * 8));
            result.add(thisByte);
        }
        return result;
    } /* intToByteList */
}
