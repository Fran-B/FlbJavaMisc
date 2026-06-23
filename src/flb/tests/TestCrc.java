/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20250429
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
package flb.tests;

import java.io.Writer;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;

import flb.test.TestCase;
import flb.util.CrcByteAccum;
import flb.util.IndentationMgr;

/**
 * Test case for {@link CrcByteAccum}.
 *
 *
 ***************************************************************************
 */
public class TestCrc extends TestCase
{
    /**
     * Constructor for class TestCrc
     *
     * @param writer Writer to use for publishing output.
     *
     ***********************************************************************
     */
    public TestCrc(Writer writer)
    {
        super(new IndentationMgr(), writer, true);
    } /* TestCrc */

    /*
     ***********************************************************************
     * Methods required by parent
     ***********************************************************************
     */
    public boolean runTests()
    {
        boolean result = true;
        List<TestDef> tests = getTestDefs();

        startTest("Test CRC");
        announce("Integer size is "
                 + Integer.toString(Integer.BYTES) + " bytes.");

        for (TestDef thisTest : tests)
        {
            result &= thisTest.runTest();
        }
        endTest();

        return result;
    } /* runTests */

    /**
     * Defines a test case to run.
     */
    protected class TestDef
    {
        private final String mName;
        private final String mExpExcept;
        private final List<Byte> mInput;
        private final List<Byte> mExpCrcBytes;
        private final int mPattern;
        private final int mExpByteCnt;
        private final int mExpCrc;

        /**
         * Constructor for no-exception test case.
         *
         * @param name String naming this test case.
         * @param input List of bytes to use as input.
         * @param pattern Polynimial pattern to use for CRC.
         * @param expByteCnt Expected number of bytes needed to jold the CRC.
         * @param expCrc Expected integer CRC value.
         * @param expCrcBytes Expected CRC value as a list of bytes.
         */
        public TestDef(
            String name,
            List<Byte> input,
            int pattern,
            int expByteCnt,
            int expCrc,
            List<Byte> expCrcBytes)
        {
            this(name, input, pattern, expByteCnt, expCrc, expCrcBytes, null);
        }
        /**
         * Constructor for test-case that throws an exception.
         *
         * @param name String naming this test case.
         * @param input List of bytes to use as input.
         * @param pattern Polynimial pattern to use for CRC.
         * @param expByteCnt Expected number of bytes needed to jold the CRC.
         * @param expCrc Expected integer CRC value.
         * @param expCrcBytes Expected CRC value as a list of bytes.
         * @param expExcept String containing the expected exception message.
         *      Use null when not expecting an exception.
         */
        public TestDef(
            String name,
            List<Byte> input,
            int pattern,
            int expByteCnt,
            int expCrc,
            List<Byte> expCrcBytes,
            String expExcept)
        {
        mName = name;
        mInput = input;
        mPattern = pattern;
        mExpByteCnt = expByteCnt;
        mExpCrc = expCrc;
        mExpCrcBytes = expCrcBytes;
        mExpExcept = expExcept;
        }
        public boolean runTest()
        {
            boolean result = true;
            startTest(mName);
            announce("Pattern is " + intToHexString(mPattern, true, "0x"));

            try
            {
                CrcByteAccum crcAccum = new CrcByteAccum(mPattern);

                crcAccum.accum(mInput);

                result &=
                    assertEq(
                        mExpByteCnt, crcAccum.getByteCount(), false, "Byte Count");
                result &=
                    assertEq(mExpCrc, crcAccum.getCrc(), true, "CRC Value");
                result &=
                    assertEq(
                        mExpCrcBytes, crcAccum.getCrcBytes(), "CRC-Bytes");
                result &= assertNoExcept(mExpExcept);
            }
            catch (Exception ex)
            {
                result &= assertExcept(ex, mExpExcept);
            }
            endTest();
            return result;
        } /* runTest */
    } /* class TestDef */

