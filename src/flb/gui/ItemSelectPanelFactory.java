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

import javax.swing.JComponent;
import javax.swing.JPanel;

/**
 * Template factory for creating a {@link LabeledInput} panel for selecting
 * an "item" from an array of items.
 *
 * A generic mechanism for selecting "one of many" would be to provide a
 * pulldown menu with a list to select from.  However, when the number of
 * available selections is small, it makes more sense to use radio buttons.
 *
 * This factory provides a method that chooses which type of panel to create
 * and returns it.
 *
 * @todo Create common abstract type for factory to return.
 *
 ***************************************************************************
 */
public interface ItemSelectPanelFactory
{
    /** Maximum number of items selectable via radio button is {@value} */
    public static final int MAX_RADIO_COUNT = 4;

    /** 
    /**
     * Method that chooses which type of panel to create and returns it.
     *
     * @param label {@link String} containing text to use as a label for
     *      the selection.
     *
     * @param items Array of objects to be selected from.
     *
     * @param <T> Type of item being selected by the returned panel.
     * @param <V> Type of {@link JComponent} being returned by this method.
     *
     * @return {@link JComponent} that implements {@link LabeledInput} for
     *      the type of item being supplied.
     *
     ***********************************************************************
     * /
    @SafeVarargs
    public static <T, V extends JPanel & LabeledInput<T>>
        V createPanel(String label, T... items)
    {
        V result = null;

        if (MAX_RADIO_COUNT < items.length)
        {
            //result = new ItemSelectComboPanel<T>(label, items);
            result = (V)new JPanel();
        }
        else
        {
            result = new ItemSelectRadioPanel<T>(label, items);
        }
        return result;
    } /* createPanel */
}
