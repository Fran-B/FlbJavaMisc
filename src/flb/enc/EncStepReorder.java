/**
 * Copyright (C) 2025 Francis L. Belliveau
 *
 * @author Francis L. Belliveau
 * @since 20250422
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

import java.util.LinkedList;
import java.util.List;

import flb.progressBars.ProgressIncrementer;
//import flb.util.TimePoint; // DBG_TIME

/**
 * Transform step that reorders the bytes in the input list.
 *
 *
 ***************************************************************************
 */
public class EncStepReorder extends AbstractEncNextStep implements StepMgr
{
    /* * Set true to produce timing output */
    //private static final boolean DBG_TIME = true;

    private final LinkedList<AbstractReorderEncStep> mStepList;

    private ProgressIncrementer mProgInc = StepMgr.validIncrementer(null);

    /**
     * Default constructor for class EncStepReorder
     * Creates an empty step that does nothing.
     ***********************************************************************
     */
    public EncStepReorder()
    {
        this(new LinkedList<AbstractReorderEncStep>());
    } /* EncStepReorder */

    /**
     * Constructor for class EncStepReorder
     *
     * @param stepList List of {@link AbstractReorderEncStep} steps to
     *      perform.
     *
     ***********************************************************************
     */
    public EncStepReorder(List<AbstractReorderEncStep> stepList)
    {
        mStepList = new LinkedList<>(stepList);

    } /* EncStepReorder */

    /**
     * Adds a step to this reorder transform.
     *
     * @param newStep {@link AbstractReorderEncStep} step to add.
     *
     ***********************************************************************
     */
    public void addStep(AbstractReorderEncStep newStep)
    {
        mStepList.add(newStep);

    } /* addStep */

    /** {@inheritDoc}
     */
    public List<Byte> encAsNotFirst(List<Byte> input)
        throws UnsupportedOperationException, EncTransformException
    {
        List<Integer> indexOrder = getOrder(input.size());
        LinkedList<Byte> result = new LinkedList<>();

        for (int thisIndex : indexOrder)
        {
            result.add(input.get(thisIndex));
        }
        return result;

    } /* encAsNotFirst */

    /** {@inheritDoc}
     */
    public List<Byte> decAsNotLast(List<Byte> input)
        throws UnsupportedOperationException, EncTransformException
    {
        int listSize = input.size();
        List<Integer> indexOrder = getOrder(listSize);
        LinkedList<Byte> result = new LinkedList<>();

        for (int i = 0; i < listSize; ++i)
        {
            int thisIndex = indexOrder.indexOf(i);
            result.add(input.get(thisIndex));
        }
        return result;

    } /* decAsNotLast */

    private List<Integer> getOrder(int indexCnt)
        throws EncTransformException
    {
        List<Integer> result = new LinkedList<>();
        //TimePoint startTime = new TimePoint(); // DBG_TIME

        for (int i = 0; i < indexCnt; ++i)
        {
            result.add(i);
        }
        //private final List<AbstractReorderEncStep> mStepList;
        for (AbstractReorderEncStep thisStep : mStepList)
        {
            //startTime.setNow(); // DBG_TIME
            result = thisStep.reorder(result);
            mProgInc.incrementProgress();
            /*
            if (DBG_TIME)
            {
                System.out.println(
                    "  -- elapsed = "
                    + startTime.getElapsedTime().toHmsString()
                    +" for "
                    + thisStep.getClass().toString());
            } //*/
        }
        return result;
    } /* reorder */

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
        return mStepList.size();
    }

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public void setProgressIncrementer(ProgressIncrementer progInc)
    {
        mProgInc = StepMgr.validIncrementer(progInc);
    }
}
