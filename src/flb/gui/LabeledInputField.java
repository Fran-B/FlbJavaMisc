/**
 * Copyright (C) 2024 Francis L. Belliveau
 *
 * @author Francis L. Belliveau
 * @since 20240323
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
import java.util.function.Function;
import java.util.List;
import java.util.LinkedList;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * Panel containing a label and input text field to use as user input.
 *
 * This panel supports obtaining the value in a number of different forms
 * throwing an exception when the text field content does not meet the
 * syntax requirements of the requested value type.
 *
 * <p>
 *
 * List syntax requires a space-separated list of values.  Multiple spaces
 * are collapsed to prevent empty values.
 *
 * </p><p>
 *
 * This also provides static factory methods for returning a
 * LabeledInputField that implements the {@link LabeledInput} interface.
 *
 * </p>
 ***************************************************************************
 */
public class LabeledInputField extends JPanel
{
    /** Tool-tip to use for "list" input. */
    public static final String LIST_SYNTAX_TIP =
        "Space-separated list of values";

    /** Label for input field. */
    private final JLabel mLabel;
    /** User input field. */
    private final JTextField mTextField;

    /**
     * Constructor for class LabeledInputField
     *
     * @param label String containing the label text.
     * @param valStr String containing the initial value text.
     *
     ***********************************************************************
     */
    public LabeledInputField(final String label, final String valStr)
    {
        final int MIN_SPACE = 2;

        mLabel = new JLabel(label);
        mTextField = new JTextField(valStr);

        this.setLayout(new BoxLayout(this, BoxLayout.X_AXIS));
        this.add(Box.createHorizontalStrut(MIN_SPACE));
        this.add(mLabel);
        this.add(Box.createHorizontalStrut(MIN_SPACE));
        this.add(mTextField);
        this.add(Box.createHorizontalStrut(MIN_SPACE));

    } /* LabeledInputField */

    /**
     * Gets the "maximum" size of this input text field.
     *
     * @return The "maximum" size of this input text field.
     *
     ***********************************************************************
     */
    public Dimension getFieldMaximumSize()
    {
        return mTextField.getMaximumSize();
    }

    /**
     * Gets the "minimum" size of this input text field.
     *
     * @return The "minimum" size of this input text field.
     *
     ***********************************************************************
     */
    public Dimension getFieldMinimumSize()
    {
        return mTextField.getMinimumSize();
    }

    /**
     * Gets the "preferred" size of this input text field.
     *
     * @return The "preferred" size of this input text field.
     *
     ***********************************************************************
     */
    public Dimension getFieldPreferredSize()
    {
        return mTextField.getPreferredSize();
    }

    /**
     * Sets the "maximum" size of this input text field.
     *
     * @param size New "maximum" size of this input text field.
     *
     ***********************************************************************
     */
    public void setFieldMaximumSize(Dimension size)
    {
        mTextField.setMaximumSize(size);
    }

    /**
     * Sets the "minimum" size of this input text field.
     *
     * @param size New "minimum" size of this input text field.
     *
     ***********************************************************************
     */
    public void setFieldMinimumSize(Dimension size)
    {
        mTextField.setMinimumSize(size);
    }

    /**
     * Sets the "preferred" size of this input text field.
     *
     * @param size New "preferred" size of this input text field.
     *
     ***********************************************************************
     */
    public void setFieldPreferredSize(Dimension size)
    {
        mTextField.setPreferredSize(size);
    }

    /**
     * Gets the text currently contained in the text field.
     *
     * @return The text currently contained in the text field.
     *
     ***********************************************************************
     */
    public String getText()
    {
        /*
        System.out.println(
            "'" + mLabel.getText() + "'='" + mTextField.getText() + "'");
        //*/
        return mTextField.getText();
    }

    /**
     * Sets the text in the text field.
     *
     * @param str String containing new content for the label.
     *
     ***********************************************************************
     */
    public void setText(final String str)
    {
        mTextField.setText(str);
    }

    /**
     * Changes the text in the label.
     *
     * @param text String containing new content for the label.
     *
     ***********************************************************************
     */
    //@Override
    public void relabel(final String text)
    {
        mLabel.setText(text);
    }

