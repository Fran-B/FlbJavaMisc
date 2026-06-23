/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20251022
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
package flb.util;

/**
 * Template interface for recording something.
 *
 * Imagination constrains the limit regarding how this interface might be
 * used.
 *
 * <!-- fake header entries to remove doc errors -->
 * <h2 style="border-width: 0px; margin: -1em 0px -1em 0px; padding: 0px 0px 0px 0px;"></h2>
 * <h3 style="border-width: 0px; margin: -1em 0px -1em 0px; padding: 0px 0px 0px 0px;"></h3>
 * 
 * <h4>Progress Updating</h4>
 * <div style="margin-left: 2em;">
 *
 * When one wants a computationally intensive method to be capable of
 * reporting progress to a "progress display".  Such a method could accept a
 * Recorder&lt;Integer&gt; that fires a
 * 
 * {@link java.beans.PropertyChangeEvent} to update a "progress" property.
 *
 * The implementation inside a {@link javax.swing.SwingWorker} would look
 * something like:
 *
 * <pre>{@code    protected T doInBackground()
 *   {
 *      T result = null;
 *      Recorder<Void,Integer> recorder =
 *          new Recorder<>()
 *          {
 *              Integer previous = null;
 *              Record(Integer val)
 *              {
 *                  firePropertyChange("progress", previous, val);
 *                  previous = val;
 *              }
 *          };
 *      result = createIntensiveResult(recorder);
 *      return result;
 *   }}</pre>
 * </div>
 *
 * <h4>Input Argument Altering</h4>
 * <div style="margin-left: 2em;">
 *
 * Suppose one wanted to generate a large list of prime numbers using
 * multiple threads and progress bars.  The prime generator methods could be
 * something like:
 *
 * <pre>{@code    // Generate a list of prime numbers less than some limit
 *   public List<Integer> generatePrimes(int limit)
 *   {
 *      List<Integer> result = new LinkedList<Integer>();
 *      result.add(3); // first known useful prime
 *
 *      Recorder<Void,Integer> updater =
 *          new Recorder<>()
 *          {
 *              Void Record(Integer val)
 *              {
 *                  result.add(val);
 *              }
 *          };
 *      // Next known prime is 5 so start with that for extension
 *      generateMorePrimes(5, limit, result, updater);
 *      return result;
 *   }
 *
 *   // Generate extension for list of primes
 *   public static List<Integer> generateMorePrimes(
 *       int first, int limit, List<Integer> primeList,
 *       Recorder<Void, Integer> recorder)
 *   {
 *      List<Integer> result = new LinkedList<Integer>();
 *      
 *      for (int i = start; (i <= limit) && (0 < i); i += 2)
 *      {
 *          if (isPrime(i, primeList))
 *          {
 *              result.add(i);
 *              recorder.record(i);
 *          }
 *      }
 *      return result;
 *   }
 * }</pre>
 *
 * Thus, the Recorder created in the generatePrimes() method would extend
 * the list passed to generateMorePrimes() each time a new prime number is
 * found.  It is even possible to have the generatePrimes() method accept a
 * Recorder that records progress and have the one that it creates pass the
 * progress out each time a new prime is generated.
 *
 * <h4 style="margin-bottom: 1em;">Forwarding Example</h4>
 * <div style="margin-left: 2em;"><pre>{@code    public static <T> List<Integer> generatePrimes(
 *       int limit, Recorder<T,Integer> recorder)
 *   {
 *       List<Integer> result = new LinkedList<Integer>();
 *       result.add(3); // first known useful prime
 *
 *       Recorder<T,Integer> updater =
 *           new Recorder<>()
 *           {
 *               private final Recorder<T,Integer> mForwarder = recorder;
 *
 *               @Override
 *               public T record(Integer val)
 *               {
 *                   result.add(val);
 *                   return mForwarder.record(val);
 *               }
 *           };
 *       // Next known prime is 5 so start with that for extension
 *       generateMorePrimes(5, limit, result, updater, false);
 *
 *       return result;
 *   }
 * }</pre>
 * </div>
 * </div>
 *
 * @param <T> Type of value returned by the @{link #record} method.
 * @param <V> Type of object/value being recorded.
 *
 ***************************************************************************
 */
public interface Recorder<T,V>
{
    /* * Implementation that does nothing * /
    public static Recorder<T,V> DO_NOTHING =
        new Recorder<>()
        {
            @Override
            public T record(V val)
            {
                // do nothing here
            }
        };
    */
    /**
     * Method to record given value and return expected type.
     *
     * @param val Value to be recorderd
     * @return Result as defined by template instantiation.
     *
     ***********************************************************************
     */
    public T record(V val);
}
