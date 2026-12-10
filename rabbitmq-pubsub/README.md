# RabbitMQ publish/subscribe

Java publisher and subscriber application for IBEX 35 market information. Uses RabbitMQ/AMQP, Selenium, and Gradle. Start a local RabbitMQ broker, install a compatible browser and driver as required by the source, then run `Servidor` and `Cliente` as separate Java entry points using the Gradle dependencies. The external data source may change; live scraping and execution have not been verified. Local generated resources are excluded.
