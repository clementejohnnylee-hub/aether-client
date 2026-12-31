#!/bin/sh
# Compiles and tests the core. Needs only a JDK 21.
set -e
cd "$(dirname "$0")"
out=$(mktemp -d)
javac -Xlint:all -Werror --release 21 -d "$out" src/aether/core/*.java test/aether/core/*.java
java -cp "$out" aether.core.CoreTest
