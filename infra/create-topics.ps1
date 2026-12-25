$topics = "order.created","inventory.reserved","inventory.failed","payment.succeeded","payment.failed","order.created.DLT"
foreach ($t in $topics) {
  docker exec fs-kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server localhost:29092 --create --if-not-exists --topic $t --partitions 3 --replication-factor 1
}
docker exec fs-kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server localhost:29092 --list
foreach ($t in "inventory.reserved.DLT","inventory.failed.DLT","payment.succeeded.DLT","payment.failed.DLT") { docker exec fs-kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server localhost:29092 --create --if-not-exists --topic $t --partitions 3 --replication-factor 1 }
