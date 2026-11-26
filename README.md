# Desert World (Fabric 1.21.1)

Mod que añade el tipo de mundo **Desert World / Mundo Desierto** (Crear mundo -> Tipo de mundo).
Al crear el mundo por primera vez genera: plaza de arena, montañas, palacio, escalinata con pilares,
mercado con puestos, acacias, sendero y una isla flotante.

## Compilar a .jar en GitHub
1. Crea un repo y sube todo el contenido de esta carpeta.
2. Pestaña **Actions** -> workflow `build` (corre solo al hacer push).
3. Descarga el artefacto `desertworld-jar` (el .jar está dentro; usa el que NO termine en `-sources`).
4. Ponlo en `.minecraft/mods` con Fabric Loader 1.21.1 + Fabric API.

## Compilar local
`gradle build` (Java 21) -> `build/libs/desertworld-1.0.0.jar`
