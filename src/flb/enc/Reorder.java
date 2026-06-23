/**
 *
 * Copyright (C) 2024 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20240803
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

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;

import flb.seq.IntSequence;
import flb.seq.SeqCollectionOrd;
import flb.seq.Sequence;

/**
 * Methods for reordering items in a list.
 *
 * @param <E> Type of elements in lists to be reordered.
 *
 ***************************************************************************
 */
public class Reorder<E>
{
    /**
     * Default constructor creates a new instance.
     ***********************************************************************
     */
    public Reorder()
    {
        // nothing needed here
    } /* Reorder */

    /**
     * Divides a list into a number of segments and then interleaves those
     * segments together.
     *
     * This will divide the list into a number of segments as defined
     * by the size of the order list.  The length of each segment will
     * be as equal as possible with earlier segments being one larger
     * than the last as necessary to cover all members of the list
     * being operated upon.
     *
     * @param input List of elements to reorder.
     *
     * @param cnt Number of segments to divide the list into.
     *
     * @param inOrd Set true to order the "fan" first to last.  False
     *      for last to first.
     *
     * @return Reordered list of elements.
     * @throws EncTransformException when something goes wrong.
     *
     ***********************************************************************
     */
    public List<E> fan(final List<E> input, int cnt, boolean inOrd)
        throws EncTransformException
    {
        return fan(input, createFanOrderList(cnt, inOrd));

    } /* fan */

    /**
     * Creates a list to use as the order argument to {@link #fan(List,List)}
     *
     * @param cnt Number of segments the input list shouold be divided into.
     *
     * @param inOrd Set true to order the "fan" first to last.  False for
     *      last to first.
     *
     * @return List of integers defining the "order" that "fan" segments
     *      should be added in.
     *
     ***********************************************************************
     */
    public static List<Integer> createFanOrderList(int cnt, boolean inOrd)
    {
        ArrayList<Integer> ordList = new ArrayList<Integer>();
        ordList.ensureCapacity(cnt);

        if (inOrd)
        {
            for (int i = 0; i < cnt; ++i)
            {
                ordList.add(i);
            }
        }
        else
        {
            for (int i = cnt - 1; i >= 0; --i)
            {
                ordList.add(i);
            }
        }
        return ordList;
    } /* createFanOrderList */

    /**
     * Creates a list to use as the order argument to {@link #fan(List,List)}
     * from a {@link List} of integers that may contain duplicates.
     *
     * The problem with using a random list to define fan order is that when
     * the integers are adjusted via modulo(count) some may return the same
     * result as others.  This causes the operation to throw an exception.
     * This method avoids that problem by reducing the given order to a
     * unique set of values in the appropriate range.
     *
     * @param randList List of random integers representing the order that
     *      the segments should be fanned together.
     *
     * @return List of integers defining the "order" that "fan" segments
     *      should be added in.
     *
     ***********************************************************************
     */
    public static List<Integer> createFanOrderList(List<Integer> randList)
    {
        final int cnt = randList.size();
        ArrayList<Integer> ordList = new ArrayList<Integer>(cnt);
        ArrayList<Integer> postponed = new ArrayList<>(cnt);
        HashSet<Integer> used = new HashSet<>();

        for (Integer thisVal : randList)
        {
            Integer index = thisVal % cnt;
            if (used.contains(index))
            {
                postponed.add(thisVal);
            }
            else
            {
                ordList.add(index);
                used.add(index);
            }
        }
        if (!postponed.isEmpty())
        {
            ArrayList<Integer> remList = new ArrayList<>(postponed.size());
            for (int i = 0; i < cnt; ++i)
            {
                if (!used.contains(i))
                {
                    remList.add(i);
                }
            }
            for (Integer thisVal : postponed)
            {
                int index = thisVal % remList.size();
                ordList.add(remList.remove(index));
            }
        }
        return ordList;
    } /* createFanOrderList */

