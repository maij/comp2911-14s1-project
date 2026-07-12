package gui;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

import javax.swing.Icon;
import javax.swing.JDialog;
import javax.swing.JEditorPane;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JTextPane;
import javax.swing.event.HyperlinkEvent;
import javax.swing.event.HyperlinkListener;
import javax.swing.text.html.HTMLEditorKit;

@SuppressWarnings("serial")
public class AboutDialog extends JDialog
{
    public AboutDialog(JFrame parent, String applicationTitle,
            Icon applicationIcon)
    {
        super(parent, "About " + applicationTitle, true);

        String text = "<html>"
                + "<h1>"
                + applicationTitle
                + "</h1>"
                + "<p>Created by Kyle Simpson, Tristan Muir, Gustavo Lima, Mark Johnson.</p>"
                + "<p>Copyright 2014.</p>"
                + "<br/>"
                + "<p>This product includes <a href=\"http://opengameart.org/content/250-hud-and-interface-icons-unknown-horizons\">images</a>"
                + " created by Unknown Horizon, ChrisOelmeuller, and stubb, and released under the <a href=\"http://creativecommons.org/licenses/by-sa/3.0/\">CC BY-SA 3.0 license</a>. Copyright 2011."
                + "</p>"
                + "<p>This product includes <a href=\"http://pousse.rapiere.free.fr/tome/tome-tiles.htm\">images</a>"
                + " created by David E. Gervais, and released under the <a href=\"http://creativecommons.org/licenses/by/3.0/\">CC BY 3.0 license</a>."
                + "</p>"
                + "</html>";

        JEditorPane message = new JTextPane();
        message.setBackground(null);
        message.addHyperlinkListener(new HyperlinkListener()
        {
            @Override
            public void hyperlinkUpdate(HyperlinkEvent e)
            {
                if (e.getEventType() == HyperlinkEvent.EventType.ACTIVATED)
                {
                    Util.browseToUrl(e.getURL());
                }
            }
        });
        message.setEditorKit(new HTMLEditorKit());
        message.setText(text);
        message.setEditable(false);
        
        final JOptionPane optionPane = new JOptionPane(message,
                JOptionPane.PLAIN_MESSAGE, JOptionPane.DEFAULT_OPTION,
                applicationIcon);

        optionPane.addPropertyChangeListener(new PropertyChangeListener()
        {
            public void propertyChange(PropertyChangeEvent e)
            {
                String prop = e.getPropertyName();

                if (AboutDialog.this.isVisible()
                        && (e.getSource() == optionPane)
                        && (prop.equals(JOptionPane.VALUE_PROPERTY)))
                {
                    AboutDialog.this.setVisible(false);
                }
            }
        });

        this.setContentPane(optionPane);
        this.pack();
        this.setLocationRelativeTo(parent);
        this.setVisible(true);
    }
}
