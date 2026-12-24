#pragma once

// The phone build shows the port's menus in Brazilian Portuguese. Looked up where the menu font draws a string (and
// where a text is wrapped before drawing); a string that is not listed stays as it is. The game's own art and voices
// (title, CONTINUE, subtitles) are not text and stay as released.

#include <string>
#include <unordered_map>

#include "game/platform_features.h"

namespace game {

inline std::string PhoneText(const std::string& s) {
    if (!kPhone) return s;
    static const std::unordered_map<std::string, std::string> pt = {
        // main menu
        {"PLAY", "JOGAR"}, {"PRACTICE", "TREINO"}, {"LEADERBOARD", "RECORDES"}, {"EXTRAS", "EXTRAS"},
        {"OPTIONS", "OPÇÕES"}, {"EXIT", "SAIR"}, {"BACK", "VOLTAR"}, {"Back", "Voltar"}, {"ARCADE", "ARCADE"},
        {"CHALLENGES", "DESAFIOS"}, {"BOSS MODE", "MODO CHEFE"}, {"HORDE MODE", "MODO HORDA"}, {"HORDE", "HORDA"},
        {"RANDOMIZER", "ALEATÓRIO"}, {"SCENE SELECT", "ESCOLHER CENA"}, {"SELECT MODE", "ESCOLHA O MODO"},
        {"REPLAY A CHAPTER", "REJOGUE UM CAPÍTULO"},
        {"THE ORIGINAL ARCADE CAMPAIGN", "A CAMPANHA ORIGINAL DO ARCADE"},
        {"CAMPAIGN WITH ITEMS AND LOADOUTS", "CAMPANHA COM ITENS E EQUIPAMENTOS"},
        {"TEN AIM AND SURVIVAL CHALLENGES", "DEZ DESAFIOS DE MIRA E SOBREVIVÊNCIA"},
        {"TIME ATTACK AGAINST EACH BOSS", "CONTRA O RELÓGIO EM CADA CHEFE"},
        {"SURVIVE WAVES AND UPGRADE BETWEEN ROUNDS", "SOBREVIVA ÀS ONDAS E MELHORE ENTRE AS RODADAS"},
        {"A RANDOMIZED ORIGINAL MODE RUN", "MODO ORIGINAL EMBARALHADO"},
        {"RETURN TO THE MAIN MENU", "VOLTAR AO MENU PRINCIPAL"},
        {"TAP TO CONFIRM   RELOAD TO GO BACK", "TOQUE PARA ESCOLHER   SEGURE PARA VER"},
        // records
        {"SOURCE: LOCAL", "ORIGEM: LOCAL"}, {"SOURCE: ONLINE", "ORIGEM: ONLINE"},
        {"LOCAL LEADERBOARD", "RECORDES LOCAIS"}, {"ONLINE LEADERBOARD", "RECORDES ONLINE"}, {"NAME", "NOME"},
        {"SCORE", "PONTOS"}, {"STAGE", "FASE"}, {"LEVEL", "NÍVEL"}, {"ROUND", "RODADA"}, {"NO", "Nº"},
        {"TIME M S CS", "TEMPO"}, {"LOADING...", "CARREGANDO..."}, {"NO ONLINE RECORDS YET", "SEM RECORDES ONLINE"},
        {"NO HORDE RUNS SAVED", "NENHUMA HORDA SALVA"}, {"PLAY HORDE TO SET A RECORD", "JOGUE HORDA PARA MARCAR UM RECORDE"},
        {"ELIGIBLE RUNS SUBMIT AUTOMATICALLY", "PARTIDAS VÁLIDAS SÃO ENVIADAS SOZINHAS"},
        {"JUDGMENT", "JUDGMENT"}, {"BOSS RUSH", "TODOS OS CHEFES"},
        // extras
        {"MUSIC PLAYER", "MÚSICAS"}, {"SOUND EFFECTS", "EFEITOS SONOROS"}, {"MODEL VIEWER", "VER MODELOS"},
        {"THE COMPLETE SOUNDTRACK", "TRILHA SONORA COMPLETA"}, {"PLAY THE COMPLETE SOUNDTRACK", "OUÇA A TRILHA COMPLETA"},
        {"BROWSE EFFECTS AND VOICE RECORDINGS", "OUÇA EFEITOS E VOZES"},
        {"VIEW CHARACTERS AND THEIR ANIMATIONS", "VEJA PERSONAGENS E ANIMAÇÕES"},
        {"EFFECTS + VOICE RECORDINGS", "EFEITOS E VOZES"}, {"PAUSE", "PAUSAR"}, {"RESET", "REINICIAR"},
        {"< PREV", "< ANTES"}, {"NEXT >", "DEPOIS >"},
        // controllers
        {"CONTROLLERS", "CONTROLES"}, {"Player", "Jogador"}, {"Player 1", "Jogador 1"}, {"Player 2", "Jogador 2"},
        {"Aim sensitivity", "Sensibilidade"}, {"Stick deadzone", "Zona morta"}, {"Fire", "Atirar"},
        {"Reload", "Recarregar"}, {"Pause", "Pausar"}, {"Restore defaults", "Restaurar padrão"},
        {"Menu/Options", "Menu/Opções"},
        {"P1: Not connected    P2: Not connected", "J1: desconectado    J2: desconectado"},
        {"P1: Connected    P2: Not connected", "J1: conectado    J2: desconectado"},
        {"P1: Not connected    P2: Connected", "J1: desconectado    J2: conectado"},
        {"P1: Connected    P2: Connected", "J1: conectado    J2: conectado"},
        {"Player 1 defaults restored", "Padrão do jogador 1 restaurado"},
        {"Player 2 defaults restored", "Padrão do jogador 2 restaurado"},
        {"Shared button swapped; alternate buttons kept.", "Botão trocado entre as funções."},
        // model viewer and sound lists
        {"CHOOSE A CATEGORY AND A MODEL", "ESCOLHA UMA CATEGORIA E UM MODELO"}, {"AGENTS", "AGENTES"},
        {"CIVILIANS", "CIVIS"}, {"ENEMIES", "INIMIGOS"}, {"BOSSES", "CHEFES"}, {"MUTE", "MUDO"},
        {"UNMUTE", "COM SOM"}, {"ANIMATION", "ANIMAÇÃO"}, {"CHOOSE CLIP", "ESCOLHER"}, {"UNAVAILABLE", "INDISPONÍVEL"},
        {"NO RECORDINGS FOUND", "NENHUM ÁUDIO ENCONTRADO"}, {"Attract Mode", "Demonstração"},
        {"Clear Jingle", "Fase concluída"}, {"Game Over", "Fim de jogo"}, {"Item Selection", "Escolha de itens"},
        {"House of the Dead 1 Intro", "Abertura do House of the Dead 1"}, {"Rankings", "Recordes"},
        // pause
        {"PAUSED", "PAUSADO"}, {"PAUSED BY PLAYER 1", "PAUSADO PELO JOGADOR 1"}, {"Resume", "Continuar"},
        {"Options", "Opções"}, {"Return to Main Menu", "Voltar ao menu principal"},
        {"RETURN TO MAIN MENU?", "VOLTAR AO MENU PRINCIPAL?"},
        {"End this run and return to the main menu?", "Encerrar a partida e voltar ao menu?"},
        {"RETURN", "VOLTAR"}, {"CANCEL", "CANCELAR"}, {"RELOAD / BACK: CANCEL", "VOLTAR DO CELULAR: CANCELAR"},
        {"SELECT / SHOOT: OPEN   RELOAD / BACK: RESUME", "TOQUE PARA ESCOLHER"},
        // options
        {"Display", "Tela"}, {"Graphics", "Gráficos"}, {"Gameplay", "Jogo"}, {"Sound", "Som"},
        {"Controls", "Controles"}, {"Brightness", "Brilho"}, {"Gamma", "Gama"}, {"Menu Opacity", "Opacidade do menu"},
        {"Performance Stats", "Mostrar FPS"}, {"Screen Buttons", "Botões na tela"}, {"Reset All Graphics", "Restaurar gráficos"},
        {"Resolution Mode", "Modo de resolução"}, {"Render Scale", "Escala de render"}, {"Edge AA (MSAA)", "Serrilhado (MSAA)"},
        {"Anisotropic Filter", "Filtro anisotrópico"}, {"Texture Filter", "Filtro de textura"}, {"Contrast", "Contraste"},
        {"Saturation", "Saturação"}, {"Username", "Nome do jogador"}, {"Difficulty", "Dificuldade"},
        {"Starting Lives", "Vidas iniciais"}, {"Starting Life", "Vidas iniciais"}, {"Continue Credits", "Continues"},
        {"Continues", "Continues"}, {"Player 1 Sight", "Mira"}, {"Crosshair Style", "Estilo da mira"},
        {"Gameplay Crosshairs", "Mostrar mira"}, {"Blood Color", "Cor do sangue"}, {"Auto Reload", "Recarga automática"}, {"Big Heads", "Cabeção"},
        {"Reset Gameplay", "Restaurar jogo"}, {"Reset Game Settings", "Restaurar jogo"}, {"Master Volume", "Volume geral"},
        {"Music Volume", "Música"}, {"Gun Shots Volume", "Tiros"}, {"Effects + Dialogue", "Efeitos e vozes"},
        {"Attraction Volume", "Som do menu"}, {"Controllers", "Controles físicos"}, {"Scanlines", "Linhas de varredura"},
        {"Phosphor Mask", "Máscara de fósforo"}, {"Curvature", "Curvatura"}, {"Sound Preview", "Testar efeito"},
        {"Music Preview", "Testar música"}, {"Graphics Options", "Opções gráficas"}, {"SAVE + BACK", "SALVAR E VOLTAR"},
        {"GAME OPTIONS", "OPÇÕES DE JOGO"}, {"GAME RULES / AUDIO VOLUME / DEVICE SETUP", "REGRAS / VOLUME / CONTROLES"},
        {"ARROWS SELECT / ADJUST   ENTER / SHOOT CONFIRM   ESC / RELOAD SAVE + BACK", "TOQUE PARA ESCOLHER"},
        // values
        {"On", "Sim"}, {"Off", "Não"}, {"Low", "Baixo"}, {"Medium", "Médio"}, {"High", "Alto"},
        {"Very Easy", "Muito fácil"}, {"Easy", "Fácil"}, {"Normal", "Normal"}, {"Hard", "Difícil"},
        {"Very Hard", "Muito difícil"}, {"Unlimited", "Infinito"}, {"Free Play", "Infinito"}, {"Set username", "Definir"},
        {"Open", "Abrir"}, {"Edit", "Editar"}, {"Reset", "Restaurar"}, {"Red", "Vermelho"}, {"Green", "Verde"},
        {"Blue", "Azul"}, {"Purple", "Roxo"}, {"Native", "Original"}, {"Nearest", "Nítido"}, {"Linear", "Suave"},
        {"Fixed Scale", "Escala fixa"}, {"Match Window", "Da tela"}, {"Unsupported", "Indisponível"},
        {"Automatic", "Automático"}, {"Aperture grille", "Grade"}, {"Slot mask", "Fendas"}, {"Shadow mask", "Pontos"},
        // reset confirmations
        {"RESET GAMEPLAY?", "RESTAURAR JOGO?"}, {"RESET ALL GRAPHICS?", "RESTAURAR GRÁFICOS?"},
        {"Restore new-game rules and sight defaults?", "Voltar as regras e a mira ao padrão?"},
        {"Restore all display and graphics defaults?", "Voltar tela e gráficos ao padrão?"},
        {"Difficulty, lives, credits, sight styles,", "Dificuldade, vidas, continues, mira,"},
        {"blood color and gameplay sight visibility.", "cor do sangue e mira na tela."},
        {"Renderer, upscaling, frame generation,", "Resolução, filtros, cores"},
        {"ray shadows and menu opacity.", "e opacidade do menu."},
        {"Keeps records, unlocks, audio and calibration.", "Recordes, extras e som são mantidos."},
        {"Keeps gameplay, sound and menu theme.", "Jogo e som são mantidos."},
        {"A restart may be needed for renderer changes.", ""},
        {"RELOAD / BACK / START: CANCEL", "VOLTAR DO CELULAR: CANCELAR"},
        // name entry
        {"CHOOSE YOUR USERNAME", "ESCOLHA SEU NOME"}, {"CHANGE USERNAME", "MUDAR NOME"},
        {"ENTER YOUR USERNAME", "DIGITE SEU NOME"}, {"ENTER A USERNAME BEFORE CONTINUING", "DIGITE UM NOME PARA CONTINUAR"},
        {"SCORES ARE AUTOMATICALLY SHARED ON THE PUBLIC LEADERBOARD", "OS PONTOS VÃO PARA O RANKING PÚBLICO"},
        {"CHANGE IT ANYTIME IN SETTINGS > GAMEPLAY > USERNAME", "MUDE QUANDO QUISER EM OPÇÕES > JOGO"},
        {"YOUR PREVIOUS AND QUEUED SCORES KEEP THEIR ORIGINAL NAME", "PONTOS ANTIGOS MANTÊM O NOME ANTERIOR"},
        {"TYPE OR SELECT KEYS   ENTER: SELECT / SAVE", "TOQUE NAS TECLAS E EM SALVAR"},
        {"TYPE OR SELECT KEYS   ENTER: SELECT / SAVE   ESC: CANCEL", "TOQUE NAS TECLAS E EM SALVAR"},
        {"SP", "ESP"}, {"DELETE", "APAGAR"}, {"CLEAR", "LIMPAR"}, {"SAVE", "SALVAR"}, {"PUBLISH", "PUBLICAR"},
        {"RETRY", "TENTAR"}, {"SKIP", "PULAR"}, {"DONE", "PRONTO"}, {"RUN COMPLETE", "PARTIDA CONCLUÍDA"},
        {"RUN PUBLISHED", "PARTIDA PUBLICADA"}, {"PUBLISHING YOUR RUN...", "PUBLICANDO..."},
        {"COULD NOT PUBLISH. PLEASE RETRY.", "NÃO FOI POSSÍVEL PUBLICAR."}, {"ENTER YOUR ONLINE NAME", "DIGITE SEU NOME ONLINE"},
    };
    if (const auto it = pt.find(s); it != pt.end()) return it->second;
    if (s.rfind("Style ", 0) == 0) return "Estilo " + s.substr(6);
    // Track names: "Chapter 5 Boss 1 (Standard)", "Long Ending (Alternate)", ...
    if (s.find("(Standard)") != std::string::npos || s.find("(Alternate)") != std::string::npos) {
        std::string out = s;
        for (const auto& [from, to] : {std::pair<const char*, const char*>{"Chapter Clear", "Capítulo concluído"},
                                       {"Chapter", "Capítulo"}, {"Boss Battle", "Batalha de chefe"}, {"Boss Mode", "Modo chefe"},
                                       {"Boss", "Chefe"}, {"Long Ending", "Final longo"}, {"Short Ending", "Final curto"},
                                       {"Name Entry", "Registro de nome"}, {"(Standard)", "(Padrão)"},
                                       {"(Alternate)", "(Alternativa)"}})
            if (const auto at = out.find(from); at != std::string::npos) out.replace(at, std::string(from).size(), to);
        return out;
    }
    return s;
}

}  // namespace game
