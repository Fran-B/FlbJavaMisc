/**
 *
 * Copyright (C) 2026 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20260112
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
import java.util.LinkedList;
import java.util.List;

import flb.test.TestCase;
import flb.util.Formatting;
import flb.util.IndentationMgr;

/**
 * {@link TestCase} containing tests for methods in the {@link Formatting}
 * interface.
 *
 ***************************************************************************
 */
public class UtilFormattingTests extends TestCase
{
    /**
     * Default constructor for class UtilFormattingTests
     *
     ***********************************************************************
     */
    public UtilFormattingTests()
    { 
        super(new IndentationMgr());
        mVerbose = true;
    } /* UtilFormattingTests */

    /**
     * Constructor for class UtilFormattingTests that outputs to a
     * {@link Writer}.
     *
     * @param writer {@link Writer} where output should be written.
     *
     ***********************************************************************
     */
    public UtilFormattingTests(Writer writer)
    { 
        super(new IndentationMgr(), writer, true);

    } /* UtilFormattingTests */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public boolean runTests()
    {
        boolean success = true;

        startTest("Formatting");

        success &= runAppendPaddingTests();
        success &= runAppendToWidthTests();
        success &= runCenterTests();
        success &= runFillTests();
        success &= runFormatDblTests();
        success &= runPrefixToWidthTests();
        success &= runZeroPfxNumStrTests();
        success &= runHexNumStrMinWidthTests();

        endTest();
        return success;

    } /* runTests */

    protected boolean runAppendPaddingTests()
    {
        boolean success = true;

        startTest("AppendPaddingTests");

        StringBuilder builder = new StringBuilder();

        Formatting.appendPadding(builder, 3, '.');
        success &= assertStrEq(builder.toString(), "...");
        Formatting.appendPadding(builder, 2, ':');
        success &= assertStrEq(builder.toString(), "...::");
        Formatting.appendPadding(builder, 0, '?');
        success &= assertStrEq(builder.toString(), "...::");

        endTest();
        return success;

    } /* runAppendPaddingTests */

    protected boolean runAppendToWidthTests()
    {
        boolean success = true;

        startTest("AppendToWidthTests");

        success &=
            assertStrEq(Formatting.appendToWidth('.', 5, "3-5"), "3-5..");
        success &=
            assertStrEq(Formatting.appendToWidth('.', 0, "3-0"), "3-0");
        success &=
            assertStrEq(Formatting.appendToWidth('.', 0, ""), "");

        endTest();
        return success;

    } /* runAppendToWidthTests */

    protected boolean runCenterTests()
    {
        boolean success = true;

        startTest("CenterTests");

        success &= assertStrEq(Formatting.center("3-5", 5), " 3-5 ");
        success &= assertStrEq(Formatting.center("3-6", 6), " 3-6  ");

        success &= assertStrEq(
            Formatting.center("4-7L", 7, true), "  4-7L ");
        success &= assertStrEq(
            Formatting.center("4-8L", 8, true), "  4-8L  ");
        success &= assertStrEq(
            Formatting.center("4-7R", 7, false), " 4-7R  ");
        success &= assertStrEq(
            Formatting.center("4-8R", 8, false), "  4-8R  ");

        success &= assertStrEq(
            Formatting.center("5-0.L", 0, true, '.'), "5-0.L");
        success &= assertStrEq(
            Formatting.center("5-1.R", 1, false, '.'), "5-1.R");

        success &= assertStrEq(
            Formatting.center("5-5.L", 5, true, '.'), "5-5.L");
        success &= assertStrEq(
            Formatting.center("5-6.L", 6, true, '.'), ".5-6.L");
        success &= assertStrEq(
            Formatting.center("5-7.L", 7, true, '.'), ".5-7.L.");
        success &= assertStrEq(
            Formatting.center("5-8.L", 8, true, '.'), "..5-8.L.");

        success &= assertStrEq(
            Formatting.center("5-5.R", 5, false, '.'), "5-5.R");
        success &= assertStrEq(
            Formatting.center("5-6.R", 6, false, '.'), "5-6.R.");
        success &= assertStrEq(
            Formatting.center("5-7.R", 7, false, '.'), ".5-7.R.");
        success &= assertStrEq(
            Formatting.center("5-8.R", 8, false, '.'), ".5-8.R..");

        endTest();
        return success;

    } /* runCenterTests */

    protected boolean runFillTests()
    {
        boolean success = true;

        startTest("FillTests");

        success &= assertStrEq(Formatting.fill('5', 5), "55555");
        success &= assertStrEq(Formatting.fill('2', 2), "22");
        success &= assertStrEq(Formatting.fill('1', 1), "1");
        success &= assertStrEq(Formatting.fill('0', 0), "");

        endTest();
        return success;

    } /* runFillTests */

