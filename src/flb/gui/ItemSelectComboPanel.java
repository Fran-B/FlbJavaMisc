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

import javax.swing.JComboBox;
//import javax.swing.JLabel;
//import javax.swing.JPanel;

/**
 * Template GUI panel for selecting an "item" using a combo-box for the user
 * to select from.
 *
 * <p><b>Notes:</b></p>
 * <ul>
 *   <li>The combo-box implementation is not editable.</li>
 *   <li>
 *     The {@link #setValue} is actually implemented by calling the
 *
 *     {@link JComboBox#setSelectedItem} method.  See that documentation for
 *     details regarding potential usage errors.
 *   </li>
 * </ul>
 *
 * @param <T> Type of item being selected.
 *
 ***************************************************************************
 */
public class ItemSelectComboPanel<T>
    extends AbstractLabeledInputComponent<T, JComboBox<T>>
{
    private final JComboBox<T> mComboBox;

    /**
     * Constructor for class ItemSelectComboPanel
     *
     * @param label {@link String} containing text to use as a label for
     *      the selection.
     *
     * @param items Array of objects to be selected from.
     *
     ***********************************************************************
     */
    @SafeVarargs
    public ItemSelectComboPanel(String label, T... items)
    {
        super(label, new JComboBox<T>());
        mComboBox = getInputComponent();
        mComboBox.setEditable(false);

        for (T thisItem : items)
        {
            mComboBox.addItem(thisItem);
        }
    } /* ItemSelectComboPanel */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    @SuppressWarnings("unchecked")
    public T getValue()
    {
        return (T) mComboBox.getSelectedItem();
    } /* getValue */

    /**
     * Sets the currently selected value using
     * {@link JComboBox#setSelectedItem}.
     *
     * @param newValue Value to set as that currently selected.
     *
     ***********************************************************************
     */
    @Override
    public void setValue(T newValue)
    {
        mComboBox.setSelectedItem(newValue);
    } /* setValue */
}
