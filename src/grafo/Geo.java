package grafo;

/**
 * Funções geográficas auxiliares.
 */
public final class Geo {

    /** Raio médio da Terra em km (IUGG). */
    public static final double RAIO_TERRA_KM = 6371.0088;

    private Geo() {
    }

    /**
     * Distância de círculo máximo (fórmula de haversine) entre dois pontos,
     * em quilômetros. É usada como peso das arestas do grafo oceânico.
     */
    public static double haversineKm(double lat1, double lon1, double lat2, double lon2) {
        double p1 = Math.toRadians(lat1);
        double p2 = Math.toRadians(lat2);
        double dp = p2 - p1;
        double dl = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dp / 2) * Math.sin(dp / 2)
                + Math.cos(p1) * Math.cos(p2) * Math.sin(dl / 2) * Math.sin(dl / 2);
        return 2 * RAIO_TERRA_KM * Math.asin(Math.min(1.0, Math.sqrt(a)));
    }
}
