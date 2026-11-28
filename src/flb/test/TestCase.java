/**
 * Copyright (C) 2023 Francis L. Belliveau
 *
 * @author Francis L. Belliveau
 * @since 20231231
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
package flb.test;

import java.io.OutputStreamWriter;
import java.io.PrintStream;
import java.io.Writer;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.LinkedList;

import flb.ascii.AsciiMethods;
import flb.util.IndentationMgr;

/**
 * Virtual class for a single Test-Case.
 *
 * This abstract class provides test-case tools for controlling output
 * indentation and pass/fail assertions.  It requires the
 * implementation of a single runTests() method that takes no
 * arguments.
 *
 ***************************************************************************
 */
public abstract class TestCase
{
    /*** Manager for indentaion of output levels. */
    protected final IndentationMgr mIndentMgr;
    /*** Writer to use for output. */
    protected final Writer mWriter;
    /*** Total number of assertions and failures that occurred. */
    private TestCounters mTotalCounts = new TestCounters();
    private final LinkedList<TestCounters> mTestStack = new LinkedList<>();

    /**
     * Causes both successful and failing assertions to be announced.
     *      False announces only failures.
     */
    protected boolean mVerbose = false;

    /**
     * Container for test result counters.
     *
     ***********************************************************************
     */
    public static class TestCounters
    {
        private int mAssertCnt = 0;
        private int mFailCnt = 0;

        /**
         * Creates a set of counters with zero counts.
         *
         *******************************************************************
         */
        public TestCounters()
        {
            // nothing needed here
        }

        /**
         * Creates a copy of set of counters with zero counts.
         *
         * @param other {@link TestCounters} to copy.
         *
         *******************************************************************
         */
        public TestCounters(TestCounters other)
        {
            mAssertCnt = other.mAssertCnt;
            mFailCnt = other.mFailCnt;
        }

        /**
         * Adds the counts from another counter to those held by this
         * instance.
         *
         * @param other {@link TestCounters} to add to this instance.
         *
         *******************************************************************
         */
        public void add(TestCounters other)
        {
            this.mAssertCnt += other.mAssertCnt;
            this.mFailCnt += other.mFailCnt;
        }
        /**
         * Gets the number of asserts that have been reported.
         *
         * @return The number of asserts that have been reported.
         *
         *******************************************************************
         */
        public int getAssertCnt()
        {
            return mAssertCnt;
        }
        /**
         * Gets the number of failures that have been reported.
         *
         * @return The number of failures that have been reported.
         *
         *******************************************************************
         */
        public int getFailCnt()
        {
            return mFailCnt;
        }
        /**
         * Increases the number of asserts in this instance by one.
         *
         *******************************************************************
         */
        public void incAssertCnt()
        {
            ++mAssertCnt;
        }
        /**
         * Increases the number of failures in this instance by one.
         *
         *******************************************************************
         */
        public void incFailCnt()
        {
            ++mFailCnt;
        }
        /**
         * Gets a report of these counts.
         *
         * @return String reporting pass/fail along with the number of
         *      asserts counted and failures when not zero.
         *
         *******************************************************************
         */
        public String getReportStr()
        {
            boolean haveFailures = (0 != mFailCnt);
            String pfStr = haveFailures ? "Failed" : "passed";
            StringBuilder buff = new StringBuilder();

            buff.append("Test ");
            buff.append(pfStr);
            buff.append(" after ");
            buff.append(Integer.toString(mAssertCnt));
            buff.append(" asserts");
            if (haveFailures)
            {
                buff.append(" with ");
                buff.append(Integer.toString(mFailCnt));
                buff.append(" failures");
            }
            return buff.toString();
        } /* getReportStr */

    } /* class TestCounters */

    /**
     * Constructor for class TestCase
     *
     * @param indentMgr IndentationMgr to use for indenting output.
     *
     ***********************************************************************
     */
    public TestCase(IndentationMgr indentMgr)
    {
        this(indentMgr, new OutputStreamWriter(System.out));
    } /* TestCase */

    /**
     * Constructor for class TestCase
     *
     * @param indentMgr IndentationMgr to use for indenting output.
     * @param writer Writer to use for test output.
     *
     ***********************************************************************
     */
    public TestCase(IndentationMgr indentMgr, Writer writer)
    {
        this(indentMgr, writer, false);
    } /* TestCase */

