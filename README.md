\# Matemáticas - Aprendiz 10



\## Información del aprendiz



\- \*\*Nombre:\*\* Katalina Ruiz Mayorquin.

\- \*\*Aprendiz:\*\* 10.

\- \*\*Ficha:\*\* 3409871.

\- \*\*Servicio:\*\* 10 - IVA y descuentos.

\- \*\*Simulador:\*\* 11 - Calculadora de combos.

\- \*\*Compañero proveedor:\*\* Sebastián Ramírez Cardozo.



\## Descripción



Este repositorio contiene dos proyectos desarrollados con Spring Boot. El primero permite calcular el IVA y los descuentos. El segundo calcula los precios individuales de los productos de una cafetería utilizando un servicio externo de matrices.



\## Tecnologías utilizadas



\- Java 17.

\- Spring Boot 3.5.0.

\- Maven.

\- RestClient.

\- BigDecimal.

\- Postman.

\- JUnit 5.

\- MockMvc.

\- Git y GitHub.



\## Servicio de IVA y descuentos



Puerto: 8080.



Endpoints:



\- POST /api/porcentajes/iva

\- POST /api/porcentajes/descuento



Para ejecutar el proyecto desde la raíz del repositorio:



```cmd

cd servicio-10-porcentajes

mvnw.cmd spring-boot:run

```



Para ejecutar las pruebas:



```cmd

mvnw.cmd clean test

```



\## Simulador de combos



Puerto: 8081.



Endpoint:



\- POST /api/simulador/combos



El simulador consume el servicio de matrices del aprendiz 11. La dirección del proveedor se configura mediante la propiedad proveedor.url.



Para ejecutar el proyecto desde la raíz del repositorio:



```cmd

cd simulador-11-combos

mvnw.cmd spring-boot:run

```



Para utilizar una dirección diferente del proveedor:



```cmd

mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--proveedor.url=http://localhost:8090"

```



Para ejecutar las pruebas:



```cmd

mvnw.cmd clean test

```



\## Resultados de las pruebas automatizadas



| Proyecto | Pruebas | Fallos | Errores |

|---|---:|---:|---:|

| Servicio de porcentajes | 11 | 0 | 0 |

| Simulador de combos | 8 | 0 | 0 |

| Total | 19 | 0 | 0 |



También se realizaron pruebas manuales en Postman y se introdujeron errores intencionales para comprobar que las pruebas automatizadas pudieran detectarlos.



\## Bitácora de inteligencia artificial



El archivo BITACORA\_IA.md contiene los prompts utilizados, las reglas de los contratos, las correcciones realizadas y los resultados de las pruebas.



\## Estado de integración



El simulador fue probado correctamente con un proveedor temporal. La integración con el servicio real del compañero se encuentra pendiente.

