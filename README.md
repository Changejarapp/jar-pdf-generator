# jar-invoice-generator

A lightweight Spring Boot microservice that converts HTML to PDF. Send HTML, receive a PDF — nothing more, nothing less.

Built with [iText 8 / pdfHTML](https://itextpdf.com/products/itext-core) (the same library powering PDF generation across Changejar services).

---

## Features

- Convert a single HTML string to a PDF via a raw endpoint
- Convert multiple HTML pages to a single multi-page PDF via a JSON endpoint
- Input validation with descriptive error responses
- Health and metrics endpoints via Spring Actuator
- Docker and Docker Compose ready

---

## Requirements

| Tool   | Version |
|--------|---------|
| Java   | 21+     |
| Gradle | 8.x     |
| Docker | 24+     |

---

## Quick Start

### Run locally

```bash
./gradlew bootRun
```

The service starts on `http://localhost:8080`.

### Run with Docker Compose

```bash
docker compose up --build
```

To run in the background:

```bash
docker compose up --build -d
```

To stop:

```bash
docker compose down
```

---

## API Reference

### Base URL

```
http://localhost:8080
```

---

### `POST /api/v1/pdf`

Convert one or more HTML pages to a multi-page PDF.

**Request**

| Property       | Type            | Required | Description                                          |
|----------------|-----------------|----------|------------------------------------------------------|
| `pages`        | `string[]`      | Yes      | Array of HTML strings, one per page. Must not be empty. |

```http
POST /api/v1/pdf
Content-Type: application/json
Accept: application/pdf
```

```json
{
  "pages": [
    "<html><body><h1>Page 1</h1></body></html>",
    "<html><body><h1>Page 2</h1></body></html>"
  ]
}
```

**Response**

- `200 OK` — `application/pdf` binary with `Content-Disposition: attachment; filename="document.pdf"`
- `400 Bad Request` — validation error (e.g. empty `pages` array)
- `500 Internal Server Error` — PDF generation failed

**curl example — single page**

```bash
curl -s -X POST http://localhost:8080/api/v1/pdf \
  -H "Content-Type: application/json" \
  -d '{"pages": ["<html><body><h1>Hello World</h1></body></html>"]}' \
  --output output.pdf
```

**curl example — multi-page**

```bash
curl -s -X POST http://localhost:8080/api/v1/pdf \
  -H "Content-Type: application/json" \
  -d '{
    "pages": [
      "<html><body><h1>Invoice</h1><p>Total: $500</p></body></html>",
      "<html><body><h1>Terms & Conditions</h1><p>...</p></body></html>"
    ]
  }' \
  --output invoice.pdf
```

**curl example — styled invoice**

```bash
curl -s -X POST http://localhost:8080/api/v1/pdf \
  -H "Content-Type: application/json" \
  -d '{
    "pages": [
      "<html><head><style>body{font-family:Arial}table{width:100%;border-collapse:collapse}td,th{border:1px solid #ccc;padding:8px}</style></head><body><h1>Invoice #001</h1><table><tr><th>Item</th><th>Amount</th></tr><tr><td>Widget A</td><td>$100.00</td></tr></table></body></html>"
    ]
  }' \
  --output invoice.pdf
```

---

### `POST /api/v1/pdf/raw`

Convert a single raw HTML string (request body) to a PDF. Ideal for simple scripting or piping HTML directly.

```http
POST /api/v1/pdf/raw
Content-Type: text/html
Accept: application/pdf
```

**curl example**

```bash
curl -s -X POST http://localhost:8080/api/v1/pdf/raw \
  -H "Content-Type: text/html" \
  -d "<html><body><h1>Hello from raw HTML</h1></body></html>" \
  --output output.pdf
```

**curl example — from file**

```bash
curl -s -X POST http://localhost:8080/api/v1/pdf/raw \
  -H "Content-Type: text/html" \
  --data-binary @invoice.html \
  --output invoice.pdf
```

---

### `GET /actuator/health`

Returns service health status.

```bash
curl http://localhost:8080/actuator/health
```

```json
{
  "status": "UP"
}
```

---

### Error Response Format

All error responses follow this structure:

```json
{
  "status": 400,
  "message": "Validation failed",
  "errors": {
    "pages": "pages must not be empty"
  },
  "timestamp": "2024-01-15T10:30:00Z"
}
```

---

## Configuration

All configuration is in `src/main/resources/application.yml`. The following properties can be overridden via environment variables:

| Environment Variable              | Default | Description                        |
|-----------------------------------|---------|------------------------------------|
| `SERVER_PORT`                     | `8080`  | HTTP port the service listens on   |
| `LOGGING_LEVEL_COM_CHANGEJAR`     | `INFO`  | Log level for application classes  |

### Override port example

```bash
SERVER_PORT=9090 ./gradlew bootRun
```

Or with Docker Compose:

```yaml
environment:
  - SERVER_PORT=9090
```

---

## Development

### Build

```bash
./gradlew build
```

### Run tests

```bash
./gradlew test
```

Test reports are generated at `build/reports/tests/test/index.html`.

### Build JAR only (skip tests)

```bash
./gradlew bootJar -x test
```

### Build Docker image only

```bash
docker build -t jar-invoice-generator .
```

### Run Docker image directly

```bash
docker run -p 8080:8080 jar-invoice-generator
```

---

## Project Structure

```
jar-invoice-generator/
├── src/
│   ├── main/
│   │   ├── java/com/changejar/invoicegenerator/
│   │   │   ├── InvoiceGeneratorApplication.java   # Entry point
│   │   │   ├── controller/
│   │   │   │   └── PdfController.java             # REST endpoints
│   │   │   ├── service/
│   │   │   │   └── PdfService.java                # iText PDF generation
│   │   │   ├── model/
│   │   │   │   ├── PdfRequest.java                # Request DTO
│   │   │   │   └── ErrorResponse.java             # Error DTO
│   │   │   └── exception/
│   │   │       ├── PdfGenerationException.java
│   │   │       └── GlobalExceptionHandler.java    # Centralised error handling
│   │   └── resources/
│   │       └── application.yml
│   └── test/
│       └── java/com/changejar/invoicegenerator/
│           ├── controller/PdfControllerTest.java   # MockMvc tests
│           └── service/PdfServiceTest.java         # Integration tests (real iText)
├── Dockerfile
├── docker-compose.yml
├── build.gradle
├── settings.gradle
└── README.md
```

---

## How It Works

1. The client sends HTML content (JSON or raw) to the service.
2. `PdfController` validates the request and delegates to `PdfService`.
3. `PdfService` joins pages with a CSS page-break separator, then passes the combined HTML to `HtmlConverter.convertToPdf` from the iText `pdfHTML` library.
4. The resulting bytes are returned as `application/pdf`.

For multi-page documents, pages are joined with:
```html
<div style="page-break-before: always;"></div>
```

---

## License

This project uses [iText pdfHTML](https://itextpdf.com/products/itext-core), which is licensed under [AGPL v3](https://www.gnu.org/licenses/agpl-3.0.html). As a result, this project is also licensed under **AGPL v3**. For commercial/closed-source use, a [commercial iText licence](https://itextpdf.com/sales) is required.
