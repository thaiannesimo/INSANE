/*
* INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.insane.dees.ufmg.br
 * 
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU General Public License
 * as published by the Free Software Foundation; either version 2
 * of the License, or any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program; if not, write to the Free Software
 * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
 */

package br.ufmg.dees.insane.commons.view;

import br.ufmg.dees.insane.commons.CmdCheckBoxMenu;
import br.ufmg.dees.insane.commons.CmdMenu;
import br.ufmg.dees.insane.commons.InsaneConstants;
import br.ufmg.dees.insane.commons.InsaneProperties;
import br.ufmg.dees.insane.commons.command.AboutCommand;
import br.ufmg.dees.insane.commons.command.BugReportCommand;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.HelpTopicsCommand;
import br.ufmg.dees.insane.commons.command.RedoCommand;
import br.ufmg.dees.insane.commons.command.SetToEnglishCommand;
import br.ufmg.dees.insane.commons.command.SetToPortugueseCommand;
import br.ufmg.dees.insane.commons.command.ShowConsoleCommand;
import br.ufmg.dees.insane.commons.command.UndoCommand;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Frame;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.Locale;
import java.util.ResourceBundle;

import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JDesktopPane;
import javax.swing.JFrame;
import javax.swing.JInternalFrame;
import javax.swing.JMenu;
import javax.swing.JToolBar;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.ToolTipManager;
import javax.swing.WindowConstants;

/**
 * This class makes an Interface for INSANE.
 * 
 * @author Fonseca, Flavio & Vilela, Carlos Henrique Belem & Pitangueira, Roque & Penna, Samuel.
 * @since April 2007
 */
public class InsaneInterface extends Interface {

  private static final long serialVersionUID = 1L;
  private ImportSettings importSettings;
  private boolean isSolved = false;
  private int printStepIncr = 1;
  private static String path = "";
  private static String meshName = "";
  private static InsaneDesktopPane desktopPane = new InsaneDesktopPane();

  // Commands
  private final Command englishCmd = new SetToEnglishCommand(this);
  private final Command portugueseCmd = new SetToPortugueseCommand(this);
  private final Command showConsoleCmd = new ShowConsoleCommand(this);
  private final Command helpTopicsCmd = new HelpTopicsCommand(this);
  private final Command bugReportCmd = new BugReportCommand(this);
  private final Command aboutCmd = new AboutCommand(this);
  private final UndoCommand cmdUndo = new UndoCommand(this);
  private final RedoCommand cmdRedo = new RedoCommand(this);

