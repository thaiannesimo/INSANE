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
package br.ufmg.dees.insane.ui.rich.full.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.net.URL;
import java.util.ArrayList;
import java.util.Locale;
import java.util.ResourceBundle;

import javax.help.HelpBroker;
import javax.help.HelpSet;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JToolBar;
import javax.swing.KeyStroke;
import javax.swing.UIManager;
import javax.swing.WindowConstants;

import br.ufmg.dees.insane.commons.InsaneConstants;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.CmdButton;
import br.ufmg.dees.insane.commons.view.CmdMenu;
import br.ufmg.dees.insane.commons.view.Interface;
import br.ufmg.dees.insane.commons.view.InterfaceComponent;
import br.ufmg.dees.insane.commons.view.SplashScreen;
import br.ufmg.dees.insane.ui.rich.full.Insane;
import br.ufmg.dees.insane.ui.rich.full.view.command.AboutCommand;
import br.ufmg.dees.insane.ui.rich.full.view.command.BugReportCommand;
import br.ufmg.dees.insane.ui.rich.full.view.command.HelpTopicsCommand;
import br.ufmg.dees.insane.ui.rich.full.view.command.SetToEnglishCommand;
import br.ufmg.dees.insane.ui.rich.full.view.command.SetToPortugueseCommand;
import br.ufmg.dees.insane.ui.rich.full.view.command.TestInternalInterface2Command;
import br.ufmg.dees.insane.ui.rich.full.view.command.TestInternalInterfaceCommand;

public class InsaneInterface extends Interface {

	private static final long serialVersionUID = 1L;
		
	//Commands
	private Command englishCmd = new SetToEnglishCommand(this);
	private Command portugueseCmd = new SetToPortugueseCommand(this);
	private Command helpTopicsCmd = new HelpTopicsCommand(this);
	private Command bugReportCmd = new BugReportCommand(this);
	private Command aboutCmd = new AboutCommand(this);

	// Menus
	// Menu File
	private JMenu menuFile = new JMenu();
	private CmdMenu itemNew = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/New16.gif")));
	private CmdMenu itemOpen = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Open16.gif")));
	private CmdMenu itemSave = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Save16.gif")));
	private CmdMenu itemSaveAs = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SaveAs16.gif")));
	private CmdMenu itemClose = new CmdMenu();
	private CmdMenu itemPrint = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Print16.gif")));
	private CmdMenu itemExit = new CmdMenu();

