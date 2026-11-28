/**
 * Copyright (C) 2026 Francis L. Belliveau
 *
 * @author Francis L. Belliveau
 * @since 20260126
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
package flb.tests.lzw;

import java.io.File;
//import java.io.IOException;
import java.io.Writer;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;

import flb.ascii.AsciiMethods;
import flb.ascii.CompactAscii;
import flb.test.TestCase;
import flb.util.Bytes;
import flb.util.DeltaNanoSecs;
import flb.util.Formatting;
import flb.util.IndentationMgr;
import flb.compression.old.LzwBytes;
import flb.util.TimePoint;

/*
 * Goal is to tabulate results of different LZW compression implementations.
 * Ultimately producing tables something like:
 *
 *      | File name |   Counts    |
 *      |           | char | byte |
 *      |-----------+------+------|
 *      |           |      |      |
 *       -------------------------
 *
 * The above table may not be useful.  It is missing "compacted" byte count.
 *
 * It may be better to provide a table for each file/input type:
 *      * Text files have three input types:
 *        - ASCII characters
 *        - Compacted ASCII bytes
 *        - Raw bytes
 *      * Binary files only have bytes
 *
 * Compression ratio for "compacted ASCII" may need to include the "compaction reduction".
 * However, the direct ratio may be useful for "random byte" statistics.
 *
 *
 * So, for each file, report something like:
 *
 *
 *  File: ""
 *      Char Cnt:
 *      Comp Cnt:
 *      Byte Cnt:
 *
 *      Compression Data:
 *      | Type | Reset | Compression  | First step inc; dict size
 *      |      | Count | Size | Ratio |
 *      |------+-------+------+-------|
 *      | Orig |
 *      | 8-12 |
 *      | 7-12 |
 *      | 7-11 |
 *      | Hex  |
 *      |HxChar|
 *
 *
 *
 */

/**
 * Test to obtain LZW-compression statistics for different implementations.
 *
 *
 ***************************************************************************
 */
public class LzwStatsCollector extends TestCase
{
    private static class SourceInfo
    {
        public final File mSource;
        public final boolean mAssumeBinary;
        public SourceInfo(File src, boolean assumeBin)
        {
            mSource = Objects.requireNonNull(src, "'source' must not be null");
            mAssumeBinary = assumeBin;
        }
    };

    private final List<String> mStringList = new LinkedList<>();
    private final List<SourceInfo> mSourceList = new LinkedList<>();

    private final List<LzwStatsInfo> mStatsList = new LinkedList<>();

    /**
     * Constructor for class LzwStatsCollector
     *
     *
     ***********************************************************************
     */
    public LzwStatsCollector(Writer writer)
    {
        super(new IndentationMgr(), writer, false);
    } /* LzwStatsCollector */

    /**
     * Gets the collected statistics info.
     *
     * @return List of {@link LzwStatsInfo} instances.
     *
     ***********************************************************************
     */
    public List<LzwStatsInfo> getStats()
    {
        return mStatsList;
    } /* getStats */

    /**
     * Adds compression data to the current into record.
     *
     * @param data {@link CompressionData} instance to add.
     *
     ***********************************************************************
     */
    protected void storeCompressionData(CompressionData data)
    {
        mStatsList.getLast().addCompressionData(data);
    } /* storeCompressionData */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public boolean runTests() throws Exception
    {
        startTest("LZW-Stats");
        if (mSourceList.isEmpty() && mStringList.isEmpty())
        {
            pubAssertResult(false, "No test info defined.");
        }
        else
        {
            mStatsList.clear();
            int strCount = 0;
            for (String thisStr: mStringList)
            {
                StringBuilder buff = new StringBuilder();
                String idStr = thisStr;
                buff.append("StringTC-");
                buff.append(Integer.toString(++strCount));
                buff.append(": '");
                if (32 < thisStr.length())
                {
                    idStr = thisStr.substring(0,32);
                }
                buff.append(idStr);
                buff.append("'");
                startTest(buff.toString());
                mStatsList.add(new LzwStatsInfo(idStr));
                processString(thisStr);
                endTest();
            }
            for (SourceInfo thisSrc : mSourceList)
            {
                publishStats(thisSrc);
            }
        }
        endTest();
        return true;
    } /* runTests */

    /**
     * Adds a test case that uses a string for input.
     *
     * This type of test case will generate two sets of byte-list tests; one
     * that simple uses the character bytes, and one that uses the
     * CompactAscii as input.
     *
     * @param testStr String to use for input.
     *
     ***********************************************************************
     */
    public void addTestCase(String testStr)
    {
        Objects.requireNonNull(testStr);
        mStringList.add(testStr);
    }

    /**
     * Adds a test source of data to process.
     *
     * @param src {@link File} identifying file or directory to use as
     *      source of information to process.
     *
     * @param assumeBin Set true to assume file has binary content rather
     *      than checking for text extension.
     *
     * @throws NullPointerException When src is null.
     *
     ***********************************************************************
     */
    public void addTestSource(File src, boolean assumeBin)
        throws NullPointerException
    {
        mSourceList.add(new SourceInfo(src, assumeBin));
    }

