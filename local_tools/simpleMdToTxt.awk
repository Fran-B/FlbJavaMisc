#! /usr/bin/awk -f

# Script to convert a simple markDown file into plain text.
#     File input from stdin with result sent to stdout.
#
# Only "heading" levels are currently supported.

# Usage:
#    cat ${srcFile} | awk -v "remPath=jd_removed.log" -f filterJavadocPrivate.awk > ${destFile}
#

BEGIN {
    #lvl = 0;
    lvlPfx = "";
    errCnt = 0;
    isDebug = 0;
    lineLimit = 78;
}
END {
    exit errCnt;
}

# publishes a "prefixed" line of text to stdout
function pubPfxOutput(msg ,    cnt, linePfx) {
    cnt = length(lvlPfx) + length(msg);
    if (msg == "")
    {
        print("");
    }
    else if (cnt <= lineLimit)
    {
        print (lvlPfx msg);
    }
    else
    {
        match(msg, /^ */);
        cnt = RLENGTH;
        if (2 < cnt)
        {
            # assume code line and print, with pfx, as-is
            print (lvlPfx msg);
        }
        else
        {
            if (0 < cnt)
            {
                linePfx = lvlPfx sprintf("%*s", cnt, "");
            }
            else
            {
                linePfx = lvlPfx;
            }
                ?;
            
        }
    }
}

# publishes information to stderr
function pubInfo(msg) {
    print (msg) > "/dev/stderr";
}

# publishes a debug message
function pubDebug(msg) {
    if (isDebug)
    {
        pubInfo("Debug: " msg);
    }
}

# publishes a warning msg
function pubWarn(msg) {
    pubInfo(" Warning: " msg);
}

# publishes a error msg
function pubError(msg) {
    ++errCnt;
    pubInfo(" Error: " msg);
}

# sets the "prefix" to use for output
function setPrefix(lvl) {
    if (0 >= lvl)
    {
        lvlPfx = "";
    }
    else
    {
        lvlPfx = sprintf("%*s", lvl*2, "");
    }
}

# ################
# Detect heading, output and set level
/^#+/ {
    pubDebug("hdr found");
    match($0, /^#+/);
    lvl = RLENGTH;
    c = match($0, /^#+ */);
    pc = RLENGTH;
    if (1 != c)
    {
        pubError("start=" c " in '"  $0  "'");
    }
    htext = substr($0, pc+1);
    setPrefix(lvl-1);
    pubPfxOutput(htext);
    setPrefix(lvl);

    pubDebug("header lvl=" lvl ", pc=" pc ", ht='" htext "' in " $0);
    #pubDebug("Early exit forced");
    #exit 1;
    next;
}

################################################################
# everything else
{
    #pubDebug("proc line");
    pubPfxOutput($0);
}
