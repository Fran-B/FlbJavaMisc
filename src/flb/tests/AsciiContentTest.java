/**
 *
 * Copyright (C) 2026 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20260115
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
import java.util.Arrays;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.function.Predicate;

import flb.ascii.AsciiMethods;
//import flb.ascii.CompactAscii;
import flb.test.TestCase;
import flb.util.Bytes;
import flb.util.CollectionsExt;
import flb.util.Formatting;
import flb.util.IndentationMgr;

/**
 * A {@link TestCase} that provides an ASCII-Content analysis.
 *
 *
 ***************************************************************************
 */
public class AsciiContentTest extends TestCase
{
    private static int mTestCaseCnt = 0;

    private final List<ByteListTestDef> mListTestDefs = new LinkedList<>();
    private final List<StringTestDef> mStrTestDefs = new LinkedList<>();

    /**
     * Base class for test definitions.
     *
     ***********************************************************************
     */
    protected static class BaseTestDef
    {
        /** Name of this test case */
        public final String mCaseName;
        /** Indicates that only ASCII characters are expected. */
        public final boolean mExpIsAscii;

        /**
         * Constructor.
         *
         * @param caseName Name for this test case
         * @param expIsAscii Set true when only ASCII characters are expected.
         */
        public BaseTestDef(String caseName, boolean expIsAscii)
        {
            mCaseName = caseName;
            mExpIsAscii = expIsAscii;
        }
    }; /* class BaseTestDef */

    /**
     * Class for test definitions that uses a {@link List} of {@link Byte}
     * instances as input.
     *
     ***********************************************************************
     */
    protected static class ByteListTestDef extends BaseTestDef
    {
        /** List of bytes to test */
        public final List<Byte> mByteList;

        /**
         * Constructor that assumes ASCII content.
         *
         * @param caseName Name for this test case.
         * @param byteList List of bytes to test.
         */
        public ByteListTestDef(String caseName, List<Byte> byteList)
        {
            this(caseName, byteList, true);
        }

        /**
         * Full constructor.
         *
         * @param caseName Name for this test case
         * @param byteList List of bytes to test.
         * @param expIsAscii Set true when only ASCII characters are expected.
         */
        public ByteListTestDef(
            String caseName, List<Byte> byteList, boolean expIsAscii)
        {
            super(caseName, expIsAscii);
            mByteList = byteList;
        }
    }; /* class ByteListTestDef */

    /**
     * Class for test definitions that uses a {@link String} as input.
     *
     ***********************************************************************
     */
    protected static class StringTestDef extends BaseTestDef
    {
        /** String to use as test input. */
        public final String mTestString;

        /**
         * Constructor that assumes ASCII content.
         *
         * @param testString String to use as test input.
         */
        public StringTestDef(String testString)
        {
            this(null, testString, true);
        }

        /**
         * Full constructor.
         *
         * @param caseName Name for test case; null uses {@code testString}
         * @param testString String to use as test input.
         * @param expIsAscii Set true when only ASCII characters are expected.
         */
        public StringTestDef(
            String caseName, String testString, boolean expIsAscii)
        {
            super(
                ((null == caseName) ? truncateForName(testString) : caseName),
                expIsAscii);
            mTestString = testString;
        }
    }; /* class StringTestDef */

    /**
     * Default constructor for class AsciiContentTest
     *
     * Creates an empty test that outputs to standard-out.
     *
     ***********************************************************************
     */
    public AsciiContentTest()
    {
        super(new IndentationMgr());
        mVerbose = true;

    } /* AsciiContentTest */

    /**
     * Constructor for class AsciiContentTest that outputs to a
     * {@link Writer}.
     *
     * Creates an empty test that outputs to the given {@link Writer}.
     *
     * @param writer {@link Writer} where test output should be written.
     *
     ***********************************************************************
     */
    public AsciiContentTest(Writer writer)
    {
        super(new IndentationMgr(), writer, true);

    } /* AsciiContentTest */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public boolean runTests()
    {
        if (mListTestDefs.isEmpty()
            && mStrTestDefs.isEmpty()
            )
        {
            setupAllStandardTestCases();
        }
        startTest("ACII-Content-Test-Suite");
        boolean success = true;

        success &= runStringTestCases();
        success &= runListTestCases();

        endTest();
        return success;
    } /* runTests */

