package com.horarios.util;

import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.SwingConstants;

/**
 * Carga imágenes desde la carpeta {@code Public} en la raíz del proyecto.
 * <p>
 * Para cambiar el tamaño de los logos, edita las constantes {@link #LOGO_LOGIN_ANCHO_MAX},
 * {@link #LOGO_LOGIN_ALTO_MAX}, {@link #LOGO_PANEL_ANCHO_MAX} y {@link #LOGO_PANEL_ALTO_MAX}.
 */
public final class RecursosUi {

    /** Denominación física del directorio raíz destinado a la distribución de recursos multimedia públicos. */
    public static final String CARPETA_PUBLIC = "Public";

    /** Nombre de archivo correspondiente al imagotipo del formulario de login. */
    public static final String ARCHIVO_LOGO_LOGIN = "Logo 1 login.png";

    /** Nombre de archivo correspondiente al isotipo del panel lateral o barra de navegación. */
    public static final String ARCHIVO_LOGO_PANEL = "Logo 2 Panel.png";

    /** Ancho máximo del logo en el diálogo de inicio de sesión (px). */
    public static final int LOGO_LOGIN_ANCHO_MAX = 400;
    /** Alto máximo del logo en el diálogo de inicio de sesión (px). */
    public static final int LOGO_LOGIN_ALTO_MAX = 200;

    /** Ancho máximo del logo en la barra lateral (px). */
    public static final int LOGO_PANEL_ANCHO_MAX = 200;
    /** Alto máximo del logo en la barra lateral (px). */
    public static final int LOGO_PANEL_ALTO_MAX = 160;

    /**
     * Constructor privado para inhabilitar la instanciación externa de la clase.
     */
    private RecursosUi() {
    }

    /**
     * Construye un componente {@link JLabel} preconfigurado que aloja el imagotipo escalado del inicio de sesión.
     * Si el archivo físico no es hallado, devuelve un componente de texto de contingencia para preservar la UI.
     *
     * @return Componente JLabel centrado listo para incrustarse en los contenedores del Login.
     */
    public static JLabel crearEtiquetaLogoLogin() {
        return crearEtiquetaLogo(ARCHIVO_LOGO_LOGIN, LOGO_LOGIN_ANCHO_MAX, LOGO_LOGIN_ALTO_MAX);
    }

    /**
     * Construye un componente {@link JLabel} preconfigurado que aloja el isotipo escalado de la barra de navegación lateral.
     *
     * @return Componente JLabel centrado listo para incrustarse en la barra de comandos.
     */
    public static JLabel crearEtiquetaLogoPanel() {
        return crearEtiquetaLogo(ARCHIVO_LOGO_PANEL, LOGO_PANEL_ANCHO_MAX, LOGO_PANEL_ALTO_MAX);
    }

    public static JLabel crearEtiquetaLogo(String nombreArchivo, int anchoMaxPx, int altoMaxPx) {
        JLabel lbl = new JLabel();
        lbl.setHorizontalAlignment(SwingConstants.CENTER);
        ImageIcon icono = cargarIconoEscalado(nombreArchivo, anchoMaxPx, altoMaxPx);
        if (icono != null) {
            lbl.setIcon(icono);
        }
        return lbl;
    }

    public static ImageIcon cargarIconoEscalado(String nombreArchivo, int anchoMaxPx, int altoMaxPx) {
        File archivo = resolverArchivoPublico(nombreArchivo);
        if (archivo == null || !archivo.isFile()) {
            return null;
        }
        BufferedImage original;
        try {
            original = ImageIO.read(archivo);
        } catch (IOException ex) {
            return null;
        }
        if (original == null) {
            return null;
        }

        int w = original.getWidth();
        int h = original.getHeight();
        if (w <= 0 || h <= 0) {
            return new ImageIcon(original);
        }

        double escala = 1.0;
        if (anchoMaxPx > 0) {
            escala = Math.min(escala, (double) anchoMaxPx / w);
        }
        if (altoMaxPx > 0) {
            escala = Math.min(escala, (double) altoMaxPx / h);
        }
        if (escala >= 1.0) {
            return new ImageIcon(original);
        }

        int nw = Math.max(1, (int) Math.round(w * escala));
        int nh = Math.max(1, (int) Math.round(h * escala));
        Image img = original.getScaledInstance(nw, nh, Image.SCALE_SMOOTH);
        return new ImageIcon(img);
    }

    /**
     * Implementa un algoritmo heurístico de exploración de directorios ascendentes para localizar 
     * de forma elástica la ubicación física del recurso. Previene fallos de rutas relativas al ejecutar 
     * el software tanto en NetBeans (directorio raíz) como desde distribuciones compiladas (.jar).
     *
     * @param nombreArchivo Nombre del activo a buscar.
     * @return Instancia File direccionada correctamente, o null si se excede la cota de iteración sin éxito.
     */
    private static File resolverArchivoPublico(String nombreArchivo) {
        String relativo = CARPETA_PUBLIC + File.separator + nombreArchivo;
        String userDir = System.getProperty("user.dir");
        if (userDir != null) {
            File desdeUserDir = buscarSubiendo(new File(userDir), relativo);
            if (desdeUserDir != null) {
                return desdeUserDir;
            }
        }
        File directo = new File(relativo);
        if (directo.isFile()) {
            return directo;
        }
        return null;
    }

    /**
     * Navega de forma recursiva/iterativa hacia las carpetas padre (hasta un máximo de 6 niveles) 
     * validando la existencia empírica del subdirectorio de recursos.
     *
     * @param inicio Directorio actual de exploración.
     * @param rutaRelativa Subruta destino del recurso.
     * @return El descriptor File si se halla la ruta; null si no se localiza en el árbol explorado.
     */
    private static File buscarSubiendo(File inicio, String rutaRelativa) {
        File dir = inicio;
        for (int i = 0; i < 6 && dir != null; i++) {
            File candidato = new File(dir, rutaRelativa);
            if (candidato.isFile()) {
                return candidato;
            }
            dir = dir.getParentFile();
        }
        return null;
    }
}
