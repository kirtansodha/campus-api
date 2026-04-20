# Smart Campus REST API — 5COSC022W Coursework

A JAX-RS RESTful API built with Jersey on Apache Tomcat for managing campus rooms, sensors, and sensor readings.

## API Design Overview

This API manages three resources — Rooms, Sensors, and Readings — at `/api/v1`. Readings are exposed as a sub-resource of Sensors through a sub-resource locator. All errors follow a standard JSON format with `errorMessage`, `errorCode`, and `documentation` fields, produced by custom exception mappers. A logging filter records every incoming request and outgoing response.

## How to Build and Run

1. Clone the repository: `git clone https://github.com/kirtansodha/campus-api.git`
2. Open the project in NetBeans (or any Maven-compatible IDE)
3. Ensure Apache Tomcat 9 is configured as the server
4. Right-click the project → **Clean and Build**
5. Right-click the project → **Run** (deploys to Tomcat)
6. API is available at: `http://localhost:8080/campus-api/api/v1`

## Sample curl Commands

### Get API Discovery Info
```bash
curl -X GET http://localhost:8080/campus-api/api/v1/
```

### Create a Room
```bash
curl -X POST http://localhost:8080/campus-api/api/v1/rooms \
  -H "Content-Type: application/json" \
  -d '{"name":"Lab A101","location":"Building A, Floor 1","capacity":30}'
```

### Get All Sensors Filtered by Type
```bash
curl -X GET "http://localhost:8080/campus-api/api/v1/sensors?type=temperature"
```

### Create a Sensor
```bash
curl -X POST http://localhost:8080/campus-api/api/v1/sensors \
  -H "Content-Type: application/json" \
  -d '{"roomId":1,"type":"temperature","unit":"Celsius","status":"active"}'
```

### Post a Sensor Reading
```bash
curl -X POST http://localhost:8080/campus-api/api/v1/sensors/2/readings \
  -H "Content-Type: application/json" \
  -d '{"value":23.5,"unit":"Celsius","timestamp":"2026-04-20T10:00:00"}'
```

### Attempt to Delete a Room with Active Sensors (409 Conflict)
```bash
curl -X DELETE http://localhost:8080/campus-api/api/v1/rooms/1
```

### Attempt to Create a Sensor for a Non-existent Room (422)
```bash
curl -X POST http://localhost:8080/campus-api/api/v1/sensors \
  -H "Content-Type: application/json" \
  -d '{"roomId":999,"type":"CO2","unit":"PPM","status":"active"}'
```

---

## Report — Answers to Coursework Questions

### Part 1.1 — JAX-RS Resource Lifecycle

For each incoming HTTP request, JAX-RS by default creates a new instance of each resource class. This is known as the per-request lifecycle. While this approach is thread-safe for instance variables since each request receives its own object, it introduces a significant challenge when using shared in-memory data structures such as ArrayList or HashMap.

In this implementation, the data store (CampusDataStore) uses static collections shared across all resource instances. Because multiple requests can arrive concurrently, simultaneous read and write operations on these static lists could result in race conditions or data corruption. For example, two concurrent POST requests could both read the same maxId value and create entries with duplicate IDs. To mitigate this, the static lists could be wrapped using Collections.synchronizedList() or replaced with thread-safe alternatives such as CopyOnWriteArrayList, and an AtomicInteger could be used for ID generation to make it thread-safe.

### Part 1.2 — HATEOAS and Hypermedia

Because it makes an API self-describing and navigable, HATEOAS (Hypermedia as the Engine of Application State) is regarded as a defining feature of advanced RESTful architecture. Each response contains links to relevant resources and accessible actions, enabling clients to dynamically determine what they can do next, rather than requiring prior knowledge of available endpoints.

Compared to static documentation, this greatly benefits client developers. As the API evolves, static documents become outdated, necessitating manual client updates. HATEOAS reduces tight coupling between client and server by enabling a client to follow links embedded in responses — for example, a room response may include a link directly to its sensors. This means the server can change its URL structure without affecting existing clients, as long as the link relations remain consistent.

### Part 2.1 — Returning IDs vs Full Objects

Returning only IDs significantly reduces the size of the response payload when returning a list of rooms. Because each response carries minimal data, this is advantageous in high-traffic environments where bandwidth is limited. However, it places the burden on the client, which must make additional requests to retrieve the full details of each room, increasing the total number of HTTP round trips.

For use cases where the client requires complete data, returning full room objects reduces client-side complexity and latency by providing all information in a single response. When listing hundreds or thousands of rooms, the trade-off is a larger payload, which can be costly. Supporting both approaches is a common practical solution — a lightweight list endpoint returning IDs or summaries, and a detail endpoint returning the full object for a specific resource.

### Part 2.2 — Idempotency of DELETE