    /**
     * Sets up all standard test cases.
     ***********************************************************************
     */
    protected void setupAllStandardTestCases()
    {
        addTestCase("Simple ASCII String");
        addTestCase("Non-ASCII string.  bad char = \u0141", "not-ASCII-char", false);
        /* error formatting tests
        addTestCase("Non-ASCII string.  bad char = \u0141 sfx", "bad test def", true);
        addTestCase("Non-ASCII string.  bad char = \u0141", "bad test def", true);
        addTestCase("bad char = \u0141 sfx", "bad test def", true);
        addTestCase("\u0141 sfx", "bad test def", true);
        addTestCase("\u0141", "bad test def 1c", true);
        // */
        addTestCase("Non-ASCII byte.  bad char = \u01A3 sfx", "not-ASCII-byte", false);
    } /* setupAllStandardTestCases */

    /**
     * Runs all test cases that use a string as input.
     *
     * @return True when all pass, false when at least one failure occurs.
     *
     ***********************************************************************
     */
    protected boolean runStringTestCases()
    {
        boolean success = true;

        if (!mStrTestDefs.isEmpty())
        {
            startTest("String Tests");

            for (StringTestDef thisDef : mStrTestDefs)
            {
                success &= runTestCase(thisDef);
            }
            endTest();
        }
        return success;
    } /* runStringTestCases */

    /**
     * Runs all test cases that use a list of bytes as input.
     *
     * @return True when all pass, false when at least one failure occurs.
     *
     ***********************************************************************
     */
    protected boolean runListTestCases()
    {
        boolean success = true;

        if (!mListTestDefs.isEmpty())
        {
            startTest("List Tests");

            for (ByteListTestDef thisDef : mListTestDefs)
            {
                startTest(genTcName(thisDef.mCaseName));
                success &=
                    assertListOkay(thisDef.mByteList, thisDef.mExpIsAscii);
                endTest();
            }
            endTest();
        }
        return success;
    } /* runListTestCases */

    /**
     * Runs a single {@link StringTestDef}
     *
     * @param thisDef {@link StringTestDef} test case to "run".
     *
     * @return True if all assertions pass, false when at least one fails.
     *
     ***********************************************************************
     */
    protected boolean runTestCase(StringTestDef thisDef)
    {
        boolean success = true;

        startTest(genTcName(thisDef.mCaseName));
        success &= runStringChecks(thisDef.mTestString, thisDef.mExpIsAscii);
        endTest();

        return success;
    } /* runTestCase */

    /**
     * Runs the checks associated with a "string input" test case.
     *
     * @param thisStr {@link String} to use as input.
     *
     * @param expIsAscii Set true when input string is expected to only
     *      contain ASCII characters.
     *
     * @return True if all assertions pass, false when at least one fails.
     *
     ***********************************************************************
     */
    protected boolean runStringChecks(String thisStr, boolean expIsAscii)
    {
        boolean success = true;

        boolean isAscii = AsciiMethods.isValidAscii(thisStr);
        int bcLoc = AsciiMethods.locateInvalidAsciiChar(thisStr, 0);
        boolean locOk = (expIsAscii == (0 > bcLoc));

        if (isAscii != expIsAscii)
        {
            StringBuilder buff = new StringBuilder();
            buff.append("  Unexpected ASCII char '");
            buff.append(thisStr.charAt(bcLoc));
            buff.append("' found at ");
            buff.append(Integer.toString(bcLoc));

            announce(buff.toString());

            int halfLen = 16;
            int offset = halfLen;
            int bgnLoc = bcLoc - halfLen;
            int endLoc = bcLoc + halfLen + 1;
            if (0 > bgnLoc)
            {
                offset += bgnLoc;
                bgnLoc = 0;
            }
            if (thisStr.length() < endLoc)
            {
                endLoc = thisStr.length();
            }
            int sfxLen = (endLoc - bgnLoc) - (offset + 1);
            String pfx = "    ";

            buff.setLength(0);
            buff.append(pfx);
            buff.append("'");
            buff.append(thisStr.substring(bgnLoc, endLoc));
            buff.append("'");
            announce(buff.toString());
            
            buff.setLength(0);
            buff.append(pfx);
            buff.append('-');
            buff.append(Formatting.fill('.', offset));
            buff.append("^");
            buff.append(Formatting.fill('.', sfxLen));
            buff.append('-');
            announce(buff.toString());
        }
        success &= assertEq(isAscii, expIsAscii, "String.isAscii == exp");
        success &= locOk;
        pubAssertResult(
            locOk,
            "Non-ASCII string location ("
            + Integer.toString(bcLoc)
            + ") is as expected");

        int charCnt = thisStr.length();
        List<Byte> byteList =
            Bytes.asList(
                thisStr.getBytes(
                    java.nio.charset.StandardCharsets.UTF_8));
        if (expIsAscii)
        {
            success &=
                assertEq(
                    charCnt, byteList.size(), false, "CharCnt == ByteCnt");
        }
        success &= assertListOkay(byteList, expIsAscii);

        return success;
    } /* runStringChecks */

