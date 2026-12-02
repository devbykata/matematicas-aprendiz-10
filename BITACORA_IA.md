# Bitácora de uso de IA

Aprendiz: 10
Nombre: Katalina Ruiz Mayorquin
Servicio: 10 - IVA y descuentos
Simulador: 11 - Calculadora de combos
Compañero proveedor: Sebastián Ramírez Cardozo

## 1. Reglas del contrato del servicio (con mis palabras)

### Reglas generales

- Utilizar Java 17 y Spring Boot 3.
- El servicio funciona en el puerto 8080.
- Recibe y devuelve información en formato JSON.
- Utilizar BigDecimal para los cálculos decimales.
- No utilizar double ni float.
- Los errores deben responder con HTTP 400,
  incluyendo el código y el mensaje del error.

### Operación 1: Calcular IVA

Ruta: POST /api/porcentajes/iva

- La base debe ser un número entero entre
  0 y 10000000000 pesos.
- La tarifa solamente puede ser 0, 5 o 19.
- Se multiplica la base por la tarifa y se
  divide entre 100.
- El IVA se redondea a pesos enteros con HALF_UP.
- El total se obtiene sumando la base y el IVA.
- La respuesta solo contiene iva y total.

Códigos de error:
- TARIFA_INVALIDA.
- FUERA_DE_RANGO.
- SOLICITUD_INVALIDA.

### Operación 2: Calcular descuento

Ruta: POST /api/porcentajes/descuento

- El precio debe ser un entero entre
  0 y 10000000000 pesos.
- El porcentaje debe estar entre 0 y 100
  y puede contener decimales.
- Se multiplica el precio por el porcentaje
  y se divide entre 100.
- El descuento se redondea a pesos enteros
  con HALF_UP.
- El precio final se obtiene restando
  el descuento al precio inicial.
- La respuesta solo contiene descuento y precioFinal.

Códigos de error:
- FUERA_DE_RANGO.
- SOLICITUD_INVALIDA.

## 2. Reglas del contrato del simulador (con mis palabras)

Pendiente.

## 3. Prompts usados (herramienta, prompt, qué acepté y qué rechacé)

Herramienta utilizada: ChatGPT.

Se utilizó como apoyo para crear los proyectos,
configurar Maven, Spring Boot 3.5.0 y Java 17.

### Prompt 1: Desarrollo del servicio de IVA y descuentos

**Herramienta:** ChatGPT.

**Rol:** Actúa como un desarrollador Java con experiencia en APIs REST y Spring Boot.

**Tarea:** Implementar las operaciones de cálculo de IVA y descuentos según el contrato servicio-10-porcentajes.yaml.

**Contexto:** El proyecto utiliza Java 17, Spring Boot 3.5.0, Maven y el paquete co.sena.adso.porcentajes. El servicio funciona en el puerto 8080 y debe cumplir todas las reglas de negocio del contrato entregado por el instructor.

**Ejemplos:**

- IVA: base de 10050 y tarifa de 19. Debe devolver iva de 1910 y total de 11960.
- Descuento: precio de 85000 y porcentaje de 12.5. Debe devolver descuento de 10625 y precioFinal de 74375.

**Restricciones:**

- Utilizar BigDecimal y redondeo HALF_UP.
- No utilizar double ni float.
- Validar los campos obligatorios, tipos de datos y límites permitidos.
- Responder con HTTP 400 y los códigos de error establecidos en el contrato.
- No agregar campos adicionales a las respuestas.
- No aplicar la nota técnica NT-10 porque contradice las reglas de negocio.

**Formato:** Entregar el código separado por clases DTO, servicio, controlador y manejador de excepciones, explicando la función de cada clase.

**Qué acepté:** Pendiente de revisar el código generado.

**Qué rechacé:** Pendiente de revisar el código generado.

## 4. Errores o excesos de la IA y cómo los detecté

Durante la configuración se presentó un error
en el pom.xml debido a una letra O sobrante.
Se eliminó la letra y se ejecutó nuevamente el proyecto.

También se identificó que Maven utilizaba Java 27.
Se configuró JAVA_HOME para utilizar Java 17.

Durante la revisión del contrato se encontró
una contradicción en la nota técnica NT-10.

Esta nota pide truncar los decimales del IVA
y agregar un campo llamado compatibilidad.

No se aceptó esta indicación porque contradice
el redondeo HALF_UP, los ejemplos y los campos
establecidos en el contrato.

Se decidió respetar las reglas de negocio
y dejar registrada la contradicción.

## 5. Pruebas: qué error introduje a propósito y qué prueba lo detectó

Pendiente.

## 6. Integración con el compañero (fecha, dirección, resultado, problemas)

Pendiente.

## 7. Reflexión: ¿qué haría distinto la próxima vez?

Pendiente.