#define WIN32_LEAN_AND_MEAN
#define NOMINMAX
#include <windows.h>
#include <windowsx.h>
#include <string>
#include <algorithm>
#include <cmath>
#include <vector>

namespace {
constexpr wchar_t kHotkeyClass[] = L"VoidFlyMenuHotkey";
constexpr wchar_t kOverlayClass[] = L"VoidFlyMenuOverlay";
constexpr COLORREF kTransparencyKey = RGB(255, 0, 255);
constexpr int kWidth = 860;
constexpr int kHeight = 520;

HINSTANCE g_module = nullptr;
HWND g_hotkeyWindow = nullptr;
HWND g_overlayWindow = nullptr;
HWND g_gameWindow = nullptr;
long long g_largestWindowArea = 0;
bool g_flyRequested = false;
bool g_settingsOpen = false;
std::wstring g_status = L"Vuelo desactivado. Pulsa el interruptor para solicitarlo.";

RECT g_panel{}, g_switchCard{}, g_switchTrack{}, g_gearButton{}, g_backButton{}, g_settingsCard{};

RECT MakeRect(int x, int y, int w, int h) { return RECT{x, y, x + w, y + h}; }

bool Hit(const RECT& r, POINT p) {
    return p.x >= r.left && p.x < r.right && p.y >= r.top && p.y < r.bottom;
}

void Fill(HDC dc, const RECT& r, COLORREF color, int radius = 12) {
    HBRUSH brush = CreateSolidBrush(color);
    HPEN pen = CreatePen(PS_SOLID, 1, color);
    HGDIOBJ oldBrush = SelectObject(dc, brush);
    HGDIOBJ oldPen = SelectObject(dc, pen);
    RoundRect(dc, r.left, r.top, r.right, r.bottom, radius, radius);
    SelectObject(dc, oldBrush);
    SelectObject(dc, oldPen);
    DeleteObject(brush);
    DeleteObject(pen);
}

void Label(HDC dc, const std::wstring& value, RECT rect, COLORREF color,
           int size = 15, bool bold = false,
           UINT flags = DT_LEFT | DT_VCENTER | DT_SINGLELINE | DT_END_ELLIPSIS) {
    HFONT font = CreateFontW(-size, 0, 0, 0, bold ? FW_BOLD : FW_NORMAL,
        FALSE, FALSE, FALSE, DEFAULT_CHARSET, OUT_DEFAULT_PRECIS,
        CLIP_DEFAULT_PRECIS, CLEARTYPE_QUALITY, DEFAULT_PITCH | FF_DONTCARE,
        L"Segoe UI");
    HGDIOBJ old = SelectObject(dc, font);
    SetBkMode(dc, TRANSPARENT);
    SetTextColor(dc, color);
    DrawTextW(dc, value.c_str(), static_cast<int>(value.size()), &rect, flags);
    SelectObject(dc, old);
    DeleteObject(font);
}

void DrawGear(HDC dc, const RECT& r, COLORREF color) {
    const int cx = (r.left + r.right) / 2;
    const int cy = (r.top + r.bottom) / 2;
    HPEN pen = CreatePen(PS_SOLID, 4, color);
    HGDIOBJ oldPen = SelectObject(dc, pen);
    for (int i = 0; i < 8; ++i) {
        const double a = i * 3.14159265358979323846 / 4.0;
        const int x1 = cx + static_cast<int>(10 * cos(a));
        const int y1 = cy + static_cast<int>(10 * sin(a));
        const int x2 = cx + static_cast<int>(17 * cos(a));
        const int y2 = cy + static_cast<int>(17 * sin(a));
        MoveToEx(dc, x1, y1, nullptr);
        LineTo(dc, x2, y2);
    }
    HBRUSH hollow = static_cast<HBRUSH>(GetStockObject(NULL_BRUSH));
    HGDIOBJ oldBrush = SelectObject(dc, hollow);
    Ellipse(dc, cx - 11, cy - 11, cx + 11, cy + 11);
    Ellipse(dc, cx - 4, cy - 4, cx + 4, cy + 4);
    SelectObject(dc, oldBrush);
    SelectObject(dc, oldPen);
    DeleteObject(pen);
}

void DrawSwitch(HDC dc) {
    Fill(dc, g_switchTrack, g_flyRequested ? RGB(45, 181, 119) : RGB(77, 88, 108), 24);
    const int cy = (g_switchTrack.top + g_switchTrack.bottom) / 2;
    const int cx = g_flyRequested ? g_switchTrack.right - 19 : g_switchTrack.left + 19;
    RECT knob = MakeRect(cx - 13, cy - 13, 26, 26);
    HBRUSH brush = CreateSolidBrush(RGB(255, 255, 255));
    HGDIOBJ old = SelectObject(dc, brush);
    HPEN pen = CreatePen(PS_SOLID, 1, RGB(255, 255, 255));
    HGDIOBJ oldPen = SelectObject(dc, pen);
    Ellipse(dc, knob.left, knob.top, knob.right, knob.bottom);
    SelectObject(dc, old);
    SelectObject(dc, oldPen);
    DeleteObject(brush);
    DeleteObject(pen);
}

void TypeUnicode(const std::wstring& text) {
    std::vector<INPUT> inputs;
    inputs.reserve(text.size() * 2);
    for (wchar_t ch : text) {
        INPUT down{};
        down.type = INPUT_KEYBOARD;
        down.ki.wScan = ch;
        down.ki.dwFlags = KEYEVENTF_UNICODE;
        inputs.push_back(down);
        INPUT up = down;
        up.ki.dwFlags = KEYEVENTF_UNICODE | KEYEVENTF_KEYUP;
        inputs.push_back(up);
    }
    if (!inputs.empty()) SendInput(static_cast<UINT>(inputs.size()), inputs.data(), sizeof(INPUT));
}

void PressKey(WORD vk) {
    INPUT events[2]{};
    events[0].type = INPUT_KEYBOARD;
    events[0].ki.wVk = vk;
    events[1] = events[0];
    events[1].ki.dwFlags = KEYEVENTF_KEYUP;
    SendInput(2, events, sizeof(INPUT));
}

void SendAuthorizedFlyCommand(bool enable) {
    if (!g_gameWindow || !IsWindow(g_gameWindow)) {
        g_status = L"No se encontro la ventana de Minecraft.";
        return;
    }

    // This uses Minecraft's normal command/chat path. It does not forge packets
    // or bypass server permissions / anti-cheat checks.
    ShowWindow(g_overlayWindow, SW_HIDE);
    SetForegroundWindow(g_gameWindow);
    Sleep(130);
    PressKey('T');
    Sleep(120);
    TypeUnicode(enable ? L"/ability @s mayfly true" : L"/ability @s mayfly false");
    Sleep(60);
    PressKey(VK_RETURN);

    g_status = enable
        ? L"Solicitud enviada. Comprueba el chat: el mundo/servidor debe autorizar mayfly."
        : L"Solicitud de desactivar vuelo enviada. Comprueba la respuesta del juego.";
}

void Layout(int width, int height) {
    const int panelWidth = (std::min)(kWidth, width - 36);
    const int panelHeight = (std::min)(kHeight, height - 36);
    const int x = (width - panelWidth) / 2;
    const int y = (height - panelHeight) / 2;
    g_panel = MakeRect(x, y, panelWidth, panelHeight);

    g_gearButton = MakeRect(g_panel.right - 72, g_panel.top + 22, 42, 42);
    g_backButton = MakeRect(g_panel.left + 28, g_panel.top + 22, 90, 38);
    g_switchCard = MakeRect(g_panel.left + 42, g_panel.top + 150, panelWidth - 84, 150);
    g_switchTrack = MakeRect(g_switchCard.right - 104, g_switchCard.top + 52, 76, 38);
    g_settingsCard = MakeRect(g_panel.left + 42, g_panel.top + 112, panelWidth - 84, panelHeight - 160);
}

void PaintMain(HDC dc) {
    RECT hero = MakeRect(g_panel.left + 34, g_panel.top + 94, g_panel.right - g_panel.left - 68, 42);
    Label(dc, L"MODULOS", hero, RGB(139, 165, 202), 12, true);

    Fill(dc, g_switchCard, RGB(36, 45, 62), 16);
    RECT iconBox = MakeRect(g_switchCard.left + 22, g_switchCard.top + 34, 54, 54);
    Fill(dc, iconBox, RGB(43, 76, 105), 12);
    RECT wing = MakeRect(iconBox.left + 13, iconBox.top + 17, 28, 20);
    Label(dc, L"F", wing, RGB(153, 217, 255), 21, true, DT_CENTER | DT_VCENTER | DT_SINGLELINE);

    RECT title = MakeRect(g_switchCard.left + 94, g_switchCard.top + 28, 300, 30);
    RECT desc = MakeRect(g_switchCard.left + 94, g_switchCard.top + 62, 430, 42);
    Label(dc, L"FLY", title, RGB(250, 252, 255), 23, true);
    Label(dc, L"Solicitar permiso de vuelo en el mundo actual.", desc,
          RGB(165, 181, 207), 13, false, DT_LEFT | DT_TOP | DT_WORDBREAK);
    DrawSwitch(dc);

    RECT state = MakeRect(g_switchCard.left + 24, g_switchCard.bottom - 34, 420, 20);
    Label(dc, g_flyRequested ? L"INTERRUPTOR: ON" : L"INTERRUPTOR: OFF",
          state, g_flyRequested ? RGB(105, 226, 165) : RGB(172, 184, 203), 11, true);

    RECT note = MakeRect(g_panel.left + 44, g_switchCard.bottom + 24,
                         g_panel.right - g_panel.left - 88, 70);
    Label(dc,
        L"El interruptor envia /ability @s mayfly true o false por el chat normal de Minecraft. Requiere que el mundo tenga disponibles los comandos/funciones educativas y que tu cuenta tenga permisos. No fuerza el vuelo en servidores que lo deniegan.",
        note, RGB(151, 168, 194), 12, false, DT_LEFT | DT_TOP | DT_WORDBREAK);
}

void PaintSettings(HDC dc) {
    Fill(dc, g_settingsCard, RGB(36, 45, 62), 16);
    RECT title = MakeRect(g_settingsCard.left + 24, g_settingsCard.top + 24,
                          g_settingsCard.right - g_settingsCard.left - 48, 34);
    RECT method = MakeRect(title.left, title.bottom + 28, 650, 28);
    RECT permission = MakeRect(title.left, method.bottom + 20, 650, 70);
    RECT key = MakeRect(title.left, permission.bottom + 20, 650, 28);
    Label(dc, L"AJUSTES", title, RGB(249, 251, 255), 23, true);
    Label(dc, L"Metodo de vuelo: comando autorizado de Minecraft", method,
          RGB(171, 201, 245), 14, true);
    Label(dc,
        L"El juego valida el permiso. Si la orden se rechaza, el interruptor solo representa la solicitud y no significa que el vuelo se haya activado.",
        permission, RGB(172, 185, 207), 13, false, DT_LEFT | DT_TOP | DT_WORDBREAK);
    Label(dc, L"Tecla del menu: F8    |    Cerrar: ESC", key, RGB(150, 169, 197), 13, true);
}

void Paint(HWND hwnd) {
    PAINTSTRUCT ps{};
    HDC target = BeginPaint(hwnd, &ps);
    RECT client{};
    GetClientRect(hwnd, &client);
    const int w = client.right;
    const int h = client.bottom;
    HDC buffer = CreateCompatibleDC(target);
    HBITMAP bitmap = CreateCompatibleBitmap(target, w, h);
    HGDIOBJ oldBitmap = SelectObject(buffer, bitmap);

    HBRUSH keyBrush = CreateSolidBrush(kTransparencyKey);
    FillRect(buffer, &client, keyBrush);
    DeleteObject(keyBrush);

    Layout(w, h);
    Fill(buffer, g_panel, RGB(22, 28, 40), 18);

    RECT heading = MakeRect(g_panel.left + 30, g_panel.top + 18, 470, 40);
    RECT subtitle = MakeRect(g_panel.left + 32, g_panel.top + 55, 550, 22);
    Label(buffer, L"VOID  /  MOD MENU", heading, RGB(250, 252, 255), 27, true);
    Label(buffer, L"BEDROCK 26.71  -  FATE INJECTOR  -  WINDOWS X64",
          subtitle, RGB(129, 151, 184), 10, true);

    Fill(buffer, g_gearButton, RGB(40, 50, 69), 12);
    DrawGear(buffer, g_gearButton, RGB(197, 211, 234));

    if (g_settingsOpen) {
        Fill(buffer, g_backButton, RGB(40, 50, 69), 10);
        Label(buffer, L"<  VOLVER", g_backButton, RGB(207, 220, 241), 11, true,
              DT_CENTER | DT_VCENTER | DT_SINGLELINE);
        PaintSettings(buffer);
    } else {
        PaintMain(buffer);
    }

    RECT status = MakeRect(g_panel.left + 34, g_panel.bottom - 38,
                           g_panel.right - g_panel.left - 68, 20);
    Label(buffer, g_status, status, RGB(132, 154, 185), 10, false);

    BitBlt(target, 0, 0, w, h, buffer, 0, 0, SRCCOPY);
    SelectObject(buffer, oldBitmap);
    DeleteObject(bitmap);
    DeleteDC(buffer);
    EndPaint(hwnd, &ps);
}

BOOL CALLBACK FindGameWindowCallback(HWND hwnd, LPARAM) {
    DWORD pid = 0;
    GetWindowThreadProcessId(hwnd, &pid);
    if (pid != GetCurrentProcessId() || !IsWindowVisible(hwnd) || GetWindow(hwnd, GW_OWNER))
        return TRUE;
    RECT r{};
    if (!GetWindowRect(hwnd, &r)) return TRUE;
    const long long area = static_cast<long long>(r.right - r.left) * (r.bottom - r.top);
    if (area > g_largestWindowArea) {
        g_largestWindowArea = area;
        g_gameWindow = hwnd;
    }
    return TRUE;
}

void FindGameWindow() {
    g_gameWindow = nullptr;
    g_largestWindowArea = 0;
    EnumWindows(FindGameWindowCallback, 0);
}

void PositionOverlay() {
    if (!g_gameWindow || !IsWindow(g_gameWindow)) FindGameWindow();
    if (!g_gameWindow) return;
    RECT r{};
    if (!GetClientRect(g_gameWindow, &r)) return;
    POINT origin{0, 0};
    ClientToScreen(g_gameWindow, &origin);
    SetWindowPos(g_overlayWindow, HWND_TOPMOST, origin.x, origin.y,
        r.right - r.left, r.bottom - r.top, SWP_SHOWWINDOW);
    InvalidateRect(g_overlayWindow, nullptr, FALSE);
}

void Click(POINT p) {
    if (Hit(g_gearButton, p)) {
        g_settingsOpen = !g_settingsOpen;
        InvalidateRect(g_overlayWindow, nullptr, FALSE);
        return;
    }
    if (g_settingsOpen) {
        if (Hit(g_backButton, p)) {
            g_settingsOpen = false;
            InvalidateRect(g_overlayWindow, nullptr, FALSE);
        }
        return;
    }
    if (Hit(g_switchCard, p) || Hit(g_switchTrack, p)) {
        g_flyRequested = !g_flyRequested;
        SendAuthorizedFlyCommand(g_flyRequested);
        InvalidateRect(g_overlayWindow, nullptr, FALSE);
    }
}

LRESULT CALLBACK OverlayProc(HWND hwnd, UINT msg, WPARAM wp, LPARAM lp) {
    switch (msg) {
    case WM_ERASEBKGND:
        return 1;
    case WM_PAINT:
        Paint(hwnd);
        return 0;
    case WM_NCHITTEST: {
        POINT p{GET_X_LPARAM(lp), GET_Y_LPARAM(lp)};
        ScreenToClient(hwnd, &p);
        RECT client{};
        GetClientRect(hwnd, &client);
        Layout(client.right, client.bottom);
        return Hit(g_panel, p) ? HTCLIENT : HTTRANSPARENT;
    }
    case WM_LBUTTONUP: {
        POINT p{GET_X_LPARAM(lp), GET_Y_LPARAM(lp)};
        Click(p);
        return 0;
    }
    case WM_KEYDOWN:
        if (wp == VK_ESCAPE) {
            ShowWindow(hwnd, SW_HIDE);
            return 0;
        }
        break;
    case WM_CLOSE:
        ShowWindow(hwnd, SW_HIDE);
        return 0;
    }
    return DefWindowProcW(hwnd, msg, wp, lp);
}

LRESULT CALLBACK HotkeyProc(HWND hwnd, UINT msg, WPARAM wp, LPARAM lp) {
    if (msg == WM_HOTKEY && wp == 1) {
        if (!g_overlayWindow) {
            FindGameWindow();
            WNDCLASSEXW wc{};
            wc.cbSize = sizeof(wc);
            wc.lpfnWndProc = OverlayProc;
            wc.hInstance = g_module;
            wc.hCursor = LoadCursorW(nullptr, IDC_ARROW);
            wc.hbrBackground = CreateSolidBrush(kTransparencyKey);
            wc.lpszClassName = kOverlayClass;
            RegisterClassExW(&wc);

            g_overlayWindow = CreateWindowExW(
                WS_EX_LAYERED | WS_EX_TOPMOST | WS_EX_TOOLWINDOW,
                kOverlayClass, L"Void Mod Menu", WS_POPUP,
                0, 0, 800, 520, nullptr, nullptr, g_module, nullptr);
            if (g_overlayWindow)
                SetLayeredWindowAttributes(g_overlayWindow, kTransparencyKey, 0, LWA_COLORKEY);
        }
        if (g_overlayWindow) {
            if (IsWindowVisible(g_overlayWindow)) {
                ShowWindow(g_overlayWindow, SW_HIDE);
            } else {
                PositionOverlay();
                ShowWindow(g_overlayWindow, SW_SHOW);
                SetForegroundWindow(g_overlayWindow);
            }
        }
        return 0;
    }
    if (msg == WM_CLOSE) {
        UnregisterHotKey(hwnd, 1);
        DestroyWindow(hwnd);
        return 0;
    }
    if (msg == WM_DESTROY) {
        PostQuitMessage(0);
        return 0;
    }
    return DefWindowProcW(hwnd, msg, wp, lp);
}

DWORD WINAPI Worker(LPVOID) {
    WNDCLASSEXW wc{};
    wc.cbSize = sizeof(wc);
    wc.lpfnWndProc = HotkeyProc;
    wc.hInstance = g_module;
    wc.lpszClassName = kHotkeyClass;
    RegisterClassExW(&wc);

    g_hotkeyWindow = CreateWindowExW(0, kHotkeyClass, L"", 0,
        0, 0, 0, 0, HWND_MESSAGE, nullptr, g_module, nullptr);
    if (!g_hotkeyWindow || !RegisterHotKey(g_hotkeyWindow, 1, MOD_NOREPEAT, VK_F8))
        return 1;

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
        HANDLE thread = CreateThread(nullptr, 0, Worker, nullptr, 0, nullptr);
        if (thread) CloseHandle(thread);
    } else if (reason == DLL_PROCESS_DETACH) {
        if (g_hotkeyWindow && IsWindow(g_hotkeyWindow))
            PostMessageW(g_hotkeyWindow, WM_CLOSE, 0, 0);
    }
    return TRUE;
}
