EventWise - Smart Student Event Budget Management System
Track 5: Business & Productivity | Backend: Java | Frontend: Java Swing

REQUIREMENTS: JDK 17 or newer (check with: javac -version)

HOW TO RUN
  Windows:    double-click run.bat   (or run it from a terminal in this folder)
  Mac/Linux:  ./run.sh

  Manual (from this folder):
    javac -d out src\*.java src\model\*.java src\exception\*.java src\service\*.java src\storage\*.java src\gui\*.java
    java -cp out Main

DATA FILES (data/ folder): events.txt, entries.txt, categories.txt
Console test of the backend only:  java -cp out BackendDemo

FEATURES
  Events          create / edit / delete events; click a row to make it the active event
  Expenses        record, edit, delete expenses by category (alert when budget gets worse)
  Income          record, edit, delete sponsorship / ticket sales / other income
  Budget Summary  allocated, income, expenses, remaining, usage bar, per-category limits
  AI Advisor      risk level + recommendations with amounts (rule-based decision support)

TIPS
  Amounts accept 1500, 1,500 or RM 1500.  Dates accept 5/1/2027 or 05/01/2027.
