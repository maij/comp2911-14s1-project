package gui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.*;

import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.filechooser.FileNameExtensionFilter;

import maze.*;

/**
 * The main application window.
 */
@SuppressWarnings("serial")
public class MainFrame extends JFrame
{
    private Action saveAction;
    private Action loadAction;
    private Action quitAction;
    private Action showAboutAction;
    private Action startEasyGameAction;
    private Action startMediumGameAction;
    private Action startHardGameAction;
    private Action startCustomGameAction;
    private Action regenerateAction;
    private Action showMainMenuAction;
    private Action showGameScreenAction;
    private Action restartAction;
    private Action movePlayerLeftAction;
    private Action movePlayerRightAction;
    private Action movePlayerUpAction;
    private Action movePlayerDownAction;

    private CardLayout cardLayout;

    private static final String APPLICATION_TITLE = "Now You're Thinking...";
    private static final int SCORE_FONT_SIZE = 18;
    private static String mainMenuTag = "mainMenu";
    private static String gameScreenTag = "gameScreen";

    private static Object NORMAL_MAZE_TYPE = "Normal";
    private static Object PORTAL_MANIA_MAZE_TYPE = "Portal Mania";
    private static Object[] mazeTypes = { NORMAL_MAZE_TYPE, PORTAL_MANIA_MAZE_TYPE };
    
    private CustomGameDialog customGameDialog = new CustomGameDialog(this, MainFrame.mazeTypes);
    
    private JPanel gameScreenPanel;
    private JPanel mazePanel;
    private MazeComponent mazeComponent;
    private MazeGameModel mazeGameModel;
    private JLabel scoreLabel;

    private MazeGenerationArgs mazeGenerationArgs;

    private BufferedImage upArrow;
    private BufferedImage rightArrow;
    private BufferedImage downArrow;
    private BufferedImage leftArrow;

    /**
     * Constructs a new MainFrame.
     */
    public MainFrame()
    {
        super(MainFrame.APPLICATION_TITLE);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.initImages();
        this.initActions();
        this.initUI();
    }

