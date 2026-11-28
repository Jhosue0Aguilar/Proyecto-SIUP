# Proyecto-SIUP

Programa en Java (Swing) que gestiona personas (estudiantes, docentes y externos), pagos, comprobantes y reembolsos, siguiendo el diagrama UML del proyecto.

## Estructura del proyecto

```
Proyecto-SIUP/
├── source/        # código fuente (.java)
├── out/           # clases compiladas (se genera al compilar)
└── README.md
```

Los datos se guardan en `personas.txt` y `pagos.txt`, que se crean solos en la carpeta desde donde ejecutas el programa. Para empezar de cero, borra esos dos archivos.

## Cómo ejecutar

1. Clona el repositorio y entra a la carpeta:
```bash
git clone https://github.com/Jhosue0Aguilar/Proyecto-SIUP
cd Proyecto-SIUP
```

2. Compila el código:
```bash
mkdir -p out
javac -d out source/*.java
```

3. Ejecuta el programa:
```bash
java -cp out Main
```

En Windows, si `mkdir -p` no funciona, crea la carpeta `out` a mano y usa los otros dos comandos igual.

## Usuarios de prueba

| Usuario    | Clave   | Rol           |
|------------|---------|---------------|
| `admin`    | `1234`  | Administrador |
| `yamenflo` | `67123` | Cajero        |

Las personas nuevas entran con su número de documento como usuario y como clave.

## Roles y permisos

| Rol           | Permisos |
|---------------|----------|
| Administrador | todos |
| Cajero        | registrar pago, procesar pago, ver todo |
| Usuario       | ninguno (solo ve sus propios datos) |
