# Overview

This is a collection/library of Java classes and such created to support application development.

This includes custom encryption tools, a custom LZW compression implementation, progress bar support improvements, additional java.util.function definitions, some useful GUI components and more.

It is being published under an open-source license to make it free to use.

----------------------------------------------------------------

# Manual build process: (bash syntax)
    Note that the release JAR file will run as the "test" application.

## Compile:
    `javac -d obj -Xlint:unchecked  -classpath obj  -sourcepath ../shared\;. src/*/*/*.java src/*/*/*/*.java`

## Add resources into build directory:
    `cp -v -r src/resources obj/`

## Create Library jar file:
    `jar -cfe flbMisc.jar -C obj .`

## Create Test-Application jar file:
    `jar -cfe flbMiscTest.jar flb.tests.TestDialogs -C obj .`

## Create JavaDoc documentation:
    `javadoc -quiet -tag todo -Xmaxwarns 6000 -d 'DOX' -overview local_tools/overview.html -sourcepath './src' -subpackages flb &>jd.log`

   Note that tag "todo" is a custom tag that requires a custom implementation.
   If you have an implementation called say "ToDoTaglet" in a "jdoc.jar" file
   then you can add the options:

   `-taglet ToDoTaglet -tagletpath jdoc.jar`

   after the "-quiet" option to access that implementation.

