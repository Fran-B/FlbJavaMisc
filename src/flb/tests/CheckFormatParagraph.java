/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20250315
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

import java.util.ArrayList;
import java.util.List;
import java.util.LinkedList;

import java.io.Writer;
import flb.seq.IntSequence;
import flb.test.TestCase;
import flb.util.IndentationMgr;

import flb.doc.text.ParagraphFormatter;
import flb.doc.text.PlainTextFormatter;
import flb.util.Formatting;


/**
 * Test Suite to check paragraph formatting, etc.
 *
 *
 ***************************************************************************
 */
public class CheckFormatParagraph extends TestCase
{
    /**
     * Constructor for class CheckFormatParagraph
     *
     * @param writer Writer to use for publishing output.
     *
     ***********************************************************************
     */
    public CheckFormatParagraph(Writer writer)
    {
        super(new IndentationMgr(), writer, true);
    } /* CheckFormatParagraph */

    /*
     ***********************************************************************
     * Methods required by parent
     ***********************************************************************
     */
    public boolean runTests()
    {
        boolean result = true;
        startTest("Check Fmt-Para");
        execTest1();
        execTest2();
        endTest();

        return result;
    }

    private void execTest1()
    {
        final String content = "The word abracadabra is a magic thing.";
        final int maxWidth = 12;
        final ParagraphFormatter formatter = new ParagraphFormatter(maxWidth);
        ArrayList<String> results = null;

        startTest("Group 1");
        for (int i = 1; i < maxWidth; ++i)
        {
            formatter.setMaxWidth(i);
            List<String> newList =
                markPara(formatter.formatParagraph(content), i);

            if (null == results)
            {
                results =
                    new ArrayList<>(
                        PlainTextFormatter.prefixEach(newList, "|"));
            }
            else
            {
                appendAll(results, newList);
            }
            //System.out.println("\n1:" + Integer.toString(i));
        }
        announce(results);
        endTest();
    } /* execTest1 */

    private void execTest2()
    {
        final String content =
            "\tOne must expect things.\n\tIndented at times.\n";
        final ParagraphFormatter formatter = new ParagraphFormatter(10);
        ArrayList<String> results = null;

        startTest("Group 2");
        //int width = 5;
        for (int width = 5; 21 > width; width += 5)
        {
            formatter.setMaxWidth(width);
            List<String> newList =
                markPara(formatter.formatParagraph(content), width);

            if (null == results)
            {
                results =
                    new ArrayList<>(
                        PlainTextFormatter.prefixEach(newList, "|"));
            }
            else
            {
                appendAll(results, newList);
            }
            //System.out.println("\n2:" + Integer.toString(width));
        }
        announce(results);
        endTest();
    } /* execTest2 */

    private List<String> markPara(List<String> para, int width)
    {
        LinkedList<String> newList = new LinkedList<>();
        newList.add(Formatting.center(Integer.toString(width), width));
        newList.add(Formatting.fill('=', width));
        newList.addAll(PlainTextFormatter.padFixedWidth(para, width));
        return PlainTextFormatter.appendToEach(newList, "|");
    } /* markPara */

    private void appendAll(ArrayList<String> dest, List<String> src)
    {
        if (dest.size() < src.size())
        {
            throw new RuntimeException("Dest list smaller than source.");
        }
        int i = 0;
        for (String thisStr : src)
        {
            StringBuilder buff = new StringBuilder();
            buff.append(dest.get(i));
            buff.append(thisStr);
            dest.set(i, buff.toString());
            ++i;
        }
    } /* appendAll */
}
