# Multicast bingo

A Java client/server bingo exercise using UDP multicast sockets. The server draws numbers and broadcasts them to participating clients; clients maintain a card and detect a win. Compile from this directory with `javac -encoding UTF-8 -d build src/*.java`; start `java -cp build Servidor`, then launch one or more `java -cp build Cliente` processes on a multicast-capable local network. The original multicast group and port are defined in the source. Runtime networking has not been tested for this export.
