# Smart Campus REST API — 5COSC022W Coursework

A JAX-RS RESTful API built with Jersey on Apache Tomcat for managing campus rooms, sensors, and sensor readings.

## How to Build and Run

1. Clone the repository: `git clone https://github.com/kirtansodha/campus-api.git`
2. Open the project in NetBeans (or any Maven-compatible IDE)
3. Ensure Apache Tomcat 9 is configured as the server
4. Right-click the project → **Clean and Build**
5. Right-click the project → **Run** (deploys to Tomcat)
6. API is available at: `http://localhost:8080/campus-api/api/v1`

## Sample curl Commands

### Get API Discovery Info
\`\`\`bash
curl -X GET http://localhost:8080/campus-api/api/v1/info
\`\`\`

### Create a Room
\`\`\`bash
curl -X POST http://localhost:8080/campus-api/api/v1/rooms \
  -H "Content-Type: application/json" \
  -d '{"name":"Lab A101","location":"Building A, Floor 1","capacity":30}'
\`\`\`

### Get All Sensors Filtered by Type
\`\`\`bash
curl -X GET "http://localhost:8080/campus-api/api/v1/sensors?type=temperature"
\`\`\`

### Post a Sensor Reading
\`\`\`bash
curl -X POST http://localhost:8080/campus-api/api/v1/sensors/1/readings \
  -H "Content-Type: application/json" \
  -d '{"value":23.5,"unit":"Celsius"}'
\`\`\`

### Attempt to Delete a Room with Active Sensors (409 Conflict)
\`\`\`bash
curl -X DELETE http://localhost:8080/campus-api/api/v1/rooms/1
\`\`\`

---

## Report — Answers to Coursework Questions

### Part 1.1 — JAX-RS Resource Lifecycle

By default, JAX-RS creates a new instance of each resource class for every incoming HTTP request. This is known as the per-request lifecycle. While this approach is thread-safe for instance variables since each request gets its own object, it introduces a significant challenge when using shared in-memory data structures such as ArrayList or HashMap.

In this implementation, the data store (CampusDataStore) uses static collections shared across all resource instances. Because multiple requests can arrive concurrently, simultaneous read and write operations on these static lists could result in race conditions or data corruption. To mitigate this, the static lists could be wrapped using Collections.synchronizedList() or replaced with thread-safe alternatives such as CopyOnWriteArrayList. This ensures that even though each resource class is instantiated per request, the underlying shared data remains consistent across concurrent interactions.

### Part 1.2 — HATEOAS and Hypermedia

HATEOAS (Hypermedia as the Engine of Application State) is considered a hallmark of advanced RESTful design because it makes an API self-describing and navigable. Rather than requiring a client to have prior knowledge of available endpoints, each response includes links to related resources and available actions, allowing clients to dynamically discover what they can do next.

This benefits client developers significantly compared to static documentation. Static docs become outdated as the API evolves, forcing clients to be updated manually. With HATEOAS, a client can follow links embedded in responses — for example, a room response might include a link directly to its sensors — reducing tight coupling between client and server. This means the server can evolve its URL structure without breaking existing clients, as long as the link relations remain consistent.

### Part 2.1 — Returning IDs vs Full Objects

When returning a list of rooms, returning only IDs reduces the size of the response payload significantly. This is beneficial in high-traffic environments where bandwidth is limited, as each response contains minimal data. However, it places the burden on the client, which must then make additional requests to retrieve the full details of each room it is interested in, increasing the total number of HTTP round trips.

Returning full room objects provides all information in a single response, which reduces client-side complexity and latency for use cases where the client needs complete data. The trade-off is a larger payload, which can be costly when listing hundreds or thousands of rooms. A common practical solution is to support both approaches — a lightweight list endpoint returning IDs or summaries, and a detail endpoint returning the full object for a specific resource.

### Part 2.2 — Idempotency of DELETE

The DELETE operation is idempotent in this implementation. Idempotency means that making the same request multiple times produces the same server state as making it once. If a client sends DELETE /api/v1/rooms/5 and the room is successfully deleted, a second identical request will return a 404 Not Found because the room no longer exists — the server state does not change further.

This satisfies the REST idempotency contract for DELETE. It is worth noting that idempotency does not require the same response code each time, only the same resulting state. The first request returns 204 No Content on success, while subsequent requests return 404 Not Found — but in both cases, the room remains absent from the system, confirming idempotent behaviour.

### Part 3.1 — @Consumes and Media Type Mismatch

The @Consumes(MediaType.APPLICATION_JSON) annotation tells the JAX-RS runtime that a method only accepts requests with a Content-Type: application/json header. If a client sends data in a different format such as text/plain or application/xml, the JAX-RS framework will automatically reject the request before it even reaches the method body.

The runtime returns an HTTP 415 Unsupported Media Type response to the client. This is handled entirely by the framework without any custom code, acting as a first line of defence against malformed or unexpected input. It ensures that only properly formatted JSON reaches the deserialization layer, preventing errors caused by attempting to parse incompatible formats.

### Part 3.2 — @QueryParam vs Path-Based Filtering

Using @QueryParam for filtering (e.g., GET /api/v1/sensors?type=temperature) is considered superior to embedding the filter value in the URL path (e.g., /api/v1/sensors/type/temperature) for several reasons. Query parameters are semantically designed for optional, variable filtering criteria on a collection, whereas path segments are intended to identify a specific resource.

With query parameters, multiple filters can be combined naturally (e.g., ?type=temperature&status=ACTIVE) without requiring changes to the URL structure. A path-based approach would require a new route for every combination of filters, making the API harder to maintain. Furthermore, when no filter is provided, GET /api/v1/sensors still works cleanly to return all sensors — the query parameter is simply absent.

### Part 4.1 — Sub-Resource Locator Pattern

The Sub-Resource Locator pattern improves API design by delegating responsibility for nested resources to dedicated classes. Rather than defining every possible nested path inside a single large controller, a method annotated without an HTTP verb returns an instance of a separate SensorReadingResource class. The JAX-RS runtime then delegates further routing to that class.

This separation of concerns makes large APIs significantly easier to manage. Each resource class has a single, well-defined responsibility — SensorResource handles sensor-level operations, while SensorReadingResource handles reading-level operations. As the API grows, new sub-resources can be added without modifying existing classes, reducing the risk of introducing bugs and making unit testing straightforward.

### Part 5.2 — HTTP 422 vs 404 for Missing roomId

HTTP 404 Not Found is semantically intended for situations where the requested URL or resource does not exist. When a client sends a valid POST /api/v1/sensors request with a well-formed JSON body but includes a roomId that references a non-existent room, the request URL itself is perfectly valid — it is the data inside the payload that is problematic.

HTTP 422 Unprocessable Entity is more semantically accurate because it indicates that the server understood the request format and content type, but was unable to process the instructions contained within the body due to a semantic error. The JSON is valid, the endpoint exists, but the referenced entity within the payload cannot be resolved. Using 422 communicates this distinction clearly to clients.

### Part 5.4 — Cybersecurity Risks of Exposing Stack Traces

Exposing raw Java stack traces to external API consumers presents significant cybersecurity risks. A stack trace reveals the internal structure of the application — including package names, class names, method names, and line numbers. An attacker can use this information to map out the codebase, identify the frameworks and libraries in use, and target known vulnerabilities in specific versions of those dependencies.

Stack traces can also expose the technology stack and server configuration, such as the application server type and version, which narrows the attack surface for an adversary. By intercepting all unhandled exceptions with a global ExceptionMapper and returning a generic 500 Internal Server Error with a safe JSON message, the API prevents any internal implementation details from leaking to external consumers.

### Part 5.5 — JAX-RS Filters vs Manual Logging

Using JAX-RS filters for cross-cutting concerns like logging is far superior to manually inserting Logger.info() statements inside every resource method. Filters implement a separation of concerns — logging is an infrastructural concern that has nothing to do with the business logic of creating a room or posting a sensor reading.

With a single filter class implementing both ContainerRequestFilter and ContainerResponseFilter, every request and response is automatically logged without touching any resource class. If logging requirements change, the change is made in one place rather than across dozens of methods. This follows the DRY (Don't Repeat Yourself) principle and makes the codebase significantly easier to maintain and audit.
