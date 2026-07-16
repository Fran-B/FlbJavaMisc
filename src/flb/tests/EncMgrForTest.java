/**
 * @brief Define null implementation for Encoding manager.
 *
 * Copyright (C) 2025 Francis L. Belliveau
 *
 * @author Francis L. Belliveau
 * @since 20250414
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
package flb.tests;

import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

import flb.ascii.AsciiMethods;
import flb.ascii.RandomCharSeq;
import flb.compression.LzwBytes;
import flb.enc.AbstractEncMgr;
import flb.enc.AsciiSub;
import flb.enc.CrcPatternSupplier;
import flb.enc.EncScriptMgr;
import flb.enc.EncStepAsciiSub;
import flb.enc.EncStepBitRotate;
import flb.enc.EncStepByteInsert;
import flb.enc.EncStepCheckVals;
import flb.enc.EncStepLzwCompress;
import flb.enc.EncStepReorder;
import flb.enc.EncStepScrambleBitRotate;
import flb.enc.EncStepStringConvert;
import flb.enc.EncStepXor;
import flb.enc.EncTransformException;
import flb.enc.PrimeIntGenerator;
import flb.enc.ReorderFanEncStep;
import flb.enc.ReorderMixEncStep;

import flb.progressBars.ProgressIncrementer;

/**
 * Implementation for Encoding manager.
 *
 * Test version that ignores password and runs a hard-coded script based on
 * a test-version identifier.  Thus each type of step can be easily tested.
 *
 ***************************************************************************
 */