    /**
     * Publishes statistics from different LZW implementations for a
     * file, or all files in a directory.
     *
     *
     *
     ***********************************************************************
     */
    public void publishStats(SourceInfo source) throws Exception
    {
        File srcFile = source.mSource;
        if (srcFile.isDirectory())
        {
            //System.out.println("Dir:  " + srcFile.getName());
            startDir(srcFile);
            for (File thisFile : srcFile.listFiles())
            {
                publishStats(new SourceInfo(thisFile, source.mAssumeBinary));
            }
            endDir();
        }
        else
        {
            System.out.println(" File: " + srcFile.getName());
            startFile(srcFile, source.mAssumeBinary);
            processFile(srcFile, source.mAssumeBinary);
            endFile();
        }

    } /* publishStats */

    protected void processFile(File src, boolean assumeBin) throws Exception
    {
        if (assumeBin || !isTextFileName(src.getName()))
        {
            processBinFile(src);
        }
        else
        {
            processTextFile(src);
        }
    }

    protected void processTextFile(File src) throws Exception
    {
        announce("Text-File");
        pushIndent();
        try
        {
            String fileContent = Files.readString(src.toPath());
            mStatsList.add(new LzwStatsInfo(src, true));
            processString(fileContent);
        }
        catch (Exception ex)
        {
            assertExcept(ex, null);
        }
        popIndent();
    }

    protected void processBinFile(File src) throws Exception
    {
        announce("Bin-File");
        pushIndent();
        try
        {
            List<Byte> fileContent =
                Bytes.asList(Files.readAllBytes(src.toPath()));
            mStatsList.add(new LzwStatsInfo(src, false));
            processBytes(fileContent);
        }
        catch (Exception ex)
        {
            assertExcept(ex, null);
        }
        popIndent();
    }

    protected void announceLen(String lblPfx, int len)
    {
        StringBuilder buff = new StringBuilder();
        buff.append(lblPfx);
        buff.append("Len = ");
        buff.append(Integer.toString(len));
        announce(buff.toString());
    }

    protected void processString(String inputStr)
    {
        announceLen("char", inputStr.length());
        pubStats(AsciiMethods.strToByteList(inputStr), "chars", true);
        pubStats(CompactAscii.compactString(inputStr), "cchar", false);
    }
    protected void processBytes(List<Byte> bytes)
    {
        //announceLen("byte", inputStr.length());
        pubStats(bytes, "bytes", false);
    }
    protected void pubStats(List<Byte> bytes, String idStr, boolean isStr)
    {
        final boolean showProg = false;
        //StringBuilder buff = new StringBuilder();
        //buff.append(idStr);
        announceLen(idStr, bytes.size());

        pushIndent();
        TimePoint start = new TimePoint();
        if (showProg)
        {
            System.out.print("  .");
        }
        pubOrigStats(bytes, isStr);
        if (showProg)
        {
            System.out.print(".");
        }
        pubImpStats(bytes, 8, 12, isStr);
        pubImpStats(bytes, 8, 12, isStr, 9);
        if (isStr && flb.compression.LzwBytes.isInputCompatibleList(bytes, 7))
        {
            for (int i = 12; i > 10; --i)
            {
                if (showProg)
                {
                    System.out.print(".");
                }
                pubImpStats(bytes, 7, i, isStr);
            }
            pubImpStats(bytes, 7, 12, isStr, 8);
        }
        if (showProg)
        {
            System.out.print(".");
        }
        //pubNibbleStats(bytes, false, isStr);
        announce("Hex not yet implemented.");
        if (showProg)
        {
            System.out.println(
                "! elapsed=" + start.getElapsedTime().toSecsString() + " secs");
        }
        popIndent();
    }

    protected boolean pubOrigStats(List<Byte> bytesIn, boolean isStr)
    {
        startTest("LzwOrig");

        TimePoint start = new TimePoint();
        List<Byte> compList = LzwBytes.compress(bytesIn);
        int compResetCnt = LzwBytes.getResetCount();
        List<Byte> decList = LzwBytes.decompress(compList);
        int decResetCnt = LzwBytes.getResetCount();
        DeltaNanoSecs execTime = start.getElapsedTime();

        CompressionData compData =
            new CompressionData(
                ImplementationType.LzwOrig, bytesIn.size(), isStr);
        compData.setSignificantBitsIn(8);
        compData.setMaxCodeBitCount(12);

        boolean success =
            assertOkayResults(
                bytesIn, compList, decList, compResetCnt, decResetCnt,
                execTime, compData);
        endTest();
        return success;
    } /* pubOrigStats */

