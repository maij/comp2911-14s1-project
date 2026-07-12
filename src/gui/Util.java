package gui;

import java.awt.Desktop;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.net.URISyntaxException;
import java.net.URL;

import javax.imageio.ImageIO;

/**
 * Contains trivial miscellaneous utility methods that are used by GUI code.
 */
public class Util
{
    /**
     * Create a buffered image from a resource path.
     * 
     * @param imagePath
     *            the resource path (for example: "/resources/image/ground.png")
     * @return A BufferedImage containing the resource image, or null if
     *         the resource was not found or could not be loaded.
     */
    public static BufferedImage getImageResource(String imagePath)
    {
        InputStream stream = Util.class.getClass().getResourceAsStream(imagePath);
        if (stream == null)
        {
            return null;
        }
        try
        {
            return ImageIO.read(stream);
        }
        catch (IOException e)
        {
            e.printStackTrace();
        }
        return null;
    }
    
    /**
     * Attempts to open the given URL with the default system browser. Any
     * errors are ignored.
     * 
     * @param url
     *            the URL to open.
     */
    public static void browseToUrl(URL url)
    {
        if (!Desktop.isDesktopSupported())
        {
            return;
        }
        try
        {
            Desktop.getDesktop().browse(url.toURI());
        }
        catch (IOException e)
        {
            e.printStackTrace();
        }
        catch (URISyntaxException e)
        {
            e.printStackTrace();
        }
    }
}
