package gui;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Insets;
import java.awt.LayoutManager;

/**
 * LayoutManager that sizes a single child component using a given aspect ratio.
 */
public class AspectRatioLayout implements LayoutManager
{
    private int ratioWidth;
    private int ratioHeight;
    private boolean ignorePreferredSize;

    /**
     * Creates a new AspectRatioLayout, which sizes a component such that the
     * width to height ratio is ratioWidth:ratioHeight. If ignorePreferredSize
     * is true, then the component will expand to take up all available space
     * while still keeping the correct aspect ratio.
     */
    public AspectRatioLayout(int ratioWidth, int ratioHeight,
            boolean ignorePreferredSize)
    {
        if (ratioHeight == 0)
        {
            throw new RuntimeException("ratioHeight cannot be 0");
        }
        this.ratioWidth = ratioWidth;
        this.ratioHeight = ratioHeight;
        this.ignorePreferredSize = ignorePreferredSize;
    }

    @Override
    public void addLayoutComponent(String name, Component comp)
    {
        // Do nothing. This method is required by the LayoutManager interface.
    }

    @Override
    public void removeLayoutComponent(Component comp)
    {
        // Do nothing. This method is required by the LayoutManager interface.
    }

    @Override
    public Dimension minimumLayoutSize(Container parent)
    {
        if (parent.getComponentCount() != 1)
        {
            throw new RuntimeException(
                    "AspectRatio requires exactly 1 child component");
        }
        Dimension minSize = parent.getComponent(0).getMinimumSize();
        minSize = this.fitToAspectRatio(minSize);
        Insets insets = parent.getInsets();
        minSize.width += insets.left + insets.right;
        minSize.height += insets.top + insets.bottom;
        return minSize;
    }

    @Override
    public Dimension preferredLayoutSize(Container parent)
    {
        if (parent.getComponentCount() != 1)
        {
            throw new RuntimeException(
                    "AspectRatio requires exactly 1 child component");
        }
        Dimension preferredSize = parent.getComponent(0).getPreferredSize();
        preferredSize = this.fitToAspectRatio(preferredSize);
        Insets insets = parent.getInsets();
        preferredSize.width += insets.left + insets.right;
        preferredSize.height += insets.top + insets.bottom;
        return preferredSize;
    }

    @Override
    public void layoutContainer(Container parent)
    {
        if (parent.getComponentCount() != 1)
        {
            throw new RuntimeException(
                    "AspectRatio requires exactly 1 child component");
        }
        Component child = parent.getComponent(0);
        Dimension minSize = this.fitToAspectRatio(child.getMinimumSize());
        Dimension preferredSize = this.fitToAspectRatio(child
                .getPreferredSize());
        Insets insets = parent.getInsets();
        int maxWidth = Math.max(parent.getWidth() - insets.left - insets.right,
                minSize.width);
        int maxHeight = Math.max(parent.getHeight() - insets.top
                - insets.bottom, minSize.height);
        int newWidth;
        int newHeight;
        // Find a new size that uses all available space.
        double ratio = (double) maxWidth / maxHeight;
        if (ratio > (double) this.ratioWidth / this.ratioHeight)
        {
            newHeight = maxHeight;
            newWidth = maxHeight * this.ratioWidth / this.ratioHeight;
        }
        else
        {
            newWidth = maxWidth;
            newHeight = maxWidth * this.ratioHeight / this.ratioWidth;
        }
        // If the new size is larger than the preferred size, use the preferred
        // size.
        if (this.ignorePreferredSize == false)
        {
            if (newWidth > preferredSize.width
                    || newHeight > preferredSize.height)
            {
                newWidth = preferredSize.width;
                newHeight = preferredSize.height;
            }
        }
        // If the new size is larger smaller than the minimum size, use the
        // minimum size.
        if (newWidth < minSize.width || newHeight < minSize.height)
        {
            newWidth = minSize.width;
            newHeight = minSize.height;
        }
        // Move the child into place.
        int x = insets.left + Math.max((maxWidth - newWidth) / 2, 0);
        int y = insets.top + Math.max((maxHeight - newHeight) / 2, 0);
        child.setBounds(x, y, newWidth, newHeight);
    }

    /**
     * Increases the width or height of the supplied dimensions if necessary
     * such that the aspect ratio is correct.
     */
    private Dimension fitToAspectRatio(Dimension dim)
    {
        double ratio = (double) dim.width / dim.height;
        if (ratio > (double) this.ratioWidth / this.ratioHeight)
        {
            // Width of dim is too big. Increase height to meet aspect ratio.
            dim.height = dim.width * this.ratioHeight / this.ratioWidth;
        }
        else
        {
            // Height of dim is too big. Increase width to meet aspect ratio.
            dim.width = dim.height * this.ratioWidth / this.ratioHeight;
        }
        return dim;
    }
}
