/**
 * Copyright (C) 2026 Francis L. Belliveau
 *
 * @author Francis L. Belliveau
 * @since 20260410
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
package flb.tests;

import java.io.Writer;
import java.util.Arrays;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

import flb.test.TestCase;
import flb.util.BitFlagGroupMgr;
import flb.util.IndentationMgr;

/**
 * Test suite for BitFlagGroupMgr class.
 *
 *
 ***************************************************************************
 */
public class BitFlagGroupMgrTest extends TestCase
{
    /**
     * Default constructor for class BitFlagGroupMgrTest
     *
     * @param writer Writer to use for publishing output.
     *
     ***********************************************************************
     */
    public BitFlagGroupMgrTest(Writer writer)
    {
        super(new IndentationMgr(), writer, true);
    } /* BitFlagGroupMgrTest */

    /*
     ***********************************************************************
     * Methods required by parent
     ***********************************************************************
     */
    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public boolean runTests() throws Exception
    {
        boolean result = true;
        List<TestDef> tests = getTestDefs();

        startTest("BitFlagGroupMgr");

        for (TestDef thisTest : tests)
        {
            result &= thisTest.runTests();
        }
        endTest();

        return result;
    } /* runTests */

    private abstract class TestDef
    {
        protected final String mTestName;
        protected final String mExpExceptMsg;

        public TestDef(String name)
        {
            this(name, null);
        } /* TestDef */

        public TestDef(String name, String expExceptMsg)
        {
            mTestName = name;
            mExpExceptMsg = expExceptMsg;
        } /* TestDef */

        public boolean runTests() throws Exception
        {
            boolean result = true;
            startTest(mTestName);
            try
            {
                result &= execTest();
                result &= assertNoExcept(mExpExceptMsg);
            }
            catch (Exception ex)
            {
                result &= assertExcept(ex, mExpExceptMsg);
            }
            endTest();
            return result;
        }
        public abstract boolean execTest();
    } /* class TestDef */

    private static class GroupDef
    {
        public final String mId;
        public final int mBitShift;
        public final int mBitCount;

        public GroupDef(String id, int bitShift, int bitCount)
        {
            mId = id;
            mBitShift = bitShift;
            mBitCount = bitCount;
        } /* GroupDef */

    } /* class GroupDef */

    private static class MgrGen
    {
        public final List<GroupDef> mGroupDefs;

        public MgrGen(GroupDef... defs)
        {
            mGroupDefs = Arrays.asList(defs);

        } /* MgrGen */

        public BitFlagGroupMgr<String> createMgr()
        {
            BitFlagGroupMgr<String> result = new BitFlagGroupMgr<String>();
            for (GroupDef thisDef : mGroupDefs)
            {
                result.defGroup(
                    thisDef.mId, thisDef.mBitShift, thisDef.mBitCount);
            }
            return result;
        } /* createMgr */

    } /* class MgrGen */

    private class BadDefTestDef extends TestDef
    {
        private final MgrGen mMgrGen;
        private final String mGetId;
        private final String mSetId;

        public BadDefTestDef(String name, String excMsg, MgrGen mgrGen)
        {
            this(name, excMsg, mgrGen, "", "");
        } /* BadDefTestDef */

        public BadDefTestDef(
            String name, String excMsg, MgrGen mgrGen,
            String getId, String setId)
        {
            super(name, excMsg);
            mMgrGen = mgrGen;
            mGetId = getId;
            mSetId = setId;
        } /* BadDefTestDef */

        public boolean execTest()
        {
            boolean result = false; // expect no return
            BitFlagGroupMgr<String> mgr = mMgrGen.createMgr();

            int testVal = 0x86A5;
            mgr.setGroup(mSetId, testVal);
            result &=
                assertEq(testVal, mgr.getGroup(mGetId), true, "Expect except");
            return result;
        } /* execTest */

    } /* BadDefTestDef */

    /*
      set group-vals, check pack, check group-vals
      set pack, check group-vals
     */
    private class GroupCheckTestDef extends TestDef
    {
        private final MgrGen mMgrGen;
        private final List<Integer> mGrpVals;
        private final List<Integer> mResultVals;
        private final long mPackedVal;

        public GroupCheckTestDef(
            String name, MgrGen mgrGen,
            List<Integer> grpVals, List<Integer> resultVals, long packedVal)
        {
            super(name, null);
            mMgrGen = mgrGen;
            mGrpVals = grpVals;
            mResultVals = resultVals;
            mPackedVal = packedVal;
        } /* GroupCheckTestDef */

        public boolean execTest()
        {
            boolean result = true;

            if (null == mGrpVals)
            {
                result = setPackedThenCheck();
            }
            else
            {
                result = setGroupsThenCheck();
            }
            return result;
        } /* execTest */

        private boolean setGroupsThenCheck()
        {
            boolean result = true;
            BitFlagGroupMgr<String> mgr = mMgrGen.createMgr();

            setGroupVals(mgr);

            result &=
                assertEq(
                    mPackedVal, mgr.getPackedValue(), true, "Packed value");
            result &= checkGroupVals(mgr);

            return result;
        } /* setGroupsThenCheck */

        private boolean setPackedThenCheck()
        {
            BitFlagGroupMgr<String> mgr = mMgrGen.createMgr();

            mgr.setPackedValue(mPackedVal);
            return checkGroupVals(mgr);

        } /* setPackedThenCheck */

        private void setGroupVals(BitFlagGroupMgr<String> mgr)
        {
            Iterator<GroupDef> grpIt = getGroupIt();
            Iterator<Integer> valIt = mGrpVals.iterator();

            while (valIt.hasNext())
            {
                if (!grpIt.hasNext())
                {
                    grpIt = getGroupIt();
                }
                GroupDef thisGrp = grpIt.next();
                mgr.setGroup(thisGrp.mId, valIt.next());
            }
        } /* setGroupVals */

