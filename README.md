# Distributed Systems — Java

**Distributed computing · Computer Engineering · USC**

A collection of six academic projects covering network communication, remote execution, messaging, web services and autonomous agents.

## Projects

| Project | Technologies | Focus |
| --- | --- | --- |
| [Multicast Bingo](multicast-bingo/) | Java, UDP multicast | Networked game, broadcasting and client/server coordination |
| [Monte Carlo Pi](rmi-monte-carlo/) | Java RMI, threads | Parallel remote computation and result aggregation |
| [Peer-to-Peer Chat](p2p-chat/) | Java RMI, Swing | Remote interfaces, messaging, friend requests and client/server coordination |
| [Market Data Publish/Subscribe](rabbitmq-pubsub/) | RabbitMQ, AMQP, Selenium, Gradle | Event-driven distribution of IBEX 35 market information |
| [SOAP Web Services](soap-web-services/) | JAX-WS, Apache CXF, Gradle | Calculator and text analysis services |
| [Multi-Agent Auction](jade-agents/) | JADE, Java, Swing | Buyer/seller agents and auction interactions |

## Running the examples

Each directory is an independent project with its own README and source code. The multicast and Monte Carlo projects can be compiled with a JDK. RabbitMQ and SOAP use Gradle build files; JADE must be installed separately.

## Scope and verification

The multicast and Monte Carlo source archives compiled successfully with `javac` (deprecation warnings only). The other modules and distributed runtime behavior have not been tested for this portfolio export.

Original local user records, IDE metadata, compiled outputs, third-party libraries and unreviewed local resources are excluded. Use a local test network and fictional user data. These are academic exercises, not production-ready services.

**Technologies:** Java · Java RMI · UDP · RabbitMQ · SOAP · Apache CXF · Selenium · JADE · Swing · Gradle
