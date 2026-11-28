/**
 * Copyright (C) 2025 Francis L. Belliveau
 *
 * @author Francis L. Belliveau
 * @since 20250221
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
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

import flb.test.TestCase;
import flb.util.CharHistoEntry;
import flb.util.CharHistoEntryComparator;
import flb.util.CharHistogram;
import flb.util.IndentationMgr;

/**
 * Test for CharHistogram.
 *
 *
 ***************************************************************************
 */
public class TestCharHisto extends TestCase
{
    /**
     * Constructor for class TestCharHisto
     *
     * @param writer Writer to use for publishing output.
     *
     ***********************************************************************
     */
    public TestCharHisto(Writer writer)
    {
        super(new IndentationMgr(), writer, true);
    } /* TestCharHisto */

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

        startTest("Test Reorder");

        for (TestDef thisTest : tests)
        {
            result &= thisTest.runTest();
        }
        endTest();

        return result;
    } /* runTests */

    private class TestDef
    {
        private final String mTestStr;
        private final String mExpExcept;
        private final String mExpIncOrder;
        private final String mExpRevOrder;
        private final int[] mExpIncCnts;

        public TestDef(
            String testStr,
            String expIncOrd, int[] expIncCnts,
            String expRevOrd)
        {
            this(testStr, expIncOrd, expIncCnts, expRevOrd, null);
        }
        public TestDef(
            String testStr,
            String expIncOrd, int[] expIncCnts,
            String expRevOrd,
            String expExcept)
        {
            mTestStr = testStr;
            mExpExcept = expExcept;
            mExpIncOrder = expIncOrd;
            mExpRevOrder = expRevOrd;
            mExpIncCnts = expIncCnts;
        }
        public boolean runTest() throws Exception
        {
            boolean result = true;
            startTest(mTestStr);

            try
            {
                result &= execTestCase(mExpIncOrder, false);
                result &= execTestCase(mExpRevOrder, true);
                result &= assertNoExcept(mExpExcept);
            }
            catch (Exception ex)
            {
                result &= assertExcept(ex, mExpExcept);
            }
            endTest();
            return result;
        } /* runTest */

        public boolean execTestCase(String expOrder, boolean rev2nd)
            throws Exception
        {
            boolean result = true;
            CharHistogram histo = new CharHistogram(mTestStr);
            String sfx = "-rev2nd=" + (rev2nd ? "T" : "F");

            //System.out.println("**** " + (rev2nd ? "rev2" : "fwd2"));
            startTest("CountsTest" + sfx);
            for (int i = 0; i < mExpIncCnts.length; ++i)
            {
                assertEq(
                    histo.getCount(expOrder.charAt(i)), mExpIncCnts[i]);
            }
            endTest();
            startTest("SortTests-Inc");

            LinkedList<CharHistoEntry> cntList =
                new LinkedList<>(histo.getEntryList());
            CharHistoEntryComparator cmpCnt =
                new CharHistoEntryComparator(true, rev2nd);
            Collections.sort(cntList, cmpCnt);

            int i = 0;
            for (CharHistoEntry thisEntry: cntList)
            {
                assertEq(thisEntry.getChar(), expOrder.charAt(i));
                assertEq(thisEntry.getCount(), mExpIncCnts[i]);
                ++i;
            }
            endTest();
            //System.out.println("----");
            startTest("SortTests-Dec" + sfx);

            Collections.sort(cntList, cmpCnt.reversed());

            for (CharHistoEntry thisEntry: cntList)
            {
                --i;
                assertEq(thisEntry.getChar(), expOrder.charAt(i));
                assertEq(thisEntry.getCount(), mExpIncCnts[i]);
            }
            endTest();

            return result;
        } /* runTest */
    } /* class TestDef */

    private List<TestDef> getTestDefs()
    {
        return Arrays.asList(
            new TestDef(
                "abbcdddeffggggh",
                "acehbfdg", new int[]{1, 1, 1, 1, 2, 2, 3, 4},
                "hecafbdg")
            );
    } /* getTestDefs */
}
