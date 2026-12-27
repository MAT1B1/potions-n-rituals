#!/usr/bin/env bash
# Compile le plugin contre l'IntelliJ installé et produit pixel-editor.jar.
set -e
cd "$(dirname "$0")"
IDEA="${IDEA:-$(ls -d "/c/Program Files/JetBrains/IntelliJ IDEA"* | tail -1)}"
JAVA_HOME="${JAVA_HOME:-/c/Users/$USERNAME/.jdks/ms-25.0.4.1}"
rm -rf out && mkdir out
"$JAVA_HOME/bin/javac" --release 25 -encoding UTF-8 -proc:none \
  -cp "$(cygpath -w "$IDEA/lib")\\*;$(cygpath -w "$IDEA/lib/modules")\\*" -d out src/pixeleditor/*.java
"$JAVA_HOME/bin/jar" --create --file pixel-editor.jar -C out . -C resources .
rm -rf out
echo "OK : $(pwd)/pixel-editor.jar"
