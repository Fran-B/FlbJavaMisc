/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20250415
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
import java.util.Iterator;
import java.util.List;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Panel to provide access to information in Multiple Enum Fields.
 *
 *
 ***************************************************************************
 */
public class MultiEnumFieldContentPanel extends JPanel implements UiGlobals
{
    private final ArrayList<JLabel> mFieldLabels = new ArrayList<>();
    private final ArrayList<JComboBox<Enum>> mInputFields =
        new ArrayList<>();

    /**
     * Initializing constructor for class MultiEnumFieldContentPanel
     *
     * Sets labels and unselected field content.
     *
     * @param labels List of Strings to use as field labels.
     *
     * @param enumVals List of arrays of enum members identifying the
     *      choices available to the user.
     *
     * @throws IllegalArgumentException when list sizes are not equal.
     *
     ***********************************************************************
     */
    public MultiEnumFieldContentPanel(
        List<String> labels, List<Enum[]> enumVals)
        throws IllegalArgumentException
    {
        this.setLayout(new BoxLayout(this, BoxLayout.PAGE_AXIS));
        Box center = Box.createVerticalBox();
        Dimension prefFldDim = null;
        Dimension minFldDim = null;
        Dimension prefLblDim = null;
        Dimension minLblDim = null;
        boolean isFirst = true;

        if (labels.size() != enumVals.size())
        {
            throw new IllegalArgumentException(
                "MultiEnumFieldContentPanel content list size mismatch: "
                + Integer.toString(labels.size())
                + " != "
                + Integer.toString(enumVals.size())
                );
        }

        mFieldLabels.ensureCapacity(labels.size());
        mInputFields.ensureCapacity(labels.size());

        Iterator<String> labelIt = labels.iterator();
        Iterator<? extends Enum[]> enumIt = enumVals.iterator();

        while (labelIt.hasNext())
        {
            JLabel thisLabel = new JLabel(labelIt.next());
            JComboBox<Enum> thisField = new JComboBox<>(enumIt.next());
            thisField.setEditable(false);

            thisLabel.setHorizontalAlignment(SwingConstants.RIGHT);

            mFieldLabels.add(thisLabel);
            mInputFields.add(thisField);

            Box thisBox = Box.createHorizontalBox();
            thisBox.add(Box.createHorizontalStrut(H_SPACE * 2));
            thisBox.add(thisLabel);
            thisBox.add(Box.createHorizontalStrut(H_SPACE));
            thisBox.add(thisField);
            thisBox.add(Box.createHorizontalStrut(H_SPACE));

            if (isFirst)
            {
                center.add(Box.createVerticalGlue());
                prefFldDim = thisField.getPreferredSize();
                minFldDim = thisField.getMinimumSize();
                prefLblDim = thisLabel.getPreferredSize();
                minLblDim = thisLabel.getMinimumSize();
                isFirst = false;
            }
            else
            {
                center.add(Box.createVerticalStrut(V_SPACE));
                prefFldDim =
                    UiGlobals.largestDim(
                        prefFldDim, thisField.getPreferredSize());
                minFldDim =
                    UiGlobals.largestDim(
                        minFldDim, thisField.getMinimumSize());
                prefLblDim =
                    UiGlobals.largestDim(
                        prefLblDim, thisLabel.getPreferredSize());
                minLblDim =
                    UiGlobals.largestDim(
                        minLblDim, thisLabel.getMinimumSize());
            }
            center.add(thisBox);
        }
        center.add(Box.createVerticalGlue());

        for (JComboBox thisItem : mInputFields)
        {
            thisItem.setPreferredSize(prefFldDim);
            thisItem.setMinimumSize(minFldDim);
        }
        for (JLabel thisItem : mFieldLabels)
        {
            thisItem.setPreferredSize(prefLblDim);
            thisItem.setMinimumSize(minLblDim);
        }
        this.add(center);

    } /* MultiEnumFieldContentPanel */

    /**
     * Obtains a list of the field values.
     *
     * @return List of enum containing the field values; some may be null.
     *
     ***********************************************************************
     */
    public List<Enum> getContent()
    {
        List<Enum> result = new ArrayList<>(mInputFields.size());

        for (JComboBox thisField : mInputFields)
        {
            result.add((Enum)thisField.getSelectedItem());
        }
        return result;
    } /* getContent */

    /**
     * Sets the field values to be displayed.
     *
     * The provided data collection may be null, and must not contain
     * more members than the defined list of labels.
     *
     * @param data Collection of enum members containing the field values
     *      to display.
     *
     ***********************************************************************
     */
    public void setContent(final Collection<Enum> data)
    {
        final int FIELD_COUNT = mInputFields.size();
        int i = 0;

        if ((null != data) &&  (!data.isEmpty()))
        {
            final int dataSize = data.size();

            if (FIELD_COUNT < dataSize)
            {
                throw new IllegalArgumentException(
                    "MultiStringField content size '"
                    + Integer.toString(dataSize)
                    + "' exceeds expected maximum of '"
                    + Integer.toString(FIELD_COUNT)
                    + "'");
            }
            for (Enum thisEnum : data)
            {
                mInputFields.get(i).setSelectedItem(thisEnum);
                ++i;
            }
        }
        for (;FIELD_COUNT > i; ++i)
        {
            mInputFields.get(i).setSelectedIndex(-1);
        }
    } /* setContent */

}
