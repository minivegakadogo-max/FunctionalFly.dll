#define WIN32_LEAN_AND_MEAN
#define NOMINMAX
#include <windows.h>
#include <shellapi.h>
#include <string>
#include <cwctype>
#include <cstdlib>
#include <utility>

namespace {
constexpr wchar_t kPanelClass[] = L"VoidServersFallbackPanel";
constexpr wchar_t kMessageClass[] = L"VoidServersFallbackHotkey";
constexpr int kPanelWidth = 470;
constexpr int kPanelHeight = 440;

enum ControlId : int {
    ID_TAB_SERVERS = 1001, ID_TAB_REALMS,
    ID_SERVER_NAME, ID_SERVER_HOST, ID_SERVER_PORT,
    ID_OPEN_SERVERS, ID_ADD_SERVER, ID_JOIN_SERVER,
    ID_REALM_CODE, ID_REALM_ID, ID_ACCEPT_INVITE, ID_JOIN_REALM,
    ID_SERVER_NAME_LABEL, ID_SERVER_HOST_LABEL, ID_SERVER_PORT_LABEL,
    ID_REALM_CODE_LABEL, ID_REALM_ID_LABEL, ID_REALMS_NOTE
};

HINSTANCE g_module = nullptr;
HWND g_messageWindow = nullptr;
HWND g_panelWindow = nullptr;
HWND g_gameWindow = nullptr;
HWND g_status = nullptr;
HWND g_serverName = nullptr;
HWND g_serverHost = nullptr;
HWND g_serverPort = nullptr;
HWND g_realmCode = nullptr;
HWND g_realmId = nullptr;

std::wstring Trim(std::wstring value) {
    while (!value.empty() && std::iswspace(value.front())) value.erase(value.begin());
    while (!value.empty() && std::iswspace(value.back())) value.pop_back();
    return value;
}

std::wstring ReadText(HWND control) {
    if (!control) return {};
    const int length = GetWindowTextLengthW(control);
    if (length <= 0 || length > 1024) return {};
    std::wstring value(static_cast<size_t>(length) + 1, L'\0');
    GetWindowTextW(control, value.data(), length + 1);
    value.resize(static_cast<size_t>(length));
    return Trim(std::move(value));
}

std::string ToUtf8(const std::wstring& value) {
    if (value.empty()) return {};
    const int needed = WideCharToMultiByte(CP_UTF8, WC_ERR_INVALID_CHARS, value.c_str(),
        static_cast<int>(value.size()), nullptr, 0, nullptr, nullptr);
    if (needed <= 0) return {};
    std::string result(static_cast<size_t>(needed), '\0');
    if (WideCharToMultiByte(CP_UTF8, WC_ERR_INVALID_CHARS, value.c_str(),
        static_cast<int>(value.size()), result.data(), needed, nullptr, nullptr) <= 0) return {};
    return result;
}

std::wstring EncodeUriComponent(const std::wstring& value, bool host = false) {
    const std::string utf8 = ToUtf8(value);
    static constexpr wchar_t hex[] = L"0123456789ABCDEF";
    std::wstring encoded;
    encoded.reserve(utf8.size() * 3);
    for (unsigned char ch : utf8) {
        const bool unreserved =
            (ch >= 'A' && ch <= 'Z') || (ch >= 'a' && ch <= 'z') ||
            (ch >= '0' && ch <= '9') || ch == '-' || ch == '_' || ch == '.' || ch == '~';
        const bool hostCharacter = host && (ch == ':' || ch == '[' || ch == ']' || ch == '/');
        if (unreserved || hostCharacter) {
            encoded.push_back(static_cast<wchar_t>(ch));
        } else {
            encoded.push_back(L'%');
            encoded.push_back(hex[(ch >> 4) & 0x0F]);
            encoded.push_back(hex[ch & 0x0F]);
        }
    }
    return encoded;
}

bool ParsePort(const std::wstring& value, unsigned long& port) {
    if (value.empty() || value.size() > 5) return false;
    wchar_t* end = nullptr;
    const unsigned long parsed = std::wcstoul(value.c_str(), &end, 10);
    if (!end || *end != L'\0' || parsed < 1 || parsed > 65535) return false;
    port = parsed;
    return true;
}

void SetStatus(const std::wstring& message) {
    if (g_status) SetWindowTextW(g_status, message.c_str());
}

void OpenMinecraftUri(const std::wstring& uri, const std::wstring& successMessage) {
    const HINSTANCE result = ShellExecuteW(g_panelWindow, L"open", uri.c_str(), nullptr, nullptr, SW_SHOWNORMAL);
    if (reinterpret_cast<INT_PTR>(result) > 32) {
        SetStatus(successMessage + L" La respuesta depende de Minecraft y de los servicios online.");
    } else {
        SetStatus(L"No se pudo abrir minecraft://. Comprueba que Minecraft este instalado.");
    }
}

HWND MakeControl(DWORD exStyle, const wchar_t* className, const wchar_t* text,
    DWORD style, int x, int y, int width, int height, int id) {
    HWND control = CreateWindowExW(exStyle, className, text, style,
        x, y, width, height, g_panelWindow,
        reinterpret_cast<HMENU>(static_cast<INT_PTR>(id)), g_module, nullptr);
    if (control) {
        SendMessageW(control, WM_SETFONT,
            reinterpret_cast<WPARAM>(GetStockObject(DEFAULT_GUI_FONT)), TRUE);
    }
    return control;
}

void SetTab(bool realms) {
    const int serverControls[] = {
        ID_SERVER_NAME, ID_SERVER_HOST, ID_SERVER_PORT,
        ID_SERVER_NAME_LABEL, ID_SERVER_HOST_LABEL, ID_SERVER_PORT_LABEL,
        ID_OPEN_SERVERS, ID_ADD_SERVER, ID_JOIN_SERVER
    };
    const int realmControls[] = {
        ID_REALM_CODE, ID_REALM_ID, ID_REALM_CODE_LABEL,
        ID_REALM_ID_LABEL, ID_REALMS_NOTE, ID_ACCEPT_INVITE, ID_JOIN_REALM
    };
    for (int id : serverControls) {
        HWND h = GetDlgItem(g_panelWindow, id);
        if (h) ShowWindow(h, realms ? SW_HIDE : SW_SHOW);
    }
    for (int id : realmControls) {
        HWND h = GetDlgItem(g_panelWindow, id);
        if (h) ShowWindow(h, realms ? SW_SHOW : SW_HIDE);
    }
    SetStatus(realms
        ? L"Realms: usa un codigo de invitacion o el ID del Realm."
        : L"Servidores: abre la pestaña oficial o conecta por IP.");
}

void CreatePanelControls() {
    MakeControl(0, L"STATIC", L"VOID  /  SERVERS FALLBACK 26.71",
        WS_CHILD | WS_VISIBLE | SS_LEFT, 16, 12, 340, 24, 0);
    MakeControl(0, L"BUTTON", L"SERVIDORES",
        WS_CHILD | WS_VISIBLE | WS_TABSTOP | BS_PUSHBUTTON, 16, 42, 130, 30, ID_TAB_SERVERS);
    MakeControl(0, L"BUTTON", L"REALMS",
        WS_CHILD | WS_VISIBLE | WS_TABSTOP | BS_PUSHBUTTON, 154, 42, 110, 30, ID_TAB_REALMS);

    MakeControl(0, L"STATIC", L"Nombre del servidor",
        WS_CHILD | WS_VISIBLE, 18, 91, 220, 20, ID_SERVER_NAME_LABEL);
    g_serverName = MakeControl(WS_EX_CLIENTEDGE, L"EDIT", L"Mi servidor",
        WS_CHILD | WS_VISIBLE | WS_TABSTOP | ES_AUTOHSCROLL, 18, 113, 420, 26, ID_SERVER_NAME);
    MakeControl(0, L"STATIC", L"IP o dominio",
        WS_CHILD | WS_VISIBLE, 18, 151, 220, 20, ID_SERVER_HOST_LABEL);
    g_serverHost = MakeControl(WS_EX_CLIENTEDGE, L"EDIT", L"",
        WS_CHILD | WS_VISIBLE | WS_TABSTOP | ES_AUTOHSCROLL, 18, 173, 420, 26, ID_SERVER_HOST);
    MakeControl(0, L"STATIC", L"Puerto (por defecto 19132)",
        WS_CHILD | WS_VISIBLE, 18, 211, 240, 20, ID_SERVER_PORT_LABEL);
    g_serverPort = MakeControl(WS_EX_CLIENTEDGE, L"EDIT", L"19132",
        WS_CHILD | WS_VISIBLE | WS_TABSTOP | ES_AUTOHSCROLL | ES_NUMBER,
        18, 233, 110, 26, ID_SERVER_PORT);

    MakeControl(0, L"BUTTON", L"ABRIR PESTANA DE SERVIDORES",
        WS_CHILD | WS_VISIBLE | WS_TABSTOP | BS_PUSHBUTTON, 18, 277, 420, 32, ID_OPEN_SERVERS);
    MakeControl(0, L"BUTTON", L"ANADIR SERVIDOR A LA LISTA",
        WS_CHILD | WS_VISIBLE | WS_TABSTOP | BS_PUSHBUTTON, 18, 316, 205, 34, ID_ADD_SERVER);
    MakeControl(0, L"BUTTON", L"ENTRAR AHORA",
        WS_CHILD | WS_VISIBLE | WS_TABSTOP | BS_DEFPUSHBUTTON, 233, 316, 205, 34, ID_JOIN_SERVER);

    MakeControl(0, L"STATIC", L"Codigo de invitacion de Realm",
        WS_CHILD, 18, 99, 300, 20, ID_REALM_CODE_LABEL);
    g_realmCode = MakeControl(WS_EX_CLIENTEDGE, L"EDIT", L"",
        WS_CHILD | WS_TABSTOP | ES_AUTOHSCROLL, 18, 121, 420, 26, ID_REALM_CODE);
    MakeControl(0, L"BUTTON", L"ACEPTAR INVITACION",
        WS_CHILD | WS_TABSTOP | BS_PUSHBUTTON, 18, 160, 420, 34, ID_ACCEPT_INVITE);
    MakeControl(0, L"STATIC", L"ID del Realm (si ya lo tienes)",
        WS_CHILD, 18, 218, 300, 20, ID_REALM_ID_LABEL);
    g_realmId = MakeControl(WS_EX_CLIENTEDGE, L"EDIT", L"",
        WS_CHILD | WS_TABSTOP | ES_AUTOHSCROLL, 18, 240, 420, 26, ID_REALM_ID);
    MakeControl(0, L"BUTTON", L"CONECTAR AL REALM",
        WS_CHILD | WS_TABSTOP | BS_DEFPUSHBUTTON, 18, 279, 420, 34, ID_JOIN_REALM);
    MakeControl(0, L"STATIC", L"La lista de membresias de Realms depende de Xbox Live.",
        WS_CHILD, 18, 329, 420, 38, ID_REALMS_NOTE);

    g_status = MakeControl(0, L"STATIC", L"Pulsa F8 para ocultar el panel.",
        WS_CHILD | WS_VISIBLE | SS_LEFT, 18, 382, 420, 32, 0);
    SetTab(false);
}

BOOL CALLBACK FindGameWindowCallback(HWND hwnd, LPARAM parameter) {
    const DWORD expectedPid = static_cast<DWORD>(parameter);
    DWORD actualPid = 0;
    GetWindowThreadProcessId(hwnd, &actualPid);
    if (actualPid != expectedPid || !IsWindowVisible(hwnd) || GetWindow(hwnd, GW_OWNER)) {
        return TRUE;
    }
    wchar_t className[128]{};
    GetClassNameW(hwnd, className, 128);
    if (lstrcmpW(className, kPanelClass) == 0 || lstrcmpW(className, kMessageClass) == 0) {
        return TRUE;
    }
    g_gameWindow = hwnd;
    return FALSE;
}

void FindGameWindow() {
    g_gameWindow = nullptr;
    EnumWindows(FindGameWindowCallback, static_cast<LPARAM>(GetCurrentProcessId()));
}

void PositionPanel() {
    RECT rc{};
    if (g_gameWindow && IsWindow(g_gameWindow) && GetWindowRect(g_gameWindow, &rc)) {
        SetWindowPos(g_panelWindow, HWND_TOPMOST,
            rc.right - kPanelWidth - 24, rc.top + 64, kPanelWidth, kPanelHeight,
            SWP_NOACTIVATE | SWP_SHOWWINDOW);
    } else {
        SetWindowPos(g_panelWindow, HWND_TOPMOST, 40, 60,
            kPanelWidth, kPanelHeight, SWP_NOACTIVATE | SWP_SHOWWINDOW);
    }
}

LRESULT CALLBACK PanelWindowProc(HWND hwnd, UINT message, WPARAM wParam, LPARAM lParam) {
    switch (message) {
    case WM_NCCREATE:
        g_panelWindow = hwnd;
        return DefWindowProcW(hwnd, message, wParam, lParam);
    case WM_CREATE:
        CreatePanelControls();
        return 0;
    case WM_CTLCOLORSTATIC: {
        HDC dc = reinterpret_cast<HDC>(wParam);
        SetTextColor(dc, RGB(235, 239, 247));
        SetBkMode(dc, TRANSPARENT);
        return reinterpret_cast<LRESULT>(GetStockObject(NULL_BRUSH));
    }
    case WM_CTLCOLOREDIT: {
        HDC dc = reinterpret_cast<HDC>(wParam);
        SetTextColor(dc, RGB(25, 30, 40));
        SetBkColor(dc, RGB(248, 249, 252));
        return reinterpret_cast<LRESULT>(GetStockObject(WHITE_BRUSH));
    }
    case WM_ERASEBKGND: {
        RECT rc{};
        GetClientRect(hwnd, &rc);
        HBRUSH brush = CreateSolidBrush(RGB(26, 31, 42));
        FillRect(reinterpret_cast<HDC>(wParam), &rc, brush);
        DeleteObject(brush);
        return 1;
    }
    case WM_COMMAND:
        switch (LOWORD(wParam)) {
        case ID_TAB_SERVERS: SetTab(false); return 0;
        case ID_TAB_REALMS: SetTab(true); return 0;
        case ID_OPEN_SERVERS:
            OpenMinecraftUri(L"minecraft://openServersTab",
                L"Solicitud para abrir Servidores enviada.");
            return 0;
        case ID_ADD_SERVER: {
            const std::wstring name = ReadText(g_serverName);
            const std::wstring host = ReadText(g_serverHost);
            const std::wstring portText = ReadText(g_serverPort);
            unsigned long port = 0;
            if (name.empty() || host.empty() || !ParsePort(portText, port)) {
                SetStatus(L"Completa nombre, direccion y un puerto entre 1 y 65535.");
                return 0;
            }
            const std::wstring uri = L"minecraft://?addExternalServer=" +
                EncodeUriComponent(name) + L"|" +
                EncodeUriComponent(host, true) + L":" + std::to_wstring(port);
            OpenMinecraftUri(uri, L"Solicitud para anadir el servidor enviada.");
            return 0;
        }
        case ID_JOIN_SERVER: {
            const std::wstring host = ReadText(g_serverHost);
            const std::wstring portText = ReadText(g_serverPort);
            unsigned long port = 0;
            if (host.empty() || !ParsePort(portText, port)) {
                SetStatus(L"Escribe una IP/dominio y un puerto valido.");
                return 0;
            }
            const std::wstring uri = L"minecraft://connect?serverUrl=" +
                EncodeUriComponent(host, true) + L"&serverPort=" + std::to_wstring(port);
            OpenMinecraftUri(uri, L"Solicitud de conexion enviada.");
            return 0;
        }
        case ID_ACCEPT_INVITE: {
            const std::wstring code = ReadText(g_realmCode);
            if (code.empty()) {
                SetStatus(L"Introduce el codigo de invitacion del Realm.");
                return 0;
            }
            OpenMinecraftUri(L"minecraft://acceptRealmInvite?inviteID=" +
                EncodeUriComponent(code), L"Solicitud de invitacion enviada.");
            return 0;
        }
        case ID_JOIN_REALM: {
            const std::wstring id = ReadText(g_realmId);
            if (id.empty()) {
                SetStatus(L"Introduce el ID del Realm.");
                return 0;
            }
            OpenMinecraftUri(L"minecraft://connectToRealm?realmId=" +
                EncodeUriComponent(id), L"Solicitud para conectar al Realm enviada.");
            return 0;
        }
        default: break;
        }
        break;
    case WM_CLOSE:
        ShowWindow(hwnd, SW_HIDE);
        return 0;
    case WM_KEYDOWN:
        if (wParam == VK_ESCAPE) {
            ShowWindow(hwnd, SW_HIDE);
            return 0;
        }
        break;
    }
    return DefWindowProcW(hwnd, message, wParam, lParam);
}

void TogglePanel() {
    if (!g_panelWindow) {
        FindGameWindow();
        WNDCLASSEXW wc{};
        wc.cbSize = sizeof(wc);
        wc.lpfnWndProc = PanelWindowProc;
        wc.hInstance = g_module;
        wc.hCursor = LoadCursorW(nullptr, IDC_ARROW);
        wc.hbrBackground = CreateSolidBrush(RGB(26, 31, 42));
        wc.lpszClassName = kPanelClass;
        RegisterClassExW(&wc);
        CreateWindowExW(WS_EX_TOPMOST | WS_EX_TOOLWINDOW, kPanelClass,
            L"Void Servers Fallback 26.71",
            WS_POPUP | WS_CAPTION | WS_SYSMENU,
            40, 60, kPanelWidth, kPanelHeight,
            g_gameWindow, nullptr, g_module, nullptr);
    }

    if (!g_panelWindow) return;
    if (IsWindowVisible(g_panelWindow)) {
        ShowWindow(g_panelWindow, SW_HIDE);
    } else {
        if (!g_gameWindow || !IsWindow(g_gameWindow)) FindGameWindow();
        PositionPanel();
        ShowWindow(g_panelWindow, SW_SHOW);
        SetForegroundWindow(g_panelWindow);
        if (g_serverHost) SetFocus(g_serverHost);
    }
}

LRESULT CALLBACK HotkeyWindowProc(HWND hwnd, UINT message, WPARAM wParam, LPARAM lParam) {
    switch (message) {
    case WM_HOTKEY:
        if (wParam == 1) TogglePanel();
        return 0;
    case WM_CLOSE:
        UnregisterHotKey(hwnd, 1);
        DestroyWindow(hwnd);
        return 0;
    case WM_DESTROY:
        PostQuitMessage(0);
        return 0;
    }
    return DefWindowProcW(hwnd, message, wParam, lParam);
}

DWORD WINAPI WorkerThread(LPVOID) {
    WNDCLASSEXW wc{};
    wc.cbSize = sizeof(wc);
    wc.lpfnWndProc = HotkeyWindowProc;
    wc.hInstance = g_module;
    wc.lpszClassName = kMessageClass;
    RegisterClassExW(&wc);

    g_messageWindow = CreateWindowExW(0, kMessageClass, L"", 0,
        0, 0, 0, 0, HWND_MESSAGE, nullptr, g_module, nullptr);
    if (!g_messageWindow) return 1;
    if (!RegisterHotKey(g_messageWindow, 1, MOD_NOREPEAT, VK_F8)) return 2;

    MSG message{};
    while (GetMessageW(&message, nullptr, 0, 0) > 0) {
        TranslateMessage(&message);
        DispatchMessageW(&message);
    }
    return 0;
}
} // namespace

BOOL WINAPI DllMain(HINSTANCE instance, DWORD reason, LPVOID) {
    if (reason == DLL_PROCESS_ATTACH) {
        g_module = instance;
        DisableThreadLibraryCalls(instance);
        HANDLE thread = CreateThread(nullptr, 0, WorkerThread, nullptr, 0, nullptr);
        if (thread) CloseHandle(thread);
    } else if (reason == DLL_PROCESS_DETACH) {
        if (g_messageWindow && IsWindow(g_messageWindow)) {
            PostMessageW(g_messageWindow, WM_CLOSE, 0, 0);
        }
    }
    return TRUE;
}
