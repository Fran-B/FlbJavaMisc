/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20250127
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
import java.util.List;
import java.util.Arrays;

import flb.test.TestCase;
import flb.util.DeltaNanoSecs;
import flb.util.IndentationMgr;

/**
 * Test suite for DeltaNanoSecs class.
 *
 * 
 *
 ***************************************************************************
 */
public class TestDeltaNanoSecs extends TestCase
{
    /**
     * Constructor for class TestDeltaNanoSecs
     *
     * @param writer Writer to use for publishing output.
     *
     ***********************************************************************
     */
    public TestDeltaNanoSecs(Writer writer)
    {
        super(new IndentationMgr(), writer, true);
    } /* TestDeltaNanoSecs */

    /*
     ***********************************************************************
     * Methods required by parent
     ***********************************************************************
     */
    public boolean runTests()
    {
        boolean result = true;
        List<TestDef> tests = getTestDefs();

        startTest("DeltaNanoSecs");

        for (TestDef thisTest : tests)
        {
            result &= thisTest.runTests();
        }
        endTest();

        return result;
    } /* runTests */

    private class TestDef
    {
        private final long mNanoSecs;
        private final double mDblSecs;
        private final String mRepStr;
        private final String mDblSecsStr;
        private final String mHmsStr;

        public TestDef(
            long nanoSecs, double dblSecs,
            String repStr, String dblSecsStr, String hmsStr)
        {
            mNanoSecs = nanoSecs;
            mDblSecs = dblSecs;
            mRepStr = repStr;
            mDblSecsStr = dblSecsStr;
            mHmsStr = hmsStr;
        }
        public boolean runTests()
        {
            boolean result = false;
            startTest(mHmsStr);

            try
            {
                DeltaNanoSecs nsVal = new DeltaNanoSecs(mNanoSecs);

                double dblSecs = nsVal.getSeconds();
                String repStr = nsVal.toString();
                String secsStr = nsVal.toSecsString();
                String hmsStr = nsVal.toHmsString();

                result = assertStrEq(mRepStr, repStr);
                result &= assertEq(mDblSecs, dblSecs);
                result &= assertStrEq(mDblSecsStr, secsStr);
                result &= assertStrEq(mHmsStr, hmsStr);
            }
            catch (Exception ex)
            {
                result = false;
                announce(ex.getLocalizedMessage());
                StackTraceElement[] stkTrace = ex.getStackTrace();
                pushIndent();
                for (StackTraceElement thisEle: stkTrace)
                {
                    announce(thisEle.toString());
                }
                popIndent();
            }
            endTest();
            return result;
        } /* runTests */

    } /* class TestDef */

    private List<TestDef> getTestDefs()
    {
        return Arrays.asList(
            new TestDef(1L, 1.0e-9, "1", "1.0E-9", "00:00:00.000000001"),
            new TestDef(
                2000000001L, 2.0 + 1.0e-9,
                "2000000001",
                "2.000000001", "00:00:02.000000001"),
            new TestDef(
                3001000000L, 3.001,
                "3001000000",
                "3.001", "00:00:03.001"),
            new TestDef(
                63001000000L, 63.001,
                "63001000000",
                "63.001", "00:01:03.001"),
            new TestDef(
                -63001000000L, -63.001,
                "-63001000000",
                "-63.001", "-00:01:03.001")
            );
    } /* getTestDefs */

}
