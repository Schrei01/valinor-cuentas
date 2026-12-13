# Valinor · Cuentas de la casa

## Android

La versión 1.5 incluye un diagnóstico de inicio. Mantén pulsado el icono de Valinor y selecciona «Diagnóstico» para copiar el registro o guardarlo como archivo de texto.

El repositorio incluye el código fuente. El script de compilación genera `Valinor.apk` en la raíz del proyecto. Los instaladores, las claves de firma y los datos de las cuentas quedan fuera de Git.

Desde la versión 1.3, Pasadía se elige en el desplegable y se suma por persona. Los importes están en pesos colombianos. Toca el nombre del producto en la cuenta para cambiar su precio unitario. El cambio afecta a todas las cuentas abiertas y futuras.

En la versión 1.1, toca «Agregar producto ▾» y elige un producto para sumar una unidad. Si ya estaba en la cuenta, se incrementa la misma fila. Al restar la última unidad desaparece la fila. Puedes volver a añadirla desde el menú.

Pasa Valinor.apk al celular con Android 8 o posterior y ábrelo desde Archivos para instalarlo. Abre Valinor, toca Nueva cuenta y acepta el nombre sugerido o escribe uno. Usa + y − en cada producto. Vuelve a Cuentas para cambiar de mesa. Editar permite cambiar el nombre. Eliminar cuenta está al final de la lista de productos.

Los datos se guardan en la aplicación, sin internet. Desinstalar o borrar los datos de la aplicación elimina las cuentas. La versión web tiene datos independientes.

Para compilar en este PC con JDK 21 y Android SDK 36 usa `powershell.exe -NoProfile -ExecutionPolicy Bypass -File android\build.ps1`. Conserva la clave de firma valinor.p12 y su archivo .secret en la carpeta .android del usuario de Windows para futuras actualizaciones. El secreto está protegido con la cuenta de Windows actual.

## Versión web

App en español para abrir cuentas por mesa o persona y anotar consumos. Incluye los 12 productos solicitados, nombres automáticos, cambio de nombre, cantidades con botones + y −, filtros, búsqueda y eliminación con confirmación. No maneja inventario ni precios.

## Abrir

Con Node.js 20 o superior, desde esta carpeta:

```sh
node server.mjs
```

Abre http://localhost:3000 en el navegador. También puedes ejecutar `npm start` si tienes npm. Para usar otro puerto, configura la variable de entorno `PORT`.

## Datos

Las cuentas se guardan automáticamente con localStorage en el mismo navegador y dirección. No hay servidor de datos ni sincronización entre dispositivos. Borrar los datos del navegador elimina las cuentas. No uses navegación privada para conservarlas. Mantén la misma dirección y puerto para volver a verlas.

La app no necesita instalar dependencias. Las fuentes de Google son opcionales: si no hay conexión se usan las fuentes del sistema. Las ilustraciones se incluyen como SVG en la app.

## Verificación

```sh
node --test
```
