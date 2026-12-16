<p align="center"><img src="docs/assets/banner.png" alt="clojure-clack: A Clojure web stack on Ring and Jetty for building JSON APIs" width="880"></p>
<p align="center"><strong>A Clojure web stack on Ring and Jetty for building JSON APIs</strong></p>
<p align="center"><a href="https://github.com/conao3/clojure-clack/stargazers"><img src="https://img.shields.io/github/stars/conao3/clojure-clack?style=flat" alt="GitHub stars"></a> <a href="LICENSE"><img src="https://img.shields.io/github/license/conao3/clojure-clack" alt="License"></a></p>
<p align="center"><a href="#getting-started">Getting Started</a> | <a href="#configuration">Configuration</a> | <a href="#building">Building</a> | <a href="#license">License</a></p>
<h1>clojure-clack</h1>

A lightweight Clojure web application stack built on Ring and Jetty.

## Overview

clojure-clack provides a structured foundation for building web applications in Clojure. It combines well-established libraries into a cohesive stack:

- **Ring + Jetty** - HTTP server and request handling via `ring-jetty9-adapter`
- **Reitit** - Fast, data-driven routing
- **Muuntaja** - Content negotiation and JSON serialization with camelCase keyword keys
- **Component** - Lifecycle management for stateful resources
- **Ring-logger** - Request/response logging middleware

## Requirements

- Clojure CLI (the project pins Clojure 1.12)
- Java 17 or newer

## Getting Started

Clone the repository:

```bash
git clone https://github.com/conao3/clojure-clack.git
cd clojure-clack
```

Start the server:

```bash
clojure -M -m clack.core
```

The default port is 8000. You can then access the endpoints:

- `GET /health` - Health check endpoint
- `GET /api/hello` - Hello greeting (JSON response)
- `GET /api/goodbye` - Goodbye greeting (plain text)

For an interactive development session, run `clojure -M:dev` and evaluate
`(start)`, `(stop)`, or `(go)` in the `user` namespace. The REPL helpers use
the built-in server defaults.

## Project Structure

```
src/clack/
  core.clj           # Application entry point
  system.clj         # Component system definition
  router.clj         # Route definitions and middleware
  handler.clj        # Multimethod-based request handlers
  component/
    handler.clj      # Handler component
    server.clj       # Jetty server component
  handler/
    health.clj       # Health check handler
    api/
      greeting.clj   # API greeting handlers
```

## Configuration

The command-line entry point loads `~/.config/clack/config.edn` if it exists.
The file must contain a single EDN map. Set `:server :port` to an integer from
0 to 65535 (0 chooses an available port), and `:server :host` to the address to
bind. If omitted, the port defaults to 8000 and Jetty listens on all interfaces.

```edn
{:server {:host "127.0.0.1"
          :port 3000}}
```

Use `--config FILE` to load a different file instead. An explicitly requested
file must exist; invalid configuration stops startup rather than falling back.

```bash
clojure -M -m clack.core --config ./config.edn
```

When embedding Clack, pass the same map to `clack.system/start` and pass the
returned system to `clack.system/stop`.

## Running Tests

```bash
clojure -M:test
```

## Building

Build an uberjar for deployment:

```bash
clojure -T:build uberjar
```

Run the uberjar:

```bash
java -jar target/clack-standalone.jar
```

The jar accepts the same `--config FILE` option.

## License

Apache-2.0
