# Light Detector

Proyecto final del curso de programación en Android dictado en la UNPA UARG.

Autor: Collareda Agustín

## Pantallas 

### MainActivity

Muestra el valor actual del sensor de luz ambiental del celular. 

Cuenta con dos botones:

- **+ New Registry**: Agrega un nuevo registro del sensor de luz ambiental. Almacena valor del sensor y fecha-hora del registro en una base de datos SQL.
- **History**: Navega a la pantalla HistoryActivity.

### HistoryActivity

Muestra una lista con todos los registros guardados. Si no habian registros guardados previamente, los genera.

Cuenta con los botones:

- **Send**: Activa un servicio en segundo plano que simula el envio de datos a un servidor. Muestra una notificación y bloquea los demas botones. Si se vuelve a apretar el boton, detiene el servicio. 
- **Clear**: Elimina todos los registros guardados.
- **Return**: Devuelve a MainActivity.