	// Menu Settings
	private JMenu menuSettings = new JMenu();
	private CmdMenu itemSettings = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Settings16.gif")));
	private JMenu menuLanguages = new JMenu();
	private CmdMenu itemEnglish = new CmdMenu("English", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/en.gif")));
	private CmdMenu itemPortuguese = new CmdMenu("Portugu\u00eas", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/pt.gif")));

	// Menu Help
	private JMenu menuHelp = new JMenu();
	private CmdMenu itemHelpTopics = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Help16.gif")));
	private CmdMenu itemBugReport = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Bug16.gif")));
	private CmdMenu itemAbout = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/About16.gif")));

	// ToolBars
	// ToolBar File
	private JToolBar fileToolBar = new JToolBar();
	private CmdButton btnNew = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/New16.gif")));
	private CmdButton btnOpen = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Open16.gif")));
	private CmdButton btnSave = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Save16.gif")));
	private CmdButton btnSaveAs = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SaveAs16.gif")));
	private CmdButton btnPrint = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SaveAs16.gif")));

	// Componentes JavaHelp
	private HelpSet helpset;
	private HelpBroker helpBroker;
	
	//Status bar
	private StatusBar status = new StatusBar(this);
	
	//Test ToolBar - DELETE
	private JToolBar testToolBarE = new JToolBar(JToolBar.VERTICAL);
	private CmdButton btnTestE = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Temp16.gif")));
	private JToolBar testToolBarW = new JToolBar(JToolBar.VERTICAL);
	private CmdButton btnTestW = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Temp16.gif")));
	private Command testCmd = new TestInternalInterfaceCommand(this);
	private Command test2Cmd = new TestInternalInterface2Command(this);
	
	/**
	 * The constructor method. <br>
	 * Calls the init() method throwing an exception.
	 */
	public InsaneInterface(Locale locale) {
		Insane.advanceSplashProgress();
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
		this.setSize(Toolkit.getDefaultToolkit().getScreenSize().width - 100, Toolkit.getDefaultToolkit().getScreenSize().height-100);
		this.setSize(new Dimension(800, 640));
		this.setExtendedState(JFrame.MAXIMIZED_BOTH);

		this.getContentPane().setLayout(new BorderLayout());
		this.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
		this.addWindowListener(new WindowAdapter() {
			public void windowClosing(WindowEvent e) {
				System.exit(JFrame.EXIT_ON_CLOSE);
			}
		} );

		Insane.advanceSplashProgress();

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
		this.setInitialInterface();
	}

	/**
	 * The method sets the initial Interface
	 */
	public void setInitialInterface() {

		// Makes the Menu Bar
		this.getJMenuBar().updateUI();
		menuBar.setBackground(Color.WHITE);
		menuBar.setForeground(Color.BLACK);
		menuBar.removeAll();
		menuBar.add(initMenuFile());
		menuBar.add(initMenuSettings());
		menuBar.add(initMenuHelp());

		// Makes the North ToolBar
		toolPanelN.removeAll();
		toolPanelN.setLayout(new BoxLayout(toolPanelN, BoxLayout.LINE_AXIS));
		toolPanelN.add(initToolBarFile());
		
		// Makes the East Toolbar
        toolPanelE.removeAll();
		toolPanelE.setLayout(new BoxLayout(toolPanelE, BoxLayout.Y_AXIS));
        toolPanelE.add(initTestToolBarE());
        
        // Makes the West Toolbar
        toolPanelW.removeAll();
		toolPanelW.setLayout(new BoxLayout(toolPanelW, BoxLayout.Y_AXIS));
        toolPanelW.add(initTestToolBarW());

		// Updates the desktop
		desktop.removeAll();
		desktop.setBackground(Color.LIGHT_GRAY);
		desktop.repaint();
		desktop.updateUI();

		this.repaint();
	}

	/** Adds a Command to the undoList.
	 * @param cmd a the desired command
	 **/
	public void addToUndo(Command cmd) {

	}

	/** Adds a Command to the redoList.
	 * @param cmd a the desired command
	 */
	public void addToRedo(Command cmd) {

	}

	/** Disables the redo command.*/
	public void nothingToRedo() {

	}

	/** Disables the undo command.*/
	public void nothingToUndo() {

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
	public void addMenu(ArrayList<JMenu> menus) {
		menuBar.setBackground(Color.WHITE);
		menuBar.setForeground(Color.BLACK);
		menuBar.removeAll();
		
		menuBar.add(getMenuFile());
		for (JMenu menu : menus) {
			menuBar.add(menu);
		}
		menuBar.add(getMenuSettings());
		menuBar.add(getMenuHelp());
		
		this.repaint();
	}
	
	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.commons.view.Interface#addMenu(javax.swing.JMenu)
	 */
	public void addMenu(JMenu menu) {
		menuBar.add(menu);
		this.repaint();
	}
	
	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.commons.view.Interface#addToolbar(java.util.ArrayList)
	 */
	public void addToolbar(ArrayList<JToolBar> tbs) {
		toolPanelN.removeAll();
		toolPanelN.setLayout(new BoxLayout(toolPanelN, BoxLayout.LINE_AXIS));
		toolPanelN.add(getToolBarFile());
		for (JToolBar tb : tbs) {
			tb.setOrientation(JToolBar.HORIZONTAL);
			toolPanelN.add(tb);
		}
		this.repaint();
	}
	
	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.commons.view.Interface#addToolbar(javax.swing.JToolBar)
	 */
	public void addToolbar(JToolBar tb) {
		tb.setOrientation(JToolBar.HORIZONTAL);
		toolPanelN.add(tb);
		this.repaint();
	}
	
	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.commons.view.Interface#addToolbar(java.util.ArrayList, int)
	 */
	public void addToolbar(ArrayList<JToolBar> tbs, int position) {
		if (position == InsaneConstants.TOOLBAR_NORTH) {
			this.addToolbar(tbs);
		}
		else if (position == InsaneConstants.TOOLBAR_EAST) {
			toolPanelE.removeAll();
			toolPanelE.setLayout(new BoxLayout(toolPanelE, BoxLayout.Y_AXIS));
	        toolPanelE.add(getTestToolBarE());
	        for (JToolBar tb : tbs) {
	        	tb.setOrientation(JToolBar.VERTICAL);
				toolPanelE.add(tb);
			}
		}
		else if (position == InsaneConstants.TOOLBAR_WEST) {
			toolPanelW.removeAll();
			toolPanelW.setLayout(new BoxLayout(toolPanelW, BoxLayout.Y_AXIS));
	        toolPanelW.add(getTestToolBarW());
	        for (JToolBar tb : tbs) {
	        	tb.setOrientation(JToolBar.VERTICAL);
	        	toolPanelW.add(tb);
			}
		}
		this.repaint();
	}
    
	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.commons.view.Interface#addToolbar(javax.swing.JToolBar, int)
	 */
	public void addToolbar(JToolBar tb, int position) {
		if (position == InsaneConstants.TOOLBAR_NORTH) {
			this.addToolbar(tb);
		}
		else if (position == InsaneConstants.TOOLBAR_EAST) {
			tb.setOrientation(JToolBar.VERTICAL);
			toolPanelE.add(tb);
		}
		else if (position == InsaneConstants.TOOLBAR_WEST) {
			tb.setOrientation(JToolBar.VERTICAL);
	        toolPanelW.add(tb);
		}
		this.repaint();
	}
	
	public void setHelp(String helpSetName) {
		// Finds the HelpSet file
		ClassLoader loader = InsaneInterface.class.getClassLoader();
		try {
			URL url = HelpSet.findHelpSet(loader, helpSetName, currentLocale);
			helpset = new HelpSet(loader, url);
			
		} catch (Exception e) {
			ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.InsaneLangPack-ui-rich-full", currentLocale);
			this.addOutputText("HelpSet " + helpSetName + " " + bundle.getString("gNotFound"));
		}
		// Creates HelpBroker
		helpBroker = helpset.createHelpBroker();
		// Sets the font and size
		helpBroker.setFont(UIManager.getFont("Courier"));
	}
	
	/**
	 * Shows its InsaneInterface's help
	 */
	public void showHelp(){
		helpBroker.setDisplayed(true);
	}
	
	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.commons.view.Interface#setAllLabels()
	 */
	public void setAllLabels(){
		
		this.setHelp("br/ufmg/dees/insane/help/helpset.hs");
		
		for (InterfaceComponent ic : this.getInterfaceComponents()) {
			ic.setAllLabels(this.currentLocale);
		}
		
		ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.InsaneLangPack-ui-rich-full", currentLocale);
		
		// Menu itens
		menuFile.setText(bundle.getString("mFile"));
		menuFile.setMnemonic(Integer.parseInt(bundle.getString("mneFile")));
		itemNew.setText(bundle.getString("mNew"));
		itemNew.setMnemonic(Integer.parseInt(bundle.getString("mneNew")));
		itemOpen.setText(bundle.getString("mOpen"));
		itemOpen.setMnemonic(Integer.parseInt(bundle.getString("mneOpen")));
		itemSave.setText(bundle.getString("mSave"));
		itemSave.setMnemonic(Integer.parseInt(bundle.getString("mneSave")));
		itemSaveAs.setText(bundle.getString("mSaveAs"));
		itemSaveAs.setMnemonic(Integer.parseInt(bundle.getString("mneSaveAs")));
		itemClose.setText(bundle.getString("mClose"));
		itemClose.setMnemonic(Integer.parseInt(bundle.getString("mneClose")));
		itemPrint.setText(bundle.getString("mPrint"));
		itemPrint.setMnemonic(Integer.parseInt(bundle.getString("mnePrint")));
		itemExit.setText(bundle.getString("mExit"));
		itemExit.setMnemonic(Integer.parseInt(bundle.getString("mneExit")));

		menuSettings.setMnemonic(Integer.parseInt(bundle.getString("mneSettings")));
		menuSettings.setText(bundle.getString("mSettings"));
		itemSettings.setMnemonic(Integer.parseInt(bundle.getString("mneSettings")));
		itemSettings.setText(bundle.getString("mSettings"));
		menuLanguages.setMnemonic(Integer.parseInt(bundle.getString("mneLanguageS")));
		menuLanguages.setText(bundle.getString("mLanguageS"));

		menuHelp.setMnemonic(Integer.parseInt(bundle.getString("mneHelp")));
		menuHelp.setText(bundle.getString("mHelp"));
		itemHelpTopics.setMnemonic(Integer.parseInt(bundle.getString("mneHelpTopics")));
		itemHelpTopics.setText(bundle.getString("mHelpTopics"));
		itemBugReport.setMnemonic(Integer.parseInt(bundle.getString("mneBugReport")));
		itemBugReport.setText(bundle.getString("mBugReport"));
		itemAbout.setMnemonic(Integer.parseInt(bundle.getString("mneAbout")));
		itemAbout.setText(bundle.getString("mAbout"));

		// Toolbar
		btnNew.setToolTipText(bundle.getString("tNew"));
		btnOpen.setToolTipText(bundle.getString("tOpen"));
		btnSave.setToolTipText(bundle.getString("tSave"));
		btnSaveAs.setToolTipText(bundle.getString("tSaveAs"));
		btnPrint.setToolTipText(bundle.getString("tPrint"));
		
		this.repaint();
	}

	/** 
	 * Makes the File menu with its components.
	 * @return The File menu
	 */
	private JMenu initMenuFile() {
		menuFile.setMnemonic(KeyEvent.VK_F);
		menuFile.add(itemNew);	    
//		itemNew.setCommand(cmdNewModel);
		itemNew.addActionListener(this);
		itemNew.setMnemonic(KeyEvent.VK_N);
		itemNew.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_N, ActionEvent.CTRL_MASK));    

		menuFile.add(itemOpen);
//		itemOpen.setCommand(cmdOpen);
		itemOpen.addActionListener(this);
		itemOpen.setMnemonic(KeyEvent.VK_O);
		itemOpen.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_O, ActionEvent.CTRL_MASK));

