@echo off
if not exist bin mkdir bin
dir /s /b src\*.java > sources.txt
javac -d bin @sources.txt && java -cp bin main.Main
del sources.txt
