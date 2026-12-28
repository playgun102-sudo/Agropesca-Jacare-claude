import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Random;
import javax.imageio.ImageIO;

public class GerarTexturas {
    static final Random R = new Random(42);
    static final String BASE = "src/main/resources/assets/agropesca/textures/";

    public static void main(String[] args) throws IOException {
        BufferedImage j = new BufferedImage(128, 128, BufferedImage.TYPE_INT_ARGB);
        zona(j, 0, 0, 0x4C7A34, 14);    // pele
        zona(j, 64, 0, 0xB9BC78, 8);    // barriga
        zona(j, 0, 32, 0xD9B45B, 14);   // palha do chapéu
        zona(j, 64, 32, 0x7A4524, 10);  // madeira
        zona(j, 0, 64, 0xF1EBD8, 4);    // dentes e pele do banjo
        zona(j, 64, 64, 0xF2C91D, 4);   // olhos
        zona(j, 0, 96, 0x1C1713, 3);    // preto
        zona(j, 64, 96, 0x2F5222, 8);   // crista
        salvar(j, "entity/jacare.png");

        String[] garrafa = {
            "................",
            "......mmmm......",
            "......mmmm......",
            "......vllv......",
            "......vllv......",
            "......vllv......",
            ".....vllllv.....",
            "....vllllllv....",
            "....vbbbbbbv....",
            "....vbrrrrbv....",
            "....vbrrrrbv....",
            "....vbbbbbbv....",
            "....vllllllv....",
            "....vllllllv....",
            "....vvvvvvvv....",
            "................"
        };
        BufferedImage p = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                int cor = switch (garrafa[y].charAt(x)) {
                    case 'm' -> 0xFF8A5A2B;
                    case 'v' -> 0xFF6FA8A0;
                    case 'l' -> 0xFFD8F0EA;
                    case 'b' -> 0xFFF7F0D0;
                    case 'r' -> 0xFFC0392B;
                    default -> 0;
                };
                p.setRGB(x, y, cor);
            }
        }
        salvar(p, "item/pinga.png");

        BufferedImage o = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                double dx = (x - 7.5) / 5.0;
                double dy = (y - 8.5) / 6.5;
                if (dx * dx + dy * dy <= 1) {
                    o.setRGB(x, y, R.nextInt(5) == 0 ? 0xFFF2C91D : 0xFF4C7A34);
                }
            }
        }
        salvar(o, "item/jacare_spawn_egg.png");
    }

    static void zona(BufferedImage img, int x0, int y0, int cor, int ruido) {
        for (int y = y0; y < y0 + 32; y++) {
            for (int x = x0; x < x0 + 64; x++) {
                int n = R.nextInt(ruido * 2 + 1) - ruido;
                int r = limite((cor >> 16 & 255) + n);
                int g = limite((cor >> 8 & 255) + n);
                int b = limite((cor & 255) + n);
                img.setRGB(x, y, 0xFF000000 | r << 16 | g << 8 | b);
            }
        }
    }

    static int limite(int v) {
        return Math.max(0, Math.min(255, v));
    }

    static void salvar(BufferedImage img, String nome) throws IOException {
        File f = new File(BASE + nome);
        f.getParentFile().mkdirs();
        ImageIO.write(img, "png", f);
        System.out.println("Criado: " + f);
    }
}