public class EncMgrForTest
    extends AbstractEncMgr implements CrcPatternSupplier
{
    private static final byte ENC_VER_ID = 0;
    private static int[] mCrcPatterns = {0x01D, 0x01021};
    /*
     * There are 6551 primes below 65600
     * Gen-Primes below 2^16 takes less than 30 milli-secs.
     * Gen-Primes below 2^24 takes almost 6 minutes
     */
    private static final List<Integer> PRIMES =
        PrimeIntGenerator.generatePrimes(1 << 20); // might use 22
    private final EncScriptMgr mEncScriptMgr = new EncScriptMgr();
    private AsciiSub mAsciiSub = null;
    private int mCrcPattIndex = 0;
    private byte mEncVer = 0;
    private boolean mNeedAscii = false;

    /**
     * Default constructor for class EncMgrForTest
     *
     * @throws EncTransformException when something goes wrong.
     *
     ***********************************************************************
     */
    public EncMgrForTest()
        throws EncTransformException
    {
        super(ENC_VER_ID);
    } /* EncMgrForTest */

    /**
     * Sets the enc level for testing.
     * @param val Value for the level.
     */
    public void setLevel(byte val)
    {
        System.out.println(" -- EncVer->" + Integer.toString(val));
        if (0 > val)
        {
            throw new RuntimeException("Test Enc-Level must be >= 0");
        }
        mEncVer = val;
    } /* setLevel */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    public String decrypt(
        List<Byte> fileContent, final String pwd, ProgressIncrementer progInc)
        throws EncTransformException, NullPointerException
    {
        setupEncInstances(null);
        setupEncScript();
        return mEncScriptMgr.decode(fileContent, progInc);

    } /* decrypt */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    public List<Byte> encrypt(
        String docStr,
        Set<Character> usedCtlChars,
        boolean isModified,
        final String pwd,
        ProgressIncrementer progInc)
        throws EncTransformException, NullPointerException
    {
        setupEncInstances(usedCtlChars);
        setupEncScript();
        if (mNeedAscii && !AsciiMethods.isValidAscii(docStr))
        {
            throw new EncTransformException(
                "Doc is not valid ASCII as required.");
        }
        return mEncScriptMgr.encode(docStr, progInc);

    } /* encrypt */

    private void setupEncInstances(Set<Character> usedCtlChars)
        throws EncTransformException
    {
        //if (null == mAsciiSub)
        {
            RandomCharSeq asciiCharSeq =
                new RandomCharSeq(PRIMES.get(33), 91, 5, true);
            mAsciiSub =
                new AsciiSub(asciiCharSeq, -1, true);
        }
        if (null != usedCtlChars)
        {
            mAsciiSub.setUsedCtrlChars(usedCtlChars);
        }
    } /* setupEncInstances */

    private void setupEncScript()
        throws EncTransformException
    {
        mEncScriptMgr.clear();
        mNeedAscii = false;
        //List<Byte> keyList = mPwdKeyMgr.getKey(1);

        switch (mEncVer)
        {
        case 0:
            setupEncScript_0();
            break;
        case 1:
            mEncScriptMgr.addEncStep(setupEncScript_1(false));
            break;
        case 2:
            mEncScriptMgr.addEncStep(setupEncScript_1(true));
            break;
        case 3:
        case 4:
        case 5:
        case 6:
        case 7:
        case 8:
        case 9:
        default:
            setupEncScript_3();
            break;
        }
    } /* setupEncScript */

    /**
     * Do nothing but convert between  string and bytes.
     */
    private void setupEncScript_0()
    {
        mEncScriptMgr.addEncStep(new EncStepStringConvert());
    } /* setupEncScript_0 */

    /**
     * Actually perform AsciiSub, and creates the needed Byte-Insert
     *
     * It turns out that the needed Byte-Insert needs to follow
     * LZW compression.  Therefore, it is returned for later addition.
     */
    private EncStepByteInsert setupEncScript_1(boolean doCompact)
    {
        EncStepAsciiSub.ListConversion asciiSubConvert =
            (doCompact
             ? EncStepAsciiSub.ListConversion.COMPACT_ASCII
             : EncStepAsciiSub.ListConversion.SIMPLE_CONVERT);

        EncStepAsciiSub asciiSubStep =
            new EncStepAsciiSub(mAsciiSub, asciiSubConvert);
        mEncScriptMgr.addEncStep(asciiSubStep);

        byte cfgByte = (byte)0x05A;
        List<Integer> distList =
            Arrays.asList(5, 997, 13, 791, 37, 573, 61, 329, 83, 157);

        return new EncStepByteInsert(cfgByte, asciiSubStep, distList);
    } /* setupEncScript_1 */

    /**
     * Do the majority of other step types.
     * <ul>
     *  <li>LZW-Compression</li>
     *  <li>Bit-Rotate(not bytes)</li>
     *  <li>XOR</li>
     *  <li>Reorder: Fan(5), Mix, Fan(6)</li>
     * </ul>
     *
     * @todo Remove LzwBytes.USE_SIZE_INC conditional when repaired.
     * @todo Also check test passes
     */
    protected void setupEncScript_3()
        throws EncTransformException
    {
        int remVer = mEncVer;
        final boolean doCompact = (3 != mEncVer);
        mNeedAscii = !doCompact;

        EncStepByteInsert byteInsert = setupEncScript_1(doCompact);

        int inCnt = (doCompact ? 8 : 7);
        int maxCode = (doCompact ? 12 : 11);
        mEncScriptMgr.addEncStep(
            new EncStepLzwCompress(new LzwBytes(inCnt, maxCode)));
        mEncScriptMgr.addEncStep(byteInsert);
        remVer -= 4;
        /*
        System.out.printf(
            "  ev=%d, rv=%d, dc=%b\n",
            mEncVer, remVer, doCompact
            );
        //*/

        if (0 < remVer) //5
        {
            mEncScriptMgr.addEncStep(new EncStepBitRotate(true, 3));
            --remVer;
        }
        if (0 < remVer) //6
        {
            Byte byteArray[] =
                {
                    Byte.valueOf((byte)0x055),
                    Byte.valueOf((byte)0x0A5),
                    Byte.valueOf((byte)0x06A),
                    Byte.valueOf((byte)0x0FF)
                };
            mEncScriptMgr.addEncStep(
                new EncStepXor(Arrays.asList(byteArray)));
            --remVer;
        }
        if (0 < remVer) //7
        {
            EncStepReorder reorderStep = new EncStepReorder();
            ReorderFanEncStep fanStep =
                new ReorderFanEncStep(Arrays.asList(3, 1, 4, 2, 0));
            reorderStep.addStep(fanStep);
            --remVer;

            if (0 < remVer) //8
            {
                ReorderMixEncStep mixStep =
                    new ReorderMixEncStep(
                        Arrays.asList(31, 51, 143, 13, 101), 5);
                reorderStep.addStep(mixStep);
                --remVer;
            }
            if (0 < remVer) //9
            {
                fanStep =
                    new ReorderFanEncStep(Arrays.asList(4, 2, 5, 3, 1, 0));
                reorderStep.addStep(fanStep);
                --remVer;
            }
            mEncScriptMgr.addEncStep(reorderStep);
        }
        if (0 < remVer) //10...
        {
            int crcSize = 0;
            int chkSize = 0;

            switch(remVer)
            {
            case 1:
                crcSize = 1;
                chkSize = 0;
                break;
            case 2:
                crcSize = 0;
                chkSize = 1;
                break;
            case 3:
                crcSize = 1;
                chkSize = 1;
                break;
            case 4:
                crcSize = 1;
                chkSize = 2;
                break;
            case 5:
                crcSize = 2;
                chkSize = 0;
                break;
            case 6:
                crcSize = 2;
                chkSize = 1;
                break;
            case 7:
                crcSize = 2;
                chkSize = 2;
                break;
            case 8:
            default:
                crcSize = 2;
                chkSize = 3;
                break;
            }
            remVer -= 8;
            int totalByteCount = crcSize + chkSize;

            /*
            System.out.printf(
                "    %d: CRC(%d, %d)\n",
                remVer, crcSize, chkSize);
            //*/
            EncStepCheckVals checkStep = new EncStepCheckVals(this);
            mEncScriptMgr.addEncStep(checkStep);

            mCrcPattIndex = (crcSize - 1);

            // vary config order also
            if (0 != (mEncVer & 0x01))
            {
                checkStep.setTotalByteCount(totalByteCount);
                //if (0 < crcSize)
                //{
                //    checkStep.setCrcPattern(getCrcPattern(crcSize));
                //}
                checkStep.setCrcSize(crcSize);
            }
            else
            {
                checkStep.setCrcSize(crcSize);
                //if (0 < crcSize)
                //{
                //    checkStep.setCrcPattern(getCrcPattern(crcSize));
                //}
                checkStep.setTotalByteCount(totalByteCount);
            }

            byte cfgByte = (byte)0x0A5;
            List<Integer> distList =
                Arrays.asList(159, 7, 999, 15, 793, 39, 575, 63, 331, 85);

            mEncScriptMgr.addEncStep(
                new EncStepByteInsert(cfgByte, checkStep, distList));

        }
        if (0 < remVer) // && 17
        {
            //System.out.println("    post CRC");
            List<Byte> bitCounts =
                Arrays.asList(
                    Byte.valueOf((byte)1),
                    Byte.valueOf((byte)3),
                    Byte.valueOf((byte)7),
                    Byte.valueOf((byte)11),
                    Byte.valueOf((byte)20),
                    Byte.valueOf((byte)18)
                    );
            List<Integer> l1 =
                Arrays.asList(324,  9,  7,  3,  8,  5, 11, 2, 6);
            List<Integer> l2 =
                new LinkedList<>(
                    Arrays.asList(314, 9, 17,  3, 18,  5, 21, 2));
            List<Integer> l3 =
                Arrays.asList(304, 19,  7, 13,  8, 15, 11, 6);
            List<Integer> l4 =
                Arrays.asList(404, 29,  17, 3,  28, 5, 31, 16);
            List<List<Integer>> offsets =
                new LinkedList<>(Arrays.asList(l1, l2, l3));
            boolean leftFirst = false;
            --remVer;

            if (0 == remVer)
            {
                leftFirst = true;
                l2.add(17);
            }
            else
            {
                l2.add(18);
                offsets.add(l4);
                --remVer;
            }
            mEncScriptMgr.addEncStep(
                new EncStepScrambleBitRotate(bitCounts, offsets, leftFirst));
        }
        if (0 < remVer)
        {
            System.out.println(
                "  EncVer " + Integer.toString(mEncVer) + " same as prev.");
        }
        /*
        // Add more reorder(mix,fan,mix) and rotate
        if (0 < remVer)
        {
            //EncStepReorder reorderStep = new EncStep();
            //mEncScriptMgr.addEncStep(reorderStep);
        }
        else
        {
            throw new EncTransformException(
                "Enc test " + Integer.toString(mEncVer)
                + " not yet implemented");
        }
        */
    } /* setupEncScript_3 */

    public int getCrcPattern(int crcByteCount)
        throws EncTransformException
    {
        if ((0 >= crcByteCount) || (mCrcPatterns.length < crcByteCount))
        {
            throw new EncTransformException(
                "Invalid CRC byte count " + Integer.toString(crcByteCount));
        }
        return mCrcPatterns[crcByteCount - 1];

    } /* getCrcPattern */

    /*
     * Earliest form of encryption is "symbol replacememt" dating back as
     * far as 1900 BC.  That can generally be cracked using "frequency
     * analysis", but a "polymorphic cypher" version can be used to thwart
     * that cracking method.  Various polymorphic schemes continued to be as
     * recently as WW-II.
     *
     * Modern schemes divide the bits being encrypted into portions and then
     * "scramble" them in some manner.  NIST uses the "Rijndael" schemem
     * even though the public-domain "Serpent" scheme is often judged as
     * more secure.  The main reason for the choice is that Serpent is more
     * difficult to implement.
     *
     * From https://en.wikipedia.org/wiki/Serpent_(cipher)
     *
     * Like other AES submissions, Serpent has a block size of 128 bits and
     * supports a key size of 128, 192, or 256 bits.[4] The cipher is a
     * 32-round substitution–permutation network operating on a block of
     * four 32-bit words. Each round applies one of eight 4-bit to 4-bit
     * S-boxes 32 times in parallel.
     */
}
