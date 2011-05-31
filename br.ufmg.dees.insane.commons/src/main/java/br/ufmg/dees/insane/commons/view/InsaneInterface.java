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

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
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
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JToolBar;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;

import br.ufmg.dees.insane.commons.InsaneConstants;
import br.ufmg.dees.insane.commons.InsaneProperties;
import br.ufmg.dees.insane.commons.command.AboutCommand;
import br.ufmg.dees.insane.commons.command.BugReportCommand;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.HelpTopicsCommand;
import br.ufmg.dees.insane.commons.command.RedoCommand;
import br.ufmg.dees.insane.commons.command.SetToEnglishCommand;
import br.ufmg.dees.insane.commons.command.SetToPortugueseCommand;
import br.ufmg.dees.insane.commons.command.UndoCommand;
import br.ufmg.dees.insane.persistence.StepModel;

/**
 * This class makes an Interface for INSANE.
 * @author Flavio Fonseca, Samuel Penna, Reginaldo Ferreira, Roque Pitangueira
 * @since April 2007
 * @version 08/05/2007 (RLF)
 */
public class InsaneInterface extends Interface {

	private static final long serialVersionUID = 1L;
	private ImportSettings importSettings;
	private StepModel stepModel;
	private boolean isSolved = false;
	private int printStepIncr = 1;
	private static String path = "";
	private static String meshName = "";

	// Commands
	private final Command englishCmd = new SetToEnglishCommand(this);
	private final Command portugueseCmd = new SetToPortugueseCommand(this);
	private final Command helpTopicsCmd = new HelpTopicsCommand(this);
	private final Command bugReportCmd = new BugReportCommand(this);
	private final Command aboutCmd = new AboutCommand(this);
	private final UndoCommand cmdUndo = new UndoCommand(this);
	private final RedoCommand cmdRedo = new RedoCommand(this);

