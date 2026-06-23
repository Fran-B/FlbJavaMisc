/**
 *
 * Copyright (C) 2026 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20260404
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

import java.util.Arrays;
import java.util.List;

/**
 * Panel containing a label and input text field that partially implements
 * {@link LabeledInput} and factory methods for complete implementations.
 *
 * @param <T> Type of value returned by the {@link LabeledInput} 
 *      implementation.
 *
 ***************************************************************************
 */
public abstract class AbstractLabeledInputField<T>
    extends LabeledInputField implements LabeledInput<T>
{
    /**
     * Constructor for class AbstractLabeledInputField produces a
     *
     * {@link LabeledInputField} without initial value.
     *
     * @param label String containing the label text.
     *
     ***********************************************************************
     */
    public AbstractLabeledInputField(String label)
    {
        super(label, null);
    } /* AbstractLabeledInputField */

    /**
     * Factory method to create an {@link AbstractLabeledInputField}
     * for a Double value.
     *
     * @param label String containing the label text.
     *
     * @return {@link AbstractLabeledInputField} for a Double value.
     *
     ***********************************************************************
     */
    public static AbstractLabeledInputField<Double>
        createDoubleInputField(String label)
    {
        return new AbstractLabeledInputField<Double>(label)
        {
            @Override
            public Double getValue()
            {
                return this.getDbl();
            }
            @Override
            public void setValue(Double newValue)
            {
                String text = "";

                if (null != newValue)
                {
                    text = newValue.toString();
                }
                this.setText(text);
            }
        };
    } /* createDoubleInputField */

    /**
     * Factory method to create an {@link AbstractLabeledInputField}
     * for a value that is a {@link List} of Double instances.
     *
     * @param label String containing the label text.
     *
     * @return {@link AbstractLabeledInputField} for a value that is a
     *      {@link List} of Double instances.
     *
     ***********************************************************************
     */
    public static AbstractLabeledInputField<List<Double>>
        createDoubleListInputField(String label)
    {
        return new AbstractLabeledInputField<List<Double>>(label)
        {
            @Override
            public List<Double> getValue()
            {
                return this.getDblList();
            }
            @Override
            public void setValue(List<Double> newValue)
            {
                StringBuilder buff = new StringBuilder();

                if (null != newValue)
                {
                    for (Double thisMember : newValue)
                    {
                        if (0 != buff.length())
                        {
                            buff.append(" ");
                        }
                        buff.append(thisMember.toString());
                    }
                }
                this.setText(buff.toString());
            }
        };
    } /* createDoubleListInputField */

    /**
     * Factory method to create an {@link AbstractLabeledInputField}
     * for a Integer value.
     *
     * @param label String containing the label text.
     *
     * @return {@link AbstractLabeledInputField} for a Integer value.
     *
     ***********************************************************************
     */
    public static AbstractLabeledInputField<Integer>
        createIntegerInputField(String label)
    {
        return new AbstractLabeledInputField<Integer>(label)
        {
            @Override
            public Integer getValue()
            {
                return this.getInt();
            }
            @Override
            public void setValue(Integer newValue)
            {
                String text = "";

                if (null != newValue)
                {
                    text = newValue.toString();
                }
                this.setText(text);
            }
        };
    } /* createIntegerInputField */

    /**
     * Factory method to create an {@link AbstractLabeledInputField}
     * for a value that is a {@link List} of Integer instances.
     *
     * @param label String containing the label text.
     *
     * @return {@link AbstractLabeledInputField} for a value that is a
     *      {@link List} of Integer instances.
     *
     ***********************************************************************
     */
    public static AbstractLabeledInputField<List<Integer>>
        createIntegerListInputField(String label)
    {
        return new AbstractLabeledInputField<List<Integer>>(label)
        {
            @Override
            public List<Integer> getValue()
            {
                return this.getIntList();
            }
            @Override
            public void setValue(List<Integer> newValue)
            {
                StringBuilder buff = new StringBuilder();

                if (null != newValue)
                {
                    for (Integer thisMember : newValue)
                    {
                        if (0 != buff.length())
                        {
                            buff.append(" ");
                        }
                        buff.append(thisMember.toString());
                    }
                }
                this.setText(buff.toString());
            }
        };
    } /* createIntegerListInputField */

    /**
     * Factory method to create an {@link AbstractLabeledInputField}
     * for a String value.
     *
     * @param label String containing the label text.
     *
     * @return {@link AbstractLabeledInputField} for a String value.
     *
     ***********************************************************************
     */
    public static AbstractLabeledInputField<String>
        createStringInputField(String label)
    {
        return new AbstractLabeledInputField<String>(label)
        {
            @Override
            public String getValue()
            {
                return this.getText();
            }
            @Override
            public void setValue(String newValue)
            {
                this.setText(newValue);
            }
        };
    } /* createStringInputField */

    /**
     * Factory method to create an {@link AbstractLabeledInputField}
     * for a value that is a {@link List} of String instances.
     *
     * @param label String containing the label text.
     *
     * @return {@link AbstractLabeledInputField} for a value that is a
     *      {@link List} of String instances.
     *
     ***********************************************************************
     */
    public static AbstractLabeledInputField<List<String>>
        createStringListInputField(String label)
    {
        return new AbstractLabeledInputField<List<String>>(label)
        {
            @Override
            public List<String> getValue()
            {
                return Arrays.asList(getListTokens(this.getText()));
            }
            @Override
            public void setValue(List<String> newValue)
            {
                StringBuilder buff = new StringBuilder();

                if (null != newValue)
                {
                    for (String thisMember : newValue)
                    {
                        if (0 != buff.length())
                        {
                            buff.append(" ");
                        }
                        buff.append(thisMember.toString());
                    }
                }
                this.setText(buff.toString());
            }
        };
    } /* createStringListInputField */
}
