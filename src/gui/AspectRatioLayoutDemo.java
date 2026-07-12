package gui;

import java.awt.BorderLayout;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;

/**
 * Demo for AspectRatioLayout. A button will resize as you resize the window and
 * keep a specific aspect ratio. The button has a minimum and preferred size
 * which limit how small and big it can get. When you click the button, the
 * aspect ratio changes and the preferred size is ignored, so the button will
 * grow to fill all available space while keeping the specified aspect ratio.
 */
@SuppressWarnings("serial")
public class AspectRatioLayoutDemo extends JFrame
{

    public AspectRatioLayoutDemo()
    {
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.InitUI();
    }

    private void InitUI()
    {
        final Container pane = this.getContentPane();

        // Use a 3:4 aspect ratio and don't ignore the preferred size.
        pane.setLayout(new AspectRatioLayout(3, 4, false));

        // Create a panel with a small empty border.
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        pane.add(panel);

        // Add a button to the panel with minimum and preferred sizes.
        JButton button = new JButton("Button");
        button.setPreferredSize(new Dimension(300, 100));
        button.setMinimumSize(new Dimension(150, 50));
        panel.add(button, BorderLayout.CENTER);

        // Add a button click handler which changes the aspect ratio of the
        // button.
        button.addMouseListener(new MouseAdapter()
        {
            @Override
            public void mouseClicked(MouseEvent e)
            {
                // Use a 5:2 aspect ratio and ignore the preferred size.j
                pane.setLayout(new AspectRatioLayout(5, 2, true));
                pane.validate();
            }
        });

        // Resize every component using their preferred sizes.
        this.pack();
    }

    public static void main(String[] args)
    {
        javax.swing.SwingUtilities.invokeLater(new Runnable()
        {
            public void run()
            {
                new AspectRatioLayoutDemo().setVisible(true);
            }
        });
    }
}
