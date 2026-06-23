/**
 *
 * Copyright (C) 2026 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20260525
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

import java.io.Writer;
//import java.util.Arrays;
//import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import flb.ascii.AsciiMethods;
import flb.ascii.CompactAscii;
import flb.test.TestCase;
import flb.util.Formatting;
import flb.util.IndentationMgr;

import flb.compression.LzwBytes;

/*
 * Outline of test strategy.
 *   input is string
 *       "abracadabra"
 *       "unique input 456"
 *      any additional possibilities provided
 *
 * Original implementation
 *   byteList = stringToByteList(input)
 *   checkOrig(byteList)
 *   byteList = compactString(input)
 *   checkOrig(byteList)
 *
 *   Where checkOrig is
 *      compList = LzwBytes.compress(bytesIn);
 *      decList = LzwBytes.decompress(compList);
 *      success = assertOk(bytesIn, compList, decList)
 *
 * New implementation initial
 *   similar to above using inSize=8, codeSize=12
 *   repeat stringToByte using:
 *     inSize=7, codeSize=(10, 11, 12)
 *
 * New exceptions:
 *   inSize=0, codeSize=12
 *   inSize=6, codeSize=4
 *   inSize=4, codeSize=31
 *   inSize=9, codeSize=18
 *
 * Original FileTestCase
 *   input is list of bytesm from file
 *   checkOrig(inputList)
 */

/**
 * {@link TestCase} for LZW compression using a list of bytes in both
 * directions.
 *
 * @todo Change name from TestCase to TestSuite
 *
 ***************************************************************************
 */
public class LzwBytesTestCase extends TestCase
{
    /**
     * Flag to control publication of non-ASCII detection to STDOUT is
     * {@value}.
     */
    protected static final boolean PUB_NON_ASCII = false;
    /** Flag to control "debug" announcements os {@value}. */
    protected static final boolean ANNOUNCE_DBG = true;

    private static final List<Byte> DEFAULT_BYTE_LIST =
        createSeqByteList(4, 16);
    private static int mTestCaseCnt = 0;

    private final List<String> mTestStrings = new LinkedList<>();
    private final List<ByteListTestDef> mTestLists = new LinkedList<>();
    private final List<LzwImpTestConfig> mLzwTestDefs = new LinkedList<>();
    private final List<LzwImpTestConfig> mLzwExceptDefs = new LinkedList<>();
    private final List<SpecialTestConfig> mSpecialTestDefs = new LinkedList<>();

    private static class ByteListTestDef
    {
        public final String mCaseName;
        public final List<Byte> mBytesIn;
        public boolean mIsAsciiCompatible;

        public ByteListTestDef(String caseName, List<Byte> bytesIn)
        {
            mCaseName = caseName;
            mBytesIn = bytesIn;
            mIsAsciiCompatible = isAsciiCompatibleList(mBytesIn);
            pubNotAscii(mIsAsciiCompatible, "ListCase", mCaseName);
        }
    }; /* class ByteListTestDef */

    private static class LzwImpTestConfig
    {
        public final int mInputBitCount;
        public final int mMaxCodeBitCount;
        public final String mExpExceptMsg;

        public LzwImpTestConfig(
            int inputBitCount, int maxCodeBitCount, String expExceptMsg)
        {
            mInputBitCount = inputBitCount;
            mMaxCodeBitCount = maxCodeBitCount;
            mExpExceptMsg = expExceptMsg;
        }
        public boolean requiresAscii()
        {
            return (7 == mInputBitCount);
        }
        public boolean isSpecial()
        {
            return (8 != mInputBitCount);
        }
        public boolean isExceptExpected()
        {
            return (null != mExpExceptMsg) && !mExpExceptMsg.isEmpty();
        }
    }; /* class LzwImpTestConfig */

    private static class SpecialTestConfig extends LzwImpTestConfig
    {
        public final String mCaseName;
        public final List<Byte> mBytesIn;
        public boolean mIsAsciiCompatible;

        public SpecialTestConfig(
            int inputBitCount, int maxCodeBitCount,
            List<Byte> bytesIn, String tcName)
        {
            super(inputBitCount, maxCodeBitCount, null);
            mBytesIn = (null == bytesIn) ? DEFAULT_BYTE_LIST : bytesIn;
            mCaseName =
                ((null == tcName) || tcName.isEmpty())
                ? "SpecialImp" + getImpNameId(mInputBitCount, mMaxCodeBitCount)
                : tcName;
            mIsAsciiCompatible = isAsciiCompatibleList(mBytesIn);
            pubNotAscii(mIsAsciiCompatible, "SP-Case", mCaseName);
        }
    }; /* class SpecialTestConfig */

