/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20250416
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
package flb.enc;

import java.util.List;
import java.util.LinkedList;
import java.util.TreeSet;

import flb.ascii.AsciiMethods;
import flb.ascii.CompactAscii;

/**
 * Transform step that performs a substitution of ASCII characters.
 * <p>
 *
 * This step needs to do more than just perform the substitution because the
 * substitution process returns a string rather than an list of bytes.
 * There are actually a few choices regarding how the result might be
 * transformed into a list of bytes as follows:
 *
 * </p>
 * <ul>
 *   <li>Use {@link CompactAscii}</li>
 *   <li>Use methods in {@link AsciiMethods}</li>
 *   <li>Perform an AsciiFsmCompression</li>
 * </ul>
 *
 * That is further complicated by the fact that the {@link AsciiSub} process
 * will likely need to perform a {@link EncStepByteInsert} to identify the
 * overloaded characters, potentially along with the number of overloaded
 * characters.  Likely the "byte insertion" would directly follow this step
 * and allow 8-bit values to be used.  These are the reasons that the
 *
 * <br/>Some potentially useful sequences are:
 * <ul>
 *   <li>Sub, compact, byte-insert(sub), ...</li>
 *   <li>Sub, strToByteList, byte-insert, ...</li>
 *   <li>Sub, AciiFsmCompress, byte-insert, ...</li>
 * </ul>
 *
 * Therefore, this step can be configured via enum to perform one of the
 * available steps to convert the string used by the {@link AsciiSub}
 * transform methods into a list of bytes.  Thus the enum can be expanded
 * when other possible string-list conversion steps are implemented.  The
 *
 * {@link AbstractEncMgr} implementation is then required to create an
 * {@link AsciiSub} instance and pass it to both this instance and the
 * byte-insert instance in order to make the "substitution overloading"
 * function properly.
 *
 ***************************************************************************
 */
