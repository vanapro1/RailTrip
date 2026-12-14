# Building RailTrip

Use PowerShell on Windows with Git and JDK 25 on PATH. The build uses a local Minecraft Java 26.3 installation with Fabric Loader 0.20.1 and its downloaded dependencies. It was tested with the Legacy Launcher directory layout. Minecraft and its libraries are not included.

From the repository root, supply the paths to the game JAR and library directory.

~~~powershell
.\build.ps1 -MinecraftJar 'D:\Minecraft\game\versions\Fabric 26.3\Fabric 26.3.jar' -Libraries 'D:\Minecraft\game\libraries'
~~~

The script compiles into a fresh build directory, runs the standalone route checks and packages RailTrip-1.6.1-local.jar. Archive timestamps can differ between builds. Do not install the local build alongside another copy.

Run the route checks independently with a JDK and no game files.

~~~powershell
javac -d build-tests src/Route.java
java -cp build-tests Check.java
~~~

## Проверка в игре

1. Создай отдельный мир с правом строительства. Поставь рельс и вагонетку, сядь и возьми компас.
2. Проверь прямую дорогу, спуск с горы и перекрытие короткой сухой ямы. Под рельсами должны оставаться редстоуновые блоки.
3. Открой Esc → RailTrip. Измени настройку, перезапусти игру и проверь её сохранение.
4. Проверь смену древесины ограды на границе биомов и расчистку деревьев у пути.
5. Убери компас и убедись, что новые участки больше не строятся.
