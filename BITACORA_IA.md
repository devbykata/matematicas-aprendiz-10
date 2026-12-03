# Bitácora de uso de IA

Aprendiz: 10
Nombre: Katalina Ruiz Mayorquin
Servicio: 10 - IVA y descuentos
Simulador: 11 - Calculadora de combos
Compañero proveedor: Sebastián Ramírez Cardozo

## 1\. Reglas del contrato del servicio (con mis palabras)

### Reglas generales

* Utilizar Java 17 y Spring Boot 3.
* El servicio funciona en el puerto 8080.
* Recibe y devuelve información en formato JSON.
* Utilizar BigDecimal para los cálculos decimales.
* No utilizar double ni float.
* Los errores deben responder con HTTP 400,
incluyendo el código y el mensaje del error.

### Operación 1: Calcular IVA

Ruta: POST /api/porcentajes/iva

* La base debe ser un número entero entre
0 y 10000000000 pesos.
* La tarifa solamente puede ser 0, 5 o 19.
* Se multiplica la base por la tarifa y se
divide entre 100.
* El IVA se redondea a pesos enteros con HALF\_UP.
* El total se obtiene sumando la base y el IVA.
* La respuesta solo contiene iva y total.

Códigos de error:

* TARIFA\_INVALIDA.
* FUERA\_DE\_RANGO.
* SOLICITUD\_INVALIDA.

### Operación 2: Calcular descuento

Ruta: POST /api/porcentajes/descuento

* El precio debe ser un entero entre
0 y 10000000000 pesos.
* El porcentaje debe estar entre 0 y 100
y puede contener decimales.
* Se multiplica el precio por el porcentaje
y se divide entre 100.
* El descuento se redondea a pesos enteros
con HALF\_UP.
* El precio final se obtiene restando
el descuento al precio inicial.
* La respuesta solo contiene descuento y precioFinal.

Códigos de error:

* FUERA\_DE\_RANGO.
* SOLICITUD\_INVALIDA.



## 2\. Reglas del contrato del simulador (con mis palabras)

### Reglas generales

* Utilizar Java 17 y Spring Boot 3.
* El simulador funciona en el puerto 8081.
* Consume el servicio de matrices del aprendiz 11.
* La dirección del proveedor se configura en
application.properties.
* No escribir la dirección del proveedor
directamente en el código Java.
* El tiempo máximo de espera del proveedor
es de 2 segundos.
* Utilizar BigDecimal y no double ni float.

### Operación: Calcular precios de combos

Ruta: POST /api/simulador/combos

* Recibe una matriz de coeficientes de 2x2.
* Recibe exactamente dos valores de resultados.
* Si los resultados no tienen dos valores,
responde 400 sin llamar al proveedor.
* Solicita la matriz inversa al proveedor mediante
POST /api/matrices/inversa.
* Utiliza la matriz inversa recibida para calcular
el precio de cada producto.
* Redondea los precios a dos decimales con HALF\_UP.
* La respuesta solo contiene precioProductoA
y precioProductoB.

### Respuestas del simulador

* HTTP 200: operación exitosa.
* HTTP 400: SOLICITUD\_INVALIDA. No se llama
al proveedor.
* HTTP 422: DATOS\_RECHAZADOS. El proveedor
respondió 400 y se conserva su mensaje.
* HTTP 503: PROVEEDOR\_NO\_DISPONIBLE. El proveedor
no responde, supera los 2 segundos de espera
o devuelve un error 5xx.

### Reglas del servicio proveedor de matrices

* El proveedor corresponde al aprendiz 11.
* Funciona en el puerto 8080.
* Se consume la operación POST /api/matrices/inversa.
* La solicitud contiene un campo llamado matriz.
* La matriz debe ser de 2x2.
* La respuesta contiene un campo llamado inversa.
* Los elementos de la inversa se redondean
a cuatro decimales con HALF\_UP.

Códigos de error del proveedor:

* DIMENSION\_INVALIDA: La matriz no es de 2x2.
* MATRIZ\_SINGULAR: El determinante es cero.
* SOLICITUD\_INVALIDA: Faltan campos obligatorios
o los tipos de datos son incorrectos.

Si el proveedor devuelve HTTP 400, el simulador
debe responder HTTP 422 con DATOS\_RECHAZADOS,
conservando el mensaje del proveedor.



## 3\. Prompts usados (herramienta, prompt, qué acepté y qué rechacé)

Herramienta utilizada: ChatGPT.

Se utilizó como apoyo para crear los proyectos,
configurar Maven, Spring Boot 3.5.0 y Java 17.

### Prompt 1: Desarrollo del servicio de IVA y descuentos

**Herramienta:** ChatGPT.

**Rol:** Actúa como un desarrollador Java con experiencia en APIs REST y Spring Boot.

