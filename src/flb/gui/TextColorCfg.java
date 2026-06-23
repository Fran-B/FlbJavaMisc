/**
 *
 * Copyright (C) 2026 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20260224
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

import java.awt.Color;
import javax.swing.JComponent;

/**
 * Container defining text forground and background colors.
 *
 * Controlling color based on some form of information is simplified by
 * using an instance of this class to contain and set the colors.  However,
 * one must keep in mind that the ability to control these colors depends
 * on the individual {@link JComponent} type and its "look and feel", etc.
 *
 ***************************************************************************
 */
public class TextColorCfg
{
    private Color mBackgroundColor;
    private Color mForegroundColor;

    /**
     * Constructor for class TextColorCfg
     *
     * @param foregroundColor {@link Color} to use for the foreground.
     *
     ***********************************************************************
     */
    public TextColorCfg(Color foregroundColor)
    {
        this(foregroundColor, null);
    } /* TextColorCfg */

    /**
     * Constructor for class TextColorCfg
     *
     * @param foregroundColor {@link Color} to use for the foreground.
     * @param backgroundColor {@link Color} to use for the background.
     *
     ***********************************************************************
     */
    public TextColorCfg(Color foregroundColor, Color backgroundColor)
    {
        mBackgroundColor = backgroundColor;
        mForegroundColor = foregroundColor;
    } /* TextColorCfg */

    /**
     * Gets the color in use for the foreground by this instance.
     *
     * @return {@link Color} in use for the foreground.
     *
     ***********************************************************************
     */
    public Color getForegroundColor()
    {
        return mForegroundColor;
    } /* getForegroundColor */

    /**
     * Gets the color in use for the background by this instance.
     *
     * @return {@link Color} in use for the background.
     *
     ***********************************************************************
     */
    public Color getBackgroundColor()
    {
        return mBackgroundColor;
    } /* getBackgroundColor */

    /**
     * Sets the colors for a given item.
     *
     * <b>Note</b> that only non-null colors will be set and the "look
     * and feel" of the {@code item} may choose to igonre the setting.
     *
     * @param item {@link JComponent} whose color(s) should be set.
     *
     ***********************************************************************
     */
    public void setColors(JComponent item)
    {
        if (null != mForegroundColor)
        {
            item.setForeground(mForegroundColor);
        }
        if (null != mBackgroundColor)
        {
            item.setBackground(mBackgroundColor);
        }
    } /* setColors */

    /**
     * Sets the color in use for the foreground by this instance.
     *
     * @param color {@link Color} to use for the foreground.
     *
     ***********************************************************************
     */
    public void getForegroundColor(Color color)
    {
        mForegroundColor = color;
    } /* getForegroundColor */

    /**
     * Sets the color in use for the background by this instance.
     *
     * @param color {@link Color} to use for the background.
     *
     ***********************************************************************
     */
    public void getBackgroundColor(Color color)
    {
        mBackgroundColor = color;
    } /* getBackgroundColor */
}
