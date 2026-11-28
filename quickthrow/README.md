# Quick Throw

Mod de Fabric (solo cliente) para Minecraft Java 26.2.

## Que hace

Si haces clic derecho con una perla, bola de nieve, huevo, wind charge, botella de experiencia
o pocion arrojadiza mientras esta en cooldown, el mod recuerda ese clic hasta 4 ticks (200 ms)
y lanza el objeto en el primer tick en que el cooldown termina. Si mantienes el clic apretado,
tambien lanza justo al terminar el cooldown.

No salta el cooldown del servidor y solo envia el paquete normal de usar objeto cuando el
cooldown local ya termino.

## Compilar con GitHub Actions

1. Sube esta carpeta a un repositorio nuevo en GitHub.
2. Ve a la pestana **Actions**, abre el workflow **build** y espera a que termine.
3. Descarga el artefacto `quickthrow`: dentro esta el `.jar`.
4. Copia el `.jar` a tu carpeta `mods` junto con Fabric API.

## Compilar en tu PC

Necesitas JDK 25 y Gradle: `gradle build`. El jar queda en `build/libs/`.

## Aviso

Se escribio sin poder compilarlo ni probarlo. Si falla la compilacion por un nombre de clase
o metodo de la 26.2, el error indica la linea exacta a ajustar en
`src/main/java/dev/quickthrow/QuickThrowClient.java`.