    /**
     * Constructor for class TestCase
     *
     * @param indentMgr IndentationMgr to use for indenting output.
     * @param writer Writer to use for test output.
     * @param verbose Set true to announce both success and failure results
     *
     ***********************************************************************
     */
    public TestCase(IndentationMgr indentMgr, Writer writer, boolean verbose)
    {
        mIndentMgr = indentMgr;
        mWriter = writer;
        mVerbose = verbose;

    } /* TestCase */

    /**
     * Set the state of the verbose output flag.
     *
     * @param isVerbose Set true for verbose output, false otherwise.
     *
     ***********************************************************************
     */
    public void setVerbose(boolean isVerbose)
    {
        mVerbose = isVerbose;
    }

    /**
     * Obtains a copy of the current "results" of this {@link TestCase}.
     *
     * Since this returns a copy of the results, the returned instance
     * can be modified without interfering with this test case.
     *
     * @return A copy of the current "results" of this {@link TestCase}.
     *
     ***********************************************************************
     */
    public TestCounters getResults()
    {
        return new TestCounters(mTotalCounts);
    } /* getResults */

    /**
     * Method that must be implemented to execute all tests
     *      implemented by this test-case.
     * <p>
     *
     * This method is expected to make at least one assertion.  However, it
     * may be a complex as:
     *
     * </p>
     * <code>
     *   startTest()
     *   assert();assert();assert();
     *   endTest()
     * </code>
     *
     * @return True only when all tests pass, false otherwise.
     *
     * @throws Exception in order to ensure that at least an
     *      {@link InterruptedException} can be propagated out of a
     *      test being run in background.
     *
     ***********************************************************************
     */
    public abstract boolean runTests() throws Exception;

    /**
     * Runs a given TestCase and aggregates the results into this TestCase
     * when complete.
     *
     * @param theTestCase TestCase to be run.
     * @return The result of {@link #runTests() theTestCase.runTests()}
     *
     * @throws Exception when {@link runTests} does.
     *
     ***********************************************************************
     */
    public boolean runTestCase(TestCase theTestCase) throws Exception
    {
        boolean result = theTestCase.runTests();
        mTotalCounts.add(theTestCase.mTotalCounts);
        return result;

    } /* runTestCase */

    /**
     * Announces the final results of this TestCase.
     *
     * <p>
     *
     * This is not expected to be called at the end of {@link #runTests()} so
     * that a given TestCase can be incorporated into a larger Test Suite and
     * have its results aggregated into those of the other suite members.
     *
     * </p><p>
     *
     * When the given writer is different from the one used by this
     * TestCase, and not null, the "final report" will also be written to that
     * writer.  <b>Note</b> that the "report" will always be written to the
     * writer used by this TestCase.
     *
     * </p>
     * @param writer Additional Writer to write the results to.  May be null.
     *
     ***********************************************************************
     */
    public void announceFinalReport(Writer writer)
    {
        String msg = "\n" + mTotalCounts.getReportStr();
        announce(msg);

        if (writer != mWriter)
        {
            try
            {
                writer.write(mIndentMgr.getIndentPfx() + msg + "\n");
            }
            catch (Exception ex)
            {
                System.out.println(
                    "Exception writing test report; "
                    + ex.getLocalizedMessage());
            }
        }
    } /* announceFinalReport */

    /**
     * Simply outputs the given string with apended newline,
     *
     * @param msg String to output with newline suffix.
     *
     ***********************************************************************
     */
    public void announcePreIndented(final String msg)
    {
        try
        {
            mWriter.write(msg + "\n");
        }
        catch (Exception ex)
        {
            System.out.println(
                "Exception writing test output; " + ex.getLocalizedMessage());
        }
    } /* announcePreIndented */

    /**
     * Simply outputs the given string pre-pended by the
     *      current indentation prefix.
     *
     * @param msg String to output following the current indentation prefix.
     *
     ***********************************************************************
     */
    public void announce(final String msg)
    {
        announcePreIndented(mIndentMgr.getIndentPfx() + msg);
    } /* announce */

    /**
     * Simply "announces" each string in a given collection.
     *
     * @param msgs Collection of strings to announce.
     *
     ***********************************************************************
     */
    public void announce(final Collection<String> msgs)
    {
        for (String thisMsg : msgs)
        {
            announce(thisMsg);
        }
    } /* announce */

