#!/bin/bash
#
# Script to generate ReadMe information for a release of this Java repo.
#
# Only argument is release version identifier that is optional.
#
# Information is written to STDOUT.
#
STS=0

################################################################
# Useful functions
#
################
# Function to output the 
function pubDescription
{
cat <<EOH
Library of miscellaneous Java objects and abstractions.

EOH
}


################################################################
# Start of main procedure
#
pubDescription

if [ "" != "$1" ]
then
    echo "Release version: $1"
fi
dateTime=$(date "+%Y-%m-%d %H:%M:%S")
echo "Built on ${dateTime} using $(javac --version)"

exit $STS
