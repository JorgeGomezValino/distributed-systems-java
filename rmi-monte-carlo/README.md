# Distributed Monte Carlo estimation of pi

A Java RMI exercise that distributes a Monte Carlo experiment across remote servers. A remote interface and implementation expose the computation; the client uses threads to partition work across available servers and aggregate results. Compile with `javac -encoding UTF-8 -d build src/*.java`, run `java -cp build Servidor` on the chosen hosts and then `java -cp build Cliente`, following the original connection and experiment prompts. Network execution has not been tested for this export.
