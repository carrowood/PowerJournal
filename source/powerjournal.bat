REM This is a test comment added to test SVN's commit email hook - delete me
@echo off
cls
echo This method of running PowerJournal is intended for users that compiled
echo the software from source code.
echo This will only work after you have correctly compiled the software.
echo See the INSTALL file in the documentation directory.
java -cp ..\Build\Jar\PowerJournal.jar;..\lib\skinlf.jar;..\lib\mm.mysql-2.0.4-bin.jar;..\lib\hsqldb.jar;..\lib\jdbc2_0-stdext.jar;..\lib\jce1_2_1.jar;..\lib\sunjce_provider.jar com.cybertivity.powerjournal.MainController
