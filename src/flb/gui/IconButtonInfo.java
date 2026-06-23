/**
 *
 * Copyright (C) 2026 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20260304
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

import javax.swing.ImageIcon;
import javax.swing.JButton;

import flb.resources.IconButtonDef;
import flb.resources.ResourceImageIconGetter;

/**
 * Container for an {@link ImageIcon} and "alternate text" for a button.
 *
 * This class combines an {@link ImageIcon} for a button, with alternate
 * text to be used when the {@link ImageIcon} is null.
 *
 ***************************************************************************
 */
public class IconButtonInfo
{
    private final ImageIcon mIcon;
    private final String mAltText;

    /**
     * Constructor for class IconButtonInfo
     *
     * @param icon {@link ImageIcon} containing the icon for the button.
     *      This may be null.
     *
     * @param altText {@link String} containing the text to use when the
     *      given {@code filePath} file cannot be found.
     *
     ***********************************************************************
     */
    public IconButtonInfo(ImageIcon icon, String altText)
    {
        mIcon = icon;
        mAltText = altText;
    } /* IconButtonInfo */

    /**
     * Gets the {@link ImageIcon} held by this instance.
     *
     * Note that this will be null when the image could not be found.
     *
     * @return The {@link ImageIcon} held by this instance.
     *
     ***********************************************************************
     */
    public ImageIcon getIcon()
    {
        return mIcon;
    } /* getIcon */

    /**
     * Sets the content of this instance as the icon and text that appears
     * on the given button.
     *
     * @param button {@link JButton} whose icon or text is to be set.
     *
     ***********************************************************************
     */
    public void setBoth(JButton button)
    {
        button.setIcon(mIcon);
        button.setText(mAltText);
    } /* setBoth */

    /**
     * Sets the content of this instance as the default icon, or text, that
     * appears on the given button.
     *
     * @param button {@link JButton} whose icon or text is to be set.
     *
     ***********************************************************************
     */
    public void setDefault(JButton button)
    {
        if (null != mIcon)
        {
            button.setIcon(mIcon);
            button.setText(null);
        }
        else
        {
            button.setIcon(null);
            button.setText(mAltText);
        }
        /*
        // Different button icon that can be set:
        Default,
            Pressed,
            Selected,
            Rollover,
            RolloverSelected,
            Disabled,
            DisabledSelected,
            
            
            See also BasicArrowButton
        //*/
    }

    /**
     * Factory method for creating an {@link IconButtonInfo} instance from
     * an {@link IconButtonDef} using a given
     *
     * {@link ResourceImageIconGetter}.
     *
     * @param def {@link IconButtonDef} instance containing the image path
     *      and alternate-text to use for the buttin info.
     *
     * @param imageGetter {@link ResourceImageIconGetter} to use for getting
     *      the needed {@link ImageIcon}.
     *
     * @return {@link IconButtonInfo} instance created from the given
     *      {@code def} using the given {@code imageGetter}.
     *
     ***********************************************************************
     */
    public static IconButtonInfo createInfo(
        IconButtonDef def, ResourceImageIconGetter imageGetter)
    {
        ImageIcon icon = imageGetter.getImageIconForButton(def.getFilePath());
        return new IconButtonInfo(icon, def.getAltText());
    }
}