  // Menus
  private final JMenu menuFile = new JMenu("File");
  private final JMenu menuOpen = new JMenu("Open");
  private final JMenu menuResults = new JMenu("Open Results");
  private final CmdMenu itemNew = new CmdMenu("New",
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/New16.gif")));
  private final CmdMenu itemOpen = new CmdMenu("Open...");
  private final CmdMenu itemOpenGeometry = new CmdMenu("Geometry");
  private final CmdMenu itemOpenMesh = new CmdMenu("Mesh");
  private final CmdMenu itemOpenAttributes = new CmdMenu("Attributes");
  private final CmdMenu itemOpenJoglResults = new CmdMenu("JOGL Results");
  private final CmdMenu itemOpenLinearAnalysisResults = new CmdMenu("Linear Analysis");
  private final CmdMenu itemOpenNonLinearAnalysisResults = new CmdMenu("Non-Linear Analysis");
  private final CmdMenu itemOpenInfluenceLine = new CmdMenu("Influence Line");
  private final CmdMenu itemOpenModalAnalysisResults = new CmdMenu("Modal Analysis");
  private final CmdMenu itemSave = new CmdMenu("Save",
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Save16.gif")));
  private final CmdMenu itemSaveAs = new CmdMenu("Save as",
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Save16.gif")));
  private final JMenu menuImport = new JMenu("Import");
  private static CmdMenu itemAnsysToInsaneFiles = new CmdMenu("Ansys Files To Attributes",
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Import16.gif")));
  private static CmdMenu itemAbaqusToInsaneFiles = new CmdMenu("Abaqus Files To Attributes",
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Import16.gif")));
  private static CmdMenu itemVtkToInsaneFiles = new CmdMenu("Vtk Files To Attributes",
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Import16.gif")));
  private static CmdMenu itemMeshlessnodes = new CmdMenu("Import nodes to meshless xml",
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Import16.gif")));
  private static CmdMenu itemGmshToInsane = new CmdMenu("Import Gmsh mesh file",
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Import16.gif")));
  private static CmdMenu itemLoadPostpXMLFile = new CmdMenu("...  Postp Model XML Files");
  private final CmdMenu itemClose = new CmdMenu("Close");
  private final CmdMenu itemExit = new CmdMenu("Exit");

  // Menu Help
  private final JMenu menuHelp = new JMenu();
  private final JMenu menuLanguages = new JMenu();
  private final JMenu menuGeneralSettings = new JMenu();
  private final CmdMenu itemEnglish = new CmdMenu("English",
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/en.gif")));
  private final CmdMenu itemPortuguese = new CmdMenu("Portuguêas",
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/pt.gif")));
  private static CmdCheckBoxMenu itemShowConsole = new CmdCheckBoxMenu("Console Log");
  private final CmdMenu itemHelpTopics = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Help16.gif")));
  private final CmdMenu itemBugReport = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Bug16.gif")));
  private final CmdMenu itemAbout = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/About16.gif")));
  private boolean initialized = false;

  // INSANE tools
  private final CmdMenu toolCrossSection = new CmdMenu("Cross Section");
  private final CmdMenu toolMesh = new CmdMenu("FEM Mesh");
  private final CmdMenu toolSolverFromFile = new CmdMenu("Solver");
  private final CmdMenu toolPosFromFile = new CmdMenu("View Results");
  private final CmdMenu toolXyzPlot = new CmdMenu("XYZPlot");

  // INSANE Models
  private final CmdMenu toolLinearFrameModels = new CmdMenu("Frames");
  private final CmdMenu toolLinarPlaneModels = new CmdMenu("Predefined Model");
  private final CmdMenu toolLinearPlaneModels = new CmdMenu("Planes");
  private final CmdMenu toolLinearShellModels = new CmdMenu("Shells");
  private final CmdMenu toolLinearSolidModels = new CmdMenu("Solids");

  private final CmdMenu toolPhyNonLinearFrameModels = new CmdMenu("Frames");
  private final CmdMenu toolPhyNonLinarPlaneModels = new CmdMenu("Planes");
  private final CmdMenu toolPhyNonLinearPlateModels = new CmdMenu("Plates");
  private final CmdMenu toolPhyNonLinearShellModels = new CmdMenu("Shells");
  private final CmdMenu toolPhyNonLinearSolidModels = new CmdMenu("Solids");

  private final CmdMenu toolGeoNonLinearFrameModels = new CmdMenu("Frames");
  private final CmdMenu toolGeoNonLinarPlaneModels = new CmdMenu("Planes");
  private final CmdMenu toolGeoNonLinearPlateModels = new CmdMenu("Plates");
  private final CmdMenu toolGeoNonLinearShellModels = new CmdMenu("Shells");
  private final CmdMenu toolGeoNonLinearSolidModels = new CmdMenu("Solids");

  private final CmdMenu toolDynamicLinearFrameModels = new CmdMenu("Frames");
  private final CmdMenu toolDynamicLinarPlaneModels = new CmdMenu("Planes");
  private final CmdMenu toolDynamicLinearPlateModels = new CmdMenu("Plates");
  private final CmdMenu toolDynamicLinearShellModels = new CmdMenu("Shells");
  private final CmdMenu toolDynamicLinearSolidModels = new CmdMenu("Solids");

  // Status bar
  private final StatusBar status = new StatusBar(this);

  /**
   * The constructor method. <br>
   * Calls the init() method throwing an exception.
   * 
   * @param locale the locale for this interface
   */
  public InsaneInterface(Locale locale) {
    this.setCurrentLocale(locale);
    try {
      this.setFonts();
      init();
    } catch (Exception e) {
      e.printStackTrace();
    }
    SplashScreen.getInstance().finish();
  }

  /**
   * It's called by the constructor. <br>
   * Sets Panels, components and provides a window listener.
   * 
   * @throws Exception An Exception can be thrown
   */
  private void init() throws Exception {
    this.setFonts();
    this.setTitle("INSANE " + InsaneProperties.getVersion());
    this.setResizable(true);
    this.setSize(Toolkit.getDefaultToolkit().getScreenSize().width, Toolkit.getDefaultToolkit().getScreenSize().height);
    this.setExtendedState(Frame.MAXIMIZED_BOTH);

    this.getContentPane().setLayout(new BorderLayout());
    this.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
    this.addWindowListener(new WindowAdapter() {
      @Override
      public void windowClosing(WindowEvent e) {
        System.exit(JFrame.EXIT_ON_CLOSE);
      }
    });

    Image ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);

    this.importSettings = new ImportSettings();
    this.setJMenuBar(this.getJMenuBar());

    this.getToolPanelN().setLayout(new BoxLayout(this.getToolPanelN(), BoxLayout.LINE_AXIS));
    this.getToolPanelE().setLayout(new BoxLayout(this.getToolPanelE(), BoxLayout.LINE_AXIS));
    this.getToolPanelW().setLayout(new BoxLayout(this.getToolPanelW(), BoxLayout.LINE_AXIS));

    this.getContentPane().setLayout(new BorderLayout());
    this.getContentPane().add(this.getToolPanelN(), BorderLayout.NORTH);
    this.getContentPane().add(this.getToolPanelE(), BorderLayout.EAST);
    this.getContentPane().add(this.getToolPanelW(), BorderLayout.WEST);
    this.getContentPane().add(status, BorderLayout.SOUTH);

    initDesktopPane();
    this.getContentPane().add(this.getDesktop(), BorderLayout.CENTER);

    this.addInterfaceComponent(status);

    this.setAllLabels();

    ToolTipManager.sharedInstance().setLightWeightPopupEnabled(false);
    ToolTipManager.sharedInstance().setEnabled(true);
  }

  @Override
  public void initDesktopPane() {
    this.setDesktop(desktopPane);
    this.getDesktop().setLayout(null);
    this.getDesktop().setDragMode(JDesktopPane.OUTLINE_DRAG_MODE);
    this.getDesktop().setOpaque(true);
    this.getDesktop().removeAll();
    this.getDesktop().setBackground(Color.LIGHT_GRAY);
    this.getDesktop().repaint();
    this.getDesktop().updateUI();
    this.repaint();
  }

  /**
   * Initial desktop pane.
   */
  public void setDesktopPane() {
    Image background = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Desktop.gif"));
    desktopPane.setImage(background);
    desktopPane.setPositionX(InsaneDesktopPane.CENTRE);
    desktopPane.setPositionY(InsaneDesktopPane.CENTRE);
    this.setDesktop(desktopPane);
    this.getDesktop().setLayout(null);
    this.getDesktop().setDragMode(JDesktopPane.OUTLINE_DRAG_MODE);
    this.getDesktop().setOpaque(true);
    this.getDesktop().removeAll();
    this.getDesktop().setBackground(Color.LIGHT_GRAY);
    this.getDesktop().repaint();
    this.getDesktop().updateUI();
    this.repaint();
  }

  /**
   * Set desktop.
   */
  public void setInitialInterface() {
    desktopPane.setPositionX(InsaneDesktopPane.CENTRE);
    desktopPane.setPositionY(InsaneDesktopPane.CENTRE);

    // Makes the Menu Bar
    this.getJMenuBar().updateUI();
    this.getJMenuBar().setBackground(Color.WHITE);
    this.getJMenuBar().setForeground(Color.BLACK);
    this.getJMenuBar().removeAll();
    this.getJMenuBar().add(initMenuFile());
    this.getJMenuBar().add(initMenuHelp());

    // Updates the desktop
    this.getDesktop().removeAll();
    this.getDesktop().setBackground(Color.GRAY);
    this.getDesktop().repaint();
    this.getDesktop().updateUI();
    this.repaint();
  }

  @Override
  public void addInternalFrame(JInternalFrame intFrame) {
    if (!initialized) {
      this.initialized = true;
      desktopPane.setPositionX(InsaneDesktopPane.CENTRE);
      desktopPane.setPositionY(InsaneDesktopPane.CENTRE);
      setDesktopPane();
    }
    super.addInternalFrame(intFrame);
    ImageIcon ico = new ImageIcon(
        ((InsaneInternalInterface) intFrame).getInternalFrameIcon().getScaledInstance(16, 16, Image.SCALE_DEFAULT));
    intFrame.setFrameIcon(ico);
  }

  /**
   * getInternalFrame.
   * @param label the internal interface label's
   * @return the internal interface.
   */
  public JInternalFrame getInternalFrame(String label) {
    JInternalFrame[] intFrames = this.getDesktop().getAllFrames();
    for (int i = 0; i < intFrames.length; i++) {
      InternalInterface aux = (InternalInterface) intFrames[i];
      if (aux.getLabel().equals(label)) {
        return aux;
      }
    }
    return null;
  }

  /**
   * Returns the cmdUndo.
   * 
   * @return cmdUndo
   */
  public UndoCommand getUndoCmd() {
    return this.cmdUndo;
  }

  /**
   * Returns the cmdRedo.
   * 
   * @return cmdRedo
   */
  public RedoCommand getRedoCmd() {
    return this.cmdRedo;
  }

  /**
   * Returns the last executed command.
   * 
   * @return last executed command.
   */
  public Command getLastCommand() {
    return this.cmdUndo.getLast();
  }

  @Override
  public void addToUndo(Command cmd) {
    cmdUndo.add(cmd);
  }

  @Override
  public void addToRedo(Command cmd) {
    cmdRedo.add(cmd);
  }

  @Override
  public void nothingToRedo() {
    cmdRedo.clear();
  }

  @Override
  public void nothingToUndo() {
    cmdUndo.clear();
  }

  /**
   * Sets the Status Bar coord text.
   * 
   * @param x The first "X" coordinate.
   * @param y The second "Y" coordinate.
   * @param z The second "Z" coordinate.
   */
  public void setCoord(String x, String y, String z) {
    this.status.setCoord(x, y, z);
  }

  @Override
  public void addOutputText(String str) {
    this.status.addText(str);
  }

  /**
   * Returns the status bar.
   * 
   * @return The status bar
   */
  public StatusBar getStatusBar() {
    return this.status;
  }

  @Override
  public void addMenu(ArrayList<JMenu> menus) {
    this.getJMenuBar().setBackground(Color.WHITE);
    this.getJMenuBar().setForeground(Color.BLACK);
    this.getJMenuBar().removeAll();
    this.getJMenuBar().add(getMenuFile());
    for (JMenu menu : menus) {
      this.getJMenuBar().add(menu);
    }
    this.getJMenuBar().add(getMenuHelp());
    this.getJMenuBar().updateUI();
    this.getJMenuBar().repaint();
    this.repaint();
  }

  @Override
  public void addMenu(JMenu menu) {
    this.getJMenuBar().add(menu);
    this.getJMenuBar().repaint();
    this.repaint();
  }

  @Override
  public void addToolbar(ArrayList<JToolBar> tbs) {
    this.getToolPanelN().removeAll();
    this.getToolPanelN().setLayout(new BoxLayout(this.getToolPanelN(), BoxLayout.LINE_AXIS));
    for (JToolBar tb : tbs) {
      tb.setOrientation(SwingConstants.HORIZONTAL);
      this.getToolPanelN().add(tb);
    }
    this.getToolPanelN().updateUI();
    this.getToolPanelN().repaint();
    this.repaint();
  }

  @Override
  public void addToolbar(JToolBar tb) {
    tb.setOrientation(SwingConstants.HORIZONTAL);
    this.getToolPanelN().add(tb);
    this.repaint();
  }

  @Override
  public void addToolbar(ArrayList<JToolBar> tbs, int position) {
    if (position == InsaneConstants.TOOLBAR_NORTH) {
      this.getToolPanelN().removeAll();
      this.addToolbar(tbs);
    } else if (position == InsaneConstants.TOOLBAR_EAST) {
      this.getToolPanelE().removeAll();
      this.getToolPanelE().setLayout(new BoxLayout(this.getToolPanelE(), BoxLayout.Y_AXIS));
      for (JToolBar tb : tbs) {
        tb.setOrientation(SwingConstants.VERTICAL);
        this.getToolPanelE().add(tb);
      }
      this.getToolPanelE().updateUI();
      this.getToolPanelE().repaint();
    } else if (position == InsaneConstants.TOOLBAR_WEST) {
      this.getToolPanelW().removeAll();
      this.getToolPanelW().setLayout(new BoxLayout(this.getToolPanelW(), BoxLayout.Y_AXIS));
      for (JToolBar tb : tbs) {
        tb.setOrientation(SwingConstants.VERTICAL);
        this.getToolPanelW().add(tb);
      }
      this.getToolPanelW().updateUI();
      this.getToolPanelW().repaint();
    }
    this.repaint();
  }

  @Override
  public void addToolbar(JToolBar tb, int position) {
    if (position == InsaneConstants.TOOLBAR_NORTH) {
      this.addToolbar(tb);
    } else if (position == InsaneConstants.TOOLBAR_EAST) {
      tb.setOrientation(SwingConstants.VERTICAL);
      this.getToolPanelE().add(tb);
    } else if (position == InsaneConstants.TOOLBAR_WEST) {
      tb.setOrientation(SwingConstants.VERTICAL);
      this.getToolPanelW().add(tb);
    }
    this.repaint();
  }

  @Override
  public void setAllLabels() {

    // this.setHelp("br/ufmg/dees/insane/help/helpset.hs");

    for (InterfaceComponent ic : this.getInterfaceComponents()) {
      ic.setAllLabels(this.getCurrentLocale());
    }

    ResourceBundle bundle = ResourceBundle.getBundle("UiRichFull",
        this.getCurrentLocale());

    // Menu itens
    menuLanguages.setMnemonic(Integer.parseInt(bundle.getString("mneLanguageS")));
    menuLanguages.setText(bundle.getString("mLanguageS"));

    menuGeneralSettings.setText("General Settings");

    menuFile.setText(bundle.getString("mFile"));
    menuOpen.setText(bundle.getString("mOpen"));
    menuResults.setText(bundle.getString("itmResults"));
    menuImport.setText(bundle.getString("mImport"));
    itemNew.setText(bundle.getString("itmNew"));
    itemOpen.setText(bundle.getString("itmOpen"));
    itemOpenGeometry.setText(bundle.getString("itmOpenGeometry"));
    itemOpenMesh.setText(bundle.getString("itmOpenMesh"));
    itemOpenAttributes.setText(bundle.getString("itmOpenAttributes"));
    itemSave.setText(bundle.getString("itmSave"));
    itemSaveAs.setText(bundle.getString("itmSaveAs"));
    itemAnsysToInsaneFiles.setText(bundle.getString("itemAnsysToInsaneFiles"));
    //itemAbaqusToInsaneFiles.setText(bundle.getString("itemAbaqusToInsaneFiles"));
    itemVtkToInsaneFiles.setText(bundle.getString("itemVtkToInsaneFiles"));
    itemMeshlessnodes.setText(bundle.getString("itemMeshlessnodes"));
    itemLoadPostpXMLFile.setText(bundle.getString("itmLoadPostpXMLFiles"));
    itemOpenLinearAnalysisResults.setText(bundle.getString("itmOpenLinearAnalysisResults"));
    itemOpenNonLinearAnalysisResults.setText(bundle.getString("itmOpenNonLinearAnalysisResults"));
    itemOpenModalAnalysisResults.setText(bundle.getString("itmOpenModalAnalysisResults"));
    itemOpenInfluenceLine.setText(bundle.getString("itmOpenInfluenceLine"));
    itemClose.setText(bundle.getString("itmClose"));
    itemExit.setText(bundle.getString("itmExits"));
    menuHelp.setMnemonic(Integer.parseInt(bundle.getString("mneHelp")));
    menuHelp.setText(bundle.getString("mHelp"));
    itemHelpTopics.setMnemonic(Integer.parseInt(bundle.getString("mneHelpTopics")));
    itemHelpTopics.setText(bundle.getString("mHelpTopics"));
    itemBugReport.setMnemonic(Integer.parseInt(bundle.getString("mneBugReport")));
    itemBugReport.setText(bundle.getString("mBugReport"));
    itemAbout.setMnemonic(Integer.parseInt(bundle.getString("mneAbout")));
    itemAbout.setText(bundle.getString("mAbout"));

    this.repaint();
  }

  /**
   * Makes the Help menu with its components.
   * 
   * @return The Help menu
   */
  private JMenu initMenuFile() {
    menuFile.removeAll();

    menuFile.add(itemNew);
    menuFile.addActionListener(this);
    menuFile.setMnemonic(KeyEvent.VK_F);

    itemNew.removeListeners();
    itemNew.addActionListener(this);
    itemNew.setMnemonic(KeyEvent.VK_N);

    // Setting menu Open
    menuOpen.add(itemOpen);
    itemOpen.removeListeners();
    itemOpen.addActionListener(this);
    itemOpen.setMnemonic(KeyEvent.VK_O);

    menuOpen.add(itemOpenGeometry);
    itemOpenGeometry.removeListeners();
    itemOpenGeometry.addActionListener(this);
    itemOpenGeometry.setMnemonic(KeyEvent.VK_G);

    menuOpen.add(itemOpenMesh);
    itemOpenMesh.removeListeners();
    itemOpenMesh.addActionListener(this);
    itemOpenMesh.setMnemonic(KeyEvent.VK_M);

    menuOpen.add(itemOpenAttributes);
    itemOpenAttributes.removeListeners();
    itemOpenAttributes.addActionListener(this);
    itemOpenAttributes.setMnemonic(KeyEvent.VK_A);

    menuOpen.add(itemOpenJoglResults);
    itemOpenJoglResults.removeListeners();
    itemOpenJoglResults.addActionListener(this);
    itemOpenJoglResults.setMnemonic(KeyEvent.VK_R);

    menuFile.add(menuOpen);
    menuOpen.addActionListener(this);
    menuOpen.setMnemonic(KeyEvent.VK_O);

    menuFile.add(itemSave);
    itemSave.removeListeners();
    itemSave.addActionListener(this);
    itemSave.setMnemonic(KeyEvent.VK_S);

    menuFile.add(itemSaveAs);
    itemSaveAs.removeListeners();
    itemSaveAs.addActionListener(this);
    itemSaveAs.setMnemonic(KeyEvent.VK_A);

    menuFile.addSeparator();

    menuImport.removeAll();

    menuImport.add(itemAnsysToInsaneFiles);
    itemAnsysToInsaneFiles.removeListeners();
    itemAnsysToInsaneFiles.addActionListener(this);
    itemAnsysToInsaneFiles.setMnemonic(KeyEvent.VK_A);

    menuImport.add(itemAbaqusToInsaneFiles);
    itemAbaqusToInsaneFiles.removeListeners();
    itemAbaqusToInsaneFiles.addActionListener(this);
    itemAbaqusToInsaneFiles.setMnemonic(KeyEvent.VK_A);
    
    menuImport.add(itemVtkToInsaneFiles);
    itemVtkToInsaneFiles.removeListeners();
    itemVtkToInsaneFiles.addActionListener(this);
    itemVtkToInsaneFiles.setMnemonic(KeyEvent.VK_A);

    menuImport.add(itemMeshlessnodes);
    itemMeshlessnodes.removeListeners();
    itemMeshlessnodes.addActionListener(this);
    
    menuImport.add(itemGmshToInsane);
    itemGmshToInsane.removeListeners();
    itemGmshToInsane.addActionListener(this);

    menuResults.add(itemLoadPostpXMLFile);
    itemLoadPostpXMLFile.removeListeners();
    itemLoadPostpXMLFile.addActionListener(this);
    itemLoadPostpXMLFile.setMnemonic(KeyEvent.VK_X);

    menuResults.add(itemOpenLinearAnalysisResults);
    itemOpenLinearAnalysisResults.removeListeners();
    itemOpenLinearAnalysisResults.addActionListener(this);
    itemOpenLinearAnalysisResults.setMnemonic(KeyEvent.VK_L);

    menuResults.add(itemOpenInfluenceLine);
    itemOpenInfluenceLine.removeListeners();
    itemOpenInfluenceLine.addActionListener(this);
    itemOpenInfluenceLine.setMnemonic(KeyEvent.VK_I);

    menuResults.add(itemOpenModalAnalysisResults);
    itemOpenModalAnalysisResults.removeListeners();
    itemOpenModalAnalysisResults.addActionListener(this);
    itemOpenModalAnalysisResults.setMnemonic(KeyEvent.VK_O);

    menuResults.add(itemOpenNonLinearAnalysisResults);
    itemOpenNonLinearAnalysisResults.removeListeners();
    itemOpenNonLinearAnalysisResults.addActionListener(this);
    itemOpenNonLinearAnalysisResults.setMnemonic(KeyEvent.VK_N);

    menuOpen.add(menuResults);
    menuResults.addActionListener(this);
    menuResults.setMnemonic(KeyEvent.VK_R);

    menuFile.add(menuImport);
    menuImport.addActionListener(this);
    menuImport.setMnemonic(KeyEvent.VK_I);

    menuFile.addSeparator();

    menuFile.add(itemClose);
    itemClose.removeListeners();
    itemClose.addActionListener(this);
    itemClose.setMnemonic(KeyEvent.VK_C);

    menuFile.addSeparator();

    menuFile.add(itemExit);
    itemExit.removeListeners();
    itemExit.addActionListener(this);
    itemExit.setMnemonic(KeyEvent.VK_E);

    return menuFile;
  }

  /**
   * Makes the Help menu with its components.
   * 
   * @return The Help menu
   */
  private JMenu initMenuHelp() {

    menuHelp.removeAll();

    menuHelp.add(itemHelpTopics);
    itemHelpTopics.setCommand(helpTopicsCmd);
    itemHelpTopics.addActionListener(this);
    itemHelpTopics.setAccelerator(KeyStroke.getKeyStroke("F1"));

    menuHelp.addSeparator();

    itemEnglish.setCommand(englishCmd);
    itemEnglish.addActionListener(this);
    itemEnglish.setMnemonic(KeyEvent.VK_E);
    menuLanguages.add(itemEnglish);

    itemPortuguese.setCommand(portugueseCmd);
    itemPortuguese.addActionListener(this);
    itemPortuguese.setMnemonic(KeyEvent.VK_P);
    menuLanguages.add(itemPortuguese);

    menuHelp.add(menuLanguages);

    menuHelp.addSeparator();

    itemShowConsole.setCommand(showConsoleCmd);
    itemShowConsole.addActionListener(this);
    itemShowConsole.setMnemonic(KeyEvent.VK_C);
    menuGeneralSettings.add(itemShowConsole);
    menuHelp.add(menuGeneralSettings);

    menuHelp.addSeparator();

    menuHelp.add(itemBugReport);
    itemBugReport.setCommand(bugReportCmd);
    itemBugReport.addActionListener(this);

    menuHelp.add(itemAbout);
    itemAbout.setCommand(aboutCmd);
    itemAbout.addActionListener(this);

    return menuHelp;
  }

  /**
   * Returns the Help menu.
   * 
   * @return the Help menu
   */
  private JMenu getMenuHelp() {
    return menuHelp;
  }

  /**
   * Returns the File menu.
   * 
   * @return the File menu
   */
  public JMenu getMenuFile() {
    return menuFile;
  }

  /**
   * Returns the Open menu.
   * 
   * @return the Open menu
   */
  public JMenu getMenuOpen() {
    return menuOpen;
  }

  /**
   * Returns the itemClose CmdMenu.
   * 
   * @return the itemClose CmdMenu
   */
  public CmdMenu getItemClose() {
    return itemClose;
  }

  /**
   * Returns the itemExit CmdMenu.
   * 
   * @return the itemExit CmdMenu
   */
  public CmdMenu getItemExit() {
    return itemExit;
  }

  /**
   * Returns the itemNew CmdMenu.
   * 
   * @return the itemNew CmdMenu
   */
  public CmdMenu getItemNew() {
    return itemNew;
  }

  /**
   * Returns the itemNew CmdMenu.
   * 
   * @return the itemNew CmdMenu
   */
  public CmdMenu getItemOpenGeometry() {
    return itemOpenGeometry;
  }

  /**
   * Returns the itemOpenMesh CmdMenu.
   * 
   * @return the itemOpenMesh CmdMenu
   */
  public CmdMenu getItemOpenMesh() {
    return itemOpenMesh;
  }

  /**
   * Returns the itemOpenAttributes CmdMenu.
   * 
   * @return the itemOpenAttributes CmdMenu
   */
  public CmdMenu getItemOpenAttributes() {
    return itemOpenAttributes;
  }

  /**
   * Returns the itemSave CmdMenu.
   * 
   * @return the itemSave CmdMenu
   */
  public CmdMenu getItemSave() {
    return itemSave;
  }

  /**
   * Returns the itemSaveAs CmdMenu.
   * 
   * @return the itemSaveAs CmdMenu
   */
  public CmdMenu getItemSaveAs() {
    return itemSaveAs;
  }

  /**
   * Returns itemLoadPostpXMLFile.
   * 
   * @return itemLoadPostpXMLFile
   */
  public CmdMenu getItemLoadPostpXmlFile() {
    return itemLoadPostpXMLFile;
  }

  /**
   * Sets itemLoadPostpXMLFile.
   * 
   * @param itemLoadPostpXmlFile itemLoadPostpXMLFile
   */
  public void setItemLoadPostpXmlFile(CmdMenu itemLoadPostpXmlFile) {
    InsaneInterface.itemLoadPostpXMLFile = itemLoadPostpXmlFile;
  }

  /**
   * The method return the importSettings.
   * 
   * @return the importSettings.
   */
  public ImportSettings getImportSettings() {
    return importSettings;
  }

  /**
   * Set the importSettings to importSettings.
   * 
   * @param importSettings the importSettings to set
   */
  public void setImportSettings(ImportSettings importSettings) {
    this.importSettings = importSettings;
  }

  /**
   * The method return the isSolved.
   * 
   * @return the isSolved
   */
  public boolean isSolved() {
    return isSolved;
  }

  /**
   * The method sets the boolean.
   * 
   * @param isSolved the isSolved to set
   */
  public void setSolved(boolean isSolved) {
    this.isSolved = isSolved;
  }

  /**
   * Returns the path.
   * @return the path
   */
  public String getPath() {
    return path;
  }

  /**
   * Sets the path.
   * @param path the path to set
   */
  public void setPath(String path) {
    InsaneInterface.path = path;
  }

  /**
   * Returns the meshName.
   * @return the meshName
   */
  public String getMeshName() {
    return meshName;
  }

  /**
   * Sets the meshName.
   * @param meshName the meshName to set
   */
  public void setMeshName(String meshName) {
    InsaneInterface.meshName = meshName;
  }

  /**
   * Returns the printStepIncr.
   * @return the printStepIncr
   */
  public int getPrintStepIncr() {
    return printStepIncr;
  }

  /**
   * Sets the printStepIncr.
   * @param printStepIncr the printStepIncr to set
   */
  public void setPrintStepIncr(int printStepIncr) {
    this.printStepIncr = printStepIncr;
  }

  /**
   * The method return the getItemOpenJOGLResults.
   * 
   * @return the itemOpenJOGLResults
   */
  public CmdMenu getItemOpenJoglResults() {
    return itemOpenJoglResults;
  }

  /**
   * The method return the item OpenLinearAnalysisResults.
   * 
   * @return the OpenLinearAnalysisResults
   */
  public CmdMenu getItemOpenLinearAnalysisResults() {
    return itemOpenLinearAnalysisResults;
  }

  /**
   * The method return the item OpenNonLinearAnalysisResults.
   * 
   * @return the OpenNonLinearAnalysisResults
   */
  public CmdMenu getItemOpenNonLinearAnalysisResults() {
    return itemOpenNonLinearAnalysisResults;
  }

  /**
   * The method return the item OpenModalAnalysisResults.
   * 
   * @return the OpenModalAnalysisResults
   */
  public CmdMenu getItemOpenModalAnalysisResults() {
    return itemOpenModalAnalysisResults;
  }

  /**
   * The method return the item OpenInfluenceLine.
   * 
   * @return the OpenInfluenceLine
   */
  public CmdMenu getItemOpenInfluenceLine() {
    return itemOpenInfluenceLine;
  }

  /**
   * Return the itemOpen.
   * 
   * @return the itemOpen
   */
  public CmdMenu getItemOpen() {
    return itemOpen;
  }

  /**
   * Returns the toolFrameModels.
   * @return the toolFrameModels
   */
  public CmdMenu getToolLinearFrameModels() {
    return toolLinearFrameModels;
  }

  /**
   * Returns the toolPlaneModels.
   * @return the toolPlaneModels
   */
  public CmdMenu getToolLinearPlaneModels() {
    return toolLinarPlaneModels;
  }

  /**
   * Returns the toolSolverFromFile.
   * @return the toolSolverFromFile
   */
  public CmdMenu getToolSolverFromFile() {
    return toolSolverFromFile;
  }

  /**
   * Returns the toolPosFromFile.
   * @return the toolPosFromFile
   */
  public CmdMenu getToolPosFromFile() {
    return toolPosFromFile;
  }

  /**
   * Returns the toolPlateModels.
   * @return the toolPlateModels
   */
  public CmdMenu getToolLinearPaneModels() {
    return toolLinearPlaneModels;
  }

  /**
   * Returns the toolShellModels.
   * @return the toolShellModels
   */
  public CmdMenu getToolLinearShellModels() {
    return toolLinearShellModels;
  }

  /**
   * Returns the toolSolidModels.
   * @return the toolSolidModels
   */
  public CmdMenu getToolLinearSolidModels() {
    return toolLinearSolidModels;
  }

  /**
   * Returns the toolCrossSection.
   * @return the toolCrossSection
   */
  public CmdMenu getToolCrossSection() {
    return toolCrossSection;
  }

  /**
   * Returns the toolMesh.
   * @return the toolMesh
   */
  public CmdMenu getToolMesh() {
    return toolMesh;
  }

  /**
   * Returns the XYZPlot.
   * @return the XYZPlot
   */
  public CmdMenu getToolXyzPlot() {
    return toolXyzPlot;
  }

  /**
   * Returns the toolLinarPlaneModels.
   * @return the toolLinarPlaneModels
   */
  public CmdMenu getToolLinarPlaneModels() {
    return toolLinarPlaneModels;
  }

  /**
   * Returns the toolPhyNonLinearFrameModels.
   * @return the toolPhyNonLinearFrameModels
   */
  public CmdMenu getToolPhyNonLinearFrameModels() {
    return toolPhyNonLinearFrameModels;
  }

  /**
   * Returns the toolPhyNonLinarPlaneModels.
   * @return the toolPhyNonLinarPlaneModels
   */
  public CmdMenu getToolPhyNonLinarPlaneModels() {
    return toolPhyNonLinarPlaneModels;
  }

  /**
   * Returns the toolPhyNonLinearPlateModels.
   * @return the toolPhyNonLinearPlateModels
   */
  public CmdMenu getToolPhyNonLinearPlateModels() {
    return toolPhyNonLinearPlateModels;
  }

  /**
   * Returns the toolPhyNonLinearShellModels.
   * @return the toolPhyNonLinearShellModels
   */
  public CmdMenu getToolPhyNonLinearShellModels() {
    return toolPhyNonLinearShellModels;
  }

  /**
   * Returns the toolPhyNonLinearSolidModels.
   * @return the toolPhyNonLinearSolidModels
   */
  public CmdMenu getToolPhyNonLinearSolidModels() {
    return toolPhyNonLinearSolidModels;
  }

  /**
   * Returns the toolGeoNonLinearFrameModels.
   * @return the toolGeoNonLinearFrameModels
   */
  public CmdMenu getToolGeoNonLinearFrameModels() {
    return toolGeoNonLinearFrameModels;
  }

  /**
   * Returns the toolGeoNonLinarPlaneModels.
   * @return the toolGeoNonLinarPlaneModels
   */
  public CmdMenu getToolGeoNonLinarPlaneModels() {
    return toolGeoNonLinarPlaneModels;
  }

  /**
   * Returns the toolGeoNonLinearPlateModels.
   * @return the toolGeoNonLinearPlateModels
   */
  public CmdMenu getToolGeoNonLinearPlateModels() {
    return toolGeoNonLinearPlateModels;
  }

  /**
   * Returns the toolGeoNonLinearShellModels.
   * @return the toolGeoNonLinearShellModels
   */
  public CmdMenu getToolGeoNonLinearShellModels() {
    return toolGeoNonLinearShellModels;
  }

  /**
   * Returns the toolGeoNonLinearSolidModels.
   * @return the toolGeoNonLinearSolidModels
   */
  public CmdMenu getToolGeoNonLinearSolidModels() {
    return toolGeoNonLinearSolidModels;
  }

  /**
   * Returns the toolDynamicLinearFrameModels.
   * @return the toolDynamicLinearFrameModels
   */
  public CmdMenu getToolDynamicLinearFrameModels() {
    return toolDynamicLinearFrameModels;
  }

  /**
   * Returns the toolDynamicLinarPlaneModels.
   * @return the toolDynamicLinarPlaneModels
   */
  public CmdMenu getToolDynamicLinearPlaneModels() {
    return toolDynamicLinarPlaneModels;
  }

  /**
   * Returns the toolDynamicLinearPlateModels.
   * @return the toolDynamicLinearPlateModels
   */
  public CmdMenu getToolDynamicLinearPlateModels() {
    return toolDynamicLinearPlateModels;
  }

  /**
   * Returns the toolDynamicLinearShellModels.
   * @return the toolDynamicLinearShellModels
   */
  public CmdMenu getToolDynamicLinearShellModels() {
    return toolDynamicLinearShellModels;
  }

  /**
   * Returns the toolDynamicLinearSolidModels.
   * @return the toolDynamicLinearSolidModels
   */
  public CmdMenu getToolDynamicLinearSolidModels() {
    return toolDynamicLinearSolidModels;
  }

  /**
   * Returns ItemAnsysToInsaneFiles.
   * @return CmdMenu.
   */
  public CmdMenu getItemAnsysToInsaneFiles() {
    return itemAnsysToInsaneFiles;
  }

  /**
   * Returns ItemAbaqusToInsaneFiles.
   * @return CmdMenu.
   */
  public CmdMenu getItemAbaqusToInsaneFiles() {
    return itemAbaqusToInsaneFiles;
  }
  
  /**
   * Returns ItemVtkToInsaneFiles.
   * @return CmdMenu.
   */
  public CmdMenu getItemVtkToInsaneFiles() {
    return itemVtkToInsaneFiles;
  }
  
  public CmdMenu getItemGmshToInsane() {
    return itemGmshToInsane;
  }

  /**
   * Returns ItemMeshlessnodes.
   * @return cmdMenu
   */
  public CmdMenu getItemMeshlessnodes() {
    return itemMeshlessnodes;
  }

  /**
   * Sets ItemMeshlessnodes.
   * @param itemMeshlessnodes CmdMenu
   */
  public void setItemMeshlessnodes(CmdMenu itemMeshlessnodes) {
    InsaneInterface.itemMeshlessnodes = itemMeshlessnodes;
  }

  /**
   * Sets ItemAnsysToInsaneFiles.
   * @param itemAnsysToInsaneFiles CmdMenu
   */
  public void setItemAnsysToInsaneFiles(CmdMenu itemAnsysToInsaneFiles) {
    InsaneInterface.itemAnsysToInsaneFiles = itemAnsysToInsaneFiles;
  }

  /**
   * Sets ItemAbaqusToInsaneFiles.
   * @param itemAbaqusToInsaneFiles CmdMenu
   */
  public void setItemAbaqusToInsaneFiles(CmdMenu itemAbaqusToInsaneFiles) {
    InsaneInterface.itemAbaqusToInsaneFiles = itemAbaqusToInsaneFiles;
  }
  
  /**
   * Sets ItemVtkToInsaneFiles.
   * @param itemVtkToInsaneFiles CmdMenu
   */
  public void setItemVtkToInsaneFiles(CmdMenu itemVtkToInsaneFiles) {
    InsaneInterface.itemVtkToInsaneFiles = itemVtkToInsaneFiles;
  }

  public void setItemGmshToInsane(CmdMenu itemGmshToInsane) {
    InsaneInterface.itemGmshToInsane = itemGmshToInsane;
  }
  
  /**
   * Returns itemShowConsoleCheckBox.
   * @return itemShowConsoleCheckBox
   */
  public static CmdCheckBoxMenu getItemShowConsole() {
    return itemShowConsole;
  }

  /**
   * Sets ItemShowConsole.
   * @param itemShowConsole itemShowConsole
   */
  public static void setItemShowConsole(CmdCheckBoxMenu itemShowConsole) {
    InsaneInterface.itemShowConsole = itemShowConsole;
  }
}