    /**
     * Constructor for class LzwBytesTestCase.
     *
     * Creates a test suite with no tests defined.  This will cause
     *
     * {@link #setupAllStandardTestCases} to be run to define tests if none
     * are added before running this test suite.
     *
     * <p>
     *
     * Alternatively, one could call either {@link #addTestCase(String)} or
     * its {@link #addTestCase(String,List)} companion at least once as well
     * as {@link #addTestCase(int,int)} at least once to define a specialized
     * set of test cases.
     *
     * </p>
     ***********************************************************************
     */
    public LzwBytesTestCase()
    {
        super(new IndentationMgr());
        mVerbose = true;

    } /* LzwBytesTestCase */

    /**
     * Constructor for class LzwBytesTestCase that outputs to a {@link Writer}.
     *
     * Creates a test suite with no tests defined.  This will cause
     *
     * {@link #setupAllStandardTestCases} to be run to define tests if none
     * are added before runnint this test suite.
     *
     * <p>
     *
     * Alternatively, one could call either {@link #addTestCase(String)} or
     * its {@link #addTestCase(String,List)} companion at least once as well
     * as {@link #addTestCase(int,int)} at least once to define a specialized
     * set of test cases.
     *
     * </p>
     *
     * @param writer {@link Writer} where output should be written.
     *
     ***********************************************************************
     */
    public LzwBytesTestCase(Writer writer)
    {
        super(new IndentationMgr(), writer, true);
        
    } /* LzwBytesTestCase */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public boolean runTests()
    {
        /*
        System.out.println(
            "Lzw.runTests:"
            + " tss=" + Integer.toString(mTestStrings.size())
            + " tls=" + Integer.toString(mTestLists.size())
            + " sts=" + Integer.toString(mSpecialTestDefs.size())
            + " tds=" + Integer.toString(mLzwTestDefs.size())
            + " exs=" + Integer.toString(mLzwExceptDefs.size())
            );
        //*/
        if (mTestStrings.isEmpty()
            && mTestLists.isEmpty()
            && mSpecialTestDefs.isEmpty())
        {
            setupAllStandardTestCases();
        }
        else if (mLzwTestDefs.isEmpty() && mSpecialTestDefs.isEmpty())
        {
            // need at least one cfg
            if (!mTestStrings.isEmpty())
            {
                //setupAsciiSizeTests();
                addTestCase(7, 8);
                //addTestCase(7, 11);
                //addTestCase(7, 12);
            }
            setupNoexceptByteSizeTests();
        }

        startTest("LZW-Test-Suite");
        boolean success = true;

        success &= runMainTestCases();
        success &= runSpecialCases();
        success &= runExceptCases();

        endTest();
        return success;
    } /* runTests */

    /**
     * Adds a test case that uses a string for input.
     *
     * This type of test case will generate two sets of byte-list tests; one
     * that simple uses the character bytes, and one that uses the
     * CompactAscii as input.
     *
     * @param testStr String to use for input.
     *
     ***********************************************************************
     */
    public void addTestCase(String testStr)
    {
        mTestStrings.add(testStr);
    }

    /**
     * Adds a test case that uses a list of bytes for input.
     *
     * @param testName String to use to identify the test.
     *
     * @param bytesIn List of Byte instances to use as input.
     *      Empty list is allowed, but null will cause test failure.
     *
     ***********************************************************************
     */
    public void addTestCase(String testName, List<Byte> bytesIn)
    {
        mTestLists.add(new ByteListTestDef(testName, bytesIn));
    }

    /**
     * Adds a special test setup that uses a valid pair of bit counts
     * with potentially less than seven significant input bits.
     *
     * This will use the {@link DEFAULT_BYTE_LIST} and a generated name.
     *
     * @param inputBitCount Number of significant bits in each input byte.
     *
     * @param maxCodeBitCount Maximum number of bits allowed in a
     *      compression code.
     *
     ***********************************************************************
     */
    public void addSpecialTestCase(int inputBitCount, int maxCodeBitCount)
    {
        addSpecialTestCase(inputBitCount, maxCodeBitCount, null, null);
    }