    /**
     * Announces the start of a test and pushes the indentation level.
     *
     * @param name String to use as the name of the test being started.
     *
     ***********************************************************************
     */
    public void startTest(final String name)
    {
        announce(name + ":");
        mTestStack.push(new TestCounters());
        pushIndent();
    } /* startTest */

    /**
     * Simply pops the indentation one level to undo startTest().
     *
     ***********************************************************************
     */
    public void endTest()
    {
        if (!mTestStack.isEmpty())
        {
            TestCounters tstCounts = mTestStack.pop();

            if (mTestStack.isEmpty())
            {
                mTotalCounts.add(tstCounts);
            }
            else
            {
                mTestStack.peek().add(tstCounts);
            }
            announce(tstCounts.getReportStr());
        }
        popIndent();
    } /* endTest */

    /**
     * Increases the number of asserts in the current test by one.
     *
     ***********************************************************************
     */
    public void incAssertCnt()
    {
        if (mTestStack.isEmpty())
        {
            mTotalCounts.incAssertCnt();
        }
        else
        {
            mTestStack.peek().incAssertCnt();
        }
    } /* incAssertCnt */

    /**
     * Increases the number of failures in the current test by one.
     *
     ***********************************************************************
     */
    public void incFailCnt()
    {
        if (mTestStack.isEmpty())
        {
            mTotalCounts.incFailCnt();
        }
        else
        {
            mTestStack.peek().incFailCnt();
        }
    } /* incFailCnt */

    /**
     * Simply pushes the indentation one level.
     *
     ***********************************************************************
     */
    public void pushIndent()
    {
        mIndentMgr.push();
    } /* pushIndent */

    /**
     * Simply pops the indentation one level.
     *
     ***********************************************************************
     */
    public void popIndent()
    {
        mIndentMgr.pop();
    } /* popIndent */

    /**
     * Checks that two boolean values are equal and announces the result.
     *
     * @param left Boolean to left of the operator.
     * @param rght Boolean to right of the operator.
     *
     * @return True if the assertion passes, false otherwise.
     *
     ***********************************************************************
     */
    public boolean assertEq(
        final boolean left, final boolean rght)
    {
        return assertEq(left, rght, null);

    } /* assertEq */

    /**
     * Checks that two boolean values are equal and announces the result
     * appended by a descriptive suffix.
     *
     * @param left Boolean to left of the operator.
     * @param rght Boolean to right of the operator.
     * @param identSfx String used as a suffix to identify the assertion.
     *      Ignored when null or empty.
     *
     * @return True if the assertion passes, false otherwise.
     *
     ***********************************************************************
     */
    public boolean assertEq(
        final boolean left, final boolean rght, final String identSfx)
    {
        boolean result = (left == rght);
        String lStr = Boolean.toString(left);
        String rStr = Boolean.toString(rght);

        pubAssertResult(result, lStr, rStr, "==", identSfx);

        return result;
    } /* assertEq */

    /**
     * Checks that two integer values are equal and announces the results
     * potentially in hex with an added identity suffix.
     *
     * @param left Integer to left of the operator.
     * @param rght Integer to right of the operator.
     * @param useHex Set true to have integers displayed in hex vs decimal.
     * @param identSfx String used as a suffix to identify the assertion.
     *      Ignored when null or empty.
     *
     * @return True if the assertion passes, false otherwise.
     *
     ***********************************************************************
     */
    public boolean assertEq(
        final int left, final int rght, boolean useHex, final String identSfx)
    {
        boolean result = (left == rght);
        String lStr =
            (useHex ? intToHexString(left, true, "0x")
            : Integer.toString(left));
        String rStr =
            (useHex ? intToHexString(rght, true, "0x")
            : Integer.toString(rght));

        pubAssertResult(result, lStr, rStr, "==", identSfx);

        return result;
    } /* assertEq */

    /**
     * Checks that two integer values are equal and announces the results.
     *
     * @param left Value to left of the operator.
     * @param rght Value to right of the operator.
     *
     * @return True if the assertion passes, false otherwise.
     *
     ***********************************************************************
     */
    public boolean assertEq(final int left, final int rght)
    {
        return assertEq(left, rght, false, "");
    } /* assertEq */

    /**
     * Checks that two long values are equal and announces the results.
     *
     * @param left Value to left of the operator.
     * @param rght Value to right of the operator.
     *
     * @return True if the assertion passes, false otherwise.
     *
     ***********************************************************************
     */
    public boolean assertEq(final long left, final long rght)
    {
        boolean result = (left == rght);

        pubAssertResult(
            result, Long.toString(left), Long.toString(rght), "==");

        return result;
    } /* assertEq */

