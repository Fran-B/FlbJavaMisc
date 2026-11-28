/**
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
 ***************************************************************************
 */
package flb.gui;

import java.awt.Dimension;
import java.util.Collection;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.text.JTextComponent;
import javax.swing.JTextField;
//import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;

//import flb.gui.UiGlobals;

/*
 * When a large descriptive set of text is written into a text-field
 * the content automatically scrolls to show the last characters
 * entered at the right end of the field. It seems to not accept
 * newlines and can only be scrolled using cursor position movement.
 */
/**
 * Panel to provide access to information in Multiple String Fields.
 *
 * This panel is designed to obtain a small amount of text for each "field"
 * using a {@link JTextField} for input. Such a "field" accepts only a
 * single line of text and can be difficult to use when the string extends
 * well beyond the width of the field.
 *
 * Large amounts of text are better supported using a {@link JTextArea} that
 * also supports newline characters.  Therefore, an added feature of this
 * panel is that the "last field" can be configured to accept more than a
 * single line of text.  Since only one such field is supported, it must be
 * the last field in the list.
 *
 ***************************************************************************
 */
public class MultiStringFieldContentPanel extends JPanel implements UiGlobals
{
    private final ArrayList<JLabel> mFieldLabels = new ArrayList<JLabel>();
    private final ArrayList<JTextComponent> mInputFields =
        new ArrayList<>();
    private JScrollPane mScrollPane = null;

    /**
     * Initializing constructor for class MultiStringFieldContentPanel with
     * all single-line text input fields.
     *
     * Sets labels and clears all field content.
     *
     * @param labels Collection of Strings to use as field labels.
     *
     ***********************************************************************
     */
    public MultiStringFieldContentPanel(final Collection<String> labels)
    {
        this(labels, 0);
    } /* MultiStringFieldContentPanel */

