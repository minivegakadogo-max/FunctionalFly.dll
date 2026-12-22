VOID FLY MOD MENU - FATE INJECTOR DLL

Windows x64 DLL with a floating overlay for Minecraft Bedrock. Built as a separate project from VoidServerBrowser.

MENU
- Press F8 to show/hide the menu.
- Click the gear icon to open settings.
- Click the FLY card/switch to request flight on/off.
- Press Escape to hide the overlay.

FLIGHT BEHAVIOR
The switch sends the normal in-game chat command:
  /ability @s mayfly true
or
  /ability @s mayfly false

This is a permission-based command path. It does not forge network packets, evade anti-cheat, or force flight on servers that deny it. The command may be unavailable unless the world/server exposes the Education/ability command feature and your player has sufficient permissions/cheats enabled. On public servers such as featured servers, the command will normally be denied. Check the Minecraft chat response to confirm whether the game accepted it; the menu cannot read server-side confirmation.

TECHNICAL LIMITS
- The menu is an external transparent Windows overlay, not an internal DirectX menu.
- The switch reflects the last request sent, not verified server state.
- The overlay needs Minecraft Bedrock and Fate Injector in the same Windows x64 process.
- It has not been tested inside the user's exact game/injector setup.
