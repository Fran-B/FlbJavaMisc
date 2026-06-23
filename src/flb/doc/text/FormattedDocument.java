/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20250603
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
package flb.doc.text;

import java.util.ArrayList;
import java.util.Collection;

/**
 * Implements the concept of a plain-text formatted document.
 *
 *
 ***************************************************************************
 */
public class FormattedDocument extends ArrayList<FormattedDocPage>
{
    /**
     * Creates an empty document.
     *
     ***********************************************************************
     */
    public FormattedDocument()
    {
        super();
    } /* FormattedDocument */

    /**
     * Creates a document containing the pages from the specified collection
     * in the order returned by its iterator.
     *
     * @param pages Collection whose elements represent the formatted pages
     *      for this document.
     *
     * @throws NullPointerException if the specified collection is null.
     *
     ***********************************************************************
     */
    public FormattedDocument(Collection<? extends FormattedDocPage> pages)
        throws NullPointerException
    {
        super(pages);
    } /* FormattedDocument */
}