    /**
     * Initializing constructor for class MultiStringFieldContentPanel
     * potentially with the last allowing for multi-line text input.
     *
     * Sets labels and clears all field content.
     *
     * Note that when the {@code lastAreaHeight} is set to a value greater
     * than one, a {@link JTextArea} will be used for that field rather than
     * a {@link JTextField} thus allowing that field to wrap and scroll, as
     * well as accept multiple lines of text as input.
     *
     * @param labels Collection of Strings to use as field labels.
     *
     * @param lastAreaHeight number of visible lines to allow the last field
     *      to show.  Must be greated than one to allow multi-line input.
     *
     ***********************************************************************
     */
    public MultiStringFieldContentPanel(
        final Collection<String> labels, int lastAreaHeight)
    {
        this.setLayout(new BoxLayout(this, BoxLayout.PAGE_AXIS));
        Box center = Box.createVerticalBox();
        Dimension prefDim = null;
        Dimension minDim = null;
        Dimension minTxtDim = null;

        mFieldLabels.ensureCapacity(labels.size());
        mInputFields.ensureCapacity(labels.size());

        //center.add(Box.createVerticalGlue());
        center.add(Box.createVerticalStrut(V_SPACE));

        Iterator<String> iter = labels.iterator();

        while (iter.hasNext())
        {
            String thisStr = iter.next();
            JLabel thisLabel = null;
            JTextComponent thisFld = null;

            if ((1 < lastAreaHeight) && (!iter.hasNext()))
            {
                JTextArea thisTxt = new JTextArea();
                thisFld = thisTxt;

                //setTextAreaProperties(thisTxt, minTxtDim, lastAreaHeight);

                thisTxt.setRows(lastAreaHeight);
                thisTxt.setColumns(32);
                thisTxt.setLineWrap(true);
                thisTxt.setWrapStyleWord(true);

                JScrollPane pane = new JScrollPane(thisFld);
                pane.setBorder(BorderFactory.createTitledBorder(thisStr));

                center.add(pane);
                center.add(Box.createVerticalStrut(V_SPACE * 2));
            }
            else
            {
                thisLabel = new JLabel(thisStr);
                JTextField thisTxt = new JTextField();
                thisFld = thisTxt;

                if (null == minTxtDim)
                {
                    minTxtDim = thisTxt.getMinimumSize();
                }
                setTextFieldProperties(thisTxt);
                thisLabel.setHorizontalAlignment(SwingConstants.RIGHT);


                Box thisBox = Box.createHorizontalBox();
                thisBox.add(Box.createHorizontalStrut(H_SPACE * 2));
                thisBox.add(thisLabel);
                thisBox.add(Box.createHorizontalStrut(H_SPACE));
                thisBox.add(thisFld);
                thisBox.add(Box.createHorizontalStrut(H_SPACE));

                if (mInputFields.isEmpty()) // is-first
                {
                    prefDim = thisLabel.getPreferredSize();
                    minDim = thisLabel.getMinimumSize();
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

            mFieldLabels.add(thisLabel);
            mInputFields.add(thisFld);
        }
        center.add(Box.createVerticalStrut(V_SPACE));

        for (JLabel thisLabel : mFieldLabels)
        {
            if (null != thisLabel)
            {
                thisLabel.setPreferredSize(prefDim);
                thisLabel.setMinimumSize(minDim);
            }
        }
        this.add(center);

    } /* MultiStringFieldContentPanel */

    private static void setTextFieldProperties(JTextField field)
    {
        Dimension prefSize = field.getPreferredSize();
        Dimension maxSize = field.getMaximumSize();
        maxSize.height = prefSize.height;
        field.setMaximumSize(maxSize);
    } /* setTextFieldProperties */

    /**
     * Obtains a list of the field values including those of any
     * disabled/non-visible fields.
     *
     * @return List of strings containing the field values.
     *
     ***********************************************************************
     */
    public List<String> getContent()
    {
        List<String> result = new ArrayList<String>(mInputFields.size());

        for (JTextComponent thisField : mInputFields)
        {
            result.add(thisField.getText());
        }
        return result;
    } /* getContent */

    /**
     * Sets the field values to be displayed.
     *
     * The provided data collection may be null, and must not contain more
     * members than the defined list of labels, although it may contain
     * fewer.  Fields that data is not supplied for will be cleared.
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

    /**
     * Determines if a given integer is a valid field index throwing
     * an exception when it is not.
     *
     * @param index Zero-based field index to check.
     *
     * @throws RuntimeException
     *
     ***********************************************************************
     */
    private void assertValidIndex(int index)
        throws RuntimeException
    {
        if ((0 > index) || (mInputFields.size() <= index))
        {
            throw new RuntimeException(
                "Invalid MultiStringField field index '"
                + Integer.toString(index)
                + "' for field count "
                + Integer.toString(mInputFields.size())
                );
        }
    }

    /**
     * Gets the value-string for a given field.
     *
     * @param index Zero-based index of field to get.
     *
     * @return String currently held by the field.
     *
     ***********************************************************************
     */
    public String getVal(int index)
    {
        assertValidIndex(index);
        return mInputFields.get(index).getText();
    } /* getVal */

    /**
     * Sets the value-string for a given field.
     *
     * @param index Zero-based index of field to set.
     *
     * @param val String to set as the field value.
     *
     ***********************************************************************
     */
    public void setVal(int index, String val)
    {
        assertValidIndex(index);
        mInputFields.get(index).setText(val);
    } /* setVal */

    /**
     * Sets all fields as enabled to accept input or not.
     *
     * Disabled fields are useful for showing users important values
     * that they are not allowed to change.
     *
     * @param enabled Set true to enable fields to accept input, false
     *      to prevent it.
     *
     ***********************************************************************
     */
    public void setAllEnabled(boolean enabled)
    {
        for (JTextComponent thisField : mInputFields)
        {
            thisField.setEnabled(enabled);
        }
    } /* setAllEnabled */

    /**
     * Sets the identified field as enabled to accept input or not.
     *
     * Disabled fields are useful for showing users important values
     * that they are not allowed to change.
     *
     * @param index Zero-based index of field to modify.
     *
     * @param enabled Set true to enable field to accept input, false
     *      to prevent it.
     *
     ***********************************************************************
     */
    public void setEnabled(int index, boolean enabled)
    {
        assertValidIndex(index);
        mInputFields.get(index).setEnabled(enabled);
    } /* setEnabled */

    /**
     * Sets the identified field as visible or not.
     *
     * Invisible fields are allow the same panel to be used for subsets
     * of values.
     *
     * @param index Zero-based index of field to modify.
     *
     * @param visible Set true to make field visible, false for invisible.
     *
     ***********************************************************************
     */
    public void setVisible(int index, boolean visible)
    {
        assertValidIndex(index);
        JLabel thisLabel = mFieldLabels.get(index);
        if (null != thisLabel)
        {
            thisLabel.setVisible(visible);
            mInputFields.get(index).setVisible(visible);
        }
        else if (null == mScrollPane)
        {
            throw new RuntimeException(
                "Invalid MultiStringField field index: "
                + Integer.toString(index)
                );
        }
        else
        {
            mScrollPane.setVisible(visible);
        }
    } /* setVisible */
}
