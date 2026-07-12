package gui;

import java.awt.Frame;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;

import maze.MazeGenerationArgs;

/**
 * Dialog window to get maze generation options from the user.
 */
@SuppressWarnings("serial")
public class CustomGameDialog extends JDialog
{
    private JList mazeTypeList;
    private JSpinner mazeWidthSpinner;
    private JSpinner mazeHeightSpinner;
    private JCheckBox treasureCheckBox;
    private JOptionPane optionPane;
    private JSpinner portalProbabilitySpinner;

    public CustomGameDialog(Frame owner, Object[] mazeTypes)
    {
        super(owner, "Custom Maze", true);

        JLabel mazeTypeLabel = new JLabel("Maze type: ");
        this.mazeTypeList = new JList(mazeTypes);
        this.mazeTypeList.setSelectedIndex(0);
        this.mazeTypeList.setBorder(BorderFactory.createEtchedBorder());
        this.mazeTypeList.setAlignmentX(0);

        JLabel widthLabel = new JLabel("Maze width: ");
        JLabel heightLabel = new JLabel("Maze height: ");
        this.mazeWidthSpinner = new JSpinner(
                new SpinnerNumberModel(5, 1, Integer.MAX_VALUE, 1));
        this.mazeWidthSpinner.setAlignmentX(0);
        this.mazeHeightSpinner = new JSpinner(
                new SpinnerNumberModel(5, 1, Integer.MAX_VALUE, 1));
        this.mazeHeightSpinner.setAlignmentX(0);
        this.treasureCheckBox = new JCheckBox("Generate treasure", true);
        JLabel portalProbabilityLabel = new JLabel("Portal probability: ");
        this.portalProbabilitySpinner = new JSpinner(new SpinnerNumberModel(0.05, 0.0, 1.0, 0.05));
        this.portalProbabilitySpinner.setAlignmentX(0);

        JPanel customGamePanel = new JPanel();
        customGamePanel.setLayout(
                new BoxLayout(customGamePanel, BoxLayout.Y_AXIS));
        customGamePanel.add(mazeTypeLabel);
        customGamePanel.add(mazeTypeList);
        customGamePanel.add(Box.createVerticalStrut(5));
        customGamePanel.add(widthLabel);
        customGamePanel.add(this.mazeWidthSpinner);
        customGamePanel.add(Box.createVerticalStrut(5));
        customGamePanel.add(heightLabel);
        customGamePanel.add(this.mazeHeightSpinner);
        customGamePanel.add(Box.createVerticalStrut(5));
        customGamePanel.add(this.treasureCheckBox);
        customGamePanel.add(Box.createVerticalStrut(5));
        customGamePanel.add(portalProbabilityLabel);
        customGamePanel.add(this.portalProbabilitySpinner);

        this.optionPane = new JOptionPane(
                customGamePanel,
                JOptionPane.PLAIN_MESSAGE,
                JOptionPane.OK_CANCEL_OPTION);

        this.optionPane.addPropertyChangeListener(new PropertyChangeListener()
        {
            public void propertyChange(PropertyChangeEvent e)
            {
                String prop = e.getPropertyName();

                if (CustomGameDialog.this.isVisible()
                        && (e.getSource() == optionPane)
                        && (prop.equals(JOptionPane.VALUE_PROPERTY)))
                {
                    CustomGameDialog.this.setVisible(false);
                }
            }
        });

        this.setContentPane(optionPane);
        this.pack();
        this.setLocationRelativeTo(owner);
    }
    
    /**
     * Shows this dialog until the user closes it.
     * 
     * @return true if the user accepted the options, and false otherwise.
     */
    public boolean showDialog()
    {
        this.setVisible(true);
        boolean result = this.optionPane.getValue().equals(JOptionPane.OK_OPTION);
        this.optionPane.setValue(JOptionPane.UNINITIALIZED_VALUE);
        return result;
    }
    
    /**
     * Gets the maze generation options entered by the user.
     * 
     * @return a MazeGenerationArgs with the options entered by the user
     */
    public MazeGenerationArgs getMazeGenerationArgs()
    {
        return new MazeGenerationArgs(this.getMazeType(), this.getMazeWidth(),
                this.getMazeHeight(), this.getGenerateTreasure(), this.getPortalProbability());
    }
    
    /**
     * Gets the maze type selected by the user.
     * 
     * @return the maze type selected by the user
     */
    public Object getMazeType()
    {
        return this.mazeTypeList.getSelectedValue();
    }
    
    /**
     * Gets the maze width selected by the user.
     * 
     * @return the maze width selected by the user
     */
    public int getMazeWidth() 
    {
        return (Integer)this.mazeWidthSpinner.getValue();
    }
    
    /**
     * Gets the maze height selected by the user.
     * 
     * @return the maze height selected by the user
     */
    public int getMazeHeight()
    {
        return (Integer)this.mazeHeightSpinner.getValue();
    }
    
    /**
     * Gets whether or not treasure should be generated.
     * 
     * @return true if treasure should be generated, false otherwise
     */
    public boolean getGenerateTreasure()
    {
        return this.treasureCheckBox.isSelected();
    }
    
    /**
     * Gets the probability of portals being generated, with 0 meaning no
     * portals and 1 meaning as many portals as possible.
     * 
     * @return the probability of portals being generated
     */
    public double getPortalProbability()
    {
        return (Double)this.portalProbabilitySpinner.getValue();
    }
}