    /**
     * Adds a special test setup that uses a valid pair of bit counts
     * with less than seven significant input bits.
     *
     * @param inputBitCount Number of significant bits in each input byte.
     *
     * @param maxCodeBitCount Maximum number of bits allowed in a
     *      compression code.
     *
     * @param bytesIn List of Byte instances to use as input.
     *      Empty list is allowed, but null will cause
     *      {@link DEFAULT_BYTE_LIST} to be used.
     *
     * @param testName String to use to identify the test.
     *      Wehn null or empty a name will be generated.
     *
     ***********************************************************************
     */
    public void addSpecialTestCase(
        int inputBitCount, int maxCodeBitCount,
        List<Byte> bytesIn, String testName)
    {
        mSpecialTestDefs.add(
            new SpecialTestConfig(
                inputBitCount, maxCodeBitCount, bytesIn, testName));
    }

    /**
     * Adds a test setup that uses a given pair of bit counts that are
     * expected to be valid.
     *
     * All String and Byte-list inputs are tested with all of these test
     * case setups with inputBitCount greater than 6;
     * 
     * {@link #addSpecialTestCase(int,int)} will be called when less than 6
     * input bits are specified.
     *
     * @param inputBitCount Number of significant bits in each input byte.
     *
     * @param maxCodeBitCount Maximum number of bits allowed in a
     *      compression code.
     *
     ***********************************************************************
     */
    public void addTestCase(int inputBitCount, int maxCodeBitCount)
    {
        if (7 > inputBitCount)
        {
            addSpecialTestCase(inputBitCount, maxCodeBitCount, null, null);
        }
        else
        {
            addTestCase(inputBitCount, maxCodeBitCount, null);
        }
    }

    /**
     * Adds a test setup that uses a given pair of bit counts that are
     * may not be valid.
     *
     * All String and Byte-list inputs are tested with all of these test
     * case setups that have anull or empty expExceptMsg.  Any test with an
     * actual expExceptMsg will only be tried once.
     *
     * @param inputBitCount Number of significant bits in each input byte.
     *
     * @param maxCodeBitCount Maximum number of bits allowed in a
     *      compression code.
     *
     * @param expExceptMsg String containing an expected exception message.
     *      Use blank or null to indcate no exception is expected.
     *
     ***********************************************************************
     */
    public void addTestCase(
        int inputBitCount, int maxCodeBitCount, String expExceptMsg)
    {
        LzwImpTestConfig testCfg =
            new LzwImpTestConfig(
                inputBitCount, maxCodeBitCount, expExceptMsg);
        if (testCfg.isExceptExpected())
        {
            mLzwExceptDefs.add(testCfg);
        }
        else
        {
            mLzwTestDefs.add(testCfg);
        }
    }

    /**
     * Adds a full set of standard test cases.
     *
     * This includes a couple of "string input" test cases, along with those
     * defined by calling the {@link #setupAsciiSizeTests},
     *
     * {@link #setupNoexceptByteSizeTests} and
     * {@link #setupExceptByteSizeTests} methods.
     *
     ***********************************************************************
     */
    public void setupAllStandardTestCases()
    {
        // String inputs
        addTestCase("abracadabra");
        addTestCase("unique input 456");

        // The next case caused 7-8 problems; due to step increment alignment
        addTestCase("Input Value.  Plus more to cause problems.");

        String s1 =
            "The rain in spain falls mainly on the plain in the summertime.";
        String s2 =
            " Normally snow would fall in wintertime, "
            + " but who knows what the sum total rainfall of a season may be?";
        String s3 =
            " More information to make a longer test case."
            + " This helps create a long test case to see how well compression"
            + " works on a paragraph with somewhat general content.";
        String s4 =
            "Mixy lived in Connecticut and her dreams were to go to Florida"
            + " and visit Miami where her best friend Jessica Valis lived."
            + " Jessica was a baby rabbit exactly the opposite of Mixy."
            + " Jessica's specialty was playing the clarinet.  They wanted to"
            + " be in a band together."
            + " "
            + "Mixy started off on jet skis.  About 100 miles off she slid"
            + " through a pile of snow and out went the jet skis."
            + " "
            + "Another 300 miles down she ran into some high branches going"
            + " 500 miles per hour.  As she fell she landed on a snowflake. She"
            + " was afraid it might melt but the snowflake took her to Miami"
            + " exactly where she wanted to go and it didn't even melt.  She"
            + " ran as fast as she could to Jessica's house and screamed."
            + " \"Hey, Jess, I brought my drums and I'm finally here!\" She felt"
            + " so happy."
            + " ";
        addTestCase("A " + s1);
        addTestCase("B " + s1 + s2);
        addTestCase("C " + s1 + s2 + s3);
        addTestCase("D " + s1 + s2 + s3 + s4);
        addTestCase(s4);
        // Need to try and overflow at least the 1K dictionary.

        // Byte list inputs
        //addTestCase(Arrays.asList());

        setupAsciiSizeTests();
        setupNoexceptByteSizeTests();
        setupExceptByteSizeTests();
    }