In this implementation, the DELETE operation is idempotent. When a request is made more than once, it produces the same server state — this is known as idempotency. If a client sends DELETE /api/v1/rooms/5 and the room is successfully deleted, a second identical request will return a 404 Not Found as the room no longer exists — the server state remains unchanged.

This satisfies the REST idempotency contract for DELETE. It is important to note that idempotency only requires the same final state, not the same response code. The first request returns 204 No Content upon success, while subsequent requests return 404 Not Found — but in both cases, the room remains absent from the system, confirming idempotent behaviour.

### Part 3.1 — @Consumes and Media Type Mismatch

The @Consumes(MediaType.APPLICATION_JSON) annotation informs the JAX-RS runtime that a method will only accept requests with a Content-Type: application/json header. Before the request even reaches the method body, the JAX-RS framework will automatically reject it if a client submits data in a different format, such as text/plain or application/xml.

The client receives an HTTP 415 Unsupported Media Type response from the runtime. Jersey enforces this during request matching by scanning its registered MessageBodyReaders for one that supports the incoming Content-Type, and when no compatible reader is found, the framework rejects the request before the resource method runs. This is fully managed by the framework without the need for any custom code, acting as a first line of defence against malformed or unexpected input.

### Part 3.2 — @QueryParam vs Path-Based Filtering

For a number of reasons, using @QueryParam for filtering (e.g., GET /api/v1/sensors?type=temperature) is considered superior to embedding the filter value in the URL path (e.g., /api/v1/sensors/type/temperature). While path segments are intended to identify a specific resource, query parameters are semantically designed for optional, variable filtering criteria on a collection.

Multiple filters can be naturally combined using query parameters (e.g., ?type=temperature&status=ACTIVE) without requiring modifications to the URL structure. A path-based approach would make the API harder to maintain as each combination of filters would require a new route. Additionally, GET /api/v1/sensors still returns all sensors cleanly when no filter is supplied — the query parameter is simply absent.

### Part 4.1 — Sub-Resource Locator Pattern

By giving dedicated classes responsibility for nested resources, the Sub-Resource Locator pattern enhances API architecture. Rather than defining every possible nested path inside a single large controller, a method annotated without an HTTP verb returns an instance of a separate SensorReadingResource class. The JAX-RS runtime then delegates further routing to that class.

Large APIs are much simpler to manage thanks to this separation of concerns. SensorResource handles sensor-level operations, while SensorReadingResource handles reading-level operations — each resource class has a single, clearly defined responsibility. As the API grows, new sub-resources can be added without modifying existing classes, which reduces the risk of introducing bugs and makes unit testing straightforward.

### Part 5.2 — HTTP 422 vs 404 for Missing roomId

Semantically, HTTP 404 Not Found is intended for cases where the requested URL or resource does not exist. When a client submits a valid POST /api/v1/sensors request with a well-formed JSON body, the request URL itself is perfectly valid — however, the payload contains a roomId that references a non-existent room.

HTTP 422 Unprocessable Entity is more semantically accurate because it indicates that the server recognised the request format and content type but was unable to process the instructions within the body due to a semantic error. The endpoint exists and the JSON is valid, but the referenced entity within the payload cannot be resolved. Using 422 makes this distinction clear to clients, helping them understand they need to correct the data in their request body rather than the URL they are calling.

### Part 5.4 — Cybersecurity Risks of Exposing Stack Traces

Exposing raw Java stack traces to external API consumers presents serious cybersecurity risks. A stack trace reveals the internal structure of the application — including package names, class names, method names, and line numbers. An attacker can use this information to map out the codebase, identify which frameworks and libraries are in use, and target known vulnerabilities in specific versions of those dependencies. For example, knowing the exact Jersey or Jackson version used allows an attacker to look up known CVEs for that version and exploit them.

Stack traces can also reveal the technology stack and server configuration, such as the type and version of the application server, which narrows the attack surface for an adversary. SQL fragments or file system paths may also appear in exception messages, leaking data-model information useful for SQL injection or path-traversal attacks. By intercepting all unhandled exceptions using a global ExceptionMapper and returning a generic 500 Internal Server Error with a safe JSON message, the API prevents any internal implementation details from leaking to external consumers.

### Part 5.5 — JAX-RS Filters vs Manual Logging

For cross-cutting concerns like logging, using JAX-RS filters is far superior to manually adding Logger.info() statements to every resource method. Filters implement a separation of concerns — logging is an infrastructural concern unrelated to the business logic of creating a room or posting a sensor reading.

Every request and response is automatically logged without touching any resource class, thanks to a single filter class implementing both ContainerRequestFilter and ContainerResponseFilter. Filters also catch every request, including ones that throw exceptions before reaching the method body — manual Logger.info() calls would miss these. If logging requirements change, the change is made in one place rather than across numerous methods. This makes the codebase simpler to maintain and audit while adhering to the DRY (Don't Repeat Yourself) principle.