/**
 * Copyright (C) 2025 Francis L. Belliveau
 *
 * @author Francis L. Belliveau
 * @since 20250220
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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import java.io.Writer;
import flb.enc.Reorder;
import flb.seq.IntSequence;
import flb.test.TestCase;
import flb.util.IndentationMgr;

/**
 * Test suite for Reorder methods.
 *
 *
 ***************************************************************************
 */
public class TestReorder extends TestCase
{
    private final Reorder<Byte> mReorder = new Reorder<Byte>();

    /**
     * Constructor for class TestReorder
     *
     * @param writer Writer to use for publishing output.
     *
     ***********************************************************************
     */
    public TestReorder(Writer writer)
    {
        super(new IndentationMgr(), writer, true);
    } /* TestReorder */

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

    private abstract class TestDef
    {
        private final String mTestName;
        private final String mExpExcept;

        public TestDef(String testName)
        {
            this(testName, null);
        }
        public TestDef(String testName, String expExcept)
        {
            mTestName = testName;
            mExpExcept = expExcept;
        }
        public abstract boolean execTestCase() throws Exception;
        public boolean runTest() throws Exception
        {
            boolean result = false;
            startTest(mTestName);

            try
            {
                result = execTestCase();
                result &= assertNoExcept(mExpExcept);
            }
            catch (Exception ex)
            {
                result &= assertExcept(ex, mExpExcept);
            }
            endTest();
            return result;
        } /* runTest */
    } /* class TestDef */

    private class FanTestDef extends TestDef
    {
        private final List<Byte> mInput;

        public FanTestDef(List<Byte> input)
        {
            this(input, null);
        }
        public FanTestDef(List<Byte> input, String expExcept)
        {
            super("Fan-" + Integer.toString(input.size()), expExcept);
            mInput = input;
        }
        public boolean execTestCase() throws Exception
        {
            boolean result = true;

            for (int cnt = 2; 4 >= cnt; ++cnt)
            {
                for (int j = 0; 2 > j; ++j)
                {
                    boolean ord = (0 == j);
                    List<Byte> answer = mReorder.fan(mInput, cnt, ord);
                    result &= assertEq(answer.size(), mInput.size());
                    String msg =
                        "fan(" + Integer.toString(cnt)
                        + ", " + (ord ? "T" : "F") +")";
                    dumpBytes(msg, answer);
                }
            }
            return result;
        } /* runTest */
    } /* class FanTestDef */

    private class MixTestDef extends TestDef
    {
        private final List<Byte> mInput;
        private final int mFirst;
        private final int mLast;

        public MixTestDef(List<Byte> input, int first, int last)
        {
            this(input, first, last, null);
        }
        public MixTestDef(
            List<Byte> input, int first, int last, String expExcept)
        {
            super(genName(input, first, last), expExcept);
            mInput = input;
            mFirst = first;
            mLast  = last;
        }
        private static String genName(List<Byte>input, int first, int last)
        {
            StringBuilder result = new StringBuilder();
            result.append("Mix(");
            result.append(Integer.toString(input.size()));
            result.append(", ");
            result.append(Integer.toString(first));
            result.append(", ");
            result.append(Integer.toString(last));
            result.append(")");

            return  result.toString();
        }

        public boolean execTestCase() throws Exception
        {
            boolean result = true;
            IntSequence seq = new IntSequence(mFirst, mLast, 1);

            List<Byte> answer = mReorder.mix(mInput, seq, 1);
            result &= assertEq(answer.size(), mInput.size());
            dumpBytes("result", answer);

            return result;
        } /* runTest */
    } /* class MixTestDef */

    private List<TestDef> getTestDefs()
    {
        List<Byte> list_13 = new ArrayList<Byte>(13);
        for (byte i = 0; 13 > i; ++i)
        {
            list_13.add(i);
        }
        return Arrays.asList(
            new FanTestDef(list_13),
            new MixTestDef(list_13, 1, 5),
            new MixTestDef(list_13, -2, 2),
            new MixTestDef(list_13, 2, -2)
            );
    } /* getTestDefs */
}
