<p align="center"><img src="docs/assets/banner.png" alt="clack: A Clojure web stack on Ring and Jetty for building JSON APIs" width="880"></p>
<p align="center"><strong>A Clojure web stack on Ring and Jetty for building JSON APIs</strong></p>
<p align="center"><a href="https://github.com/conao3/clojure-clack/stargazers"><img src="https://img.shields.io/github/stars/conao3/clojure-clack?style=flat" alt="GitHub stars"></a> <a href="LICENSE"><img src="https://img.shields.io/github/license/conao3/clojure-clack" alt="License"></a></p>
<p align="center"><a href="#quick-start">Quick Start</a> | <a href="#configuration">Configuration</a> | <a href="#capabilities">Capabilities</a> | <a href="#license">License</a></p>

Starting a JSON API in Clojure typically requires assembling routing, content negotiation, lifecycle management, Jetty integration, and structured logging across separate libraries. `clack` wires Ring, `ring-jetty9-adapter`, Reitit, Muuntaja, Component, `ring-logger`, and Unilog into a runnable HTTP service with camelCase JSON serialization and EDN configuration.

## Quick Start

Clone the repository and start the server with the Clojure CLI:

```bash
git clone https://github.com/conao3/clojure-clack.git
cd clojure-clack
clojure -M -m clack.core
```

For interactive development, open a REPL with the `:dev` alias and control the Component system directly:

```bash
clojure -M:dev
```

```clojure
(start) ; start the HTTP server
(stop)  ; stop the HTTP server
(go)    ; reload and restart
```

Query the built-in endpoints once the server is listening on port `8000`:

```bash
curl -s http://localhost:8000/health
# {"status":"ok"}

curl -s http://localhost:8000/api/hello
# {"message":"hello"}

curl -s http://localhost:8000/api/goodbye
# {"message":"goodbye"}
```

## Configuration

`clack` reads `~/.config/clack/config.edn` by default and falls back to port `8000`:

```edn
{:server {:host "0.0.0.0"
          :port 8000}}
```

Pass `--config FILE` to load settings from another path:

```bash
clojure -M -m clack.core --config /path/to/config.edn
```

## Capabilities

- **HTTP server**: Ring paired with Jetty via `ring-jetty9-adapter`.
- **Routing and JSON**: Reitit routing (`GET /health`, `GET /api/hello`, `GET /api/goodbye`) with Muuntaja encoding and decoding using camelCase JSON keys.
- **Lifecycle and logging**: Component system lifecycle paired with `ring-logger` request logging and Unilog configuration.
- **Packaging and testing**:
  - Run tests: `clojure -M:test`
  - Build uberjar: `clojure -T:build uberjar` (produces `target/clack-standalone.jar`)
  - Run uberjar: `java -jar target/clack-standalone.jar`

## License

Copyright conao3. Licensed under the [Apache License 2.0](LICENSE).
