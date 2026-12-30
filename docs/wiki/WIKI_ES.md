<p align="center">
  <a href="WIKI.md"><img alt="Read in English" src="https://img.shields.io/badge/Language-English-7c3aed?style=for-the-badge"></a>
</p>

# Wiki de KoHs Inventory Tweaks

Esta guía corresponde a **KoHs Inventory Tweaks 2.0.x para Minecraft 26.4.1, 26.4, 26.3, 26.2, 26.1.2, 26.1.1, 26.1 y 1.21.11**. El mod es el sucesor de **KoHs Inv Cursor**, y desde la 2.0.0 lleva **Herzium** dentro.

Desde el 26 de septiembre de 2026 el mod da soporte a Minecraft 1.21.11 y posteriores. Las versiones para 1.21.10 siguen disponibles en Modrinth como versiones archivadas, pero ya no reciben correcciones.

## Contenido

- [Requisitos](#requisitos)
- [Abrir la configuración](#abrir-la-configuración)
- [Interfaz principal](#interfaz-principal)
- [Cursor Landing](#cursor-landing)
- [Velocidad: Herzium y el inventario](#velocidad-herzium-y-el-inventario)
- [El orden de la barra](#el-orden-de-la-barra)
- [Customization](#customization)
- [Fondos personalizados](#fondos-personalizados)
- [GUI Scaler](#gui-scaler)
- [Item Highlighter](#item-highlighter)
- [Next Gen KoHs Inventories](#next-gen-kohs-inventories)
- [Resource packs](#resource-packs)
- [Visibilidad de jugadores](#visibilidad-de-jugadores)
- [Crystal Tweaks](#crystal-tweaks)
- [Guardado y archivos](#guardado-y-archivos)
- [Solución de problemas](#solución-de-problemas)

## Requisitos

- Minecraft Java Edition 26.4.1, 26.4, 26.3, 26.2, 26.1.2, 26.1.1, 26.1 o 1.21.11.
- Fabric Loader 0.19.3 o superior; 0.20 o superior en la 26.4.
- Fabric API correspondiente a la versión de Minecraft seleccionada.
- Java 25 o superior para Minecraft 26.x; Java 21 o superior para Minecraft 1.21.11.
- Mod Menu es opcional, pero recomendado para acceder a la configuración.

El mod funciona del lado del cliente. Un servidor Vanilla no necesita instalarlo.

Si tenías **Herzium** como mod aparte, quita su jar de la carpeta `mods`: ahora viene aquí dentro. Con los dos solo corre este, y se conservan los ajustes de ambos.

La interfaz está en inglés, español y ruso, también en ruso prerreforma. La elige el idioma de Minecraft.

## Abrir la configuración

1. Entra a un mundo o servidor.
2. Pulsa **Y**, la tecla predeterminada del menú de configuración.
3. Puedes cambiarla en **Más** o desde los controles de Minecraft.

También puedes abrir el menú desde **Mods → KoHs Inventory Tweaks → Configuración** si tienes Mod Menu instalado.

Desde el menú principal también se abre, con Mod Menu. Las partes que se dibujan con tus objetos o sobre el mundo (**Forma**, **Colores**, **Fondo**, **Objetos**, **Jugadores** y **Alrededor**) esperan a que estés en uno.

## Interfaz principal

Tu propio inventario está en el centro y es el menú. Toca una parte y sus opciones salen a la derecha:

| Toca | Abre |
| --- | --- |
| El marco o las casillas | **Colores** |
| El mundo de alrededor | **Fondo** |
| La esquina de abajo a la derecha | **Tamaño** |
| Tu jugador | **Jugadores** |
| La barra | **Barra** |
| La cuadrícula de crafteo | **Velocidad** |
| La armadura | **Objetos** |
| El libro verde | **Velocidad**, en Ocultar libro de recetas |

Las mismas partes, y las que no tienen un sitio en el inventario (**Puntero**, **Forma**, **Cristales**, **Alrededor**, **Más** y **KoHs**), están en la columna de la izquierda. También funciona al revés: con el puntero en una opción, se ilumina en el inventario el sitio del que trata.

- Cada cambio se ve y se guarda en el momento: no hay nada que guardar. Las flechas de arriba, o `Ctrl+Z` y `Ctrl+Y`, lo deshacen y lo rehacen.
- Una pequeña runa junto a una opción dice que no está como venía. Tócala para devolverla, o **Restablecer** para devolver la parte entera.
- Mantén pulsado el ojo de arriba para ver cómo se vería Vanilla.
- Escribe en cualquier momento para buscar una opción por su nombre o por lo que hace.
- Con el teclado: arriba y abajo recorren las opciones, izquierda y derecha las cambian, Intro las pulsa y Tab pasa a la parte siguiente.

Lo que hace cada opción se lee debajo de ella si hay sitio, y si no, en un lugar fijo del panel o al lado de la opción.

## Cursor Landing

Cursor Landing permite escoger el punto exacto donde aparecerá el cursor al abrir una pantalla compatible.

### Configurar una posición

1. Abre **Puntero**.
2. Debajo de la imagen, elige el inventario, el cofre, el cofre doble, la caja de shulker, el cofre de Ender o el barril.
3. Haz clic o arrastra en la imagen: la cruz va a donde la pongas. Mientras la sujetas, dos líneas cruzan la imagen entera para alinearla con las casillas.

Las coordenadas se guardan de forma normalizada, por lo que se adaptan al tamaño de ventana y a la escala GUI.

### Activar o desactivar contenedores

Cada contenedor tiene su interruptor, **Punto propio**. Si está desactivado, ese contenedor conserva el cursor Vanilla aunque exista una posición guardada.

**Volver al centro** olvida el punto del que está en la imagen, y **Restablecer**, los de todos.

## Velocidad: Herzium y el inventario

**Velocidad** es una mesa de crafteo. Sus ingredientes son los interruptores de este apartado, y lo que sale es Herzium: la barra y el inventario sin la espera. Apunta a un ingrediente y la mesa lo representa a cámara lenta, con Herzium y sin él. Pulsa ahí las teclas de tu barra y te dice cuántos milisegundos tardó cada una en llegar a la pantalla y cuántos habría tardado el tick de Minecraft.

Minecraft da 20 ticks por segundo y lee tus teclas en ellos, así que lo que hace una tecla se ve hasta 50 ms después. Ninguno de estos interruptores adelanta un tick, y nada se envía antes de lo que lo enviaría Minecraft.

### La barra

| Interruptor | Qué hace |
| --- | --- |
| **Vista previa de la barra** | La barra, la mano y el nombre del objeto enseñan la tecla que pulsaste en el siguiente fotograma. Solo es dibujo: la casilla de verdad cambia en el tick. |
| **Recuperar la vista previa** | Si la vista previa y el juego no coinciden alguna vez, la vista previa se detiene, y con esto vuelve a los tres segundos. |
| **Vista previa del cambio de mano** | El cambio se dibuja al momento, no tu ping después. Si el servidor no lo ha confirmado en medio segundo, la pantalla vuelve a mostrar los objetos reales. |
| **Sin bajada al equipar** | Los objetos aparecen en la mano al momento, sin bajar y subir. |
| **También objetos de combate** | Lo mismo para espadas, hachas, mazas y los demás objetos de combate. Viene desactivado: esa animación es como Minecraft enseña que el ataque se recarga. |
| **Primer golpe al cerrar** | Minecraft ignora el botón de atacar hasta un tick entero después de cerrar cualquier ventana, y lo sigue ignorando mientras lo mantengas. Ese golpe sale en el tick siguiente. |
| **Indicador de ataque fluido** | Avanza cada fotograma dentro del tick, y nunca enseña más carga de la que tendría el golpe. |
| **Rebote de la ranura** | El objeto de la casilla que eliges hace el pequeño rebote de un objeto que llega. |

### Inventario superrápido

El inventario sale en el siguiente fotograma tras su tecla, o tras un botón del mouse asignado a él, y no en el tick siguiente. También en una pelea: con una tecla de la barra, un clic, un escudo levantado o un bloque a medio picar en el mismo tick, la ventana sale al momento y el tick hace después lo que tenía que hacer, en el orden de Minecraft.

Sigue esperando al tick cuando abrir antes cambiaría lo que hace Minecraft:

- en el mismo instante se pulsó otra tecla que Minecraft atiende antes del inventario: perspectiva, cámara suave, interacciones sociales y las barras guardadas del Creativo (desde 26.1 también la que oculta el HUD, y desde 26.2 chat, comandos y logros);
- en el mismo instante se pulsó la tecla de otro mod, o una que comparte la tecla del inventario;
- la ventana no está activa.

La línea bajo la opción dice el motivo cada vez que una apertura esperó, y el registro las cuenta al salir de un mundo.

Solo la pantalla se adelanta. Lo que haces en ella antes de que su tick haya corrido se guarda hasta que ha corrido, y entonces se atiende en el mismo orden y con el mismo ritmo, sobre la casilla que estaba bajo el puntero cuando lo hiciste. El servidor recibe el orden de paquetes de un cliente Vanilla, y nunca un clic de contenedor de un jugador al que todavía ve esprintando o con una tecla de movimiento pulsada.

Los inventarios que controla el servidor siguen el camino de Minecraft. Mantener la tecla del inventario nunca lo abre y cierra una y otra vez.

### Los atajos, donde está el puntero

F, 1-9, Q y Ctrl+Q actúan sobre la casilla que está bajo el puntero cuando las pulsas, en tu inventario y en todos los contenedores. Minecraft usa la del último fotograma, que tras un movimiento rápido es otra. Desde la 26.4 Minecraft lo hace solo y no hay interruptor.

### Salir con las teclas de movimiento

Desactivada por defecto. Una tecla de movimiento pulsada en tu inventario o en un contenedor lo cierra, y la misma pulsación empieza el movimiento como en el mundo. El cierre sale antes que el movimiento, el orden que obtienes al pulsar Escape y luego andar. Los cuadros de texto, como el nombre del yunque o la búsqueda de recetas, conservan sus teclas.

### Inventario estable

Activada por defecto. En un servidor con ping, el servidor responde casi cada clic con el inventario entero, porque otra cosa lo cambió mientras el clic viajaba: en una pelea basta con que la armadura pierda durabilidad en cada golpe. Cuando un segundo clic llega dentro del ping, la respuesta al primero llega después de que el segundo ya se mostró, y Vanilla hace parpadear esa ranura hacia atrás hasta que llega la segunda respuesta.

Con Inventario estable, mientras tu inventario o un contenedor está abierto, las ranuras que cambiaron tus clics todavía en camino siguen mostrando esos clics. Todas las demás muestran la respuesta del servidor al instante, igual que cualquier ranura que el servidor actualiza por su cuenta: un tótem que salta, la armadura que se gasta, un objeto que recoges. Cuando cada clic tiene su respuesta, en pantalla queda la última palabra del servidor; en cuanto se cierra la pantalla, es lo único que queda. No cambia nada de lo que se envía al servidor.

### Ocultar libro de recetas

Desactivada por defecto. Quita el botón verde del libro de recetas y mantiene el libro cerrado en el inventario, la mesa de crafteo, el horno, el ahumador y el alto horno, para que un clic perdido nunca lo abra y desplace el inventario. Tu ajuste guardado del libro no se toca y no se envía nada al servidor: al desactivar la opción el libro vuelve como lo dejaste.

### Arreglos siempre activos

Arreglan bugs de Minecraft y no tienen interruptor:

- El doble clic ya no se queda pegado: un tercer clic rápido coloca la pila que recogió, colocar y hacer Mayús+clic mueve una sola pila, un arrastre empezado por un doble clic reparte los objetos y un doble clic soltado sobre otra ranura no recoge ahí.
- Un arrastre rápido pasa por todas las casillas entre dos fotogramas, también con pocos fotogramas por segundo.
- Un contenedor cerrado con sus últimos clics todavía en camino al servidor no deja objetos que no están.
- Mantener F o un número sobre una ranura la intercambia una vez en lugar de ir y volver al ritmo de repetición del teclado. La tecla de soltar sigue repitiendo.
- Las teclas de inventario y de soltar asignadas a botones del mouse cierran contenedores y sueltan objetos como sus teclas del teclado.
- El jugador del inventario se mueve tan fluido como en el mundo.
- Un sprint o agacharse en modo alternar asignado a un botón del mouse vuelve tras cerrar una pantalla.

### Reducir el movimiento visual del inventario

Reduce el movimiento cosmético: el rebote de los botones de recetas, el regreso de objetos, el movimiento del libro de encantamientos y la animación de fondos personalizados, que muestran un frame estático. Los indicadores de progreso, las opciones de recetas y el brillo de objetos encantados siguen siendo Vanilla; las opciones de accesibilidad de Minecraft ya controlan su velocidad e intensidad. También apaga el pulso de Visibilidad de jugadores.

Antes de 1.0.12 esta opción se llamaba **Eliminar absolutamente todas las animaciones del inventario**; el valor guardado se conserva. No modifica la lógica del servidor, la propiedad de objetos ni las transacciones.

### Medido

- **Medidor de respuesta** enseña en la esquina de la pantalla cuánto tardó tu última tecla de la barra en llegar a la pantalla y al tick.
- **Monitor de forma del tick** cuenta, en los paquetes que envía tu cliente y los cause el mod que los cause, lo que un servidor puede distinguir de Minecraft: un cambio de casilla después de un clic del mismo tick, la misma casilla dos veces seguidas y dos colocaciones en un tick. Las dos primeras tienen que quedarse en 0.

## El orden de la barra

En **Barra**, **Qué tecla gana**. En un mismo tick pueden llegar varias teclas de la barra, y solo puede ganar una casilla:

| Orden | Qué casilla gana | 9 y luego 1 |
| --- | --- | --- |
| **La última** (de fábrica) | La que pulsaste la última | 1 |
| **Vanilla** | La mayor | 9 |
| **La menor** | La menor | 1 |

Esto cambia la casilla de verdad, así que el servidor ve otra distinta de la que habría enviado Minecraft: respeta sus reglas, y elige **Vanilla** para quedarte con el orden de Minecraft. Con **La última**, cada clic sale además con el objeto de su propia tecla. Un clic puede esperar un tick; ninguno sale antes y ninguno se crea.

## Customization

Los colores están en **Colores**, la imagen y la oscuridad en **Fondo**, y las pestañas, descripciones y botones en **Alrededor**. Las flechas de debajo de la imagen, o la rueda encima de ella, alternan entre:

- Inventory.
- Single Chest.
- Double Chest.
- Barrel.
- Ender Chest.

Estos ajustes afectan al inventario y a los contenedores compatibles.

### Cambiar el marco del inventario

1. Localiza **Inventory frame**.
2. Escoge un color en la paleta.
3. Ajusta **Opacity** entre 0 y 255.

Una opacidad de `0` vuelve transparente la capa de marco; `255` la vuelve completamente visible.

### Cambiar los marcos de slots

1. Localiza **Slot frames**.
2. Escoge el color.
3. Ajusta su opacidad.

Esta capa modifica la apariencia del slot sin recolorear el modelo del objeto que contiene.

### Restablecer

**Reset** devuelve colores, opacidades, fuente de textura y fondo personalizado a sus valores iniciales.

### Pestañas, descripciones y botones

**Alrededor** lleva el aspecto del inventario a lo que lo rodea.

- **Pestañas:** **Igualar todo** da a las pestañas del creativo, las del libro de recetas, las barras de desplazamiento (con las flechas de página de Fabric) y los paneles de efectos el color y la imagen de fondo del inventario. **Igualar color** solo su color, **Propio** un color y una opacidad tuyos, y **Vanilla** las deja como están. Un interruptor por cada parte decide cuáles lo siguen.
- **Descripciones de ítems** (activadas de serie): el fondo y el marco de las descripciones siguen a un inventario personalizado o a tus colores. Un ítem con un estilo de descripción propio lo conserva, y los colores del texto no cambian, porque distinguen rareza y encantamientos. **En todos los menús** las cambia también fuera de los contenedores.
- **Botones de menús** (desactivados de serie): da color a los botones de Minecraft en todos los menús.

Los títulos de los contenedores se aclaran solos cuando el panel de detrás es oscuro.

## Fondos personalizados

Selecciona **Choose file** dentro de **Custom inventory background**. Antes de importar cualquier archivo se abre una pantalla de recorte obligatorio con proporción **176:166**.

- Arrastra la imagen para encuadrarla.
- Usa el control de zoom.
- Pulsa **Apply Crop** para procesarla.

### Formatos y límites

| Tipo | Formatos | Límites |
|---|---|---|
| Imagen | PNG, JPG, JPEG, BMP | Máximo 32 MB y 2048 px por dimensión |
| Animación | GIF | Máximo 32 MB, 2048 px por dimensión y 100 frames |
| Video | MP4, MOV con contenido compatible con JCodec | 1–10 segundos, mínimo 176×166, máximo 64 MB y 2048 px |

Los videos se decodifican localmente a 10 FPS y se guardan como un GIF en bucle. No se sube el archivo a servicios externos.

Los fondos importados se almacenan en:

```text
config/kohs_inventory_tweaks/backgrounds/
```

El slider **Background opacity** controla solamente el fondo personalizado.

## GUI Scaler

GUI Scaler modifica el inventario del jugador sin cambiar la escala GUI global de Minecraft ni la hotbar. Puede aplicar la misma escala a cofres simples, cofres dobles, Shulker Boxes, barriles y Ender Chests.

1. Abre **Tamaño**. La imagen es tu ventana en pequeño, con el inventario tan grande en ella como se verá.
2. Tira de la esquina del inventario, o usa el deslizador, entre **65 % y 315 %**. Una instalación nueva y Restablecer comienzan en **200 %**.
3. **Verlo a tamaño real** lo enseña sobre el mundo con un deslizador al lado.

**Usar escala del inventario en todos** da el mismo tamaño a los contenedores compatibles, y viene activado. Con **Perfiles de escala por contenedor** cada uno tiene el suyo: elígelo debajo de la imagen y tira de su esquina.

El inventario, los slots, objetos, textos y modelo del jugador se escalan como una sola unidad. El máximo efectivo se reduce automáticamente si la ventana o el libro de recetas no tienen espacio suficiente.

Al desactivar el scaler principal, el inventario y los contenedores compatibles vuelven a obedecer la escala GUI Vanilla.

## Item Highlighter

### Añadir un objeto

1. Abre **Objetos**.
2. Toca un objeto de tu inventario: destaca al momento y sus colores salen al lado.
3. Para uno que no lleves encima, abre **Todos los objetos del juego**, que tiene buscador.
4. Toca un objeto de la lista para cambiar cómo destaca, o para que deje de hacerlo.

Se pueden guardar hasta 256 objetos diferentes.

### Colores

- **Slot background:** color detrás del objeto.
- **Item border:** borde exterior del resaltado.

La textura y el modelo del objeto no se recolorean.

### Hotbar

Activa **Hotbar** para mostrar el resaltado del objeto también en la hotbar del HUD.

### Dynamic

Con **Dynamic** activo, los objetos coincidentes permanecen Vanilla mientras el cursor no esté sobre uno de ellos. Al colocar el cursor sobre un ejemplar, todos los objetos configurados con ese mismo identificador se iluminan; al retirarlo vuelven inmediatamente al aspecto Vanilla.

La detección usa el `hoveredSlot` calculado por Minecraft antes de renderizar los slots, por lo que funciona tanto en las previews como en inventarios reales.

### Done, Reset y Remove item

- **Done:** guarda y vuelve al selector.
- **Reset:** conserva el objeto, pero restaura sus colores y opciones.
- **Remove item:** elimina ese objeto del resaltador.
- **Reset All:** elimina toda la lista de objetos configurados.

## Next Gen KoHs Inventories

Estos inventarios mueven tus slots por la pantalla. Antes de tomar el primero, una pregunta te recuerda que algunos servidores pueden considerarlo una ventaja injusta y banearte por ello, y que Cursor Landing y los mods que centran el ratón pueden no funcionar bien con ellos. Úsalos bajo tu responsabilidad.

Están en **Forma**, cada uno dibujado en pequeño, y tu inventario del centro toma el que elijas.

| Estilo | Cómo se ve | Libro de recetas |
| --- | --- | --- |
| **Roto** | Partido por la mitad, cada mitad apartada con sus slots | No |
| **Visor** | Solo los slots, flotando sobre el mundo | No |
| **Vertical** | Columnas altas de slots junto al jugador y el crafteo | Sí |
| **Compacto** | El panel más pequeño, sin el modelo del jugador | Sí |
| **Anillo** | Dos anillos de slots alrededor del jugador | No |
| **Panal** | Slots hexagonales escalonados | Sí |
| **Abanico** | Filas que se abren como un abanico, sin panel detrás | No |
| **Hotbar arriba** | La hotbar encima del inventario | Sí |
| **Espejo** | El crafteo a la izquierda, el jugador y la armadura a la derecha | Sí |
| **Invertido** | El inventario arriba, el jugador y el crafteo abajo | Sí |
| **Ancho** | El jugador al lado del inventario | No |
| **Hotbar lateral** | La hotbar en columna | Sí |
| **Custom** | Cada slot donde tú lo pongas | No |

Todos los estilos quedan cerca del centro de la pantalla y tienen su versión en el inventario creativo, donde las pestañas y la barra de desplazamiento siguen a mano. Los estilos con libro de recetas lo abren al lado del panel, como Vanilla; los demás lo mantienen cerrado. Si la ventana es demasiado pequeña para un estilo, el inventario sigue siendo Vanilla.

Solo cambia la pantalla. Cada slot conserva su índice, así que el servidor recibe exactamente lo mismo que con un inventario Vanilla para los mismos clics.

### Custom

Elige **Custom** y pulsa **Editar posiciones**:

- Arrastra la hotbar para moverla entera, y cualquier otro slot para moverlo solo. Mantén **Shift** para lo contrario.
- También puedes colocar el modelo del jugador y los efectos. Los efectos se simulan en el editor, así que puedes colocarlos aunque no tengas ninguno activo.
- **Ajuste** ayuda a alinear las piezas mientras las arrastras. Un slot que sueltas encima de otro vuelve a su sitio.
- **Restablecer** devuelve cada pieza a su posición inicial.

Cada cambio se guarda al soltar la pieza. El GUI Scaler no cambia el tamaño de una distribución Custom, así que los slots quedan justo donde los pusiste.

### El Visor

El Visor dibuja solo el contorno de cada slot, flotando sobre el mundo. La **Opacidad** de **Marcos de los slots** en Customization atenúa los contornos, y estos toman tus colores.

### Hotbar

**Barra** cambia la del HUD, que se ve sobre el mundo en el que estás:

- **Hotbar:** Vanilla, Visor (una fila curva de slots flotantes), Fantasma (solo contornos), Partida o Vertical.
- **Movimiento** (desactivado de serie): la hotbar se inclina y se balancea cuando te mueves, giras y caes.
- **Reacciones** (desactivado de serie): reacciona a un tótem que explota, a los corazones que pierdes o recuperas, a la vida baja y a los golpes que recibes o das.
- **Barras** (activado de serie): la vida, la armadura, la comida y la barra de experiencia se mueven con la hotbar mientras Movimiento o Reacciones está activado. Si otro mod también mueve estos elementos, puede haber cierres o inestabilidad; al volver a activar Barras aparece ese aviso.

## Resource packs

Las previews y los objetos utilizan los recursos actualmente activos:

- La opción **Applied** carga la GUI suministrada por el resource pack de mayor prioridad.
- **Vanilla** omite cambios de packs para la textura base del inventario.
- Las capas de color y el fondo de KoHs Inventory Tweaks siempre se aplican encima de la base elegida.
- Item Highlighter utiliza el modelo y la textura activa de cada objeto; solamente modifica el slot y su borde.

Después de recargar resource packs, las texturas compuestas se invalidan y se generan nuevamente.

## Visibilidad de jugadores

Abre **Jugadores**. Hace más fáciles de distinguir a los jugadores que ya se ven normalmente mientras tu inventario está abierto:

- **Tinte del jugador** mezcla el color elegido con los modelos de los jugadores visibles, con su propia intensidad y distancia.
- **Brillo de silueta** dibuja un borde luminoso suave alrededor de la silueta de cada jugador visible, con su propia intensidad.
- **Pulso suave** añade un pulso lento a ambos; Reducir el movimiento visual del inventario lo apaga.

Se ve el mundo en el que estás junto a la vista previa del inventario. La vista previa usa tu skin y tu equipo actuales en un render caminando sin modificar la entidad real.

El efecto se ejecuta únicamente mientras el inventario del jugador está abierto y siempre fuera de su panel. El tinte y el brillo usan la prueba de profundidad normal: los bloques los ocultan igual que al cuerpo y nunca se usa el contorno de Minecraft visible a través de paredes. No se envía nada al servidor. Las opciones dependientes permanecen ocultas mientras Visibilidad de jugadores está desactivada; **Intensidad de profundidad del jugador** aparece solamente después de activarla.

## Crystal Tweaks

[Crystal Tweaks](https://modrinth.com/mod/kohs-crystal-tweaks) es otro mod de KoHs, y es opcional: cristales del End que siempre esperan al servidor, con tus colores, brillo, destello y sonidos, y un mundo de práctica. Si lo instalas también, de la 1.21.11 a la 26.3, en la columna de la izquierda aparece **Cristales**, que abre su propia ventana. Solo la 2.0.0 lo llevaba dentro del jar; si usabas ese, instálalo aparte y conservas tus ajustes.

## Guardado y archivos

Cada cambio se guarda en el momento. Los archivos son:

```text
config/kohs_inventory_tweaks.json
config/herzium.json
```

Antes de escribir, el mod valida rangos, IDs de objetos, nombres de archivo y coordenadas. El JSON se escribe primero en un temporal y después se reemplaza de forma atómica para reducir el riesgo de corrupción.

Para realizar una copia de seguridad, guarda el JSON y la carpeta `config/kohs_inventory_tweaks/backgrounds/`.

## Solución de problemas

### La versión nueva no aparece

Quita los jars viejos de la carpeta `mods`: KoHs Inventory Tweaks 1.x y Herzium. Mod Menu dice qué versión está corriendo.

### El inventario sigue esperando al tick

Abre **Velocidad** después de abrir tu inventario unas cuantas veces: la línea bajo **Inventario superrápido** dice a qué esperó. Al salir de un mundo, el registro lleva la cuenta de todas.

### El cursor queda Vanilla en un cofre

En **Puntero**, elige ese contenedor debajo de la imagen y comprueba que **Punto propio** esté activado. El cofre y el cofre doble tienen un punto cada uno.

### El fondo no se importa

Verifica formato, tamaño, resolución, duración y número de frames según la tabla anterior. Algunos archivos MOV o MP4 usan códecs que JCodec no puede decodificar.

### El inventario no alcanza el 315 %

El límite se adapta a la ventana para evitar que slots o botones queden fuera de la pantalla. El libro de recetas visible reduce aún más el máximo seguro.

### Dynamic no aparece

Confirma que el objeto fue añadido, que Dynamic está activado en su editor y que el cursor está sobre un slot que contiene exactamente ese objeto.

### Un estilo Next Gen se ve como el inventario Vanilla

La ventana es demasiado pequeña para ese estilo. Agranda la ventana o baja la escala de interfaz de Minecraft.

### Reportar un error

Incluye la versión de Minecraft, Fabric Loader, Fabric API, lista de mods, resource packs activos y pasos exactos para reproducirlo en [GitHub Issues](https://github.com/kerlycanelita/KoHs-Inventory-Tweaks/issues).

También puedes solicitar ayuda en [Discord](https://discord.gg/9t2VxEF7UU).