    /**
     * Adds the set of standard test cases for ASCII string input.
     *
     * This defines an input bit count of seven with a number of reasonable
     * compression code sizes.
     *
     ***********************************************************************
     */
    public void setupAsciiSizeTests()
    {
        for (int i = 8; i <= 12; ++i)
        {
            addTestCase(7, i);
        }
    }

    /**
     * Adds the set of standard test cases for byte-list input.
     *
     * This specifies the standard 8-bit input values and 12-bit code values.
     *
     ***********************************************************************
     */
    public void setupNoexceptByteSizeTests()
    {
        addTestCase(8, 12);
    }

    /**
     * Adds the set of standard test cases that should throw exceptions
     * during construction.
     *
     ***********************************************************************
     */
    public void setupExceptByteSizeTests()
    {
        addTestCase(
            0, 12, "Invalid input bit count (0)");
        addTestCase(
            9, 18,
            "Illegal input bit count of 9"
            + " exceeds the allowed maximum of 8");
        addTestCase(
            9, 31,
            "Illegal input bit count of 9"
            + " exceeds the allowed maximum of 8");
        addTestCase(
            4, 32,
            "Illegal maximum code bit count of 32"
            + " exceeds the allowed maximum of 31");
        addTestCase(
            8,  8,
            "Illegal setup: the input bit count of 8"
            + " must be less than the maximum code bit count of 8");
        addTestCase(
            6,  4,
            "Illegal setup: the input bit count of 6"
            + " must be less than the maximum code bit count of 4");
        addTestCase(
            7, 6,
            "Illegal setup: the input bit count of 7"
            + " must be less than the maximum code bit count of 6");
    }

    /**
     * Creates a test-case name prefix.
     *
     * @param sfx Suffix for the name; may be blank.
     *
     * @return String "tc-" + nextTestCaseNumber + sfx
     *
     ***********************************************************************
     */
    protected static String getNamePfx(String sfx)
    {
        StringBuilder buff = new StringBuilder("tc-");
        buff.append(Formatting.zeroPfxNumStr(2, ++mTestCaseCnt));
        buff.append(sfx);
        return buff.toString();
    }

    /**
     * Creates an implementation name identifier.
     *
     * @param inputBitCount Number of significant bits in each input byte.
     *
     * @param codeBitCount Maximum number of bits allowed in a
     *      compression code.
     *
     * @return String "_" + inputBitCount + "_" + codeBitCount
     *
     ***********************************************************************
     */
    protected static String getImpNameId(int inputBitCount, int codeBitCount)
    {
        StringBuilder buff = new StringBuilder("_");

        buff.append(Integer.toString(inputBitCount));
        buff.append("_");
        buff.append(Formatting.zeroPfxNumStr(2, codeBitCount));

        return buff.toString();
    }

    /**
     * Creates an implementation name sequence prefix.
     *
     * @param inputBitCount Number of significant bits in each input byte.
     *
     * @param codeBitCount Maximum number of bits allowed in a
     *      compression code.
     *
     * @return String {@link #getNamePfx}("Imp") + {@link #getImpNameId}
     *
     ***********************************************************************
     */
    protected static String getImpNameSeqPfx(
        int inputBitCount, int codeBitCount)
    {
        StringBuilder buff = new StringBuilder(getNamePfx("Imp"));

        buff.append(getImpNameId(inputBitCount, codeBitCount));

        return buff.toString();
    }

