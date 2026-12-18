\# Port register



Ports used by this project. Other local projects (the quiz system) already use 8080, 8081, 8090, 8761, 8765 and 1434, so avoid those.



| Component | Port |

|---|---|

| API Gateway | 8000 |

| auth-service | 8091 |

| product-service | 8092 |

| order-service | 8093 |

| inventory-service | 8094 |

| payment-service | 8095 |

| notification-service | 8096 |

| Legacy monolith (behind the gateway) | 8085 |

| Angular | 4200 |

| MySQL / Redis / Kafka (from the host) | 3307 / 6379 / 9092 |

| Zipkin / Prometheus / Grafana | 9411 / 9090 / 3000 |

| Elasticsearch / Kibana | 9200 / 5601 |

