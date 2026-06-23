/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20251123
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

import java.net.URL;

/**
 * Class for locating application resource files.
 * <p>
 *
 * Application resources, other than java classes, are usually located in
 * the same jar file as the application classes.  Locating the jar where
 * they are located is not as simple as knowing the name, since the user may
 * have renamed it.  Matters may be made worse by applications that use
 * separate jar files for "library" resources as opposed for "application
 * specific" resources.
 *
 * </p><p>
 *
 * This class works by being supplied a class known to be stored in the same
 * jar as the desired resource.  Alternatively, the {@link ClassLoader} for
 * said class can be supplied.  Then the "path" to the desired resource cna
 * be converted to a {@link URL} so that it can be accessed by the
 * application.
 *
 * </p>
 ***************************************************************************
 */
public class ResourceLocator
{
    private final ClassLoader mLoader;

    /**
     * Default constructor for class ResourceLocator useful for
     * locating resources accessible to the same {@link ClassLoader}
     * as the one needed for this class.
     *
     ***********************************************************************
     */
    public ResourceLocator()
    {
        this(ResourceLocator.class);
    } /* ResourceLocator */

    /**
     * Constructor for class ResourceLocator using object class.
     *
     * @param refClass {@link Class} for an object known to be stored in the
     *      same location of the other resources this instance will need to
     *      locate.
     *
     ***********************************************************************
     */
    public ResourceLocator(Class<?> refClass)
    {
        this(refClass.getClassLoader());
    } /* ResourceLocator */

    /**
     * Constructor for class ResourceLocator using {@link ClassLoader}.
     *
     * @param refClassLoader {@link ClassLoader} to use for locating
     *      resources.
     *
     ***********************************************************************
     */
    public ResourceLocator(ClassLoader refClassLoader)
    {
       mLoader = refClassLoader;
    } /* ResourceLocator */

    /**
     * Gets the URL to a given resource accessible to the supplied reference,
     * of the URL using the equivalent system resource.
     *
     * @param pathName String identifying the path to the desired resource.
     *
     * @return {@link URL} to containing the given path, null when not found.
     *
     *************************************************************************
     */
    public URL getUrl(String pathName)
    {
        URL result =
            (null == mLoader)
            ? ClassLoader.getSystemResource(pathName)
            : mLoader.getResource(pathName);
        return result;
        
    } /* getUrl */
}
