package it.cartaalta;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class CartaAltaClient implements ClientModInitializer {
    private static final String[] NOMI = {"1 > 2", "1 = 2", "1 < 2"};
    private static final String SIMBOLI = ">=<";
    private static final int LARGHEZZA = 108;

    private final List<Integer> storico = new ArrayList<>();
    private final Path file = FabricLoader.getInstance().getConfigDir().resolve("cartaalta.txt");
    private boolean visibile = true;

    @Override
    public void onInitializeClient() {
        carica();
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (!(screen instanceof AbstractContainerScreen<?>)) return;
            int x = width - LARGHEZZA - 4;
            Screens.getWidgets(screen).add(bottone("Pannello", x, 4, LARGHEZZA, () -> visibile = !visibile));
            for (int e = 0; e < 3; e++) {
                int esito = e;
                Screens.getWidgets(screen).add(bottone(String.valueOf(SIMBOLI.charAt(e)), x + e * 36, 126, 36, () -> {
                    if (!visibile) return;
                    storico.add(esito);
                    salva();
                }));
            }
            Screens.getWidgets(screen).add(bottone("Annulla ultima", x, 148, LARGHEZZA, () -> {
                if (!visibile || storico.isEmpty()) return;
                storico.remove(storico.size() - 1);
                salva();
            }));
            ScreenEvents.afterExtract(screen).register((s, g, mouseX, mouseY, delta) -> {
                if (visibile) disegna(g, x);
            });
        });
    }

    private static Button bottone(String testo, int x, int y, int w, Runnable azione) {
        return Button.builder(Component.literal(testo), b -> azione.run()).bounds(x, y, w, 20).build();
    }

    private void disegna(GuiGraphicsExtractor g, int x) {
        var font = net.minecraft.client.Minecraft.getInstance().font;
        double[] p = Predittore.probabilita(storico);
        int[] v = Predittore.verifica(storico);

        g.fill(x - 2, 26, x + LARGHEZZA + 2, 124, 0xE0101010);
        String scelta = storico.size() < 20 ? "raccolgo dati" : Math.abs(p[0] - p[2]) < 0.005 && Predittore.migliore(p) != 1
                ? "> e < alla pari" : NOMI[Predittore.migliore(p)];
        g.text(font, "Mani: " + storico.size(), x + 2, 30, 0xFFFFFFFF, true);
        g.text(font, "Stima: " + scelta, x + 2, 42, 0xFFFFFF55, true);
        for (int e = 0; e < 3; e++) {
            g.text(font, NOMI[e] + ":  " + Math.round(p[e] * 100) + "%", x + 2, 56 + e * 10, 0xFFFFFFFF, true);
        }
        String prova = v[1] == 0 ? "Verifica: -" : "Azzeccate: " + Math.round(100.0 * v[0] / v[1]) + "%";
        g.text(font, prova, x + 2, 90, 0xFFAAAAAA, true);
        g.text(font, "A caso: 46%", x + 2, 100, 0xFFAAAAAA, true);
        boolean schema = Predittore.schemaTrovato(v[0], v[1]);
        g.text(font, schema ? "Possibile schema" : "Nessuno schema", x + 2, 112, schema ? 0xFF55FF55 : 0xFFFF5555, true);
    }

    private void carica() {
        try {
            if (!Files.exists(file)) return;
            for (char c : Files.readString(file).toCharArray()) {
                if (SIMBOLI.indexOf(c) >= 0) storico.add(SIMBOLI.indexOf(c));
            }
        } catch (IOException e) {
            System.err.println("Carta Alta: storico non letto: " + e);
        }
    }

    private void salva() {
        StringBuilder testo = new StringBuilder();
        for (int e : storico) testo.append(SIMBOLI.charAt(e));
        try {
            Files.writeString(file, testo);
        } catch (IOException e) {
            System.err.println("Carta Alta: storico non salvato: " + e);
        }
    }
}
