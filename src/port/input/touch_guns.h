#pragma once

// GunSource for touch screens (phones / tablets), platform-free; the SDL platform layer feeds it SDL finger events
// (positions normalized over the window). One player (P1). Gestures:
//   tap on the game image      -> trigger at the touch point (held while the finger stays down; the aim follows it);
//                                 the first tap joins P1 (play.exe turns a trigger of a waiting player into start)
//   tap outside the game image -> reload (= the arcade's off-screen shot): the pillarbox bars of a wide phone screen
//                                 around the 4:3 image (config.aspect = Pillarbox43)
//   second finger while one is down, or a long press (finger held still for config.longPressSeconds) -> reload
//   three fingers              -> start (pause / join)
// Desktop testing: SDL_HINT_MOUSE_TOUCH_EVENTS=1 turns left-button drags into finger events (play.exe --input touch):
// click = shot, click-and-hold = reload. Unit test: tests/touch_guns_test.cpp.

#include <cstdint>
#include <vector>

#include "aim_map.h"
#include "player_state.h"

namespace input {

struct TouchConfig {
    double longPressSeconds = 0.5;
    float moveTolerance = 0.03f;      // a finger that moved farther (normalized window units) is not a long press
    Aspect aspect = Aspect::Stretch;  // how the game image sits in the window
    float displayW = 4, displayH = 3; // window size (its aspect ratio is used with Pillarbox43)
    float reloadSide = 0;             // side of the on-screen reload button, in window heights (0 = none)
    float reloadX = 0, reloadY = 0;   // its centre, as fractions of the window
    // Menu gestures: a tap fires when the finger lifts, a vertical drag scrolls, a horizontal swipe changes a value.
    // A finger held longer than holdSeconds only points (to read a description) and chooses nothing.
    double holdSeconds = 0.35;
    bool menu = false;
};

class TouchGuns final : public GunSource {
public:
    TouchConfig config;

    void OnFingerDown(uint64_t finger, float nx, float ny, double t);
    void OnFingerMove(uint64_t finger, float nx, float ny, double t);
    void OnFingerUp(uint64_t finger, double t);
    void Update(double t);       // long-press detection; call once per event pump
    void OnStartKey(bool down);  // keyboard start (desktop testing)
    // Menu gestures since the last call: how far the finger moved up, in window heights; the last swipe (-1, 0, +1).
    float TakeDrag() { const float d = drag_; drag_ = 0; return d; }
    bool TakeLongPress() { const bool l = longPress_; longPress_ = false; return l; }
    int TakeSwipe() { const int s = swipe_; swipe_ = 0; return s; }

    const char* Name() const override { return "touch"; }
    PlayerState Player(int index) const override { return index == 0 ? p1_ : PlayerState{}; }
    void BeginFrame() override { p1_.pressed = p1_.released = 0; }

private:
    struct Finger {
        uint64_t id;
        float x0, y0;
        double t0;
        bool moved = false, longFired = false;
        bool menu = false;     // touched while a menu was open
        int axis = 0;          // menu: 1 dragging vertically, 2 horizontally
        float x = 0, y = 0;    // menu: last position
    };
    void Press(uint8_t bit);
    void Aim(float nx, float ny);
    std::vector<Finger> fingers_;
    bool havePrimary_ = false;
    uint64_t primary_ = 0;
    PlayerState p1_;
    float drag_ = 0;
    int swipe_ = 0;
    bool longPress_ = false;
};

}  // namespace input
