/**
 * @brief Define tests for rotation methods.
 *
 * Copyright (C) 2024 Francis L. Belliveau
 *
 * @author Francis L. Belliveau
 * @since 20240919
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
import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;

import flb.enc.Rotations;
import flb.test.TestCase;
import flb.util.IndentationMgr;

/**
 * Tests for rotation methods.
 *
 *  CF = 1100 1111
 *  >>>1 = 0110 0111 r=1
 *
 ***************************************************************************
 */
public class RotTest extends TestCase
{
    //private final IndentationMgr mIndentMgr = new IndentationMgr();
    private int mCaseNum = 0;

    /**
     * Default constructor for class RotTest
     *
     *
     ***********************************************************************
     */
    public RotTest()
    {
        super(new IndentationMgr());
        mVerbose = true;
    } /* RotTest */

    public RotTest(Writer writer)
    {
        super(new IndentationMgr(), writer);
        mVerbose = false;
    } /* RotTest */

    private List<Byte> genByteList(byte ... vals)
    {
        ArrayList<Byte> result = new ArrayList<Byte>(vals.length);

        for (int i = 0; vals.length > i; ++i)
        {
            result.add(vals[i]);
        }
        return result;
    } /* genByteList */

    /*
     ***********************************************************************
     * Method(s) required by parent
     ***********************************************************************
     */
    @Override
    public boolean runTests() throws Exception
    {
        boolean result = true;
        List<Byte> input_1 =
            genByteList(
                //Input
                //   0000 0001  1010 0101  0111 0111  0011 1100  1100 1111
                    (byte)0x01,(byte)0xA5,(byte)0x77,(byte)0x3C,(byte)0xCF);
        List<List<Byte>> expBRL_1 =
            Arrays.asList
            (
                genByteList(
                //1  0000 0011  0100 1010  1110 1110  0111 1001  1001 1110
                    (byte)0x03,(byte)0x4A,(byte)0xEE,(byte)0x79,(byte)0x9E),
                genByteList(
                //2  0000 0110  1001 0101  1101 1100  1111 0011  0011 1100
                    (byte)0x06,(byte)0x95,(byte)0xDC,(byte)0xF3,(byte)0x3C),
                genByteList(
                //3  0000 1101  0010 1011  1011 1001  1110 0110  0111 1000
                    (byte)0x0D,(byte)0x2B,(byte)0xB9,(byte)0xE6,(byte)0x78),
                genByteList(
                //4  0001 1010  0101 0111  0111 0011  1100 1100  1111 0000
                    (byte)0x1A,(byte)0x57,(byte)0x73,(byte)0xCC,(byte)0xF0),
                genByteList(
                //5  0011 0100  1010 1110  1110 0111  1001 1001  1110 0000
                    (byte)0x34,(byte)0xAE,(byte)0xE7,(byte)0x99,(byte)0xE0),
                genByteList(
                //6  0110 1001  0101 1101  1100 1111  0011 0011  1100 0000
                    (byte)0x69,(byte)0x5D,(byte)0xCF,(byte)0x33,(byte)0xC0),
                genByteList(
                //7  1101 0010  1011 1011  1001 1110  0110 0111  1000 0000
                    (byte)0xD2,(byte)0xBB,(byte)0x9E,(byte)0x67,(byte)0x80),
                genByteList(
                //8  1010 0101  0111 0111  0011 1100  1100 1111  0000 0001
                    (byte)0xA5,(byte)0x77,(byte)0x3C,(byte)0xCF,(byte)0x01)
             );
        List<List<Byte>> expBRR_1 =
            Arrays.asList
            //I      0000 0001  1010 0101  0111 0111  0011 1100  1100 1111
            (
                genByteList(
                //1  1000 0000  1101 0010  1011 1011  1001 1110  0110 0111
                    (byte)0x80,(byte)0xD2,(byte)0xBB,(byte)0x9E,(byte)0x67),
                genByteList(
                //2  1100 0000  0110 1001  0101 1101  1100 1111  0011 0011
                    (byte)0xC0,(byte)0x69,(byte)0x5D,(byte)0xCF,(byte)0x33),
                genByteList(
                //3  1110 0000  0011 0100  1010 1110  1110 0111  1001 1001
                    (byte)0xE0,(byte)0x34,(byte)0xAE,(byte)0xE7,(byte)0x99),
                genByteList(
                //4  1111 0000  0001 1010  0101 0111  0111 0011  1100 1100
                    (byte)0xF0,(byte)0x1A,(byte)0x57,(byte)0x73,(byte)0xCC),
                genByteList(
                //5  0111 1000  0000 1101  0010 1011  1011 1001  1110 0110
                    (byte)0x78,(byte)0x0D,(byte)0x2B,(byte)0xB9,(byte)0xE6),
                genByteList(
                //6  0011 1100  0000 0110  1001 0101  1101 1100  1111 0011
                    (byte)0x3C,(byte)0x06,(byte)0x95,(byte)0xDC,(byte)0xF3),
                genByteList(
                //7  1001 1110  0000 0011  0100 1010  1110 1110  0111 1001
                    (byte)0x9E,(byte)0x03,(byte)0x4A,(byte)0xEE,(byte)0x79),
                genByteList(
                //8  1100 1111  0000 0001  1010 0101  0111 0111  0011 1100
                    (byte)0xCF,(byte)0x01,(byte)0xA5,(byte)0x77,(byte)0X3C)
            );
        List<List<Byte>> expERL_1 =
            //I     (byte)0x01,(byte)0xA5,(byte)0x77,(byte)0x3C,(byte)0xCF);
            Arrays.asList
            (
                genByteList(
                    (byte)0xA5,(byte)0x77,(byte)0x3C,(byte)0xCF,(byte)0x01),
                genByteList(
                    (byte)0x77,(byte)0x3C,(byte)0xCF,(byte)0x01,(byte)0xA5),
                genByteList(
                    (byte)0x3C,(byte)0xCF,(byte)0x01,(byte)0xA5,(byte)0x77),
                genByteList(
                    (byte)0xCF,(byte)0x01,(byte)0xA5,(byte)0x77,(byte)0x3C)
            );
        List<List<Byte>> expERR_1 =
            //I     0000 0001 1010 0101 0111 0111 0011 1100 1100 1111
            Arrays.asList
            (
                genByteList(
                    (byte)0xCF,(byte)0x01,(byte)0xA5,(byte)0x77,(byte)0x3C),
                genByteList(
                    (byte)0x3C,(byte)0xCF,(byte)0x01,(byte)0xA5,(byte)0x77),
                genByteList(
                    (byte)0x77,(byte)0x3C,(byte)0xCF,(byte)0x01,(byte)0xA5),
                genByteList(
                    (byte)0xA5,(byte)0x77,(byte)0x3C,(byte)0xCF,(byte)0x01)
            );


        /*
        RotTestCaseDef(
            inputList_1, expBRL_1, expBRR_1, expERL_1, expERR_1);

            //I     0000 0001 1010 0101 0111 0111 0011 1100 1100 1111
            //ExpBRR[]
            new List<Byte>[]
            {
                Arrays.asList(
                //1 1000 0000 1101 0010 1011 1011 1001 1110 0110 0111
                   new Byte(0x80), new Byte(0xD2), new Byte(0xBB), new Byte(0x9E), new Byte(0x67)),
                Arrays.asList(
                //2 1100 0000 0110 1001 0101 1101 1100 1111 0011 0011
                   new Byte(0xC0), new Byte(0x69), new Byte(0x5D), new Byte(0xCF), new Byte(0x33)),
                Arrays.asList(
                //3 1110 0000 0011 0100 1010 1110 1110 0111 1001 1001
                   new Byte(0xE0), new Byte(0x34), new Byte(0xAE), new Byte(0xE7), new Byte(0x99)),
                Arrays.asList(
                //4 1111 0000 0001 1010 0101 0111 0111 0011 1100 1100
                   new Byte(0xF0), new Byte(0x1A), new Byte(0x57), new Byte(0x73), new Byte(0xCC)),
                Arrays.asList(
                //5 0111 1000 0000 1101 0010 1011 1011 1001 1110 0110
                   new Byte(0x78), new Byte(0x0D), new Byte(0x2B), new Byte(0xB9), new Byte(0xE6)),
                Arrays.asList(
                //6 0011 1100 0000 0110 1001 0101 1101 1100 1111 0011
                   new Byte(0x3C), new Byte(0x06), new Byte(0x95), new Byte(0xDC), new Byte(0xF3)),
                Arrays.asList(
                //7 1001 1110 0000 0011 0100 1010 1110 1110 0111 1001
                   new Byte(0x9E), new Byte(0x03), new Byte(0x4A), new Byte(0xEE), new Byte(0x79)),
                Arrays.asList(
                //8 1100 1111 0000 0001 1010 0101 0111 0111 0011 1100
                   new Byte(0xCF), new Byte(0x01), new Byte(0xA5), new Byte(0x77), new Byte(0x3C))
            },

            //ExpERL[]
            new List<Byte>[]
            {
                Arrays.asList(0xA5, 0x77, 0x3C, 0xCF, 0x01),
                Arrays.asList(0x77, 0x3C, 0xCF, 0x01, 0xA5),
                Arrays.asList(0x3C, 0xCF, 0x01, 0xA5, 0x77),
                Arrays.asList(0xCF, 0x01, 0xA5, 0x77, 0x3C),
            },
            //ExpERR[]
            new List<Byte>[]
            {
                Arrays.asList(0xCF, 0x01, 0xA5, 0x77, 0x3C),
                Arrays.asList(0x3C, 0xCF, 0x01, 0xA5, 0x77),
                Arrays.asList(0x77, 0x3C, 0xCF, 0x01, 0xA5),
                Arrays.asList(0xA5, 0x77, 0x3C, 0xCF, 0x01),
            })
    };

        */
        RotTestCaseDef tc1 =
            new RotTestCaseDef(
                input_1, expBRL_1, expBRR_1, expERL_1, expERR_1);
        startTest("ROT Tests");

        result = result && execTestCase(tc1);
        result = result && execByteRotTestCases();

        endTest();
        /*
        announce("Made " + Integer.toString(mAssertCnt)
                 + " assertions with " + Integer.toString(mFailCnt)
                 + " failures");
        */
        return result;

    } /* runTests */

