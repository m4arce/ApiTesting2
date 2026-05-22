# ApiTesting2

## Descripción
ApiTesting2 es un proyecto de automatización de pruebas para una API RESTful de e-commerce ["Simple Grocery Store API"](https://github.com/vdespa/Postman-Complete-Guide-API-Testing/blob/main/simple-grocery-store-api.md). Permite validar los endpoints de productos, carritos, órdenes y autenticación, asegurando la calidad y el correcto funcionamiento de los servicios backend. El proyecto está diseñado para ser trazable, escalable y fácil de mantener, siguiendo buenas prácticas de desarrollo y pruebas.

## Tecnologías Utilizadas
- **Java 17+**
- **JUnit 5** (framework de testing)
- **RestAssured** (testing de APIs REST)
- **Allure** (reportes de pruebas)
- **Maven** (gestión de dependencias y build)
- **Dotenv** (manejo de variables de entorno)

## Estructura del Proyecto
```
ApiTesting2/
├── src/
│   ├── main/java/           # (Reservado para código fuente principal, si aplicara)
│   └── test/java/           # Código de pruebas automatizadas
│       ├── api/endpoints/   # Lógica de requests a la API
│       ├── api/models/      # Modelos de datos usados en requests/responses
│       ├── api/tests/       # Casos de prueba automatizados
│       └── api/config/      # Configuración base de pruebas
├── pom.xml                  # Configuración de Maven y dependencias
├── .env                     # Variables de entorno (no versionado)
├── .gitignore               # Archivos y carpetas a ignorar en Git
├── README.md                # Documentación del proyecto
├── TestPlan.md              # Plan de pruebas y trazabilidad
```

## Ejecución de Pruebas

### Pre-requisitos
- Java 17 o superior instalado
- Maven instalado
- Acceso a la API que se va a testear, en este caso la API pública `https://simple-grocery-store-api.click`
- (Opcional) Archivo `.env` con el token de autenticación (`API_CLIENT_TOKEN`)

### Instrucciones para Windows y Mac

#### 1. Clonar el repositorio o abrir carpeta del proyecto
```sh
git clone <url-del-repositorio>
cd ApiTesting2
```

#### 2. Configurar variables de entorno (opcional)
Crea un archivo `.env` en la raíz del proyecto con el siguiente contenido si tienes un token:
```
API_CLIENT_TOKEN=tu_token_aqui
```

#### 3. Instalar dependencias y compilar el proyecto (solo la primera vez o si hay cambios en dependencias)
```sh
mvn clean install
```

#### 4. Ejecutar las pruebas
##### En Windows:
```sh
mvn test
```
##### En Mac/Linux:
```sh
mvn test
```

#### 5. Visualizar el reporte Allure (recomendado)

1. Instala la CLI de Allure (solo la primera vez):
   - [Guía oficial de instalación](https://docs.qameta.io/allure/#_installing_a_commandline)
   - En Windows: usa Scoop, Chocolatey o descarga el zip.
   - En Mac: `brew install allure`

2. Ejecuta:
   ```
   allure serve target/allure-results
   ```
   Esto abrirá el reporte en tu navegador.

> Nota: También puedes intentar con `mvn allure:report` y abrir `target/site/allure-maven-plugin/index.html`, pero la CLI es más confiable y multiplataforma.

## Buenas Prácticas y Consideraciones
- Los casos de prueba están documentados y trazados en `TestPlan.md`.
- Cada test tiene un ID único y una descripción clara.
- El código está modularizado y sigue el patrón Page Object para endpoints.
- Los reportes Allure permiten trazabilidad y análisis visual de los resultados.
- Se recomienda mantener actualizados los endpoints y modelos según la evolución de la API.
- Los tests son independientes y pueden ejecutarse en cualquier entorno compatible con Java y Maven.

## Contacto y Soporte
Realizado por Marcela Arce - Todos los derechos reservados.

_Actualizado al 26 de septiembre de 2025._