    protected boolean assertOkayResults(
        List<Byte> bytesIn,
        List<Byte> compList,
        List<Byte> decList,
        int compResetCnt,
        int decResetCnt,
        DeltaNanoSecs elapsed,
        CompressionData compData)
    {
        /*
        double compRatio =
            ((double)bytesIn.size()) / ((double)compList.size());
        */
        compData.setCompressedByteCount(compList.size());
        compData.setResetCount(compResetCnt);
        compData.setElapsedNanos(elapsed);
        double compRatio = compData.getCompressionRatio();
        storeCompressionData(compData);

        announceLen("comp", compList.size());
        announce("compRatio = " + Formatting.formatDbl(compRatio, 3));
        announce(" resetCnt = " + Integer.toString(compResetCnt));
        announce("  elapsed = " + elapsed.toSecsString() + " secs");

        /*
         * First check is:
         *   if input size is zero, then comp size should be zero,
         *   otherwise both should not be zero.
         *
         * Second check is if input bytes equal decompressed bytes.
         */
        boolean success =
            ((0 == bytesIn.size()) == (0 == compList.size()));

        pubAssertResult(success, "Compression-List size okay");
        //TimePoint start = new TimePoint();
        success &= assertEq(bytesIn, decList, "Input equals Decompressed");
        //DeltaNanoSecs lae = start.getElapsedTime();
        success &= assertEq(
            compResetCnt, decResetCnt, false, "reset counts c=d");

        //System.out.print(" lae=" + lae.toSecsString() + "s ");
        return success;
    }

    protected boolean pubImpStats(
        List<Byte> bytesIn, int inBitCnt, int maxCodeBitCnt, boolean isStr)
    {
        return pubImpStats(bytesIn, inBitCnt, maxCodeBitCnt, isStr, 0);
    }

    protected boolean pubImpStats(
        List<Byte> bytesIn, int inBitCnt,
        int maxCodeBitCnt, boolean isStr, int minCodeBitCnt)
    {
        StringBuilder buff = new StringBuilder();
        buff.append("LzwImp_");
        buff.append(Integer.toString(inBitCnt));
        buff.append("_");
        buff.append(Integer.toString(minCodeBitCnt));
        buff.append("_");
        buff.append(Integer.toString(maxCodeBitCnt));

        startTest(buff.toString() + "_1");

        flb.compression.old.LzwBytesImplementation lzwBytes1 =
            new flb.compression.old.LzwBytesImplementation(
                inBitCnt, maxCodeBitCnt);

        CompressionData compData =
            new CompressionData(
                ImplementationType.LzwImp1, bytesIn.size(), isStr);
        compData.setSignificantBitsIn(inBitCnt);
        compData.setMaxCodeBitCount(maxCodeBitCnt);

        TimePoint start = new TimePoint();
        List<Byte> compList = lzwBytes1.compress(bytesIn);
        int compResetCnt = lzwBytes1.getResetCount();
        List<Byte> decList = lzwBytes1.decompress(compList);
        int decResetCnt = lzwBytes1.getResetCount();
        DeltaNanoSecs execTime = start.getElapsedTime();

        boolean success =
            assertOkayResults(
                bytesIn, compList, decList, compResetCnt, decResetCnt,
                execTime, compData);
        endTest();

        startTest(buff.toString() + "_2");

        flb.compression.LzwBytes lzwBytes2 =
            new flb.compression.LzwBytes(inBitCnt, maxCodeBitCnt, minCodeBitCnt);

        compData =
            new CompressionData(
                ImplementationType.LzwImp2, bytesIn.size(), isStr);
        compData.setSignificantBitsIn(inBitCnt);
        compData.setMaxCodeBitCount(maxCodeBitCnt);

        start = new TimePoint();
        compList = lzwBytes2.compress(bytesIn);
        compResetCnt = lzwBytes2.getResetCount();
        decList = lzwBytes2.decompress(compList);
        decResetCnt = lzwBytes2.getResetCount();
        execTime = start.getElapsedTime();

        success &=
            assertOkayResults(
                bytesIn, compList, decList, compResetCnt, decResetCnt,
                execTime, compData);
        endTest();
        return success;
    } /* pubImpStats */

    protected void pubHexStats(List<Byte> bytesIn, boolean isStr)
    {
        pubAssertResult(false, "pubHexStats not implemented.");
    } /* pubHexStats */

    protected void startDir(File src)
    {
        announce("Directory " + src.toString());
        pushIndent();
    }
    protected void endDir()
    {
        popIndent();
    }

    protected void startFile(File src, boolean isBin)
    {
        announce((isBin ? "bin-" : "") + "File " + src.toString());
        pushIndent();
    }
    protected void endFile()
    {
        popIndent();
    }

    private static Set<String> TEXT_FILE_EXTS =
        new TreeSet<>(Arrays.asList(
            "txt", "log", "html", "htm", "xml",
            "h", "cpp", "cc", "py", "java"));

    protected static boolean isTextFileName(String fileName)
    {
        String[] parts = fileName.split("\\.");
        String ext = parts[parts.length - 1].toLowerCase();
        return TEXT_FILE_EXTS.contains(ext);
    } /* isTextFileName */

}
