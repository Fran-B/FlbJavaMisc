/**
 * Copyright (C) 2026 Francis L. Belliveau
 *
 * @author Francis L. Belliveau
 * @since 20260519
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

import flb.util.BinarySearchMinimum;
import flb.util.IntComparison;

/**
 * A {@link TestCase} that provides tests for the {@link BinarySearchMinimum}
 * class.
 *
 *
 ***************************************************************************
 */
public class BinarySearchMinimumTest extends TestCase
{
    private static final boolean DEFAULT_VERBOSE = true;

    protected /*static*/ class CompFunc implements IntComparison
    {
        public final Integer mTgtMin;
        private final Integer mTgtMax;
        private int mCompCnt = 0;

        public CompFunc(Integer tgtMin, Integer tgtMax)
        {
            mTgtMin = tgtMin;
            mTgtMax = tgtMax;
        }

        public int compareTo(int val)
        {
            int result = 99;

            ++mCompCnt;
            if (null == mTgtMin)
            {
                if (null == mTgtMax)
                {
                    result = +1; // never in-range or small -> no minimum!
                }
                else if (val > mTgtMax)
                {
                    result = +1;
                }
                else
                {
                    result = 0; // in-range
                }
            }
            else if (val < mTgtMin)
            {
                result = -1; // small
            }
            else if (null == mTgtMax)
            {
                result = 0; // no max
            }
            else if (val > mTgtMax)
            {
                result = +1; // big
            }
            else
            {
                result = 0; // in-range
            }
            /* DBG-compare
            announce(
                " :cmp(" + Integer.toString(val)
                + ")->" + Integer.toString(result));
            //*/
            return result;

        } /* compareTo */

        public int getCompCnt()
        {
            return mCompCnt;
        } /* getCompCnt */

        public String toString()
        {
            StringBuilder buff = new StringBuilder();
            buff.append("Cmp(");
            buff.append(mTgtMin);
            buff.append("..");
            buff.append(mTgtMax);
            buff.append(")");
            return buff.toString();
        } /* toString */
    } /* class CompFunc */

    protected /*static*/ class BaseTestDef
    {
        public final String mExpExceptStr;
        public final CompFunc mCompFunc;

        public BaseTestDef(String expExceptStr)
        {
            this(expExceptStr, null);
        }
        public BaseTestDef(String expExceptStr, CompFunc compFunc)
        {
            mExpExceptStr = expExceptStr;
            mCompFunc = compFunc;
        }
        public BaseTestDef(
            String expExceptStr, Integer tgtMin, Integer tgtMax)
        {
            this(expExceptStr, new CompFunc(tgtMin, tgtMax));
        }
    }; /* class BaseTestDef */

    protected /*static*/ class TestDef extends BaseTestDef
    {
        public final Integer mMinVal;
        public final Integer mMaxVal;

        public TestDef(String expExceptStr)
        {
            super(expExceptStr);
            mMinVal = null;
            mMaxVal = null;
        }

        public TestDef(
            String expExceptStr, Integer minVal, Integer maxVal)
        {
            this(expExceptStr, minVal, maxVal, null, null);
        }
        public TestDef(
            Integer minVal, Integer maxVal,
            Integer tgtMin, Integer tgtMax)
        {
            this(null, minVal, maxVal, tgtMin, tgtMax);
        }
        public TestDef(
            String expExceptStr,
            Integer minVal, Integer maxVal,
            Integer tgtMin, Integer tgtMax)
        {
            super(expExceptStr, tgtMin, tgtMax);
            mMinVal = minVal;
            mMaxVal = maxVal;
        }
    }; /* class TestDef */

    /**
     * Default constructor for class BinarySearchMinimumTest.
     *
     * Creates a test that outputs to STDOUT.
     *
     ***********************************************************************
     */
    public BinarySearchMinimumTest()
    {
        super(new IndentationMgr());
        mVerbose = DEFAULT_VERBOSE;

    } /* BinarySearchMinimumTest */

    /**
     * Constructor for class BinarySearchMinimumTest.
     *
     * Creates a test that outputs to a specified {@link Writer}.
     *
     * @param writer {@link Writer} where test output should be written.
     *
     ***********************************************************************
     */
    public BinarySearchMinimumTest(Writer writer)
    {
        super(new IndentationMgr(), writer, DEFAULT_VERBOSE);

    } /* BinarySearchMinimumTest */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public boolean runTests()
        throws Exception
    {
        boolean result = true;
        List<TestDef> tests = getTestDefs();

        startTest("BinSearchMin-Test-Suite");

        for (TestDef thisTest : tests)
        {
            result &= runTest(thisTest);
        }
        endTest();
        return result;
    } /* runTests */

