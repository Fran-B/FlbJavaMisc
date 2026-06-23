/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20251017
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

import flb.gui.LabeledInputField;

/**
 * {@link LabeledInputField} for a comma-separated list of strings.
 *
 *
 ***************************************************************************
 */
public class CommaSeparatedListField extends LabeledInputField
{
    private static final String TOOL_TIP_STR =
        "Comma separated list of strings.";

    /**
     * Constructor for class CommaSeparatedListField
     *
     * @param labelStr String to Label the input field with.
     * @param initVal String to use as an initial value.
     *
     ***********************************************************************
     */
    public CommaSeparatedListField(String labelStr, String initVal)
    {
        super(labelStr, initVal);
        this.setValueToolTip(TOOL_TIP_STR);

    } /* CommaSeparatedListField */

    /**
     * Gets the list of strings contained in the input text field.
     *
     * @return {@link List} of {@link String} instances contained in this
     *      input text field.
     *
     ***********************************************************************
     */
    public List<String> getList()
    {
        return splitCsvString(this.getText());
    } /* getList */

    /**
     * Splits a string containing comma-separated values into a list
     * of strings.
     *
     * @param text String to be split.
     * @return List of strings from given text.  A null value will be
     *      returned when the given text is empty or null.
     *
     ***********************************************************************
     */
    public static List<String> splitCsvString(String text)
    {
        //System.out.println("sCsvStr(" + text + ")");
        List<String> result = null;
        if ((null != text) && (0 != text.trim().length()))
        {
            String values[] = text.trim().split("[,\n]+");
            if (0 != values.length)
            {
                result = Arrays.asList(values);
            }
            /*
            System.out.println(
                "str '" + text + "' -> listLen "
                + Integer.toString(result.size()));
            //*/
        }
        return result;
    } /* splitCsvString */

}
