/**
 *
 * Copyright (C) 2026 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20260305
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
 * Interface containing standard resource definitions.
 *
 * Although the {@link javax.swing.plaf.basic.BasicArrowButton} class can
 * be used for arrow buttons, this also includes "arrow button" definitions
 * that look similar to other icon buttons.
 *
 ***************************************************************************
 */
public interface ResourceDefs
{
    /**
     * Directory path to standard resource files.  Note that this contains a
     * trailing slash to simplify its use.
     */
    public static final String DIR_STD_RESOURCE_PATH = "resources/";

    /** Button definition for icon of an Arrow pointing Down. */
    public static final IconButtonDef DownArrowButtonDef =
        new IconButtonDef(DIR_STD_RESOURCE_PATH + "arrowDown.png", "Down");
    /** Button definition for icon of an Arrow pointing Left. */
    public static final IconButtonDef LeftArrowButtonDef =
        new IconButtonDef(DIR_STD_RESOURCE_PATH + "arrowLeft.png", "Left");
    /** Button definition for icon of an Arrow pointing Right. */
    public static final IconButtonDef RightArrowButtonDef =
        new IconButtonDef(DIR_STD_RESOURCE_PATH + "arrowRight.png", "Right");
    /** Button definition for icon of an Arrow pointing Up. */
    public static final IconButtonDef UpArrowButtonDef =
        new IconButtonDef(DIR_STD_RESOURCE_PATH + "arrowUp.png", "Up");

    /**
     * Button definition for an eye icon button normally used as a
     * "show" button control for a password field.
     */
    public static final IconButtonDef ShowButtonDef =
        new IconButtonDef(DIR_STD_RESOURCE_PATH + "eye.png", "Show");
    /**
     * Button definiton for a "crossed out" eye icon button normally
     * used as a "hide" button control for a password field.
     */
    public static final IconButtonDef HideButtonDef =
        new IconButtonDef(DIR_STD_RESOURCE_PATH + "eye_not.png", "Hide");

}
