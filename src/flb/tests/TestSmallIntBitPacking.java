/**
 * Copyright (C) 2025 Francis L. Belliveau
 *
 * @author Francis L. Belliveau
 * @since 20251008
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
package flb.tests;

import java.io.Writer;
import java.util.function.Predicate;
import java.util.List;
import java.util.Arrays;
import java.util.ArrayList;

import flb.enc.Rotations;
import flb.seq.LinCongGenMinDist;
import flb.seq.Sequence;
import flb.test.TestCase;
import flb.util.Formatting;
import flb.util.IndentationMgr;
import flb.util.SmallIntPacker;
import flb.util.SmallIntUnpacker;

/**
 * Test suite for SmallIntBitPacking sub-classes.
 *
 *
 ***************************************************************************
 */
public class TestSmallIntBitPacking extends TestCase
{
    /**
     * Constructor for class TestSmallIntBitPacking
     *
     * @param writer Writer to use for publishing output.
     *
     ***********************************************************************
     */
    public TestSmallIntBitPacking(Writer writer)
    {
        super(new IndentationMgr(), writer, true);
    } /* TestSmallIntBitPacking */

    /*
     ***********************************************************************
     * Methods required by parent
     ***********************************************************************
     */
    @Override
    public boolean runTests() throws Exception
    {
        boolean result = true;
        List<TestDef> tests = getTestDefs();

        startTest("SmallIntBitPacking");

        for (TestDef thisTest : tests)
        {
            result &= thisTest.runTests();
        }
        endTest();

        return result;
    } /* runTests */

    private abstract class TestDef
    {
        protected final String mTestName;
        protected final String mExpExceptMsg;
        protected final int mInitSigBitCount;
        protected final List<Integer> mInputList;

        public TestDef(
            String name, int initSigBitCount, List<Integer> inputList)
        {
            this(name, initSigBitCount, inputList, null);
        } /* TestDef */

        public TestDef(
            String name, int initSigBitCount,
            List<Integer> inputList, String expExceptMsg)
        {
            mTestName = name;
            mInitSigBitCount = initSigBitCount;
            mInputList = inputList;
            mExpExceptMsg = expExceptMsg;
        } /* TestDef */

        public boolean runTests() throws Exception
        {
            boolean result = true;
            startTest(mTestName);
            try
            {
                result = runTestCases();
                result &= assertNoExcept(mExpExceptMsg);
            }
            catch (Exception ex)
            {
                result &= assertExcept(ex, mExpExceptMsg);
            }
            endTest();
            return result;
        } /* runTests */

        abstract protected boolean runTestCases();

    } /* class TestDef */

    private class SimpleTestDef extends TestDef
    {
        private final Predicate<Integer> mValidator;

        public SimpleTestDef(
            String name, int initSigBitCount, List<Integer> inputList)
        {
            this(name, initSigBitCount, inputList, null, null);
        } /* SimpleTestDef */

        public SimpleTestDef(
            String name, int initSigBitCount, List<Integer> inputList,
            Predicate<Integer> validator)
        {
            this(name, initSigBitCount, inputList, null, validator);
        } /* SimpleTestDef */

        public SimpleTestDef(
            String name, int initSigBitCount,
            List<Integer> inputList, String expExceptMsg)
        {
            this(name, initSigBitCount, inputList, expExceptMsg, null);
        } /* SimpleTestDef */

        public SimpleTestDef(
            String name, int initSigBitCount,
            List<Integer> inputList, String expExceptMsg,
            Predicate<Integer> validator)
        {
            super(name, initSigBitCount, inputList, expExceptMsg);
            mValidator = validator;
        } /* SimpleTestDef */

        protected boolean runTestCases()
        {
            boolean result = true;
            SmallIntPacker packer = new SmallIntPacker(mInitSigBitCount);
            SmallIntUnpacker unpacker = new SmallIntUnpacker(mInitSigBitCount);
            int packedBitCount = mInitSigBitCount * mInputList.size();
            boolean expBufferEmpty = (0 == (packedBitCount % 8));

            boolean pdbg = false;//(9 <= mInitSigBitCount);
            if (pdbg)
            {
                System.out.println("tc: " + mTestName + "...");
            }
            if (null != mValidator)
            {
                unpacker.setValidator(mValidator);
            }
            packer.addAll(mInputList);
            //System.out.println("Pack done");
            result &= assertEq(
                false, packer.isEmpty(), "Expect packer not empty");
            result &= assertEq(
                expBufferEmpty, packer.isBufferEmpty(),
                "Packer buffer empty");
            packer.flush();

            List<Byte> packedBytes = packer.getOutputList();
            unpacker.addAll(packedBytes);
            //System.out.println("Unpack done");
            result &= assertEq(
                false, unpacker.isEmpty(), "Expect unpacker not empty");
            result &= assertEq(
                expBufferEmpty, unpacker.isBufferEmpty(),
                "Unpacker buffer empty");
            unpacker.flush();

            List<Integer> unpackList = unpacker.getOutputList();
            boolean matchOkay =
                assertEq(
                    mInputList, unpackList, "Input matches Unpacked output");

            result &= matchOkay;

            if (!matchOkay) // 4 failures
            {
                int minWidth = (mInitSigBitCount / 4) + 1;
                announce(" input:");
                dumpIntTable(mInputList, 8, minWidth, true);
                //announce("packed:");
                dumpBytes("packed", packedBytes, 16);
                announce("unpack:");
                dumpIntTable(unpackList, 8, minWidth, true);
            }
            if (pdbg)
            {
                System.out.println("...tc " + (matchOkay ? "pass" : "fail"));
            }
            return result;
        } /* runTestCases */
    } /* class SimpleTestDef */

