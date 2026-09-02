/**
 * Copyright (C) 2026 Francis L. Belliveau
 *
 * @author Francis L. Belliveau
 * @since 20260619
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
 ***************************************************************************
 */
package flb.gui;

import javax.swing.JMenuItem;


// needed for accelerator string
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import javax.swing.KeyStroke;

/**
 * Applications contain a number of common menu items that use similar
 * mnemonics and accelerators in order to facilitate application commonality.
 *
 * This enumeration represents this common set of menu items and provides
 * a mechinism for creating them.
 *
 * <p>
 *
 * The initial implementation is a simple one in that it mimics the standard
 * accelerators for the original development OS.  It is entirely conceivable
 * this could be changed to use different sets based on OS and different text
 * based on preferred language.
 *
 * </p>
 ***************************************************************************
 */
public enum CommonMenuItemEnum
{
    // Note: mnemonic must be unique per menu and accelerator unique among all
    //          MENU,                        TEXT,        Mnem, Accelerator
    /** applcation->Quit */
    Quit(       CommonMenuCategoryEnum.App,  "Quit",      'Q',  "&Q"),
    /** File->New */
    New(        CommonMenuCategoryEnum.File, "New",       'N',  "&N"),
    /** File->Open */
    Open(       CommonMenuCategoryEnum.File, "Open",      'O',  "&O"),
    /** File->Close */
    Close(      CommonMenuCategoryEnum.File, "Close",     'C',  null),
    /** File->Save */
    Save(       CommonMenuCategoryEnum.File, "Save",      'S',  "&S"),
    /** File->Save As */
    SaveAs(     CommonMenuCategoryEnum.File, "Save As...",'A',  "$&S"),
    /** File->Print */
    Print(      CommonMenuCategoryEnum.File, "Print",     'P',  "&P"),
    /** File->Page Setup */
    PageSetup(  CommonMenuCategoryEnum.File, "Page Setup",'G',  "$&P"),
    /** File->Properties */
    Properties( CommonMenuCategoryEnum.File, "Properties",'E',  "%&P"),

    /** Edit->Cut */
    Cut(        CommonMenuCategoryEnum.Edit, "Cut",       'X',  "&X"),
    /** Edit->Copy */
    Copy(       CommonMenuCategoryEnum.Edit, "Copy",      'C',  "&C"),
    /** Edit->Paste */
    Paste(      CommonMenuCategoryEnum.Edit, "Paste",     'P',  "&V"),
    /** Edit->Select All */
    SelectAll(  CommonMenuCategoryEnum.Edit, "SelectAll", 'A',  "&A"),
    /** Edit->Find */
    Find(       CommonMenuCategoryEnum.Edit, "Find",      'F',  "&F"),

    /** Help->Help */
    Help(       CommonMenuCategoryEnum.Help, "Help",      'H',  "&H"),

    /** ?->Test uses T for accelerator and mnemonic */
    Test(       /*CommonMenuCategoryEnum.Test*/null, "Test",      'T',  "&T"),
    ;
    private final CommonMenuCategoryEnum mMenuId;
    private final String mText;
    private final Character mMnemonicChar;
    private final String mAccelStr;

    /**
     * Constructor for CommonMenuItemEnum
     *
     * @param menuId {@link }
     * @param text {@link String}
     * @param mnemonic {@link Character}
     * @param acceleratorStr {@link String}
     *
     ***********************************************************************
     */
    CommonMenuItemEnum(
        CommonMenuCategoryEnum menuId, String text,
        Character mnemonic, String acceleratorStr)
    {
        mMenuId = menuId;
        mText = text;
        mMnemonicChar = mnemonic;
        mAccelStr = acceleratorStr;

    } /* CommonMenuItemEnum */

    /**
     * Creates a new {@link JMenuItem} represented by this enum with
     * mnemonic and accelerator set.
     *
     * @return New {@link JMenuItem} represented by this enum.
     *
     ***********************************************************************
     */
    public JMenuItem newMenuItem()
    {
        return newMenuItem(mText);

    } /* newMenuItem */

