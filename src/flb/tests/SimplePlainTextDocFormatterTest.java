/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20250607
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
//import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

//import flb.enc.Rotations;
import flb.doc.text.FormattedDocPage;
import flb.doc.text.SimplePlainTextDocFormatter;
import flb.test.TestCase;
import flb.util.IndentationMgr;
import flb.util.RectDimInt;

/**
 * Implements tests for the {@link SimplePlainTextDocFormatter} class.
 *
 *
 ***************************************************************************
 */
public class SimplePlainTextDocFormatterTest extends TestCase
{
    private int mCaseNum = 0;

    /**
     * Default constructor for class SimplePlainTextDocFormatterTest
     *
     *
     ***********************************************************************
     */
    public SimplePlainTextDocFormatterTest()
    {
        super(new IndentationMgr());
        mVerbose = true;
        
    } /* SimplePlainTextDocFormatterTest */

    /**
     * Constructor for class SimplePlainTextDocFormatterTest
     *
     * @param writer {@link Writer} to use for test output.
     *
     ***********************************************************************
     */
    public SimplePlainTextDocFormatterTest(Writer writer)
    {
        super(new IndentationMgr(), writer);
        mVerbose = true;
        
    } /* SimplePlainTextDocFormatterTest */

    /*
     ***********************************************************************
     * Method(s) required by parent
     ***********************************************************************
     */
    public boolean runTests()
    {
        boolean result = true;

        startTest("SimplePlainTextDocFormatterTest");

        for (SptDocFormatterTestCase thisTest : getTestCases())
        {
            startTest("Test-Case " + Integer.toString(mCaseNum++));
            try
            {
                SimplePlainTextDocFormatter formatter =
                    new SimplePlainTextDocFormatter();
                /*
                  public final String mContentStr;
                  public final List<FormattedDocPage> mPages;
                  public final int mDocWidth;
                  public final int mDocPageHeight;
                 */
                formatter.addContent(thisTest.mContentStr);
                formatter.endPage();
                List<FormattedDocPage> pages =
                    formatter.getFormattedDocPages(thisTest.mDocDims);
                boolean pass =
                    assertEq(pages, thisTest.mPages, "Formatted pages");
                result &= pass;

                if (!pass)
                {
                    pushIndent();
                    if (pages.size() != thisTest.mPages.size())
                    {
                        StringBuilder buff = new StringBuilder();
                        buff.append("Formatted page count mismatch; ");
                        buff.append("exp=");
                        buff.append(Integer.toString(thisTest.mPages.size()));
                        buff.append(", got=");
                        buff.append(Integer.toString(pages.size()));

                        pubAssertResult(false, buff.toString());
                    }
                    else
                    {
                        Iterator<FormattedDocPage> expIt =
                            thisTest.mPages.iterator();
                        Iterator<FormattedDocPage> actIt = pages.iterator();
                        for (int pageNum = 0;
                             pages.size() > pageNum;
                             ++pageNum)
                        {
                            FormattedDocPage expPage = expIt.next();
                            FormattedDocPage actPage = actIt.next();

                            if (expPage.size() != actPage.size())
                            {
                                StringBuilder buff = new StringBuilder();
                                buff.append("Formatted page ");
                                buff.append(Integer.toString(pageNum));
                                buff.append(" line count mismatch; ");
                                buff.append("exp=");
                                buff.append(Integer.toString(expPage.size()));
                                buff.append(", got=");
                                buff.append(Integer.toString(actPage.size()));

                                pubAssertResult(false, buff.toString());
                                dumpPage(pageNum, expPage, "Exp Page");
                                dumpPage(pageNum, actPage, "Got Page");
                            }
                            else if (!expPage.equals(actPage))
                            {
                                announce(
                                    "Formatted page "
                                    + Integer.toString(pageNum)
                                    + " content mismatch:");

                                Iterator<String> expLineIt =
                                    expPage.iterator();
                                Iterator<String> actLineIt =
                                    actPage.iterator();
                                pushIndent();

                                while(expLineIt.hasNext())
                                {
                                    assertStrEq(
                                        actLineIt.next(), expLineIt.next());
                                }
                                popIndent();
                            }
                        }
                        popIndent();
                    }
                }
                result &= assertNoExcept(thisTest.mExceptMsg);
            }
            catch (Exception ex)
            {
                result &= assertExcept(ex, thisTest.mExceptMsg);
            }
            endTest();
        }

        endTest();
        return result;
    } /* runTests */

