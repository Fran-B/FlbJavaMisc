/**
 * Copyright (C) 2026 Francis L. Belliveau
 *
 * @author Francis L. Belliveau
 * @since 20260915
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

import flb.function.BooleanConsumer;
//import flb.progressBars.ProgressStringGenAveTimeRem;
import flb.progressBars.ProgressStringGenerator;
import flb.progressBars.ProgressStringGenTimeRemConstProg;
import flb.test.TestCase;
import flb.util.DeltaNanoSecs;
import flb.util.DurationConstants;
import flb.util.DurationStrings;
import flb.util.IndentationMgr;
import flb.util.TimePoint;

import javax.swing.ProgressMonitor;
import flb.progressBars.ProgressIncrementer;
import flb.progressBars.ProgressListenerForProgressMonitor;
import flb.progressBars.ProgressWorker;
import flb.util.Reporter;

/**
 * A {@link TestCase} for
 *
 * {@link flb.progressBars.ProgressStringGenerator} implementations intended
 * to be used for predicting remaining time.
 *
 ***************************************************************************
 */
public class ProgStrGenTimeRemTest extends TestCase
{
    /**
     * Default constructor for class ProgStrGenTimeRemTest
     *
     * Creates an empty test that outputs to standard-out.
     *
     ***********************************************************************
     */
    public ProgStrGenTimeRemTest()
    {
        super(new IndentationMgr());

    } /* ProgStrGenTimeRemTest */

    /**
     * Constructor for class ProgStrGenTimeRemTest that outputs to a
     * {@link Writer}.
     *
     * Creates an empty test that outputs to the given {@link Writer}.
     *
     * @param writer {@link Writer} where test output should be written.
     *
     ***********************************************************************
     */
    public ProgStrGenTimeRemTest(Writer writer)
    {
        super(new IndentationMgr(), writer, true);

    } /* ProgStrGenTimeRemTest */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public boolean runTests() throws Exception
    {
        return runAllTests(ProgressIncrementer.IGNORE_ALL);
        //return execBackgroundTests();
    } /* runTests */

    private boolean mLastResult = false;

    /**
     * Method that replaces {@link runTests} since that method now spawns a
     * thread that calls this method in order to allow a
     *
     * {@link ProgreeeMonitor} to show progress.
     *
     * @throws Exception When interrupted.
     *
     ***********************************************************************
     */
    public boolean runAllTests(ProgressIncrementer progInc)
        throws Exception
    {
        startTest("Time-Rem_Prog-Gen-Test-Suite");
        boolean success = true;
        final int oldTestCnt = 0;

        try
        {
            LinkedList<StdTestCase> testList = getStdTestCases();
            int maxProg =
                1 + oldTestCnt + (StdTestCase.PROG_INC_CNT * testList.size());

            progInc.setProgressMax(maxProg);
            progInc.incrementProgress();

            /*
            if (2 == oldTestCnt)
            {
                success &= runTestCase_01(1000, 20);
                progInc.incrementProgress();
            }
            if (1 <= oldTestCnt)
            {
                success &= runTestCase_01(100, 20);
                progInc.incrementProgress();
            }
            //*/
            for (StdTestCase thisCase : testList)
            {
                success &= thisCase.runAllTests(progInc);
            }
        }
        catch (Exception ex)
        {
            assertExcept(ex, null);
        }
        finally
        {
            endTest();
            mLastResult = success;
        }
        return success;
    } /* runAllTests */

    public boolean execBackgroundTests(
        BooleanConsumer enabler, boolean awaitDone)
        throws Exception
    {
        Reporter reporter =
            new Reporter()
            {
                @Override
                protected void record(Reporter.Level lvl, String msg)
                {
                    announce("Progress Listener " + msg);
                }
            };
        ProgressMonitor progMon =
            new ProgressMonitor(null, "GenTimeRem Test Progress", "", 0, 100);
        ProgressWorker<Boolean,Boolean> task =
            new ProgressWorker<>()
            {
                @Override
                protected Boolean doInBackground() throws Exception
                {
                    return runAllTests(this);
                }
            };
        ProgressListenerForProgressMonitor progListener =
            new ProgressListenerForProgressMonitor(progMon, reporter)
            {
                @Override
                public void cancelExecution()
                {
                    task.cancel(true);
                }
            };
        progListener.setEnabler(enabler);
        task.addPropertyChangeListener(progListener);
        task.execute();
        boolean result = false;
        try
        {
            if (awaitDone)
            {
                result = task.get();
            }
        }
        catch (Exception ex)
        {
            assertExcept(ex, null);
        }
        return result;
    } /* execBackgroundTests */

    private LinkedList<StdTestCase> getStdTestCases()
    {
        LinkedList<StdTestCase> result = new LinkedList<>();

        /*
        result.add(
            new StdTestCase(
                new ProgressStringGenAveTimeRem(), "ProgStrGenAveTimeRem"));
        //*/
        result.add(
            new StdTestCase(
                new ProgressStringGenTimeRemConstProg(),
                "ProgStrGenTimeRemConstProgTotal"));
        result.add(
            new StdTestCase(
                new ProgressStringGenTimeRemConstProg(3),
                "ProgStrGenTimeRemConstProg_3"));

        return result;
    } /* getStdTestCases */