    /* *
     * Sets the tool-tip for the label.
     *
     * @param str String containing new content for the tool-tip.
     *
     ***********************************************************************
     * /
    public void setLabelToolTip(final String str)
    {
        mLabel.setToolTipText(str);
    } // not available? */

    /**
     * Sets the tool-tip for the value field.
     *
     * @param text String containing new content for the tool-tip.
     *
     ***********************************************************************
     */
    //@Override
    public void setValueToolTip(final String text)
    {
        mTextField.setToolTipText(text);
    }

    /**
     * Gets the content as an integer.
     *
     * @return Integer converted from text in input field.
     *
     * @throws NumberFormatException When text does not conform to
     *      expectations.
     *
     ***********************************************************************
     */
    public Integer getInt() throws NumberFormatException
    {
        return Integer.decode(getText());
    }

    /**
     * Gets the content as a list of integers.
     *
     * @return List of integers converted from text in input field.
     *
     * @throws NumberFormatException When text does not conform to
     *      expectations.
     *
     ***********************************************************************
     */
    public List<Integer> getIntList() throws NumberFormatException
    {
        LinkedList<Integer> result = new LinkedList<Integer>();
        String tokens[] = getText().split("[ \t]+");

        if (tokens.length == 0)
        {
            throw new NumberFormatException(
                mLabel.getText() + " cannot be empty list.");
        }
        try
        {
            for (String thisToken : tokens)
            {
                if (!thisToken.isEmpty())
                {
                    result.add(Integer.valueOf(thisToken));
                }
            }
        }
        catch (Exception ex)
        {
            throw new NumberFormatException(
                mLabel.getText() + ": " + ex.toString());
        }
        return result;
    }

    /**
     * Gets the content as an double.
     *
     * @return Double converted from text in input field.
     *
     * @throws NumberFormatException When text does not controm to
     *      expectations.
     *
     ***********************************************************************
     */
    public Double getDbl() throws NumberFormatException
    {
        return Double.valueOf(getText());
    }

    /**
     * Gets the content as a list of doubles.
     *
     * @return List of doubles converted from text in input field.
     *
     * @throws NumberFormatException When text does not conform to
     *      expectations.
     *
     ***********************************************************************
     */
    public List<Double> getDblList() throws NumberFormatException
    {
        /* *** OLD Way
        LinkedList<Double> result = new LinkedList<Double>();
        String tokens[] = getText().split("[ \t]+");

        if (tokens.length == 0)
        {
            throw new NumberFormatException(
                mLabel.getText() + " cannot be empty list.");
        }
        try {
            for (String thisToken : tokens)
            {
                if (!thisToken.isEmpty()){
                    result.add(Double.valueOf(thisToken));
                }
            }
        }
        catch (Exception ex){
            throw new NumberFormatException(
                mLabel.getText() + ": " + ex.toString());
        }
        return result;
        *** end Old way */
        // new way
        return genList(getText(), (t) -> Double.valueOf(t));
    }

    /**
     * Gets the "tokens" from a string that represent the
     * space-separated members of a list encoded in the given string.
     *
     * Consecutive spaces are collapsed to empty tokens should not
     * exist in the result.
     *
     * @param text String to extract list tokens from.
     *
     * @return List of doubles converted from text in input field.
     *
     ***********************************************************************
     */
    protected static String[] getListTokens(String text)
    {
        return text.trim().split("[ \t]+");
    } /* getListTokens */

    /**
     * Generates a list of space-separated values from a given text string.
     *
     * @param text String to extract list tokens from.
     *
     * @param strToVal {@link Function} to convert String token into a
     *      value-type instance.
     *
     * @param <T> Type of instance returned by {@code strToVal} and
     *      contained in the returned list.
     *
     * @return List converted from text in input field.
     *
     ***********************************************************************
     */
    protected static <T> List<T> genList(
        String text, Function<String, T> strToVal)
        throws NumberFormatException
    {
        LinkedList<T> result = new LinkedList<T>();
        String tokens[] = getListTokens(text);

        if (0 < tokens.length)
        {
            for (String thisToken : tokens)
            {
                if (!thisToken.isEmpty())
                {
                    result.add(strToVal.apply(thisToken));
                }
            }
        }
        return result;
    } /* genList */
}
