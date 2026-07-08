#!/usr/bin/env sh

###############################################################################
# Gradle wrapper startup script for UN*X
###############################################################################

DEFAULT_JVM_OPTS="-Xmx64m"
APPEND_DEFAULT_JVM_OPTS=true
JAVA_HOME=${JAVA_HOME:-}
if [ -n "$JAVA_HOME" ] && [ -x "$JAVA_HOME/bin/java" ] ; then
    JAVACMD="$JAVA_HOME/bin/java"
else
    JAVACMD="java"
fi
if [ ! -x "$JAVACMD" ] ; then
  echo "ERROR: Could not find java executable. Please set JAVA_HOME to a JDK installation."
  exit 1
fi

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd -P)"
WRAPPER_JAR="$SCRIPT_DIR/gradle/wrapper/gradle-wrapper.jar"
if [ ! -f "$WRAPPER_JAR" ] ; then
  echo "ERROR: Gradle wrapper jar not found at $WRAPPER_JAR"
  exit 1
fi

exec "$JAVACMD" $DEFAULT_JVM_OPTS -jar "$WRAPPER_JAR" "$@"
