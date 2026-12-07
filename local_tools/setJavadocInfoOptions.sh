#!/bin/bash
#
# Script to set Title and version options for JavaDoc
#
STS=0

################################################################
# Useful functions
#
################
# Function to check if exit status needs to change
function checkStatus
{
    if [ 0 != $1 ]
    then
        STS=$1
    fi
}

################
## Writes a given message to STDERR
function writeError
{
    echo "$1">&2
}

################
## Publishes an error status and optional message prefixed with "Error: "
## to STDERR
##   arg1 = integer status
##   arg2 = optional message
function pubError
{
    checkStatus $1
    if [ "" != "$2" ]
    then
        writeError "Error: $2"
    fi
}

################
## Publishes a message prefixed with "Warning: " to STDERR
##   Only first argument is unconditionally written with prefix.
function pubWarning
{
    writeError "Warning: $1"
}

################
## Publishes a javadoc option line to STDOUT
##   arg1 = option string '-' prefix required
##   arg2 = option value.  This will be single-quoted to embedded spaces.
function pubDocOptionLine
{
    if [ "" != "$2" ]
    then
        echo "$1 '$2'"
    else
        echo "$1"
    fi
}

function createOptionText
{
    local pfx="$1"
    local valStr="$2"
    local optText="?"

    #writeError "cot-val='${valStr}'"
    if [ "" != "${enableDebug}" ]
    then
        optText="${pfx}: ${valStr}"
    else
        optText="${valStr}"
    fi
    echo "${optText}"
}

################
## Creates and publishes a javadoc "text" option
##   arg1 = option string '-' prefix required
##   arg2 = option value.  This will be single-quoted to embedded spaces.
##   arg3 = option value.  This will be prefixed with arg2 when enableDebug
function pubTextOption
{
    local option="$1"
    local pfx="$2"
    local valStr="$3"
    local optText=$(createOptionText "${pfx}" "${valStr}")

    pubDocOptionLine "${option}" "${optText}"
}

################
## Creates and publishes a javadoc "text" option
##   arg1 = option string '-' prefix required
##   arg2 = option value.  This will be single-quoted to embedded spaces.
##   arg3 = option value.  This will be prefixed with arg2 when enableDebug
function pubHtmlOption
{
    local option="$1"
    local pfx="$2"
    local valStr="$3"
    local optText=$(createOptionText "${pfx}" "${valStr}")

    pubDocOptionLine "${option}" "<b>${optText}</b>"
}


################
## Provide help info
function giveHelp
{
cat >&2 <<EOH
    Usage: $0 [options] idString [[version] [versionTagPfx]]

    Script to provide Title and version options for JavaDoc generation.
    Options are written to STDOUT to allow capture in a file that can be to
    the javadoc call prefixed with '@'.

    When called with no arguments, nothing will be output; extra arguments
    are reported as warnings to STDERR then ignored.

    Arguments:
        idString        Identifying string for the entity bein produced.
        version         Version for the entity being produced.
        versionTagPfx   Prefix to apply to 'version' to use as a tag.
                        Default -s '${defaultVerTagPfx}'.

    Options:
        -h      Prints this help information to STDERR and exits immediately.
        -?      Same as -h
        -help   Same as -h
        -dbg    Enable "debugging" prefixes.
        -a      Enable '-author' option.
                Includes '@author' text in generated documentation.
        -v      Enable '-version' option.
                Includes '@version' text in generated documentation.
        -b      Enable '-bottom' option.
        -hdr    Enable '-header' option.
        -t      Enable '-top' option.
        -do     Disable '-overview' option; automatically disabled when file is missing.
        -dt     Enable '-doctitle' option; appears above overview in main index.
        -wt     Enable '-windowtitle' option.
        -o file Set overview file. Default is '${defaultOverviewFile}'

    Processing:
        If 'version' was specified:
            verId="version "+version
            verTag=versionTagPfx+version
         else
            verId=""
            verTag="
        endIf
        basicIdStr=idString+' '+verId
        htmlIdStr="<b>"+basicIdStr+"</b>"
        windowTitle=idString+" Documentation "+verTag

        The "htmlIdStr" is used for bottom, header, and top
        The "basicIdStr" is used for doctitle

        When "debugging" is enabled the content string for each enabled
        option is prefixed with a string containing the first letter of each
        word in the option followed by a colon ':' and a space.

    Warning:
        Although you can technically set the idString to "" and then provide
        a version, that will cause the version to be interpreted as the
        idString.  However, using " " for the idString will solve that, That
        space will still be output in place of the idString so you may not
        get what you expect in some cases.

    Returns zero upon success or non-zero when help is requested or an error
    is reported.

EOH
}