    /**
     * Divides a list into a number of segments and then interleaves those
     * segments together.
     *
     * This will divide the list into a number of segments as defined
     * by the size of the order list.  The length of each segment will
     * be as equal as possible with earlier segments being one larger
     * than the last as necessary to cover all members of the list
     * being operated upon.
     *
     * Thus the given segments will be interleaved together into the
     * new list.
     *
     * Iteration will then proceed as follows:
     * 
     *     for i = indexes from zero to the size of the first list segment
     *       for j = indexes from zero to the size of the "order" list
     *           get element i from from the segment identified by j
     *           add said element to the result list.
     *
     * @param input List of elements to reorder.
     *
     * @param order List of integers representing the order that the
     *      segments should be fanned together.
     *
     * @return Reordered list of elements.
     * @throws EncTransformException when something goes wrong.
     *
     ***********************************************************************
     */
    public List<E> fan(final List<E> input, final List<Integer> order)
        throws EncTransformException
    {
        // number of list segments
        final int segCnt = order.size();
        // length of original list
        final int listLen = input.size();
        // minimum segment length
        final int minSegLen = listLen / segCnt;

        // length of each segment
        List<Integer> segLens = new ArrayList<Integer>(segCnt);
        // original list index where each segment begins
        List<Integer> segFirsts = new ArrayList<Integer>(segCnt);
        // set of used segment indexes
        HashSet<Integer> used = new HashSet<Integer>(segCnt);

        int remLen = listLen - (segCnt * minSegLen);
        int segStart = 0;

        /*
        System.out.println(
            "Reorder.fan("
            + Integer.toString(input.size())
            + ", "
            + Integer.toString(order.size())
            + "):");
        //*/

        for (int i = 0; i < segCnt; ++i)
        {
            int segLen = minSegLen;
            if (0 < remLen)
            {
                // Earlier segments are one larger to use up extras
                ++segLen;
                --remLen;
            }
            segLens.add(segLen);
            segFirsts.add(segStart);
            /*
            System.out.println(
                "    seg["
                + Integer.toString(i)
                + "]: start="
                + Integer.toString(segStart)
                + ", len="
                + Integer.toString(segLen)
                );
            //*/
            segStart += segLen;
        }
        // Int sequencers for indexes in each segment
        // List is ordered according to the input order
        List<IntSequence> segSeqs = new ArrayList<IntSequence>(segCnt);

        // create seq seq's
        for (Integer seg : order)
        {
            int segId = seg % segCnt;
            if (used.contains(segId))
            {
                throw new EncTransformException(
                    "Duplicate fan segment index in order list.");
            }
            else
            {
                used.add(segId);
                int first = segFirsts.get(segId);
                int last = first + segLens.get(segId) - 1;
                segSeqs.add(new IntSequence(first, last, 1));
                /*
                System.out.println(
                    "    seq["
                    + Integer.toString(segId)
                    + "]=("
                    + Integer.toString(first)
                    + ", "
                    + Integer.toString(last)
                    + "): "
                    + Integer.toString(segLens.get(segId))
                    );
                //*/
            } 
        }
        // result to return
        List<E> result = new ArrayList<E>(listLen);

        // Fan all together
        for (int i = 0; i < segLens.get(0); ++i)
        {
            /*
            StringBuilder msgBuff = new StringBuilder();
            msgBuff.append(
                "       ["
                + Integer.toString(i)
                + "]=("
                );
            //*/
            for (IntSequence thisSeq : segSeqs)
            {
                if (thisSeq.hasNext())
                {
                    int index = thisSeq.next();
                    result.add(input.get(index));
                    //msgBuff.append(" " + Integer.toString(index));
                }
            }
            //System.out.println(msgBuff.toString() + " )");
        }
        //System.out.println("Reorder.fan(): " + Integer.toString(result.size()));
        return result;

    } /* fan */