        private boolean checkGroupVals(BitFlagGroupMgr<String> mgr)
        {
            boolean result = true;
            Iterator<GroupDef> grpIt = getGroupIt();
            Iterator<Integer> valIt = mResultVals.iterator();

            while (valIt.hasNext())
            {
                if (!grpIt.hasNext())
                {
                    throw new RuntimeException(
                        "More values to check than groups");
                }
                String id = grpIt.next().mId;
                result &=
                    assertEq(mgr.getGroup(id), valIt.next(), true, "store=exp");
            }
            return result;

        } /* checkGroupVals */

        private Iterator<GroupDef> getGroupIt()
        {
            return mMgrGen.mGroupDefs.iterator();
        } /* getGroupIt */

    } /* GroupCheckTestDef */

    protected List<TestDef> getTestDefs()
    {
        LinkedList<TestDef> result = new LinkedList<>();

        result.add(
            new BadDefTestDef(
                "negShiftCnt",
                "java.lang.RuntimeException: 'lsbShift' must be zero or greater",
                new MgrGen(new GroupDef("", -1, 1))
            ));
        /*
        result.add(
            new BadDefTestDef(
                "zeroShiftCnt",
                "java.lang.RuntimeException: 'lsbShift' must be greater than zero",
                new MgrGen(new GroupDef("", 0, 1))
            ));
        //*/
        result.add(
            new BadDefTestDef(
                "negBitCnt",
                "java.lang.RuntimeException: 'bitCount' must be greater than zero",
                new MgrGen(new GroupDef("", 1, -2))
            ));
        result.add(
            new BadDefTestDef(
                "zeroBitCnt",
                "java.lang.RuntimeException: 'bitCount' must be greater than zero",
                new MgrGen(new GroupDef("", 1, 0))
            ));
        result.add(
            new BadDefTestDef(
                "bigBitCnt",
                "java.lang.RuntimeException: 'bitCount' must not exceed 32",
                new MgrGen(new GroupDef("", 0, 33))
            ));
        result.add(
            new BadDefTestDef(
                "bigShiftCnt",
                "java.lang.RuntimeException: 'lsbShift' must be less than 64",
                new MgrGen(new GroupDef("", 64, 8))
            ));
        result.add(
            new BadDefTestDef(
                "badSetId",
                "java.lang.RuntimeException: Group to set not defined; sid",
                new MgrGen(new GroupDef("gid", 0, 8)),
                "gid", "sid"
            ));
        result.add(
                new BadDefTestDef(
                "badGetId",
                "java.lang.RuntimeException: Group to get not defined; gid",
                new MgrGen(new GroupDef("sid", 0, 8)),
                "gid", "sid"
            ));

        GroupDef[] simpleGrpDefs =
        {
            new GroupDef("g01", 0, 1)
            , new GroupDef("g11", 1, 1)
            , new GroupDef("g21", 2, 1)
            , new GroupDef("g31", 3, 1)
            , new GroupDef("g42", 4, 2)
            , new GroupDef("g62", 6, 2)
        };
        GroupDef[] overlapGrpDefs =
        {
            new GroupDef("g01", 0, 1)
            , new GroupDef("g11", 1, 1)
            , new GroupDef("g21", 2, 1)
            , new GroupDef("g31", 3, 1)
            , new GroupDef("g42", 4, 2)
            , new GroupDef("g62", 6, 2)
            , new GroupDef("g81", 8, 1)
            , new GroupDef("g91", 9, 1)
            , new GroupDef("g84", 8, 4)
        };
        List<Integer> simpleGroupsSetVals1 =
            Arrays.asList(1, 1, 1, 1, 7, 2,
                          1, 0, 1, 0, 6, 7);
        List<Integer> simpleGroupsCheckVals1 =
            Arrays.asList(1, 0, 1, 0, 2, 3);
        final int simplePackVal = 0x0E5;

        List<Integer> overlapGroupsSetVals1 =
            Arrays.asList(1, 1, 1, 1, 7, 2, 1, 1, 10,
                          1, 0, 1, 0, 6, 7);
        List<Integer> overlapGroupsCheckVals1 =
            Arrays.asList(1, 0, 1, 0, 2, 3, 0, 1, 0x0A);
        final int overlapPackVal = 0x0AE5;

        // set group-vals, check pack, check group-vals
        // set pack, check group-vals

        /*
        public GroupCheckTestDef(
            String name, MgrGen mgrGen,
            List<Integer> grpVals, List<Integer> resultVals, long expPackVal)
         */
        result.add(
            new GroupCheckTestDef(
                "T-SetGrps-1",
                new MgrGen(simpleGrpDefs),
                simpleGroupsSetVals1, simpleGroupsCheckVals1, simplePackVal
            ));
        result.add(
            new GroupCheckTestDef(
                "T-SetPack-1",
                new MgrGen(simpleGrpDefs),
                null, simpleGroupsCheckVals1, simplePackVal
            ));
        result.add(
            new GroupCheckTestDef(
                "T-SetGrps-2",
                new MgrGen(overlapGrpDefs),
                overlapGroupsSetVals1, overlapGroupsCheckVals1, overlapPackVal
            ));
        result.add(
            new GroupCheckTestDef(
                "T-SetPack-2",
                new MgrGen(overlapGrpDefs),
                null, overlapGroupsCheckVals1, overlapPackVal
            ));
        //*/
        return result;
    }/* getTestDefs */
}
