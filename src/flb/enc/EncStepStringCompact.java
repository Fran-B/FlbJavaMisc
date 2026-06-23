/**
 *
 * Copyright (C) 2026 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20260219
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
package flb.enc;

import java.util.List;

import flb.ascii.AsciiMethods;
import flb.ascii.CompactAscii;

/**
 * Encryption transform step that performs a conversion between an ASCII
 * string and list of bytes by using {@link CompactAscii}.
 *
 ***************************************************************************
 */
public class EncStepStringCompact
    extends AbstractEncFirstStep implements CompactAscii
{
    /**
     * Default constructor for class EncStepStringCompact
     *
     ***********************************************************************
     */
    public EncStepStringCompact()
    {
        // nothing needed here
    } /* EncStepStringCompact */

    /** {@inheritDoc}
     */
    public List<Byte> encAsFirst(String input)
        throws UnsupportedOperationException, EncTransformException
    {
        if (!AsciiMethods.isValidAscii(input))
        {
            throw new EncTransformException(
                "String to encode is not valid ASCII");
        }
        return CompactAscii.compactString(input);

    } /* encAsFirst */

    /** {@inheritDoc}
     */
    public String decAsLast(List<Byte> input)
        throws UnsupportedOperationException, EncTransformException
    {
        return CompactAscii.expandString(input);
    } /* decAsLast */
}
