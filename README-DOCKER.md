# Despliegue con Docker

Este proyecto está configurado para desplegarse usando Docker y Docker Compose.

## Requisitos Previos

- Docker Desktop instalado
- Docker Compose instalado

## Estructura de Archivos Docker

- `Dockerfile`: Define la imagen de la aplicación Spring Boot
- `docker-compose.yml`: Orquesta los servicios (aplicación + SQL Server)
- `application-docker.yml`: Configuración específica para el perfil Docker
- `.dockerignore`: Archivos a excluir del contexto de build
- `init-db.sql`: Script opcional de inicialización de base de datos

## Despliegue

### 1. Construir y levantar los servicios

```bash
docker-compose up -d
```

Este comando:
- Construye la imagen de la aplicación
- Descarga la imagen de SQL Server
- Crea la red y volúmenes necesarios
- Inicia ambos contenedores

### 2. Ver los logs

```bash
# Ver logs de todos los servicios
docker-compose logs -f

# Ver logs solo de la aplicación
docker-compose logs -f app

# Ver logs solo de la base de datos
docker-compose logs -f sqlserver
```

### 3. Detener los servicios

```bash
docker-compose down
```

### 4. Detener y eliminar volúmenes (elimina datos)

```bash
docker-compose down -v
```

## Acceso a los Servicios

- **Aplicación**: http://localhost:8080
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **SQL Server**: localhost:1433
  - Usuario: `sa`
  - Password: `YourStrong@Passw0rd`

## Configuración

### Variables de Entorno

Puedes modificar las siguientes variables en `docker-compose.yml`:

```yaml
environment:
  - DB_HOST=sqlserver
  - DB_PORT=1433
  - DB_NAME=BankTest
  - DB_USER=sa
  - DB_PASSWORD=YourStrong@Passw0rd
```

### Inicialización de Base de Datos

Si necesitas ejecutar scripts SQL al iniciar la base de datos, puedes modificar el archivo `init-db.sql` y montar el volumen en docker-compose.yml:

```yaml
services:
  sqlserver:
    volumes:
      - ./init-db.sql:/docker-entrypoint-initdb.d/init.sql
```

## Comandos Útiles

### Reconstruir solo la aplicación

```bash
docker-compose up -d --build app
```

### Acceder al contenedor de la aplicación

```bash
docker exec -it testproject-app sh
```

### Acceder al contenedor de SQL Server

```bash
docker exec -it sqlserver-db bash
```

### Conectarse a SQL Server desde el contenedor

```bash
/opt/mssql-tools/bin/sqlcmd -S localhost -U sa -P YourStrong@Passw0rd
```

## Notas Importantes

1. **Contraseñas**: Cambiar la contraseña por defecto `YourStrong@Passw0rd` en producción
2. **Persistencia**: Los datos de SQL Server se almacenan en el volumen `sqlserver-data`
3. **Health Check**: La aplicación espera a que SQL Server esté completamente iniciado antes de arrancar
4. **Puerto**: La aplicación está expuesta en el puerto 8080

## Troubleshooting

### La aplicación no puede conectarse a la base de datos

Verificar que el contenedor de SQL Server esté saludable:

```bash
docker-compose ps
```

### Ver logs detallados

```bash
docker-compose logs -f app
```

### Reiniciar desde cero

```bash
docker-compose down -v
docker-compose up -d --build
```