    /**
     * Creates a new {@link JMenuItem} represented by this enum using
     * custom text with mnemonic and accelerator set.
     *
     * @param text String containing the text for the menu item.
     *
     * @return New {@link JMenuItem} represented by this enum.
     *
     ***********************************************************************
     */
    public JMenuItem newMenuItem(String text)
    {
        JMenuItem result = new JMenuItem(text);

        if (null != mMnemonicChar)
        {
            result.setMnemonic(
                KeyEvent.getExtendedKeyCodeForChar(mMnemonicChar));
        }
        setAccelerator(result, mAccelStr);
        return result;

    } /* newMenuItem */

    /*
     * Characters used to represent keystroke modifiers in accelerator
     * strings.
     ***********************************************************************
     */
    /** AcceleratorString modifier character for {@link InputEvent#ALT_DOWN_MASK } */
    public static final char MODCH_ALT = '%';
    /** AcceleratorString modifier character for {@link InputEvent#ALT_GRAPH_DOWN_MASK } */
    public static final char MODCH_ALT_GRAPH = '~';
    /** AcceleratorString modifier character for {@link InputEvent#CTRL_DOWN_MASK } */
    public static final char MODCH_CTRL = '^';
    /** AcceleratorString modifier character for {@link InputEvent#META_DOWN_MASK } */
    public static final char MODCH_META = '&';
    /** AcceleratorString modifier character for {@link InputEvent#SHIFT_DOWN_MASK } */
    public static final char MODCH_SHIFT = '$';

    /**
     * Sets the menu-item accelerator keystroke based on an internal
     * "accelerator string" encoding.
     *
     * See the "MODCH_" constants for which character to use for encoding
     * modifiers.
     *
     * @param menuItem {@link JMenuItem} whose accelerator key-stroke
     *      is to be set.
     *
     * @param accelStr {@link String} containing the
     *      accelerator-string key-stroke encoding.
     *      This may be null or empty to sliently cause no change.
     *
     * @throws RuntimeException When {@code accelStr} does not represent
     *      a valid encoding.
     *
     ***********************************************************************
     */
    public static void setAccelerator(JMenuItem menuItem, String accelStr)
        throws RuntimeException
    {
        Character accelCh = null;

        if ((null != accelStr) && (!accelStr.trim().isEmpty())) // hav accelStr
        {
            int accelChCnt = 0;
            int modifiers = 0;

            for (char thisCh : accelStr.toCharArray())
            {
                switch(thisCh)
                {
                case MODCH_ALT:
                    modifiers |= InputEvent.ALT_DOWN_MASK;
                    break;
                case MODCH_ALT_GRAPH:
                    modifiers |= InputEvent.ALT_GRAPH_DOWN_MASK;
                    break;
                case MODCH_CTRL:
                    modifiers |= InputEvent.CTRL_DOWN_MASK;
                    break;
                case MODCH_META:
                    modifiers |= InputEvent.META_DOWN_MASK;
                    break;
                case MODCH_SHIFT:
                    modifiers |= InputEvent.SHIFT_DOWN_MASK;
                    break;
                default:
                    accelCh = thisCh;
                    ++accelChCnt;
                    break;
                }
            } // end for all chars

            if (1 < accelChCnt)
            {
                throw new RuntimeException(
                    "Invalid MenuItem accelerator string '" + accelStr + "'");
            }
            if (null != accelCh)
            {
                if (0 == modifiers)
                {
                    throw new RuntimeException(
                        "No modifiers in MenuItem accelerator string '"
                        + accelStr + "'");
                }
                menuItem.setAccelerator(
                    KeyStroke.getKeyStroke(
                        KeyEvent.getExtendedKeyCodeForChar(accelCh), modifiers));
            }
        } // end if have accelStr
    } /* setAccelerator */
}