################################################################
# Start of main procedure
#
defaultOverviewFile="local_tools/overview.html"
defaultVerTagPfx="v"

overviewFile="${defaultOverviewFile}"
verTagPfx="${defaultVerTagPfx}"
version=""
idString=""
enableAuthor=""
enableVersion=""
enableBottom=""
enableHeader=""
enableTop=""
enableDocTitle=""
enableWinTitle=""
disableOverview=""
enableDebug=""

## Process arguments and options
while [ $# -ge 1 ]
do
    #echo "  c=$# arg='$1'"
    case $1 in
        -[h?] | -help)
            giveHelp
            exit 1
            ;;
        -dbg)
            enableDebug="$1"
            ;;
        -a*)
            enableAuthor="$1"
            ;;
        -v*)
            enableVersion="$1"
            ;;
        -b)
            enableBottom="$1"
            ;;
        -hdr)
            enableHeader="$1"
            ;;
        -t)
            enableTop="$1"
            ;;
        -do)
            disableOverview="$1"
            ;;
        -dt)
            enableDocTitle="$1"
            ;;
        -wt)
            enableWinTitle="$1"
            ;;
        -o)
            shift
            overviewFile="$1"
            ;;
        -*)
            pubError 1 "Unknown option '$1'."
            ;;
        *)
            if [ "" == "${idString}" ]
            then
                idString="$1"
            elif [ "" == "${version}" ]
            then
                version="$1"
            elif [ "" == "${verTagPfx}" ]
            then
                verTagPfx="$1"
            else
                pubWarning "Ignoring unexpected argument '$1'"
            fi
            ;;
    esac
    shift
done

verId=""
verTag=""

if [ "" != "${version}" ] && [ " " != "${version}" ]
then
    verId="version ${version}"
    verTag="${verTagPfx}${version}"
fi
if [ "" != "${verId}" ]
then
    baseIdStr="${idString} ${verId}"
else
    baseIdStr="${idString}"
fi
#writeError "baseIdStr='${baseIdStr}'"
if [ "" != "${enableAuthor}" ]
then
    pubDocOptionLine "-author"
fi
if [ "" != "${enableVersion}" ]
then
    pubDocOptionLine "-version"
fi
if [ "" != "${enableBottom}" ]
then
    pubHtmlOption "-bottom" "B" "${baseIdStr}"
fi
if [ "" != "${enableHeader}" ]
then
    pubHtmlOption "-header" "H" "${baseIdStr}"
fi
if [ "" != "${enableTop}" ]
then
    pubHtmlOption "-top" "T" "${baseIdStr}"
fi
if [ "" != "${enableDocTitle}" ]
then
    pubTextOption "-doctitle" "Dt" "${baseIdStr}"
fi
if [ "" != "${enableWinTitle}" ]
then
    pubTextOption "-windowtitle" "wt" "${idString} Documentation ${verTag}"
fi
if [ "" == "${disableOverview}" ]
then
    if [ -e "${overviewFile}" ]
    then
        pubDocOptionLine "-overview" "${overviewFile}"
    else
        pubWarning "Overview auto-disabled; missing file '${overviewFile}'"
    fi
fi

exit $STS