    /*
     ***********************************************************************
     * Internal implementation members
     ***********************************************************************
     */
    private void dumpPage(int pageNum, FormattedDocPage page, String label)
    {
        StringBuilder buff = new StringBuilder();

        pushIndent();
        buff.append("TestCase ");
        buff.append(Integer.toString(mCaseNum));
        buff.append(", page ");
        buff.append(Integer.toString(pageNum));
        buff.append(" ");
        buff.append(label);
        buff.append(":");
        announce(buff.toString());

        pushIndent();
        for (String thisLine : page)
        {
            announce("'" + thisLine + "'");
        }
        popIndent();
        popIndent();

    } /* dumpPage */

    private static class SptDocFormatterTestCase
    {
        public final String mContentStr;
        public final List<FormattedDocPage> mPages;
        //public final String mPrintStr;
        public final String mExceptMsg;
        public final RectDimInt mDocDims;

        public SptDocFormatterTestCase(
            String content, RectDimInt docDims)
        {
            mContentStr = content;
            mDocDims = docDims;
            mExceptMsg = "";
            mPages = new LinkedList<>();
            mPages.add(new FormattedDocPage(docDims.getHeight()));
            if (!content.isEmpty())
            {
                mPages.get(0).add(content);
            }
        } /* SptDocFormatterTestCase */

        public SptDocFormatterTestCase(
            String content, String pageContent, RectDimInt docDims)
        {
            mContentStr = content;
            mDocDims = docDims;
            mExceptMsg = "";
            mPages = new LinkedList<>();
            mPages.add(new FormattedDocPage(docDims.getHeight()));
            mPages.get(0).addAll(Arrays.asList(pageContent.split("\n")));

        } /* SptDocFormatterTestCase */

        public SptDocFormatterTestCase(
            String content, RectDimInt docDims, String exceptMsg)
        {
            mContentStr = content;
            mDocDims = docDims;
            mExceptMsg = exceptMsg;
            mPages = new LinkedList<>();
            
        } /* SptDocFormatterTestCase */

        /*
        public SptDocFormatterTestCase()
        {
        } /* SptDocFormatterTestCase */

    }; /* class SptDocFormatterTestCase */

    private List<SptDocFormatterTestCase> getTestCases()
    {
        List<SptDocFormatterTestCase> result = new LinkedList<>();

        result.add(
            new SptDocFormatterTestCase(
                "First simple no-wrap test without indent.",
                new RectDimInt(60, 10)
            ));
        result.add(
            new SptDocFormatterTestCase(
                "    Simple no-wrap test with indent.",
                new RectDimInt(60, 10)
            ));
        result.add(
            new SptDocFormatterTestCase(
                "    Simple wrap test with indent.",
                "    Simple wrap test\n    with indent.",
                new RectDimInt(20, 10)
            ));
        result.add(
            new SptDocFormatterTestCase(
                "    * Bullet list with first bullet indent.\n" +
                "    * 2nd bullet."
                ,
                "    * Bullet list with\n" +
                "      first bullet indent.\n" +
                "    * 2nd bullet.",
                new RectDimInt(27, 10)
            ));
        result.add(
            new SptDocFormatterTestCase(
                "Plain para at left.\n" +
                "    Indent wrapped paragraph.\n" +
                "    * Bullet list with first bullet indent.\n" +
                "    * 2nd bullet."
                ,
                "Plain para at left.\n" +
                "    Indent wrapped\n" +
                "    paragraph.\n" +
                "    * Bullet list with\n" +
                "      first bullet indent.\n" +
                "    * 2nd bullet.",
                new RectDimInt(27, 10)
            ));
        //5
        result.add(
            new SptDocFormatterTestCase(
                "Plain para at left. Num-list needs symbol.\n" +
                "    Indent wrapped paragraph.\n" +
                "    1 Not num-list with wrapped para.\n" +
                "    2 2nd list item."
                ,
                "Plain para at left.\n" +
                "Num-list needs symbol.\n" +
                "    Indent wrapped\n" +
                "    paragraph.\n" +
                "    1 Not num-list with\n" +
                "    wrapped para.\n" +
                "    2 2nd list item.",
                new RectDimInt(27, 10)
            ));
        result.add(
            new SptDocFormatterTestCase(
                "Plain para at left. Num-list needs symbol.\n" +
                "    Indent wrapped paragraph.\n" +
                "    1. Not num-list with wrapped para.\n" +
                "    2. 2nd list item."
                ,
                "Plain para at left.\n" +
                "Num-list needs symbol.\n" +
                "    Indent wrapped\n" +
                "    paragraph.\n" +
                "    1. Not num-list with\n" +
                "       wrapped para.\n" +
                "    2. 2nd list item.",
                new RectDimInt(27, 10)
            ));
        result.add(
            new SptDocFormatterTestCase("", new RectDimInt(27, 10)
            ));
        // more complex bullet list tests
        return result;
    }
}
