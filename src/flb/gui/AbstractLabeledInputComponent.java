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

import java.util.Objects;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Abstract partial implementation for a {@link LabeledInput}.
 *
 * @param <T> Type of object being input by the user.
 * @param <C> Type of {@link JComponent} to use for getting input from the 
 *      user.
 *
 ***************************************************************************
 */
public abstract class AbstractLabeledInputComponent<T, C extends JComponent>
    extends JPanel implements LabeledInput<T>, UiGlobals
{
    /** Label for input component. */
    private final JLabel mLabel;
    /** User input field. */
    private final C mInput;

    /**
     * Constructor for class AbstractLabeledInputComponent
     *
     * @param label String containing the text to use s the label for
     *      the input {@code component}.
     *
     * @param component JComponent of template type parameter C to use as
     *      the component for getting input from the user.
     *
     * @throws NullPointerException when {@code component} is null.
     *
     ***********************************************************************
     */
    protected AbstractLabeledInputComponent(
        String label, C component)
        throws NullPointerException
    {
        mLabel = new JLabel(label);
        mInput =
            Objects.requireNonNull(component, "'component' must not be null");

        this.setLayout(new BoxLayout(this, BoxLayout.X_AXIS));
        this.add(Box.createHorizontalStrut(H_SPACE));
        this.add(mLabel);
        this.add(Box.createHorizontalStrut(H_SPACE));
        this.add(mInput);
        this.add(Box.createHorizontalStrut(H_SPACE));

    } /* AbstractLabeledInputComponent */

    /**
     * Gets the input component passed to the constructor for child use.
     *
     *
     * @return JComponent passed to the constructor.
     *
     ***********************************************************************
     */
    protected C getInputComponent()
    {
        return mInput;
    } /* getInputComponent */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public void relabel(String text) //throws UnsupportedOperationException
    {
        mLabel.setText(text);
    } /* relabel */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public void setValueToolTip(String text)
    {
        mInput.setToolTipText(text);
    } /* setValueToolTip */
}
