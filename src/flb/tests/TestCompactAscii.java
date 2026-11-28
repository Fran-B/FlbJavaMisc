/**
 * Copyright (C) 2023 Francis L. Belliveau
 *
 * @author Francis L. Belliveau
 * @since 20231227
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
import java.util.List;
import java.util.Arrays;

import flb.ascii.CompactAscii;
import flb.test.TestCase;
import flb.util.IndentationMgr;

/**
 * Test suite for CompactAscii methods.
 *
 *
 ***************************************************************************
 */
public class TestCompactAscii extends TestCase
{
    /**
     * Constructor for class TestCompactAscii
     *
     * @param writer Writer to use for publishing output.
     *
     ***********************************************************************
     */
    public TestCompactAscii(Writer writer)
    {
        super(new IndentationMgr(), writer, true);
    } /* TestCompactAscii */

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

        startTest("CompactAscii");

        for (TestDef thisTest : tests)
        {
            result &= thisTest.runTests();
        }
        endTest();

        return result;
    } /* runTests */

    private class TestDef
    {
        private final String mTestStr;
        private final String mExpExcept;

        public TestDef(String testStr)
        {
            this(testStr, null);
        }
        public TestDef(String testStr, String expExcept)
        {
            mTestStr = testStr;
            mExpExcept = expExcept;
        }
        public boolean runTests() throws Exception
        {
            boolean result = true;
            startTest(mTestStr);

            try
            {
                List<Byte> compacted = CompactAscii.compactString(mTestStr);
                String expanded = CompactAscii.expandString(compacted);
                int expLen =
                    CompactAscii.neededCompactByteCount(mTestStr.length());

                result &= assertEq(compacted.size(), expLen);
                result &= assertStrEq(expanded, mTestStr);
                result &= assertNoExcept(mExpExcept);

                dumpBytes("Compacted-content", compacted);
            }
            catch (Exception ex)
            {
                result &= assertExcept(ex, mExpExcept);
            }
            endTest();
            return result;
        } /* runTests */

    } /* class TestDef */

    /*
     * 0x83 = b10000011
     * A = 0x41
     * ABCD,EFGH,IJKL = 41 42 43 44 , 45 46 47 48 , 49 4A 4B 4C
     *
     * AB = 41 42 = 0100.0001 0100.0010
     *            -> 1000.0011 0000.10xx = 83 0?
     *
     * ABCDE = 41 42 43 44 45
     *       = 0100.0001 0100.0010 0100.0011 0100.0100 0100.0101
     *       -> 1000.0011 0000.1010 0001.1100 0100.1000 101x.xxxx
     *       = 83 0A 1C 48 ?x
     *
     * ABCDEFG = 41 42 43 44 45 46 47
     * = 0100.0001 0100.0010 0100.0011 0100.0100 0100.0101 0100.0110 0100.0111
     * -> 1000.0011 0000.1010 0001.1100 0100.1000 1011.0001 1010.0011 1xxx.xxxx
     * = 83 0A 1C 48 B1 A3 ?x
     *
     * ABCDEFGH = 41 42 43 44 45 46 47 48
     * = ... 47 48 = ... 0100.0111 0100.1000
     *              -> ... .0011 1100.1000
     * = ... A3 C8
     */
    private List<TestDef> getTestDefs()
    {
        return Arrays.asList(
            new TestDef("AB"),
            new TestDef("ABCDE"),
            new TestDef("ABCDEFG"),
            new TestDef("ABCDEFGH"),
            new TestDef("ABCDEFGHI"),
            new TestDef("ABCDEFGHIJ"),
            // null in middle
            new TestDef("A\u0000B",
                "java.lang.RuntimeException: "
                    + "NULL char not allowed in string; found at index 1"),
            // dele in middle
            new TestDef("A\u007FB",
                "java.lang.RuntimeException: "
                    + "DELETE char not allowed in string; found at index 1"),
            // null at end
            new TestDef("AB\u0000",
                "java.lang.RuntimeException: "
                    + "NULL char not allowed in string; found at index 2"),
            // dele at end
            new TestDef("AB\u007F",
                "java.lang.RuntimeException: "
                    + "DELETE char not allowed in string; found at index 2"),
            new TestDef("1234567"),
            // 7+null at end
            new TestDef("N234567\u0000",
                "java.lang.RuntimeException: "
                    + "NULL char not allowed in string; found at index 7"),
            // 7+dele at end
            new TestDef("D234567\u007F",
                "java.lang.RuntimeException: "
                    + "DELETE char not allowed in string; found at index 7")
            );
    } /* getTestDefs */

}