		menuFile.add(itemSave);
//		itemSave.setCommand(cmdSaveFile);
		itemSave.addActionListener(this);
		itemSave.setMnemonic(KeyEvent.VK_S);
		itemSave.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, ActionEvent.CTRL_MASK));

		menuFile.add(itemSaveAs);
//		itemSaveAs.setCommand(cmdSaveFileAs);
		itemSaveAs.addActionListener(this);
		itemSaveAs.setMnemonic(KeyEvent.VK_A);
		itemSaveAs.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, ActionEvent.SHIFT_MASK));

		menuFile.addSeparator(); 	

		menuFile.add(itemClose);
//		itemClose.setCommand(cmdClose);
		itemClose.addActionListener(this);
		itemClose.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_W, ActionEvent.CTRL_MASK));        	

		menuFile.addSeparator();

		menuFile.add(itemPrint);
		//itemPrint.setCommand(printCmd);
		itemPrint.setEnabled(false);
		itemPrint.addActionListener(this);
		itemPrint.setMnemonic(KeyEvent.VK_P);
		itemPrint.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_P, ActionEvent.CTRL_MASK));

		menuFile.addSeparator();

		menuFile.add(itemExit);
//		itemExit.setCommand(cmdExit);
		itemExit.addActionListener(this);
		itemExit.setMnemonic(KeyEvent.VK_X);
		itemPrint.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Q, ActionEvent.CTRL_MASK));

		return menuFile;
	}

	/** 
	 * Makes the ToolBar File with its components.
	 * @return The File toolbar
	 */
	private JToolBar initToolBarFile() {   
		fileToolBar.setFloatable(false);
		
		fileToolBar.add(btnNew);
//		btnNew.setCommand(cmdNewModel);
		btnNew.addActionListener(this);    	  

		fileToolBar.add(btnOpen);
//		btnOpen.setCommand(cmdOpen);
		btnOpen.addActionListener(this);

		fileToolBar.add(btnSave);
//		btnSave.setCommand(cmdSaveFile);
		btnSave.addActionListener(this);

		fileToolBar.add(btnSaveAs);
//		btnSaveAs.setCommand(cmdSaveFileAs);
		btnSaveAs.addActionListener(this);

		return fileToolBar;
	}

	/** 
	 * Makes the Settings menu with its components.
	 * @return The Settings menu
	 */
	private JMenu initMenuSettings() {
		menuSettings.add(itemSettings);
//		itemSettings.setCommand(settingsCmd);
		itemSettings.addActionListener(this);

		itemEnglish.setCommand(englishCmd);
		itemEnglish.addActionListener(this);
		itemEnglish.setMnemonic(KeyEvent.VK_E);
		menuLanguages.add(itemEnglish);

		itemPortuguese.setCommand(portugueseCmd);
		itemPortuguese.addActionListener(this);
		itemEnglish.setMnemonic(KeyEvent.VK_P);
		menuLanguages.add(itemPortuguese);

		menuSettings.add(menuLanguages);

		return menuSettings;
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

		menuHelp.add(itemBugReport);
		itemBugReport.setCommand(bugReportCmd);
		itemBugReport.addActionListener(this);

		menuHelp.add(itemAbout);
		itemAbout.setCommand(aboutCmd);
		itemAbout.addActionListener(this);

		return menuHelp;
	}
	
	/**
	 * Test Method - TO BE DELETED
	 * @return a test toolbar
	 */
	private JToolBar initTestToolBarE() {   
		testToolBarE.setFloatable(true);
		btnTestE.setCommand(testCmd);
		btnTestE.addActionListener(this);
		testToolBarE.add(btnTestE);
		return testToolBarE;
	}
	
	/**
	 * Test Method - TO BE DELETED
	 * @return a test toolbar
	 */
	private JToolBar initTestToolBarW() {
		testToolBarW.setFloatable(true);
		btnTestW.setCommand(test2Cmd);
		btnTestW.addActionListener(this);
		testToolBarW.add(btnTestW);
		return testToolBarW;
	}
	
	/**
	 * Returns the File menu
	 * @return the File menu
	 */
	private JMenu getMenuFile(){
		return menuFile;
	}
	
	/**
	 * Returns the Settings menu
	 * @return the Settings menu
	 */
	private JMenu getMenuSettings(){
		return menuSettings;
	}
	
	/**
	 * Returns the Help menu
	 * @return the Help menu
	 */
	private JMenu getMenuHelp(){
		return menuHelp;
	}
	
	/**
	 * Returns the File toolbar
	 * @return the File toolbar
	 */
	private JToolBar getToolBarFile(){
		return fileToolBar;
	}
	
	/**
	 * TEST METHOD - TO BE DELETE
	 * @return the File toolbar
	 */
	private JToolBar getTestToolBarE(){
		return testToolBarE;
	}
	
	/**
	 * TEST METHOD - TO BE DELETE
	 * @return the File toolbar
	 */
	private JToolBar getTestToolBarW(){
		return testToolBarW;
	}
	
}
