/**
 *
 * Copyright (C) 2026 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20260215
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
package flb.tests.lzw;

import java.io.File;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
/*
import java.util.Arrays;
import java.util.Set;
import java.util.TreeSet;

import flb.ascii.AsciiMethods;
import flb.ascii.CompactAscii;
import flb.test.TestCase;
import flb.util.Bytes;
import flb.util.DeltaNanoSecs;
import flb.util.Formatting;
import flb.util.IndentationMgr;
import flb.util.LzwBytes;
import flb.util.LzwBytesImplementation;
import flb.util.TimePoint;
*/
import flb.util.DeltaNanoSecs;

/**
 * Object to contain LZW operational statistics information.
 *
 * This collects information about different LZW processes to enable
 * comparison, plotting, etc.
 *
 ***************************************************************************
 */
public class LzwStatsInfo
{
    private final boolean mIsFile;
    private final boolean mIsText;
    private final String mName;
    private final List<CompressionData> mDataList = new LinkedList<>();

    private int mByteCount = 0;
    private int mCharCount = 0;
    private int mCompactCount = 0;


    // not: publishStats(thisSrc);
    // -> processFile(File src); ...->processTextFile(src)->processString()...
    //                           or -> processBinFile(src)->processBytes()->
    //                                                  pubStats(bytes, false)
    //
    // :: Called by processTextFile() and processBinFile()
    /**
     * Constructor for class LzwStatsInfo for a file.
     *
     * @param testFile {@link File} used for content.
     *
     ***********************************************************************
     */
    public LzwStatsInfo(File testFile, boolean isText)
    {
        mIsFile = true;
        mIsText = isText;
        mName = testFile.getName();
        //mByteCount = 0;
        //mCharCount = 0;
        //mCompactCount = 0;
        
    } /* LzwStatsInfo */

    // runTests()->processString(thisStr); -> pubStats(chars, true)
    //                                  and -> pubStats(cchars, false)
    // ... pubStats(bytes, id, isStr) ->
    //                          pubOrigStates(bytes);
    //                          pubImpStats(bytes, 8, 12);
    //                      ? i=12,11 : pubImpStats(bytes, 7, i);
    //                      pubHexStats(bytes, false);
    //
    // :: Called by runTests() before calling processString()
    /**
     * Constructor for class LzwStatsInfo for a string.
     *
     * @param testString String used for content.
     *
     ***********************************************************************
     */
    public LzwStatsInfo(String testString)
    {
        mIsFile = false;
        mIsText = true;
        mName = testString;
        //mByteCount = 0;
        //mCharCount = testString.length();
        //mCompactCount = 0;
        
    } /* LzwStatsInfo */

    // pubState(bytes, idStr, isStr) ->
    //                              pubOrigStats(bytes);
    //                              pubImpStats(bytes, inBitCnt, codeBitCnt);
    //                              pubNibbleStats(bytes, codeBitCnt);
    //
    // :: Called by pubStats()
    /**
     * Adds a new compression data-point to this information container.
     *
     * @param data {@link CompressionData} instance to add.
     *
     ***********************************************************************
     */
    public void addCompressionData(CompressionData data)
        throws NullPointerException, IllegalArgumentException
    {
        mDataList.add(
            Objects.requireNonNull(data, "'data' must not be null."));
    } /* addNewData */
}
