/**
 * Copyright (C) 2025 Francis L. Belliveau
 *
 * @author Francis L. Belliveau
 * @since 20250424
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
package flb.enc;

import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

import flb.progressBars.ProgressIncrementer;
//import flb.util.TimePoint; // DBG_TIME

/**
 * Script manager for a sequence of {@link AbstractEncStep}
 * <p>
 *
 * An instance of this class helps simplify an {@link AbstractEncMgr}
 * implementation.  Since decoding requires that the encoding process be
 * performed in reverse, an implementation can set up a list of encoding
 * steps and have them executed in the correct order by an instance of this
 * manager.
 *
 * </p><p>
 *
 * It is acknowledged that some steps in the process may need to be
 * "configured" differently, depending on which direction they will be
 * executed in.  However, it is expected that "configuration" can be applied
 * before encoding, and recovered during decoding.
 *
 * </p><p>
 *
 * It is also possible that some "configuration information" may need to be
 * obtained in order to configure the steps before decoding.  In that case
 * the {@link AbstractEncMgr} implementation can add the needed information
 * to the content after calling the {@link #encode} method.  Then it can
 * remove the extra information before creating a script and calling the
 * {@link #decode} method.
 *
 * </p>
 ***************************************************************************
 */
public class EncScriptMgr implements StepMgr
{
    /** Set true to produce debug output */
    private static final boolean DBG_PROC = false;

    /* * Set true to produce timing output */
    //private static final boolean DBG_TIME = true;

    /** List of steps to execute */
    private final LinkedList<AbstractEncStep> mEncSteps = new LinkedList<>();

    /** List of StepMgr steps being managed. */
    private final LinkedList<StepMgr> mStepMgrs = new LinkedList<>();

    /** {@link ProgressIncrementer} to use during operations. */
    private ProgressIncrementer mProgInc = StepMgr.validIncrementer(null);

    /**
     * Default constructor for class EncScriptMgr
     *
     * Creates a manager with an empty script.
     *
     ***********************************************************************
     */
    public EncScriptMgr()
    {
        // nothing needed here
    } /* EncScriptMgr */

    /**
     * Adds a step to the encoding process.
     *
     * @param theStep {@link AbstractEncStep} to add to the process.
     * @throws IllegalArgumentException When first step does not indicate
     *      is can be used as a first step.
     *
     ***********************************************************************
     */
    public void addEncStep(AbstractEncStep theStep)
        throws IllegalArgumentException
    {
        if (mEncSteps.isEmpty())
        {
            if (!theStep.isFirst())
            {
                throw new IllegalArgumentException(
                    theStep.getClass().getName()
                    + " is not allowed as a first-step.");
            }
        }
        mEncSteps.add(theStep);
        if (StepMgr.class.isInstance(theStep))
        {
            mStepMgrs.add(StepMgr.class.cast(theStep));
        }
    } /* addEncStep */

    /**
     * Clears all steps from this instance.
     *
     ***********************************************************************
     */
    public void clear()
    {
        mEncSteps.clear();
        mStepMgrs.clear();
    } /* clear */

