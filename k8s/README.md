# Running on minikube

Run from the repository root. These are local development passwords only.

1. minikube start --driver=docker --cpus=4 --memory=6000
2. Build the images with Compose, tag each service fashion-store/<service>:day9
   and load it with: minikube image load
   Also load mysql:8.4, redis:7.4-alpine and apache/kafka:3.9.0
3. kubectl apply -f k8s/namespace.yaml
   kubectl config set-context --current --namespace=fashion-store
4. Secrets and the database setup script:
   kubectl create secret generic mysql-root --from-literal=MYSQL_ROOT_PASSWORD=root
   kubectl create configmap mysql-init --from-file=01-schemas.sql=infra/seed/schemas.sql
   For auth, product, order, inventory, payment and notification:
   kubectl create secret generic <name>-service-db --from-literal=DB_PASSWORD=<name>_pass
5. kubectl apply -f k8s/infra.yaml   (wait for MySQL and Kafka)
6. Make sure the six service databases and users exist (the values are in
   infra/docker-compose.yml), load product and user data, and create the Kafka
   topics, including the .DLT topics
7. kubectl apply -f k8s/config.yaml -f k8s/config-saga.yaml
   kubectl apply -f k8s/apps.yaml -f k8s/saga.yaml
8. Load stock after inventory-service has started: infra/seed/stock-seed.sql
9. kubectl port-forward svc/api-gateway 8000:8000
