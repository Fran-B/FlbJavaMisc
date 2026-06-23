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
package flb.gui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Window;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import javax.swing.JDialog;
import javax.swing.SwingWorker;

/**
 * Dialog that shows a {@link Component} that implements the
 * {@link PropertyChangeListener} interface.
 * 
 * When added as a {@link PropertyChangeListener} to a
 * 
 * {@link javax.swing.SwingWorker}, it will automatically open when the
 * worker starts and optionally close when the worker stops as well as
 * forward all change-events to the displayed component.
 *
 * @param <T> Type of {@link Component} this {@link JDialog} should show to
 *      the user.
 *
 ***************************************************************************
 */
public class PropertyDisplayDialog
    <T extends Component & PropertyChangeListener>
    extends JDialog implements PropertyChangeListener
{
    private final T mComponent;
    private boolean mAutoClose = false;

    // Constants to later inherit from UiGlobals
    //private final int H_SPACE = 2;
    //private final int V_SPACE = 2;

    /**
     * Minimal constructor creates a modeless PropertyDisplayDialog that
     * does not set the title when constructed.
     *
     * @param owner {@link Window} that owns this display.
     * @param item {@link Component} of type T for the display.
     *
     * @throws IllegalArgumentException when item is null.
     *
     ***********************************************************************
     */
    public PropertyDisplayDialog(Window owner, T item)
        throws IllegalArgumentException
    {
        this(owner, item, null);

    } /* PropertyDisplayDialog */

    /**
     * Minimal constructor that creates a modeless PropertyDisplayDialog
     * with a given optional title that will automaticaly close when
     * listening to a {@link javax.swing.SwingWorker}.
     *
     * @param owner {@link Window} that owns this display.
     * @param item {@link Component} of type T for the display.
     * @param title String to use as the dialog title.
     *
     * @throws IllegalArgumentException when item is null.
     *
     ***********************************************************************
     */
    public PropertyDisplayDialog(Window owner, T item, String title)
        throws IllegalArgumentException
    {
        this(owner, item, title, true);

    } /* PropertyDisplayDialog */

    /**
     * Constructor that creates a modeless PropertyDisplayDialog with a given
     * optional title and automatic closure feature.
     *
     * @param owner {@link Window} that owns this display.
     * @param item {@link Component} of type T for the display.
     * @param title String to use as the dialog title.
     *
     * @param autoClose Set false to prevent automatic closure when
     *      listening to a {@link javax.swing.SwingWorker}.
     *
     * @throws IllegalArgumentException when item is null.
     *
     ***********************************************************************
     */
    public PropertyDisplayDialog(
        Window owner, T item, String title, boolean autoClose)
        throws IllegalArgumentException
    {
        this(owner, item, title, autoClose, false);

    } /* PropertyDisplayDialog */

    /**
     * Constructor that creates a PropertyDisplayDialog with given base
     * modality, optional title and automatic closure feature.
     *
     * @param owner {@link Window} that owns this display.
     * @param item {@link Component} of type T for the display.
     * @param title String to use as the dialog title.
     *
     * @param autoClose Set false to prevent automatic closure when
     *      listening to a {@link javax.swing.SwingWorker}.
     *
     * @param isModal specifies whether dialog blocks user input to other
     *      top-level windows when shown. If true, the modality type
     *      property is set to DEFAULT_MODALITY_TYPE otherwise the dialog is
     *      modeless.
     *
     * @throws IllegalArgumentException when item is null.
     *
     ***********************************************************************
     */
    public PropertyDisplayDialog(
        Window owner, T item, String title,
        boolean autoClose, boolean isModal)
        throws IllegalArgumentException
    {
        this(owner, item, title, autoClose,
            (isModal
             ? Dialog.DEFAULT_MODALITY_TYPE : Dialog.ModalityType.MODELESS));

    } /* PropertyDisplayDialog */

    /**
     * Constructor that creates a PropertyDisplayDialog with a given
     * optional title, and specified automatic-closure along with a chosen
     * modality type.
     *
     * @param owner {@link Window} that owns this display.
     * @param item {@link Component} of type T for the display.
     * @param title String to use as the dialog title.
     *
     * @param autoClose Set false to prevent automatic closure when
     *      listening to a {@link javax.swing.SwingWorker}.
     *
     * @param modalityType specifies whether dialog blocks input to other
     *      windows when shown. A null value and unsupported modality types
     *      are equivalent to MODELESS.
     *
     * @throws IllegalArgumentException when item is null.
     *
     ***********************************************************************
     */
    public PropertyDisplayDialog(
        Window owner, T item, String title, boolean autoClose,
        Dialog.ModalityType modalityType)
        throws IllegalArgumentException
    {
        super(owner, modalityType);
        mAutoClose = autoClose;
        mComponent = item;

        if (null == item)
        {
            throw new IllegalArgumentException(
                "ProgressDisplay requires non-null Component.");
        }
        setLayout(new BorderLayout());
        add(item, BorderLayout.CENTER);

        if (null != title)
        {
            setTitle(title);
        }
        this.pack();

    } /* PropertyDisplayDialog */

    /**
     * Gets the {@link Component} of type T displayed on this dialog.
     *
     * @return {@link Component} of type T displayed on this dialog.
     *
     ***********************************************************************
     */
    public T getComponent()
    {
        return mComponent;
    } /* getComponent */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public void propertyChange(PropertyChangeEvent evt)
    {
        String propName = evt.getPropertyName();

        if ("state".equals(propName))
        {
            try
            {
                SwingWorker.StateValue newState =
                    (SwingWorker.StateValue)evt.getNewValue();
                switch(newState)
                {
                case DONE:
                    if (mAutoClose)
                    {
                        this.setVisible(false);
                    }
                    break;
                case STARTED:
                    this.setVisible(true);
                    break;
                default:
                    System.out.println(
                        "ProgDlg: Unexpected new State value: "
                        + newState.toString());
                    break;
                }
            }
            catch (Exception ex)
            {
                System.out.println(
                    "ProgDlg: State change exception: " + ex.getMessage());
            }
        }
        mComponent.propertyChange(evt);
    }
}


