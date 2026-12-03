# Cambios

Formato basado en [Keep a Changelog](https://keepachangelog.com/es-ES/1.1.0/).

## [5.9.2] · 2026-12-03
### Corregido
- Lista pública de spam: se añaden las copias vigentes de la lista (Darkvus/lista-telefonos-spam, además de la original) y varios de sus archivos, para que la descarga funcione aunque uno desaparezca.

## [5.9.1] · 2026-12-03
### Corregido
- La lista pública de spam daba «Respuesta 404». Ahora prueba varias direcciones y, si ninguna responde, lo explica con claridad. Nuevo ajuste **Dirección de la lista** para poner otra (archivo de texto o VCF por https).

## [5.9.0] · 2026-12-03
### Añadido
- **Bloqueo por prefijo:** los números que empiezan por 400 se bloquean automáticamente (editable en Ajustes → Llamadas y spam → Bloquear prefijos). Tus contactos nunca se bloquean por regla automática.
- **Bloqueo antes de sonar:** Acta filtra las llamadas entrantes como marcador predeterminado (servicio de filtrado de llamadas), así que el teléfono no suena y no se desvía a ninguna otra aplicación.
- **Lista pública de spam:** descarga una vez al día una lista pública de números reportados como spam y los bloquea solos. Solo descarga: ningún número tuyo sale del móvil. Se puede desactivar en Ajustes.
- **Llamadas bloqueadas:** nueva entrada arriba de Recientes con todas las llamadas bloqueadas (antes «Papelera de spam»).
### Cambiado
- El marcador oculta el teclado del sistema al abrir la pestaña Teclado y no lo deja aparecer.

## [5.8.1] · 2026-12-03
### Corregido
- **Llamadas que no se guardaban:** si al colgar se había perdido la conexión ADB, la grabación de ambas voces se descartaba. Ahora el audio se conserva en el dispositivo y se recupera solo en cuanto vuelve la conexión (aviso «Grabación recuperada»).
- Si una llamada no se puede grabar (micrófono ocupado, sin conexión o audio inválido) ahora llega un aviso «Llamada no grabada» con el motivo, en lugar de perderse en silencio.
- Si la llamada terminaba mientras la grabación aún estaba arrancando, se quedaba sin cerrar y bloqueaba las siguientes; ahora se cierra y se guarda.

## [5.8.0] · 2026-11-30
### Añadido
- **Varios participantes en la transcripción:** la IA reparte lo que se dice entre todas las personas de la llamada (no solo dos: llamadas a tres, altavoz con gente al lado, alguien que se une) y pone el nombre de cada una en la transcripción cuando se presenta o la nombran («soy Marta», «te paso con Luis»). Si no se sabe, aparece como «Persona 2», «Persona 3»… Tus frases siguen identificándose por el audio como «Tú». El resumen y las tareas tienen en cuenta quién dijo qué.

## [5.4.1] · 2026-11-23
### Cambiado
- Se retira el agente de voz «Hola Acta» (versiones 5.5.0 a 5.7.0) y se vuelve al código de la 5.4.0, con control de llamadas perdidas, foto y fondo por contacto, velocidad de reproducción y widgets de contacto. Es una versión nueva (número de compilación mayor) para que se instale encima de las anteriores.

## [5.4.0] · 2026-11-23
### Añadido
- **Control de llamadas perdidas:** al perder una llamada llega un aviso con *Llamar*, *En 15 min* y *Más* (llamar, WhatsApp o historial). En Recientes aparece un aviso fijo con los números que te llamaron y aún no has devuelto, y una pantalla con todos (últimos 14 días) para llamar, escribir por WhatsApp, programar o descartar. Dejan de estar pendientes en cuanto hablas con esa persona. Se puede desactivar en Ajustes → Llamadas y spam.
- **Programar una llamada desde el teclado:** escribe un número, mantén pulsado sobre él y elige *Programar llamada*.

## [5.3.0] · 2026-11-23
### Añadido
- **Velocidad de reproducción:** un botón junto al reproductor de cada llamada cambia entre 1×, 1,5× y 2× sin alterar el tono de la voz. Se recuerda la última elegida.
- **Foto de perfil por contacto:** desde la ficha de la persona (o tocando su avatar) puedes elegir una imagen. Se ve en el historial, los contactos, el detalle de la llamada y la pantalla de llamada.
- **Fondo de la pantalla de llamada por contacto:** cada persona puede tener su propia imagen de fondo cuando llama o la llamas.
- Las imágenes se guardan solo en el almacenamiento privado de Acta y no modifican los contactos del teléfono.

## [5.2.3] · 2026-11-22
### Añadido
- **Menú al pulsar un contacto del widget:** en vez de llamar directamente, sale un desplegable con *Llamar*, *Enviar WhatsApp* y *Ver historial* de ese contacto.
- **Widget de contacto 1×1:** un solo contacto en una celda, con el mismo desplegable al pulsarlo.

## [5.2.2] · 2026-11-22
### Mejorado
- **Límite de uso de Groq:** cuando el plan gratuito alcanza su límite, Acta lee cuánto hay que esperar, lo muestra («Reintento automático en 12 min») y vuelve a intentarlo sola, hasta 15 minutos de espera. Si Groq pide más, indica cuánto falta.
- **Sin repetir la transcripción:** si el resumen falla después de transcribir, el siguiente intento reutiliza la transcripción ya hecha (se guarda unas horas en la memoria privada de la app) y no vuelve a gastar minutos de audio.

## [5.2.1] · 2026-11-21
### Eliminado
- **Aviso de versiones nuevas:** la app ya no consulta GitHub ni ningún otro servidor para buscar actualizaciones. Ahora Acta solo se conecta a internet si activas la IA con tu clave de Groq. Al actualizar se cancela la tarea programada de la versión anterior.

## [5.2.0] · 2026-11-21
### Añadido
- **Añadir a contactos tras la llamada:** si alguien que no está en tus contactos se presenta en la conversación, al terminar el análisis con IA aparece una notificación para añadirlo con su nombre y número ya rellenados (también en «Añadir a contactos» de la ficha de la llamada). Necesita la IA activada.
- **Botón «Contexto» durante la llamada:** resumen en pantalla de quién es esa persona según vuestras llamadas anteriores (de qué habéis hablado y qué queda pendiente). Funciona sin conexión.
- **«Llamando…»** en pantalla mientras suena una llamada saliente (antes mostraba «Elige la tarjeta» por error).
- **Reducir el peso de grabaciones antiguas** (Ajustes › Almacenamiento).
### Mejorado
- **Audios mucho más ligeros:** la grabación con ambas voces se guarda en AAC mono de 24 kbps (unas 10 veces menos que antes) en lugar de WAV sin comprimir; las demás rutas también bajan de bitrate. La IA sigue distinguiendo quién habla y admite llamadas más largas.
### Corregido
- Con Bluetooth conectado, al pasar a altavoz el botón de audio vuelve a ofrecer Bluetooth.

## [5.1.7] · 2026-11-21
### Añadido
- Aviso de versiones nuevas (versión completa): una vez al día Acta consulta la API pública de GitHub y, si hay una versión más reciente, te lo notifica con un enlace a la página oficial. No envía datos tuyos (GitHub solo ve la IP). Se desactiva en Ajustes › «Avisar de versiones nuevas».

## [5.1.6] · 2026-11-20
### Seguridad
- La clave de Groq se guarda ahora cifrada con el Android Keystore (antes, en claro dentro de los datos privados de la app). Las claves guardadas con versiones anteriores se migran solas.
- Se quitó de un comentario del código un número de teléfono de ejemplo con formato real.
### Añadido
- En Ajustes: enlaces a Instagram y TikTok de Acta y un apartado de donaciones voluntarias con Bitcoin (solo en la versión completa).

## [5.1.5] · 2026-11-20
### Añadido
- Al instalar, el tutorial se abre solo. Si sales de él puedes usar la app, pero un aviso amarillo «Termina el tutorial de instalación» permanece hasta completarlo.

## [5.1.4] · 2026-11-20
### Añadido
- El tutorial pide primero «Permitir ajustes restringidos» (Android 13+), necesario para poder fijar Acta como app de teléfono cuando se instala fuera de la tienda.

## [5.1.3] · 2026-11-20
### Corregido
- El botón «Establecer» de app de teléfono predeterminada del tutorial y del aviso inicial: si Android no muestra el diálogo (p. ej. tras rechazarlo), abre los ajustes de apps predeterminadas.
- El enlace de Acta Conexión del tutorial ahora se abre al tocarlo y lleva a la página de la última versión.

## [5.1.2] · 2026-11-20
### Corregido
- La app se cerraba al abrirla si no se había concedido el permiso de contactos. Ahora se abre siempre y ofrece conceder los permisos desde el aviso superior.

### Añadido
- Pantalla de error: si la app falla, muestra el motivo exacto y permite copiarlo para el aviso de errores. El texto no sale del teléfono.

## [5.1] · 2026-11-20
### Añadido
- Proyecto de código abierto (GPL-3.0-or-later), publicado en GitHub con compilación y versiones automáticas.
- El tutorial se integra con **Acta Conexión**, el programa de Windows que activa la grabación y la reactiva tras reiniciar el móvil. Se mantiene la vía manual (adb).
- Enlace al código fuente en Ajustes.

### Cambiado
- Las descargas del tutorial apuntan al repositorio del proyecto.

## [5.0] y anteriores
- Borrado programado de audios, borrado en lote y favoritos.
- Tutorial inteligente que detecta el progreso; acceso sin bloqueos al instalar desde cero.
- Grabación de ambas voces con cliente ADB propio, IA opcional (Groq), buscador, ficha de persona, llamadas programadas, doble SIM, widgets.