    public boolean runTest(TestDef def)
        throws Exception
    {
        boolean result = true;
        boolean passMinMax = false;

        startTest("fm_" + def.mMinVal + "_" + def.mMaxVal + "_" + def.mCompFunc);
        try
        {
            /*
              public final String mExpExceptStr;
              public final CompFunc mCompFunc;
              public final Integer mMinVal;
              public final Integer mMaxVal;
             */
            BinarySearchMinimum bsm = null;
            if (null != def.mExpExceptStr)
            {
                if (null == def.mMaxVal)
                {
                    if (null == def.mMinVal)
                    {
                        // both null; use defaults
                        bsm = new BinarySearchMinimum(def.mCompFunc);
                    }
                    else if (0 > def.mMinVal)
                    {
                        // min negative; set as max
                        bsm = new BinarySearchMinimum(def.mCompFunc);
                        bsm.setStartMaximum(def.mMinVal);
                    }
                    else
                    {
                        // min positive; reduce max so min is high
                        bsm = new BinarySearchMinimum(def.mCompFunc);
                        bsm.setStartMaximum(def.mMinVal - 1);
                        bsm.setStartMinimum(def.mMinVal);
                    }
                }
                else if (null == def.mMinVal)
                {
                    // max not null so use it
                    bsm = new BinarySearchMinimum(def.mCompFunc, def.mMaxVal);
                }
                else
                {
                    // neither is null, just use them
                    bsm = new BinarySearchMinimum(
                            def.mCompFunc, def.mMaxVal, def.mMinVal);
                }
            }
            else if (null == def.mMaxVal)
            {
                bsm = new BinarySearchMinimum(def.mCompFunc);
                if (null != def.mMinVal)
                {
                    // set min
                    bsm.setStartMinimum(def.mMinVal);
                }
            }
            else if (null == def.mMinVal)
            {
                // max not null so use it
                bsm = new BinarySearchMinimum(def.mCompFunc, def.mMaxVal);
            }
            else
            {
                // neither is null, postpone use
                bsm = new BinarySearchMinimum(def.mCompFunc);
                passMinMax = true;
            }

            int minFound =
                (passMinMax
                 ? bsm.findMinimum(def.mMinVal, def.mMaxVal)
                 : bsm.findMinimum());
            int expMin =
                ((null == def.mCompFunc.mTgtMin)
                 ? ((null == def.mMinVal)
                    ? 0 : def.mMinVal)
                 : def.mCompFunc.mTgtMin);

            announce(
                "-- search required "
                + Integer.toString(def.mCompFunc.mCompCnt)
                + " comparisons.");

            assertEq(minFound, expMin);
            assertNoExcept(def.mExpExceptStr);
        }
        catch (Exception ex)
        {
            assertExcept(ex, def.mExpExceptStr);
        }
        endTest();
        return result;

    } /* runTest */

    private List<TestDef> getTestDefs()
    {
        List<TestDef> result = new LinkedList<>();
        /*
          Exception tests
           ----------------------------
          | min | max | range | except |
          |-----+-----+-------+--------
          |  ?  |   ? |  ?    | Null func
          |  1  |  26 | none  | Converge fail
          |  9  |   2 | none  | construct max low/ min high
          |  n  |  -1 | none  | construct max low
          | -9  |   n | none  | set max low
          |  9  |   n | none  | set min high
         */
        result.add(new TestDef(
            "java.lang.NullPointerException: 'compFunc' must not be null"));
        result.add(new TestDef(
            "flb.util.AlgorithmFailureException: Convergence failure", 1, 26));
        result.add(new TestDef(
            "java.lang.IllegalArgumentException: "
            + "Search range maximum (2) must be greater than the minumum (9)",
            9, 2));
        result.add(new TestDef(
            "java.lang.IllegalArgumentException: "
            + "Search range maximum (-1) must be greater than the minumum (0)",
            null, -1));
        result.add(new TestDef(
            "java.lang.IllegalArgumentException: "
            + "Search range maximum (8) must be greater than the minumum (9)",
            9, null));
        /*
          Normal tests
           -------------------
          | min | max | range |
          |-----+-----+-------
          |  1  |  26 | 3..6
          |  1  |  29 | 3..6
          |  1  |  26 | 3..?
          |  1  |  29 | 3..?
          |  1  |  29 | 4..?
          |  1  |  26 | 5..?
          |  1  |  29 | 5..?
          |  1  |   ? | 5..?
          |  1  |   ? | 5..7
          |  1  |   ? | 4..7
          |  1  |   ? | ?..7
          |  1  |   ? | ?..8
        */
        result.add(new TestDef(null, 1,   26, 3, 6));
        result.add(new TestDef(null, 1,   29, 3, 6));
        result.add(new TestDef(null, 1,   26, 3, null));
        result.add(new TestDef(null, 1,   29, 3, null));
        result.add(new TestDef(null, 1,   29, 4, null));
        result.add(new TestDef(null, 1,   26, 5, null));
        result.add(new TestDef(null, 1,   29, 5, null));
        result.add(new TestDef(null, 1, null, 5, null)); // MAX-INT
        result.add(new TestDef(null, 1, null, 5, 7)); // Conv Fail
        result.add(new TestDef(null, 1, null, 4, 7)); // Conv Fail
        result.add(new TestDef(null, 1, null, null, 7));
        result.add(new TestDef(null, 1, null, null, 8));
        //result.add(new TestDef(null, 1, , ,));

        return result;
    } /* getTestDefs */
}
