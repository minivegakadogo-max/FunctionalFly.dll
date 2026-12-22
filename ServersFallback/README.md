# Void Servers Fallback — Minecraft Bedrock 26.71

Panel auxiliar para Minecraft Bedrock en Windows x64, cargado como preload-native desde LeviLauncher.

## Funciones

- Pulsa F8 para abrir u ocultar un panel flotante con dos pestañas: SERVIDORES y REALMS.
- SERVIDORES: abre la pestaña oficial, añade un servidor externo a la lista local o intenta conectar directamente por IP/dominio y puerto.
- REALMS: permite aceptar una invitación mediante código o conectar mediante un ID de Realm.
- No modifica la memoria del juego ni utiliza offsets privados. Utiliza enlaces minecraft:// documentados por Microsoft.

## Límites

El panel muestra sus propios botones aunque la lista destacada de Microsoft no cargue. No puede reconstruir el catálogo de servidores destacados ni consultar la lista de membresías de Realms sin los servicios de cuenta Microsoft/Xbox.

La conexión directa a un servidor externo puede funcionar si el servidor responde y el cliente conserva una sesión válida. Si Xbox Live no autentica la cuenta, el DLL no puede fabricar esa sesión. La pestaña de Realms requiere una cuenta autenticada y un ID/código válido.

Microsoft advierte que los enlaces profundos son una interfaz interna y pueden cambiar entre versiones.

## Instalar

1. En LeviLauncher para Windows, abre Mods de la instancia Bedrock x64.
2. Pulsa Import y selecciona VoidServersFallback-26.71.mcmod.
3. Activa el mod y arranca Minecraft.
4. Pulsa F8 para abrir el panel.

También puedes importar VoidServersFallback.dll como DLL individual y escoger el tipo preload-native.

## Compilación

GitHub Actions compila la DLL x64 con MSVC y publica el paquete .mcmod. El build confirma compilación y formato PE x64; el funcionamiento dentro de Bedrock debe probarse en el cliente real.
