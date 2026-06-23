/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20251124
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
package flb.resources;

import java.awt.Image;
import java.net.URL;
import javax.swing.ImageIcon;

/**
 * Class for getting resource icon-image instances.
 *
 * This class simplifies getting {@link ImageIcon} instances stored as
 * resource image files within a jar file.  It turns out that since there is
 * no simple implementation for creating an image from a file, an
 * 
 * {@link ImageIcon} can be created and the image can then gotten from the
 * icon.
 *
 * <p>
 *
 * Note that icons are normally square, but they will take the exact shape
 * and size of the image that they are created from.
 *
 * </p>
 * @see ResourceLocator
 *
 ***************************************************************************
 */
public class ResourceImageIconGetter
{
    /** Standardize size for a small icon's image */
    public static final int SMALL_ICON_SIZE = 16;
    /** Standardize size for a medum icon's image */
    public static final int MEDIUM_ICON_SIZE = 24;
    /** Standardize size for a large icon's image */
    public static final int LARGE_ICON_SIZE = 32;

    private final ResourceLocator mLocator;

    /**
     * Default constructor for class ResourceImageIconGetter useful for
     * locating resources accessible to the same {@link ClassLoader} as the
     * one needed for this class.
     *
     ***********************************************************************
     */
    public ResourceImageIconGetter()
    {
        this(new ResourceLocator(ResourceImageIconGetter.class));
    } /* ResourceImageIconGetter */

    /**
     * Constructs a ResourceImageIconGetter to obtain image files using a
     * given {@link ResourceLocator}.
     *
     * @param resourceLocator {@link ResourceLocator} that knows where to
     *      find any needed image files.
     *
     ***********************************************************************
     */
    public ResourceImageIconGetter(ResourceLocator resourceLocator)
    {
        mLocator = resourceLocator;
    } /* ResourceImageIconGetter */

    /**
     * Gets the {@link ResourceLocator} being used by this instance for
     * accessing image resource files.
     *
     * @return The {@link ResourceLocator} being used by this instance for
     *      accessing image resource files.
     *
     ***********************************************************************
     */
    public ResourceLocator getResourceLocator()
    {
        return mLocator;
    } /* getResourceLocator */

    /**
     * Gets a {@link ImageIcon} using a given resource path.
     *
     * The returned image will use the exact scale of the image file.
     *
     * @param imagePath String containing the resource path (file path) for
     *      the needed image.
     *
     * @return {@link ImageIcon} constructed from the identified image file,
     *      null when not found.
     *
     ***********************************************************************
     */
    public ImageIcon getImageIcon(String imagePath)
    {
        return getImageIcon(mLocator.getUrl(imagePath));
    } /* getImageIcon */

    /**
     * Gets an {@link ImageIcon} using a given resource path and scales it
     * appropriately for use as a button.
     *
     * The meaning of "appropriately" with regard to "use as a button" is to
     * rescale the image to "medium" height while maintaining the original
     * aspect-ratio.
     *
     * @param imagePath String containing the resource path (file path) for
     *      the needed image.
     *
     * @return {@link ImageIcon} constructed from the identified image file,
     *      null when not found.
     *
     ***********************************************************************
     */
    public ImageIcon getImageIconForButton(String imagePath)
    {
        ImageIcon result = null;
        ImageIcon unscaled = getImageIcon(imagePath);

        if (null != unscaled)
        {
            result = rescaleForButton(unscaled);
        }
        return result;
    } /* getImageIconForButton */

    /**
     * Gets an {@link ImageIcon} using a given resource path and scales it
     * as requested using the {@link Image#SCALE_SMOOTH} algorithm.  Either
     * width or height may be set negative in order to maintain the current
     * aspect ratio of the image.
     *
     * @param imagePath String containing the resource path (file path) for
     *      the needed image.
     *
     * @param width Desired scaled "width" of the resulting image.
     *
     * @param height Desired scaled "height" of the resulting image.
     *
     * @return {@link ImageIcon} instance scaled as requested using the
     *      {@link Image#SCALE_SMOOTH} algorithm.
     *
     ***********************************************************************
     */
    public ImageIcon getScaledImageIcon(
        String imagePath, int width, int height)
    {
        ImageIcon result = null;
        ImageIcon unscaled = getImageIcon(imagePath);

        if (null != unscaled)
        {
            result = getScaledImageIcon(unscaled, width, height);
        }
        return result;
    } /* getScaledImageIcon */

    /**
     * Gets a {@link ImageIcon} using a given URL for the image file.
     *
     * The returned image will use the exact scale of the image file.
     * <p>
     *
     * This is a simple wrapper for the {@link ImageIcon} constructor that
     * will not call said constructor when the given {@link URL} is null.
     *
     * </p>
     * @param url {@link URL} for the image file to use; this may be null.
     *
     * @return {@link ImageIcon} constructed from the identified image file,
     *      null when not found or the given {@link URL} is null.
     *
     ***********************************************************************
     */
    public static ImageIcon getImageIcon(URL url)
    {
        ImageIcon result = null;
        if (null != url)
        {
            result = new ImageIcon(url);
        }
        return result;

    } /* getImageIcon */

    /**
     * Rescales the given {@link ImageIcon} to an acceptable size for use as
     * a button.
     *
     * @param icon {@link ImageIcon} to rescale.
     *
     * @return {@link ImageIcon} instance scaled to "medium" height while
     *      maintaining its original aspect-ratio.
     *
     * @throws NullPointerException when icon is null.
     *
     ***********************************************************************
     */
    public static ImageIcon rescaleForButton(ImageIcon icon)
        throws NullPointerException
    {
        return getScaledImageIcon(icon, -1, MEDIUM_ICON_SIZE);
    } /* rescaleForButton */

    /**
     * Rescales a given {@link ImageIcon} using the {@link #getScaledImage}
     * method.  Either width or height may be set negative in order to
     * maintain the current aspect ratio of the image.
     *
     * @param icon {@link ImageIcon} to rescale.
     *
     * @param width The width to which to scale the image.
     *
     * @param height The height to which to scale the image.
     *
     * @return {@link ImageIcon} instance scaled as requested using the
     *      {@link Image#SCALE_SMOOTH} algorithm.
     *
     * @throws NullPointerException when icon is null.
     *
     ***********************************************************************
     */
    public static ImageIcon getScaledImageIcon(
        ImageIcon icon, int width, int height)
        throws NullPointerException
    {
        return new ImageIcon(getScaledImage(icon.getImage(), width, height));
    } /* getScaledIcon */

    /**
     * Rescales a given {@link Image} as requested.
     * <p>
     *
     * This is a convenience method that simply passes the given arguments
     * to {@link Image#getScaledInstance} along with
     *
     * {@link Image#SCALE_SMOOTH} as the scaling algorithm.  As such either
     * width or height may be set negative in order to maintain the current
     * aspect ratio of the image.
     *
     * </p>
     * @param image {@link Image} to rescale.
     *
     * @param width The width to which to scale the image.
     *
     * @param height The height to which to scale the image.
     *
     * @return {@link ImageIcon} instance scaled as requested using the
     *      {@link Image#SCALE_SMOOTH} algorithm.
     *
     * @throws NullPointerException when image is null.
     *
     ***********************************************************************
     */
    public static Image getScaledImage(Image image, int width, int height)
        throws NullPointerException
    {
        return image.getScaledInstance(width, height, Image.SCALE_SMOOTH);
    } /* getScaledImage */
}
