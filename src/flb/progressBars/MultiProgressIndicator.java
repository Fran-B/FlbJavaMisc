/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20251012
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
package flb.progressBars;

import java.beans.IndexedPropertyChangeEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.ArrayList;
import java.util.Collection;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JPanel;

import flb.gui.UiGlobals;

/**
 * {@link javax.swing.JComponent} that supports multiple 
 * {@link ProgressIndicator} instances.
 * <p>
 *
 * Note that although this implements the {@link PropertyChangeListener}
 * interface, it only responds to {@link IndexedPropertyChangeEvent}
 * instances in order to pass them to the {@link ProgressIndicator} instance
 * chosen by index.  Events with indexes outside the component list will be
 * silently ignored.  This has the side-effect that "state" events will not
 * get passed and therefore "minimum progress" will not automatically be set
 * when the "worker" being listened to starts.
 *
 * </p>
 *
 * @see ProgressIndicator
 * @see flb.gui.PropertyDisplayDialog
 *
 ***************************************************************************
 */
public class MultiProgressIndicator extends JPanel
    implements PropertyChangeListener, UiGlobals
{
    private final ArrayList<ProgressIndicator> mProgPanelList;

    /*
    // Constants to later inherit from UiGlobals
    private final int H_SPACE = 2;
    private final int V_SPACE = 2;
    //*/

    /**
     * Constructor for class MultiProgressIndicator
     *
     * @param indicators {@link Collection} of {@link ProgressIndicator}
     *      instances to include on this component.
     *
     ***********************************************************************
     */
    public MultiProgressIndicator(Collection<ProgressIndicator> indicators)
    {
        if (null == indicators)
        {
            throw new IllegalArgumentException(
                "MultiProgressIndicator requires non-null ProgressIndicator list.");
        }
        mProgPanelList = new ArrayList<>(indicators.size());

        for (ProgressIndicator thisPanel : indicators)
        {
            if (null == thisPanel)
            {
                throw new IllegalArgumentException(
                    "MultiProgressIndicator got null ProgressIndicator member."
                    );
            }
            mProgPanelList.add(thisPanel);
        }
        setupDisplay();
        
    } /* MultiProgressIndicator */

    /**
     * Gets the {@link ProgressIndicator} at the given index in the displayed
     * indicator list.
     *
     * @param index Index into indicator array whose indicator is desired.
     *
     * @return The {@link ProgressIndicator} at the given index in the
     *      displayed indicator list; null when index is not valid.
     *
     ***********************************************************************
     */
    public ProgressIndicator getIndicator(int index)
    {
        ProgressIndicator result = null;

        try
        {
            result = mProgPanelList.get(index);
        }
        catch (IndexOutOfBoundsException ex)
        {
            // ignore invalid index
        }
        return result;

    } /* getIndicator */

    /**
     * Sets the progress-value of all member progress-bars to their minimum
     * value.
     *
     * <p>Note that swing is not thread-safe so calls of this method should
     * occur either before active use or from the event thread.
     *
     ***********************************************************************
     */
    public void resetAll()
    {
        for (ProgressIndicator thisProgress : mProgPanelList)
        {
            thisProgress.setValue(thisProgress.getProgressBar().getMinimum());
        }
    } /* resetAll */

    private void setupDisplay()
    {
        this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        boolean needStrut = false;

        for (ProgressIndicator thisPanel : mProgPanelList)
        {
            if (needStrut)
            {
                this.add(Box.createVerticalStrut(V_SPACE));
            }
            else
            {
                needStrut = true;
            }
            this.add(thisPanel);
        }
    } /* setupDisplay */

    /**
     * {@inheritDoc}
     *
     ***********************************************************************
     */
    @Override
    public void propertyChange(PropertyChangeEvent evt)
    {
        if (evt instanceof IndexedPropertyChangeEvent) {
            IndexedPropertyChangeEvent ievt =
                (IndexedPropertyChangeEvent) evt;
            ProgressIndicator panel = getIndicator(ievt.getIndex());

            if (null != panel)
            {
                panel.propertyChange(evt);
            }
        }
    }
}