    /**
     * Asserts that a given list of bytes does, or does not, reprecent an
     * ASCII string as expected.
     *
     * @param thisList List of bytes to check.
     *
     * @param expIsAscii Set true when list is expected to contain only ASCII
     *      characters, false when non-ASCII is expected.
     *
     * @return True is assertion passes, false if it fails.
     *
     ***********************************************************************
     */
    protected boolean assertListOkay(List<Byte> thisList, boolean expIsAscii)
    {
        boolean success = true;
        int mask = (~0) << 7;
        Predicate<Byte> isNotAsciiByte = (t) -> (0 != (t & mask));

        int nonAsciiIndex = CollectionsExt.indexOf(thisList, 0, isNotAsciiByte);
        boolean locOk = (expIsAscii == (0 > nonAsciiIndex));

        if (0 <= nonAsciiIndex)
        {
            StringBuilder buff = new StringBuilder();
            buff.append("  Invalid ASCII byte 0x");
            buff.append(
                Formatting.hexNumStrMinWidth(
                    2, Byte.toUnsignedLong(thisList.get(nonAsciiIndex))
                    ).toUpperCase()
                );
            buff.append(" found at ");
            buff.append(Integer.toString(nonAsciiIndex));

            announce(buff.toString());

            //buff.setLength(0);
            // Not yet finished ?
        }
        success &= locOk;
        pubAssertResult(
            locOk,
            "Non-ASCII list location ("
            + Integer.toString(nonAsciiIndex)
            + ") is as expected");
        return success;
    } /* assertListOkay */

    /**
     * Creates a test-case name prefix.
     *
     * @param sfx Suffix for the name; may be blank.
     *
     * @return String "tc-" + nextTestCaseNumber + sfx
     *
     ***********************************************************************
     */
    protected static String genTcName(String sfx)
    {
        return getTcNamePfx() + sfx;
    } /* getTcNamePfx */

    /**
     * Creates a test-case name prefix.
     *
     * @return String "tc-" + nextTestCaseNumber + "-"
     *
     ***********************************************************************
     */
    protected static String getTcNamePfx()
    {
        StringBuilder buff = new StringBuilder("tc-");
        buff.append(Formatting.zeroPfxNumStr(2, ++mTestCaseCnt));
        buff.append("-");
        return buff.toString();
    } /* getTcNamePfx */

    /**
     * Creates a test-case ...
     *
     * @param testStr String to use for test input.
     *
     ***********************************************************************
     */
    public void addTestCase(String testStr)
    {
        addTestCase(testStr, null);
    } /* addTestCase */

    /**
     * Creates a test-case ...
     *
     * @param testStr String to use for test input.
     * @param testName String to use for test name.
     *
     ***********************************************************************
     */
    public void addTestCase(String testStr, String testName)
    {
        addTestCase(testStr, testName, true);
    } /* addTestCase */

    /**
     * Creates a test-case ...
     *
     * @param testStr String to use for test input.
     * @param testName String to use for test name.
     *
     * @param expIsAscii set true to indicate expectation that input is all
     *      ASCII, false to expect otherwise.
     *
     ***********************************************************************
     */
    public void addTestCase(
        String testStr, String testName, boolean expIsAscii)
    {
        mStrTestDefs.add(new StringTestDef(testName, testStr, expIsAscii));
    } /* addTestCase */

    /**
     * Creates a test-case ...
     *
     * @param byteList List of Byte instances to use as test input.
     * @param testName String to use for test name.
     *
     ***********************************************************************
     */
    public void addTestCase(List<Byte> byteList, String testName)
    {
        addTestCase(byteList, testName, true);
    } /* addTestCase */

    /**
     * Creates a test-case ...
     *
     * @param byteList List of Byte instances to use as test input.
     * @param testName String to use for test name.
     *
     * @param expIsAscii set true to indicate expectation that input is all
     *      ASCII, false to expect otherwise.
     *
     ***********************************************************************
     */
    public void addTestCase(
        List<Byte> byteList, String testName, boolean expIsAscii)
    {
        mListTestDefs.add(new ByteListTestDef(testName, byteList, expIsAscii));
    } /* addTestCase */

    /**
     * Truncates a string to a reasonable length for use as a case name, and
     * replaces any newlines in the result with a tilde '~'.
     *
     * @param sourceString String to truncate.
     *
     * @return A potentially shortened version of the {@code sourceString}.
     *
     ***********************************************************************
     */
    protected static String truncateForName(String sourceString)
    {
        return Formatting.truncateStr(sourceString, 32).replace('\n', '~');

    } /* truncateForName */
}