    /* *
     * Creates an implementation name sequence prefix.
     *
     * @param inputBitCount Number of significant bits in each input byte.
     *
     * @param codeBitCount Maximum number of bits allowed in a
     *      compression code.
     *
     * @return ? String {@link #getNamePfx}("Imp") + {@link #getImpNameId}
     *
     ***********************************************************************
     * /
    protected String getLzwImpNamePfx(int inputBitCnt, int codeBitCount)
    {
        StringBuilder buff = new StringBuilder(getNamePfx(""));

        buff.append(getImpNameSequence(inputBitCnt, codeBitCount));

        return buff.toString();
    } /**/

    /**
     * Creates an "input string" argument for a test name.
     *
     * This will include at most 32 characters of the inputStr with newlines
     * replaces by '~'.
     *
     * @param inputStr String to use as test argument.
     *
     * @return String "(" + truncated(inputStr) + ")"
     *
     ***********************************************************************
     */
    protected String createInputStringTestNameArgument(String inputStr)
    {
        StringBuilder buff = new StringBuilder("(");

        if (32 < inputStr.length())
        {
            // truncate long string
            buff.append(inputStr.substring(0,32).replace('\n', '~'));
        }
        else
        {
            buff.append(inputStr.replace('\n', '~'));
        }
        buff.append(")");

        return buff.toString();
    }

    protected boolean runMainTestCases()
    {
        boolean success = true;

        for (String thisStr : mTestStrings)
        {
            //obs success &= runOrigTests(thisStr);
            success &= runImpTests(thisStr);
        }
        for (ByteListTestDef thisDef : mTestLists)
        {
            //obs success &= runOrigTests(thisDef.mCaseName, thisDef.mBytesIn);
            success &= runImpTests(thisDef.mCaseName, thisDef.mBytesIn);
        }
        return success;
    } /* runMainTestCases */

    protected boolean runSpecialCases()
    {
        boolean success = true;

        startTest("Special-Cases");

        for (SpecialTestConfig thisDef : mSpecialTestDefs)
        {
            success &=
                checkImpTestCase(
                    thisDef.mCaseName, thisDef.mBytesIn, thisDef, null);
        }
        endTest();
        return success;
    } /* runSpecialTestCases */

    protected boolean runExceptCases()
    {
        boolean success = true;

        startTest("Exception-Cases");

        for (LzwImpTestConfig thisDef : mLzwExceptDefs)
        {
            success &=
                checkImpTestCase(
                    "Expect-Except", DEFAULT_BYTE_LIST, thisDef, null);
        }
        endTest();
        return success;
    } /* runExceptTestCases */

    /* *** Obsolete
    protected boolean runOrigTests(String inputStr)
    {
        boolean success = true;
        String namePfx = getNamePfx("-Orig");

        startTest(namePfx + createInputStringTestNameArgument(inputStr));

        List<Byte> byteList = CompactAscii.compactString(inputStr);
        success &= checkOrigLzw(namePfx + "-compact", byteList);
        byteList = AsciiMethods.strToByteList(inputStr);
        success &= checkOrigLzw(namePfx + "-chars", byteList);
        endTest();
        return success;
    } /* runOrigTests *** /

    protected boolean runOrigTests(
        String name, List<Byte> bytesIn)
    {
        String tcName = getNamePfx("-Orig-" + name);
        return checkOrigLzw(tcName, bytesIn);
    } /* runOrigTests *** /

    public boolean checkOrigLzw(String name, List<Byte> bytesIn)
    {
        boolean success = true;

        startTest(name);

        List<Byte> compList = LzwBytes.compress(bytesIn);
        int compResetCnt = LzwBytes.getResetCount();
        List<Byte> decList = LzwBytes.decompress(compList);
        int decResetCnt = LzwBytes.getResetCount();

        success &= assertOkayResults(null, bytesIn, compList, decList);
        success &= assertEq(
            compResetCnt, decResetCnt, false, "reset counts c=d");

        endTest();

        return success;
    } /* checkOrigLzw *** */

    protected boolean runImpTests(String inputStr)
    {
        boolean success = true;
        String namePfx = getNamePfx("=Imp");

        startTest(namePfx + createInputStringTestNameArgument(inputStr));

        List<Byte> byteList = CompactAscii.compactString(inputStr);
        success &= runImpTestCases(namePfx + "-compact", byteList);
        byteList = AsciiMethods.strToByteList(inputStr);
        success &= runImpTestCases(namePfx + "-chars", byteList);
        endTest();
        return success;
    } /* runImpTests */