    private class RotTestCaseDef
    {
        public List<Byte> mInputList;
        public List<List<Byte>> mExpBitRotL;
        public List<List<Byte>> mExpBitRotR;
        public List<List<Byte>> mExpEleRotL;
        public List<List<Byte>> mExpEleRotR;

        public RotTestCaseDef(
            List<Byte> inputList,
            List<List<Byte>> expBitRotL,
            List<List<Byte>> expBitRotR,
            List<List<Byte>> expEleRotL,
            List<List<Byte>> expEleRotR
            )
        {
            mInputList = inputList;
            mExpBitRotL = expBitRotL;
            mExpBitRotR = expBitRotR;
            mExpEleRotL = expEleRotL;
            mExpEleRotR = expEleRotR;
        }
    }

    private boolean execTestCase(final RotTestCaseDef testInfo)
    {
        startTest("Test-Case " + Integer.toString(mCaseNum++));

        boolean result = true;
        boolean isInputDumped = false;
        //mVerbose = true;

        if (mVerbose)
        {
            dumpBytes("input:", testInfo.mInputList);
            isInputDumped = true;
        }

        String testName = "BitRotTests";
        startTest(testName);//8
        for (int rot = 1; 8 > rot; ++rot)
        {
            String rotStr = "P=" + Integer.toString(rot);
            List<Byte> valLeft = new ArrayList<Byte>(testInfo.mInputList);
            List<Byte> valRght = new ArrayList<Byte>(testInfo.mInputList);

            for (int i = rot - 1; testInfo.mExpBitRotL.size() > i; i += rot)
            {
                String tcName = rotStr + "-" + Integer.toString(i);
                List<Byte> expLeft = testInfo.mExpBitRotL.get(i);
                List<Byte> expRght = testInfo.mExpBitRotR.get(i);

                Rotations.doBitRot(valLeft, rot, true);
                Rotations.doBitRot(valRght, rot, false);

                boolean passL = assertEq(valLeft, expLeft, tcName + "-Left");
                boolean passR = assertEq(valRght, expRght, tcName + "-Right");

                if ((!(passL && passR)) && !isInputDumped)
                {
                    dumpBytes("input:", testInfo.mInputList);
                    isInputDumped = true;
                }
                if (mVerbose || !passL)
                {
                    dumpBytes("result-RL", valLeft);
                    dumpBytes("expect-RL", expLeft);
                }
                if (mVerbose || !passR)
                {
                    dumpBytes("result-RR", valRght);
                    dumpBytes("expect-RR", expRght);
                }
                valLeft = new ArrayList<Byte>(expLeft);
                valRght = new ArrayList<Byte>(expRght);
            }
        }
        endTest();
        isInputDumped = false;

        testName = "EleRotTests";
        startTest(testName);
        int maxRot = 8;

        for (int rot = 1; maxRot > rot; ++rot)
        {
            String rotStr = "P=" + Integer.toString(rot);
            List<Byte> valLeft = new ArrayList<Byte>(testInfo.mInputList);
            List<Byte> valRght = new ArrayList<Byte>(testInfo.mInputList);
            final int lastRot = testInfo.mExpEleRotL.size() - 1;

            //announce("rot=" + Integer.toString(rot) + ", lr=" + Integer.toString(lastRot));

            if (lastRot >= rot)
            {
                for (int i = rot - 1; lastRot >= i; i += rot)
                {
                    String tcName = rotStr + "-" + Integer.toString(i);
                    List<Byte> expLeft = testInfo.mExpEleRotL.get(i);
                    List<Byte> expRght = testInfo.mExpEleRotR.get(i);

                    Rotations.doElementRot(valLeft, rot, true);
                    Rotations.doElementRot(valRght, rot, false);

                    boolean passL = assertEq(valLeft, expLeft, tcName + "-Left");
                    boolean passR = assertEq(valRght, expRght, tcName + "-Right");

                    //announce("i=" + Integer.toString(i) + ", pl=" + Boolean.toString(passL) + ", pr=" + Boolean.toString(passR));

                    if ((!(passL && passR)) && !isInputDumped)
                    {
                        dumpBytes("input:", testInfo.mInputList);
                        isInputDumped = true;
                    }
                    if (mVerbose || !passL)
                    {
                        dumpBytes("result-RL", valLeft);
                        dumpBytes("expect-RL", expLeft);
                    }
                    if (mVerbose || !passR)
                    {
                        dumpBytes("result-RR", valRght);
                        dumpBytes("expect-RR", expRght);
                    }
                    valLeft = new ArrayList<Byte>(expLeft);
                    valRght = new ArrayList<Byte>(expRght);
                }
            }
        }
        endTest();

        endTest();
        return result;

    } /* execTestCase */