    /**
     * Checks that two long values are equal and announces the results
     * potentially in hex with an added identity suffix.
     *
     * @param left Long to left of the operator.
     * @param rght Long to right of the operator.
     * @param useHex Set true to have integers displayed in hex vs decimal.
     * @param identSfx String used as a suffix to identify the assertion.
     *      Ignored when null or empty.
     *
     * @return True if the assertion passes, false otherwise.
     *
     ***********************************************************************
     */
    public boolean assertEq(
        final long left, final long rght, boolean useHex, String identSfx)
    {
        boolean result = (left == rght);
        String lStr =
            (useHex ? longToHexString(left, true, "0x")
            : Long.toString(left));
        String rStr =
            (useHex ? longToHexString(rght, true, "0x")
            : Long.toString(rght));

        pubAssertResult(result, lStr, rStr, "==", identSfx);

        return result;
    } /* assertEq */

    /**
     * Checks that two double values are equal and announces the results.
     *
     * @param left Value to left of the operator.
     * @param rght Value to right of the operator.
     *
     * @return True if the assertion passes, false otherwise.
     *
     ***********************************************************************
     */
    public boolean assertEq(final double left, final double rght)
    {
        boolean result = (left == rght);

        pubAssertResult(
            result, Double.toString(left), Double.toString(rght), "==");

        return result;
    } /* assertEq */

    /**
     * Checks that the contents of two lists are equal and
     *      conditionally announces the results.
     *
     * Results are only announced when a failure occurs.
     *
     * @param left List to left of the operator.
     * @param rght List to right of the operator.
     * @param msg String used to identify the assertion result.
     * @return True if the assertion passes, false otherwise.
     *
     * @param <E> Type of element that the lists contain.
     *
     ***********************************************************************
     */
    public <E> boolean assertEq(
        List<E> left, List<E> rght, String msg)
    {
        boolean result = (left.size() == rght.size());
        String text = msg;

        if (!result)
        {
            StringBuilder buff = new StringBuilder(msg);

            buff.append(" size mismatch; ");
            buff.append(Integer.toString(left.size()));
            buff.append(" != ");
            buff.append(Integer.toString(rght.size()));
            text = buff.toString();
        }
        else if (0 != left.size())
        {
            if (left.get(0) instanceof Comparable)
            {
                for (int i = 0; result && (left.size() > i); ++i)
                {
                    @SuppressWarnings("unchecked")
                    Comparable<E> leftMbr = (Comparable<E>)(left.get(i));

                    if (0 != (leftMbr.compareTo(rght.get(i))))
                    {
                        result = false;
                        StringBuilder buff = new StringBuilder(msg);

                        buff.append(" member ");
                        buff.append(Integer.toString(i));
                        buff.append(" mismatch");

                        if (mVerbose)
                        {
                            buff.append("; '");
                            buff.append(left.get(i).toString());
                            buff.append("' != '");
                            buff.append(rght.get(i).toString());
                            buff.append("'");
                        }
                        text = buff.toString();
                    }
                }
            }
            else
            {
                // members not comparable so simply use overall equality
                result = left.equals(rght);
            }
        }
        pubAssertResult(result, text);

        return result;
    } /* assertEq */

    /**
     * Compares two strings for equality then announces and
     *      returns the result.
     *
     * @param left String to place on the left side of the equality check.
     *
     * @param rght String to place on the right side of the equality check.
     *
     * @return True if the two strings are equal, false otherwise.
     *
     ***********************************************************************
     */
    public boolean assertStrEq(final String left, final String rght)
    {
        boolean result = left.equals(rght);

        pubAssertResult(result, left, rght, "==");

        return result;

    } /* assertStrEq */

    /* *
     * Default version that is verbose
     *
     * @param left String to place on the left side of the equality check.
     *
     * @param rght String to place on the right side of the equality check.
     *
     * @return True if the two strings are equal, false otherwise.
     *
     ***********************************************************************
     * /
    public boolean assertStrEq(final String left, final String rght)
    {
        return assertStrEq(left, rght, true);
    } /* assertStrEq */

