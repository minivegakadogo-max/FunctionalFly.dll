#define WIN32_LEAN_AND_MEAN
#define NOMINMAX
#include <windows.h>
#include <windowsx.h>
#include <shellapi.h>
#include <string>
#include <vector>
#include <algorithm>
#include <cstdint>
#include <cwctype>
#include <utility>

namespace {
constexpr wchar_t kHotkeyClass[] = L"VoidFateBrowserHotkey";
constexpr wchar_t kOverlayClass[] = L"VoidFateBrowserOverlay";
constexpr COLORREF kKey = RGB(255, 0, 255);
constexpr int kPanelWidth = 1000;
constexpr int kPanelHeight = 700;
constexpr int kRowHeight = 46;
constexpr int kVisibleRows = 10;

struct Server {
    const wchar_t* name;
    const wchar_t* host;
    const wchar_t* description;
    const wchar_t* category;
};

const std::vector<Server> kServers = {
    {L"The Hive", L"geo.hivebedrock.network", L"Minijuegos, BedWars, Hide and Seek", L"DESTACADO"},
    {L"CubeCraft", L"mco.cubecraft.net", L"EggWars, SkyWars, BedWars", L"DESTACADO"},
    {L"Lifeboat", L"mco.lbsg.net", L"Survival Games, SkyWars, BedWars", L"DESTACADO"},
    {L"Mineville Zeqa", L"play.inpvp.net", L"Minijuegos, duelos y MegaSMP", L"DESTACADO"},
    {L"Galaxite", L"play.galaxite.net", L"Minijuegos y experiencias", L"DESTACADO"},
    {L"Enchanted", L"play.enchanted.gg", L"Minijuegos y Skyblock", L"DESTACADO"},
    {L"MegaSMP", L"play.megasmp.gg", L"Experiencia de supervivencia", L"DESTACADO"},
    {L"SoulSteel", L"", L"Experiencia destacada de Noxcrew", L"EXPERIENCIA"},
    {L"Mob Maze", L"", L"Experiencia destacada de Gamemode One", L"EXPERIENCIA"},
    {L"GenWars", L"", L"Experiencia destacada de InPvP", L"EXPERIENCIA"},
    {L"OneBlockOnline", L"", L"Experiencia destacada de InPvP", L"EXPERIENCIA"},
    {L"Dimension Clash", L"", L"Experiencia destacada de Shapescape", L"EXPERIENCIA"},
    {L"Treasure Hunt", L"", L"Experiencia destacada de Enchanted", L"EXPERIENCIA"},
    {L"SurvivalOnline Beta", L"", L"Experiencia beta publicada", L"EXPERIENCIA"}
};

HINSTANCE g_module = nullptr;
HWND g_hotkeyWindow = nullptr;
HWND g_overlayWindow = nullptr;
HWND g_gameWindow = nullptr;
bool g_realmsPage = false;
int g_selected = 0;
int g_scroll = 0;
long long g_bestArea = 0;
enum class RealmFocus { None, InviteCode, RealmId };
RealmFocus g_realmFocus = RealmFocus::None;
std::wstring g_realmInviteCode;
std::wstring g_realmId;
std::wstring g_realmStatus = L"Selecciona un campo y pega tu codigo o ID.";
RECT g_panel{}, g_list{}, g_join{}, g_serversTab{}, g_realmsTab{}, g_official{};
RECT g_realmInviteInput{}, g_realmInviteButton{}, g_realmIdInput{}, g_realmIdButton{};

RECT MakeRect(int x, int y, int w, int h) { return RECT{x, y, x + w, y + h}; }
bool Hit(const RECT& r, POINT p) {
    return p.x >= r.left && p.x < r.right && p.y >= r.top && p.y < r.bottom;
}
std::wstring S(const wchar_t* s) { return s ? s : L""; }

void Fill(HDC dc, const RECT& r, COLORREF color) {
    HBRUSH b = CreateSolidBrush(color);
    HPEN p = CreatePen(PS_SOLID, 1, color);
    HGDIOBJ ob = SelectObject(dc, b);
    HGDIOBJ op = SelectObject(dc, p);
    RoundRect(dc, r.left, r.top, r.right, r.bottom, 9, 9);
    SelectObject(dc, ob);
    SelectObject(dc, op);
    DeleteObject(b);
    DeleteObject(p);
}

void DrawLabel(HDC dc, const std::wstring& s, RECT r, COLORREF color,
              int size = 15, bool bold = false, UINT flags = DT_LEFT | DT_VCENTER | DT_SINGLELINE | DT_END_ELLIPSIS) {
    HFONT f = CreateFontW(-size, 0, 0, 0, bold ? FW_BOLD : FW_NORMAL,
        FALSE, FALSE, FALSE, DEFAULT_CHARSET, OUT_DEFAULT_PRECIS,
        CLIP_DEFAULT_PRECIS, CLEARTYPE_QUALITY, DEFAULT_PITCH | FF_DONTCARE, L"Segoe UI");
    HGDIOBJ old = SelectObject(dc, f);
    SetBkMode(dc, TRANSPARENT);
    SetTextColor(dc, color);
    DrawTextW(dc, s.c_str(), static_cast<int>(s.size()), &r, flags);
    SelectObject(dc, old);
    DeleteObject(f);
}

void OpenUri(const std::wstring& uri) {
    const HINSTANCE result = ShellExecuteW(g_overlayWindow, L"open", uri.c_str(), nullptr, nullptr, SW_SHOWNORMAL);
    if (reinterpret_cast<INT_PTR>(result) <= 32) {
        g_realmStatus = L"No se pudo abrir Minecraft. Comprueba la asociacion minecraft://.";
    }
}

std::wstring TrimRealmText(std::wstring value) {
    while (!value.empty() && iswspace(value.front())) value.erase(value.begin());
    while (!value.empty() && iswspace(value.back())) value.pop_back();
    return value;
}

std::wstring RealmToken(std::wstring value) {
    value = TrimRealmText(std::move(value));
    const auto marker = value.find(L"realms.gg/");
    if (marker != std::wstring::npos) value = value.substr(marker + 10);
    else if (value.rfind(L"https://", 0) == 0 || value.rfind(L"http://", 0) == 0) {
        const auto start = value.find(L"://") + 3;
        const auto slash = value.find(L'/', start);
        if (slash != std::wstring::npos) value = value.substr(slash + 1);
    }
    const auto suffix = value.find_first_of(L"?#/");
    if (suffix != std::wstring::npos) value.resize(suffix);
    return TrimRealmText(std::move(value));
}

bool ValidRealmToken(const std::wstring& value) {
    if (value.empty() || value.size() > 128) return false;
    for (wchar_t ch : value) {
        if (!((ch >= L'a' && ch <= L'z') || (ch >= L'A' && ch <= L'Z') ||
              (ch >= L'0' && ch <= L'9') || ch == L'-' || ch == L'_')) return false;
    }
    return true;
}

void AcceptRealmInvite() {
    const std::wstring code = RealmToken(g_realmInviteCode);
    if (!ValidRealmToken(code)) {
        g_realmStatus = L"Codigo no valido. Pega el codigo o el enlace realms.gg/...";
        InvalidateRect(g_overlayWindow, nullptr, FALSE);
        return;
    }
    g_realmStatus = L"Invitacion enviada a Minecraft. La cuenta debe tener sesion Xbox valida.";
    OpenUri(L"minecraft://acceptRealmInvite?inviteID=" + code);
    InvalidateRect(g_overlayWindow, nullptr, FALSE);
}

void ConnectRealmById() {
    const std::wstring id = TrimRealmText(g_realmId);
    if (!ValidRealmToken(id)) {
        g_realmStatus = L"ID no valido. Usa letras, numeros, guion o guion bajo.";
        InvalidateRect(g_overlayWindow, nullptr, FALSE);
        return;
    }
    g_realmStatus = L"Solicitud enviada a Minecraft. El Realm debe permitir tu acceso.";
    OpenUri(L"minecraft://connectToRealm?realmId=" + id);
    InvalidateRect(g_overlayWindow, nullptr, FALSE);
}

void PasteRealmText() {
    if (g_realmFocus == RealmFocus::None || !OpenClipboard(g_overlayWindow)) return;
    HANDLE data = GetClipboardData(CF_UNICODETEXT);
    if (data) {
        const wchar_t* text = static_cast<const wchar_t*>(GlobalLock(data));
        if (text) {
            std::wstring pasted(text);
            GlobalUnlock(data);
            if (pasted.size() > 128) pasted.resize(128);
            if (g_realmFocus == RealmFocus::InviteCode) g_realmInviteCode = std::move(pasted);
            else g_realmId = std::move(pasted);
            g_realmStatus = L"Texto pegado. Pulsa el boton para continuar.";
        }
    }
    CloseClipboard();
    InvalidateRect(g_overlayWindow, nullptr, FALSE);
}

void FillEllipse(HDC dc, const RECT& rect, COLORREF color) {
    HBRUSH brush = CreateSolidBrush(color);
    HPEN pen = CreatePen(PS_SOLID, 1, color);
    HGDIOBJ oldBrush = SelectObject(dc, brush);
    HGDIOBJ oldPen = SelectObject(dc, pen);
    Ellipse(dc, rect.left, rect.top, rect.right, rect.bottom);
    SelectObject(dc, oldBrush);
    SelectObject(dc, oldPen);
    DeleteObject(brush);
    DeleteObject(pen);
}

void DrawRealmIsland(HDC dc, const RECT& hero) {
    Fill(dc, hero, RGB(30, 34, 66));

    const int w = hero.right - hero.left;
    const int h = hero.bottom - hero.top;
    const POINT stars[] = {
        {hero.left + w/12, hero.top + h/5}, {hero.left + w/5, hero.top + h/3},
        {hero.left + w/3, hero.top + h/6}, {hero.left + w/2, hero.top + h/3},
        {hero.left + w*3/4, hero.top + h/5}, {hero.left + w*9/10, hero.top + h/3},
        {hero.left + w*2/3, hero.top + h/2}, {hero.left + w/8, hero.top + h*2/3}
    };
    for (int i=0; i<static_cast<int>(sizeof(stars)/sizeof(stars[0])); ++i) {
        RECT dot = MakeRect(stars[i].x, stars[i].y, (i%3)==0 ? 5 : 3, (i%3)==0 ? 5 : 3);
        FillEllipse(dc, dot, (i%2)==0 ? RGB(224,226,255) : RGB(132,157,225));
    }

    RECT moon = MakeRect(hero.left + w*3/4, hero.top + 26, 82, 82);
    FillEllipse(dc, moon, RGB(245,224,174));
    RECT moonCut = MakeRect(moon.left + 23, moon.top - 8, 78, 78);
    FillEllipse(dc, moonCut, RGB(30,34,66));

    const int cx = hero.left + w*57/100;
    const int baseY = hero.top + h*70/100;
    POINT islandTop[] = {
        {cx-112,baseY-27},{cx-72,baseY-53},{cx-18,baseY-63},
        {cx+46,baseY-52},{cx+105,baseY-25},{cx+78,baseY+2},
        {cx-73,baseY+2}
    };
    HBRUSH grass = CreateSolidBrush(RGB(83,157,112));
    HPEN grassPen = CreatePen(PS_SOLID, 1, RGB(83,157,112));
    HGDIOBJ oldB = SelectObject(dc, grass);
    HGDIOBJ oldP = SelectObject(dc, grassPen);
    Polygon(dc, islandTop, static_cast<int>(sizeof(islandTop)/sizeof(islandTop[0])));
    SelectObject(dc, oldB); SelectObject(dc, oldP);
    DeleteObject(grass); DeleteObject(grassPen);

    POINT rock[] = {
        {cx-73,baseY-2},{cx+78,baseY-2},{cx+52,baseY+37},
        {cx+22,baseY+63},{cx-12,baseY+82},{cx-37,baseY+52}
    };
    HBRUSH stone = CreateSolidBrush(RGB(75,82,117));
    HPEN stonePen = CreatePen(PS_SOLID, 1, RGB(75,82,117));
    oldB = SelectObject(dc, stone); oldP = SelectObject(dc, stonePen);
    Polygon(dc, rock, static_cast<int>(sizeof(rock)/sizeof(rock[0])));
    SelectObject(dc, oldB); SelectObject(dc, oldP);
    DeleteObject(stone); DeleteObject(stonePen);

    RECT trunk = MakeRect(cx-10, baseY-103, 13, 45);
    Fill(dc, trunk, RGB(111,77,59));
    RECT canopy1 = MakeRect(cx-37, baseY-137, 55, 53);
    RECT canopy2 = MakeRect(cx-61, baseY-119, 43, 42);
    RECT canopy3 = MakeRect(cx-4, baseY-120, 45, 43);
    FillEllipse(dc, canopy1, RGB(75,142,99));
    FillEllipse(dc, canopy2, RGB(82,153,107));
    FillEllipse(dc, canopy3, RGB(65,128,91));

    POINT crystal1[] = {{cx+88,baseY-45},{cx+105,baseY-78},{cx+120,baseY-45},{cx+105,baseY-17}};
    POINT crystal2[] = {{cx-109,baseY-35},{cx-94,baseY-61},{cx-80,baseY-35},{cx-94,baseY-12}};
    HBRUSH crystal = CreateSolidBrush(RGB(113,190,224));
    HPEN crystalPen = CreatePen(PS_SOLID, 1, RGB(168,222,244));
    oldB = SelectObject(dc, crystal); oldP = SelectObject(dc, crystalPen);
    Polygon(dc, crystal1, 4); Polygon(dc, crystal2, 4);
    SelectObject(dc, oldB); SelectObject(dc, oldP);
    DeleteObject(crystal); DeleteObject(crystalPen);

    RECT glow = MakeRect(hero.left + 24, hero.bottom - 34, hero.right - 24, 2);
    Fill(dc, glow, RGB(94,117,185));
}

void Layout(int w, int h) {
    const int pw = (std::min)(kPanelWidth, w - 50);
    const int ph = (std::min)(kPanelHeight, h - 50);
    const int x = (w - pw) / 2;
    const int y = (h - ph) / 2;
    g_panel = MakeRect(x, y, pw, ph);
    const int listWidth = (pw * 57) / 100;
    g_list = MakeRect(x + 24, y + 136, listWidth, ph - 176);
    g_join = MakeRect(x + listWidth + 52, y + ph - 104, pw - listWidth - 76, 48);
    g_serversTab = MakeRect(x + 24, y + 72, 150, 34);
    g_realmsTab = MakeRect(x + 184, y + 72, 110, 34);
    g_official = MakeRect(x + pw - 260, y + 72, 236, 34);
}

void PaintServerPage(HDC dc) {
    Fill(dc, g_serversTab, RGB(54, 118, 206));
    Fill(dc, g_realmsTab, RGB(51, 59, 73));
    Fill(dc, g_official, RGB(51, 59, 73));
    DrawLabel(dc, L"SERVIDORES", g_serversTab, RGB(255,255,255), 15, true, DT_CENTER | DT_VCENTER | DT_SINGLELINE);
    DrawLabel(dc, L"REALMS", g_realmsTab, RGB(222,228,238), 15, true, DT_CENTER | DT_VCENTER | DT_SINGLELINE);
    DrawLabel(dc, L"ABRIR PESTANA OFICIAL", g_official, RGB(222,228,238), 13, true, DT_CENTER | DT_VCENTER | DT_SINGLELINE);

    RECT hdr = MakeRect(g_list.left, g_panel.top + 111, g_list.right - g_list.left, 22);
    DrawLabel(dc, L"CATALOGO LOCAL  /  SERVIDORES Y EXPERIENCIAS", hdr, RGB(163,180,205), 12, true);
    for (int row = 0; row < kVisibleRows; ++row) {
        const int index = g_scroll + row;
        if (index >= static_cast<int>(kServers.size())) break;
        RECT card = MakeRect(g_list.left, g_list.top + row * (kRowHeight + 7),
                             g_list.right - g_list.left, kRowHeight);
        const bool selected = index == g_selected;
        Fill(dc, card, selected ? RGB(48,86,139) : RGB(39,47,61));
        RECT name = MakeRect(card.left + 12, card.top + 3, card.right - card.left - 24, 21);
        RECT status = MakeRect(card.left + 12, card.top + 24, card.right - card.left - 24, 18);
        const bool host = *kServers[static_cast<size_t>(index)].host != L'\0';
        DrawLabel(dc, S(kServers[static_cast<size_t>(index)].name), name, RGB(247,249,253), 15, true);
        DrawLabel(dc, host ? L"FICHA LOCAL  -  DIRECCION DISPONIBLE" : L"FICHA LOCAL  -  SIN IP PUBLICA",
                 status, host ? RGB(146,219,169) : RGB(231,189,118), 10);
    }

    const auto& item = kServers[static_cast<size_t>(g_selected)];
    const int rightX = g_list.right + 24;
    const int rightW = g_panel.right - rightX - 28;
    RECT title = MakeRect(rightX, g_panel.top + 145, rightW, 40);
    RECT desc = MakeRect(rightX, title.bottom + 22, rightW, 68);
    RECT hostLabel = MakeRect(rightX, desc.bottom + 14, rightW, 20);
    RECT host = MakeRect(rightX, hostLabel.bottom + 2, rightW, 38);
    RECT port = MakeRect(rightX, host.bottom + 2, rightW, 24);
    RECT info = MakeRect(rightX, port.bottom + 22, rightW, 70);
    DrawLabel(dc, S(item.name), title, RGB(255,255,255), 24, true);
    DrawLabel(dc, S(item.description), desc, RGB(194,204,219), 15, false, DT_LEFT | DT_TOP | DT_WORDBREAK);
    DrawLabel(dc, L"DIRECCION", hostLabel, RGB(139,158,185), 11, true);
    const bool hasHost = *item.host != L'\0';
    DrawLabel(dc, hasHost ? S(item.host) : L"No publicada", host,
        hasHost ? RGB(255,255,255) : RGB(231,189,118), 14, true);
    DrawLabel(dc, hasHost ? L"Puerto Bedrock: 19132" : L"Conexion directa no disponible",
        port, RGB(160,174,197), 11);
    DrawLabel(dc, L"FICHA LOCAL: se muestra sin consultar Microsoft. El estado real del servidor no se verifica aqui.",
        info, RGB(163,180,205), 11, false, DT_LEFT | DT_TOP | DT_WORDBREAK);

    Fill(dc, g_join, hasHost ? RGB(45,154,91) : RGB(70,76,88));
    DrawLabel(dc, hasHost ? L"ENTRAR" : L"SIN IP PUBLICA", g_join,
        RGB(255,255,255), 16, true, DT_CENTER | DT_VCENTER | DT_SINGLELINE);
}

void PaintRealmInput(HDC dc, const RECT& rect, const std::wstring& value,
                     const wchar_t* placeholder, bool focused) {
    Fill(dc, rect, RGB(34,41,61));
    HBRUSH border = CreateSolidBrush(focused ? RGB(103,173,255) : RGB(82,94,126));
    FrameRect(dc, &rect, border);
    DeleteObject(border);
    std::wstring shown = value.empty() ? placeholder : value;
    if (focused && !value.empty()) shown += L"|";
    RECT text = MakeRect(rect.left + 12, rect.top + 2, rect.right - rect.left - 24, rect.bottom - rect.top - 4);
    DrawLabel(dc, shown, text, value.empty() ? RGB(129,145,174) : RGB(243,246,255), 14, false);
}

void PaintRealmButton(HDC dc, const RECT& rect, const wchar_t* label, COLORREF color) {
    Fill(dc, rect, color);
    DrawLabel(dc, label, rect, RGB(255,255,255), 13, true, DT_CENTER | DT_VCENTER | DT_SINGLELINE);
}

void PaintRealmsPage(HDC dc) {
    Fill(dc, g_serversTab, RGB(51,59,73));
    Fill(dc, g_realmsTab, RGB(54,118,206));
    Fill(dc, g_official, RGB(51,59,73));
    DrawLabel(dc, L"SERVIDORES", g_serversTab, RGB(222,228,238), 15, true, DT_CENTER | DT_VCENTER | DT_SINGLELINE);
    DrawLabel(dc, L"REALMS", g_realmsTab, RGB(255,255,255), 15, true, DT_CENTER | DT_VCENTER | DT_SINGLELINE);
    DrawLabel(dc, L"ABRIR PESTANA OFICIAL", g_official, RGB(222,228,238), 13, true, DT_CENTER | DT_VCENTER | DT_SINGLELINE);

    const int left = g_panel.left + 28;
    const int contentWidth = g_panel.right - g_panel.left - 56;
    RECT hero = MakeRect(left, g_panel.top + 122, contentWidth, 190);
    DrawRealmIsland(dc, hero);

    RECT eyebrow = MakeRect(hero.left + 24, hero.top + 22, 380, 20);
    RECT heroTitle = MakeRect(hero.left + 24, hero.top + 48, 510, 43);
    RECT heroDesc = MakeRect(hero.left + 26, hero.top + 94, 470, 52);
    DrawLabel(dc, L"TU ESPACIO MULTIJUGADOR", eyebrow, RGB(155,190,255), 11, true);
    DrawLabel(dc, L"REALMS", heroTitle, RGB(255,255,255), 31, true);
    DrawLabel(dc, L"Un mundo privado. Tus amigos. Tu proxima aventura.",
              heroDesc, RGB(204,214,238), 15, false, DT_LEFT | DT_TOP | DT_WORDBREAK);

    const int gap = 18;
    const int cardWidth = (contentWidth - gap) / 2;
    const int cardTop = hero.bottom + 18;
    const int cardHeight = g_panel.bottom - cardTop - 78;
    RECT inviteCard = MakeRect(left, cardTop, cardWidth, cardHeight);
    RECT idCard = MakeRect(left + cardWidth + gap, cardTop, cardWidth, cardHeight);
    Fill(dc, inviteCard, RGB(35,42,60));
    Fill(dc, idCard, RGB(35,42,60));

    RECT inviteTag = MakeRect(inviteCard.left + 18, inviteCard.top + 15, cardWidth - 36, 20);
    RECT inviteTitle = MakeRect(inviteCard.left + 18, inviteCard.top + 40, cardWidth - 36, 30);
    RECT inviteHelp = MakeRect(inviteCard.left + 18, inviteCard.top + 73, cardWidth - 36, 36);
    DrawLabel(dc, L"01  /  INVITACION", inviteTag, RGB(142,178,244), 11, true);
    DrawLabel(dc, L"Unete con un codigo", inviteTitle, RGB(250,251,255), 19, true);
    DrawLabel(dc, L"Pega el codigo o el enlace realms.gg que te han enviado.",
              inviteHelp, RGB(174,188,213), 12, false, DT_LEFT | DT_TOP | DT_WORDBREAK);

    g_realmInviteInput = MakeRect(inviteCard.left + 18, inviteCard.top + 119, cardWidth - 36, 42);
    g_realmInviteButton = MakeRect(inviteCard.left + 18, inviteCard.top + 173, cardWidth - 36, 42);
    PaintRealmInput(dc, g_realmInviteInput, g_realmInviteCode,
                    L"Codigo o enlace de invitacion", g_realmFocus == RealmFocus::InviteCode);
    PaintRealmButton(dc, g_realmInviteButton, L"ACEPTAR INVITACION", RGB(67,117,202));

    RECT idTag = MakeRect(idCard.left + 18, idCard.top + 15, cardWidth - 36, 20);
    RECT idTitle = MakeRect(idCard.left + 18, idCard.top + 40, cardWidth - 36, 30);
    RECT idHelp = MakeRect(idCard.left + 18, idCard.top + 73, cardWidth - 36, 36);
    DrawLabel(dc, L"02  /  CONEXION DIRECTA", idTag, RGB(142,178,244), 11, true);
    DrawLabel(dc, L"Entra con el ID", idTitle, RGB(250,251,255), 19, true);
    DrawLabel(dc, L"Si tienes el identificador del Realm, puedes solicitar la conexion.",
              idHelp, RGB(174,188,213), 12, false, DT_LEFT | DT_TOP | DT_WORDBREAK);

    g_realmIdInput = MakeRect(idCard.left + 18, idCard.top + 119, cardWidth - 36, 42);
    g_realmIdButton = MakeRect(idCard.left + 18, idCard.top + 173, cardWidth - 36, 42);
    PaintRealmInput(dc, g_realmIdInput, g_realmId,
                    L"ID del Realm", g_realmFocus == RealmFocus::RealmId);
    PaintRealmButton(dc, g_realmIdButton, L"CONECTAR AL REALM", RGB(56,143,112));

    RECT status = MakeRect(left + 6, cardTop + cardHeight + 12, contentWidth - 12, 30);
    DrawLabel(dc, g_realmStatus, status, RGB(183,198,222), 11, false);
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
    HGDIOBJ old = SelectObject(buffer, bitmap);

    HBRUSH key = CreateSolidBrush(kKey);
    FillRect(buffer, &client, key);
    DeleteObject(key);
    Layout(w, h);
    Fill(buffer, g_panel, RGB(24,30,42));

    RECT heading = MakeRect(g_panel.left + 26, g_panel.top + 18, g_panel.right - g_panel.left - 52, 36);
    RECT sub = MakeRect(g_panel.left + 28, g_panel.top + 51, g_panel.right - g_panel.left - 56, 20);
    RECT footer = MakeRect(g_panel.left + 26, g_panel.bottom - 34, g_panel.right - g_panel.left - 52, 22);
    DrawLabel(buffer, L"VOID  /  BEDROCK SERVER BROWSER", heading, RGB(255,255,255), 25, true);
    DrawLabel(buffer, L"FATE INJECTOR  -  WINDOWS X64  -  BEDROCK 26.71  -  CATALOGO ESTATICO",
        sub, RGB(145,164,190), 10, true);
    if (g_realmsPage) PaintRealmsPage(buffer); else PaintServerPage(buffer);
    DrawLabel(buffer, L"F8: cerrar  |  ESC: cerrar  |  Lista local: no indica disponibilidad en vivo.",
        footer, RGB(128,146,170), 10);
    BitBlt(target, 0, 0, w, h, buffer, 0, 0, SRCCOPY);
    SelectObject(buffer, old);
    DeleteObject(bitmap);
    DeleteDC(buffer);
    EndPaint(hwnd, &ps);
}

void JoinSelected() {
    const auto& item = kServers[static_cast<size_t>(g_selected)];
    if (!item.host || !*item.host) {
        MessageBoxW(g_overlayWindow,
            L"Esta ficha aparece en el catalogo publico, pero no tiene una direccion de conexion directa publicada.",
            L"Void Server Browser", MB_OK | MB_ICONINFORMATION);
        return;
    }
    OpenUri(L"minecraft://connect?serverUrl=" + S(item.host) + L"&serverPort=19132");
}

void Click(POINT p) {
    if (Hit(g_serversTab, p)) { g_realmsPage = false; InvalidateRect(g_overlayWindow, nullptr, FALSE); return; }
    if (Hit(g_realmsTab, p)) { g_realmsPage = true; InvalidateRect(g_overlayWindow, nullptr, FALSE); return; }
    if (Hit(g_official, p)) {
        OpenUri(g_realmsPage ? L"minecraft://openRealmsTab" : L"minecraft://openServersTab");
        return;
    }
    if (g_realmsPage) {
        if (Hit(g_realmInviteInput, p)) {
            g_realmFocus = RealmFocus::InviteCode;
            g_realmStatus = L"Escribe o pega el codigo de invitacion.";
            InvalidateRect(g_overlayWindow, nullptr, FALSE);
            return;
        }
        if (Hit(g_realmInviteButton, p)) { AcceptRealmInvite(); return; }
        if (Hit(g_realmIdInput, p)) {
            g_realmFocus = RealmFocus::RealmId;
            g_realmStatus = L"Escribe o pega el ID del Realm.";
            InvalidateRect(g_overlayWindow, nullptr, FALSE);
            return;
        }
        if (Hit(g_realmIdButton, p)) { ConnectRealmById(); return; }
        g_realmFocus = RealmFocus::None;
        InvalidateRect(g_overlayWindow, nullptr, FALSE);
        return;
    }
    if (Hit(g_join, p)) { JoinSelected(); return; }

    for (int row = 0; row < kVisibleRows; ++row) {
        const int index = g_scroll + row;
        if (index >= static_cast<int>(kServers.size())) break;
        RECT card = MakeRect(g_list.left, g_list.top + row * (kRowHeight + 7),
            g_list.right - g_list.left, kRowHeight);
        if (Hit(card, p)) {
            g_selected = index;
            InvalidateRect(g_overlayWindow, nullptr, FALSE);
            return;
        }
    }
}

BOOL CALLBACK FindGameWindowCallback(HWND hwnd, LPARAM) {
    DWORD pid = 0;
    GetWindowThreadProcessId(hwnd, &pid);
    if (pid != GetCurrentProcessId() || !IsWindowVisible(hwnd) || GetWindow(hwnd, GW_OWNER)) return TRUE;
    RECT r{};
    if (!GetWindowRect(hwnd, &r)) return TRUE;
    const long long area = static_cast<long long>(r.right - r.left) * (r.bottom - r.top);
    if (area > g_bestArea) { g_bestArea = area; g_gameWindow = hwnd; }
    return TRUE;
}

void FindGameWindow() {
    g_gameWindow = nullptr;
    g_bestArea = 0;
    EnumWindows(FindGameWindowCallback, 0);
}

void PositionOverlay() {
    if (!g_gameWindow || !IsWindow(g_gameWindow)) FindGameWindow();
    if (!g_gameWindow) return;
    RECT r{};
    if (!GetClientRect(g_gameWindow, &r)) return;
    POINT origin{0,0};
    ClientToScreen(g_gameWindow, &origin);
    SetWindowPos(g_overlayWindow, HWND_TOPMOST, origin.x, origin.y,
        r.right - r.left, r.bottom - r.top, SWP_SHOWWINDOW);
    InvalidateRect(g_overlayWindow, nullptr, FALSE);
}

LRESULT CALLBACK OverlayProc(HWND hwnd, UINT msg, WPARAM wp, LPARAM lp) {
    switch (msg) {
    case WM_ERASEBKGND: return 1;
    case WM_PAINT: Paint(hwnd); return 0;
    case WM_NCHITTEST: {
        POINT p{GET_X_LPARAM(lp), GET_Y_LPARAM(lp)};
        ScreenToClient(hwnd, &p);
        RECT c{}; GetClientRect(hwnd, &c); Layout(c.right, c.bottom);
        return Hit(g_panel, p) ? HTCLIENT : HTTRANSPARENT;
    }
    case WM_LBUTTONUP: {
        POINT p{GET_X_LPARAM(lp), GET_Y_LPARAM(lp)};
        Click(p); return 0;
    }
    case WM_MOUSEWHEEL:
        if (!g_realmsPage) {
            const int maxOffset = (std::max)(0, static_cast<int>(kServers.size()) - kVisibleRows);
            const int step = GET_WHEEL_DELTA_WPARAM(wp) < 0 ? 2 : -2;
            g_scroll = (std::clamp)(g_scroll + step, 0, maxOffset);
            InvalidateRect(hwnd, nullptr, FALSE);
        }
        return 0;
    case WM_KEYDOWN:
        if (wp == VK_ESCAPE) { ShowWindow(hwnd, SW_HIDE); return 0; }
        if (g_realmsPage && g_realmFocus != RealmFocus::None) {
            if (wp == VK_BACK) {
                std::wstring& target = g_realmFocus == RealmFocus::InviteCode ? g_realmInviteCode : g_realmId;
                if (!target.empty()) target.pop_back();
                InvalidateRect(hwnd, nullptr, FALSE);
                return 0;
            }
            if (wp == 'V' && (GetKeyState(VK_CONTROL) & 0x8000)) {
                PasteRealmText();
                return 0;
            }
        }
        break;
    case WM_CHAR:
        if (g_realmsPage && g_realmFocus != RealmFocus::None) {
            if (wp >= 32 && wp < 127) {
                std::wstring& target = g_realmFocus == RealmFocus::InviteCode ? g_realmInviteCode : g_realmId;
                if (target.size() < 128) target.push_back(static_cast<wchar_t>(wp));
                InvalidateRect(hwnd, nullptr, FALSE);
                return 0;
            }
        }
        break;
    case WM_CLOSE: ShowWindow(hwnd, SW_HIDE); return 0;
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
            wc.hbrBackground = CreateSolidBrush(kKey);
            wc.lpszClassName = kOverlayClass;
            RegisterClassExW(&wc);
            g_overlayWindow = CreateWindowExW(WS_EX_LAYERED | WS_EX_TOPMOST | WS_EX_TOOLWINDOW,
                kOverlayClass, L"Void Server Browser", WS_POPUP,
                0, 0, 800, 600, nullptr, nullptr, g_module, nullptr);
            if (g_overlayWindow) SetLayeredWindowAttributes(g_overlayWindow, kKey, 0, LWA_COLORKEY);
        }
        if (g_overlayWindow) {
            if (IsWindowVisible(g_overlayWindow)) ShowWindow(g_overlayWindow, SW_HIDE);
            else { PositionOverlay(); ShowWindow(g_overlayWindow, SW_SHOW); SetForegroundWindow(g_overlayWindow); SetFocus(g_overlayWindow); }
        }
        return 0;
    }
    if (msg == WM_CLOSE) { UnregisterHotKey(hwnd, 1); DestroyWindow(hwnd); return 0; }
    if (msg == WM_DESTROY) { PostQuitMessage(0); return 0; }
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
    if (!g_hotkeyWindow || !RegisterHotKey(g_hotkeyWindow, 1, MOD_NOREPEAT, VK_F8)) return 1;
    MSG m{};
    while (GetMessageW(&m, nullptr, 0, 0) > 0) { TranslateMessage(&m); DispatchMessageW(&m); }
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
        if (g_hotkeyWindow && IsWindow(g_hotkeyWindow)) PostMessageW(g_hotkeyWindow, WM_CLOSE, 0, 0);
    }
    return TRUE;
}
