# Proyecto-SIUP

Programa en Java (Swing) que gestiona personas (estudiantes, docentes y externos), pagos, constancias y reembolsos, siguiendo el diagrama UML del proyecto y los Temas 1 al 7 del curso.

## Estructura del proyecto

```
Proyecto-SIUP/
├── source/        # código fuente (.java)
├── out/           # clases compiladas (se genera al compilar)
└── README.md
```

Los datos se guardan en `personas.dat` y `pagos.dat`, que se crean solos en la carpeta desde donde ejecutas el programa. Antes de cada escritura se copian a `personas_bak.dat` y `pagos_bak.dat`, y si al arrancar uno esta danado se recupera desde su copia. Para empezar de cero, borra los archivos `.dat`.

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

Las personas nuevas entran con su número de documento como usuario; la clave inicial es opcional (si se deja vacia es el documento) y cada usuario puede cambiarla con el boton "Cambiar clave".

## Crear cuenta desde el login

La pantalla de inicio tiene el boton "Crear cuenta nueva". Abre un formulario (tipo, nombres, documento de 8 digitos, los dos datos propios del tipo y la clave repetida). La cuenta se crea siempre con rol **Usuario**, su usuario es el documento y la clave es obligatoria. Los roles Cajero y Administrador solo los asigna un Administrador desde la pestana Personas. Codigo: `FormularioRegistro` y `GestorUsuarios.registrarUsuarioNuevo`.

## Interfaz

Colores guinda con fondo rosa muy claro; los colores de cada clase estan en `Estilo`. Solo usa lo visto en el Tema 6 (`JFrame`, `JPanel`, `JLabel`, `JButton`, `JTextField`, `JTextArea`, `JComboBox`, `JRadioButton`, `ButtonGroup`, `JOptionPane`, `FlowLayout`, `BorderLayout`, `GridLayout`, `Color` y `Font`). Las secciones Pagos y Personas se cambian con dos botones de la barra oscura, y todos los avisos y formularios emergentes son `JOptionPane`.

## Descuentos

Estudiante 20 %, Docente 10 % y Externo 0 %.

## Roles y permisos

| Rol           | Permisos |
|---------------|----------|
| Administrador | todos (crea personas y administradores, anula, aplaza, resuelve reembolsos y hace el respaldo manual) |
| Cajero        | registrar pago, procesar pago, aplazar, ver todo |
| Usuario       | ver sus propios datos y solicitar el reembolso de sus propios pagos |

## Reembolsos

1. El **titular del pago** (quien pago) entra con su cuenta y pulsa "Reembolsar" en un pago PAGADO. Nadie puede solicitarlo en nombre de otro.
2. El **Administrador** ve el boton "Pendiente" y acepta o rechaza. Solo al aceptar el pago pasa a REEMBOLSADO y suma al total reembolsado.

## Eliminar cuentas

El Administrador tiene el boton "Eliminar" en cada persona. Pide confirmacion, no permite eliminar la cuenta propia ni a quien tenga pagos pendientes o un reembolso por resolver, y conserva los pagos antiguos.

## Seguridad

- 3 intentos fallidos consecutivos en el login cierran el acceso.

## Archivos de texto

- `C-0001.txt`: constancia de un pago PAGADO (base, descuento y total).
- `C-0001.html`: la misma constancia como pagina HTML (se abre en el navegador).
- `Reporte_Caja.txt`: totales por estado y por metodo de pago, y cuantos pagos se registraron en la ejecucion actual.

El boton "Constancia" de un pago PAGADO ofrece tres opciones: generar el TXT, generar el HTML o ver la constancia (lee el TXT con `Scanner` y `FileReader` y lo muestra en un `JTextArea`; hay que generarlo antes).

## Personas: orden y busqueda

- El selector "Ordenar por" de la pestana Personas ordena la lista: Nombre (burbuja), Documento (insercion) y Tipo (seleccion); "Registro" respeta el orden de alta.
- Si en el buscador se escribe un documento completo (8 digitos), se usa busqueda binaria sobre la lista ordenada por documento.
- Los documentos se indexan en un `HashMap` (documento -> persona): si el documento ya existe, no se registra la persona.

## Donde esta cada tema

| Tema | Donde |
|------|-------|
| Arreglos, `Character.isDigit` y `charAt` | `ValidadorFormatos.soloDigitos`, `validarFecha`, `FILTROS`, `ORDENES`, `TIPOS` |
| `ArrayList` y `HashMap` | `GestorUsuarios`, `GestorPagos`, `RepositorioArchivos` |
| Ordenamientos (burbuja, insercion, seleccion) y busqueda binaria | `Ordenador` (usado desde `GestorUsuarios.buscar` y `ordenar`) |
| Interfaz propia | `Exportable` (implementada por `Pago`) |
| `protected` | constructor de `Persona` y `Persona.formatoDatos` (usado por las subclases en `toString`) |
| `equals` / `hashCode` | `Persona` (igualdad por nro. de documento) |
| Constructor sobrecargado con `this(...)` | `Pago` (con y sin fecha limite) |
| Variable y metodo de clase (`static`) | `GestorPagos.registradosEnEjecucion` y `getRegistradosEnEjecucion()` |
| `JTextArea`, `JRadioButton` y `ButtonGroup` | `PanelPagos` (motivo de anular/reembolsar, vista de constancia y estado inicial del pago) |
| Lectura y escritura de texto (`PrintWriter`, `Scanner`, `FileReader`) | `RepositorioArchivos.exportarTexto` y `leerTexto` |
| Serializacion de objetos (`ObjectOutputStream`, `ObjectInputStream`) | `RepositorioArchivos` (`personas.dat` y `pagos.dat`) |