    /**
     * Compares two strings for non-equality then announces and
     *      returns the result.
     *
     * @param left String to place on the left side of the equality check.
     *
     * @param rght String to place on the right side of the equality check.
     *
     * @return True if the two strings are equal, false otherwise.
     *
     ***********************************************************************
     */
    public boolean assertStrNotEq(final String left, final String rght)
    {
        boolean result = !left.equals(rght);

        pubAssertResult(result, left, rght, "!=");

        return result;

    } /* assertStrNotEq */

    /**
     * Checks that the given expExceptStr is NULL or empty indicating that
     * no exception was expected.
     *
     * <p><b>Note</b> that this method reports a failure when the given
     * string is neither null nor empty.  It is normally called by test
     * logic where an optional "expected exception string" may be provided
     * It is meant to report failure when said "expected exception" did not
     * occur.
     *
     * @param expExceptStr String containing potentially expected
     *      exception message.
     *
     * @return True if no exception was expected.
     *
     ***********************************************************************
     */
    public boolean assertNoExcept(final String expExceptStr)
    {
        boolean result = (null == expExceptStr) || expExceptStr.isEmpty();
        String msg;
        if (result)
        {
            msg = "No exception expected";
        }
        else
        {
            msg = "Expected exception '" + expExceptStr + "'";
        }
        pubAssertResult(result, msg);
        return result;
    } /* assertNoExcept */

    /**
     * Checks that the given expExceptStr matches that produced by
     * the given exception.
     *
     * @param ex Exception that occurred and should be checked.
     *
     * @param expExceptStr String containing potentially expected
     *      exception message; use null for none expected.
     *
     * @return True if the exception matched what was expected.
     *
     * @throws Exception When {@code ex} is {@link InterruptedException} in
     *      order to ensure that the "interrupt" actually occurs.
     *
     ***********************************************************************
     */
    public boolean assertExcept(
        final Exception ex, final String expExceptStr)
        throws Exception
    {
        boolean notExpected = (null == expExceptStr) || expExceptStr.isEmpty();
        String actStr = ex.toString();
        boolean result = (actStr.equals(expExceptStr));
        String msg;

        if (result)
        {
            msg = "Expected exception occurred '" + actStr + "'";
        }
        else if (notExpected)
        {
            msg = "Unexpected exception occurred '" + actStr + "'";
        }
        else
        {
            msg = "Wrong exception occurred, got '" + actStr
                + "', expecting '" + expExceptStr + "'";
        }
        pubAssertResult(result, msg);

        if (ex instanceof InterruptedException)
        {
            // Propagate execution interruption after reporting it
            throw ex;
        }
        if (!result)
        {
            StackTraceElement[] stkTrace = ex.getStackTrace();
            pushIndent();
            for (StackTraceElement thisEle: stkTrace)
            {
                announce(thisEle.toString());
            }
            popIndent();
        }
        return result;
    } /* assertExcept */

    /**
     * Publishes the result of an assertion.
     *
     * Publishes the description string prefixed by a Pass/Fail label as
     * defined by the provided boolean result.
     *
     * @param pass Set true if the assertion passed, false if it failed.
     * @param descStr String describing the assertion.
     *
     ***********************************************************************
     */
    public void pubAssertResult(
        boolean pass, final String descStr)
    {
        StringBuilder msg = new StringBuilder();

        incAssertCnt();
        if (pass)
        {
            msg.append("*  Pass");
        }
        else
        {
            msg.append("** FAIL");
            incFailCnt();
        }
        msg.append(": ");
        msg.append(descStr);
        if (mVerbose || !pass)
        {
            announce(msg.toString());
        }
    } /* pubAssertResult */

    /**
     * Publishes the result of a "comparison" assertion.
     *
     * Calls {@link #pubAssertResult(boolean,String)} with a string of
     * the form: <code>'left' op 'right'</code>
     *
     * @param pass Set true if the assertion passed, false if it failed.
     *
     * @param left String that should appear to the left of the
     *      comparison operator.
     *
     * @param rght String that should appear to the right of the
     *      comparison operator.
     *
     * @param op String representation for the comparison operator.
     *
     ***********************************************************************
     */
    public void pubAssertResult(
        boolean pass, final String left, final String rght, final String op)
    {
        pubAssertResult(pass, left, rght, op, null);
    } /* pubAssertResult */