    private static class ByteRotTestCaseDef
    {
        // first is byte to rotate, all others are rot-left expectations
        public List<Byte> mByteValList;
        public String mExpExceptMsg;

        public ByteRotTestCaseDef(
            List<Byte> byteValList,
            String expExceptMsg
            )
        {
            mByteValList = byteValList;
            mExpExceptMsg = expExceptMsg;
        }
    }

    private static final List<ByteRotTestCaseDef> BYTE_BIT_ROT_CASES =
        Arrays.asList(
            new ByteRotTestCaseDef(
                Arrays.asList(
                    Byte.valueOf((byte)0x01),
                    Byte.valueOf((byte)0x02),
                    Byte.valueOf((byte)0x04),
                    Byte.valueOf((byte)0x08),
                    Byte.valueOf((byte)0x10),
                    Byte.valueOf((byte)0x20),
                    Byte.valueOf((byte)0x40),
                    Byte.valueOf((byte)0x80)
                    ),
                ""),
            new ByteRotTestCaseDef(
                Arrays.asList(
                    Byte.valueOf((byte)0xF0),
                    Byte.valueOf((byte)0xE1),
                    Byte.valueOf((byte)0xC3),
                    Byte.valueOf((byte)0x87),
                    Byte.valueOf((byte)0x0F),
                    Byte.valueOf((byte)0x1E),
                    Byte.valueOf((byte)0x3C),
                    Byte.valueOf((byte)0x78)
                    ),
                ""),
            new ByteRotTestCaseDef(
                Arrays.asList(
                    Byte.valueOf((byte)0xAA),
                    Byte.valueOf((byte)0x55),
                    Byte.valueOf((byte)0xAA),
                    Byte.valueOf((byte)0x55),
                    Byte.valueOf((byte)0xAA),
                    Byte.valueOf((byte)0x55),
                    Byte.valueOf((byte)0xAA),
                    Byte.valueOf((byte)0x55)
                    ),
                ""),
            new ByteRotTestCaseDef(
                Arrays.asList(
                    Byte.valueOf((byte)0xA5),
                    Byte.valueOf((byte)0x4B),
                    Byte.valueOf((byte)0x96),
                    Byte.valueOf((byte)0x2D),
                    Byte.valueOf((byte)0x5A),
                    Byte.valueOf((byte)0xB4),
                    Byte.valueOf((byte)0x69),
                    Byte.valueOf((byte)0xD2)
                    ),
                ""),
            new ByteRotTestCaseDef(
                Arrays.asList(
                    Byte.valueOf((byte)0x5A),
                    Byte.valueOf((byte)0xB4),
                    Byte.valueOf((byte)0x69),
                    Byte.valueOf((byte)0xD2),
                    Byte.valueOf((byte)0xA5),
                    Byte.valueOf((byte)0x4B),
                    Byte.valueOf((byte)0x96),
                    Byte.valueOf((byte)0x2D)
                    ),
                ""),
            new ByteRotTestCaseDef(
                Arrays.asList(
                    Byte.valueOf((byte)0x35),
                    Byte.valueOf((byte)0x6A),
                    Byte.valueOf((byte)0xD4),
                    Byte.valueOf((byte)0xA9),
                    Byte.valueOf((byte)0x53),
                    Byte.valueOf((byte)0xA6),
                    Byte.valueOf((byte)0x4D),
                    Byte.valueOf((byte)0x9A)
                    ),
                "")
            );

