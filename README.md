# Demo Spring Boot 3: descarga de Excel por streaming con JWT en contexto

Ejemplo completo (Java 17 + Spring Boot 3) para exponer `GET /api/reports/xlsx` y descargar un `.xlsx` usando `StreamingResponseBody`, **sin perder el contexto de seguridad** en el hilo asíncrono.

El endpoint soporta tres escenarios y en todos descarga Excel:
- `GET /api/reports/xlsx?includeData=true` → Excel con datos.
- `GET /api/reports/xlsx?includeData=false` → Excel sin datos (solo metadatos + cabecera).
- `GET /api/reports/xlsx` (sin parámetro) → Excel con comportamiento por defecto.

## Puntos clave del ejemplo

1. **Filtro de seguridad JWT de ejemplo** (`JwtAuthenticationFilter`)
   - Lee `Authorization: Bearer <token>`.
   - Simula un JWT con formato: `usuario|ROL1,ROL2`.
   - Carga autenticación en `SecurityContextHolder`.

2. **Streaming de archivo Excel** (`ReportController` + `ExcelReportService`)
   - El controlador devuelve `StreamingResponseBody`.
   - El servicio construye el XLSX con Apache POI y lo escribe al `OutputStream`.

3. **No perder contexto JWT en async** (`AsyncStreamingConfig`)
   - Configura `DelegatingSecurityContextAsyncTaskExecutor`.
   - Spring MVC usa este executor para `StreamingResponseBody`.
   - Así, el hilo que escribe el stream mantiene `SecurityContext` (usuario/token).

4. **Test de integración** (`ReportControllerIT`)
   - Invoca el endpoint con token `Bearer juan|REPORTS`.
   - Cubre tres casos: con datos, sin datos y sin parámetros.
   - Verifica respuesta async y tipo de contenido en los tres casos.
   - Abre el XLSX y valida el contenido esperado, incluyendo `Generado por = juan`.

## Ejecutar

```bash
mvn spring-boot:run
```

## Probar descarga

```bash
curl -v -H "Authorization: Bearer juan|REPORTS" \
  http://localhost:8080/api/reports/xlsx \
  -o informe-mensual.xlsx
```

## Tests de integración

```bash
mvn verify
```