    protected boolean runImpTests(
        String name, List<Byte> bytesIn)
    {
        String tcName = getNamePfx("-Imp-" + name);
        return runImpTestCases(tcName, bytesIn);

    } /* runImpTests */

    protected boolean runImpTestCases(
        String namePfx, List<Byte> bytesIn)
    {
        boolean success = true;
        boolean isAsciiList = isAsciiCompatibleList(bytesIn);
        Set<Integer> nibbleMaxCodesTested = new TreeSet<>();
        pubNotAscii(isAsciiList, "ImpCase", namePfx);

        startTest(namePfx + "-cases");

        for (LzwImpTestConfig cfg : mLzwTestDefs)
        {
            if ((!cfg.isSpecial()) || (cfg.requiresAscii() && isAsciiList))
            {
                success &=
                    checkImpTestCase(namePfx, bytesIn, cfg, nibbleMaxCodesTested);
            }
        }
        endTest();
        return success;
    } /* runImpTestCases */

    protected boolean checkImpTestCase(
        String namePfx, List<Byte> bytesIn, LzwImpTestConfig cfg,
        Set<Integer> nibbleMaxCodesTested)
    {
        boolean success = true;
        String tcName =
            namePfx + getImpNameId(cfg.mInputBitCount, cfg.mMaxCodeBitCount);

        success &= checkImpTestCaseUtil(tcName, bytesIn, cfg);
        success &= checkImpTestCaseComp(tcName, bytesIn, cfg, false);
        if ((!cfg.isExceptExpected())
            && (null != nibbleMaxCodesTested)
            && (!nibbleMaxCodesTested.contains(cfg.mMaxCodeBitCount)))
        {
            success &= checkImpTestCaseComp(tcName, bytesIn, cfg, true);
            nibbleMaxCodesTested.add(cfg.mMaxCodeBitCount);
        }
        return success;
    } /* checkImpTestCase */

    protected boolean checkImpTestCaseUtil(
        String tcName, List<Byte> bytesIn, LzwImpTestConfig cfg)
    {
        boolean success = true;
        startTest(tcName + "-util");
        try
        {
            LzwBytes thisLzw =
                new LzwBytes(cfg.mInputBitCount, cfg.mMaxCodeBitCount);
            List<Byte> compList = thisLzw.compress(bytesIn);
            int compResetCnt = thisLzw.getResetCount();
            List<Byte> decList = thisLzw.decompress(compList);
            int decResetCnt = thisLzw.getResetCount();

            success &= assertOkayResults(null, bytesIn, compList, decList);
            success &= assertEq(
                compResetCnt, decResetCnt, false, "reset counts c=d");
            success &= assertNoExcept(cfg.mExpExceptMsg);
        }
        catch (Exception ex)
        {
            success &= assertExcept(ex, cfg.mExpExceptMsg);
        }
        endTest();
        return success;
        }

    protected boolean checkImpTestCaseComp(
        String tcName, List<Byte> bytesIn, LzwImpTestConfig cfg,
         boolean doNibbles)
    {
        boolean success = true;
        startTest(tcName + "-" + (doNibbles ? "nibbles" : "bytes"));
        /*
        if (doNibbles)
        {
            System.out.printf("---- Nibbles-%d ----\n", cfg.mMaxCodeBitCount);
        }//*/
        try
        {
            LzwBytes thisLzw =
                doNibbles
                ? new flb.compression.LzwNibbles(
                      cfg.mMaxCodeBitCount)
                : new flb.compression.LzwBytes(
                      cfg.mInputBitCount, cfg.mMaxCodeBitCount)
                      ;
            List<Byte> compList = thisLzw.compress(bytesIn);
            int compResetCnt = thisLzw.getResetCount();
            List<Byte> decList = thisLzw.decompress(compList);
            int decResetCnt = thisLzw.getResetCount();

            success &= assertOkayResults(null, bytesIn, compList, decList);
            success &= assertEq(
                compResetCnt, decResetCnt, false, "reset counts c=d");
            success &= assertNoExcept(cfg.mExpExceptMsg);
        }
        catch (Exception ex)
        {
            success &= assertExcept(ex, cfg.mExpExceptMsg);
        }
        /*
        if (doNibbles)
        {
            System.out.printf("---- end Nibbles-%d ----\n", cfg.mMaxCodeBitCount);
        }//*/
        endTest();
        return success;

    } /* checkImpTestCaseComp */

