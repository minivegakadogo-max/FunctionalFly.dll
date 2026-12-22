VOID BEDROCK SERVER BROWSER - FATE INJECTOR DLL

Independent Windows x64 DLL for Fate Injector. This is not a LeviLamina module and does not use a .mcmod manifest.

INSTALLATION
1. Start Minecraft Bedrock on Windows.
2. Open Fate Injector and select VoidServerBrowser.dll.
3. Inject the DLL into the running Minecraft process.
4. Press F8 to show or hide the transparent overlay. Press Escape to hide it.
5. Select SERVIDORES or REALMS at the top.

SERVERS PAGE
A local catalog of The Hive, CubeCraft, Lifeboat, Mineville Zeqa, Galaxite, Enchanted, MegaSMP, SoulSteel, Mob Maze, GenWars, OneBlockOnline, Dimension Clash, Treasure Hunt and SurvivalOnline Beta. Scroll the list with the mouse wheel. Entries with public hostnames can be selected and sent to Minecraft using ENTRAR.

REALMS PAGE
Decorative local screen with a night-sky floating-island illustration and two access cards:
- Invitation: click the invitation field, type or paste a realms.gg invite code/link (Ctrl+V), then click ACEPTAR INVITACION.
- Direct ID: click the Realm ID field, type or paste the ID (Ctrl+V), then click CONECTAR AL REALM.
- The official navigation button opens Minecraft's Realms tab.
- Backspace edits a focused field; Escape hides the overlay.

IMPORTANT
- The DLL creates a transparent topmost Windows overlay aligned to the Minecraft window. It does not patch Minecraft's internal server-list UI or hook DirectX.
- Server and Realm screens are drawn locally and remain visible without Microsoft's catalog feed.
- The Realm invite/ID actions send documented minecraft:// requests to Minecraft. They do not retrieve private Realm memberships or bypass Xbox Live sign-in, permissions, subscription or invitation checks.
- Server availability is not checked. Xbox authentication or the server can still reject the connection.
- F8 is a global hotkey. If another application already owns F8, the hotkey cannot be registered.
- Compiled for Windows x64. In-game behavior still needs a local test with the exact Bedrock build and Fate Injector.
