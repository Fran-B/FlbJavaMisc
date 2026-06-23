/**
 *
 * Copyright (C) 2026 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20260403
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

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.FlowLayout;
import java.util.TreeMap;

import javax.swing.border.TitledBorder;
import javax.swing.ButtonGroup;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;

/**
 * Template GUI panel for selecting an "item" using a group of radio-buttons
 * for the user to select from.
 *
 * @param <T> Type of item being selected.
 *
 ***************************************************************************
 */
public class ItemSelectRadioPanel<T> extends JPanel
    implements ActionListener, LabeledInput<T>, UiGlobals
{
    private final TitledBorder mBorder = new TitledBorder("");
    private final ButtonGroup mButtonGroup = new ButtonGroup();
    private final TreeMap<String, ButtonMapItem> mItemButtonMap =
        new TreeMap<>();
    private ButtonMapItem mCurSelection = null;

    private class ButtonMapItem
    {
        private final JRadioButton mBtn;
        private final T mValue;

        public ButtonMapItem(JRadioButton btn, T value)
        {
            mBtn = btn;
            mValue = value;
        }
        public JRadioButton getButton()
        {
            return mBtn;
        }
        public T getValue()
        {
            return mValue;
        }
    }; // class ButtonMapItem

    /**
     * Constructor for class ItemSelectRadioPanel
     *
     * @param label {@link String} containing text to use as a label for
     *      the selection.
     *
     * @param items Array of objects to be selected from.
     *
     ***********************************************************************
     */
    @SafeVarargs
    public ItemSelectRadioPanel(String label, T... items)
    {
        mBorder.setTitle(label);
        this.setLayout(new FlowLayout(FlowLayout.CENTER, H_SPACE, V_SPACE));
        this.setBorder(mBorder);

        for (T thisItem : items)
        {
            String keyStr = getCmdKey(thisItem);
            JRadioButton thisBtn = new JRadioButton(keyStr);

            thisBtn.setActionCommand(keyStr);
            thisBtn.addActionListener(this);
            mButtonGroup.add(thisBtn);

            mItemButtonMap.put(keyStr, new ButtonMapItem(thisBtn, thisItem));
            this.add(thisBtn);
        }

    } /* ItemSelectRadioPanel */

    /**
     * Converts item into String for use as key, command and label
     *
     * @param item Selectable item being mapped.
     *
     * @return String to use for representing the item.
     *
     ***********************************************************************
     */
    protected String getCmdKey(T item)
    {
        return item.toString();
    } /* getCmdKey */

    /*
     ***********************************************************************
     * Needed ActionListener Methods
     ***********************************************************************
     */
    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public void actionPerformed(ActionEvent e)
    {
        mCurSelection = mItemButtonMap.get(e.getActionCommand());
    } /* actionPerformed */

    /*
     ***********************************************************************
     * Needed LabeledInput Methods
     ***********************************************************************
     */
    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public T getValue()
    {
        T result = null;

        if (null != mCurSelection)
        {
            result = mCurSelection.getValue();
        }
        return result;
    } /* getValue */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public void setValue(T newValue)
        throws UnsupportedOperationException
    {
        ButtonMapItem mapItem = null;

        if (null != newValue)
        {
            mapItem = mItemButtonMap.get(getCmdKey(newValue));
        }
        if (null != mapItem)
        {
            mapItem.getButton().setSelected(true);
        }
        else
        {
            mButtonGroup.clearSelection();
        }
    } /* setValue */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public void relabel(String text)
        throws UnsupportedOperationException
    {
        mBorder.setTitle(text);
    } /* relabel */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public void setValueToolTip(String text)
        throws UnsupportedOperationException
    {
        this.setToolTipText(text);
    } /* setValueToolTip */
}