    /**
     * Publishes the result of a "comparison" assertion.
     *
     * Calls {@link #pubAssertResult(boolean,String)} with a string of
     * the form: <code>'left' op 'right'</code>
     *
     * @param pass Set true if the assertion passed, false if it failed.
     *
     * @param left String that should appear to the left of the
     *      comparison operator.
     *
     * @param rght String that should appear to the right of the
     *      comparison operator.
     *
     * @param op String representation for the comparison operator.
     *
     * @param sfx String containing a suffix to append to the assertion
     *      message.
     *
     ***********************************************************************
     */
    public void pubAssertResult(
        boolean pass, final String left, final String rght,
        final String op, final String sfx)
    {
        StringBuilder msg = new StringBuilder();
        msg.append("'");
        msg.append(left);
        msg.append("' ");
        msg.append(op);
        msg.append(" '");
        msg.append(rght);
        msg.append("'");

        if ((null != sfx) && !sfx.isEmpty())
        {
            msg.append(" ");
            msg.append(sfx);
        }
        pubAssertResult(pass, msg.toString());

    } /* pubAssertResult */

    /** Default number of characters allocated to a table column. */
    protected static final int DEFAULT_TBL_COL_WIDTH = 6;
    /** Default number of characters allocated to table content. */
    //protected static final int DEFAULT_TBL_WIDTH = 70;

    /**
     * Converts a given integer into a string with a default min width.
     *
     * Default min width is DEFAULT_TBL_COL_WIDTH.
     *
     * @param value Int value to convert to string.
     *
     * @return String containing the converted integer.
     *
     ***********************************************************************
     */
    public static String fixedWidthIntStr(int value)
    {
        return fixedWidthIntStr(value, DEFAULT_TBL_COL_WIDTH);
    } /* fixedWidthIntStr */

    /**
     * Converts a given integer into a string with a given min width.
     *
     * Integer-to-string result is prefixed with spaces as needed to
     * meet the minWidth requirement.
     *
     * @param value Int value to convert to string.
     * @param minWidth Minimum number of characters to be returned.
     *
     * @return String containing the converted integer.
     *
     ***********************************************************************
     */
    public static String fixedWidthIntStr(int value, int minWidth)
    {
        String intStr = Integer.toString(value);
        StringBuilder result = new StringBuilder();
        final int intLen = intStr.length();

        while (minWidth > (intLen + result.length()))
        {
            result.append(" ");
        }
        result.append(intStr);

        return result.toString();

    } /* fixedWidthIntStr */

    /**
     * Converts a given integer into a string, using either hex or decimal,
     * with a given min width.
     *
     * Integer-to-string result is prefixed with spaces as needed to
     * meet the minWidth requirement.
     *
     * @param value Int value to convert to string.
     * @param minWidth Minimum number of characters to be returned.
     * @param useHex Set true to print hex values, false for decimal.
     *
     * @return String containing the converted integer.
     *
     ***********************************************************************
     */
    public static String fixedWidthIntStr(
        int value, int minWidth, boolean useHex)
    {
        String intStr =
            (useHex
             ? Integer.toHexString(value).toUpperCase()
             : Integer.toString(value));
        StringBuilder result = new StringBuilder();
        final int intLen = intStr.length();

        while (minWidth > (intLen + result.length()))
        {
            result.append(" ");
        }
        result.append(intStr);

        return result.toString();

    } /* fixedWidthIntStr */

    /**
     * Dumps a list of integers in table form indented one more level.
     *
     * The indentation level will be pushed before output and popped after.
     * Total minimum width of the table will be (colCount * (colWidth + 1)),
     * thus allowing for one space between columns.
     *
     * @param values List if Integers to dump.
     * @param colCount Number of columns in the table.
     * @param colWidth Minimum number or characters for table column content.
     *
     ***********************************************************************
     */
    public void dumpIntTable(
        final List<Integer> values, int colCount, int colWidth)
    {
        dumpIntTable(values, colCount, colWidth, false);
    } /* dumpIntTable */

    /**
     * Dumps a list of integers, potentially using hex, in table form
     * indented one more level.
     *
     * The indentation level will be pushed before output and popped after.
     * Total minimum width of the table will be (colCount * (colWidth + 1)),
     * thus allowing for one space between columns.
     *
     * @param values List if Integers to dump.
     * @param colCount Number of columns in the table.
     * @param colWidth Minimum number or characters for table column content.
     * @param useHex Set true to print hex values, false for decimal.
     *
     ***********************************************************************
     */
    public void dumpIntTable(
        final List<Integer> values, int colCount, int colWidth, boolean useHex)
    {
        pushIndent();
        announcePreIndented(
            intTableToString(
                mIndentMgr.getIndentPfx(), values, colCount, colWidth, useHex
                ));
        popIndent();
    } /* dumpIntTable */