    private static class ByteRotExceptionTestCaseDef
    {
        public final byte mRotVal;
        public final int mPlaces;
        public final boolean mIsLeft;
        public final String mExceptMsg;

        public ByteRotExceptionTestCaseDef(
            byte rotVal, int places, boolean isLeft, String exceptMsg)
        {
            mRotVal = rotVal;
            mPlaces = places;
            mIsLeft = isLeft;
            mExceptMsg = exceptMsg;
        }
    };

    private final List<ByteRotExceptionTestCaseDef> BYTE_BIT_ROT_EXCEPT_CASES
        =
        Arrays.asList(
            new ByteRotExceptionTestCaseDef(
                Byte.valueOf((byte)0x78), -1, true,
                "java.lang.IllegalArgumentException: "
                + "Bit-rotation count (-1) must be greater than zero and less than 8."
                ),
            new ByteRotExceptionTestCaseDef(
                Byte.valueOf((byte)0x87), 0, true,
                "java.lang.IllegalArgumentException: "
                + "Bit-rotation count (0) must be greater than zero and less than 8."
                ),
            new ByteRotExceptionTestCaseDef(
                Byte.valueOf((byte)0xA8), 8, false,
                "java.lang.IllegalArgumentException: "
                + "Bit-rotation count (8) must be less than 8."
                ),
            new ByteRotExceptionTestCaseDef(
                Byte.valueOf((byte)0x7A), 9, false,
                "java.lang.IllegalArgumentException: "
                + "Bit-rotation count (9) must be less than 8."
                )
            );

