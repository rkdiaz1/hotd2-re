package org.hotd2re.android;

import org.libsdl.app.SDLActivity;

public class GameActivity extends SDLActivity {
    @Override
    protected String[] getLibraries() {
        return new String[] { "SDL3", "main" };
    }

    @Override
    protected String[] getArguments() {
        return new String[] { "game", "--renderer", "sdlgpu", "--input", "touch", "--audio", "--no-update-check", "--trace" };
    }
}