    /**
     * Mixes the elements in a list according to a given ordering patten.
     *
     * This will add elements from the input list in an order somewhat
     * defined by the given order list.  Members of the order list are
     * expected to be positive integers that represent potential
     * indexes into the input list.  However, since the members of the
     * order list are used as offsets when defining input list
     * indexes, they can safely be larger than the size of the input
     * list.
     *
     * For example:
     * 
     *   Input is sequence of integers from 1 to 16.
     *   Order is 9 5 7 3 11 13
     *   First is 0
     *   Input elements will be added to the result using indexes:
     *       9 6 9 6 15 2
     *
     *   However, repeat indexes 9 and 6 will be ignored the second
     *   time that they appear so the first iteration over the order
     *   list will result in only 4 elements being added to the result
     *   even though the order contains 6 offsets.
     *
     * @param input List of elements to reorder.
     *
     * @param offsets List of integers representing the ordered
     *      offsets to apply to the "index location" when generating
     *      indexes into the input list during the mixing process.
     *
     * @param firstLoc First "index location" for the algorithm.
     *
     * @return Reordered list of elements.
     *
     ***********************************************************************
     */
    public List<E> mix(
        final List<E> input, final List<Integer> offsets, int firstLoc)
    {
        SeqCollectionOrd<Integer> seq = new SeqCollectionOrd<Integer>(offsets);
        return mix(input, seq, firstLoc);
    } /* mix */

    /**
     * Mixes up the elements in a list according to a given ordering sequence.
     *
     * This implements an algorithm that flows as follows:
     * <ul>
     *   <li>Create new empty resultList.</li>
     *   <li>Copy input list to new sourceList.</li>
     *   <li>Set indexLoc to firstLoc.</li>
     *   <li>Set remCount to size of sourceList.</li>
     *   <li>While (0 &lt; remCount)
     *     <ul>
     *       <li>index = abs(indexLoc + offsetSeq.next()) % remCount;</li>
     *       <li>resultList.add(sourceList.remove(index));</li>
     *       <li>--remCount;</li>
     *       <li>indexLoc = (indexLoc + 1) % remCount</li>
     *     </ul>
     *   </li>
     *   <li>return result-list</li>
     * </ul>
     *
     * Thus all elements in the input list are guaranteed to appear in the
     * result in a deterministic, yet somewhat random, order based on the
     * given "offset sequence".
     *
     * <p>
     *
     * Although the sequence is normally expected to contain integer
     * values between zero and the size of the input list, that is not
     * a requirement. The algorithm will function without error even
     * when negative, or overly large, integers are returned.
     * However, negative offsets generally produce less random results
     * than positive ones.
     *
     * </p><p>
     *
     * Even non-random offsets produce a reasonable mix.  For example:
     * with firstLoc=1,
     * a sequential list of 13 integers from 0..12 and a sequential
     * order of 1..5 produces a list containing: 2, 5, 8, 11, 1, 12,
     * 4, 9, 3, 0, 10, 6, 7.  Clearly a reasonable mix, so using a
     * non-sequential order on a large list should work quite well.
     *
     * </p>
     * @param input List of elements to reorder.
     *
     * @param offsetSeq Sequence of integers representing the offsets
     *      to apply to the "index location" when generating indexes
     *      into the input list.
     *
     * @param firstLoc First "index location" for the algorithm.
     *
     * @return Reordered list of elements.
     *
     ***********************************************************************
     */
    public List<E> mix(
        final List<E> input, final Sequence<Integer> offsetSeq, int firstLoc)
    {
        // List to be returned
        List<E> result = new ArrayList<E>(input.size());
        // List to remove elements from
        LinkedList<E> source = new LinkedList<E>(input);
        // Index location to offset from
        int indexLoc = firstLoc;
        // Number of elements remaining to be moved.
        int remCount = input.size();
        /*
        System.out.println(
            "Reorder.mix(" + Integer.toString(remCount)
            + ", " + Integer.toString(firstLoc)
            + ")");
        //*/
        while (0 < remCount)
        {
            int offset = offsetSeq.next();
            int index = Math.abs(indexLoc + offset) % remCount;
            result.add(source.remove(index));
            /*
            System.out.println(
                "    mix: "
                + "rmCnt=" + Integer.toString(remCount)
                + ", iLoc=" + Integer.toString(indexLoc)
                + ", off=" + Integer.toString(offset)
                + "-> ndx=" + Integer.toString(index)
                );
            //*/
            --remCount;
            if (0 < remCount)
            {
                indexLoc = (indexLoc + 1) % remCount;
            }
        }
        return result;

    } /* mix */
}
