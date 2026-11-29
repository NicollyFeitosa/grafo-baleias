package dados;

/**
 * Zonas de risco documentado para a baleia-jubarte ao longo das rotas.
 *
 * Cada zona é um retângulo de latitude/longitude que delimita, de forma
 * aproximada, a região descrita na fonte. Siglas das fontes (referências
 * completas no README.txt e no relatório):
 *  [ROC17] Rockwood, Calambokidis & Jahncke 2017, PLoS ONE 12(8):e0183052
 *  [NOAA-UME] NOAA Fisheries, Humpback Whale Unusual Mortality Event along
 *             the Atlantic Coast (2016 em diante)
 *  [ROB] Robbins, J. (Center for Coastal Studies), relatórios de cicatrizes
 *        de emaranhamento no Golfo do Maine para o NMFS (2009–2012)
 *  [NEI09] Neilson et al. 2009, Journal of Biogeography 36(3):452-464
 *  [FEL11] Félix et al. 2011, J. Cetacean Res. Manage. (IWC)
 *  [GUZ13] Guzman et al. 2013, Marine Mammal Science 29(4):629-642
 *  [WEI17] Weinstein et al. 2017, Biological Conservation 210:184-191
 *  [BOR17] Bortolotto et al. 2017, Mar. Ecol. Prog. Ser. 585:213-227
 */
public final class ZonasDeRisco {

    private ZonasDeRisco() {
    }

    public static final class Zona {
        public final String sigla;
        public final String nome;
        public final String ameaca;
        public final String fonte;
        public final double latMin;
        public final double latMax;
        public final double lonMin;
        public final double lonMax;

        Zona(String sigla, String nome, String ameaca, String fonte,
             double latMin, double latMax, double lonMin, double lonMax) {
            this.sigla = sigla;
            this.nome = nome;
            this.ameaca = ameaca;
            this.fonte = fonte;
            this.latMin = latMin;
            this.latMax = latMax;
            this.lonMin = lonMin;
            this.lonMax = lonMax;
        }

        public boolean contem(double lat, double lon) {
            return lat >= latMin && lat <= latMax && lon >= lonMin && lon <= lonMax;
        }
    }

    public static final Zona[] ZONAS = {
        new Zona("Z1", "Costa da Califórnia (centro e sul)",
                "colisão com navios", "ROC17", 32.0, 38.5, -124.5, -117.0),
        new Zona("Z2", "Costa leste dos EUA (Virgínia ao Golfo do Maine)",
                "colisão com navios e emaranhamento em redes", "NOAA-UME, ROB", 36.5, 44.5, -76.5, -66.0),
        new Zona("Z3", "Sudeste do Alasca",
                "emaranhamento em artes de pesca", "NEI09", 56.0, 59.5, -138.0, -133.0),
        new Zona("Z4", "Costa do Equador",
                "emaranhamento em redes de emalhe artesanais", "FEL11", -3.5, 1.5, -81.5, -79.5),
        new Zona("Z5", "Golfo do Panamá",
                "colisão com navios (acesso ao canal)", "GUZ13", 6.5, 9.0, -80.5, -78.0),
        new Zona("Z6", "Península Antártica (oeste)",
                "sobreposição com a pesca industrial de krill", "WEI17", -66.0, -60.0, -66.0, -55.0),
        new Zona("Z7", "Banco dos Abrolhos e costa BA/ES",
                "ruído sísmico e exploração de petróleo e gás", "BOR17", -21.0, -15.0, -40.0, -36.5),
    };

    /** Índice da primeira zona que contém o ponto, ou -1. */
    public static int zonaDe(double lat, double lon) {
        for (int i = 0; i < ZONAS.length; i++) {
            if (ZONAS[i].contem(lat, lon)) {
                return i;
            }
        }
        return -1;
    }
}
