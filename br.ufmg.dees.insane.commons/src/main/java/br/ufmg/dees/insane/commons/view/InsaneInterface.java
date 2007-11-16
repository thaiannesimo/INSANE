/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.dees.ufmg.br/insane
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
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JToolBar;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;

import br.ufmg.dees.insane.commons.InsaneConstants;
import br.ufmg.dees.insane.commons.command.AboutCommand;
import br.ufmg.dees.insane.commons.command.BugReportCommand;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.HelpTopicsCommand;
import br.ufmg.dees.insane.commons.command.RedoCommand;
import br.ufmg.dees.insane.commons.command.SetToEnglishCommand;
import br.ufmg.dees.insane.commons.command.SetToPortugueseCommand;
import br.ufmg.dees.insane.commons.command.UndoCommand;

/**
 * This class makes an Interface for the INSANE
 * @author INSANE Team
 * @since April 2007
 * @version 08/05/2007 (RLF)
 */
public class InsaneInterface extends Interface {

	private static final long serialVersionUID = 1L;

	//Commands
	private Command englishCmd = new SetToEnglishCommand(this);
	private Command portugueseCmd = new SetToPortugueseCommand(this);
	private Command helpTopicsCmd = new HelpTopicsCommand(this);
	private Command bugReportCmd = new BugReportCommand(this);
	private Command aboutCmd = new AboutCommand(this);
	private UndoCommand cmdUndo = new UndoCommand(this);
	private RedoCommand cmdRedo = new RedoCommand(this);

