package gui;

import java.awt.Graphics;
import java.awt.image.BufferedImage;

import maze.FinishTile;
import maze.GroundTile;
import maze.Item;
import maze.PortalTile;
import maze.StartTile;
import maze.Tile;
import maze.Treasure;
import maze.WallTile;

/**
 * Draws components of a maze using bitmap images.
 */
public class BitmapMazePainter implements MazePainter
{
    private BufferedImage wall, ground, start, finish;
    private BufferedImage player;
    private BufferedImage coin1, coin3, coin5;
    private BufferedImage defaultImage;
    private BufferedImage[] portals;
    private static final int NUM_PORTAL_IMAGES = 100;

    public BitmapMazePainter()
    {
        wall = Util.getImageResource("/images/wall.png");
        ground = Util.getImageResource("/images/ground.png");
        start = ground;
        finish = Util.getImageResource("/images/finish.png");
        player = Util.getImageResource("/images/player.png");
        coin1 = Util.getImageResource("/images/coin1.png");
        coin3 = Util.getImageResource("/images/coin3.png");
        coin5 = Util.getImageResource("/images/coin5.png");
        defaultImage = Util.getImageResource("/images/pink.png");
        
        //Generate many portal images with unique colours.
        this.portals = new BufferedImage[NUM_PORTAL_IMAGES]; 
        for (int toggle = 0x0, imageCount = 0; imageCount < NUM_PORTAL_IMAGES; toggle += 0xCEA7, imageCount++)
        {
            BufferedImage uniquePortal = Util.getImageResource("/images/redPortal.png");
            for (int i = 0; i < uniquePortal.getWidth(); i++)
            {   
                for (int j = 0; j < uniquePortal.getHeight(); j++)
                {
                    int pixel = uniquePortal.getRGB(i,j);
                    pixel ^= toggle;
                    uniquePortal.setRGB(i,j, pixel);
                }
            }
            this.portals[imageCount] = uniquePortal;
        }
    }

    @Override
    public void paintTile(Graphics g, Tile tile, int x, int y, int width, int height)
    {
        if (tile instanceof GroundTile)
        {
            g.drawImage(ground, x, y, width, height, null);
        }
        else if (tile instanceof WallTile)
        {
            g.drawImage(wall, x, y, width, height, null);
        }
        else if (tile instanceof StartTile)
        {
            g.drawImage(start, x, y, width, height, null);
        }
        else if (tile instanceof FinishTile)
        {
            g.drawImage(finish, x, y, width, height, null);
        }
        else if (tile instanceof PortalTile)
        {
            //Draw a ground tile with a portal on top.
            g.drawImage(this.ground, x, y, width, height, null);
            PortalTile portalTile = (PortalTile)tile;
            int imageIndex = portalTile.getPortalGroupNumber() % portals.length;
            g.drawImage(this.portals[imageIndex], x, y, width, height, null);
        }
        else
        {
            g.drawImage(defaultImage, x, y, width, height, null);
        }
    }

    @Override
    public void paintItem(Graphics g, Item item, int x, int y, int width, int height)
    {
        if (item instanceof Treasure)
        {
            int value = ((Treasure) item).getValue();
            if(value >= 5)
                g.drawImage(coin5, x, y, width, height, null);
            else if(value >= 3)
                g.drawImage(coin3, x, y, width, height, null);
            else
                g.drawImage(coin1, x, y, width, height, null);
        }
        else
        {
            g.drawImage(defaultImage, x, y, width, height, null);
        }
    }

    @Override
    public void paintPlayer(Graphics g, int x, int y, int width, int height)
    {
        g.drawImage(player, x, y, width, height, null);
    }
}
