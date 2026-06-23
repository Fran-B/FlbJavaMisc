/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20250522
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

import javax.print.attribute.standard.PresentationDirection;
import flb.data.StringRepresentedEnum;

/**
 * Enumeration of page-presentation direction values.
 *
 * The expectation is that this contains a full set of values that map
 * to a standard javax.print {@link PresentationDirection} attribute.
 *
 * <p>
 *
 * Since the standard attribute names can be confusing, each
 * enumeration is named according to the layout process followed.
 * They start with the two words that identify the corner of the grid
 * where the first page will be printed.  The next two words identify
 * the two directions taken when laying out the pages on the sheet.
 *
 * </p><p>
 *
 * A method to obtian a plain-text help doclet is also provided to
 * help guide the user when these names must be selected from a
 * pull-down menu.
 *
 * </p>
 ***************************************************************************
 */
public enum PresentationDirectionEnum
    implements StringRepresentedEnum, PrintAttributeProducer
{
    // (attributeValue, isTopToBottom, isLeftToRight, isHorizFirst)

    /** Selector for the "default" presentation orientation. */
    DEFAULT(null, true, true, true),
    /**
     * Pages are laid out in columns starting at the top right, proceeding
     * towards the bottom &amp; left.
     */
    TOP_RIGHT_DOWN_LEFT(PresentationDirection.TOBOTTOM_TOLEFT,
                        true, false, false),
    /**
     * Pages are laid out in columns starting at the top left, proceeding
     * towards the bottom &amp; right.
     */
    TOP_LEFT_DOWN_RIGHT(PresentationDirection.TOBOTTOM_TORIGHT,
                        true, true, false),
    /**
     * Pages are laid out in rows starting at the top right, proceeding
     * towards the left &amp; bottom.
     */
    TOP_RIGHT_LEFT_DOWN(PresentationDirection.TOLEFT_TOBOTTOM,
                        true, false, true),
    /**
     * Pages are laid out in rows starting at the bottom right, proceeding
     * towards the left &amp; top.
     */
    BOTTOM_RIGHT_LEFT_UP(PresentationDirection.TOLEFT_TOTOP,
                        false, false, true),
    /**
     * Pages are laid out in rows starting at the top left, proceeding
     * towards the right &amp; bottom.
     */
    TOP_LEFT_RIGHT_DOWN(PresentationDirection.TORIGHT_TOBOTTOM,
                        true, true, true),
    /**
     * Pages are laid out in rows starting at the bottom left, proceeding
     * towards the right &amp; top.
     */
    BOTTOM_LEFT_RIGHT_UP(PresentationDirection.TORIGHT_TOTOP,
                        false, true, true),
    /**
     * Pages are laid out in columns starting at the bottom right,
     * proceeding towards the top &amp; left.
     */
    BOTTOM_RIGHT_UP_LEFT(PresentationDirection.TOTOP_TOLEFT,
                        false, false, false),
    /**
     *  Pages are laid out in columns starting at the bottom
     * left, proceeding towards the top &amp; right.
     */
    BOTTOM_LEFT_UP_RIGHT(PresentationDirection.TOTOP_TORIGHT,
                        false, true, false)
    ;

    /**
     * String array containing a paragraph of help-text for the user.
     */
    public static String USER_HELP =
        "Each 'direction' name describes the page layout process."
        + " They start with the two words that identify the corner of the"
        + " grid where the first page will be printed.  The next two words"
        + " identify the two directions taken when laying out the pages on"
        + " the sheet of paper."
    ;

    private final PresentationDirection mAttributeValue;
    private final boolean mIsTopToBottom;
    private final boolean mIsLeftToRight;
    private final boolean mIsHorizFirst;
    private final String mRepStr;

    /**
     * Constructor for class PresentationDirectionEnum
     *
     *
     ***********************************************************************
     */
    PresentationDirectionEnum(
        PresentationDirection attributeValue,
        boolean isTopToBottom,
        boolean isLeftToRight,
        boolean isHorizFirst
        )
    {
        mAttributeValue = attributeValue;
        mIsTopToBottom = isTopToBottom;
        mIsLeftToRight = isLeftToRight;
        mIsHorizFirst  = isHorizFirst;
        mRepStr = createRepStr(this);

    } /* PresentationDirectionEnum */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public PresentationDirection getPrintAttribute()
    {
        return mAttributeValue;
    } /* getPrintAttribute */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public String getRepresentationString()
    {
        return mRepStr;
    } /* getRepresentationString */

    /**
     * Determines if this enumeration is currently associated with a
     * {@link PresentationDirection}.
     *
     * @return True if this has an associated {@link PresentationDirection}
     *      value.
     *
     ***********************************************************************
     */
    public boolean hasAttributeValue()
    {
        return (null != mAttributeValue);
    }

    /**
     * Determines if this presentation begins at the top.
     *
     * @return True if this presentation begins at the top,
     *      false otherwise.
     *
     ***********************************************************************
     */
    public boolean isTopToBottom()
    {
        return mIsTopToBottom;
    } /* isTopToBottom */

    /**
     * Determines if this presentation begins at the left.
     *
     * @return True if this presentation begins at the left,
     *      false otherwise.
     *
     ***********************************************************************
     */
    public boolean isLeftToRight()
    {
        return mIsLeftToRight;
    } /* isLeftToRight */

    /**
     * Determines if this presentation progresses horizontally before vertical
     *
     * @return True if this presentation progresses horizontally
     *      before vertical, false otherwise.
     *
     ***********************************************************************
     */
    public boolean isHorizFirst()
    {
        return mIsHorizFirst;
    } /* isHorizFirst */

    /**
     * Obtains a full-description string for this instance.
     *
     * @return String fully describing this presentation direction.
     *
     ***********************************************************************
     */
    public String getDescription()
    {
        StringBuilder buff = new StringBuilder();

        buff.append(this.name());
        buff.append(": isTopToBottom=");
        buff.append(Boolean.toString(this.mIsTopToBottom));
        buff.append(", isLeftToRight=");
        buff.append(Boolean.toString(this.mIsLeftToRight));
        buff.append(", is=HorizFirst");
        buff.append(Boolean.toString(this.mIsHorizFirst));

        return buff.toString();
    } /* getDescription */

    /**
     * Obtains an "encoded representation" string for a given instance.
     *
     * @return String containing an "encoded representation" string for
     *      the given instance.
     *
     ***********************************************************************
     */
    private static String createRepStr(PresentationDirectionEnum theEnum)
    {
        StringBuilder buff = new StringBuilder(4);
        buff.append((null == theEnum.mAttributeValue) ? 'n' : 'a');
        buff.append(theEnum.mIsTopToBottom ? 'T' : 'F');
        buff.append(theEnum.mIsLeftToRight ? 'T' : 'F');
        buff.append(theEnum.mIsHorizFirst  ? 'T' : 'F');

        return buff.toString();
        
    } /* createRepStr */
}