    /**
     * Creates a list of integers in table form indented as given.
     *
     * Each line of the table will have a newline appended except the last one.
     * Total minimum width of the table will be (colCount * (colWidth + 1)),
     * thus allowing for one space between columns.
     *
     * @param pfxStr The prefix (indentation) to use before each line.
     * @param values List if Integers to dump.
     * @param colCount Number of columns in the table.
     * @param colWidth Minimum number or characters for table column content.
     * @param useHex Set true to print hex values, false for decimal.
     *
     * @return String containing the table representation for the
     *      given values.
     *
     ***********************************************************************
     */
    public static String intTableToString(
        final String pfxStr, final List<Integer> values,
        int colCount, int colWidth, boolean useHex)
    {
        StringBuilder msg = new StringBuilder();
        int curColCnt = 0;

        if (0 == values.size())
        {
            msg.append(pfxStr + "List empty");
        }
        else
        {
            for (Integer thisVal: values)
            {
                if (colCount <= curColCnt)
                {
                    msg.append(",\n" + pfxStr);
                    curColCnt = 0;
                }
                else if (0 != msg.length())
                {
                    msg.append(", ");
                }
                else
                {
                    msg.append(pfxStr);
                }
                msg.append(fixedWidthIntStr(thisVal, colWidth, useHex));
                ++curColCnt;
            }
        }
        return (msg.toString());

    } /* dumpIntTable */

    /**
     * Converts a given integer value into its hexadecimal representation.
     *
     * No space is placed between value and prefix so that "0x" works.
     *
     * @param val Value to convert to string.
     * @param useUpperCase Set true to have upper-case letters used,
     *      false to have lower-case used.
     * @param pfx String to use as a prefix.
     *
     * @return String containing the converted value.
     *
     ***********************************************************************
     */
    public static String intToHexString(
        int val, boolean useUpperCase, final String pfx)
    {
        StringBuilder buff = new StringBuilder();
        String hexStr = Integer.toHexString(val);

        if ((null != pfx) && !pfx.isEmpty())
        {
            buff.append(pfx);
        }
        if (1 == hexStr.length())
        {
            // require at least two nibble values
            buff.append('0');
        }
        if (useUpperCase)
        {
            buff.append(hexStr.toUpperCase());
        }
        else
        {
            buff.append(hexStr);
        }
        return buff.toString();

    } /* intToHexString */

    /**
     * Converts a given long value into its hexadecimal representation.
     *
     * No space is placed between value and prefix so that "0x" works.
     *
     * @param val Value to convert to string.
     * @param useUpperCase Set true to have upper-case letters used,
     *      false to have lower-case used.
     * @param pfx String to use as a prefix.
     *
     * @return String containing the converted value.
     *
     ***********************************************************************
     */
    public static String longToHexString(
        long val, boolean useUpperCase, final String pfx)
    {
        StringBuilder buff = new StringBuilder();
        String hexStr = Long.toHexString(val);

        if ((null != pfx) && !pfx.isEmpty())
        {
            buff.append(pfx);
        }
        if (1 == hexStr.length())
        {
            // require at least two nibble values
            buff.append('0');
        }
        if (useUpperCase)
        {
            buff.append(hexStr.toUpperCase());
        }
        else
        {
            buff.append(hexStr);
        }
        return buff.toString();

    } /* longToHexString */

    /**
     * Converts a given byte value into its hexadecimal representation.
     *
     * @param val Value to convert to string.
     * @param useUpperCase Set true to have upper-case letters used,
     *      false to have lower-case used.
     *
     * @return String containing the converted value.
     *
     ***********************************************************************
     */
    public static String byteToHexString(byte val, boolean useUpperCase)
    {
        String result = Integer.toHexString(val & 0x00FF);

        if (useUpperCase)
        {
            result = result.toUpperCase();
        }
        if (1 == result.length())
        {
            result = '0' + result;
        }
        return result;

    } /* byteToHexString */

    /**
     * Converts a given byte value into its hexadecimal representation
     * using uppse-case letters.
     *
     * @param val Value to convert to string.
     *
     * @return String containing the converted value.
     *
     ***********************************************************************
     */
    public static String byteToHexString(byte val)
    {
        return byteToHexString(val, true);
    } /* byteToHexString */

