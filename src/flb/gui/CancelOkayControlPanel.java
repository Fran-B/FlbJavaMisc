/**
 *
 * Copyright (C) 2026 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20260618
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
import java.awt.Window;

import java.util.function.BooleanSupplier;
import java.util.Objects;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;

import flb.gui.UiGlobals;

/**
 * GUI component containing Cancel and Okay buttons.
 *
 * This is a simple control component that contains a Cancel and Okay button
 * to help unify the design of multiple dialogs within an application.  Using
 * this control, all user interfaces containing a cancel button use identical
 * ordering of the two primary control buttons.  Support options:
 *
 * <ul>
 *   <li>
 *     This supports either variable or fixed separation between the two
 *     buttons because large dialogs tend to look better with the variable
 *     separation whereas small ones look better with fixed separation.
 *   </li>
 *   <li>
 *     This provides a means of changing the text on the "Okay" button so
 *     that is can be used in situations where something else, like "Save",
 *     makes more sense.
 *   </li>
 *   <li>
 *     This provides the optional ability to validate inputs in order to
 *     prevent "Okay" from completing when there is something wrong with the
 *     input data.
 *   </li>
 * </ul>
 *
 * <h2>Regarding Validation</h2>
 * <div style="margin-left: +2em;"><p>
 *
 * Data validation is a specialized feature that uses a
 * 
 * {@link BooleanSupplier} where one might expect that a
 * 
 * {@link java.util.function.Predicate} would be used.  This is because this
 * control cannot access the "data" that requires validation.  However, the
 * caller can easily create the needed {@link BooleanSupplier} from an
 * appropriate {@link java.util.function.Predicate}.
 *
 * </p><p>
 *
 * It is essentially required that the "validation supply" function provide
 * user feedback regarding what is wrong.  Otherwise the user would become
 * frustrated with the "okay" action silently doing nothing.  When the
 * "cancel" button is used, the valitaion function will not be called and
 * the dialog will be closed as one would expect.
 *
 * </p><p>
 *
 * Setting the valudation function to null will cause this control to use a
 * supplier that always returns true in order to ensure that "Okay" always
 * functions properly.
 *
 * </p></div>
 * <h2>Regarding the Control Owner</h2>
 * <div style="margin-left: +2em;"><p>
 *
 * The "owner" of this panel is the {@link Window} that will be closed (made
 * no longer visible) when one of the buttons is activated.  This control is
 * most often added to the bottom of a custom dialog that requires an
 * "owner" for the UI to function properly.  This may be confusing, but the
 * owner supplied to this control <u>must</u> be the dialog where it is
 * placed, not that dialog's owner.
 *
 * </p></div>
 ***************************************************************************
 */
public class CancelOkayControlPanel extends Box implements UiGlobals
{
    /** Default text used on the "Okay" button. */
    public static final String DEFAULT_OKAY_TEXT = "Okay";

    private static final BooleanSupplier IS_ALWAYS_VALID = ()->true;

    private final JButton mOkayBtn = new JButton(DEFAULT_OKAY_TEXT);
    private final Window mOwner;
    private final BooleanSupplier mIsValid;

    private boolean mIsCancelled = true;

    /**
     * Minimal constructor for class CancelOkayControlPanel creates
     * controls with a fixed separation between buttons.
     *
     * @param owner {@link Window} that the buttons control.
     *      See <a href="#regarding-the-control-owner-heading">
     *      "Regarding the Control Owner"</a> for details.
     *
     ***********************************************************************
     */
    public CancelOkayControlPanel(Window owner)
    {
        this(owner, 0);
    } /* CancelOkayControlPanel */

    /**
     * Constructor for class CancelOkayControlPanel creates controls with a
     * fixed separation between buttons and data validation.
     *
     * @param owner {@link Window} that the buttons control.
     *      See <a href="#regarding-the-control-owner-heading">
     *      "Regarding the Control Owner"</a> for details.
     *
     * @param isValidFunc Function to use for validating that "Okay" is
     *      allowed; null indicates always allowed.
     *      See <a href="#regarding-validation-heading">
     *      "Regarding Validation"</a> for details.
     *
     ***********************************************************************
     */
    public CancelOkayControlPanel(Window owner, BooleanSupplier isValidFunc)
    {
        this(owner, 0, isValidFunc);
    } /* CancelOkayControlPanel */

