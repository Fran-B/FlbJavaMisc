/**
 *
 * Copyright (C) 2024 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20240119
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
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import flb.ascii.AsciiCharList;
import flb.ascii.CompactAscii;
import flb.enc.CharMap;
import flb.enc.PrimeIntGenerator;
import flb.seq.LinearCongruentialGen;
import flb.seq.SeqCollectionLcg;
import flb.test.TestCase;
import flb.util.IndentationMgr;

/**
 * Test suite for CharMap.
 *
 *
 ***************************************************************************
 */
public class CharMapTest extends TestCase
{
    private static final AsciiCharList USEABLE_CHAR_LIST =
        new AsciiCharList(
            (char)(AsciiCharList.CHAR_NULL + 1),
            (char)(AsciiCharList.CHAR_DELETE - 1));

    private static final AsciiCharList NORMAL_CHAR_LIST =
        new AsciiCharList(
            ' ',
            (char)(AsciiCharList.CHAR_DELETE - 1),
            2);

    private static final AsciiCharList VISIBLE_CHAR_LIST =
        new AsciiCharList(
            (char)(' ' + 1),
            (char)(AsciiCharList.CHAR_DELETE - 1));

    private static final AsciiCharList SPACE_OVERLOAD_LIST =
        new AsciiCharList(' ', ' ', 8);

    static
    {
        // initialize list of valid chars
        // add desired control chars
        NORMAL_CHAR_LIST.add('\n');
        NORMAL_CHAR_LIST.add('\t');

        // initialize list of space overloads
        for (char i = 1; i < 8; ++i)
        {
            SPACE_OVERLOAD_LIST.add(i);
        }
    }

    /**
     * Default constructor for class CharMapTest
     *
     *
     ***********************************************************************
     */
    public CharMapTest()
    {
        super(new IndentationMgr());
        mVerbose = true;
    } /* CharMapTest */

    /**
     * Writer constructor for class CharMapTest
     *
     * @param writer Writer for use during terst output.
     *
     ***********************************************************************
     */
    public CharMapTest(Writer writer)
    {
        super(new IndentationMgr(), writer);
    } /* CharMapTest */


    /*
     ***********************************************************************
     * Method required by parent
     ***********************************************************************
     */
    public boolean runTests()
    {
        boolean result = true;

        startTest("Char Map Tests");
        LinearCongruentialGen lcg =
            new LinearCongruentialGen(65521, 11, 128, 1);

        result &= execTestCase(lcg, VISIBLE_CHAR_LIST, false, "ABCD");
        result &=
            execTestCase(lcg, NORMAL_CHAR_LIST, true,
                         "ABCD is a test string.  DEF is not.");

        endTest();
        return result;
    } /* runTests */

    protected boolean execTestCase(
        LinearCongruentialGen lcg,
        List<Character> validList,
        boolean overloadSpaces,
        String str)
    {
        boolean result = true;
        startTest("Case " + str + ", " + Boolean.toString(overloadSpaces));

        try
        {
            SeqCollectionLcg<Character> charSeq =
                new SeqCollectionLcg<Character>(USEABLE_CHAR_LIST, lcg);

            CharMap mapper =
                (overloadSpaces
                 ? new CharMap(
                     validList, charSeq, CompactAscii.BAD_CHAR_SET,
                     Arrays.asList(SPACE_OVERLOAD_LIST))
                 : new CharMap(
                     validList, charSeq, CompactAscii.BAD_CHAR_SET, null));

            String encoded = mapper.encode(str);
            if (true)
            {
                dumpBytes("input", str);
                dumpBytes("encoded", encoded);
            }
            String decoded = mapper.decode(encoded);

            if (true)
            {
                // dumpBytes("input", str);
                //dumpBytes("encoded", encoded);
                dumpBytes("decoded", decoded);
            }
            result &= assertStrNotEq(encoded, str);
            result &= assertStrEq(decoded, str);
        }
        catch (Exception ex)
        {
            result = false;
            announce(
                "Exception during test case execution; "
                + ex.getLocalizedMessage());
        }
        endTest();
        System.out.println("*** TC done " + (result ? 'P' : 'F') + " ***");
        return result;
        
    } /* execTestCase */
}