    /**
     * Initialise all Action objects used by this MainFrame.
     */
    private void initActions()
    {
        this.saveAction = new AbstractAction("Save")
        {
            @Override
            public void actionPerformed(ActionEvent e)
            {
                JFileChooser fileChooser = MainFrame.this.getFileChooser();
                int chooserResult = fileChooser.showSaveDialog(MainFrame.this);
                if (chooserResult != JFileChooser.APPROVE_OPTION)
                {
                    return;
                }
                File file = fileChooser.getSelectedFile();
                String fileNameWithExtension = file.getAbsolutePath();
                if (!fileNameWithExtension.toLowerCase().endsWith(".maze"))
                {
                    fileNameWithExtension += ".maze";
                }
                file = new File(fileNameWithExtension);
                FileOutputStream fileStream;
                ObjectOutputStream stream;
                try
                {
                    fileStream = new FileOutputStream(file);
                }
                catch (FileNotFoundException e1)
                {
                    e1.printStackTrace();
                    JOptionPane.showMessageDialog(MainFrame.this, "There was an error saving to the chosen file: " + e1.getLocalizedMessage());
                    return;
                }
                try
                {
                    stream = new ObjectOutputStream(fileStream);                    
                }
                catch (IOException e1)
                {
                    e1.printStackTrace();
                    try
                    {
                        fileStream.close();
                    }
                    catch (IOException e2)
                    {
                        e2.printStackTrace();
                        //There was an error closing the file. There's not much we can do.
                    }
                    JOptionPane.showMessageDialog(MainFrame.this, "There was an error saving to the chosen file. " + e1.getLocalizedMessage());
                    return;
                }
                try
                {
                    stream.writeObject(MainFrame.this.mazeGameModel);
                    stream.close();
                }
                catch (IOException e1)
                {
                    e1.printStackTrace();
                    JOptionPane.showMessageDialog(MainFrame.this, "There was an error saving to the chosen file. " + e1.getLocalizedMessage());
                    return;
                }
            }
        };
        this.loadAction = new AbstractAction("Load")
        {
            @Override
            public void actionPerformed(ActionEvent e)
            {
                JFileChooser fileChooser = MainFrame.this.getFileChooser();
                int chooserResult = fileChooser.showOpenDialog(MainFrame.this);
                if (chooserResult != JFileChooser.APPROVE_OPTION)
                {
                    return;
                }
                File selectedFile = fileChooser.getSelectedFile();
                FileInputStream fileStream;
                ObjectInputStream objectStream;
                String errMessage = "The file '" + selectedFile + "' could not be found.";
                try
                {
                    fileStream = new FileInputStream(selectedFile);
                }
                catch (FileNotFoundException e1)
                {
                    e1.printStackTrace();
                    JOptionPane.showMessageDialog(MainFrame.this, errMessage, "Open File", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                try
                {
                    objectStream = new ObjectInputStream(fileStream);
                }
                catch (IOException e1)
                {
                    e1.printStackTrace();
                    try
                    {
                        fileStream.close();
                    }
                    catch (IOException e2)
                    {
                        e2.printStackTrace();
                        //There was an error closing the file. There's not much we can do.
                    }
                    JOptionPane.showMessageDialog(MainFrame.this, "There was an error opening the chosen file: " + e1.getLocalizedMessage());
                    return;
                }
                MazeGameModel model;
                try
                {
                    model = (MazeGameModel)objectStream.readObject();
                }
                catch (IOException e1)
                {
                    e1.printStackTrace();
                    try
                    {
                        objectStream.close();
                    }
                    catch (IOException e2)
                    {
                        e2.printStackTrace();
                        //There was an error closing the stream. There's not much we can do.
                    }
                    JOptionPane.showMessageDialog(MainFrame.this, "There was an error opening the chosen file: " + e1.getLocalizedMessage());
                    return;
                }
                catch (ClassNotFoundException e1)
                {
                    e1.printStackTrace();
                    try
                    {
                        objectStream.close();
                    }
                    catch (IOException e2)
                    {
                        e2.printStackTrace();
                        //There was an error closing the stream. There's not much we can do.
                    }
                    JOptionPane.showMessageDialog(MainFrame.this, "There was an error opening the chosen file: " + e1.getLocalizedMessage());
                    return;
                }
                try
                {
                    objectStream.close();
                }
                catch (IOException e1)
                {
                    e1.printStackTrace();
                    //Don't return early, since we already read a model successfully.
                }
                MainFrame.this.startMaze(model);
            }
        };
        this.quitAction = new AbstractAction("Quit")
        {
            @Override
            public void actionPerformed(ActionEvent e)
            {
                System.exit(0);
            }
        };
        this.showAboutAction = new AbstractAction("About")
        {
            @Override
            public void actionPerformed(ActionEvent e)
            {
                BufferedImage playerImage = Util.getImageResource("/images/player.png");
                new AboutDialog(MainFrame.this, MainFrame.APPLICATION_TITLE, new ImageIcon(playerImage));
            }
        };
        this.startEasyGameAction = new AbstractAction("Easy")
        {
            @Override
            public void actionPerformed(ActionEvent e)
            {
                MainFrame.this.mazeGenerationArgs =
                        new MazeGenerationArgs(MainFrame.NORMAL_MAZE_TYPE, 8, 8, true, 0.05);
                MainFrame.this.startNewMaze();
            }
        };
        this.startMediumGameAction = new AbstractAction("Medium")
        {
            @Override
            public void actionPerformed(ActionEvent e)
            {
                MainFrame.this.mazeGenerationArgs =
                        new MazeGenerationArgs(MainFrame.NORMAL_MAZE_TYPE, 16, 16, true, 0.05);
                MainFrame.this.startNewMaze();
            }
        };
        this.startHardGameAction = new AbstractAction("Hard")
        {
            @Override
            public void actionPerformed(ActionEvent e)
            {
                MainFrame.this.mazeGenerationArgs =
                        new MazeGenerationArgs(MainFrame.NORMAL_MAZE_TYPE, 32, 32, true, 0.05);
                MainFrame.this.startNewMaze();
            }
        };
        this.startCustomGameAction = new AbstractAction("Custom")
        {
            @Override
            public void actionPerformed(ActionEvent e)
            {
                boolean accepted = MainFrame.this.customGameDialog.showDialog();
                if (accepted)
                {
                    MainFrame.this.mazeGenerationArgs = customGameDialog.getMazeGenerationArgs();
                    MainFrame.this.startNewMaze();
                }
            }
        };
        this.regenerateAction = new AbstractAction("New Maze") {
            @Override
            public void actionPerformed(ActionEvent e)
            {
                MainFrame.this.startNewMaze();
            }
        };
        this.showMainMenuAction = new AbstractAction("Main Menu")
        {
            @Override
            public void actionPerformed(ActionEvent e)
            {
                MainFrame.this.showMainMenu();
            }
        };
        this.showGameScreenAction = new AbstractAction("Continue")
        {
            @Override
            public void actionPerformed(ActionEvent e)
            {
                MainFrame.this.showGameScreen();
            }
        };
        this.restartAction = new AbstractAction("Restart")
        {
            @Override
            public void actionPerformed(ActionEvent e)
            {
                if (MainFrame.this.mazeGameModel != null)
                {
                    MainFrame.this.mazeGameModel.restart();
                }
            }
        };
        this.movePlayerLeftAction = new AbstractAction("A")
        {
            @Override
            public void actionPerformed(ActionEvent e)
            {
                if (MainFrame.this.mazeGameModel.canMovePlayer(Direction.LEFT))
                {
                    MainFrame.this.mazeGameModel.movePlayer(Direction.LEFT);
                }
            }
        };
        this.movePlayerLeftAction.putValue(Action.LARGE_ICON_KEY, new ImageIcon(this.leftArrow));
        this.movePlayerRightAction = new AbstractAction("D")
        {
            @Override
            public void actionPerformed(ActionEvent e)
            {
                if (MainFrame.this.mazeGameModel.canMovePlayer(Direction.RIGHT))
                {
                    MainFrame.this.mazeGameModel.movePlayer(Direction.RIGHT);
                }
            }
        };
        this.movePlayerRightAction.putValue(Action.LARGE_ICON_KEY, new ImageIcon(this.rightArrow));
        this.movePlayerUpAction = new AbstractAction("W")
        {
            @Override
            public void actionPerformed(ActionEvent e)
            {
                if (MainFrame.this.mazeGameModel.canMovePlayer(Direction.UP))
                {
                    MainFrame.this.mazeGameModel.movePlayer(Direction.UP);
                }
            }
        };
        this.movePlayerUpAction.putValue(Action.LARGE_ICON_KEY, new ImageIcon(this.upArrow));        
        this.movePlayerDownAction = new AbstractAction("S")
        {
            @Override
            public void actionPerformed(ActionEvent e)
            {
                if (MainFrame.this.mazeGameModel.canMovePlayer(Direction.DOWN))
                {
                    MainFrame.this.mazeGameModel.movePlayer(Direction.DOWN);
                }   
            }
        };
        this.movePlayerDownAction.putValue(Action.LARGE_ICON_KEY, new ImageIcon(this.downArrow));
        this.saveAction.setEnabled(false);
        this.showGameScreenAction.setEnabled(false);
    }

    /**
     * Initialise user interface components.
     */
    private void initUI()
    {
        this.initMenuBar();
        this.initContentPane();
        this.showMainMenu();
        this.setSize(new Dimension(900, 700));
        this.setLocationByPlatform(true);
    }

    /**
     * Initialise the application's menu bar.
     */
    private void initMenuBar()
    {
        JMenu fileMenu = new JMenu("File");
        JMenu newMenu = new JMenu("New Maze");
        JMenuItem easyItem = new JMenuItem(this.startEasyGameAction);
        JMenuItem mediumItem = new JMenuItem(this.startMediumGameAction);
        JMenuItem hardItem = new JMenuItem(this.startHardGameAction);
        JMenuItem customItem = new JMenuItem(this.startCustomGameAction);
        JMenuItem saveItem = new JMenuItem(this.saveAction);
        saveItem.setText(saveItem.getText() + "...");
        JMenuItem loadItem = new JMenuItem(this.loadAction);
        loadItem.setText(loadItem.getText() + "...");
        JMenuItem quitItem = new JMenuItem(this.quitAction);

        JMenu viewMenu = new JMenu("View");
        JMenuItem mainMenuItem = new JMenuItem(this.showMainMenuAction);
        JMenuItem gameScreenItem = new JMenuItem(this.showGameScreenAction);
        gameScreenItem.setText("Current Maze");
        
        JMenu helpMenu = new JMenu("Help");
        JMenuItem aboutItem = new JMenuItem(this.showAboutAction);

        JMenuBar menuBar = new JMenuBar();

        menuBar.add(fileMenu);
        fileMenu.add(newMenu);
        newMenu.add(easyItem);
        newMenu.add(mediumItem);
        newMenu.add(hardItem);
        newMenu.add(customItem);
        fileMenu.add(saveItem);
        fileMenu.add(loadItem);
        fileMenu.add(quitItem);

        menuBar.add(viewMenu);
        viewMenu.add(mainMenuItem);
        viewMenu.add(gameScreenItem);
        
        menuBar.add(helpMenu);
        helpMenu.add(aboutItem);

        this.setJMenuBar(menuBar);

        fileMenu.setMnemonic(KeyEvent.VK_F);
        helpMenu.setMnemonic(KeyEvent.VK_H);

        saveItem.setMnemonic(KeyEvent.VK_S);
        loadItem.setMnemonic(KeyEvent.VK_L);
        quitItem.setMnemonic(KeyEvent.VK_Q);
        aboutItem.setMnemonic(KeyEvent.VK_A);

        saveItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S,
                InputEvent.CTRL_DOWN_MASK));
        loadItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_L,
                InputEvent.CTRL_DOWN_MASK));
        quitItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Q,
                InputEvent.CTRL_DOWN_MASK));
    }

    /**
     * Initialise the default content pane with a main menu panel and a game screen panel.
     * A card layout it used to swap between the panels.
     */
    private void initContentPane()
    {
        this.cardLayout = new CardLayout();
        this.setLayout(cardLayout);

        JPanel mainMenuPanel = this.createMainMenuPanel();
        JScrollPane mainMenuScrollPane = new JScrollPane(mainMenuPanel);
        mainMenuScrollPane.setBorder(null);

        JPanel gamePanel = createGameScreenPanel();
        
        this.add(mainMenuScrollPane, MainFrame.mainMenuTag);
        this.add(gamePanel, MainFrame.gameScreenTag);
        
    }
    
    /**
     * Create the main menu panel. It contains a quick start section, a custom game
     * section, a load button and a quit button.
     * 
     * @return the created main menu panel
     */
    private JPanel createMainMenuPanel()
    {
        JPanel mainMenuPanel = new JPanel();
        mainMenuPanel.setLayout(new GridBagLayout());
        mainMenuPanel.setBackground(Color.WHITE);

        GridBagConstraints cons = new GridBagConstraints();
        cons.gridwidth = GridBagConstraints.REMAINDER;
        
        JLabel title =
                new JLabel("<html><h1>" + MainFrame.APPLICATION_TITLE + "</h1><html>");

        JButton continueButton = new JButton(this.showGameScreenAction);
        JButton easyGameButton = new JButton(this.startEasyGameAction);
        JButton mediumGameButton = new JButton(this.startMediumGameAction);
        JButton hardGameButton = new JButton(this.startHardGameAction);
        JButton customGameButton = new JButton(this.startCustomGameAction);
        JButton loadButton = new JButton(this.loadAction);

        JButton[] buttons = { continueButton, easyGameButton, mediumGameButton,
                hardGameButton, customGameButton, loadButton };

        Dimension buttonSize = new Dimension(200, 40);
        for (JButton button : buttons)
        {
            button.setPreferredSize(buttonSize);
        }
        
        mainMenuPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        mainMenuPanel.add(title, cons);
        mainMenuPanel.add(Box.createVerticalStrut(20), cons);
        for (JButton button : buttons)
        {
            if (button != buttons[0])
            {
                mainMenuPanel.add(Box.createVerticalStrut(5), cons);
            }
            mainMenuPanel.add(button, cons);
        }
        return mainMenuPanel;
    }
    
    /**
     * Create the game screen panel. It contains a maze component, a button to return
     * to the main menu, and displays the current score.
     * 
     * This method also initialises the mazePanel and mazeComponent fields.
     * 
     * @return the created game screen panel
     */
    private JPanel createGameScreenPanel()
    {
        this.gameScreenPanel = new JPanel();
        gameScreenPanel.setLayout(new BorderLayout());

        JPanel westPanel = new JPanel();
        westPanel.setLayout(new BoxLayout(westPanel, BoxLayout.Y_AXIS));
        westPanel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(Color.GRAY),
                        BorderFactory.createEmptyBorder(5, 5, 5, 5)));

        JButton mainMenuButton = new JButton(this.showMainMenuAction);
        JButton restartButton = new JButton(this.restartAction);     
        JButton regenerateButton = new JButton(this.regenerateAction);
        JButton buttons[] = { mainMenuButton, restartButton, regenerateButton };
        Dimension buttonSize = new Dimension(200, 40);
        for (JButton button : buttons)
        {
            button.setAlignmentX(Component.CENTER_ALIGNMENT);
            button.setMinimumSize(buttonSize);
            button.setPreferredSize(buttonSize);
            button.setMaximumSize(buttonSize);            
        }
        
        this.scoreLabel = new JLabel();
        this.scoreLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        Font defaultFont = this.scoreLabel.getFont();
        this.scoreLabel.setFont(new Font(defaultFont.getName(),defaultFont.getStyle(), SCORE_FONT_SIZE));
        JButton moveLeft  = new JButton(this.movePlayerLeftAction);
        JButton moveRight = new JButton(this.movePlayerRightAction);
        JButton moveUp    = new JButton(this.movePlayerUpAction);
        JButton moveDown  = new JButton(this.movePlayerDownAction);
        moveLeft.setContentAreaFilled(false);
        moveRight.setContentAreaFilled(false);
        moveUp.setContentAreaFilled(false);
        moveDown.setContentAreaFilled(false);
        JLabel  playerPicture = new JLabel(new ImageIcon(Util.getImageResource("/images/player.png")));
        
        // Text on the inside of the arrow icon.
        moveLeft.setHorizontalTextPosition(SwingConstants.RIGHT);
        moveRight.setHorizontalTextPosition(SwingConstants.LEFT);
        moveUp.setVerticalTextPosition(SwingConstants.BOTTOM);
        moveDown.setVerticalTextPosition(SwingConstants.TOP);
        moveUp.setHorizontalTextPosition(SwingConstants.CENTER);
        moveDown.setHorizontalTextPosition(SwingConstants.CENTER);
        
        JComponent[] gridList = {moveUp, moveLeft, playerPicture, moveRight, moveDown};
        
        JPanel movementKeys = new JPanel();
        movementKeys.setLayout(new GridLayout(0, 3));
        
        for (int i = 0, j = 0; i < 9; i++) 
        {
             if (i % 2 == 0 && i != 4)
             {
                 movementKeys.add(new Component(){});
             }
             else
             {
                 movementKeys.add(gridList[j++]);
             }
             // Make the keys square
             Component comp = movementKeys.getComponent(i);
             Dimension size = comp.getMinimumSize();
             size.width = Math.max(size.width, size.height);
             size.height = Math.max(size.width, size.height);
             comp.setMinimumSize(size);
             comp.setPreferredSize(size);
        }
        // Make the movementKeys a fixed size
        movementKeys.setMaximumSize(movementKeys.getMinimumSize());

        westPanel.add(mainMenuButton);
        westPanel.add(Box.createVerticalStrut(5));
        westPanel.add(restartButton);
        westPanel.add(Box.createVerticalStrut(5));
        westPanel.add(regenerateButton);
        westPanel.add(Box.createVerticalStrut(5));
        westPanel.add(movementKeys);
        westPanel.add(Box.createVerticalStrut(5));
        westPanel.add(this.scoreLabel);
        
        // Only allow the maze to have keyboard focus.
        gameScreenPanel.setFocusable(true);
        mainMenuButton.setFocusable(false);
        restartButton.setFocusable(false);
        for (JComponent gridBox: gridList)
        {
            gridBox.setFocusable(false);
        }
        
        InputMap im = new InputMap();
        ActionMap am = new ActionMap();
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, 0), "Left");
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_A, 0), "Left");
        am.put("Left", movePlayerLeftAction);
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, 0), "Right");
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_D, 0), "Right");
        am.put("Right", movePlayerRightAction);
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_UP, 0), "Up");
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_W, 0), "Up");
        am.put("Up", movePlayerUpAction);
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0), "Down");
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_S, 0), "Down");
        am.put("Down", movePlayerDownAction);
        
        gameScreenPanel.setActionMap(am);
        gameScreenPanel.setInputMap(JComponent.WHEN_FOCUSED, im);
        
        this.mazeComponent = new MazeComponent(new BitmapMazePainter());
        this.mazeComponent.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                        BorderFactory.createLineBorder(new Color(230, 230, 230), 4)));
        this.mazePanel = new JPanel();
        this.mazePanel.setBackground(new Color(250, 250, 250));
        this.mazePanel.setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 2));
        this.mazePanel.add(this.mazeComponent);
        gameScreenPanel.add(westPanel, BorderLayout.WEST);
        gameScreenPanel.add(mazePanel, BorderLayout.CENTER);
        return gameScreenPanel;
    }
    
    /**
     * Initialise images used by this MainFrame.
     */
    private void initImages()
    {
        this.upArrow = Util.getImageResource("/images/upArrow.png");
        this.rightArrow = Util.getImageResource("/images/rightArrow.png");
        this.downArrow = Util.getImageResource("/images/downArrow.png");
        this.leftArrow = Util.getImageResource("/images/leftArrow.png");
    }

    /**
     * Display the main menu.
     */
    private void showMainMenu()
    {
        this.showPage(MainFrame.mainMenuTag);
    }

    /**
     * Display the game screen.
     */
    private void showGameScreen()
    {
        this.showPage(MainFrame.gameScreenTag);
    }

    /**
     * Shows the page with the given tag. For example, mainMenuTag to show the
     * main menu.
     * 
     * @param tag
     *            mainMenuTag or gameScreenTag
     */
    private void showPage(String tag)
    {
        this.cardLayout.show(this.getContentPane(), tag);
        gameScreenPanel.requestFocusInWindow();        
    }

    /**
     * Generates a maze using the current value of this.mazeGenerationArgs.
     */
    private void startNewMaze()
    {
        MazeGenerationArgs args = this.mazeGenerationArgs;
        Maze maze;
        if (args.getMazeType() == MainFrame.NORMAL_MAZE_TYPE)
        {
            maze = new PrimsMazeGenerator().generateMaze(args.getWidth(), args.getHeight(), args.getPortalProbability());
        }
        else if (args.getMazeType() == MainFrame.PORTAL_MANIA_MAZE_TYPE)
        {
            maze = PortalsOnlyMazeGenerator.generateMaze(args.getWidth(), args.getHeight());
        }
        else
        {
            throw new IllegalArgumentException("Unknown maze type");
        }
        if (args.getGenerateTreasure())
        {
            TreasureGenerator.generateTreasure(maze);
        }
        MazeGameModel model = new DefaultMazeGameModel(maze);
        this.startMaze(model);
    }

    /**
     * Start a maze using the specified MazeGameModel.
     * 
     * @param model
     *            the model containing the maze
     */
    private void startMaze(MazeGameModel model)
    {
        this.mazeGameModel = model;
        this.mazeComponent.setModel(this.mazeGameModel);
        Dimension preferredSize = this.mazeComponent.getPreferredSize();
        this.mazePanel.setLayout(new AspectRatioLayout(preferredSize.width, preferredSize.height, false));
        this.validate();
        this.saveAction.setEnabled(true);
        this.showGameScreenAction.setEnabled(true);
        this.showGameScreen();   
        model.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e)
            {
                MainFrame.this.updateScore();
                MainFrame.this.notification();
            }
        });
        this.updateScore();
        this.notification();
    }
    
    /**
     * Update the displayed score.
     */
    private void updateScore() {
        String score = Integer.toString(this.mazeGameModel.getScore());
        this.scoreLabel.setText("Score: " + score + " / " + this.mazeGameModel.getTotalScore());
    }   
    
    /**
     * Displays a notification if the player has finished the maze.
     */
    private void notification()
    {
        if (this.mazeGameModel.isPlayerAtFinish())
        {
            String message;
            if (this.mazeGameModel.getTotalScore() != this.mazeGameModel
                    .getScore())
                message = "You have finished the maze!... but missed some treasure along the way. What would you like to do?";
            else
                message = "Congratulations, you have finished the maze and obtained all the treasure!";

            Action[] actions = new Action[]
            {
                this.showGameScreenAction,
                this.showMainMenuAction,
                this.restartAction,
                this.regenerateAction
            };
            Object[] options = new Object[actions.length];
            for (int i = 0; i < options.length; i++)
            {
                options[i] = actions[i].getValue(Action.NAME);
            }
            JOptionPane optionPane = new JOptionPane(message,
                    JOptionPane.DEFAULT_OPTION, JOptionPane.DEFAULT_OPTION,
                    null, options, null);
            optionPane.createDialog(this, "You win!").setVisible(true);
            Object result = optionPane.getValue();
            for (int i = 0; i < options.length; i++)
            {
                if (options[i].equals(result))
                {
                    ActionEvent e = new ActionEvent(this, ActionEvent.ACTION_PERFORMED, null);
                    actions[i].actionPerformed(e);
                    break;
                }
            }
        }
    }
    
    /**
     * Get a JFileChooser used to save and load maze files.
     * 
     * @return a JFileChooser
     */
    private JFileChooser getFileChooser()
    {
        File currentDirectory = new File(System.getProperty("user.dir"));
        JFileChooser chooser = new JFileChooser(currentDirectory);
        chooser.setFileFilter(new FileNameExtensionFilter("Maze", "maze"));
        return chooser;
    }

    /**
     * Entry point that creates the Event Dispatch thread and shows a new
     * MainFrame.
     * 
     * @param args
     *            command line args - unused
     */
    public static void main(String[] args)
    {
        SwingUtilities.invokeLater(new Runnable()
        {
            @Override
            public void run()
            {
                new MainFrame().setVisible(true);
            }
        });
    }
}