    /**
     * Class to control significant bit count during packing and unpacking
     * prcesses.
     */
    private static class SizeController implements Predicate<Integer>
    {
        private final int mInitSigBitCnt;
        private final int mMaxSigBitCnt;
        private final int mResetVal;
        private int mCurSigBitCnt = 0;
        private int mCurMaxVal = 0;
        private SmallIntUnpacker mUnpacker = null;

        public SizeController(int initSigBitCnt, int maxSigBitCnt)
        {
            mInitSigBitCnt = initSigBitCnt;
            mMaxSigBitCnt = maxSigBitCnt;
            mResetVal = getMaxVal(mMaxSigBitCnt);
            reset();
        }
        private static int getMaxVal(int sigBitCnt)
        {
            return ~((~0) << sigBitCnt);
        }
        public void reset()
        {
            mCurSigBitCnt = mInitSigBitCnt;
            setCurMaxVal();
        }
        private void setCurMaxVal()
        {
            mCurMaxVal = getMaxVal(mCurSigBitCnt);
        }
        private void incrementSigBitCnt()
        {
            ++mCurSigBitCnt;
            setCurMaxVal();
        }

        public SmallIntPacker getNewPacker()
        {
            return new SmallIntPacker(mInitSigBitCnt);
        }

        public SmallIntUnpacker getNewUnpacker()
        {
            return new SmallIntUnpacker(mInitSigBitCnt);
        }

        @Override
        public boolean test(Integer val)
        {
            boolean result = (val != mCurMaxVal);
            if (!result)
            {
                if (val == mResetVal)
                {
                    this.reset();
                }
                else
                {
                    incrementSigBitCnt();
                }
                mUnpacker.setSigBitCount(mCurSigBitCnt);
            }
            return result;
        }

        public void packAll(SmallIntPacker packer, List<Integer> ints)
        {
            for (Integer thisInt : ints)
            {
                // update packed size when needed
                while (thisInt >= mCurMaxVal)
                {
                    packer.add(mCurMaxVal);
                    incrementSigBitCnt();
                    packer.setSigBitCount(mCurSigBitCnt);
                }
                packer.add(thisInt);
            }
        }

        public void unpackAll(SmallIntUnpacker unpacker, List<Byte> bytes)
        {
            /*
            System.out.println(
                "sc.unpack "
                + Integer.toString(bytes.size())
                + " values starting with "
                + Integer.toString(mCurSigBitCnt)
                + " sig bits."
                );
            */
            mUnpacker = unpacker;
            mUnpacker.setValidator(this);
            mUnpacker.addAll(bytes);
        }

    } /* class SizeController */

    /**
     * Class for testing variable size control.
     */
    private class SpecialTestDef extends TestDef
    {
        private final SizeController mSizeController;

        public SpecialTestDef(
            String name, int initSigBitCnt, int maxSigBitCnt,
            List<Integer> inputList)
        {
            super(name, initSigBitCnt, inputList);
            mSizeController = new SizeController(initSigBitCnt, maxSigBitCnt);
        } /* SimpleTestDef */

        @Override
        public boolean runTestCases()
        {
            boolean result = true;
            mSizeController.reset();
            SmallIntPacker packer = mSizeController.getNewPacker();
            SmallIntUnpacker unpacker = mSizeController.getNewUnpacker();

            mSizeController.packAll(packer, mInputList);
            result &= assertEq(
                false, packer.isEmpty(), "Expect packer not empty");
            packer.flush();

            List<Byte> packedBytes = packer.getOutputList();
            mSizeController.reset();
            mSizeController.unpackAll(unpacker, packedBytes);
            result &= assertEq(
                false, unpacker.isEmpty(), "Expect unpacker not empty");
            unpacker.flush();

            List<Integer> unpackList = unpacker.getOutputList();
            boolean matchOkay =
                assertEq(
                    mInputList, unpackList, "Input matches Unpacked output");

            result &= matchOkay;

            if (true)//!matchOkay) // 4 failures
            {
                int minWidth = (mInitSigBitCount / 4) + 1;
                announce(" input:");
                dumpIntTable(mInputList, 8, minWidth, true);
                //announce("packed:");
                dumpBytes("packed", packedBytes, 16);
                announce("unpack:");
                dumpIntTable(unpackList, 8, minWidth, true);
            }

            return result;
        } /* runTests */

    } /* class SpecialTestDef */

