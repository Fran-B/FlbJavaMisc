/**
 *
 * Copyright (C) 2023 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20231121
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
package flb.gui;

import java.awt.Dimension;
import java.util.Collection;
import java.util.ArrayList;
import java.util.List;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
//import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;

//import flb.gui.UiGlobals;

/**
 * Panel to provide access to information in Multiple String Fields.
 *
 *
 ***************************************************************************
 */
public class MultiStringFieldContentPanel extends JPanel implements UiGlobals
{
    private final ArrayList<JLabel> mFieldLabels = new ArrayList<JLabel>();
    private final ArrayList<JTextField> mInputFields =
        new ArrayList<JTextField>();

    /**
     * Initializing constructor for class MultiStringFieldContentPanel
     *
     * Sets labels and clears field content.
     *
     * @param labels Collection of Strings to use as field labels.
     *
     ***********************************************************************
     */
    public MultiStringFieldContentPanel(final Collection<String> labels)
    {
        this.setLayout(new BoxLayout(this, BoxLayout.PAGE_AXIS));
        Box center = Box.createVerticalBox();
        Dimension prefDim = null;
        Dimension minDim = null;
        boolean isFirst = true;

        mFieldLabels.ensureCapacity(labels.size());
        mInputFields.ensureCapacity(labels.size());

        for (String thisStr: labels)
        {
            JLabel thisLabel = new JLabel(thisStr);
            JTextField thisFld = new JTextField();

            thisLabel.setHorizontalAlignment(SwingConstants.RIGHT);

            mFieldLabels.add(thisLabel);
            mInputFields.add(thisFld);

            Box thisBox = Box.createHorizontalBox();
            thisBox.add(Box.createHorizontalStrut(H_SPACE * 2));
            thisBox.add(thisLabel);
            thisBox.add(Box.createHorizontalStrut(H_SPACE));
            thisBox.add(thisFld);
            thisBox.add(Box.createHorizontalStrut(H_SPACE));

            if (isFirst)
            {
                center.add(Box.createVerticalGlue());
                prefDim = thisLabel.getPreferredSize();
                minDim = thisLabel.getMinimumSize();
                isFirst = false;
            }
            else
            {
                center.add(Box.createVerticalStrut(V_SPACE));
                prefDim =
                    UiGlobals.largestDim(
                        prefDim, thisLabel.getPreferredSize());
                minDim =
                    UiGlobals.largestDim(
                        minDim, thisLabel.getMinimumSize());
            }
            center.add(thisBox);
        }
        center.add(Box.createVerticalGlue());

        for (JLabel thisLabel : mFieldLabels)
        {
            thisLabel.setPreferredSize(prefDim);
            thisLabel.setMinimumSize(minDim);
        }
        this.add(center);

    } /* MultiStringFieldContentPanel */

    /**
     * Obtains a list of the field values.
     *
     * @return List of strings containing the field values.
     *
     ***********************************************************************
     */
    public List<String> getContent()
    {
        List<String> result = new ArrayList<String>(mInputFields.size());

        for (JTextField thisField : mInputFields)
        {
            result.add(thisField.getText());
        }
        return result;
    } /* getContent */

    /**
     * Sets the field values to be displayed.
     *
     * The provided data collection may be null, and must not contain
     * more members than the defined list of labels.
     *
     * @param data Collection of strings containing the field values
     *      to display.
     *
     ***********************************************************************
     */
    public void setContent(final Collection<String> data)
    {
        final int FIELD_COUNT = mInputFields.size();
        int i = 0;

        if ((null != data) &&  (!data.isEmpty()))
        {
            final int dataSize = data.size();

            if (FIELD_COUNT < dataSize)
            {
                throw new RuntimeException(
                    "MultiStringField content size '"
                    + Integer.toString(dataSize)
                    + "' exceeds expected maximum of '"
                    + Integer.toString(FIELD_COUNT)
                    + "'");
            }
            for (String thisStr : data)
            {
                mInputFields.get(i).setText(thisStr);
                ++i;
            }
        }
        for (;FIELD_COUNT > i; ++i)
        {
            mInputFields.get(i).setText("");
        }
    } /* setContent */
}