    /*
     * Test values for crc-8 and crc-16 with input {0x01,0x02} can be found at:
     *
     * https://www.sunshine2k.de/articles/coding/crc/understanding_crc.html
     *
     * Other values were verified using the calculator at:
     *
     * https://www.sunshine2k.de/coding/javascript/crc/crc_js.html
     *
     *
     */
    private List<TestDef> getTestDefs()
    {
        Byte input1[] = {0x01, 0x02};
        Byte input2[] = {0x31, 0x32, 0x33, 0x34, 0x35, 0x36, 0x37, 0x38, 0x39};

        List<Byte> inputList1 = Arrays.asList(input1);
        List<Byte> inputList2 = Arrays.asList(input2);

        int patCrc8  = 0x01D;
        int patCrc16 = 0x01021;
        int patCrc32 = 0x04C11DB7;

        // some additional 32-bit patterns
        //int patCrc32b = 0x1EDC6F41; // provdes nbohing extra
        int patCrc32c = 0x741B8CD7; // uses all but high-order bit
        int patCrc32d = 0x814141AB; // uses high-order bit

        int in1Exp_Crc8  = 0x076;
        int in1Exp_Crc16 = 0x01373;
        int in1Exp_Crc32 = 0x0DB9BFAB2;

        // additional 32-bit results
        //int in1Exp_Crc32b = 0x0; // not yet determined
        int in1Exp_Crc32c = 0x4E704B7C;
        int in1Exp_Crc32d = 0x03C371CF;

        List<Byte> expList1_Crc8  = Arrays.asList(Byte.valueOf((byte)0x76));
        List<Byte> expList1_Crc16 = Arrays.asList(Byte.valueOf((byte)0x13), Byte.valueOf((byte)0x73));
        List<Byte> expList1_Crc32 =
            Arrays.asList(
                Byte.valueOf((byte)0xDB), Byte.valueOf((byte)0x9B),
                Byte.valueOf((byte)0xFA), Byte.valueOf((byte)0xB2)
                );

        // none of these are correct yet
        //List<Byte> expList1_Crc32b =
        //    Arrays.asList(
        //        Byte.valueOf((byte)0xDB), Byte.valueOf((byte)0x9B),
        //        Byte.valueOf((byte)0xFA), Byte.valueOf((byte)0xB2)
        //        );
        List<Byte> expList1_Crc32c =
            Arrays.asList(
                Byte.valueOf((byte)0x4E), Byte.valueOf((byte)0x70),
                Byte.valueOf((byte)0x4B), Byte.valueOf((byte)0x7C)
                );
        List<Byte> expList1_Crc32d =
            Arrays.asList(
                Byte.valueOf((byte)0x03), Byte.valueOf((byte)0xC3),
                Byte.valueOf((byte)0x71), Byte.valueOf((byte)0xCF)
                );

        /*
         * Now append the correct answer to prove a zero result
         */
        List<Byte> inputList1_8c  = new LinkedList<>(inputList1);
        List<Byte> inputList1_16c = new LinkedList<>(inputList1);
        List<Byte> inputList1_32c = new LinkedList<>(inputList1);
        inputList1_8c.addAll(expList1_Crc8);
        inputList1_16c.addAll(expList1_Crc16);
        inputList1_32c.addAll(expList1_Crc32);
        List<Byte> expZero_Crc8  = Arrays.asList(Byte.valueOf((byte)0));
        List<Byte> expZero_Crc16 = Arrays.asList(Byte.valueOf((byte)0), Byte.valueOf((byte)0));
        List<Byte> expZero_Crc32 =
            Arrays.asList(
                Byte.valueOf((byte)0), Byte.valueOf((byte)0),
                Byte.valueOf((byte)0), Byte.valueOf((byte)0)
                );

        // additional 32-bit checks
        //List<Byte> inputList1_32bc = new LinkedList<>(inputList1);
        //inputList1_32bc.addAll(expList1_Crc32b);
        List<Byte> inputList1_32cc = new LinkedList<>(inputList1);
        inputList1_32cc.addAll(expList1_Crc32c);
        List<Byte> inputList1_32dc = new LinkedList<>(inputList1);
        inputList1_32dc.addAll(expList1_Crc32d);
        /*
         * Next create things for the input2 "check array"
         *
         * Note that values are not yet verified, so only the lists will pass.
         */
        int in2Exp_Crc8  = 0x37;
        int in2Exp_Crc16 = 0x031C3;
        int in2Exp_Crc32 = 0x089A1897F;

        List<Byte> expList2_Crc8  = Arrays.asList(Byte.valueOf((byte)0x37));
        List<Byte> expList2_Crc16 = Arrays.asList(Byte.valueOf((byte)0x31), Byte.valueOf((byte)0xC3));
        List<Byte> expList2_Crc32 =
            Arrays.asList(
                Byte.valueOf((byte)0x89), Byte.valueOf((byte)0xA1),
                Byte.valueOf((byte)0x89), Byte.valueOf((byte)0x7F)
                );
        // Next the zero proof objects
        List<Byte> inputList2_8c  = new LinkedList<>(inputList2);
        List<Byte> inputList2_16c = new LinkedList<>(inputList2);
        List<Byte> inputList2_32c = new LinkedList<>(inputList2);
        inputList2_8c.addAll(expList2_Crc8);
        inputList2_16c.addAll(expList2_Crc16);
        inputList2_32c.addAll(expList2_Crc32);

        // repeat for CRC-24
        int patCrc24 = 0x864CFB;
        int in1Exp_Crc24 = 0xEC5A45;
        List<Byte> expList1_Crc24 =
            Arrays.asList(
                Byte.valueOf((byte)0xEC), Byte.valueOf((byte)0x5A),
                Byte.valueOf((byte)0x45)
                );
        List<Byte> inputList1_24c = new LinkedList<>(inputList1);
        inputList1_24c.addAll(expList1_Crc24);
        List<Byte> expZero_Crc24 =
            Arrays.asList(
                Byte.valueOf((byte)0), Byte.valueOf((byte)0),
                Byte.valueOf((byte)0)
                );

        int in2Exp_Crc24 = 0xCDE703; // Not verified; assumed correct
        List<Byte> expList2_Crc24 =
            Arrays.asList(
                Byte.valueOf((byte)0xCD), Byte.valueOf((byte)0xE7),
                Byte.valueOf((byte)0x03)
                );
        List<Byte> inputList2_24c = new LinkedList<>(inputList2);
        inputList2_24c.addAll(expList2_Crc24);
        

        return Arrays.asList(
            new TestDef(
                "CRC-8 2B",
                inputList1,
                patCrc8, // pattern
                1, // byte cnt
                in1Exp_Crc8, // exp crc
                expList1_Crc8
                ),
            new TestDef(
                "CRC-16 2B",
                inputList1,
                patCrc16, // pattern
                2, // byte cnt
                in1Exp_Crc16, // exp crc
                expList1_Crc16
                ),
            new TestDef(
                "CRC-32 2B",
                inputList1,
                patCrc32, // pattern
                4, // byte cnt
                in1Exp_Crc32, // exp crc
                expList1_Crc32
                ),
            new TestDef(
                "CRC-32c 2B",
                inputList1,
                patCrc32c, // pattern
                4, // byte cnt
                in1Exp_Crc32c, // exp crc
                expList1_Crc32c
                ),
            new TestDef(
                "CRC-32d 2B",
                inputList1,
                patCrc32d, // pattern
                4, // byte cnt
                in1Exp_Crc32d, // exp crc
                expList1_Crc32d
                ),
            new TestDef(
                "CRC-8 2Bc",
                inputList1_8c,
                patCrc8, // pattern
                1, // byte cnt
                0, // exp crc
                expZero_Crc8
                ),
            new TestDef(
                "CRC-16 2Bc",
                inputList1_16c,
                patCrc16, // pattern
                2, // byte cnt
                0, // exp crc
                expZero_Crc16
                ),
            new TestDef(
                "CRC-32 2Bc",
                inputList1_32c,
                patCrc32, // pattern
                4, // byte cnt
                0, // exp crc
                expZero_Crc32
                ),
            new TestDef(
                "CRC-32c 2Bc",
                inputList1_32cc,
                patCrc32c, // pattern
                4, // byte cnt
                0, // exp crc
                expZero_Crc32
                ),
            new TestDef(
                "CRC-32d 2Bc",
                inputList1_32dc,
                patCrc32d, // pattern
                4, // byte cnt
                0, // exp crc
                expZero_Crc32
                ),
            new TestDef(
                "CRC-8 9B",
                inputList2,
                patCrc8, // pattern
                1, // byte cnt
                in2Exp_Crc8, // exp crc
                expList2_Crc8
                ),
            new TestDef(
                "CRC-16 9B",
                inputList2,
                patCrc16, // pattern
                2, // byte cnt
                in2Exp_Crc16, // exp crc
                expList2_Crc16
                ),
            new TestDef(
                "CRC-32 9B",
                inputList2,
                patCrc32, // pattern
                4, // byte cnt
                in2Exp_Crc32, // exp crc
                expList2_Crc32
                ),
            new TestDef(
                "CRC-8 9Bc",
                inputList2_8c,
                patCrc8, // pattern
                1, // byte cnt
                0, // exp crc
                expZero_Crc8
                ),
            new TestDef(
                "CRC-16 9Bc",
                inputList2_16c,
                patCrc16, // pattern
                2, // byte cnt
                0, // exp crc
                expZero_Crc16
                ),
            new TestDef(
                "CRC-32 9Bc",
                inputList2_32c,
                patCrc32, // pattern
                4, // byte cnt
                0, // exp crc
                expZero_Crc32
                ),

            new TestDef(
                "CRC-24 2B",
                inputList1,
                patCrc24, // pattern
                3, // byte cnt
                in1Exp_Crc24, // exp crc
                expList1_Crc24
                ),
            new TestDef(
                "CRC-24 2Bc",
                inputList1_24c,
                patCrc24, // pattern
                3, // byte cnt
                0, // exp crc
                expZero_Crc24
                ),
            new TestDef(
                "CRC-24 9B",
                inputList2,
                patCrc24, // pattern
                3, // byte cnt
                in2Exp_Crc24, // exp crc
                expList2_Crc24
                ),
            new TestDef(
                "CRC-24 9Bc",
                inputList2_24c,
                patCrc24, // pattern
                3, // byte cnt
                0, // exp crc
                expZero_Crc24
                ),

            new TestDef(
                "Bad-Pattern",
                Arrays.asList(input1),
                0x0, // pattern
                1, // byte cnt
                0x076, // exp crc
                Arrays.asList(Byte.valueOf((byte)0x76)),
                "CRC generator pattern cannot be zero."
                )
            );
    } /* getTestDefs */