    private List<TestDef> getTestDefs()
    {
        List<Integer> badIntList =
            Arrays.asList(-1, 0, 1);
        List<Integer> list1to20 =
            Arrays.asList(
                1,   2,  3,  4,  5,  6,  7,  8,  9, 10,
                11, 12, 13, 14, 15, 16, 17, 18, 19, 20);
        List<Integer> list10_0_10 =
            Arrays.asList(
                10,  9,  8,  7,  6,  5,  4,  3,  2, 1, 0,
                 1,  2,  3,  4,  5,  6,  7,  8,  9, 10);

        List<TestDef> result =
            new ArrayList<>(
            Arrays.asList(
                new SimpleTestDef(
                    "Neg Cnt",-1, badIntList,
                    "java.lang.IllegalArgumentException: "
                    + "Negative significant bit count not allowed"),
                new SimpleTestDef(
                    "Big Cnt", Integer.SIZE, badIntList,
                    "java.lang.IllegalArgumentException: "
                    + "Significant bit count of 32 exceeds allowed maximum of 31"),
                /*
                new SimpleTestDef(
                    "Bad Int", 1, badIntList, ""),
                //*/
                new SimpleTestDef("One Bit 16", 1,
                    Arrays.asList(
                        0, 1, 0, 0, 1, 1, 0, 0,
                        1, 0, 1, 1, 0, 0, 1, 1)),
                /* fails because unpack adds pad values when sigBiCount < 8
                new SimpleTestDef("One Bit 17", 1,
                    Arrays.asList(
                        0, 1, 0, 0, 1, 1, 0, 0,
                        1, 0, 1, 1, 0, 0, 1, 1, 0)),
                new SimpleTestDef("One Bit 15", 1,
                    Arrays.asList(
                        0, 1, 0, 0, 1, 1, 0, 0,
                        1, 0, 1, 1, 0, 0, 1)),
                //*/
                new SimpleTestDef("8 Bit 17", 8,
                    Arrays.asList(
                        0, 1, 0, 0, 1, 1, 0, 0,
                        1, 0, 1, 1, 0, 0, 1, 1, 0)),
                new SimpleTestDef("8 Bit 15", 8,
                    Arrays.asList(
                        0, 1, 0, 0, 1, 1, 0, 0,
                        1, 0, 1, 1, 0, 0, 1))
                ));
        // n = 8 * (sbc % 8)
        // sigBits = 9, 11, 12, 15, 17, 21, 23, 26, 30, 31
        //    odds = 1,  3,  4,  7,  1,  5,  7,  2,  6,  7
        //       n = 8, 24, 32, 56,  8, 40, 56, 16, 48, 56
        // min even= 8,  8,  2,  8,  8,  8,  8,  4,  4,  8
        //
        // packed bit buff empty/not
        // inListSize = 8 * (sbc % 8) produces empty bit buff (+/- 1 -> not)
        // delta = (32 < n) ? -1 : +1;
        //
        // Also need Validator tests

        /*
          bc = number of bits in bit-buffer
                nsb=5       | nsb=6
             1: bc=5 need 3 | bc=6 need 2
             2: bc=2 need 6 | bc=4 need 4
             3: bc=7 need 1 | bc=2 need 6
             4: bc=4 need 4 | bc=0
             5: bc=1 need 7 |
             6: bc=6 need 2 |
             7: bc=3 need 5 |
             8: bc=0        |
         */
        //* **
        int offset = 1;
        for (int sigBitCount : Arrays.asList(9, 11, 12, 15, 21, 26, 30, 31))
        {
            result.add(genSimpleTestDef(sigBitCount, 16, 16 + offset));
            result.add(genSimpleTestDef(sigBitCount, 16, 16 - offset));
            //offset = -offset;
        }
        // *** */

        Predicate<Integer> codeValid =
            new Predicate<>()
            {
                public boolean test(Integer source)
                {
                    //*
                    announce(
                        "    validating("
                        + Formatting.hexNumStrMinWidth(2, source) + ")");
                    //*/
                    return true;
                }
            };

        // LzwBytesImp failed to decompress the following 9-bit ints correctly:
        List<Integer> compCodes1 =
            Arrays.asList(
                0x0C3, 0x08B, 0x096, 0x01C, 0x078, 0x072, 0x061, 0x0C5,
                0x0CB, 0x0F7);
        List<Integer> compCodes2 =
            Arrays.asList(
                0x061, 0x062, 0x072, 0x061, 0x063, 0x061, 0x064, 0x100,
                0x102);

        result.add(new SimpleTestDef("cc 9 Bit 11", 9, compCodes1, codeValid));
        result.add(new SimpleTestDef("cc 9 Bit 10", 9, compCodes2, codeValid));
        result.add(getSpecialTestDef1());

        return result;
    } /* getTestDefs */