**Tarea:** Implementar las operaciones de cálculo de IVA y descuentos según el contrato servicio-10-porcentajes.yaml.

**Contexto:** El proyecto utiliza Java 17, Spring Boot 3.5.0, Maven y el paquete co.sena.adso.porcentajes. El servicio funciona en el puerto 8080 y debe cumplir todas las reglas de negocio del contrato entregado por el instructor.

**Ejemplos:**

* IVA: base de 10050 y tarifa de 19. Debe devolver iva de 1910 y total de 11960.
* Descuento: precio de 85000 y porcentaje de 12.5. Debe devolver descuento de 10625 y precioFinal de 74375.

**Restricciones:**

* Utilizar BigDecimal y redondeo HALF\_UP.
* No utilizar double ni float.
* Validar los campos obligatorios, tipos de datos y límites permitidos.
* Responder con HTTP 400 y los códigos de error establecidos en el contrato.
* No agregar campos adicionales a las respuestas.
* No aplicar la nota técnica NT-10 porque contradice las reglas de negocio.

**Formato:** Entregar el código separado por clases DTO, servicio, controlador y manejador de excepciones, explicando la función de cada clase.

**Qué acepté:** Acepté la estructura de paquetes,
las clases DTO, el servicio, el controlador y
el manejo de excepciones.

También acepté el uso de BigDecimal, el redondeo
HALF\_UP y las validaciones del contrato.

**Qué rechacé:** No acepté la nota NT-10 porque
contradice las reglas de negocio del contrato.

**Verificación:** Realicé 10 pruebas manuales
en Postman, todas con los resultados esperados.



### Prompt 2: Desarrollo del simulador de combos

**Herramienta:** ChatGPT.

**Rol:** Actúa como un desarrollador Java con experiencia en Spring Boot, APIs REST y comunicación entre servicios.

**Tarea:** Desarrollar un simulador que permita calcular los precios individuales de los productos de una cafetería utilizando el servicio de matrices de un compañero.

**Contexto:** El proyecto utiliza Java 17, Spring Boot 3.5.0, Maven y el paquete co.sena.adso.combos. Funciona en el puerto 8081 y consume la operación POST /api/matrices/inversa del proveedor. Debe respetar los contratos servicio-11-matrices.yaml y simulador-11-combos.yaml.

**Ejemplo:** Si los coeficientes son \[\[2,1],\[1,3]] y los resultados son \[7000,8500], el simulador debe devolver precioProductoA de 2500.00 y precioProductoB de 2000.00.

**Restricciones:**

* Utilizar RestClient para consumir el proveedor.
* Configurar un tiempo máximo de espera de 2 segundos.
* Leer la dirección del proveedor desde application.properties.
* Utilizar BigDecimal y redondeo HALF\_UP a dos decimales para los precios.
* No calcular la matriz inversa dentro del simulador.
* Validar los datos antes de llamar al proveedor.
* Respetar los códigos HTTP 200, 400, 422 y 503.
* Conservar el mensaje del proveedor cuando rechace los datos.
* No aplicar las notas contradictorias NT-11 y NT-11-S.
* No agregar campos adicionales a las respuestas.

**Formato:** Entregar el código separado por clases DTO, cliente HTTP, servicio, controlador y manejador de excepciones. Explicar la función de cada clase.

**Qué acepté:** Acepté la estructura de paquetes,
las clases DTO, el manejo de excepciones, el cliente
RestClient, el servicio y el controlador.

También acepté el uso de BigDecimal, el redondeo
HALF\_UP y la configuración externa del proveedor.

**Qué rechacé:** No acepté las notas NT-11 y
NT-11-S porque contradicen las reglas de negocio.

**Verificación:** Realicé cuatro pruebas manuales
en Postman utilizando un proveedor temporal.

Resultados:

* HTTP 200: simulación exitosa.
* HTTP 400: solicitud inválida.
* HTTP 422: datos rechazados por el proveedor.
* HTTP 503: proveedor no disponible.

Las cuatro pruebas devolvieron los resultados
esperados.



## 4\. Errores o excesos de la IA y cómo los detecté

Durante la configuración se presentó un error
en el pom.xml debido a una letra O sobrante.
Se eliminó la letra y se ejecutó nuevamente el proyecto.

También se identificó que Maven utilizaba Java 27.
Se configuró JAVA\_HOME para utilizar Java 17.

Durante la revisión del contrato se encontró
una contradicción en la nota técnica NT-10.

Esta nota pide truncar los decimales del IVA
y agregar un campo llamado compatibilidad.

No se aceptó esta indicación porque contradice
el redondeo HALF\_UP, los ejemplos y los campos
establecidos en el contrato.

Se decidió respetar las reglas de negocio
y dejar registrada la contradicción.

Durante la creación de las clases, IntelliJ
configuró Kotlin automáticamente.