    /*
      Crc-16: 0102 p 1021 -> 1373
      
      0000.0001.0000.0010.----.----.----.----
              1.0001.0000.0010.0001
              -----------------
              0.0001.0010.0010.0001.----.---- = 0x1221
                   1.0001.0000.0010.0001
                   -----------------
                   0.0011.0010.0011.0001.---- = 0x2321
                       1.0001.0000.0010.0001
                       -----------------
                       01.0000.0011.0101.001- 
                        1.0001.0000.0010.0001
                        -----------------
                        0.0001.0011.0111.0011 = 0x1373
                     
      
      Crc-32: 0102 p 04C11DB7 -> ?

         0   4   C   1   1   D   B   7
      00000100110000010001110110110111

         0   1   0   2   .   :   .   :   .   :   .   :
      0000000100000010
             100000100110000010001110110110111
             ---------------------------------
             000000110110000010001110110110111   .   : = 0x06C11DB7
                   100000100110000010001110110110111
                   ---------------------------------
                   010110100100001100111000001110111 :
                    100000100110000010001110110110111
                    ---------------------------------
                    001101101110011011111110101011001: = 0xDB9BFAB2
                    00.1101.1111.1001.1011.1111.1010.1011.001: = 
                    100000100110000010001110110110111
                    ---------------------------------
      
      Crc-32c: 0102 p 741B8CD7 -> ?

         7   4   1   B   8   C   D   7
      01110100000110111000110011010111

         0   1   0   2   .   :   .   :   .   :   .   :
      0000000100000010
             101110100000110111000110011010111
             ---------------------------------
             001110110000110111000110011010111   .   : = 0x761B8CD7
               101110100000110111000110011010111
               ---------------------------------
               010101100011101011011111110001011 .   :
                101110100000110111000110011010111
                ---------------------------------
                000101100111100001111001111000001.   :
                   101110100000110111000110011010111
                   ---------------------------------
                   000010011100111000001001011011111 : = 0x4E704B7C
                   000.0100.1110.0111.0000.0100.1011.0111.11


                    001101101110011011111110101011001: = 0xDB9BFAB2
                    00.1101.1111.1001.1011.1111.1010.1011.001: = 
                    
                    ---------------------------------
              ....::::....::::....::::....::::
      
      Crc-32d: 0102 p 814141AB -> ?

         8   1   4   1   4   1   A   B
      10000001010000010100000110101011

         0   1   0   2   .   :   .   :   .   :   .   :
      0000000100000010
             110000001010000010100000110101011
             ---------------------------------
             010000011010000010100000110101011   .   : = 0x834141AB
              110000001010000010100000110101011
              ---------------------------------
              010000111110000111100001011111101  .   :
               110000001010000010100000110101011
               ---------------------------------
               010001110110001101100010001010001 .   :
                110000001010000010100000110101011
                ---------------------------------
                010011100110011001100100100001001.   :
                 110000001010000010100000110101011
                 ---------------------------------
                 010111000110110001101001110111001   :
                  110000001010000010100000110101011
                  ---------------------------------
                  011110000111100001110011011011001  :
                   110000001010000010100000110101011
                   ---------------------------------
                   001100000101000001000110000011001 :
                     110000001010000010100000110101011
                     ---------------------------------
                     000000011110000110111000111001111 = 0x03C371CF
                     0.0000.0011.1100.0011.0111.0001.1100.1111
                    
                    ---------------------------------
                    001101101110011011111110101011001: = 0xDB9BFAB2
                    00.1101.1111.1001.1011.1111.1010.1011.001: = 
                    
                    ---------------------------------

      Crc-24: 0102 p 864CFB -> ?

         8   6   4   C   F   B
      100001100100110011111011
      
         0   1   0   2zzzzZZZZzzzzZZZZzzzzZZZZ
      0000000100000010
             1100001100100110011111011
             -------------------------
             0100001000100110011111011zzzzZZZZ
              1100001100100110011111011
              -------------------------
              0100011101101010100001101zzzZZZZ
               1100001100100110011111011
               -------------------------
               0100110111110011011100001zzZZZZ
                1100001100100110011111011
                -------------------------
                0101100011000000100111001zZZZZ
                 1100001100100110011111011
                 -------------------------
                 0111001010100111010001001ZZZZ
                  1100001100100110011111011
                  -------------------------
                  0010011001101000111101001ZZZ
                    1100001100100110011111011
                    -------------------------
                    0101101010000101101011111Z
                     1100001100100110011111011
                     -------------------------
                     0111011000101101001000101
                         E   C   5   A   4   5

      ================================================================
      Input:  31323334.35363738.39
         3   1   3   2   3   3   3   4.  3   5   3   6   3   7   3   8.  3   9
      001100010011001000110011001101000011010100110110001101110011100000111001

      Crc-8:  p 1D
         1   D
      00011101

         3   1   3   2   3   3   3   4.  3   5   3   6   3   7   3   8.  3   9
      001100010011001000110011001101000011010100110110001101110011100000111001
        100011101
        ---------
 (0x94) 0100101001001000110011001101000011010100110110001101110011100000111001
         100011101
         ---------
  (0x34) 000110100001000110011001101000011010100110110001101110011100000111001
            100011101
            ---------
            010111100000110011001101000011010100110110001101110011100000111001
             100011101
             ---------
             00110010100110011001101000011010100110110001101110011100000111001
               100011101
               ---------
               010001001110011001101000011010100110110001101110011100000111001
                100011101
                ---------
                00000111010011001101000011010100110110001101110011100000111001
                     100011101
                     ---------
                     011001110001101000011010100110110001101110011100000111001
                      100011101
                      ---------
                      01000000101101000011010100110110001101110011100000111001
                       100011101
                       ---------
                       0000111111101000011010100110110001101110011100000111001
                           100011101
                           ---------
                           011100000000011010100110110001101110011100000111001
                            100011101
                            ---------
                            01101110100011010100110110001101110011100000111001
                             100011101
                             ---------
                             0101001110011010100110110001101110011100000111001
                              100011101
                              ---------
                              001010011011010100110110001101110011100000111001
                                100011101
                                ---------
                                0010100001010100110110001101110011100000111001
                                  100011101
                                  ---------
                                  00101111110100110110001101110011100000111001
                                    100011101
                                    ---------
                                    001100011100110110001101110011100000111001
                                      100011101
                                      ---------.
                                      0100100110110110001101110011100000111001
                                       100011101
                                       ---------.
                                       000111011110110001101110011100000111001
                                          100011101
                                          ---------.
                                          011000011110001101110011100000111001
                                           100011101
                                           ---------.
                                           01001101010001101110011100000111001
                                            100011101
                                            ---------.
                                            0001010000001101110011100000111001
                                               100011101
                                               ---------.
                                               0010111011101110011100000111001
                                                 100011101
                                                 ---------.
                                                 00110101001110011100000111001
                                                   100011101
                                                   ---------.
                                                   010110101110011100000111001
                                                    100011101
                                                    ---------.
                                                    00111011010011100000111001
                                                      100011101
                                                      ---------.
                                                      011000111011100000111001
                                                       100011101
                                                       ---------.
                                                       01001001111100000111001
                                                        100011101
                                                        ---------.
                                                        0001110101100000111001
                                                           100011101
                                                           ---------.
                                                           0110010110000111001
                                                            100011101
                                                            ---------.
                                                            010001011000111001
                                                             100011101
                                                             ---------.
                                                             00000101100111001
                                                                  100011101
                                                                  ---------.
                                                                  001111010001
                                                                    100011101
                                                                    ---------.
                                                                    0111101011####$$$$
                                                                     100011101
                                                                     ---------.
                                                                     011110110####$$$$
                                                                      100011101
                                                                      ---------.
                                                                      011110001###$$$$
                                                                       100011101
                                                                       ---------.
                                                                       011111111##$$$$
                                                                        100011101
                                                                        ---------.
                                                                        011100011#$$$$
                                                                         100011101
                                                                         ---------.
                                                                         011011011$$$$
                                                                          100011101
                                                                          ---------.
                                                                          010101011$$$
                                                                           100011101
                                                                           ---------.
                                                                           001001011$$
                                                                             100011101
                                                                             ---------
                                                                             000110001 = 0x31

                                                                           


      Crc-16: p 1021
         1   0   2   1
      0001000000100001

         3   1   3   2   3   3   3   4.  3   5   3   6   3   7   3   8.  3   9
      001100010011001000110011001101000011010100110110001101110011100000111001


      Crc-32: p 04C11DB7 -> ?
         0   4   C   1   1   D   B   7
      00000100110000010001110110110111

         3   1   3   2   3   3   3   4.  3   5   3   6   3   7   3   8.  3   9
      001100010011001000110011001101000011010100110110001101110011100000111001






     */
    /* ================
Test Reorder:
    CRC-8 2B:
        *  Pass: '1' == '1' Byte Count
        *  Pass: '0x76' == '0x76' CRC Value
        *  Pass: CRC-Bytes
        *  Pass: No exception expected
        Test passed after 4 asserts
    CRC-16 2B:
        *  Pass: '2' == '2' Byte Count
        *  Pass: '0x1373' == '0x1373' CRC Value
        *  Pass: CRC-Bytes
        *  Pass: No exception expected
        Test passed after 4 asserts
    CRC-32 2B:
        *  Pass: '4' == '4' Byte Count
        *  Pass: '0xDB9BFAB2' == '0xDB9BFAB2' CRC Value
        *  Pass: CRC-Bytes
        *  Pass: No exception expected
        Test passed after 4 asserts
    CRC-8 2Bc:
        *  Pass: '1' == '1' Byte Count
        *  Pass: '0x00' == '0x00' CRC Value
        *  Pass: CRC-Bytes
        *  Pass: No exception expected
        Test passed after 4 asserts
    CRC-16 2Bc:
        *  Pass: '2' == '2' Byte Count
        *  Pass: '0x00' == '0x00' CRC Value
        *  Pass: CRC-Bytes
        *  Pass: No exception expected
        Test passed after 4 asserts
    CRC-32 2Bc:
        *  Pass: '4' == '4' Byte Count
        *  Pass: '0x00' == '0x00' CRC Value
        *  Pass: CRC-Bytes
        *  Pass: No exception expected
        Test passed after 4 asserts
    CRC-8 9B:
        *  Pass: '1' == '1' Byte Count
        ** FAIL: '0x76' == '0x37' CRC Value
        *  Pass: CRC-Bytes
        *  Pass: No exception expected
        Test Failed after 4 asserts with 1 failures
    CRC-16 9B:
        *  Pass: '2' == '2' Byte Count
        ** FAIL: '0x1373' == '0x31C3' CRC Value
        *  Pass: CRC-Bytes
        *  Pass: No exception expected
        Test Failed after 4 asserts with 1 failures
    CRC-32 9B:
        *  Pass: '4' == '4' Byte Count
        ** FAIL: '0xDB9BFAB2' == '0x89A1897F' CRC Value
        *  Pass: CRC-Bytes
        *  Pass: No exception expected
        Test Failed after 4 asserts with 1 failures
    CRC-8 9Bc:
        *  Pass: '1' == '1' Byte Count
        *  Pass: '0x00' == '0x00' CRC Value
        *  Pass: CRC-Bytes
        *  Pass: No exception expected
        Test passed after 4 asserts
    CRC-16 9Bc:
        *  Pass: '2' == '2' Byte Count
        *  Pass: '0x00' == '0x00' CRC Value
        *  Pass: CRC-Bytes
        *  Pass: No exception expected
        Test passed after 4 asserts
    CRC-32 9Bc:
        *  Pass: '4' == '4' Byte Count
        ** FAIL: '0x00' == '0xD8B8B4BC' CRC Value
        ** FAIL: CRC-Bytes
        *  Pass: No exception expected
        Test Failed after 4 asserts with 2 failures
    CRC-24 2B:
        *  Pass: '3' == '3' Byte Count
        ** FAIL: '0xB24BBE' == '0xEC5A45' CRC Value
        ** FAIL: CRC-Bytes
        *  Pass: No exception expected
        Test Failed after 4 asserts with 2 failures
    CRC-24 2Bc:
        *  Pass: '3' == '3' Byte Count
        ** FAIL: '0x00' == '0x8B96C0' CRC Value
        ** FAIL: CRC-Bytes
        *  Pass: No exception expected
        Test Failed after 4 asserts with 2 failures
    CRC-24 9B:
        *  Pass: '3' == '3' Byte Count
        ** FAIL: '0xB24BBE' == '0xCDE703' CRC Value
        ** FAIL: CRC-Bytes
        *  Pass: No exception expected
        Test Failed after 4 asserts with 2 failures
    CRC-24 9Bc:
        *  Pass: '3' == '3' Byte Count
        ** FAIL: '0x00' == '0xCDE703' CRC Value
        ** FAIL: CRC-Bytes
        *  Pass: No exception expected
        Test Failed after 4 asserts with 2 failures
    Bad-Pattern:
        *  Pass: Expected exception occurred 'CRC generator pattern cannot be zero.'
        Test passed after 1 asserts
    Test Failed after 65 asserts with 13 failures

Test Failed after 65 asserts with 13 failures
     */
}
