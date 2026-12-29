# Demo script (about 5 minutes)

Start everything before the interview and place one order, so nothing is cold.

| Step | Show | Say |
|---|---|---|
| 1 | README architecture diagram | "I moved an e-commerce monolith to services behind a gateway. Checkout runs as a saga over Kafka." |
| 2 | Shop: place an order, status page turns confirmed | "The browser sends only ids and quantities. The server looks up the price. The order is pending until stock and payment finish." |
| 3 | Zipkin: that order's trace | "One trace id crosses six services, including the Kafka hops, because I save the trace context in the outbox." |
| 4 | Kibana: search the trace id | "The same id finds the log lines in each service." |
| 5 | Grafana dashboard | "Request rate, errors, latency, breaker state and consumer lag." |
| 6 | `scripts\failure-demo.ps1` | "A declined payment cancels, a stopped consumer loses nothing, a stopped dependency fails fast and recovers." |
| 7 | README known limits | "This is what I would do before production." |

The failure demo takes a few minutes. Start it first and talk over it, or show its screenshot.

## Screenshots to keep (save in docs/screenshots)

| File | What it shows |
|---|---|
| 01-order-confirmed.png | The order status page |
| 02-zipkin-trace.png | The trace across six services |
| 03-kibana-trace.png | Discover, with service.name and message columns |
| 04-grafana.png | The full dashboard after a few orders |
| 05-failure-demo.png | The script output |
| 06-kubernetes-pods.png | `kubectl get pods` |

Before saving, check that no screenshot shows personal tabs, email or tokens. Crop to the application.
