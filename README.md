# TíoTec Preventivo

Aplicación Android para practicar hábitos básicos de seguridad digital con información ficticia. Este paquete contiene una implementación nueva preparada para el avance de la Evaluación Parcial 4 de DSY1105. Se generó a partir de la descripción funcional del README anterior, porque el código del ZIP no pudo recuperarse desde este entorno. Antes de entregar, abre el proyecto en Android Studio, sincroniza dependencias, ejecuta la app y corrige cualquier problema local.

## Contexto y alcance

La app guía una autoevaluación de cuatro medidas: respaldos, actualizaciones, autenticación en dos pasos y recuperación de cuentas. Presenta recomendaciones para respuestas No, permite mantener un plan de acciones e historial, y consulta una guía de autenticación de OWASP. Usa alias y dispositivos ficticios. No diagnostica el teléfono ni solicita credenciales reales.

## Arquitectura

- Android: Kotlin, Jetpack Compose, MVVM, StateFlow, Repository y Retrofit.
- Microservicio de evaluaciones: Spring Boot, Spring Data JPA y H2, puerto 8081.
- Microservicio de plan preventivo: Spring Boot, Spring Data JPA y H2, puerto 8082.
- API externa: OWASP Authentication Cheat Sheet en GitHub Raw, consultada con Retrofit.
- Pruebas: JUnit y MockK en la app; pruebas de servicio con Spring Boot Test.

En el emulador Android, la app llama a los servicios locales mediante 10.0.2.2. En un teléfono físico, reemplaza ese host por la IP LAN del computador que ejecuta Spring Boot y asegúrate de que ambos dispositivos estén en la misma red.

## Endpoints propios

| Servicio | Método | Endpoint | Función |
|---|---|---|---|
| Evaluaciones | GET | /api/evaluations | Listar evaluaciones |
| Evaluaciones | POST | /api/evaluations | Crear evaluación |
| Evaluaciones | PUT | /api/evaluations/{id} | Actualizar evaluación |
| Evaluaciones | DELETE | /api/evaluations/{id} | Eliminar evaluación |
| Plan preventivo | GET | /api/plans | Listar acciones |
| Plan preventivo | POST | /api/plans | Crear acción |
| Plan preventivo | PUT | /api/plans/{id} | Cambiar acción |
| Plan preventivo | DELETE | /api/plans/{id} | Eliminar acción |

## API externa

El cliente consulta:
https://raw.githubusercontent.com/OWASP/CheatSheetSeries/master/cheatsheets/Authentication_Cheat_Sheet.md

La pantalla de Consejos muestra fragmentos de la guía externa. La fuente es el proyecto oficial OWASP Cheat Sheet Series.

## Cómo ejecutar

### Microservicios

Se requiere JDK 17 y Maven. Abrir una terminal en cada carpeta y ejecutar:

- backend/evaluation-service: mvn spring-boot:run
- backend/plan-service: mvn spring-boot:run

Cada servicio usa una base H2 local. Los archivos de datos se crean al iniciar los servicios.

### App Android

1. Abrir en Android Studio la carpeta raíz del proyecto.
2. Usar JDK 17 y permitir que Gradle sincronice las dependencias.
3. Iniciar los dos microservicios.
4. Iniciar un emulador Android.
5. Ejecutar la configuración app.

## Pruebas

Desde cada módulo Spring Boot, ejecutar mvn test. En Android Studio, ejecutar las pruebas de app/src/test.

Las pruebas incluidas validan el cálculo de medidas/recomendaciones, el filtrado de consejos y operaciones básicas de los servicios. La cobertura porcentual no se ha medido en este entorno; verificar que la lógica alcance el 80% exigido antes de presentar ese porcentaje como logrado.

## APK firmado

La variante debug se usa durante el desarrollo y se firma automáticamente con la clave de depuración. Para generar el APK release:

1. Crear una llave de evaluación con Android Studio en Build > Generate Signed Bundle / APK.
2. Guardar la llave de demostración en la raíz y completar signing.properties usando signing.properties.example.
3. Generar la variante release.
4. Revisar app/build/outputs/apk/release/.