    protected boolean runFormatDblTests()
    {
        boolean success = true;

        startTest("FormatDblTests");

        success &= assertStrEq(Formatting.formatDbl(0.6, 0), "1");
        success &= assertStrEq(Formatting.formatDbl(1.5, 1), "1.5");
        success &= assertStrEq(Formatting.formatDbl(2.5, 2), "2.50");

        success &= assertStrEq(Formatting.formatDbl(-6.5, 2, 6), " -6.50");
        success &= assertStrEq(Formatting.formatDbl(-7.5, 2, 7), "  -7.50");

        success &=
            assertStrEq(Formatting.formatDbl(8.5, 2, 8, false), "8.50    ");

        endTest();
        return success;

    } /* runFormatDblTests */

    protected boolean runPrefixToWidthTests()
    {
        boolean success = true;

        startTest("PrefixToWidthTests");

        success &=
            assertStrEq(Formatting.prefixToWidth('.', 0, "0"), "0");
        success &=
            assertStrEq(Formatting.prefixToWidth('.', 1, "1"), "1");
        success &=
            assertStrEq(Formatting.prefixToWidth('.', 2, "2"), ".2");
        success &=
            assertStrEq(Formatting.prefixToWidth('.', 3, "3"), "..3");
        success &=
            assertStrEq(Formatting.prefixToWidth('.', 4, "44"), "..44");
        success &=
            assertStrEq(Formatting.prefixToWidth('.', 5, "55"), "...55");

        endTest();
        return success;

    } /* runPrefixToWidthTests */

    protected boolean runZeroPfxNumStrTests()
    {
        boolean success = true;

        startTest("ZeroPfxNumStrTests");

        success &= assertStrEq(Formatting.zeroPfxNumStr(0,  0), "0");
        success &= assertStrEq(Formatting.zeroPfxNumStr(1,  1), "1");
        success &= assertStrEq(Formatting.zeroPfxNumStr(2,  2), "02");
        success &= assertStrEq(Formatting.zeroPfxNumStr(4, 44), "0044");
        success &= assertStrEq(Formatting.zeroPfxNumStr(5, 55), "00055");

        endTest();
        return success;

    } /* runZeroPfxNumStrTests */

    protected boolean runHexNumStrMinWidthTests()
    {
        boolean success = true;

        startTest("HexNumStrMinWidthTests");

        success &= assertStrEq(Formatting.hexNumStrMinWidth(0, 0), "0");
        success &= assertStrEq(Formatting.hexNumStrMinWidth(1, 1), "1");
        success &= assertStrEq(Formatting.hexNumStrMinWidth(2, 2), "02");
        success &= assertStrEq(Formatting.hexNumStrMinWidth(3, 3), "003");

        success &= assertStrEq(Formatting.hexNumStrMinWidth(0, -1), "f");
        success &= assertStrEq(Formatting.hexNumStrMinWidth(1, -1), "f");
        success &= assertStrEq(Formatting.hexNumStrMinWidth(2, -2), "fe");
        success &= assertStrEq(Formatting.hexNumStrMinWidth(3, -3), "ffd");


        success &= assertStrEq(Formatting.hexNumStrMinWidth(0, 0x0), "0");
        success &= assertStrEq(Formatting.hexNumStrMinWidth(1, 0x1), "1");
        success &= assertStrEq(Formatting.hexNumStrMinWidth(2, 0x2), "02");
        success &= assertStrEq(Formatting.hexNumStrMinWidth(3, 0x3), "003");

        success &= assertStrEq(Formatting.hexNumStrMinWidth(3, 0x0F0), "0f0");
        success &= assertStrEq(Formatting.hexNumStrMinWidth(3, 0x080), "080");

        success &= assertStrEq(Formatting.hexNumStrMinWidth(2, -6), "fa");
        success &= assertStrEq(Formatting.hexNumStrMinWidth(2, -7), "f9");
        success &= assertStrEq(Formatting.hexNumStrMinWidth(2, -8), "f8");
        success &= assertStrEq(Formatting.hexNumStrMinWidth(2, -9), "f7");

        success &= assertStrEq(Formatting.hexNumStrMinWidth(1, -6), "a");
        success &= assertStrEq(Formatting.hexNumStrMinWidth(1, -7), "9");
        success &= assertStrEq(Formatting.hexNumStrMinWidth(1, -8), "8");
        success &= assertStrEq(Formatting.hexNumStrMinWidth(1, -9), "f7");

        success &= assertStrEq(Formatting.hexNumStrMinWidth(5, -27), "fffe5");
        success &= assertStrEq(Formatting.hexNumStrMinWidth(5, -43), "fffd5");
        success &= assertStrEq(Formatting.hexNumStrMinWidth(5,-122), "fff86");
        success &= assertStrEq(Formatting.hexNumStrMinWidth(5,-135), "fff79");

        success &= assertStrEq(Formatting.hexNumStrMinWidth(1, -27), "e5");
        success &= assertStrEq(Formatting.hexNumStrMinWidth(1, -43), "d5");
        success &= assertStrEq(Formatting.hexNumStrMinWidth(1,-122), "86");
        success &= assertStrEq(Formatting.hexNumStrMinWidth(1,-135), "f79");

        endTest();
        return success;

    } /* runHexNumStrMinWidthTests */
}