    /**
     * Constructor for class CancelOkayControlPanel creates controls with a
     * given separation (fixed or variable) between buttons.
     *
     * @param owner {@link Window} that the buttons control.
     *      See <a href="#regarding-the-control-owner-heading">
     *      "Regarding the Control Owner"</a> for details.
     *
     * @param separation Integer separation integer.  Negative causes
     *      separation to vary depending on available space.  Zero uses a
     *      fixed minimum.  Other positive value is used directly.
     *
     ***********************************************************************
     */
    public CancelOkayControlPanel(Window owner, int separation)
    {
        this(owner, separation, null);
    } /* CancelOkayControlPanel */

    /**
     * Constructor for class CancelOkayControlPanel creates controls with a
     * given separation (fixed or variable) between buttons and supplied
     * data validation function.
     *
     * @param owner {@link Window} that the buttons control.
     *      See <a href="#regarding-the-control-owner-heading">
     *      "Regarding the Control Owner"</a> for details.
     *
     * @param separation Integer separation integer.  Negative causes
     *      separation to vary depending on available space.  Zero uses a
     *      fixed minimum.  Other positive value is used directly.
     *
     * @param isValidFunc Function to use for validating that "Okay" is
     *      allowed; null indicates always allowed.
     *      See <a href="#regarding-validation-heading">
     *      "Regarding Validation"</a> for details.
     *
     ***********************************************************************
     */
    public CancelOkayControlPanel(
        Window owner, int separation, BooleanSupplier isValidFunc)
    {
        super(BoxLayout.X_AXIS);

        mOwner = Objects.requireNonNull(owner, "'owner' must not be null");
        mIsValid = (null == isValidFunc) ? IS_ALWAYS_VALID : isValidFunc;

        JButton cancelBtn = new JButton("Cancel");

        this.add(Box.createHorizontalGlue());
        this.add(cancelBtn);

        if (0 > separation)
        {
            this.add(Box.createHorizontalGlue());
        }
        else if (0 == separation)
        {
            this.add(Box.createHorizontalStrut(H_SPACE));
        }
        else
        {
            this.add(Box.createHorizontalStrut(separation));
        }
        this.add(mOkayBtn);
        this.add(Box.createHorizontalGlue());

        cancelBtn.addActionListener(new ButtonAction(true));
        mOkayBtn.addActionListener(new ButtonAction(false));

    } /* CancelOkayControlPanel */

    /**
     * Method provided to set the text on the "Okay" button.
     *
     * @param text String containing the text to show on the okay button.
     *
     * @throws RuntimeException When {@code text} is null, blank or all
     *      whitespace.
     *
     ***********************************************************************
     */
    public void setOkayBtnText(String text)
        throws RuntimeException
    {
        if (null == text)
        {
            throw new RuntimeException("Okay button text must not be null.");
        }
        else if (text.trim().isEmpty())
        {
            throw new RuntimeException("Okay button text must not be blank.");
        }
        else
        {
            mOkayBtn.setText(text);
        }
    } /* setOkayBtnText */

    /**
     * Method called to close the owner when a button is used.
     *
     * @param isCancelled Set true when action is Cancel, false when Okay.
     *
     ***********************************************************************
     */
    private void doCloseAction(boolean isCancelled)
    {
        if (isCancelled || mIsValid.getAsBoolean())
        {
            mIsCancelled = isCancelled;
            mOwner.setVisible(false);
        }
    } /* doCloseAction */

    /**
     * Initializes state as ready for accepting button actions.
     *
     * This should be called within the owner's setVisible method to
     * initialize the state of this object to ensure that 
     * 
     * {@link #isCancelled} returns the correct value.
     *
     * This actually sets the state to "cancelled" so that "okay" can
     * override is and any alternate "close window" controls also indicate
     * "cancelled".  Thus the "okay" button becomes the only mechanism for
     * indicating an "okay" outcome.
     *
     ***********************************************************************
     */
    public void initializeState()
    {
        mIsCancelled = true;
    }

    /**
     * Determines if the last call to {@link #setVisible} was cancelled.
     *
     * @return True when the last call was cancelled, false when okay.
     *
     ***********************************************************************
     */
    public boolean isCancelled()
    {
        return mIsCancelled;
    }

    /**
     * Class used for button action listener implementations.
     *
     ***********************************************************************
     */
    private class ButtonAction implements ActionListener
    {
        private final boolean mIsCancel;

        /**
         * Constructor.
         *
         * @param isCancel Set true for Cancel button action, false for Okay.
         */
        public ButtonAction(boolean isCancel)
        {
            mIsCancel = isCancel;
        }

        /** {@inheritDoc} */
        @Override
        public void actionPerformed(ActionEvent e)
        {
            doCloseAction(mIsCancel);
        }
    } /* class ButtonAction */
}