	// Menus
	private final JMenu menuFile = new JMenu("File");
	private final JMenu menuOpen = new JMenu("Open");
	private final CmdMenu itemNew = new CmdMenu("New", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/New16.gif")));
	private final CmdMenu itemOpen = new CmdMenu("Open...");
	private final CmdMenu itemOpenGeometry = new CmdMenu("Geometry");
	private final CmdMenu itemOpenGeometryJOGL = new CmdMenu("JOGL Geometry");	
	private final CmdMenu itemOpenMesh = new CmdMenu("Mesh");
	private final CmdMenu itemOpenSolution = new CmdMenu("Solution");
	private final CmdMenu itemOpenResults = new CmdMenu("Results");
	private final CmdMenu itemOpenCrossSection = new CmdMenu("Cross Section");
	private final CmdMenu itemOpenJOGLResults = new CmdMenu("JOGL Results");
	private final CmdMenu itemSave = new CmdMenu("Save", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Save16.gif")));
	private final CmdMenu itemSaveAs = new CmdMenu("Save as", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Save16.gif")));
	private final JMenu menuImport = new JMenu("Import");
	private static CmdMenu itemLearnSolutionXMLFiles = new CmdMenu("Learn Solution XML File", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Import16.gif")));
	private static CmdMenu itemFemBinaryFiles = new CmdMenu("Fem Model Binary File", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Import16.gif")));
	private static CmdMenu itemPostpXMLFiles = new CmdMenu("Postp Model XML File", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Import16.gif")));
	private static CmdMenu itemImportSettings = new CmdMenu("Import Settings", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ImportSettings.gif")));
	private final JMenu menuLoad = new JMenu("Load Data");
	private static CmdMenu itemLoadFemBinFiles = new CmdMenu("...  Fem Model Binary Files", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Import16.gif")));
	private static CmdMenu itemLoadPostpXMLFile = new CmdMenu("...  Postp Model XML Files", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Import16.gif")));
	private CmdMenu itemPostpModelList = new CmdMenu("Postp Models");
	private final CmdMenu itemClose = new CmdMenu("Close");
	private final CmdMenu itemExit = new CmdMenu("Exit");
	// Menu Help
	private final JMenu menuHelp = new JMenu();
	private final JMenu menuLanguages = new JMenu();
	private final CmdMenu itemEnglish = new CmdMenu("English", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/en.gif")));
	private final CmdMenu itemPortuguese = new CmdMenu("Portugu\u00eas", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/pt.gif")));
	private final CmdMenu itemHelpTopics = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Help16.gif")));
	private final CmdMenu itemBugReport = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Bug16.gif")));
	private final CmdMenu itemAbout = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/About16.gif")));

	// ToolBars
	// Add toolbars here

	// Componentes JavaHelp
	// private HelpSet helpset;
	// private HelpBroker helpBroker;

	// Status bar
	private final StatusBar status = new StatusBar(this);

	/**
	 * The constructor method. <br>
	 * Calls the init() method throwing an exception.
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

		// Insane.advanceSplashProgress();

		Image ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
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
		
		this.initDesktop2();
		this.getContentPane().add(this.getDesktop(), BorderLayout.CENTER);

		this.addInterfaceComponent(status);

		this.setAllLabels();
		
		//ToolTipManager.sharedInstance().setEnabled(false);
	}
	
	/** {@inheritDoc} */
	@Override
	public void initDesktop() {
		Image background = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Desktop.gif"));
		this.setDesktop(new InsaneDesktopPane(background, InsaneDesktopPane.CENTRE, InsaneDesktopPane.CENTRE));
		this.getDesktop().setLayout(null);
		this.getDesktop().setDragMode(JDesktopPane.OUTLINE_DRAG_MODE);
		this.getDesktop().setOpaque(true);
	}
	
	public void initDesktop2() {
		Image background = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Desktop.gif"));
		this.setDesktop(new InsaneDesktopPane(background, 75, 75));
		this.getDesktop().setLayout(null);
		this.getDesktop().setDragMode(JDesktopPane.OUTLINE_DRAG_MODE);
		this.getDesktop().setOpaque(true);
	}
	
	/**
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
	
	public void setDesktopInterface() {

		// Makes the Menu Bar
		this.getJMenuBar().updateUI();
		this.getJMenuBar().setBackground(Color.WHITE);
		this.getJMenuBar().setForeground(Color.BLACK);
		this.getJMenuBar().removeAll();
		this.getJMenuBar().add(initMenuFile());
		this.getJMenuBar().add(initMenuHelp());

		// Makes the North ToolBar
		this.getToolPanelN().removeAll();
		this.getToolPanelN().setLayout(new BoxLayout(this.getToolPanelN(), BoxLayout.LINE_AXIS));
		this.getToolPanelN().setPreferredSize(new Dimension(100, 35));

		// Makes the East Toolbar
		this.getToolPanelE().removeAll();
		this.getToolPanelE().setLayout(new BoxLayout(this.getToolPanelE(), BoxLayout.Y_AXIS));
		this.getToolPanelE().setPreferredSize(new Dimension(35, 100));

		// Makes the West Toolbar
		this.getToolPanelW().removeAll();
		this.getToolPanelW().setLayout(new BoxLayout(this.getToolPanelW(), BoxLayout.Y_AXIS));
		this.getToolPanelW().setPreferredSize(new Dimension(35, 100));

		// Updates the desktop
		this.getDesktop().removeAll();
		this.getDesktop().setBackground(Color.LIGHT_GRAY);
		this.getDesktop().repaint();
		this.getDesktop().updateUI();
		this.repaint();
	}
	
	/** {@inheritDoc} */
	@Override
	public void setInitialInterface() {

		// Makes the Menu Bar
		this.getJMenuBar().updateUI();
		this.getJMenuBar().setBackground(Color.WHITE);
		this.getJMenuBar().setForeground(Color.BLACK);
		this.getJMenuBar().removeAll();
		this.getJMenuBar().add(initMenuFile());
		this.getJMenuBar().add(initMenuHelp());

//		// Makes the North ToolBar
//		this.getToolPanelN().removeAll();
//		this.getToolPanelN().setLayout(new BoxLayout(this.getToolPanelN(), BoxLayout.LINE_AXIS));
//		this.getToolPanelN().setPreferredSize(new Dimension(100, 35));
//
//		// Makes the East Toolbar
//		this.getToolPanelE().removeAll();
//		this.getToolPanelE().setLayout(new BoxLayout(this.getToolPanelE(), BoxLayout.Y_AXIS));
//		this.getToolPanelE().setPreferredSize(new Dimension(35, 100));
//
//		// Makes the West Toolbar
//		this.getToolPanelW().removeAll();
//		this.getToolPanelW().setLayout(new BoxLayout(this.getToolPanelW(), BoxLayout.Y_AXIS));
//		this.getToolPanelW().setPreferredSize(new Dimension(35, 100));

		// Updates the desktop
		this.getDesktop().removeAll();
		this.getDesktop().setBackground(new Color(240,240,240));
		this.getDesktop().repaint();
		this.getDesktop().updateUI();
		this.repaint();
		this.getDesktop().setLayout(null);
		
		ImageIcon img1 =  new ImageIcon(Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/logo.gif")));
		JLabel ico1 = new JLabel();
		ico1.setIcon(img1);
		this.getDesktop().add(ico1);
		ico1.setBounds(350, 50, 150, 125);
		JLabel label1 = new JLabel("Framed Linear Static Analysis");
		this.getDesktop().add(label1);
		label1.setBounds(475, 50, 175, 125);
		
		ImageIcon img2 =  new ImageIcon(Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/logo.gif")));
		JLabel ico2 = new JLabel();
		ico2.setIcon(img2);
		this.getDesktop().add(ico2);
		ico2.setBounds(350, 135, 150, 125);
		JLabel label2 = new JLabel("Framed Linear Static Analysis");
		this.getDesktop().add(label2);
		label2.setBounds(475, 135, 175, 125);
		
		ImageIcon img3 =  new ImageIcon(Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/logo.gif")));
		JLabel ico3 = new JLabel();
		ico3.setIcon(img3);
		this.getDesktop().add(ico3);
		ico3.setBounds(350, 225, 150, 125);
		JLabel label3 = new JLabel("Framed Linear Static Analysis");
		this.getDesktop().add(label3);
		label3.setBounds(475, 225, 175, 125);
		
		
	}

	/** {@inheritDoc} */
	@Override
	public void addInternalFrame(JInternalFrame intFrame) {
		super.addInternalFrame(intFrame);
		ImageIcon ico = new ImageIcon(((InsaneInternalInterface) intFrame).getInternalFrameIcon().getScaledInstance(16, 16, Image.SCALE_DEFAULT));
		intFrame.setFrameIcon(ico);
	}

	/** 
	 * Returns the cmdUndo.
	 * @return cmdUndo
	 */
	public UndoCommand getUndoCmd() {
		return this.cmdUndo;
	}

	/** 
	 * Returns the cmdRedo.
	 * @return cmdRedo 
	 */
	public RedoCommand getRedoCmd() {
		return this.cmdRedo;
	}

	/** 
	 * Returns the last executed command.
	 * @return last executed command.
	 */
	public Command getLastCommand() {
		return this.cmdUndo.getLast();
	}

	/** {@inheritDoc} */
	@Override
	public void addToUndo(Command cmd) {
		cmdUndo.add(cmd);
	}

	/** {@inheritDoc} */
	@Override
	public void addToRedo(Command cmd) {
		cmdRedo.add(cmd);
	}

	/** {@inheritDoc} */
	@Override
	public void nothingToRedo() {
		cmdRedo.clear();
	}

	/** {@inheritDoc} */
	@Override
	public void nothingToUndo() {
		cmdUndo.clear();
	}

	/**
	 * Sets the Status Bar coord text.
	 * @param x The first "X" coordinate.
	 * @param y The second "Y" coordinate.
	 * @param z The second "Z" coordinate.
	 */
	public void setCoord(String x, String y, String z) {
		this.status.setCoord(x, y, z);
	}

	/** {@inheritDoc} */
	@Override
	public void addOutputText(String str) {
		this.status.addText(str);
	}

	/**
	 * Returns the status bar.
	 * @return The status bar
	 */
	public StatusBar getStatusBar() {
		return this.status;
	}

	/** {@inheritDoc} */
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

	/** {@inheritDoc} */
	@Override
	public void addMenu(JMenu menu) {
		this.getJMenuBar().add(menu);
		this.getJMenuBar().repaint();
		this.repaint();
	}

	/** {@inheritDoc} */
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

	/** {@inheritDoc} */
	@Override
	public void addToolbar(JToolBar tb) {
		tb.setOrientation(SwingConstants.HORIZONTAL);
		this.getToolPanelN().add(tb);
		this.repaint();
	}

	/** {@inheritDoc} */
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

	/** {@inheritDoc} */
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

	/** {@inheritDoc} */
	@Override
	public void setAllLabels() {

		// this.setHelp("br/ufmg/dees/insane/help/helpset.hs");

		for (InterfaceComponent ic : this.getInterfaceComponents()) {
			ic.setAllLabels(this.getCurrentLocale());
		}

		ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichFull", this.getCurrentLocale());

		// Menu itens
		menuLanguages.setMnemonic(Integer.parseInt(bundle.getString("mneLanguageS")));
		menuLanguages.setText(bundle.getString("mLanguageS"));

		menuFile.setText(bundle.getString("mFile"));
		menuOpen.setText(bundle.getString("mOpen"));
		menuImport.setText(bundle.getString("mImport"));
		menuLoad.setText(bundle.getString("mLoad"));
		itemNew.setText(bundle.getString("itmNew"));
		itemOpen.setText(bundle.getString("itmOpen"));
		itemOpenGeometry.setText(bundle.getString("itmOpenGeometry"));
		itemOpenMesh.setText(bundle.getString("itmOpenMesh"));
		itemOpenSolution.setText(bundle.getString("itmOpenSolution"));
		itemOpenResults.setText(bundle.getString("itmOpenResults"));
		itemSave.setText(bundle.getString("itmSave"));
		itemSaveAs.setText(bundle.getString("itmSaveAs"));
		itemLearnSolutionXMLFiles.setText(bundle.getString("itmLearnSolutionXMLFiles"));
		itemFemBinaryFiles.setText(bundle.getString("itmFemBinFiles"));
		itemPostpXMLFiles.setText(bundle.getString("itmPostpXMLFiles"));
		itemImportSettings.setText(bundle.getString("itmImportSettings"));
		itemLoadFemBinFiles.setText(bundle.getString("itmLoadFemBinFiles"));
		itemLoadPostpXMLFile.setText(bundle.getString("itmLoadPostpXMLFiles"));
		itemPostpModelList.setText(bundle.getString("itmPostpModelList"));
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
		
		menuOpen.add(itemOpenGeometry);
		itemOpenGeometry.removeListeners();
		itemOpenGeometry.addActionListener(this);
		itemOpenGeometry.setMnemonic(KeyEvent.VK_G);
		
		menuOpen.add(itemOpenGeometryJOGL);
		itemOpenGeometryJOGL.removeListeners();
		itemOpenGeometryJOGL.addActionListener(this);
		itemOpenGeometryJOGL.setMnemonic(KeyEvent.VK_G);

		menuOpen.add(itemOpenMesh);
		itemOpenMesh.removeListeners();
		itemOpenMesh.addActionListener(this);
		itemOpenMesh.setMnemonic(KeyEvent.VK_M);

		menuOpen.add(itemOpenSolution);
		itemOpenSolution.removeListeners();
		itemOpenSolution.addActionListener(this);
		itemOpenSolution.setMnemonic(KeyEvent.VK_T);

		menuOpen.add(itemOpenResults);
		itemOpenResults.removeListeners();
		itemOpenResults.addActionListener(this);
		itemOpenResults.setMnemonic(KeyEvent.VK_R);
		
		menuOpen.add(itemOpenJOGLResults);
		itemOpenJOGLResults.removeListeners();
		itemOpenJOGLResults.addActionListener(this);
		itemOpenJOGLResults.setMnemonic(KeyEvent.VK_R);
		
		menuOpen.add(itemOpenCrossSection);
		itemOpenCrossSection.removeListeners();
		itemOpenCrossSection.addActionListener(this);
		itemOpenCrossSection.setMnemonic(KeyEvent.VK_R);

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

		menuImport.add(itemLearnSolutionXMLFiles);
		itemLearnSolutionXMLFiles.removeListeners();
		itemLearnSolutionXMLFiles.addActionListener(this);
		itemLearnSolutionXMLFiles.setMnemonic(KeyEvent.VK_Q);

		menuImport.add(itemFemBinaryFiles);
		itemFemBinaryFiles.removeListeners();
		itemFemBinaryFiles.addActionListener(this);
		itemFemBinaryFiles.setMnemonic(KeyEvent.VK_F);

		menuImport.add(itemPostpXMLFiles);
		itemPostpXMLFiles.removeListeners();
		itemPostpXMLFiles.addActionListener(this);
		itemPostpXMLFiles.setMnemonic(KeyEvent.VK_P);

		menuImport.addSeparator();

		menuImport.add(itemImportSettings);
		itemImportSettings.removeListeners();
		itemImportSettings.addActionListener(this);
		itemImportSettings.setMnemonic(KeyEvent.VK_I);

		menuLoad.add(itemLoadFemBinFiles);
		itemLoadFemBinFiles.removeListeners();
		itemLoadFemBinFiles.addActionListener(this);
		itemLoadFemBinFiles.setMnemonic(KeyEvent.VK_T);

		menuLoad.add(itemLoadPostpXMLFile);
		itemLoadPostpXMLFile.removeListeners();
		itemLoadPostpXMLFile.addActionListener(this);
		itemLoadPostpXMLFile.setMnemonic(KeyEvent.VK_U);

		menuFile.add(menuImport);
		menuFile.addActionListener(this);
		menuFile.setMnemonic(KeyEvent.VK_I);

		menuFile.add(menuLoad);
		menuFile.addActionListener(this);
		menuFile.setMnemonic(KeyEvent.VK_L);

		menuFile.addSeparator();

		menuFile.add(itemPostpModelList);
		itemPostpModelList.removeListeners();
		itemPostpModelList.addActionListener(this);
		itemPostpModelList.setMnemonic(KeyEvent.VK_M);

		menuFile.addSeparator();

		menuFile.add(itemClose);
		itemClose.removeListeners();
		itemClose.addActionListener(this);
		itemClose.setMnemonic(KeyEvent.VK_W);

		menuFile.addSeparator();

		menuFile.add(itemExit);
		itemExit.removeListeners();
		itemExit.addActionListener(this);
		itemExit.setMnemonic(KeyEvent.VK_X);

		return menuFile;
	}

	/**
	 * Makes the Help menu with its components.
	 * @return The Help menu
	 */
	private JMenu initMenuHelp() {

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
		itemEnglish.setMnemonic(KeyEvent.VK_P);
		menuLanguages.add(itemPortuguese);

		menuHelp.add(menuLanguages);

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
	 * @return the Help menu
	 */
	private JMenu getMenuHelp() {
		return menuHelp;
	}

	/**
	 * Returns the File menu.
	 * @return the File menu
	 */
	public JMenu getMenuFile() {
		return menuFile;
	}

	/**
	 * Returns the Open menu.
	 * @return the Open menu
	 */
	public JMenu getMenuOpen() {
		return menuOpen;
	}

	/**
	 * Returns the itemClose CmdMenu.
	 * @return the itemClose CmdMenu
	 */
	public CmdMenu getItemClose() {
		return itemClose;
	}

	/**
	 * Returns the itemExit CmdMenu.
	 * @return the itemExit CmdMenu
	 */
	public CmdMenu getItemExit() {
		return itemExit;
	}

	/**
	 * Returns the itemNew CmdMenu.
	 * @return the itemNew CmdMenu
	 */
	public CmdMenu getItemNew() {
		return itemNew;
	}

	/**
	 * Returns the itemNew CmdMenu.
	 * @return the itemNew CmdMenu
	 */
	public CmdMenu getItemOpenGeometry() {
		return itemOpenGeometry;
	}

	/**
	 * Returns the itemOpenMesh CmdMenu.
	 * @return the itemOpenMesh CmdMenu
	 */
	public CmdMenu getItemOpenMesh() {
		return itemOpenMesh;
	}

	/**
	 * Returns the itemOpenResults CmdMenu.
	 * @return the itemOpenResults CmdMenu
	 */
	public CmdMenu getItemOpenResults() {
		return itemOpenResults;
	}

	/**
	 * Returns the itemOpenSolution CmdMenu.
	 * @return the itemOpenSolution CmdMenu
	 */
	public CmdMenu getItemOpenSolution() {
		return itemOpenSolution;
	}

	/**
	 * Returns the itemSave CmdMenu.
	 * @return the itemSave CmdMenu
	 */
	public CmdMenu getItemSave() {
		return itemSave;
	}

	/**
	 * Returns the itemSaveAs CmdMenu.
	 * @return the itemSaveAs CmdMenu
	 */
	public CmdMenu getItemSaveAs() {
		return itemSaveAs;
	}

	/**
	 * Return itemLearnSolutionXMLFiles.
	 * @return itemLearnSolutionXMLFiles
	 */
	public CmdMenu getitemLearnSolutionXMLFiles() {
		return itemLearnSolutionXMLFiles;
	}

	/**
	 * Sets itemLearnSolutionXMLFiles.
	 * @param itemLearnSolutionXMLFiles itemLearnSolutionXMLFiles
	 */
	public void setitemLearnSolutionXMLFiles(CmdMenu itemLearnSolutionXMLFiles) {
		InsaneInterface.itemLearnSolutionXMLFiles = itemLearnSolutionXMLFiles;
	}

	/**
	 * Returns itemFemBinaryFiles.
	 * @return itemFemBinaryFiles
	 */
	public CmdMenu getItemFemBinaryFiles() {
		return itemFemBinaryFiles;
	}

	/**
	 * Sets itemFemBinaryFiles.
	 * @param itemFemBinaryFiles itemFemBinaryFiles
	 */
	public void setItemFemBinaryFiles(CmdMenu itemFemBinaryFiles) {
		InsaneInterface.itemFemBinaryFiles = itemFemBinaryFiles;
	}

	/**
	 * Returns itemLoadFemBinFiles.
	 * @return itemLoadFemBinFiles
	 */
	public CmdMenu getItemLoadFemBinFiles() {
		return itemLoadFemBinFiles;
	}

	/**
	 * Sets itemLoadFemBinFiles.
	 * @param itemLoadFemBinFiles itemLoadFemBinFiles 
	 */
	public void setItemLoadFemBinFiles(CmdMenu itemLoadFemBinFiles) {
		InsaneInterface.itemLoadFemBinFiles = itemLoadFemBinFiles;
	}

	/**
	 * Returns itemLoadPostpXMLFile.
	 * @return itemLoadPostpXMLFile
	 */
	public CmdMenu getItemLoadPostpXMLFile() {
		return itemLoadPostpXMLFile;
	}

	/**
	 * Sets itemLoadPostpXMLFile.
	 * @param itemLoadPostpXMLFile itemLoadPostpXMLFile
	 */
	public void setItemLoadPostpXMLFile(CmdMenu itemLoadPostpXMLFile) {
		InsaneInterface.itemLoadPostpXMLFile = itemLoadPostpXMLFile;
	}

	/**
	 * Returns itemPostpXMLFiles.
	 * @return itemPostpXMLFiles
	 */
	public CmdMenu getItemPostpXMLFiles() {
		return itemPostpXMLFiles;
	}

	/**
	 * Sets itemPostpXMLFiles.
	 * @param itemPostpXMLFiles itemPostpXMLFiles
	 */
	public void setItemPostpXMLFiles(CmdMenu itemPostpXMLFiles) {
		InsaneInterface.itemPostpXMLFiles = itemPostpXMLFiles;
	}

	/**
	 * Returns itemPostpModelList.
	 * @return itemPostpModelList
	 */
	public CmdMenu getItemPostpModelList() {
		return itemPostpModelList;
	}

	/**
	 * Sets itemPostpModelList.
	 * @param itemPostpModelList itemPostpModelList
	 */
	public void setItemPostpModelList(CmdMenu itemPostpModelList) {
		this.itemPostpModelList = itemPostpModelList;
	}

	/**
	 * The method return the itemImportSettings.
	 * @return the itemImportSettings.
	 */
	public CmdMenu getItemImportSettings() {
		return itemImportSettings;
	}

	/**
	 * Set the itemImportSettings to itemImportSettings. 
	 * @param itemImportSettings the itemImportSettings to set
	 */
	public void setItemImportSettings(CmdMenu itemImportSettings) {
		InsaneInterface.itemImportSettings = itemImportSettings;
	}

	/**
	 * The method return the importSettings.
	 * @return the importSettings.
	 */
	public ImportSettings getImportSettings() {
		return importSettings;
	}

	/**
	 * Set the importSettings to importSettings. 
	 * @param importSettings the importSettings to set
	 */
	public void setImportSettings(ImportSettings importSettings) {
		this.importSettings = importSettings;
	}

	/**
	 * @return the stepModel.
	 */
	public StepModel getStepModel() {
		return stepModel;
	}

	/**
	 * @param stepModel the stepModel to set.
	 */
	public void setStepModel(StepModel stepModel) {
		this.stepModel = stepModel;
	}

	/**The method return the isSolved.
	 * @return the isSolved
	 */
	public boolean isSolved() {
		return isSolved;
	}

	/**The method sets the boolean.
	 * @param isSolved the isSolved to set
	 */
	public void setSolved(boolean isSolved) {
		this.isSolved = isSolved;
	}

	/**
	 * @return the path
	 */
	public String getPath() {
		return path;
	}

	/**
	 * @param path the path to set
	 */
	public void setPath(String path) {
		InsaneInterface.path = path;
	}

	/**
	 * @return the meshName
	 */
	public String getMeshName() {
		return meshName;
	}

	/**
	 * @param meshName the meshName to set
	 */
	public void setMeshName(String meshName) {
		InsaneInterface.meshName = meshName;
	}

	/**
	 * @return the printStepIncr
	 */
	public int getPrintStepIncr() {
		return printStepIncr;
	}

	/**
	 * @param printStepIncr the printStepIncr to set
	 */
	public void setPrintStepIncr(int printStepIncr) {
		this.printStepIncr = printStepIncr;
	}

	/**The method return the getItemOpenCrossSection.
	 * @return the itemOpenCrossSection
	 */
	public CmdMenu getItemOpenCrossSection() {
		return itemOpenCrossSection;
	}

	/**
	 * @return the itemOpenGeometryJOGL.
	 */
	public CmdMenu getItemOpenGeometryJOGL() {
		return itemOpenGeometryJOGL;
	}

	/**The method return the getItemOpenJOGLResults.
	 * @return the itemOpenJOGLResults
	 */
	public CmdMenu getItemOpenJOGLResults() {
		return itemOpenJOGLResults;
	}

	/**
	 * Return the itemOpen.
	 * @return the itemOpen
	 */
	public CmdMenu getItemOpen() {
		return itemOpen;
	}

}