    /**
     * Converts a given string into a list of bytes and then calls
     * dumpBytes(String,List) to produce hexadecimal output.
     *
     * @param name String to identify the output.
     * @param str String to be dumped.
     *
     ***********************************************************************
     */
    public void dumpBytes(final String name, final String str)
    {
        dumpBytes(name, AsciiMethods.strToByteList(str));
    } /* dumpBytes */

    /**
     * Produces a labelled output of bytes, in hexadecimal, from a
     * list using a maximum of eight bytes per line.
     *
     * Calls dumpBytes(String,List,int) with 8 as the third argument.
     *
     * @param name String to identify the output.
     * @param bytes List of bytes to be output.
     *
     ***********************************************************************
     */
    public void dumpBytes(final String name, final List<Byte> bytes)
    {
        dumpBytes(name, bytes, 8);
    } /* dumpBytes */

    /**
     * Produces a labelled output of bytes from a list.
     *
     * This outputs the given "name" followed by a colon.  Then at
     * most "maxWidth" bytes per line.
     *
     * When the number of bytes in the list is less than, or equal to, the
     * maxWidth, a single line of output is produced.
     *
     * When more than one of line of output is required, the "name" and
     * colon will appear alone on the first line and all bytes will be
     * output with the indentation pushed one additional level.
     *
     * @param name String to identify the output.
     * @param bytes List of bytes to be output.
     * @param maxWidth Maximum number of bytes to output per line.
     *
     ***********************************************************************
     */
    public void dumpBytes(
        final String name, final List<Byte> bytes, final int maxWidth)
    {
        StringBuilder msg = new StringBuilder();
        final boolean pubDataBlock = (maxWidth < bytes.size());
        int curWidth = 0;

        if (pubDataBlock)
        {
            announce(name + ":");
            pushIndent();
        }
        else
        {
            msg.append(name + ":");
        }
        for (Byte thisByte: bytes)
        {
            if (0 != msg.length())
            {
                msg.append(" ");
            }
            msg.append(byteToHexString(thisByte));
            ++curWidth;
            if (maxWidth <= curWidth)
            {
                announce(msg.toString());
                msg.setLength(0);
                curWidth = 0;
            }
        }
        if (0 != msg.length())
        {
            announce(msg.toString());
        }
        if (pubDataBlock)
        {
            popIndent();
        }
    } /* dumpBytes */

    /**
     * Produces a labelled output of bytes from a list.
     *
     * This outputs the given "name" followed by a colon.  Then at
     * most "maxWidth" bytes per line.
     *
     * When the number of bytes in the list is less than, or equal to, the
     * maxWidth, a single line of output is produced.
     *
     * When more than one of line of output is required, the "name" and
     * colon will appear alone on the first line and all bytes will be
     * output with the four spaces of indentation.
     *
     * @param output {@link PrintStream} where the "dump" will be sent.
     * @param name String to identify the output.
     * @param bytes List of bytes to be output.
     * @param maxWidth Maximum number of bytes to output per line.
     *
     ***********************************************************************
     */
    public static void dumpBytes(
        PrintStream output,
        final String name, final List<Byte> bytes, final int maxWidth)
    {
        StringBuilder msg = new StringBuilder();
        final boolean pubDataBlock = (maxWidth < bytes.size());
        int pfxWidth = name.indexOf(name.trim());
        int curWidth = 0;

        if (0 < pfxWidth)
        {
            pfxWidth += 4;
        }
        else
        {
            pfxWidth = 4;
        }
        String pfxStr = flb.util.Formatting.fill(' ', pfxWidth);

        if (pubDataBlock)
        {
            output.println(name + ":");
        }
        else
        {
            msg.append(name + ":");
        }
        for (Byte thisByte: bytes)
        {
            if (0 != msg.length())
            {
                msg.append(" ");
            }
            else
            {
                msg.append(pfxStr);
            }
            msg.append(byteToHexString(thisByte));
            ++curWidth;
            if (maxWidth <= curWidth)
            {
                output.println(msg.toString());
                msg.setLength(0);
                curWidth = 0;
            }
        }
        if (0 != msg.length())
        {
            output.println(msg.toString());
        }
    } /* dumpBytes */

    /* *
     *
     *
     ***********************************************************************
     * /
    public - ~()
    {
        - result;

        return result;

    } /* ~ */
}
