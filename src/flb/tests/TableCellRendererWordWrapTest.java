/**
 * Copyright (C) 2026 Francis L. Belliveau
 *
 * @author Francis L. Belliveau
 * @since 20260521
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
import java.util.LinkedList;
import java.util.List;

import flb.test.TestCase;
import flb.util.IndentationMgr;

import flb.gui.TableCellRendererWordWrap;

/**
 * A {@link TestCase} that provides tests for the
 *
 * {@link TableCellRendererWordWrap} class methods.
 *
 *
 ***************************************************************************
 */
public class TableCellRendererWordWrapTest extends TestCase
{
    private static final int LINE_HEIGHT = 16;
    private List<TestDef> mTestDefs = new LinkedList<>();

    protected static class TestDef
    {
        public final String mTextStr;
        //public final String mExpExceptStr;
        public final int mExpMinWidth;
        public final int mExpMinHeight;

        public TestDef(String textStr, int expMinWidth)
        {
            this(textStr, expMinWidth, LINE_HEIGHT * textStr.split("\n").length);
        }
        public TestDef(
            String textStr, int expMinWidth, int expMinHeight)
        {
            mTextStr = textStr;
            mExpMinWidth = expMinWidth;
            mExpMinHeight = expMinHeight;
        }
        public String getName()
        {
            StringBuilder buff = new StringBuilder();
            String[] lines = mTextStr.split("\n");
            int cnt = 0;

            buff.append("'");
            for (String thisLine : lines)
            {
                if (0 != cnt)
                {
                    buff.append("\\n");
                }
                ++cnt;
                buff.append(thisLine);
            }
            buff.append("'");
            return buff.toString();
        } /* getName */

    }; /* class TestDef */

    /**
     * Default constructor for class TableCellRendererWordWrapTest
     *
     * Creates a test that outputs to STDOUT.
     *
     ***********************************************************************
     */
    public TableCellRendererWordWrapTest()
    {
        super(new IndentationMgr());

    } /* TableCellRendererWordWrapTest */

    /**
     * Constructor for class TableCellRendererWordWrapTest
     *
     * Creates a test that outputs to a specified {@link Writer}.
     *
     * @param writer {@link Writer} where test output should be written.
     *
     ***********************************************************************
     */
    public TableCellRendererWordWrapTest(Writer writer)
    {
        super(new IndentationMgr(), writer);

    } /* TableCellRendererWordWrapTest */

    /**
     * Adds a simple test to the current list.
     *
     * @param text Text to use as cell content for determining min width.
     * @param expWidth Expected minimum width result value.
     *
     ***********************************************************************
     */
    public void addTestCase(String text, int expWidth)
    {
        mTestDefs.add(new TestDef(text, expWidth));
    } /* addTestDef */

    /**
     * Adds a test to the current list.
     *
     * @param text Text to use as cell content for determining min width.
     * @param expWidth Expected minimum width result value.
     * @param expHeight Expected minimum height result value.
     *
     ***********************************************************************
     */
    public void addTestCase(String text, int expWidth, int expHeight)
    {
        mTestDefs.add(new TestDef(text, expWidth, expHeight));
    } /* addTestDef */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public boolean runTests() throws Exception
    {
        boolean result = true;

        startTest("TableCellRendWordWrap-Test-Suite");

        if (mTestDefs.isEmpty())
        {
            setDefaultTestDefs();
        }
        for (TestDef thisTest : mTestDefs)
        {
            result &= runTest(thisTest);
        }
        endTest();
        return result;
    } /* runTests */

    public boolean runTest(TestDef def) throws Exception
    {
        boolean result = true;

        startTest(def.getName());
        try
        {
            int minWidth =
                TableCellRendererWordWrap.getMinHeightRequiredWidth(
                    def.mTextStr);
            int minHeight =
                TableCellRendererWordWrap.getRequiredHeight(
                    def.mTextStr, minWidth);

            result &=
                assertEq(minWidth, def.mExpMinWidth, false, "minWidth: ");
            result &=
                assertEq(minHeight, def.mExpMinHeight, false, "minHeight: ");
        }
        catch (Exception ex)
        {
            result &= assertExcept(ex, null);
        }
        endTest();
        return result;
    } /* runTest */

    private void setDefaultTestDefs()
    {
        addTestCase("", 0);
        addTestCase(".", 5);
        addTestCase("i", 5);
        addTestCase("I", 5);
        addTestCase("E", 8);
        addTestCase("EE", 15);
        addTestCase("E\nE", 8);
        addTestCase("Minimum", 60);
        addTestCase("Minimum\nPlus", 60);

    } /* setDefaultTestDefs */
}