    /*
    private boolean runTestCase_01(int sleepMSec, final int max)
        throws InterruptedException
    {
        boolean success = true;
        ProgressStringGenAveTimeRem strGen = new ProgressStringGenAveTimeRem();
        //final int max = 20;
        final int min = 0;
        String lastRemStr = "";

        startTest("TC_01-" + Integer.toString(sleepMSec));

        pubProgRem_01(strGen, " -- before prog --");

        for (int prog = 1; max >= prog; ++prog)
        {
            lastRemStr = strGen.genString(min, max, prog);
            pubProgRem_01(strGen, lastRemStr);
            Thread.sleep(sleepMSec);
        }
        success &= assertStrEq("0.0 sec remain", lastRemStr);
        endTest();
        return success;
    }

    //private void pubProgRem_01(ProgressStringGenAveTimeRem strGen, String remStr)
    private void pubProgRem_01(ProgressStringGenerator strGen, String remStr)
    {
        StringBuilder buff = new StringBuilder();
        buff.append(strGen.toString());
        buff.append("->'");
        buff.append(remStr);
        buff.append("'");
        announce(buff.toString());
    }
    //*/

    private void pubProgRem(
        double sleepSecsRem, String remReport)
    {
        announce(
            (((null == remReport) || remReport.isEmpty())
             ? "No report" : remReport)
            + ", with rem-sleep = "
            + DurationStrings.secsToString(sleepSecsRem));
    }

    protected class StdTestCase
    {
        public final int iMax = 5;
        public final int jMax = 5;
        public final int baseSleepMSec = 100;
        //public final int stepDeltaMSec;
        //public final int totalSleepMSec;
        private final ProgressStringGenerator mStrGen;
        private final String mStrGenName;

        public StdTestCase(ProgressStringGenerator strGen, String name)
        {
            mStrGen = strGen;
            mStrGenName = name;
        }
        private int calcTotalSleep(int stepDeltaMSec)
        {
            int result = 0;
            int deltaMSec = Math.abs(stepDeltaMSec);

            for (int i = 0; i <= iMax; ++i)
            {
                result += jMax * (baseSleepMSec + (i * deltaMSec));
            }
            return result;
        }
        public static final int PROG_INC_CNT = 3;
        public boolean runAllTests(ProgressIncrementer progInc)
            throws Exception
        {
            boolean result = true;
            startTest(mStrGenName);
            result &= runTest(0);
            progInc.incrementProgress();
            result &= runTest(10);
            progInc.incrementProgress();
            result &= runTest(-10);
            progInc.incrementProgress();
            endTest();
            return result;
        }
        private boolean runTest(int stepDeltaMSec) throws Exception
        {
            boolean result = true;
            startTest(
                mStrGenName + ": delta_msec="
                + Integer.toString(stepDeltaMSec));
            TimePoint timePoint = new TimePoint();
            announce("Start-time: " + timePoint.toHmsString());
            try
            {
                final int maxProg = (iMax + 1) * jMax;
                final int totalSleepMSec = calcTotalSleep(stepDeltaMSec);

                int curSleep = baseSleepMSec;
                double remSleepSecs = msecToSecs(totalSleepMSec);
                int prog = 0;

                if (0 > stepDeltaMSec)
                {
                    curSleep += iMax * Math.abs(stepDeltaMSec);
                }
                /* debug info
                announce(
                    "start: totalMSec=" + Integer.toString(totalSleepMSec)
                    + ", remSecs=" + Double.toString(remSleepSecs)
                    + " or " + DurationStrings.secsToString(remSleepSecs)
                    + ", curSleep=" + Integer.toString(curSleep)
                    );
                //*/
                mStrGen.genString(0, maxProg, prog);

                for (int i = 0; i <= iMax; ++i)
                {
                    double curSleepSecs = msecToSecs(curSleep);

                    for (int j = 0; j < jMax; ++j)
                    {
                        Thread.sleep(curSleep);
                        ++prog;
                        remSleepSecs -= curSleepSecs;

                        pubProgRem(
                            remSleepSecs, mStrGen.genString(0, maxProg, prog));
                    }
                    curSleep += stepDeltaMSec;
                }
                DeltaNanoSecs elapsed = timePoint.getElapsedTime();
                timePoint.setNow();
                announce(
                    "End-time: " + timePoint.toHmsString()
                    + ", elapsed = " + elapsed.toDurationString());
            }
            catch (Exception ex)
            {
                result = false;
                assertExcept(ex, null);
            }
            finally
            {
                endTest();
            }
            return result;
        }
    } /* class StdTestCase */

    private static double msecToSecs(int msecs)
    {
        double result =
            (((double)msecs)
             / ((double)DurationConstants.MILLI_SECONDS_PER_SECOND));
        return result;
    } /* msecToSecs */
}
