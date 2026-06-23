/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20251125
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

import java.awt.Image;
import java.net.URL;
import javax.swing.ImageIcon;
import javax.swing.JButton;

import flb.resources.IconButtonDef;
import flb.resources.ResourceImageIconGetter;
import flb.resources.ResourceLocator;

/**
 * Factory for creating icon buttons.
 *
 * This factory simplifies the creation of JButton instances that use
 * images stored as resources along with application classes.
 *
 * @see ResourceImageIconGetter
 * @see ResourceLocator
 *
 ***************************************************************************
 */
public class IconButtonFactory extends ResourceImageIconGetter
{
    /**
     * Constructs a IconButtonFactory that obtains image files using a
     * default {@link ResourceLocator}.
     *
     ***********************************************************************
     */
    public IconButtonFactory()
    {
        this(new ResourceLocator());

    } /* IconButtonFactory */

    /**
     * Constructs a IconButtonFactory that obtains image files using a given
     * {@link ResourceLocator}.
     *
     * @param resourceLocator {@link ResourceLocator} that knows where to
     *      find any needed image files.
     *
     ***********************************************************************
     */
    public IconButtonFactory(ResourceLocator resourceLocator)
    {
        super(resourceLocator);

    } /* IconButtonFactory */

    /**
     * Method to create a button showing only an Icon but with text when
     * image cannot be located.
     *
     * @param buttonDef {@link IconButtonDef} defining the resource
     *      path (file path) for the needed image and "alternate text"
     *      for the button.
     *
     * @return JButton to use for given function; never null.
     *
     ***********************************************************************
     */
    public JButton createIconButton(IconButtonDef buttonDef)
    {
        return createIconButton(
            buttonDef.getFilePath(), buttonDef.getAltText());

    } /* createIconButton */

    /**
     * Method to create a button showing only an Icon but with text when
     * image cannot be located.
     *
     * @param imagePath String containing the resource path (file path) for
     *      the needed image.
     *
     * @param altText String containing text for the button if the image
     *      cannot be located.
     *
     * @return JButton to use for given function; never null.
     *
     ***********************************************************************
     */
    public JButton createIconButton(String imagePath, String altText)
    {
        return createIconButton(getImageIconForButton(imagePath), altText);

    } /* createIconButton */

    /**
     * Method to create a button showing only a scaled Icon but with
     * text when image cannot be located.
     *
     * @param imagePath String containing the resource path (file path) for
     *      the needed image.
     *
     * @param altText String containing text for the button if the image
     *      cannot be located.
     *
     * @param width The width to which to scale the image.
     *
     * @param height The height to which to scale the image.
     *
     * @return JButton to use for given function; never null.
     *
     ***********************************************************************
     */
    public JButton createScaledIconButton(
        String imagePath, String altText, int width, int height)
    {
        return createIconButton(
            getScaledImageIcon(imagePath, width, height), altText);

    } /* createScaledIconButton */

    /**
     * Method to create a button showing only an Icon when image is not null
     * or text when image is null.
     *
     * @param icon {@link ImageIcon} to use for the button; may be null.
     *
     * @param altText String containing text for the button if the image
     *      cannot be located.
     *
     * @return JButton to use for given function; never null.
     *
     ***********************************************************************
     */
    public static JButton createIconButton(ImageIcon icon, String altText)
    {
        JButton result =
            (null == icon) ? new JButton(altText) : new JButton(icon);
        return result;

    } /* createIconButton */
}
