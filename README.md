# Fashion Store Microservices

Migrating a Spring Boot + Angular monolith to microservices.
The original application is kept in `legacy-monolith/` for reference.

## Target architecture
API Gateway, Auth, Product, Order, Inventory, Payment and Notification services,
using Redis, a Kafka Saga, Zipkin, Prometheus, Grafana, ELK and Kubernetes.

## Run locally
1. `docker compose -f infra/docker-compose.yml up -d`
2. In `legacy-monolith/backend/ecommerce`: `.\mvnw spring-boot:run`
3. In `legacy-monolith/frontend/ecommerce`: `npm.cmd ci`, then `npm.cmd start`
4. First run only, after the backend has created the tables:
   `Get-Content infra/seed/seed.sql | docker exec -i fs-mysql mysql -uroot -proot ecommerce-db`