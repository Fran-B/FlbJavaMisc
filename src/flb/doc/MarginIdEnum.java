/**
 *
 * Copyright (C) 2026 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20260616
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
package flb.doc;

/**
 * Enumeration of potential margin values.
 * <p>
 *
 * Margin management is basically document specific.  However, some rules
 * must exist in order for them to be generically treated as document
 * preferences.  The expectation is that generic storage will use a list of
 * integer values, but specialized containers will return a map of integers
 * using this enumeration as the map key in order to simplify access.  How a
 * given document translate a given integer into a margin value is
 * implementation specific.
 *
 * </p><p>
 *
 * The use of negative margin values is also implementation specific.
 *
 * </p>
 *
 ***************************************************************************
 */
public enum MarginIdEnum
{
    /** Identifier for the Left margin */
    LEFT,
    /** Identifier for the Right margin */
    RIGHT,
    /** Identifier for the Top margin */
    TOP,
    /** Identifier for the Bottom margin */
    BOTTOM;
}