public class EncStepAsciiSub
    extends AbstractEncFirstStep implements ByteInsertInfoSource
{
    /**
     * Enumeration of available methods for converting between ASCII
     * characters and bytes.
     */
    public static enum ListConversion
    {
        /** Performs {@link CompactAscii} operations */
        COMPACT_ASCII,
        //COMPRESS_ASCII,
        /** Simply converts substitution results from characters to bytes */
        SIMPLE_CONVERT
        ;
    }
    private final AsciiSub mAsciiSub;
    private final ListConversion mConvertMethod;
    private byte mUsedCtrlCharCnt = -1;
    private byte mOverloadCharCnt = -1;
    private byte mInsertedByteCnt = -1;
    private List<Character> mInsertedCharList = null;

    /**
     * Constructor for class EncStepAsciiSub
     *
     * @param asciiSub {@link AsciiSub} transform instance to use.
     *
     * @param listConvert {@link ListConversion} mechanism for converting
     *      between String and List during transformation.
     *
     ***********************************************************************
     */
    public EncStepAsciiSub(AsciiSub asciiSub, ListConversion listConvert)
    {
        super();
        mAsciiSub = asciiSub;
        mConvertMethod = listConvert;

    } /* EncStepAsciiSub */

    /** {@inheritDoc}
     */
    public List<Byte> encAsFirst(String input)
        throws UnsupportedOperationException, EncTransformException
    {
        List<Byte> result = null;

        String transformedStr = mAsciiSub.encode(input);
        /*
        System.out.println(
            "esAS.enc([0]="
            + CharMap.charRep(input.charAt(0))
            + ", s="
            + Integer.toString(input.length())
            + ")->[0]="
            + CharMap.charRep(transformedStr.charAt(0))
            + "'");
        //*/

        switch (mConvertMethod)
        {
        case COMPACT_ASCII:
            result = CompactAscii.compactString(transformedStr);
            break;
        case SIMPLE_CONVERT:
            result = AsciiMethods.strToByteList(transformedStr);
            break;
        default:
            throw new UnsupportedOperationException(
                "Conversion method '"
                + mConvertMethod.name()
                + "' not yet supported by EncStepAsciiSub.encAsFirst");
        }
        return result;
        
    } /* encAsFirst */

    /** {@inheritDoc}
     */
    public String decAsLast(List<Byte> input)
        throws UnsupportedOperationException, EncTransformException
    {
        String transformedStr = null;
        configAsciiSubDecode();
        /*
        System.out.println(
            "esAS.dec([0]="
            + Integer.toString(input.get(0))
            + "', s="
            + Integer.toString(input.size())
            + ")...");
        //*/

        switch (mConvertMethod)
        {
        case COMPACT_ASCII:
            transformedStr = CompactAscii.expandString(input);
            break;
        case SIMPLE_CONVERT:
            transformedStr = AsciiMethods.byteCollectionToStr(input);
            break;
        default:
            throw new UnsupportedOperationException(
                "Conversion method '"
                + mConvertMethod.name()
                + "' not yet supported by EncStepAsciiSub.decAsLast");
        }
        String result = mAsciiSub.decode(transformedStr);
        /*
        System.out.println(
            "...esAS.dec: [0]='"
            + CharMap.charRep(transformedStr.charAt(0))
            + "'->'"
            + CharMap.charRep(result.charAt(0))
            + "'");
        //*/
        return result;

    } /* decAsLast */

    /** {@inheritDoc}
     */
    public boolean isCountInsertNeeded()
    {
        // always need to insert used-control-chars also
        return true;
    } /* isCountInsertNeeded */

    private static final int ALLOWED_MAX_CNT = 0x07E;
    private static final String ALLOWED_MAX_CNT_STR =
        "0x" + Integer.toHexString(ALLOWED_MAX_CNT);

    /** {@inheritDoc}
     */
    public int getByteInsertionCount()
        throws EncTransformException
    {
        int usedCtrlCharCnt = mAsciiSub.getUsedCtrlChars().size();
        int overloadCharCnt = mAsciiSub.getOverloadCount();

        if (0 > overloadCharCnt)
        {
            throw new EncTransformException(
                "Overload char count is less than zero");
        }
        if (ALLOWED_MAX_CNT < overloadCharCnt)
        {
            throw new EncTransformException(
                "Overload char count exceeds allowed maximum of "
                + ALLOWED_MAX_CNT_STR);
        }
        if (ALLOWED_MAX_CNT < usedCtrlCharCnt)
        {
            throw new EncTransformException(
                "Used control char count exceeds allowed maximum of "
                + ALLOWED_MAX_CNT_STR);
        }
        mUsedCtrlCharCnt = (byte)usedCtrlCharCnt;
        mOverloadCharCnt = (byte)overloadCharCnt;
        // Add one for usedCtrlCharCnt value
        mInsertedByteCnt = (byte)(mUsedCtrlCharCnt + mOverloadCharCnt + 1);

        /*
        System.out.println(
            "esAS.getBIC(uccc="
            + Integer.toString(mUsedCtrlCharCnt)
            + ", occ="
            + Integer.toString(mOverloadCharCnt)
            + ")->"
            + Integer.toString(mInsertedByteCnt));
        //*/
        return mInsertedByteCnt;
    } /* getByteInsertionCount */

    /** {@inheritDoc}
     */
    public List<Byte> getBytesToInsert()
    {
        List<Byte> byteList = new LinkedList<>();
        List<Character> charList =
            new LinkedList<>(mAsciiSub.getUsedCtrlChars());
        charList.addAll(mAsciiSub.getOverloadedChars());

        byteList.add(mUsedCtrlCharCnt);
        for (Character thisChar : charList)
        {
            byteList.add((byte)thisChar.charValue());
        }
        return byteList;
    } /* getBytesToInsert */

    /** {@inheritDoc}
     */
    public void setByteInsertionCount(int val)
        throws EncTransformException
    {
        if ((Byte.MAX_VALUE < val) || (0 > val))
        {
            throw new EncTransformException(
                "Invalid byte insertion count " + Integer.toString(val));
        }
        mInsertedByteCnt = (byte)val;
        /*
        System.out.println(
            "esAS.setBIC(" + Integer.toString(mInsertedByteCnt) + ")");
        //*/

    } /* setByteInsertionCount */

    /** {@inheritDoc}
     */
    public void setExtractedBytes(List<Byte> byteList)
        throws EncTransformException
    {
        mInsertedCharList = new LinkedList<>();
        boolean needUccc = true;

        for (Byte thisByte : byteList)
        {
            if (needUccc)
            {
                mUsedCtrlCharCnt = thisByte;
                needUccc = false;
                /*
                System.out.print(
                    "  uccc=" + Integer.toString(mUsedCtrlCharCnt) + ";");
                //*/
            }
            else
            {
                mInsertedCharList.add((char)thisByte.byteValue());
            }
        }
        /*
        System.out.println(
            "esAS.setEB(" + Integer.toString(byteList.size())
            + ")->uccc="
            + Integer.toString(mUsedCtrlCharCnt));
        //*/

    } /* setExtractedBytes */

    private void configAsciiSubDecode()
        throws EncTransformException
    {
        /*
        private byte mUsedCtrlCharCnt = -1;
        private byte mOverloadCharCnt = -1;
        private byte mInsertedByteCnt = -1;
        private List<Character> mInsertedCharList = null;
        */
        if (0 > mInsertedByteCnt)
        {
            throw new EncTransformException(
                "Inserted Byte Count not set before decode.");
        }
        if (0 > mUsedCtrlCharCnt)
        {
            throw new EncTransformException(
                "User Control Char Count not set before decode.");
        }
        if (null == mInsertedCharList)
        {
            throw new EncTransformException(
                "Inserted Char List not set before decode.");
        }
        if (mUsedCtrlCharCnt > mInsertedByteCnt)
        {
            throw new EncTransformException(
                "UsedCharCnt greater than Inserted Byte Count in decode.");
        }
        // must discount byte cout for locally added UsedCtrlCharCnt
        if (mInsertedCharList.size() != (mInsertedByteCnt - 1))
        {
            throw new EncTransformException(
                "Inserted Byte Count differs from size of Inserted Char List"
                + " in decode.");
        }
        mOverloadCharCnt = (byte)(mInsertedByteCnt - (mUsedCtrlCharCnt + 1));
        mAsciiSub.setUsedCtrlChars(
            new TreeSet<>(mInsertedCharList.subList(0, mUsedCtrlCharCnt)));
        mAsciiSub.setOverloadedChars(
            mInsertedCharList.subList(
                mUsedCtrlCharCnt, mInsertedCharList.size()));
        mAsciiSub.setOverloadCount(mOverloadCharCnt);
        
    } /* configAsciiSubDecode */
}
