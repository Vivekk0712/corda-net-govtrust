@echo off
set JAVA_EXE="C:\Program Files\Java\jdk-17\bin\java.exe"

echo Starting Notary...
start "Notary" cmd /K "cd build\nodes\Notary && %JAVA_EXE% -jar corda.jar"

echo Starting Treasury...
start "Treasury" cmd /K "cd build\nodes\Treasury && %JAVA_EXE% -jar corda.jar"

echo Starting Vendor...
start "Vendor" cmd /K "cd build\nodes\Vendor && %JAVA_EXE% -jar corda.jar"

echo Starting Auditor...
start "Auditor" cmd /K "cd build\nodes\Auditor && %JAVA_EXE% -jar corda.jar"

echo All nodes started.
