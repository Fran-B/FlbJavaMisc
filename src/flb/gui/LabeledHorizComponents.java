/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20250522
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

import java.awt.Component;

import javax.swing.border.Border;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Panel containing an optional label followed horizontally by some GUI
 * components.
 *
 ***************************************************************************
 */
public class LabeledHorizComponents extends JPanel implements UiGlobals
{
    /**
     * Constructor for class LabeledHorizComponents
     *
     * @param label String containing the label text; may be null.
     * @param components Components to place following the label.
     *
     ***********************************************************************
     */
    public LabeledHorizComponents(final String label, Component... components)
    {
        this(label, (String)null, components);

    } /* LabeledHorizComponents */

    /**
     * Constructor for class LabeledHorizComponents with optional titled
     * border.
     *
     * @param label String containing the label text.
     * @param title String containing the title for the border.
     *      Empty string produces border without title, null no border.
     * @param components Components to place following the label.
     *
     ***********************************************************************
     */
    public LabeledHorizComponents(
        final String label, String title, Component... components)
    {
        this(
            label,
            (null == title) ? null : BorderFactory.createTitledBorder(title),
            components);

    } /* LabeledHorizComponents */

    /**
     * Constructor for class LabeledHorizComponents with optional border.
     *
     * @param label String containing the label text.
     * @param border Border for the group of components; null for none.
     * @param components Components to place following the label.
     *
     ***********************************************************************
     */
    public LabeledHorizComponents(
        final String label, Border border, Component... components)
    {
        if (null != border)
        {
            this.setBorder(border);
        }
        this.setLayout(new BoxLayout(this, BoxLayout.X_AXIS));

        this.add(Box.createHorizontalStrut(H_SPACE));
        this.add(new JLabel(label));
        this.add(Box.createHorizontalStrut(H_SPACE));

        for (Component thisItem : components)
        {
            this.add(thisItem);
            this.add(Box.createHorizontalStrut(H_SPACE));
        }
    } /* LabeledHorizComponents */

}
