#define WIN32_LEAN_AND_MEAN
#define NOMINMAX
#define _CRT_SECURE_NO_WARNINGS
#define UNICODE
#define _UNICODE

#include <windows.h>
#include <windowsx.h>
#include <mmsystem.h>

#include <algorithm>
#include <array>
#include <atomic>
#include <cstdio>
#include <cwchar>
#include <deque>

#pragma comment(lib, "user32.lib")
#pragma comment(lib, "gdi32.lib")
#pragma comment(lib, "winmm.lib")

namespace {

constexpr wchar_t kWindowClass[] = L"CpsOverlay_2671_Window";
constexpr wchar_t kWindowTitle[] = L"CpsOverlay 26.71";
constexpr int kWindowWidth = 360;
constexpr int kWindowHeight = 228;
constexpr int kMargin = 14;
constexpr double kClickWindowMs = 1000.0;

HINSTANCE g_module = nullptr;
std::atomic<bool> g_running{false};
HWND g_window = nullptr;
HFONT g_titleFont = nullptr;
HFONT g_bodyFont = nullptr;
HFONT g_smallFont = nullptr;

bool g_overlayEnabled = true;
bool g_showCps = true;
bool g_showKeys = true;
bool g_menuOpen = false;
int g_corner = 0;
int g_leftCps = 0;
int g_rightCps = 0;
std::array<bool, 6> g_keys{};

void LogLine(const char* message) {
    if (g_module == nullptr) return;

    wchar_t path[MAX_PATH]{};
    const DWORD length = GetModuleFileNameW(g_module, path, MAX_PATH);
    if (length == 0 || length >= MAX_PATH) return;

    wchar_t* extension = wcsrchr(path, L'.');
    if (extension == nullptr) return;
    wcscpy_s(extension, MAX_PATH - static_cast<size_t>(extension - path), L".log");

    FILE* file = _wfopen(path, L"a");
    if (file == nullptr) return;
    std::fprintf(file, "%s\n", message);
    std::fclose(file);
}

double NowMs() {
    static const double frequency = [] {
        LARGE_INTEGER value{};
        QueryPerformanceFrequency(&value);
        return static_cast<double>(value.QuadPart);
    }();

    LARGE_INTEGER counter{};
    QueryPerformanceCounter(&counter);
    return static_cast<double>(counter.QuadPart) * 1000.0 / frequency;
}

void FillRoundedRect(HDC dc, const RECT& rect, COLORREF color, int radius = 10) {
    HBRUSH brush = CreateSolidBrush(color);
    HPEN pen = CreatePen(PS_SOLID, 1, color);
    HGDIOBJ oldBrush = SelectObject(dc, brush);
    HGDIOBJ oldPen = SelectObject(dc, pen);
    RoundRect(dc, rect.left, rect.top, rect.right, rect.bottom, radius, radius);
    SelectObject(dc, oldBrush);
    SelectObject(dc, oldPen);
    DeleteObject(brush);
    DeleteObject(pen);
}

void DrawTextLine(HDC dc, const wchar_t* text, RECT rect, HFONT font, COLORREF color,
                  UINT flags = DT_LEFT | DT_VCENTER | DT_SINGLELINE) {
    HGDIOBJ oldFont = SelectObject(dc, font);
    SetBkMode(dc, TRANSPARENT);
    SetTextColor(dc, color);
    DrawTextW(dc, text, -1, &rect, flags | DT_NOPREFIX);
    SelectObject(dc, oldFont);
}

void DrawKeyCap(HDC dc, int x, int y, const wchar_t* label, bool active, int width = 34) {
    RECT cap{x, y, x + width, y + 30};
    FillRoundedRect(dc, cap, active ? RGB(40, 120, 210) : RGB(43, 48, 59), 6);
    RECT textRect{x, y + 1, x + width, y + 29};
    DrawTextLine(dc, label, textRect, g_smallFont, RGB(245, 247, 250), DT_CENTER | DT_VCENTER | DT_SINGLELINE);
}

void DrawToggleRow(HDC dc, int y, const wchar_t* title, const wchar_t* subtitle, bool enabled) {
    RECT row{18, y, 342, y + 48};
    FillRoundedRect(dc, row, RGB(35, 40, 51), 8);

    RECT titleRect{31, y + 4, 240, y + 25};
    DrawTextLine(dc, title, titleRect, g_bodyFont, RGB(242, 245, 250));

    RECT subtitleRect{31, y + 24, 260, y + 43};
    DrawTextLine(dc, subtitle, subtitleRect, g_smallFont, RGB(157, 167, 182));

    RECT toggle{290, y + 12, 326, y + 36};
    FillRoundedRect(dc, toggle, enabled ? RGB(38, 151, 105) : RGB(74, 80, 91), 12);
    const int knobX = enabled ? 306 : 292;
    RECT knob{knobX, y + 14, knobX + 20, y + 34};
    FillRoundedRect(dc, knob, RGB(250, 252, 255), 10);
}

void PaintHud(HDC dc) {
    const int hudHeight = g_showKeys ? 142 : 72;
    RECT panel{8, 8, 242, 8 + hudHeight};
    FillRoundedRect(dc, panel, RGB(18, 22, 30), 12);

    RECT titleRect{22, 16, 226, 42};
    DrawTextLine(dc, L"CPS OVERLAY", titleRect, g_titleFont, RGB(85, 173, 255));

    if (g_showCps) {
        wchar_t cps[96]{};
        swprintf_s(cps, L"LMB  %d CPS       RMB  %d CPS", g_leftCps, g_rightCps);
        RECT cpsRect{22, 43, 228, 68};
        DrawTextLine(dc, cps, cpsRect, g_bodyFont, RGB(244, 246, 250));
    }

    if (g_showKeys) {
        const int rowY = g_showCps ? 89 : 54;
        DrawKeyCap(dc, 89, rowY, L"W", g_keys[0]);
        DrawKeyCap(dc, 51, rowY + 34, L"A", g_keys[1]);
        DrawKeyCap(dc, 89, rowY + 34, L"S", g_keys[2]);
        DrawKeyCap(dc, 127, rowY + 34, L"D", g_keys[3]);
        DrawKeyCap(dc, 175, rowY, L"SH", g_keys[5], 48);
        DrawKeyCap(dc, 175, rowY + 34, L"SPC", g_keys[4], 48);
    }
}

void PaintMenu(HDC dc) {
    RECT panel{8, 8, 352, 220};
    FillRoundedRect(dc, panel, RGB(18, 22, 30), 12);

    RECT heading{22, 14, 270, 42};
    DrawTextLine(dc, L"CPS OVERLAY  /  MOD MENU", heading, g_titleFont, RGB(85, 173, 255));

    RECT closeRect{310, 13, 340, 42};
    FillRoundedRect(dc, closeRect, RGB(52, 59, 72), 7);
    RECT closeText{310, 13, 340, 42};
    DrawTextLine(dc, L"X", closeText, g_bodyFont, RGB(246, 248, 252), DT_CENTER | DT_VCENTER | DT_SINGLELINE);

    DrawToggleRow(dc, 54, L"CPS Counter", L"Left and right clicks per second", g_showCps);
    DrawToggleRow(dc, 108, L"Keystrokes", L"W A S D, SPACE and SHIFT display", g_showKeys);

    RECT help{22, 166, 338, 206};
    DrawTextLine(dc, L"Right Shift: menu    F7: HUD    F8: position", help,
                 g_smallFont, RGB(157, 167, 182), DT_CENTER | DT_VCENTER | DT_SINGLELINE);
}

LRESULT CALLBACK WindowProc(HWND hwnd, UINT message, WPARAM wParam, LPARAM lParam) {
    switch (message) {
        case WM_PAINT: {
            PAINTSTRUCT paint{};
            HDC dc = BeginPaint(hwnd, &paint);
            RECT client{};
            GetClientRect(hwnd, &client);
            HBRUSH transparent = CreateSolidBrush(RGB(0, 0, 0));
            FillRect(dc, &client, transparent);
            DeleteObject(transparent);

            if (g_menuOpen) PaintMenu(dc);
            else PaintHud(dc);

            EndPaint(hwnd, &paint);
            return 0;
        }
        case WM_ERASEBKGND:
            return 1;
        case WM_NCHITTEST:
            return g_menuOpen ? HTCLIENT : HTTRANSPARENT;
        case WM_MOUSEACTIVATE:
            return MA_NOACTIVATE;
        case WM_LBUTTONUP: {
            if (!g_menuOpen) return 0;
            const int x = GET_X_LPARAM(lParam);
            const int y = GET_Y_LPARAM(lParam);

            if (x >= 300 && y >= 8 && y <= 48) {
                g_menuOpen = false;
            } else if (y >= 54 && y < 102) {
                g_showCps = !g_showCps;
                if (!g_showCps) {
                    g_leftCps = 0;
                    g_rightCps = 0;
                }
            } else if (y >= 108 && y < 156) {
                g_showKeys = !g_showKeys;
                if (!g_showKeys) g_keys.fill(false);
            }
            InvalidateRect(hwnd, nullptr, FALSE);
            return 0;
        }
        default:
            return DefWindowProcW(hwnd, message, wParam, lParam);
    }
}

void SetMenuHitTesting(HWND hwnd) {
    LONG_PTR style = GetWindowLongPtrW(hwnd, GWL_EXSTYLE);
    const LONG_PTR desired = g_menuOpen ? (style & ~static_cast<LONG_PTR>(WS_EX_TRANSPARENT))
                                        : (style | static_cast<LONG_PTR>(WS_EX_TRANSPARENT));
    if (style == desired) return;
    SetWindowLongPtrW(hwnd, GWL_EXSTYLE, desired);
    SetWindowPos(hwnd, nullptr, 0, 0, 0, 0,
                 SWP_NOMOVE | SWP_NOSIZE | SWP_NOZORDER | SWP_NOACTIVATE | SWP_FRAMECHANGED);
}

void PositionOverlay(HWND hwnd, HWND game, int* outX, int* outY) {
    RECT client{};
    GetClientRect(game, &client);
    POINT origin{0, 0};
    ClientToScreen(game, &origin);

    const int width = client.right - client.left;
    const int height = client.bottom - client.top;
    switch (g_corner) {
        case 0:
            *outX = origin.x + kMargin;
            *outY = origin.y + kMargin;
            break;
        case 1:
            *outX = origin.x + width - kWindowWidth - kMargin;
            *outY = origin.y + kMargin;
            break;
        case 2:
            *outX = origin.x + width - kWindowWidth - kMargin;
            *outY = origin.y + height - kWindowHeight - kMargin;
            break;
        default:
            *outX = origin.x + kMargin;
            *outY = origin.y + height - kWindowHeight - kMargin;
            break;
    }
}

void UpdateKeyboardState() {
    g_keys[0] = (GetAsyncKeyState('W') & 0x8000) != 0;
    g_keys[1] = (GetAsyncKeyState('A') & 0x8000) != 0;
    g_keys[2] = (GetAsyncKeyState('S') & 0x8000) != 0;
    g_keys[3] = (GetAsyncKeyState('D') & 0x8000) != 0;
    g_keys[4] = (GetAsyncKeyState(VK_SPACE) & 0x8000) != 0;
    g_keys[5] = (GetAsyncKeyState(VK_SHIFT) & 0x8000) != 0;
}

DWORD WINAPI OverlayThread(void*) {
    timeBeginPeriod(1);

    WNDCLASSEXW windowClass{};
    windowClass.cbSize = sizeof(windowClass);
    windowClass.lpfnWndProc = WindowProc;
    windowClass.hInstance = g_module;
    windowClass.lpszClassName = kWindowClass;

    if (!RegisterClassExW(&windowClass) && GetLastError() != ERROR_CLASS_ALREADY_EXISTS) {
        LogLine("Error: window class registration failed");
        timeEndPeriod(1);
        return 1;
    }

    g_window = CreateWindowExW(
        WS_EX_LAYERED | WS_EX_TRANSPARENT | WS_EX_TOPMOST | WS_EX_TOOLWINDOW | WS_EX_NOACTIVATE,
        kWindowClass, kWindowTitle, WS_POPUP, 0, 0, kWindowWidth, kWindowHeight,
        nullptr, nullptr, g_module, nullptr);

    if (g_window == nullptr) {
        LogLine("Error: overlay window creation failed");
        UnregisterClassW(kWindowClass, g_module);
        timeEndPeriod(1);
        return 1;
    }

    SetLayeredWindowAttributes(g_window, RGB(0, 0, 0), 242, LWA_COLORKEY | LWA_ALPHA);
    g_titleFont = CreateFontW(-18, 0, 0, 0, FW_BOLD, FALSE, FALSE, FALSE, DEFAULT_CHARSET,
                              OUT_DEFAULT_PRECIS, CLIP_DEFAULT_PRECIS, ANTIALIASED_QUALITY,
                              DEFAULT_PITCH | FF_DONTCARE, L"Segoe UI");
    g_bodyFont = CreateFontW(-14, 0, 0, 0, FW_SEMIBOLD, FALSE, FALSE, FALSE, DEFAULT_CHARSET,
                             OUT_DEFAULT_PRECIS, CLIP_DEFAULT_PRECIS, ANTIALIASED_QUALITY,
                             DEFAULT_PITCH | FF_DONTCARE, L"Segoe UI");
    g_smallFont = CreateFontW(-12, 0, 0, 0, FW_BOLD, FALSE, FALSE, FALSE, DEFAULT_CHARSET,
                              OUT_DEFAULT_PRECIS, CLIP_DEFAULT_PRECIS, ANTIALIASED_QUALITY,
                              DEFAULT_PITCH | FF_DONTCARE, L"Segoe UI");

    LogLine("CpsOverlay 26.71 started");

    const DWORD gamePid = GetCurrentProcessId();
    std::deque<double> leftClicks;
    std::deque<double> rightClicks;
    bool previousLeft = false;
    bool previousRight = false;
    bool previousMenu = false;
    bool previousF7 = false;
    bool previousF8 = false;
    bool previouslyShown = false;
    int lastX = 0;
    int lastY = 0;
    double lastUpdate = 0.0;
    double lastTopmost = 0.0;

    while (g_running.load()) {
        MSG message{};
        while (PeekMessageW(&message, nullptr, 0, 0, PM_REMOVE)) {
            TranslateMessage(&message);
            DispatchMessageW(&message);
        }

        const double now = NowMs();
        HWND foreground = GetForegroundWindow();
        DWORD foregroundPid = 0;
        if (foreground != nullptr) GetWindowThreadProcessId(foreground, &foregroundPid);
        const bool inGame = foreground != nullptr && foreground != g_window && foregroundPid == gamePid;

        if (inGame) {
            const bool swapped = GetSystemMetrics(SM_SWAPBUTTON) != 0;
            const bool left = (GetAsyncKeyState(swapped ? VK_RBUTTON : VK_LBUTTON) & 0x8000) != 0;
            const bool right = (GetAsyncKeyState(swapped ? VK_LBUTTON : VK_RBUTTON) & 0x8000) != 0;
            const bool menu = (GetAsyncKeyState(VK_RSHIFT) & 0x8000) != 0;
            const bool f7 = (GetAsyncKeyState(VK_F7) & 0x8000) != 0;
            const bool f8 = (GetAsyncKeyState(VK_F8) & 0x8000) != 0;

            if (g_showCps) {
                if (left && !previousLeft) leftClicks.push_back(now);
                if (right && !previousRight) rightClicks.push_back(now);
            }
            previousLeft = left;
            previousRight = right;

            if (menu && !previousMenu) g_menuOpen = !g_menuOpen;
            if (f7 && !previousF7) g_overlayEnabled = !g_overlayEnabled;
            if (f8 && !previousF8) g_corner = (g_corner + 1) % 4;
            previousMenu = menu;
            previousF7 = f7;
            previousF8 = f8;

            if (g_showKeys) UpdateKeyboardState();
            else g_keys.fill(false);
        } else {
            previousLeft = false;
            previousRight = false;
            previousMenu = false;
            previousF7 = false;
            previousF8 = false;
            g_keys.fill(false);
        }

        while (!leftClicks.empty() && now - leftClicks.front() > kClickWindowMs) leftClicks.pop_front();
        while (!rightClicks.empty() && now - rightClicks.front() > kClickWindowMs) rightClicks.pop_front();
        g_leftCps = g_showCps ? static_cast<int>(leftClicks.size()) : 0;
        g_rightCps = g_showCps ? static_cast<int>(rightClicks.size()) : 0;
        if (!g_showCps) {
            leftClicks.clear();
            rightClicks.clear();
        }

        if (now - lastUpdate >= 40.0) {
            lastUpdate = now;
            SetMenuHitTesting(g_window);

            const bool shouldShow = inGame && g_overlayEnabled && (g_showCps || g_showKeys || g_menuOpen);
            if (shouldShow) {
                int x = 0;
                int y = 0;
                PositionOverlay(g_window, foreground, &x, &y);
                if (!previouslyShown || x != lastX || y != lastY || now - lastTopmost > 500.0) {
                    SetWindowPos(g_window, HWND_TOPMOST, x, y, kWindowWidth, kWindowHeight,
                                 SWP_NOACTIVATE | SWP_SHOWWINDOW);
                    lastX = x;
                    lastY = y;
                    lastTopmost = now;
                    previouslyShown = true;
                }
                InvalidateRect(g_window, nullptr, FALSE);
                UpdateWindow(g_window);
            } else if (previouslyShown) {
                ShowWindow(g_window, SW_HIDE);
                previouslyShown = false;
            }
        }

        Sleep(inGame ? 2 : 25);
    }

    if (g_window != nullptr) {
        DestroyWindow(g_window);
        g_window = nullptr;
    }
    UnregisterClassW(kWindowClass, g_module);

    if (g_titleFont != nullptr) DeleteObject(g_titleFont);
    if (g_bodyFont != nullptr) DeleteObject(g_bodyFont);
    if (g_smallFont != nullptr) DeleteObject(g_smallFont);
    g_titleFont = nullptr;
    g_bodyFont = nullptr;
    g_smallFont = nullptr;

    timeEndPeriod(1);
    LogLine("CpsOverlay stopped");
    return 0;
}

} // namespace

BOOL WINAPI DllMain(HINSTANCE instance, DWORD reason, LPVOID) {
    if (reason == DLL_PROCESS_ATTACH) {
        g_module = instance;
        DisableThreadLibraryCalls(instance);
        g_running.store(true);
        HANDLE thread = CreateThread(nullptr, 0, OverlayThread, nullptr, 0, nullptr);
        if (thread == nullptr) {
            g_running.store(false);
            return FALSE;
        }
        CloseHandle(thread);
    } else if (reason == DLL_PROCESS_DETACH) {
        g_running.store(false);
    }
    return TRUE;
}