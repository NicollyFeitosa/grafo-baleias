package saida;

import dados.ZonasDeRisco.Zona;
import grafo.GrafoOceanico;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.List;
import javax.imageio.ImageIO;

/**
 * Desenha o grafo oceânico (projeção equirretangular) e as rotas encontradas
 * num arquivo PNG. Usa apenas java.awt/javax.imageio (nenhuma biblioteca de grafos).
 */
public final class MapaRotas {

    private static final Color OCEANO = new Color(0xDCEAF5);
    private static final Color TERRA = new Color(0xC9C2B0);
    private static final Color ROTA = new Color(0xC0392B);
    private static final Color SITIO_REPRODUCAO = new Color(0xE67E22);
    private static final Color SITIO_ALIMENTACAO = new Color(0x1F618D);
    private static final Color ROTA_SEGURA = new Color(0x1E8449);
    private static final Color ZONA = new Color(255, 140, 0, 110);
    private static final Color ZONA_BORDA = new Color(0xB9770E);

    private MapaRotas() {
    }

    /**
     * @param rotas   cada rota é uma sequência de vértices do grafo
     * @param rotasSeguras rotas de menor risco (desenhadas por baixo, em verde)
     * @param zonas   zonas de risco (retângulos)
     * @param sitios  vértices dos sítios migratórios
     * @param rotulos rótulo de cada sítio
     * @param reproducao true se o sítio é área de reprodução
     */
    public static void salvar(GrafoOceanico g, List<int[]> rotas, List<int[]> rotasSeguras,
                              Zona[] zonas, int[] sitios,
                              String[] rotulos, boolean[] reproducao,
                              int larguraPx, File arquivo) throws IOException {
        int w = larguraPx;
        int h = larguraPx / 2;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);

        // Fundo: cada pixel recebe a cor da célula da grade correspondente.
        for (int py = 0; py < h; py++) {
            int iy = (int) ((long) py * g.ny / h);
            for (int px = 0; px < w; px++) {
                int ix = (int) ((long) px * g.nx / w);
                img.setRGB(px, py, g.ehTerra(ix, iy) ? TERRA.getRGB() : OCEANO.getRGB());
            }
        }

        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, Math.max(10, w / 180)));
        for (Zona z : zonas) {
            int x1 = (int) px(z.lonMin, w);
            int x2 = (int) px(z.lonMax, w);
            int y1 = (int) py(z.latMax, h);
            int y2 = (int) py(z.latMin, h);
            g2.setColor(ZONA);
            g2.fillRect(x1, y1, x2 - x1, y2 - y1);
            g2.setColor(ZONA_BORDA);
            g2.drawRect(x1, y1, x2 - x1, y2 - y1);
            g2.drawString(z.sigla, x1 + 2, y2 + g2.getFontMetrics().getAscent());
        }
        float espessura = Math.max(1.5f, w / 900f);
        g2.setStroke(new BasicStroke(espessura * 2.2f));
        g2.setColor(ROTA_SEGURA);
        desenhar(g2, g, rotasSeguras, w, h);
        g2.setStroke(new BasicStroke(espessura));
        g2.setColor(ROTA);
        desenhar(g2, g, rotas, w, h);

        int r = Math.max(4, w / 400);
        g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, Math.max(10, w / 160)));
        for (int i = 0; i < sitios.length; i++) {
            int x = (int) px(g.lon(sitios[i]), w);
            int y = (int) py(g.lat(sitios[i]), h);
            g2.setColor(reproducao[i] ? SITIO_REPRODUCAO : SITIO_ALIMENTACAO);
            g2.fillOval(x - r, y - r, 2 * r, 2 * r);
            g2.setColor(Color.BLACK);
            g2.drawOval(x - r, y - r, 2 * r, 2 * r);
            g2.drawString(rotulos[i], x + r + 2, y - r);
        }
        g2.dispose();
        ImageIO.write(img, "png", arquivo);
    }

    private static void desenhar(Graphics2D g2, GrafoOceanico g, List<int[]> rotas, int w, int h) {
        for (int[] rota : rotas) {
            for (int i = 0; i + 1 < rota.length; i++) {
                double x1 = px(g.lon(rota[i]), w);
                double y1 = py(g.lat(rota[i]), h);
                double x2 = px(g.lon(rota[i + 1]), w);
                double y2 = py(g.lat(rota[i + 1]), h);
                if (Math.abs(x2 - x1) > w / 2.0) {
                    continue; // segmento que cruza o antimeridiano
                }
                g2.drawLine((int) x1, (int) y1, (int) x2, (int) y2);
            }
        }
    }

    private static double px(double lon, int w) {
        return (lon + 180) / 360.0 * w;
    }

    private static double py(double lat, int h) {
        return (90 - lat) / 180.0 * h;
    }
}
