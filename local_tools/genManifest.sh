#!/bin/bash
#
# Script to generate manifest information for a release of this Java repo.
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
Description: Library of miscellaneous Java objects and abstractions.
EOH
}
#
# git status -b --ignore-submodules
#
#
#

################################################################
# Start of main procedure
#
pubDescription

if [ "" != "$1" ]
then
    echo "Implementation-Version: $1"
fi
dateTime=$(date "+%Y-%m-%d %H:%M:%S")

echo ""
# Build-Info section
echo "Name: Build-Info"
echo "Build-Time: ${dateTime}"
echo "Compiler-Version: $(javac --version)"

echo "REPO-URL: $(git remote get-url origin)"
echo "REPO-BRANCH: $(git branch --show-current)"
echo "REPO-REV: $(git show -s --pretty=format:%H)"

exit $STS
