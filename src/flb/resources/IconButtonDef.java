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
package flb.resources;

/**
 * Definition container for a button with an icon.
 *
 * This class combines the path to an Image/Icon with alternate text for a
 * button to be used when said path fails to find the Image file.
 *
 ***************************************************************************
 */
public class IconButtonDef
{
    private final String mFilePath;
    private final String mAltText;

    /**
     * Constructor for class IconButtonDef
     *
     * @param filePath {@link String} containing the "path" to the icon's
     *      file.
     *
     * @param altText {@link String} containing the text to use when the
     *      given {@code filePath} file cannot be found.
     *
     ***********************************************************************
     */
    public IconButtonDef(String filePath, String altText)
    {
        mFilePath = filePath;
        mAltText = altText;
    } /* IconButtonDef */

    /**
     * Gets the {@link String} containing the path to the icon file.
     *
     * @return The {@link String} containing the path to the icon file.
     *
     ***********************************************************************
     */
    public String getFilePath()
    {
        return mFilePath;
    } /* getFilePath */

    /**
     * Gets the {@link String} containing the text to use when the icon file
     * cannot be found.
     *
     * @return The {@link String} containing the text to use when the icon
     *      file cannot be found.
     *
     ***********************************************************************
     */
    public String getAltText()
    {
        return mAltText;
    } /* getAltText */
}
