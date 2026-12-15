# Source snapshot

The src folder contains generator templates based on 1.6.1. The [source archive](https://github.com/vanapro1/RailTrip/releases/download/v1.7.0/RailTrip-1.7.0-source.zip) contains generated Java sources in `multi/<version>/src`. Selector.java chooses the appropriate mixins at runtime. The two JSON files under src/ are taken from the packaged mod.

Build tools used on Windows were JDK 25, Python 3, Fabric Loader 0.20.1, Sponge Mixin 0.8.7, ASM 9.10.1 and Tiny Remapper 0.10.4 with Mapping-IO. Game files, mapping data and third-party libraries are excluded. Scripts assume a prepared development workspace and do not install dependencies.

Place Tiny Remapper at tr.jar and write the semicolon-separated dependency classpath to multi/cp.txt. Use per-version client.jar files. For releases before 26.1, prepare named.jar and all.tiny in each version directory using Mojang mappings and Fabric intermediary names. MapGen.java converts mappings.txt and inter.jar. For 1.14 to 1.14.3 and 1.16.2 see earlymap.py for the intermediate conversion. Run commands from multi using a clean workspace.

    javac -proc:none --release 16 -cp <dependency-classpath> -d shared Selector.java
    python gen.py remap
    python pack.py

Verify all 49 builds before using the package. The generator and templates contain AI-generated code.