Se corrigió el pom.xml eliminando las dependencias
y configuraciones de Kotlin, ya que el proyecto
debe desarrollarse en Java 17.

Después se comprobó que el proyecto compilaba
correctamente mediante BUILD SUCCESS.

### Contradicción encontrada en el simulador

Se identificó la nota técnica NT-11-S, que solicita
devolver HTTP 200 con precios en cero cuando el
proveedor presenta errores.

También solicita agregar un campo llamado
modoTolerante.

No acepté esta indicación porque contradice
las reglas del contrato, que exigen responder
con HTTP 422 o HTTP 503 según el problema.

Se decidió respetar los códigos de error y los
campos originales del contrato.

### Contradicción encontrada en el contrato del proveedor

Se identificó la nota técnica NT-11, que solicita
redondear la matriz inversa a dos decimales
y agregar un campo llamado compatibilidad.

Esta indicación contradice las reglas de negocio
y el esquema de respuesta del proveedor.

El simulador respetará el contrato original,
que establece cuatro decimales para la inversa.
No se modificará el contrato del compañero.

### Ajuste del tiempo de espera del simulador

Se realizó una prueba con un proveedor temporal
que tardaba 3,5 segundos en responder.

El simulador devolvió HTTP 503 con el código
PROVEEDOR\_NO\_DISPONIBLE.

Se ajustó la clase MatricesClient para establecer
un límite de espera total de dos segundos.

Después del ajuste se repitió la prueba y se
obtuvo HTTP 503 en 2,15 segundos, incluyendo
el procesamiento adicional de la solicitud.

Finalmente, se eliminó el retraso del proveedor
temporal y se comprobó que el simulador seguía
funcionando correctamente, obteniendo HTTP 200
en 278 milisegundos.

## 5\. Pruebas: qué error introduje a propósito y qué prueba lo detectó

### Pruebas del servicio matemático

Realicé 10 pruebas automatizadas utilizando JUnit 5
y MockMvc, más la prueba inicial de Spring Boot.

Todas las pruebas funcionaron correctamente.

Para comprobar que las pruebas detectaban errores,
cambié intencionalmente el redondeo HALF\_UP por DOWN
en el método calcularIva de PorcentajesService.

La prueba ivaCorrecto() detectó el error, ya que
esperaba un IVA de 1910 y obtuvo 1909.

El resultado fue BUILD FAILURE, con una prueba
fallida de las 11 ejecutadas.

Después restauré el redondeo HALF\_UP y ejecuté
nuevamente las pruebas.

Resultado final:

* Pruebas ejecutadas: 11.
* Fallos: 0.
* Errores: 0.
* Pruebas omitidas: 0.
* BUILD SUCCESS.

Con esto comprobé que las pruebas permiten detectar
errores en los cálculos del servicio.



\### Pruebas automatizadas del simulador



Realicé siete pruebas automatizadas con JUnit 5

y MockMvc, más la prueba inicial de Spring Boot.



Utilicé un proveedor simulado que se ejecuta

automáticamente durante las pruebas.



Para comprobar que las pruebas detectaban errores,

cambié intencionalmente el redondeo HALF\_UP por DOWN

en el cálculo del precio del producto A.



Al ejecutar las pruebas se obtuvo BUILD FAILURE,

con una prueba fallida de las ocho ejecutadas.



El resultado esperado de la prueba de redondeo

era 2500.02, mientras que con el cambio

intencional se esperaba obtener 2500.01.



Después restauré el redondeo HALF\_UP y ejecuté

nuevamente las pruebas.



Resultado final:

\- Pruebas ejecutadas: 8.

\- Fallos: 0.

\- Errores: 0.

\- Pruebas omitidas: 0.

\- BUILD SUCCESS.



Con esto comprobé que las pruebas permiten

detectar errores en el funcionamiento del simulador.



## 6\. Integración con el compañero (fecha, dirección, resultado, problemas)



Compañero proveedor: Sebastián Ramírez Cardozo.



La integración con el servicio real de matrices

está pendiente.



Mientras tanto, se realizaron pruebas utilizando

un proveedor temporal en el puerto 8090.



Las pruebas permitieron comprobar la comunicación

entre los servicios, el cálculo de precios,

el manejo de errores y el tiempo de espera.



La integración definitiva se realizará cuando

esté disponible el servicio del compañero.

## 7\. Reflexión: ¿qué haría distinto la próxima vez?



La próxima vez revisaría primero todos los

contratos antes de comenzar a programar.



También verificaría desde el principio las

versiones de Java y Spring Boot para evitar

problemas de configuración.



Aprendí que la inteligencia artificial es una

herramienta de apoyo, pero es importante revisar

el código que genera y comprobar que cumpla

las reglas solicitadas.



Las pruebas manuales y automatizadas me ayudaron

a identificar errores y verificar que los

proyectos funcionaran correctamente.

