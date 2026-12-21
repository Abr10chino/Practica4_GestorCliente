# Gestor de clientes: carga masiva

API REST para cargar clientes desde un archivo Excel. Valida cada fila, calcula la edad y guarda clientes y teléfonos.

Hecha con Java 21, Spring Boot, Spring Data JPA y Apache POI.

## Ejecución

Configura tu conexión a la base de datos en `src/main/resources/application.yaml` y ejecuta:

```bash
./mvnw spring-boot:run
```

## Petición

`POST /cliente/importarArchivo` como `multipart/form-data`, con el Excel en el campo `archivo`.

```bash
curl -X POST http://localhost:8080/cliente/importarArchivo -F "archivo=@clientes.xlsx"
```

En Postman: **Body > form-data**, key `archivo` de tipo **File**.

## Archivo

- Formato `.xlsx` o `.xls`, máximo 1 MB.
- Se lee solo la primera hoja.
- La primera fila es el encabezado y se ignora.

| Columna | Campo | Obligatorio | Formato |
|---|---|---|---|
| A | NIT | Sí | NIT válido de Guatemala |
| B | DPI | Sí | 13 dígitos |
| C | Primer nombre | Sí | Texto |
| D | Segundo nombre | No | Texto |
| E | Primer apellido | Sí | Texto |
| F | Segundo apellido | No | Texto |
| G | Fecha de nacimiento | Sí | `dd/MM/yyyy` |
| H | Teléfonos | No | 8 dígitos, separados por `\|` |

El DPI y la fecha deben ir como texto en la celda.

## Reglas

- El NIT se valida con módulo 11.
- NIT y DPI no pueden repetirse en el archivo ni existir ya registrados.
- El DPI debe tener un código de departamento entre 01 y 22.
- Si una fila falla, se rechaza y se sigue con las demás.
- Un teléfono inválido se reporta, pero el cliente y sus otros teléfonos sí se guardan.

## Respuestas

| Código | Motivo |
|---|---|
| 200 | Archivo procesado, aunque tenga filas con errores |
| 400 | No se envió archivo o tiene menos de 8 columnas |
| 415 | La extensión no es `.xlsx` ni `.xls` |
| 500 | Error inesperado; queda registrado en la consola |

Ejemplo:

```json
{
  "status": 200,
  "message": "Carga exitosa",
  "payload": {
    "mensaje": "Carga masiva finalizada",
    "totalRegistros": 3,
    "registrosGuardados": 2,
    "registrosRechazados": 1,
    "errores": [
      { "fila": 3, "mensaje": "El primer nombre está vacío" }
    ]
  }
}
```

`fila` es el número de fila en Excel.
