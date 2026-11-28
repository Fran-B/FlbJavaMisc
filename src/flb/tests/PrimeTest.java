/**
 * Copyright (C) 2024 Francis L. Belliveau
 *
 * @author Francis L. Belliveau
 * @since 20240106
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
import java.util.List;

import flb.enc.PrimeIntGenerator;
import flb.test.TestCase;
import flb.util.IndentationMgr;

/**
 * Test suite for PrimeIntGenerator.
 *
 *
 ***************************************************************************
 */
public class PrimeTest extends TestCase
{
    private final int mLimit;
    private String mHtmlResults = "No HTML results yet";

    /**
     * Constructor for class PrimeTest
     *
     * @param limit Maximum potential prime value allowed.
     *
     ***********************************************************************
     */
    public PrimeTest(int limit)
    {
        super(new IndentationMgr());
        mLimit = limit;
    } /* PrimeTest */

    /**
     * Constructor for class PrimeTest with alternat output writer.
     *
     * @param limit Maximum potential prime value allowed.
     * @param writer Writer to use for output.
     *
     ***********************************************************************
     */
    public PrimeTest(int limit, Writer writer)
    {
        super(new IndentationMgr(), writer);
        mLimit = limit;
    } /* PrimeTest */

    public int genPrimeListing()
    {
        startTest("Prime Gen below " + Integer.toString(mLimit));

        long start = System.currentTimeMillis();
        List<Integer> primes = PrimeIntGenerator.generatePrimes(mLimit);
        long finish = System.currentTimeMillis();
        double elapsedSecs = (finish - start) / 1000.0;

        announce(
            "Completed; "
            + Integer.toString(primes.size())
            + " values found in "
            + flb.util.DurationStrings.secsToString(elapsedSecs)
            /*+ Long.toString(finish - start)
              + " mSec."*/
            );
        if (mVerbose)
        {
            dumpIntTable(primes, 10, 6);
        }
        else
        {
            announce("Set verbose to obtain list of prime numbers.");
        }
        endTest();
        return primes.size();

    } /* genPrimeListing */

    /*
     ***********************************************************************
     * Method required by parent
     ***********************************************************************
     */
    public boolean runTests()
    {
        boolean result = true;
        genPrimeListing();
        return result;

    } /* runTests */

}