    /** Maximum number of bytes allowed to be dumped is {@value}. */
    protected static final int MAX_DUMP_SIZE = 64;

    /**
     * Asserts that compression results are correct.
     *
     * This will:
     * <ul>
     *   <li>Start a test case if {@code caseName} is not null.</li>
     *   <li>if ({@link mVerbose} and {@link ANNOUNCE_DBG})
     *     <ul>
     *       <li>Announce the lengths of the lists and compression ratio.</li>
     *       <li>
     *         Dump the lists when {@code bytesIn} size is less than,
     *         or equal to, {@link MAX_DUMP_SIZE}.
     *       </li>
     *     </ul>
     *   </li>
     *   <li>
     *     Assert that {@code bytesIn}.size() equals {@code decList}.size().
     *   </li>
     *   <li>Assert that {@code bytesIn} equals {@code decList}.</li>
     *   <li>Conditionally end test if started.</li>
     * </ul>
     *
     * @param caseName Name of the test case making the assertion.
     * @param bytesIn List of bytes used as input being compressed.
     *
     * @param compList List of bytes representing the result of compressing
     *      {@code bytesIn}.
     *
     * @param decList List of bytes resulting from decompressing
     *      {@code compList}.
     *
     * @return True when okay, false when not.
     *
     ***********************************************************************
     */
    protected boolean assertOkayResults(
        String caseName,
        List<Byte> bytesIn, List<Byte> compList, List<Byte> decList)
    {
        if (null != caseName)
        {
            startTest(caseName);
        }
        if (mVerbose && ANNOUNCE_DBG)
        {
            double ratio =
                ((double)bytesIn.size()) / ((double)compList.size());
            announce("inLen = " + Integer.toString(bytesIn.size()));
            announce("cLen  = " + Integer.toString(compList.size())
                     + "; ratio = "+ Formatting.formatDbl(ratio, 3));
            announce("decLn = " + Integer.toString(decList.size()));

            if (bytesIn.size() <= MAX_DUMP_SIZE)
            {
                dumpBytes("inLst", bytesIn);
                dumpBytes(" comp", compList);
                dumpBytes("decom", decList);
            }
        }
        /*
         * First check is:
         *   if input size is zero, then comp size should be zero,
         *   otherwise both should not be zero.
         *
         * Second check is if input bytes equal decompressed bytes.
         */
        boolean success =
            ((0 == bytesIn.size()) == (0 == compList.size()));

        pubAssertResult(success, "List sizes okay");
        success &= assertEq(bytesIn, decList, "Input equals Decompressed");

        if (null != caseName)
        {
            endTest();
        }
        return success;
    }

    /**
     * Creates a list of byte values less than a given maximum.
     *
     * List will contain sequential values starting from zero that
     * repeats until maximum size is reached.
     *
     * @param rangeMax Exclusive maximum value the list will contain.
     * @param listSize Number of values in the list.
     *
     * @return The crreated list.
     *
     ***********************************************************************
     */
    protected static List<Byte> createSeqByteList(int rangeMax, int listSize)
    {
        List<Byte> result = new java.util.ArrayList<>(listSize);

        for (int i = 0; i < listSize; ++i)
        {
            byte b = Integer.valueOf(i % rangeMax).byteValue();
            result.add(b);
        }
        return result;
    } /* createByteList */

    /**
     * Determines if a list only contains ASCII-compatible content.
     *
     * @param theList List of bytes to check.
     *
     * @return True when all bytes represent valid ASCII characters, false
     *      otherwise.
     *
     ***********************************************************************
     */
    protected static boolean isAsciiCompatibleList(List<Byte> theList)
    {
        /*
        return flb.util.LzwBytesImplementation.isInputCompatibleList(theList, 7);
        //*/
        return flb.compression.LzwBytes.isInputCompatibleList(theList, 7);
    }

    /**
     * Conditionally publishes non-ascii occurrance to STDOUT when static
     * PUB_NON_ASCII flag is true.
     *
     * @param isAscii Set false then string was detected as non-ASCII.
     * @param pfx String to use as output prefix.
     * @param name String to identify this occurrance.
     *
     ***********************************************************************
     */
    protected static void pubNotAscii(
        boolean isAscii, String pfx, String name)
    {
        if (PUB_NON_ASCII && !isAscii)
        {
            System.out.println(pfx + " '" + name + "' not ASCII.");
        }
    }
}