	// Menus
	private JMenu menuFile = new JMenu("File");
	private JMenu menuOpen = new JMenu("Open");
	private CmdMenu itemNew = new CmdMenu("New", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/New16.gif")));
	private CmdMenu itemOpenGeometry = new CmdMenu("Geometry");
	private CmdMenu itemOpenMesh = new CmdMenu("Mesh");
	private CmdMenu itemOpenSolution = new CmdMenu("Solution");
	private CmdMenu itemOpenResults = new CmdMenu("Results");
	private CmdMenu itemSave = new CmdMenu("Save", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Save16.gif")));
	private CmdMenu itemSaveAs = new CmdMenu("Save as", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Save16.gif")));
	private JMenu menuImport = new JMenu("Import");
	private static CmdMenu itemLearnSolutionXMLFiles = new CmdMenu("Learn Solution XML File", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Import16.gif")));
	private static CmdMenu itemFemBinaryFiles = new CmdMenu("Fem Model Binary File", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Import16.gif")));
	private static CmdMenu itemPostpXMLFiles = new CmdMenu("Postp Model XML File", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Import16.gif")));
	private JMenu menuLoad = new JMenu("Load Data");
	private static CmdMenu itemLoadFemBinFiles = new CmdMenu("...  Fem Model Binary Files", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Import16.gif")));
	private static CmdMenu itemLoadPostpXMLFile = new CmdMenu("...  Postp Model XML Files", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Import16.gif")));
	private CmdMenu itemPostpModelList = new CmdMenu("Postp Models");
	private CmdMenu itemClose = new CmdMenu("Close");
	private CmdMenu itemExit = new CmdMenu("Exit");
	// Menu Help
	private JMenu menuHelp = new JMenu();
	private JMenu menuLanguages = new JMenu();
	private CmdMenu itemEnglish = new CmdMenu("English", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/en.gif")));
	private CmdMenu itemPortuguese = new CmdMenu("Portugu\u00eas", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/pt.gif")));
	private CmdMenu itemHelpTopics = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Help16.gif")));
	private CmdMenu itemBugReport = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Bug16.gif")));
	private CmdMenu itemAbout = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/About16.gif")));

	// ToolBars
	//Add toolbars here

	// Componentes JavaHelp
	//private HelpSet helpset;
	//private HelpBroker helpBroker;

	//Status bar
	private StatusBar status = new StatusBar(this);

	/**
	 * The constructor method. <br>
	 * Calls the init() method throwing an exception.
	 */
	public InsaneInterface(Locale locale) {
		//Insane.advanceSplashProgress();
		currentLocale = locale;
		try {
			this.setFonts();
			init();
		} catch (Exception e) {
			e.printStackTrace();
		}
		SplashScreen.getInstance().finish();
	}

	/**
	 *  It's called by the constructor. <br>
	 *  Sets Panels, components and provides a window listener.
	 */
	private void init() throws Exception {
		this.setFonts();
		this.setTitle("INSANE " + this.getProperties().getVersion());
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
		} );

		//Insane.advanceSplashProgress();

		Image ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		this.setIconImage(ico);

		this.setJMenuBar(menuBar);

		toolPanelN.setLayout(new BoxLayout(toolPanelN, BoxLayout.LINE_AXIS));
		toolPanelE.setLayout(new BoxLayout(toolPanelE, BoxLayout.LINE_AXIS));
		toolPanelW.setLayout(new BoxLayout(toolPanelW, BoxLayout.LINE_AXIS));

		this.getContentPane().setLayout(new BorderLayout());
		this.getContentPane().add(toolPanelN, BorderLayout.NORTH);
		this.getContentPane().add(toolPanelE, BorderLayout.EAST);
		this.getContentPane().add(toolPanelW, BorderLayout.WEST);
		this.getContentPane().add(status, BorderLayout.SOUTH);

		this.getContentPane().add(desktop, BorderLayout.CENTER);

		this.addInterfaceComponent(status);

		this.setAllLabels();
	}

	/**
	 * The method sets the initial Interface
	 */
	@Override
	public void setInitialInterface() {

		// Makes the Menu Bar
		this.getJMenuBar().updateUI();
		menuBar.setBackground(Color.WHITE);
		menuBar.setForeground(Color.BLACK);
		menuBar.removeAll();
		menuBar.add(initMenuFile());
		menuBar.add(initMenuHelp());

		// Makes the North ToolBar
		toolPanelN.removeAll();
		toolPanelN.setLayout(new BoxLayout(toolPanelN, BoxLayout.LINE_AXIS));
		toolPanelN.setPreferredSize(new Dimension(100,35));

		// Makes the East Toolbar
		toolPanelE.removeAll();
		toolPanelE.setLayout(new BoxLayout(toolPanelE, BoxLayout.Y_AXIS));
		toolPanelE.setPreferredSize(new Dimension(35,100));

		// Makes the West Toolbar
		toolPanelW.removeAll();
		toolPanelW.setLayout(new BoxLayout(toolPanelW, BoxLayout.Y_AXIS));
		toolPanelW.setPreferredSize(new Dimension(35,100));

		// Updates the desktop
		desktop.removeAll();
		desktop.setBackground(Color.LIGHT_GRAY);
		desktop.repaint();
		desktop.updateUI();
		this.repaint();
	}

	/** Returns the cmdUndo. */
	public UndoCommand getUndoCmd(){
		return this.cmdUndo;
	}

	/** Returns the cmdRedo. */
	public RedoCommand getRedoCmd(){
		return this.cmdRedo;
	}

	/** Return the last command executed. */
	public Command getLastCommand(){
		return this.cmdUndo.getLast();
	}	

	/** Adds a Command to the undoList.
	 * @param cmd a the desired command
	 **/
	@Override
	public void addToUndo(Command cmd){
		cmdUndo.add(cmd);
	}

	/** Adds a Command to the redoList.
	 * @param cmd a the desired command
	 */
	@Override
	public void addToRedo(Command cmd){
		cmdRedo.add(cmd);
	}

	/** Disables the redo command.*/
	@Override
	public void nothingToRedo() {
		cmdRedo.clear();
	}

	/** Disables the undo command.*/
	@Override
	public void nothingToUndo(){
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

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.commons.view.Interface#addOutputText(java.lang.String)
	 */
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


	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.commons.view.Interface#addMenu(java.util.ArrayList)
	 */
	@Override
	public void addMenu(ArrayList<JMenu> menus) {
		menuBar.setBackground(Color.WHITE);
		menuBar.setForeground(Color.BLACK);
		menuBar.removeAll();
		menuBar.add(getMenuFile());
		for (JMenu menu : menus) {
			menuBar.add(menu);
		}
		menuBar.add(getMenuHelp());
		menuBar.updateUI();
		menuBar.repaint();
		this.repaint();
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.commons.view.Interface#addMenu(javax.swing.JMenu)
	 */
	@Override
	public void addMenu(JMenu menu) {
		menuBar.add(menu);
		menuBar.repaint();
		this.repaint();
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.commons.view.Interface#addToolbar(java.util.ArrayList)
	 */
	@Override
	public void addToolbar(ArrayList<JToolBar> tbs) {
		toolPanelN.removeAll();
		toolPanelN.setLayout(new BoxLayout(toolPanelN, BoxLayout.LINE_AXIS));
		for (JToolBar tb : tbs) {
			tb.setOrientation(SwingConstants.HORIZONTAL);
			toolPanelN.add(tb);
		}
		toolPanelN.updateUI();
		toolPanelN.repaint();
		this.repaint();
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.commons.view.Interface#addToolbar(javax.swing.JToolBar)
	 */
	@Override
	public void addToolbar(JToolBar tb) {
		tb.setOrientation(SwingConstants.HORIZONTAL);
		toolPanelN.add(tb);
		this.repaint();
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.commons.view.Interface#addToolbar(java.util.ArrayList, int)
	 */
	@Override
	public void addToolbar(ArrayList<JToolBar> tbs, int position) {
		if (position == InsaneConstants.TOOLBAR_NORTH) {
			toolPanelN.removeAll();
			this.addToolbar(tbs);
		}
		else if (position == InsaneConstants.TOOLBAR_EAST) {
			toolPanelE.removeAll();
			toolPanelE.setLayout(new BoxLayout(toolPanelE, BoxLayout.Y_AXIS));
			for (JToolBar tb : tbs) {
				tb.setOrientation(SwingConstants.VERTICAL);
				toolPanelE.add(tb);
			}
			toolPanelE.updateUI();
			toolPanelE.repaint();
		}
		else if (position == InsaneConstants.TOOLBAR_WEST) {
			toolPanelW.removeAll();
			toolPanelW.setLayout(new BoxLayout(toolPanelW, BoxLayout.Y_AXIS));
			for (JToolBar tb : tbs) {
				tb.setOrientation(SwingConstants.VERTICAL);
				toolPanelW.add(tb);
			}
			toolPanelW.updateUI();
			toolPanelW.repaint();
		}
		this.repaint();
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.commons.view.Interface#addToolbar(javax.swing.JToolBar, int)
	 */
	@Override
	public void addToolbar(JToolBar tb, int position) {
		if (position == InsaneConstants.TOOLBAR_NORTH) {
			this.addToolbar(tb);
		}
		else if (position == InsaneConstants.TOOLBAR_EAST) {
			tb.setOrientation(SwingConstants.VERTICAL);
			toolPanelE.add(tb);
		}
		else if (position == InsaneConstants.TOOLBAR_WEST) {
			tb.setOrientation(SwingConstants.VERTICAL);
			toolPanelW.add(tb);
		}
		this.repaint();
	}

//	public void setHelp(String helpSetName) {
//		// Finds the HelpSet file
//		ClassLoader loader = InsaneInterface.class.getClassLoader();
//		try {
//			URL url = HelpSet.findHelpSet(loader, helpSetName, currentLocale);
//			helpset = new HelpSet(loader, url);
//
//		} catch (Exception e) {
//			ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichFull", currentLocale);
//			this.addOutputText("HelpSet " + helpSetName + " " + bundle.getString("gNotFound"));
//		}
//		// Creates HelpBroker
//		helpBroker = helpset.createHelpBroker();
//		// Sets the font and size
//		helpBroker.setFont(UIManager.getFont("Courier"));
//	}

//	/**
//	 * Shows its InsaneInterface's help
//	 */
//	public void showHelp(){
//		helpBroker.setDisplayed(true);
//	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.commons.view.Interface#setAllLabels()
	 */
	@Override
	public void setAllLabels(){

		//this.setHelp("br/ufmg/dees/insane/help/helpset.hs");

		for (InterfaceComponent ic : this.getInterfaceComponents()) {
			ic.setAllLabels(this.currentLocale);
		}

		ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichFull", currentLocale);

		// Menu itens
		menuLanguages.setMnemonic(Integer.parseInt(bundle.getString("mneLanguageS")));
		menuLanguages.setText(bundle.getString("mLanguageS"));

		menuFile.setText(bundle.getString("mFile"));
		menuOpen.setText(bundle.getString("mOpen"));
		menuImport.setText(bundle.getString("mImport"));
		menuLoad.setText(bundle.getString("mLoad"));
		itemNew.setText(bundle.getString("itmNew"));
		itemOpenGeometry.setText(bundle.getString("itmOpenGeometry"));
		itemOpenMesh.setText(bundle.getString("itmOpenMesh"));
		itemOpenSolution.setText(bundle.getString("itmOpenSolution"));
		itemOpenResults.setText(bundle.getString("itmOpenResults"));
		itemSave.setText(bundle.getString("itmSave"));
		itemSaveAs.setText(bundle.getString("itmSaveAs"));
		itemLearnSolutionXMLFiles.setText(bundle.getString("itmLearnSolutionXMLFiles"));
		itemFemBinaryFiles.setText(bundle.getString("itmFemBinFiles"));
		itemPostpXMLFiles.setText(bundle.getString("itmPostpXMLFiles"));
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

		//Setting menu Open
		menuOpen.add(itemOpenGeometry);
		itemOpenGeometry.removeListeners();
		itemOpenGeometry.addActionListener(this);
		itemOpenGeometry.setMnemonic(KeyEvent.VK_G);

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
		itemLearnSolutionXMLFiles.addActionListener(this);
		itemLearnSolutionXMLFiles.setMnemonic(KeyEvent.VK_Q);
		
		
		menuImport.add(itemFemBinaryFiles);
		itemFemBinaryFiles.addActionListener(this);
		itemFemBinaryFiles.setMnemonic(KeyEvent.VK_F);

		menuImport.add(itemPostpXMLFiles);
		itemPostpXMLFiles.addActionListener(this);
		itemPostpXMLFiles.setMnemonic(KeyEvent.VK_P);

		menuLoad.add(itemLoadFemBinFiles);
		itemLoadFemBinFiles.addActionListener(this);
		itemLoadFemBinFiles.setMnemonic(KeyEvent.VK_T);

		menuLoad.add(itemLoadPostpXMLFile);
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
	 * Returns the Help menu
	 * @return the Help menu
	 */
	private JMenu getMenuHelp(){
		return menuHelp;
	}

	/**
	 * Returns the File menu
	 * @return the File menu
	 */
	public JMenu getMenuFile() {
		return menuFile;
	}

	/**
	 * Returns the Open menu
	 * @return the Open menu
	 */
	public JMenu getMenuOpen() {
		return menuOpen;
	}

	/**
	 * Returns the itemClose CmdMenu
	 * @return the itemClose CmdMenu
	 */
	public CmdMenu getItemClose() {
		return itemClose;
	}

	/**
	 * Returns the itemExit CmdMenu
	 * @return the itemExit CmdMenu
	 */
	public CmdMenu getItemExit() {
		return itemExit;
	}

	/**
	 * Returns the itemNew CmdMenu
	 * @return the itemNew CmdMenu
	 */
	public CmdMenu getItemNew() {
		return itemNew;
	}


	/**
	 * Returns the itemNew CmdMenu
	 * @return the itemNew CmdMenu
	 */
	public CmdMenu getItemOpenGeometry() {
		return itemOpenGeometry;
	}

	/**
	 * Returns the itemOpenMesh CmdMenu
	 * @return the itemOpenMesh CmdMenu
	 */
	public CmdMenu getItemOpenMesh() {
		return itemOpenMesh;
	}

	/**
	 * Returns the itemOpenResults CmdMenu
	 * @return the itemOpenResults CmdMenu
	 */
	public CmdMenu getItemOpenResults() {
		return itemOpenResults;
	}

	/**
	 * Returns the itemOpenSolution CmdMenu
	 * @return the itemOpenSolution CmdMenu
	 */
	public CmdMenu getItemOpenSolution() {
		return itemOpenSolution;
	}

	/**
	 * Returns the itemSave CmdMenu
	 * @return the itemSave CmdMenu
	 */
	public CmdMenu getItemSave() {
		return itemSave;
	}

	/**
	 * Returns the itemSaveAs CmdMenu
	 * @return the itemSaveAs CmdMenu
	 */
	public CmdMenu getItemSaveAs() {
		return itemSaveAs;
	}
	
	public CmdMenu getitemLearnSolutionXMLFiles() {
		return itemLearnSolutionXMLFiles;
	}

	public void setitemLearnSolutionXMLFiles(CmdMenu itemLearnSolutionXMLFiles) {
		InsaneInterface.itemLearnSolutionXMLFiles = itemLearnSolutionXMLFiles;
	}
	

	public CmdMenu getItemFemBinaryFiles() {
		return itemFemBinaryFiles;
	}

	public void setItemFemBinaryFiles(CmdMenu itemFemBinaryFiles) {
		InsaneInterface.itemFemBinaryFiles = itemFemBinaryFiles;
	}

	public CmdMenu getItemLoadFemBinFiles() {
		return itemLoadFemBinFiles;
	}

	public void setItemLoadFemBinFiles(CmdMenu itemLoadFemBinFiles) {
		InsaneInterface.itemLoadFemBinFiles = itemLoadFemBinFiles;
	}

	public CmdMenu getItemLoadPostpXMLFile() {
		return itemLoadPostpXMLFile;
	}

	public void setItemLoadPostpXMLFile(CmdMenu itemLoadPostpXMLFile) {
		InsaneInterface.itemLoadPostpXMLFile = itemLoadPostpXMLFile;
	}

	public CmdMenu getItemPostpXMLFiles() {
		return itemPostpXMLFiles;
	}

	public void setItemPostpXMLFiles(CmdMenu itemPostpXMLFiles) {
		InsaneInterface.itemPostpXMLFiles = itemPostpXMLFiles;
	}

	public CmdMenu getItemPostpModelList() {
		return itemPostpModelList;
	}

	public void setItemPostpModelList(CmdMenu itemPostpModelList) {
		this.itemPostpModelList = itemPostpModelList;
	}

//	****************************************************************************	
}// end class
