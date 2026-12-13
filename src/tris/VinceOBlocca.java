// Ultimate Tris — Programmazione Orientata agli Oggetti e Laboratori, Udine, a.a. 2026-27
package tris;

import griglia.Griglia;
import java.util.ArrayList;
import java.util.List;


/**
 * Il computer che vince se può, altrimenti blocca. Fra le mosse valide sceglie, in quest'ordine:
 * 1. una mossa che vince la partita;
 * 2. se non c'è, una mossa che vince un tris piccolo;
 * 3. se non c'è, una mossa che blocca: una casella dove l'avversario, se ci giocasse lui,
 *    vincerebbe quel tris piccolo;
 * 4. se non c'è, una mossa valida qualunque.
 * Se a un passo le mosse buone sono più di una, ne sceglie una qualunque.
 */
public class VinceOBlocca implements Giocatore {

    @Override
    public Mossa scegli(UltimateTris partita) {
        List<Mossa> valide = new ArrayList<>();
        for (int rg = 0; rg < 3; rg++) {
            for (int cg = 0; cg < 3; cg++) {
                for (int r = 0; r < 3; r++) {
                    for (int c = 0; c < 3; c++) {
                        if (partita.isValida(rg, cg, r, c)) {
                            valide.add(new Mossa(rg, cg, r, c));
                        }
                    }
                }
            }
        }
        if (valide.isEmpty()) {
            throw new IllegalStateException("nessuna mossa valida: la partita è finita");
        }

        Segno mio = partita.getTurno();
        Segno avversario = mio.altro();

        Mossa vinceTrisPiccolo = null;
        Mossa blocca = null;

        for (Mossa m : valide) {
            if (faTrisPiccolo(partita, m, mio)) {
                if (vincePartita(partita, m.rigaGrande(), m.colonnaGrande(), mio)) {
                    return m; // 1. Vince la partita
                }
                if (vinceTrisPiccolo == null) {
                    vinceTrisPiccolo = m; // 2. Vince un tris piccolo
                }
            }
            if (blocca == null && faTrisPiccolo(partita, m, avversario)) {
                blocca = m; // 3. Blocca l'avversario nel tris piccolo
            }
        }

        if (vinceTrisPiccolo != null) return vinceTrisPiccolo;
        if (blocca != null) return blocca;
        return valide.get(0); // 4. Una mossa valida qualunque
    }

    /** Vero se mettendo `segno` nella casella indicata da `m`, il tris piccolo viene vinto da `segno`. */
    private boolean faTrisPiccolo(UltimateTris partita, Mossa m, Segno segno) {
        Griglia<Segno> copiaPiccola = new Griglia<>(3, 3);
        int rg = m.rigaGrande();
        int cg = m.colonnaGrande();
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                Segno s = partita.get(rg, cg, r, c);
                if (s != null) {
                    copiaPiccola.metti(r, c, s);
                }
            }
        }
        copiaPiccola.metti(m.riga(), m.colonna(), segno);
        return copiaPiccola.tris() == segno;
    }

    /** Vero se vincendo il tris piccolo (rg, cg), `segno` vince anche il tris grande. */
    private boolean vincePartita(UltimateTris partita, int rg, int cg, Segno segno) {
        Griglia<Segno> copiaGrande = new Griglia<>(3, 3);
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                Segno v = partita.getVincitore(r, c);
                if (v != null) {
                    copiaGrande.metti(r, c, v);
                }
            }
        }
        copiaGrande.metti(rg, cg, segno);
        return copiaGrande.tris() == segno;
    }


}
