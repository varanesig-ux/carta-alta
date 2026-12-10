package it.cartaalta;

import java.util.List;

/** Stima la prossima mano dallo storico. 0 = (1>2), 1 = (1=2), 2 = (1<2). */
public final class Predittore {
    // Probabilita' di partenza con 13 valori di carta estratti a caso.
    private static final double[] BASE = {6.0 / 13, 1.0 / 13, 6.0 / 13};
    private static final int MIN_CASI = 8;

    public static double[] probabilita(List<Integer> storico) {
        // Cerca cosa e' successo dopo le ultime 2 mani, poi dopo l'ultima, poi in generale.
        for (int ordine = 2; ordine >= 0; ordine--) {
            if (storico.size() < ordine) continue;
            int[] conta = new int[3];
            int totale = 0;
            for (int i = ordine; i < storico.size(); i++) {
                if (!storico.subList(i - ordine, i).equals(storico.subList(storico.size() - ordine, storico.size()))) continue;
                conta[storico.get(i)]++;
                totale++;
            }
            if (totale >= MIN_CASI || ordine == 0) {
                double[] p = new double[3];
                for (int e = 0; e < 3; e++) p[e] = (conta[e] + MIN_CASI * BASE[e]) / (totale + MIN_CASI);
                return p;
            }
        }
        return BASE.clone();
    }

    public static int migliore(double[] p) {
        int m = 0;
        for (int e = 1; e < 3; e++) if (p[e] > p[m]) m = e;
        return m;
    }

    /** Rigioca lo storico usando solo le mani precedenti: {azzeccate, provate}. */
    public static int[] verifica(List<Integer> storico) {
        int ok = 0, n = 0;
        for (int i = 20; i < storico.size(); i++) {
            if (migliore(probabilita(storico.subList(0, i))) == storico.get(i)) ok++;
            n++;
        }
        return new int[]{ok, n};
    }

    /** Vero solo se azzecca molto piu' di quanto farebbe il caso. */
    public static boolean schemaTrovato(int ok, int n) {
        if (n < 100) return false;
        double p = BASE[0];
        return (ok - n * p) / Math.sqrt(n * p * (1 - p)) > 3.0;
    }
}
