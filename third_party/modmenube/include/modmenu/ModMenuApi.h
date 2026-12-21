/*
 * ModMenuBE public C API (v1/v2).
 * Upstream: https://github.com/AFAlimru/ModMenuBE
 * Copyright (c) 2026 AFAlimru
 * Licensed under the MIT License; see third_party/modmenube/LICENSE.
 */
#ifndef MODMENU_API_H
#define MODMENU_API_H
#include <stdint.h>
#ifdef __cplusplus
extern "C" {
#endif
#define MODMENU_API_VERSION 2u
typedef int (*ModMenuGetBoolFn)(void* user);
typedef void (*ModMenuSetBoolFn)(void* user, int value);
typedef int64_t (*ModMenuGetIntFn)(void* user);
typedef void (*ModMenuSetIntFn)(void* user, int64_t value);
typedef double (*ModMenuGetFloatFn)(void* user);
typedef void (*ModMenuSetFloatFn)(void* user, double value);
typedef void (*ModMenuGetStringFn)(void* user, char* out, uint32_t capacity);
typedef void (*ModMenuSetStringFn)(void* user, char const* value);
typedef void (*ModMenuActionFn)(void* user);
typedef struct ModMenuApi {
    uint32_t version;
    uint32_t structSize;
    int (*beginScreen)(char const* mod, char const* title);
    int (*addCategory)(char const* mod, char const* id, char const* title);
    int (*addHeader)(char const* mod, char const* text);
    int (*addBool)(char const* mod, char const* id, char const* label, char const* tooltip,
                   ModMenuGetBoolFn get, ModMenuSetBoolFn set, void* user);
    int (*addInt)(char const* mod, char const* id, char const* label, char const* tooltip,
                  int64_t min, int64_t max, ModMenuGetIntFn get, ModMenuSetIntFn set, void* user);
    int (*addFloat)(char const* mod, char const* id, char const* label, char const* tooltip,
                    double min, double max, double step, char const* format,
                    ModMenuGetFloatFn get, ModMenuSetFloatFn set, void* user);
    int (*addString)(char const* mod, char const* id, char const* label, char const* tooltip,
                     uint32_t maxBytes, ModMenuGetStringFn get, ModMenuSetStringFn set, void* user);
    int (*addEnum)(char const* mod, char const* id, char const* label, char const* tooltip,
                   char const* choices, ModMenuGetIntFn get, ModMenuSetIntFn set, void* user);
    int (*addButton)(char const* mod, char const* id, char const* label, char const* tooltip,
                     ModMenuActionFn onClick, void* user);
    int (*setOnSave)(char const* mod, ModMenuActionFn onSave, void* user);
    int (*setExternalScreen)(char const* mod, ModMenuActionFn open, void* user);
    int (*setMetadata)(char const* mod, char const* jsonObject);
    int (*unregister)(char const* mod);
    int (*openMenu)(char const* mod, int openConfig);
    int (*closeMenu)(void);
    int (*isMenuOpen)(void);
    int (*addCommand)(char const* mod, char const* command, char const* label, char const* description);
} ModMenuApi;
typedef ModMenuApi const* (*ModMenu_GetApiFn)(uint32_t minVersion);
#if defined(_WIN32)
#define MODMENU_EXPORT __declspec(dllexport)
#else
#define MODMENU_EXPORT __attribute__((visibility("default")))
#endif
#if defined(MODMENU_BUILDING)
MODMENU_EXPORT ModMenuApi const* ModMenu_GetApi(uint32_t minVersion);
#endif
#ifdef __cplusplus
}
#endif
#endif
