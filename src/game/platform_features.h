#pragma once
namespace game {
// Phones: no keyboard, mouse-era devices or window settings; online play and Typing are left out of the menus.
#ifdef __ANDROID__
inline constexpr bool kPhone = true;
#else
inline constexpr bool kPhone = false;
#endif
}