    /**
     * Decodes a given list of bytes.
     *
     * @param input List of bytes to decode.
     *
     * @param progInc {@link ProgressIncrementer} to use for incrementing
     *      progress as each "process step" is executed.
     *      Use null to ignore progress.
     *
     * @return String containing the decoded content.
     * @throws EncTransformException when a decoding problem occurs.
     *
     ***********************************************************************
     */
    public String decode(List<Byte> input, ProgressIncrementer progInc)
        throws EncTransformException
    {
        String result = null;
        List<Byte> byteList = input;
        Iterator<AbstractEncStep> scriptIt = mEncSteps.descendingIterator();
        int stepNum = 0;
        int theSize = 0;
        //TimePoint beginTime = new TimePoint(); // DBG_TIME
        //TimePoint startTime = new TimePoint(); // DBG_TIME

        this.setProgressIncrementer(progInc);

        mProgInc.setProgressMax(this.getStepCount());

        /*
        if (DBG_TIME && !DBG_PROC)
        {
            System.out.println("esSM.decode...");
        } //*/
        if (DBG_PROC)
        {
            System.out.println(
                "esSM.dec([0]="
                + Integer.toHexString(Byte.toUnsignedInt(input.get(0)))
                + ",s="
                + Integer.toString(input.size())
                + ")...");
        }
        while (scriptIt.hasNext())
        {
            AbstractEncStep thisStep = scriptIt.next();
            //startTime.setNow(); // DBG_TIME

            if (DBG_PROC)
            {
                System.out.print(
                    "...esSM.dec: "
                    + Integer.toString(stepNum++)
                    + ": ([0]=");
            }
            if (scriptIt.hasNext())
            {
                byteList = thisStep.decAsNotLast(byteList);
                if (DBG_PROC)
                {
                    theSize = byteList.size();
                    System.out.print(
                        byteToHexStr(byteList.get(0))
                        + ", s="
                        + Integer.toString(theSize)
                        );
                }
            }
            else
            {
                result = thisStep.decAsLast(byteList);
                if (DBG_PROC)
                {
                    theSize = result.length();
                    System.out.print(
                        "'"
                        + result.charAt(0)
                        + "',s="
                        + Integer.toString(theSize)
                        );
                }
            }
            if (DBG_PROC)
            {
                System.out.println(
                    ") "
                    + ((theSize < 10)
                       ? "  " : (theSize < 100) ? " " : "")
                    + thisStep.getClass().toString()
                    + "...");
            }
            /*
            if (DBG_TIME)
            {
                System.out.println(
                    "-- elapsed = "
                    + startTime.getElapsedTime().toHmsString()
                    +" for "
                    + thisStep.getClass().toString());
            } //*/
            mProgInc.incrementProgress();
        }
        /*
        if (DBG_TIME)
        {
            System.out.println(
                "---esSM.decode total = "
                + beginTime.getElapsedTime().toHmsString());
        } //*/
        return result;
    } /* decode */

    /**
     * Encodes a given input string.
     *
     * @param input String whose content should be encoded.
     *
     * @param progInc {@link ProgressIncrementer} to use for incrementing
     *      progress as each "process step" is executed.
     *      Use null to ignore progress.
     *
     * @return List of bytes representing the encrypted document.
     * @throws EncTransformException if the encryption fails.
     *
     ***********************************************************************
     */
    public List<Byte> encode(String input, ProgressIncrementer progInc)
        throws EncTransformException
    {
        List<Byte> result = null;
        int stepNum = 0;

        this.setProgressIncrementer(progInc);

        mProgInc.setProgressMax(this.getStepCount());

        if (DBG_PROC)
        {
            System.out.println(
                "esSM.enc([0]='"
                + input.charAt(0)
                + "',s="
                + Integer.toString(input.length())
                + ")...");
        }
        for (AbstractEncStep thisStep : mEncSteps)
        {
            if (null == result)
            {
                result = thisStep.encAsFirst(input);
            }
            else
            {
                result = thisStep.encAsNotFirst(result);
            }
            if (DBG_PROC)
            {
                System.out.println(
                    "...esSM.enc: "
                    + Integer.toString(stepNum++)
                    + ": ([0]="
                    + byteToHexStr(result.get(0))
                    + ",s="
                    + Integer.toString(result.size())
                    + ") "
                    + ((result.size() < 10)
                       ? "  " : (result.size() < 100) ? " " : "")
                    + thisStep.getClass().toString()
                    + "...");
            }
            mProgInc.incrementProgress();
        }
        return result;
    } /* encode */

    private String byteToHexStr(byte val)
    {
        StringBuilder buff = new StringBuilder(2);
        int uIntVal = Byte.toUnsignedInt(val);

        if (10 > uIntVal)
        {
            buff.append('0');
        }
        buff.append(Integer.toHexString(uIntVal));

        return buff.toString();

    } /* byteToHexStr */

    /*
     ***********************************************************************
     * StepMgr implementation
     ***********************************************************************
     */
    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public int getStepCount()
    {
        int result = mEncSteps.size();

        for (StepMgr thisMgr : mStepMgrs)
        {
            result += thisMgr.getStepCount();
        }
        return result;
    }

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public void setProgressIncrementer(ProgressIncrementer progInc)
    {
        mProgInc = StepMgr.validIncrementer(progInc);
        for (StepMgr thisMgr : mStepMgrs)
        {
            thisMgr.setProgressIncrementer(mProgInc);
        }
    }
}
