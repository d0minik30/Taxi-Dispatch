Taxi Dispatch System - OOP Miniproject
Marcu Dominik, group 30423

REQUIREMENTS
Java 27 or newer (the jar was compiled with JDK 27 in IntelliJ IDEA).

RUN THE APPLICATION
Double-click "Taxi Dispatch.jar", or open a terminal in its folder and run:
    java -jar "Taxi Dispatch.jar"

The fleet is saved with File > Save as fleet.txt, in the folder the program
is started from. If that file exists, it is loaded at start. Otherwise the
demo fleet (T1 to T5) is used.

OPEN AND RUN IN INTELLIJ IDEA
1. File > Open and choose the "Taxi Dispatch" folder.
2. Run src/Main.java (main class: Main).

RUN THE UNIT TESTS
The tests are in the "test" folder and use JUnit 5 (jars in the "lib" folder;
junit-jupiter-params is left out of the zip because of the 2 MB upload limit,
the tests do not need it).
Right-click the "test" folder > Run 'All Tests'. 24 tests should pass.

BUILD THE JAR
1. File > Project Structure > Artifacts > + > JAR > From modules with dependencies,
   main class Main (already set up in this project).
2. Build > Build Artifacts > Taxi Dispatch:jar > Build.
3. The jar is created in out/artifacts/Taxi_Dispatch_jar/.

PROJECT STRUCTURE
src/model      Location, Taxi and its subclasses, RideRequest, Ride, TaxiFactory
src/dispatch   Dispatcher, the dispatch strategies, the exceptions
src/storage    FleetFile (save and load the fleet)
src/gui        MainWindow, NewRequestDialog
test/          JUnit tests for Taxi, the strategies, Dispatcher and FleetFile
diagrams/      UML diagrams (in the submitted zip: the "UML Class Diagram" folder)