    private boolean execByteRotTestCases() throws Exception
    {
        boolean result = true;
        startTest("BitRotByteSuite");

        for (ByteRotTestCaseDef thisCase : BYTE_BIT_ROT_CASES )
        {
            result &= execByteRotTestCase(thisCase);
        }

        startTest("ExceptionChecks");

        for (ByteRotExceptionTestCaseDef thisCase : BYTE_BIT_ROT_EXCEPT_CASES)
        {
            try
            {
                byte rotVal =
                    Rotations.bitRotByte(
                        thisCase.mRotVal, thisCase.mPlaces, thisCase.mIsLeft);
                result &= assertNoExcept(thisCase.mExceptMsg);
            }
            catch(Exception ex)
            {
                result &= assertExcept(ex, thisCase.mExceptMsg);
            }
        }
        endTest();

        endTest();
        return result;

    } /* execByteRotTestCases */

    private boolean execByteRotTestCase(ByteRotTestCaseDef testCase)
        throws Exception
    {
        boolean result = true;
        byte thisVal = testCase.mByteValList.get(0);
        int uintVal = Byte.toUnsignedInt(thisVal);
        String thisValStr = toStringHex(thisVal);
        startTest("ByteBitRot " + thisValStr);

        try
        {
            for (int i = 1; i < testCase.mByteValList.size(); ++i)
            {
                int r = 8-i;
                int lRotVal =
                    Byte.toUnsignedInt(
                        Rotations.bitRotByte(thisVal, i, true));
                int rRotVal =
                    Byte.toUnsignedInt(
                        Rotations.bitRotByte(thisVal, r, false));
                int uintExp =
                    Byte.toUnsignedInt(testCase.mByteValList.get(i));
                String lSfx = " rotLeft(" + Integer.toString(i) + ")";
                String rSfx = " rotRight(" + Integer.toString(r) + ")";
                result &= assertEq(lRotVal, uintExp, true, lSfx);
                result &= assertEq(rRotVal, uintExp, true, rSfx);
            }
            result &= assertNoExcept(testCase.mExpExceptMsg);
        }
        catch (Exception ex)
        {
            result &= assertExcept(ex, testCase.mExpExceptMsg);
        }
        endTest();
        return result;

    } /* execByteRotTestCases */

    private String toStringHex(byte val)
    {
        StringBuilder buff = new StringBuilder();
        buff.append("0x");
        buff.append(byteToHexString(val));
        return buff.toString();
    } /* toStringHex */
}
