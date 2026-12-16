#!/bin/bash
set -xe
time javac -d classes src/tests/*.java src/*.java src/creals/*.java src/calculator2/*.java 
cd classes
java tests.Add

