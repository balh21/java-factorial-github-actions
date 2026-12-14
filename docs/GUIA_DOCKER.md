# Guía de Docker para el proyecto Factorial Web

## 1. Conceptos básicos
| Concepto | Significado | En este proyecto |
|---|---|---|
| Imagen | Plantilla inmutable con la app y su entorno | `factorial-web` |
| Contenedor | Instancia en ejecución de una imagen | `docker run ...` |
| Dockerfile | Receta para construir la imagen | `./Dockerfile` |
| Registro | Almacén de imágenes | GitHub Container Registry (ghcr.io) |
| Multi-etapa | Compila en una imagen y copia solo el resultado a otra más liviana | Etapa `build` (Maven) → etapa final (JRE) |

## 2. Requisitos
1. Docker Desktop instalado y en estado **Running** (Windows: WSL 2 activado).
2. Cuenta en hub.docker.com y sesión iniciada (Docker Desktop → *Sign in*; en terminal `docker login`).
3. VS Code con la extensión **Docker** (ms-azuretools.vscode-docker).
4. Comprobar: `docker --version` y `docker run hello-world`.

## 3. El Dockerfile explicado
| Línea | Qué hace |
|---|---|
| `FROM maven:3.9-eclipse-temurin-21 AS build` | Imagen con Maven y JDK 21 para compilar |
| `COPY pom.xml .` + `dependency:go-offline` | Descarga dependencias primero (aprovecha la caché de capas) |
| `COPY src ./src` + `mvn package -DskipTests` | Compila y genera `target/app.jar` |
| `FROM eclipse-temurin:21-jre-alpine` | Imagen final liviana, solo JRE |
| `adduser` / `USER app` | Ejecuta sin privilegios de administrador |
| `ENV PORT=8080` / `EXPOSE 8080` | Puerto de la aplicación |
| `HEALTHCHECK ... /salud` | Docker comprueba que la app responde |
| `ENTRYPOINT ["java","-jar","app.jar"]` | Comando de arranque |

## 4. Uso local (terminal de VS Code)
```bash
docker build -t factorial-web .                      # construir
docker run -d --name factorial-web -p 8080:8080 factorial-web   # ejecutar
curl http://localhost:8080/salud                     # {"estado":"ok"}
curl "http://localhost:8080/api/factorial?n=5"       # {"n":5,"factorial":120}
docker ps                                            # ver contenedores
docker logs factorial-web                            # ver el log
docker stop factorial-web && docker rm factorial-web # detener y borrar
```
Abrir http://localhost:8080 para usar la página.

## 5. Comandos útiles
| Comando | Uso |
|---|---|
| `docker images` | Listar imágenes |
| `docker ps -a` | Listar todos los contenedores |
| `docker exec -it factorial-web sh` | Entrar al contenedor |
| `docker rmi factorial-web` | Eliminar la imagen |
| `docker system prune` | Limpiar recursos sin uso |
| `docker run -e PORT=9000 -p 9000:9000 factorial-web` | Cambiar el puerto |

## 6. Despliegue continuo con GitHub Actions (GHCR)
1. **Permisos** (una sola vez): repositorio → *Settings* → *Actions* → *General* → *Workflow permissions* → **Read and write permissions** → *Save*.
2. Hacer `git push origin main`. El archivo `.github/workflows/cd.yml` se dispara solo con `main`.
3. Seguimiento: pestaña **Actions** → *Despliegue Continuo (CD)* → job `build-and-push` → check verde.
4. Resultado: en la columna derecha del repositorio aparece **Packages** → `factorial-web`.
5. Prueba de oro (descargar lo que construyó GitHub):
```bash
docker pull ghcr.io/<usuario-en-minusculas>/java-factorial-github-actions/factorial-web:latest
docker run -d -p 8080:8080 ghcr.io/<usuario-en-minusculas>/java-factorial-github-actions/factorial-web:latest
```
Si el paquete es privado: `docker login ghcr.io` con un token personal con permiso `read:packages`.

## 7. Solución de problemas
| Síntoma | Causa | Solución |
|---|---|---|
| `Cannot connect to the Docker daemon` | Docker Desktop apagado | Abrir Docker Desktop y esperar el estado Running |
| `COPY failed ... app.jar` | El JAR no se llamó `app.jar` | Verificar `<finalName>app</finalName>` en el pom.xml |
| `no main manifest attribute` | Falta la clase principal en el manifiesto | Revisar `maven-jar-plugin` (mainClass `ServidorWeb`) |
| `port is already allocated` | Puerto 8080 ocupado | Usar `-p 8081:8080` |
| CD falla con *denied* / 403 | Permisos de escritura del workflow | Activar *Read and write permissions* |
| `repository name must be lowercase` | Usuario con mayúsculas | El `cd.yml` ya convierte a minúsculas |
| La imagen tarda mucho en construir | Caché no aprovechada | Copiar `pom.xml` antes que `src` (ya aplicado) |

## 8. Buenas prácticas aplicadas
Construcción multi-etapa, imagen base ligera, usuario no root, `.dockerignore`, `HEALTHCHECK`, etiquetas `latest` y por commit (`github.sha`) para poder volver a una versión anterior.
