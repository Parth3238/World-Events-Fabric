@echo off
setlocal
set DIR=%~dp0
if defined JAVA_HOME (
  for /f "delims=" %%i in ("%JAVA_HOME%") do set "JAVA_HOME=%%~i"
  set "JAVA_EXE=%JAVA_HOME%\bin\java.exe"
) else (
  for /f "delims=" %%i in ('where java.exe 2^>nul') do set "JAVA_EXE=%%i"
)
if not defined JAVA_EXE (
  echo ERROR: JAVA_HOME is not set and no java executable could be found in PATH.
  exit /b 1
)
if not exist "%JAVA_EXE%" (
  echo ERROR: JAVA_HOME is set to an invalid directory: %JAVA_HOME%
  exit /b 1
)
set "WRAPPER_JAR=%DIR%gradle\wrapper\gradle-wrapper.jar"
if not exist "%WRAPPER_JAR%" (
  echo ERROR: Gradle wrapper jar not found at %WRAPPER_JAR%
  exit /b 1
)
"%JAVA_EXE%" -classpath "%WRAPPER_JAR%" org.gradle.wrapper.GradleWrapperMain %*
endlocal







