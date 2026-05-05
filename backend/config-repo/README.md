This directory acts as the native filesystem backend for Spring Cloud Config Server.

Place per-service configuration files here, e.g.:
- api-gateway.yml
- discovery-server.yml
- user-service.yml
- product-service.yml
- order-service.yml
- payment-service.yml

The Config Server is configured to read from `file:/config-repo` when run via Docker.


