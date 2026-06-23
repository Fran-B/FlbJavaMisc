/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20250323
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
package flb.print;

import javax.print.attribute.DocAttributeSet;
import javax.print.Doc;
import javax.print.DocFlavor;

/**
 * Interface for a document to be printed using an instance of the
 * {@link PrinterDialog}.
 * <p>
 *
 * When a user wishes to print a document, the "print" action is expected to
 * present them with a "Printer Dialog" that allows them to select a printer
 * and characteristics for the printout to be created.  The dialog needs to
 * know the {@link DocFlavor} of the document in order to find the printers
 * that are available for printing that type of document.  That sets the
 * first requirement of a PrintDocument: it must be able to supply its
 * "flavor" to the dialog.  
 *
 * This is handled by implementing the {@link #getFlavor} method.
 *
 * </p><p>
 *
 * There is also the possibility that the document to be printed contains
 * properties such as the expected paper size and orientation.  Therefore,
 * there must be a means of providing that to the dialog as well.  
 *
 * <!--
 * This is handled by implementing the 
 * 
 * {@link #getPrintCharacteristics} method.
 * @todo Add requirement for {@code getPrintCharacteristics()} method.
 * -->
 * This is intended to be handled by implementing a getPrintCharacteristics()
 * method that is not yet required.
 *
 * </p><p>
 *
 * The last step is also reasonably obvious: it must be able to supply a
 * {@link Doc} instance of matching "flavor" to the "print job".  This is
 * handled by the {@link #getPrintDoc} method. That method must be supplied
 * with parameters so that the "Doc" can take any formatting attributes,
 * such as paper size, into account that it finds necessary.  The source of
 * paper size and orientation may come from two potential sources:
 *
 * </p>
 * <ul>
 *   <li>Document preferences</li>
 *   <li>Printer dialog selections</li>
 * </ul>
 * <p>
 *
 * The document preferences must take precidence over the printer dialog
 * selections in order to allow a document to be format a number of "letter"
 * pages that the user wants to have printed as multiple pages per piece of
 * paper.  Thus the "print" paper and orientation can differ from that of
 * the "document".
 *
 * </p><p>
 *
 * Between all that, there is the normal user expectation for a "document
 * preview".  The means of accomplishing this are less than obvious, so this
 * implementation requires that the document perform that task.  That is the
 * purpose of the {@link #showPreview} method.  As with the
 * 
 * {@link #getPrintDoc} method, {@link #showPreview} must be provided with
 * the same arguments so that it can determine how to present said preview
 * in a manner that potentially shows multiple document pages printed per
 * piece of paper output.
 *
 * </p><p>
 *
 * It may be interesting to note that Java has two types of "Printer Dialog"
 * implementations that rely on using GUI objects rather than a "document"
 * implementation such as this.  Therefore, this interface does not get used
 * when those dialogs are presented to the user.
 *
 * </p>
 ***************************************************************************
 */
public interface PrintDocument
{

    /**
     * Gets the javax.print DocFlavor for the print format of the "Doc"
     * that this instance supports.
     *
     * @return The javax.print DocFlavor for the print format of the "Doc"
     *      that this instance supports.
     *
     ***********************************************************************
     */
    public DocFlavor getFlavor();

    /* * LATER?
     * Gets the set of {@link javax.print.attribute.DocAttribute}
     * characteristics, associated with this document, that also match
     * {@link javax.print.attribute.PrintRequestAttribute} characteristics.
     *
     * @return The javax.print DocFlavor for the print format of the "Doc"
     *      that this instance supports.
     *
     ***********************************************************************
     * /
    public DocAttributeSet getPrintCharacteristics();
    // LATER? */

    /**
     * Gets the formatted document information to print.
     *
     * @param printDialog {@link PrinterDialog} controlling the printer
     *      control selections for the document format.
     *
     * @return {@link Doc} to print.
     *
     ***********************************************************************
     */
    public Doc getPrintDoc(PrinterDialog printDialog);

    /**
     * Shows a modal "preview dialog" of the information to be printed.
     *
     * @param printDialog {@link PrinterDialog} controlling the printer
     *      control selections for the document format.
     *
     ***********************************************************************
     */
    public void showPreview(PrinterDialog printDialog);

    /**
     * Causes the "preview dialog" to "refresh" the information being
     * previewed.
     *
     ***********************************************************************
     */
    public void refreshPreview();
}
