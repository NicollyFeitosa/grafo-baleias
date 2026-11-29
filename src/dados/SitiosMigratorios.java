package dados;

/**
 * Áreas de reprodução e de alimentação da baleia-jubarte (Megaptera
 * novaeangliae) e os corredores migratórios documentados entre elas.
 *
 * As coordenadas são aproximadas (centro da área citada na fonte); o
 * programa as associa à célula de oceano mais próxima da grade.
 * As siglas das fontes estão no README.txt e no relatório:
 *  [ZER06] Zerbini et al. 2006, Mar. Ecol. Prog. Ser. 313:295-304
 *  [ZER11] Zerbini et al. 2011, J. Cetacean Res. Manage. (Special Issue 3)
 *  [STE04] Stevick et al. 2004, J. Cetacean Res. Manage. 6(2)
 *  [STE03] Stevick et al. 2003, J. Zoology 259:231-237
 *  [STE11] Stevick et al. 2011, Biology Letters 7:299-302
 *  [RAS07] Rasmussen et al. 2007, Biology Letters 3:302-305
 *  [CAL00] Calambokidis et al. 2000, Mar. Ecol. Prog. Ser. 192:295-304
 *  [CAL08] Calambokidis et al. 2008, relatório final SPLASH (Cascadia/NOAA)
 *  [AND18] Andrews-Goff et al. 2018, Scientific Reports 8:12333
 *  [NOAA16] NOAA/NMFS 2016, 81 FR 62259 (14 segmentos populacionais distintos)
 */
public final class SitiosMigratorios {

    private SitiosMigratorios() {
    }

    /** Tipo de área. */
    public static final boolean REPRODUCAO = true;
    public static final boolean ALIMENTACAO = false;

    public static final class Sitio {
        public final String sigla;
        public final String nome;
        public final boolean reproducao;
        public final double lat;
        public final double lon;

        Sitio(String sigla, String nome, boolean reproducao, double lat, double lon) {
            this.sigla = sigla;
            this.nome = nome;
            this.reproducao = reproducao;
            this.lat = lat;
            this.lon = lon;
        }
    }

    public static final class Corredor {
        public final int a;
        public final int b;
        public final String fonte;

        Corredor(int a, int b, String fonte) {
            this.a = a;
            this.b = b;
            this.fonte = fonte;
        }
    }

    public static final Sitio[] SITIOS = {
        // Atlântico Sul / Oceano Austral
        new Sitio("ABR", "Banco dos Abrolhos (BA, Brasil)", REPRODUCAO, -18.0, -38.3),
        new Sitio("GSU", "Geórgia do Sul", ALIMENTACAO, -53.5, -37.5),
        new Sitio("SSA", "Ilhas Sandwich do Sul", ALIMENTACAO, -58.0, -26.0),
        new Sitio("MAD", "Madagascar (costa leste)", REPRODUCAO, -16.5, 50.6),
        // Pacífico Sudeste / Península Antártica
        new Sitio("PAN", "Península Antártica (oeste)", ALIMENTACAO, -64.7, -65.0),
        new Sitio("CRI", "Costa Rica / Panamá (Pacífico)", REPRODUCAO, 8.0, -84.0),
        new Sitio("EQU", "Equador (Machalilla)", REPRODUCAO, -1.3, -81.3),
        // Atlântico Norte
        new Sitio("PRA", "Banco da Prata (Rep. Dominicana)", REPRODUCAO, 20.3, -69.7),
        new Sitio("GMA", "Golfo do Maine (EUA)", ALIMENTACAO, 42.5, -69.0),
        new Sitio("ISL", "Islândia (norte)", ALIMENTACAO, 66.8, -18.0),
        new Sitio("NOR", "Noruega (Tromsø)", ALIMENTACAO, 71.0, 18.0),
        new Sitio("GRO", "Groenlândia Ocidental", ALIMENTACAO, 65.5, -55.0),
        // Pacífico Norte
        new Sitio("HAV", "Havaí (Maui)", REPRODUCAO, 20.8, -156.8),
        new Sitio("SAK", "Sudeste do Alasca", ALIMENTACAO, 57.5, -136.5),
        new Sitio("GAK", "Golfo do Alasca (Kodiak)", ALIMENTACAO, 57.0, -151.0),
        new Sitio("REV", "Ilhas Revillagigedo (México)", REPRODUCAO, 18.8, -111.0),
        new Sitio("CAL", "Califórnia (Monterey)", ALIMENTACAO, 36.7, -122.3),
        new Sitio("OKI", "Okinawa (Japão)", REPRODUCAO, 26.7, 127.9),
        new Sitio("FIL", "Filipinas (Babuyan)", REPRODUCAO, 19.2, 121.5),
        new Sitio("KAM", "Kamchatka (golfo Karaginsky)", ALIMENTACAO, 58.5, 164.5),
        // Pacífico Sudoeste
        new Sitio("AUS", "Leste da Austrália", REPRODUCAO, -26.0, 154.0),
        new Sitio("ANV", "Antártica, Área V (mar de Ross)", ALIMENTACAO, -66.0, 165.0),
    };

    private static int idx(String sigla) {
        for (int i = 0; i < SITIOS.length; i++) {
            if (SITIOS[i].sigla.equals(sigla)) {
                return i;
            }
        }
        throw new IllegalArgumentException(sigla);
    }

    /** Corredores documentados por telemetria satelital ou foto-identificação. */
    public static final Corredor[] CORREDORES = {
        new Corredor(idx("ABR"), idx("GSU"), "ZER06, ZER11"),
        new Corredor(idx("ABR"), idx("SSA"), "ZER06, ZER11"),
        new Corredor(idx("ABR"), idx("MAD"), "STE11"),
        new Corredor(idx("PAN"), idx("CRI"), "RAS07"),
        new Corredor(idx("PAN"), idx("EQU"), "STE04"),
        new Corredor(idx("PRA"), idx("GMA"), "STE03"),
        new Corredor(idx("PRA"), idx("ISL"), "STE03"),
        new Corredor(idx("PRA"), idx("NOR"), "STE03"),
        new Corredor(idx("PRA"), idx("GRO"), "STE03"),
        new Corredor(idx("HAV"), idx("SAK"), "CAL08"),
        new Corredor(idx("HAV"), idx("GAK"), "CAL08"),
        new Corredor(idx("HAV"), idx("REV"), "CAL08"),
        new Corredor(idx("REV"), idx("GAK"), "CAL08"),
        new Corredor(idx("CRI"), idx("CAL"), "CAL00, NOAA16"),
        new Corredor(idx("OKI"), idx("KAM"), "CAL08"),
        new Corredor(idx("FIL"), idx("KAM"), "CAL08"),
        new Corredor(idx("AUS"), idx("ANV"), "AND18"),
    };

    /** Distâncias de migração publicadas, para comparação com as rotas do grafo. */
    public static final class Referencia {
        public final int a;
        public final int b;
        public final String descricao;

        Referencia(int a, int b, String descricao) {
            this.a = a;
            this.b = b;
            this.descricao = descricao;
        }
    }

    public static final Referencia[] REFERENCIAS = {
        new Referencia(idx("PAN"), idx("CRI"),
                "RAS07: ~8.300 km entre a Península Antártica e a Costa Rica"),
        new Referencia(idx("ABR"), idx("MAD"),
                "STE11: distância mínima > 9.800 km entre Brasil e Madagascar"),
        new Referencia(idx("ABR"), idx("SSA"),
                "ZER06: migração de 40 a 60 dias até 58°S 26°W"),
    };
}