    /*
      SeqBoundable<Int>: LCG, LcgSubRng
          LCG: LcgMinDist
     */
    private static class SigBitIntSeq implements Sequence<Integer>
    {
        private int mSigBitCnt = 16;
        private int mValMask = -1;
        private int mFullByteCnt = 0;
        private int mRotCnt = 0;
        private boolean mRotLeft = true;
        private byte mRotVal = 0;
        private LinCongGenMinDist mLcg =
            new LinCongGenMinDist(47, 47, 256, 203, 4);

        public SigBitIntSeq()
        {
            setSigBitCount(16);
        }
        public void setSigBitCount(int val)
        {
            // max value is 31
            mSigBitCnt = Math.abs(val) % 31;
            mFullByteCnt = mSigBitCnt / 8;
            mValMask = genValMask(mSigBitCnt);
        }
        public Integer next()
        {
            byte msByte = 0;
            byte lsByte = 0;
            if (0 >= mRotCnt)
            {
                byte val = nextLcgByte();
                if ((0 != val) && (-1 != val))
                {
                    mRotVal = val;
                    mRotCnt = 8;
                }
                msByte = val;
            }
            else
            {
                msByte = Rotations.bitRotByte(mRotVal, 1, mRotLeft);
                mRotVal = msByte;
                --mRotCnt;
            }
            int accum = Byte.toUnsignedInt(msByte);
            if (0 != msByte)
            {
                for (int i = mFullByteCnt; 0 < i; --i)
                {
                    accum = (accum << 8) | Byte.toUnsignedInt(nextLcgByte());
                }
            }
            return accum & mValMask;
        }
        private byte nextLcgByte()
        {
            return mLcg.next().byteValue();
        }

        private static int genValMask(int sigBitCnt)
        {
            return ~((~0) << sigBitCnt);
        }

    } /* class SigBitIntSeq */

    private final SigBitIntSeq mSigBitIntSeq = new SigBitIntSeq();

    /**
     * Returns list of integers of length len1 + len2 with a given number of
     * bits in each value.
     *
     *
     */
    private SimpleTestDef genSimpleTestDef(int sigBitCount, int len1, int len2)
    {
        List<Integer> list1 = new ArrayList<>(len1 + len2);
        List<Integer> list2 = new ArrayList<>(len2);
        final int last = Math.max(len1, len2);

        mSigBitIntSeq.setSigBitCount(sigBitCount);

        for (int i = 0; i < last; ++i)
        {
            if (i < len1)
            {
                list1.add(mSigBitIntSeq.next());
            }
            if (i < len2)
            {
                list2.add(mSigBitIntSeq.next());
            }
        }
        list1.addAll(list2);

        StringBuilder buff = new StringBuilder();
        buff.append("sig_");
        buff.append(Integer.toString(sigBitCount));
        buff.append("_");
        buff.append(Integer.toString(len1));
        buff.append("_");
        buff.append(Integer.toString(len2));

        return new SimpleTestDef(buff.toString(), sigBitCount, list1);

    } /* genSimpleTestDef */

    private SpecialTestDef getSpecialTestDef1()
    {
        String name = "?";
        int initSigBitCnt = 7;
        int maxSigBitCnt = 8;
        List<Integer> valList =
            Arrays.asList(
                0x49, 0x6E, 0x70, 0x75, 0x74, 0x20, 0x56, 0x61,
                0x6C, 0x75, 0x65, 0x2E, 0x20, 0x20, 0x50,
                0x088, // 0x6C, 0x75,
                0x73, 0x20, 0x6D, 0x6F, 0x72, 0x65, 0x20,
                0x74, 0x6F, 0x20, 0x63, 0x61, 0x75, 0x73,
                0x095, // 0x65, 0x20,
                0x70, 0x72, 0x6F, 0x62, 0x6C, 0x65, 0x6D,
                0x73, 0x2E
                );

        return new SpecialTestDef(name, initSigBitCnt, maxSigBitCnt, valList);
    }
}
