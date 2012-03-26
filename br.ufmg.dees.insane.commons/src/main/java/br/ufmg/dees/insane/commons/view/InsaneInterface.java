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
import java.awt.Font;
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
	private static InsaneDesktopPane desktopPane = new InsaneDesktopPane();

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
	private final JMenu menuResults = new JMenu("Open Results");
	private final CmdMenu itemNew = new CmdMenu("New", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/New16.gif")));
	private final CmdMenu itemOpen = new CmdMenu("Open...");
	private final CmdMenu itemOpenGeometry = new CmdMenu("Geometry");
	private final CmdMenu itemOpenMesh = new CmdMenu("Mesh");
	private final CmdMenu itemOpenSolution = new CmdMenu("Solution");
	private final CmdMenu itemOpenAttributes = new CmdMenu("Attributes");
	private final CmdMenu itemOpenCrossSection = new CmdMenu("Cross Section");
	private final CmdMenu itemOpenJOGLResults = new CmdMenu("JOGL Results");
	private final CmdMenu itemOpenLinearAnalysisResults = new CmdMenu("Linear Analysis");
	private final CmdMenu itemOpenNonLinearAnalysisResults = new CmdMenu("Non-Linear Analysis");
	private final CmdMenu itemOpenInfluenceLine = new CmdMenu("Influence Line");
	private final CmdMenu itemOpenModalAnalysisResults = new CmdMenu("Modal Analysis");
	private final CmdMenu itemSave = new CmdMenu("Save", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Save16.gif")));
	private final CmdMenu itemSaveAs = new CmdMenu("Save as", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Save16.gif")));
	private final JMenu menuImport = new JMenu("Import");
	private static CmdMenu itemLearnSolutionXMLFiles = new CmdMenu("Learn Solution XML File", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Import16.gif")));
	private static CmdMenu itemFemBinaryFiles = new CmdMenu("Fem Model Binary File", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Import16.gif")));
	private static CmdMenu itemPostpXMLFiles = new CmdMenu("Postp Model XML File", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Import16.gif")));
	private static CmdMenu itemGfemXMLFiles = new CmdMenu("GFEM Model XML File", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Import16.gif")));
	private static CmdMenu itemAnsysToInsaneFiles = new CmdMenu("Ansys Files To Attributes", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Import16.gif")));
	private static CmdMenu itemImportSettings = new CmdMenu("Import Settings", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ImportSettings.gif")));
	private final JMenu menuLoad = new JMenu("Load Data");
	private static CmdMenu itemLoadFemBinFiles = new CmdMenu("...  Fem Model Binary Files", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Import16.gif")));
	private static CmdMenu itemLoadPostpXMLFile = new CmdMenu("...  Postp Model XML Files");
	private CmdMenu itemPostpModelList = new CmdMenu("Postp Models");
	private final CmdMenu itemClose = new CmdMenu("Close");
	private final CmdMenu itemExit = new CmdMenu("Exit");

	// Menu FEM
	private final JMenu menuFEM = new JMenu("FEM");
	private final JMenu menuStaticLinearAnalysis = new JMenu("Static Linear Analysis");
	private final CmdMenu itemPlaneFrame = new CmdMenu("Plane Frame");

	// Menu Help
	private final JMenu menuHelp = new JMenu();
	private final JMenu menuLanguages = new JMenu();
	private final CmdMenu itemEnglish = new CmdMenu("English", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/en.gif")));
	private final CmdMenu itemPortuguese = new CmdMenu("Portugu\u00eas", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/pt.gif")));
	private final CmdMenu itemHelpTopics = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Help16.gif")));
	private final CmdMenu itemBugReport = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Bug16.gif")));
	private final CmdMenu itemAbout = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/About16.gif")));
	private boolean initialized = false;

	// ToolBars
	// Add toolbars here

	// Componentes JavaHelp
	// private HelpSet helpset;
	// private HelpBroker helpBroker;

	// Initial Interface (INSANE tools + Models)
	// INSANE tools
	private final CmdMenu toolCrossSection = new CmdMenu("Cross Section");
	private final CmdMenu toolMesh = new CmdMenu("FEM Mesh");
	private final CmdMenu toolSolverFromFile = new CmdMenu("Solver");
	private final CmdMenu toolPosFromFile = new CmdMenu("View Results");
	private final CmdMenu toolLearn = new CmdMenu("Learn FEM");

	// INSANE Models
	private final CmdMenu toolLinearFrameModels = new CmdMenu("Frames");
	private final CmdMenu toolLinarPlaneModels = new CmdMenu("Planes");
	private final CmdMenu toolLinearPlateModels = new CmdMenu("Plates");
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

		this.initInitialDesktopPane();
		this.getContentPane().add(this.getDesktop(), BorderLayout.CENTER);

		this.addInterfaceComponent(status);

		this.setAllLabels();

		//		 ToolTipManager.sharedInstance().setEnabled(false);
	}

	/** {@inheritDoc} */
	@Override
	public void initDesktopPane() {
		Image background = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Desktop.gif"));
		desktopPane.setImage(background);
		desktopPane.setPositionX(InsaneDesktopPane.CENTRE);
		desktopPane.setPositionY(InsaneDesktopPane.CENTRE);
		this.setDesktop(desktopPane);
		this.getDesktop().setLayout(null);
		this.getDesktop().setDragMode(JDesktopPane.OUTLINE_DRAG_MODE);
		this.getDesktop().setOpaque(true);
	}

	public void initInitialDesktopPane() {
		Image background = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Desktop.gif"));
		desktopPane.setImage(background);
		desktopPane.setPositionX(InsaneDesktopPane.LEFT + 25);
		desktopPane.setPositionY(InsaneDesktopPane.TOP + 35);
		this.setDesktop(desktopPane);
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
		this.getJMenuBar().add(initMenuFEM());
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
		this.getJMenuBar().add(initMenuFEM());
		this.getJMenuBar().add(initMenuHelp());

		// Updates the desktop
		Color backColor = new Color(240, 240, 240);
		Font titleFont = new Font(Font.SERIF, Font.BOLD, 12);
		Font toolFont = new Font(Font.SERIF, Font.ITALIC, 12);
		this.getDesktop().removeAll();
		this.getDesktop().setBackground(backColor);
		this.getDesktop().repaint();
		this.getDesktop().updateUI();
		this.repaint();
		this.getDesktop().setLayout(null);

		// Static Linear Analysis of:
		JLabel title1 = new JLabel("Static Linear Analysis of:");
		title1.setBounds(350, 50, 200, 20);
		title1.setBackground(backColor);
		title1.setFont(titleFont);
		this.getDesktop().add(title1);

		// Frames
		ImageIcon img11 = new ImageIcon(Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/frameBeamModel.gif")));
		JLabel ico11 = new JLabel();
		ico11.setIcon(img11);
		ico11.setBounds(350, 70, 50, 50);
		this.getDesktop().add(ico11);

		this.getToolLinearFrameModels().setBounds(405, 80, 90, 30);
		this.getToolLinearFrameModels().setBackground(backColor);
		this.getToolLinearFrameModels().setBorderPainted(false);
		this.getToolLinearFrameModels().setFont(toolFont);
		this.getToolLinearFrameModels().removeListeners();
		this.getToolLinearFrameModels().addActionListener(this);
		this.getDesktop().add(this.getToolLinearFrameModels());

		// Planes
		ImageIcon img12 = new ImageIcon(Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/frameBeamModel.gif")));
		JLabel ico12 = new JLabel();
		ico12.setIcon(img12);
		ico12.setBounds(500, 70, 50, 50);
		this.getDesktop().add(ico12);

		this.getToolLinearPlaneModels().setBounds(555, 80, 90, 30);
		this.getToolLinearPlaneModels().setBackground(backColor);
		this.getToolLinearPlaneModels().setBorderPainted(false);
		this.getToolLinarPlaneModels().setFont(toolFont);
		this.getToolLinearPlaneModels().removeListeners();
		this.getToolLinearPlaneModels().addActionListener(this);
		this.getToolLinearPlaneModels().setEnabled(false);
		this.getDesktop().add(this.getToolLinearPlaneModels());

		// Plates
		ImageIcon img13 = new ImageIcon(Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/frameBeamModel.gif")));
		JLabel ico13 = new JLabel();
		ico13.setIcon(img13);
		ico13.setBounds(650, 70, 50, 50);
		this.getDesktop().add(ico13);

		this.getToolLinearPlateModels().setBounds(705, 80, 90, 30);
		this.getToolLinearPlateModels().setBackground(backColor);
		this.getToolLinearPlateModels().setBorderPainted(false);
		this.getToolLinearPlateModels().setFont(toolFont);
		this.getToolLinearPlateModels().removeListeners();
		this.getToolLinearPlateModels().addActionListener(this);
		this.getToolLinearPlateModels().setEnabled(false);
		this.getDesktop().add(this.getToolLinearPlateModels());

		// Shells
		ImageIcon img14 = new ImageIcon(Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/frameBeamModel.gif")));
		JLabel ico14 = new JLabel();
		ico14.setIcon(img14);
		ico14.setBounds(800, 70, 50, 50);
		this.getDesktop().add(ico14);

		this.getToolLinearShellModels().setBounds(855, 80, 90, 30);
		this.getToolLinearShellModels().setBackground(backColor);
		this.getToolLinearShellModels().setBorderPainted(false);
		this.getToolLinearShellModels().setFont(toolFont);
		this.getToolLinearShellModels().removeListeners();
		this.getToolLinearShellModels().addActionListener(this);
		this.getToolLinearShellModels().setEnabled(false);
		this.getDesktop().add(this.getToolLinearShellModels());

		// Solids
		ImageIcon img15 = new ImageIcon(Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/frameBeamModel.gif")));
		JLabel ico15 = new JLabel();
		ico15.setIcon(img15);
		ico15.setBounds(950, 70, 50, 50);
		this.getDesktop().add(ico15);

		this.getToolLinearSolidModels().setBounds(1005, 80, 90, 30);
		this.getToolLinearSolidModels().setBackground(backColor);
		this.getToolLinearSolidModels().setBorderPainted(false);
		this.getToolLinearSolidModels().setFont(toolFont);
		this.getToolLinearSolidModels().removeListeners();
		this.getToolLinearSolidModels().addActionListener(this);
		this.getToolLinearSolidModels().setEnabled(false);
		this.getDesktop().add(this.getToolLinearSolidModels());

		// Static Physically Nonlinear Analysis of:
		JLabel title2 = new JLabel("Static Physically Nonlinear Analysis of:");
		title2.setBounds(350, 150, 300, 20);
		title2.setBackground(backColor);
		title2.setFont(titleFont);
		this.getDesktop().add(title2);

		// Frames
		ImageIcon img21 = new ImageIcon(Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/frameBeamModel.gif")));
		JLabel ico21 = new JLabel();
		ico21.setIcon(img21);
		ico21.setBounds(350, 170, 50, 50);
		this.getDesktop().add(ico21);

		this.getToolPhyNonLinearFrameModels().setBounds(405, 180, 90, 30);
		this.getToolPhyNonLinearFrameModels().setBackground(backColor);
		this.getToolPhyNonLinearFrameModels().setBorderPainted(false);
		this.getToolPhyNonLinearFrameModels().setFont(toolFont);
		this.getToolPhyNonLinearFrameModels().removeListeners();
		this.getToolPhyNonLinearFrameModels().addActionListener(this);
		this.getToolPhyNonLinearFrameModels().setEnabled(false);
		this.getDesktop().add(this.getToolPhyNonLinearFrameModels());

		// Planes
		ImageIcon img22 = new ImageIcon(Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/frameBeamModel.gif")));
		JLabel ico22 = new JLabel();
		ico22.setIcon(img22);
		ico22.setBounds(500, 170, 50, 50);
		this.getDesktop().add(ico22);

		this.getToolPhyNonLinarPlaneModels().setBounds(555, 180, 90, 30);
		this.getToolPhyNonLinarPlaneModels().setBackground(backColor);
		this.getToolPhyNonLinarPlaneModels().setBorderPainted(false);
		this.getToolPhyNonLinarPlaneModels().setFont(toolFont);
		this.getToolPhyNonLinarPlaneModels().removeListeners();
		this.getToolPhyNonLinarPlaneModels().addActionListener(this);
		this.getToolPhyNonLinarPlaneModels().setEnabled(false);
		this.getDesktop().add(this.getToolPhyNonLinarPlaneModels());

		// Plates
		ImageIcon img23 = new ImageIcon(Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/frameBeamModel.gif")));
		JLabel ico23 = new JLabel();
		ico23.setIcon(img23);
		ico23.setBounds(650, 170, 50, 50);
		this.getDesktop().add(ico23);

		this.getToolPhyNonLinearPlateModels().setBounds(705, 180, 90, 30);
		this.getToolPhyNonLinearPlateModels().setBackground(backColor);
		this.getToolPhyNonLinearPlateModels().setBorderPainted(false);
		this.getToolPhyNonLinearPlateModels().setFont(toolFont);
		this.getToolPhyNonLinearPlateModels().removeListeners();
		this.getToolPhyNonLinearPlateModels().addActionListener(this);
		this.getToolPhyNonLinearPlateModels().setEnabled(false);
		this.getDesktop().add(this.getToolPhyNonLinearPlateModels());

		// Shells
		ImageIcon img24 = new ImageIcon(Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/frameBeamModel.gif")));
		JLabel ico24 = new JLabel();
		ico24.setIcon(img24);
		ico24.setBounds(800, 170, 50, 50);
		this.getDesktop().add(ico24);

		this.getToolPhyNonLinearShellModels().setBounds(855, 180, 90, 30);
		this.getToolPhyNonLinearShellModels().setBackground(backColor);
		this.getToolPhyNonLinearShellModels().setBorderPainted(false);
		this.getToolPhyNonLinearShellModels().setFont(toolFont);
		this.getToolPhyNonLinearShellModels().removeListeners();
		this.getToolPhyNonLinearShellModels().addActionListener(this);
		this.getToolPhyNonLinearShellModels().setEnabled(false);
		this.getDesktop().add(this.getToolPhyNonLinearShellModels());

		// Solids
		ImageIcon img25 = new ImageIcon(Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/frameBeamModel.gif")));
		JLabel ico25 = new JLabel();
		ico25.setIcon(img25);
		ico25.setBounds(950, 170, 50, 50);
		this.getDesktop().add(ico25);

		this.getToolPhyNonLinearSolidModels().setBounds(1005, 180, 90, 30);
		this.getToolPhyNonLinearSolidModels().setBackground(backColor);
		this.getToolPhyNonLinearSolidModels().setBorderPainted(false);
		this.getToolPhyNonLinearSolidModels().setFont(toolFont);
		this.getToolPhyNonLinearSolidModels().removeListeners();
		this.getToolPhyNonLinearSolidModels().addActionListener(this);
		this.getToolPhyNonLinearSolidModels().setEnabled(false);
		this.getDesktop().add(this.getToolPhyNonLinearSolidModels());

		// Static Geometrically Nonlinear Analysis of:
		JLabel title3 = new JLabel("Static Geometrically Nonlinear Analysis of:");
		title3.setBounds(350, 250, 300, 20);
		title3.setBackground(backColor);
		title3.setFont(titleFont);
		this.getDesktop().add(title3);

		// Frames
		ImageIcon img31 = new ImageIcon(Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/frameBeamModel.gif")));
		JLabel ico31 = new JLabel();
		ico31.setIcon(img31);
		ico31.setBounds(350, 270, 50, 50);
		this.getDesktop().add(ico31);

		this.getToolGeoNonLinearFrameModels().setBounds(405, 280, 90, 30);
		this.getToolGeoNonLinearFrameModels().setBackground(backColor);
		this.getToolGeoNonLinearFrameModels().setBorderPainted(false);
		this.getToolGeoNonLinearFrameModels().setFont(toolFont);
		this.getToolGeoNonLinearFrameModels().removeListeners();
		this.getToolGeoNonLinearFrameModels().addActionListener(this);
		this.getToolGeoNonLinearFrameModels().setEnabled(false);
		this.getDesktop().add(this.getToolGeoNonLinearFrameModels());

		// Planes
		ImageIcon img32 = new ImageIcon(Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/frameBeamModel.gif")));
		JLabel ico32 = new JLabel();
		ico32.setIcon(img32);
		ico32.setBounds(500, 270, 50, 50);
		this.getDesktop().add(ico32);

		this.getToolGeoNonLinarPlaneModels().setBounds(555, 280, 90, 30);
		this.getToolGeoNonLinarPlaneModels().setBackground(backColor);
		this.getToolGeoNonLinarPlaneModels().setBorderPainted(false);
		this.getToolGeoNonLinarPlaneModels().setFont(toolFont);
		this.getToolGeoNonLinarPlaneModels().removeListeners();
		this.getToolGeoNonLinarPlaneModels().addActionListener(this);
		this.getToolGeoNonLinarPlaneModels().setEnabled(false);
		this.getDesktop().add(this.getToolGeoNonLinarPlaneModels());

		// Plates
		ImageIcon img33 = new ImageIcon(Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/frameBeamModel.gif")));
		JLabel ico33 = new JLabel();
		ico33.setIcon(img33);
		ico33.setBounds(650, 270, 50, 50);
		this.getDesktop().add(ico33);

		this.getToolGeoNonLinearPlateModels().setBounds(705, 280, 90, 30);
		this.getToolGeoNonLinearPlateModels().setBackground(backColor);
		this.getToolGeoNonLinearPlateModels().setBorderPainted(false);
		this.getToolGeoNonLinearPlateModels().setFont(toolFont);
		this.getToolGeoNonLinearPlateModels().removeListeners();
		this.getToolGeoNonLinearPlateModels().addActionListener(this);
		this.getToolGeoNonLinearPlateModels().setEnabled(false);
		this.getDesktop().add(this.getToolGeoNonLinearPlateModels());

		// Shells
		ImageIcon img34 = new ImageIcon(Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/frameBeamModel.gif")));
		JLabel ico34 = new JLabel();
		ico34.setIcon(img34);
		ico34.setBounds(800, 270, 50, 50);
		this.getDesktop().add(ico34);

		this.getToolGeoNonLinearShellModels().setBounds(855, 280, 90, 30);
		this.getToolGeoNonLinearShellModels().setBackground(backColor);
		this.getToolGeoNonLinearShellModels().setBorderPainted(false);
		this.getToolGeoNonLinearShellModels().setFont(toolFont);
		this.getToolGeoNonLinearShellModels().removeListeners();
		this.getToolGeoNonLinearShellModels().addActionListener(this);
		this.getToolGeoNonLinearShellModels().setEnabled(false);
		this.getDesktop().add(this.getToolGeoNonLinearShellModels());

		// Solids
		ImageIcon img35 = new ImageIcon(Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/frameBeamModel.gif")));
		JLabel ico35 = new JLabel();
		ico35.setIcon(img35);
		ico35.setBounds(950, 270, 50, 50);
		this.getDesktop().add(ico35);

		this.getToolGeoNonLinearSolidModels().setBounds(1005, 280, 90, 30);
		this.getToolGeoNonLinearSolidModels().setBackground(backColor);
		this.getToolGeoNonLinearSolidModels().setBorderPainted(false);
		this.getToolGeoNonLinearSolidModels().setFont(toolFont);
		this.getToolGeoNonLinearSolidModels().removeListeners();
		this.getToolGeoNonLinearSolidModels().addActionListener(this);
		this.getToolGeoNonLinearSolidModels().setEnabled(false);
		this.getDesktop().add(this.getToolGeoNonLinearSolidModels());

		// Dynamic Linear Analysis of:
		JLabel title4 = new JLabel("Dynamic Linear Analysis of:");
		title4.setBounds(350, 350, 300, 20);
		title4.setBackground(backColor);
		title4.setFont(titleFont);
		this.getDesktop().add(title4);

		// Frames
		ImageIcon img41 = new ImageIcon(Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/frameBeamModel.gif")));
		JLabel ico41 = new JLabel();
		ico41.setIcon(img41);
		ico41.setBounds(350, 370, 50, 50);
		this.getDesktop().add(ico41);

		this.getToolDynamicLinearFrameModels().setBounds(405, 380, 90, 30);
		this.getToolDynamicLinearFrameModels().setBackground(backColor);
		this.getToolDynamicLinearFrameModels().setBorderPainted(false);
		this.getToolDynamicLinearFrameModels().setFont(toolFont);
		this.getToolDynamicLinearFrameModels().removeListeners();
		this.getToolDynamicLinearFrameModels().addActionListener(this);
		this.getToolDynamicLinearFrameModels().setEnabled(false);
		this.getDesktop().add(this.getToolDynamicLinearFrameModels());

		// Planes
		ImageIcon img42 = new ImageIcon(Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/frameBeamModel.gif")));
		JLabel ico42 = new JLabel();
		ico42.setIcon(img42);
		ico42.setBounds(500, 370, 50, 50);
		this.getDesktop().add(ico42);

		this.getToolDynamicLinearPlaneModels().setBounds(555, 380, 90, 30);
		this.getToolDynamicLinearPlaneModels().setBackground(backColor);
		this.getToolDynamicLinearPlaneModels().setBorderPainted(false);
		this.getToolDynamicLinearPlaneModels().setFont(toolFont);
		this.getToolDynamicLinearPlaneModels().removeListeners();
		this.getToolDynamicLinearPlaneModels().addActionListener(this);
		this.getToolDynamicLinearPlaneModels().setEnabled(false);
		this.getDesktop().add(this.getToolDynamicLinearPlaneModels());

		// Plates
		ImageIcon img43 = new ImageIcon(Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/frameBeamModel.gif")));
		JLabel ico43 = new JLabel();
		ico43.setIcon(img43);
		ico43.setBounds(650, 370, 50, 50);
		this.getDesktop().add(ico43);

		this.getToolDynamicLinearPlateModels().setBounds(705, 380, 90, 30);
		this.getToolDynamicLinearPlateModels().setBackground(backColor);
		this.getToolDynamicLinearPlateModels().setBorderPainted(false);
		this.getToolDynamicLinearPlateModels().setFont(toolFont);
		this.getToolDynamicLinearPlateModels().removeListeners();
		this.getToolDynamicLinearPlateModels().addActionListener(this);
		this.getToolDynamicLinearPlateModels().setEnabled(false);
		this.getDesktop().add(this.getToolDynamicLinearPlateModels());

		// Shells
		ImageIcon img44 = new ImageIcon(Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/frameBeamModel.gif")));
		JLabel ico44 = new JLabel();
		ico44.setIcon(img44);
		ico44.setBounds(800, 370, 50, 50);
		this.getDesktop().add(ico44);

		this.getToolDynamicLinearShellModels().setBounds(855, 380, 90, 30);
		this.getToolDynamicLinearShellModels().setBackground(backColor);
		this.getToolDynamicLinearShellModels().setBorderPainted(false);
		this.getToolDynamicLinearShellModels().setFont(toolFont);
		this.getToolDynamicLinearShellModels().removeListeners();
		this.getToolDynamicLinearShellModels().addActionListener(this);
		this.getToolDynamicLinearShellModels().setEnabled(false);
		this.getDesktop().add(this.getToolDynamicLinearShellModels());

		// Solids
		ImageIcon img45 = new ImageIcon(Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/frameBeamModel.gif")));
		JLabel ico45 = new JLabel();
		ico45.setIcon(img45);
		ico45.setBounds(950, 370, 50, 50);
		this.getDesktop().add(ico45);

		this.getToolDynamicLinearSolidModels().setBounds(1005, 380, 90, 30);
		this.getToolDynamicLinearSolidModels().setBackground(backColor);
		this.getToolDynamicLinearSolidModels().setBorderPainted(false);
		this.getToolDynamicLinearSolidModels().setFont(toolFont);
		this.getToolDynamicLinearSolidModels().removeListeners();
		this.getToolDynamicLinearSolidModels().addActionListener(this);
		this.getToolDynamicLinearSolidModels().setEnabled(false);
		this.getDesktop().add(this.getToolDynamicLinearSolidModels());

		// Others INSANE Tools:
		JLabel title5 = new JLabel("Others INSANE Tools:");
		title5.setBounds(350, 450, 300, 20);
		title5.setBackground(backColor);
		title5.setFont(titleFont);
		this.getDesktop().add(title5);

		// Cross section Editor
		ImageIcon img51 = new ImageIcon(Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/frameBeamModel.gif")));
		JLabel ico51 = new JLabel();
		ico51.setIcon(img51);
		ico51.setBounds(350, 470, 50, 50);
		this.getDesktop().add(ico51);

		this.getToolCrossSection().setBounds(405, 480, 90, 30);
		this.getToolCrossSection().setBackground(backColor);
		this.getToolCrossSection().setBorderPainted(false);
		this.getToolCrossSection().setFont(toolFont);
		this.getToolCrossSection().removeListeners();
		this.getToolCrossSection().addActionListener(this);
		this.getDesktop().add(this.getToolCrossSection());

		// INSANE Mesh
		ImageIcon img52 = new ImageIcon(Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/frameBeamModel.gif")));
		JLabel ico52 = new JLabel();
		ico52.setIcon(img52);
		ico52.setBounds(500, 470, 50, 50);
		this.getDesktop().add(ico52);

		this.getToolMesh().setBounds(555, 480, 90, 30);
		this.getToolMesh().setBackground(backColor);
		this.getToolMesh().setBorderPainted(false);
		this.getToolMesh().setFont(toolFont);
		this.getToolMesh().removeListeners();
		this.getToolMesh().addActionListener(this);
		this.getToolMesh().setEnabled(false);
		this.getDesktop().add(this.getToolMesh());

		// Solver from File
		ImageIcon img53 = new ImageIcon(Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/frameBeamModel.gif")));
		JLabel ico53 = new JLabel();
		ico53.setIcon(img53);
		ico53.setBounds(650, 470, 50, 50);
		this.getDesktop().add(ico53);

		this.getToolSolverFromFile().setBounds(705, 480, 90, 30);
		this.getToolSolverFromFile().setBackground(backColor);
		this.getToolSolverFromFile().setBorderPainted(false);
		this.getToolSolverFromFile().setFont(toolFont);
		this.getToolSolverFromFile().removeListeners();
		this.getToolSolverFromFile().addActionListener(this);
		this.getToolSolverFromFile().setEnabled(true);
		this.getDesktop().add(this.getToolSolverFromFile());

		// Post Processor from File
		ImageIcon img54 = new ImageIcon(Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/frameBeamModel.gif")));
		JLabel ico54 = new JLabel();
		ico54.setIcon(img54);
		ico54.setBounds(800, 470, 50, 50);
		this.getDesktop().add(ico54);

		this.getToolPosFromFile().setBounds(855, 480, 90, 30);
		this.getToolPosFromFile().setBackground(backColor);
		this.getToolPosFromFile().setBorderPainted(false);
		this.getToolPosFromFile().setFont(toolFont);
		this.getToolPosFromFile().removeListeners();
		this.getToolPosFromFile().addActionListener(this);
		this.getToolPosFromFile().setEnabled(true);
		this.getDesktop().add(this.getToolPosFromFile());

		// Learn
		ImageIcon img55 = new ImageIcon(Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/frameBeamModel.gif")));
		JLabel ico55 = new JLabel();
		ico55.setIcon(img55);
		ico55.setBounds(950, 470, 50, 50);
		this.getDesktop().add(ico55);

		this.getToolLearn().setBounds(1005, 480, 90, 30);
		this.getToolLearn().setBackground(backColor);
		this.getToolLearn().setBorderPainted(false);
		this.getToolLearn().setFont(toolFont);
		this.getToolLearn().removeListeners();
		this.getToolLearn().addActionListener(this);
		this.getToolLearn().setEnabled(false);
		this.getDesktop().add(this.getToolLearn());

	}

	/** {@inheritDoc} */
	@Override
	public void addInternalFrame(JInternalFrame intFrame) {
		if (!initialized) {
			this.initialized = true;
			desktopPane.setPositionX(InsaneDesktopPane.CENTRE);
			desktopPane.setPositionY(InsaneDesktopPane.CENTRE);
			this.setDesktopInterface();
		}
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
		this.getJMenuBar().add(getMenuFEM());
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
		menuResults.setText(bundle.getString("itmResults"));
		menuImport.setText(bundle.getString("mImport"));
		menuLoad.setText(bundle.getString("mLoad"));
		itemNew.setText(bundle.getString("itmNew"));
		itemOpen.setText(bundle.getString("itmOpen"));
		itemOpenGeometry.setText(bundle.getString("itmOpenGeometry"));
		itemOpenMesh.setText(bundle.getString("itmOpenMesh"));
		itemOpenSolution.setText(bundle.getString("itmOpenSolution"));
		itemOpenAttributes.setText(bundle.getString("itmOpenAttributes"));
		itemSave.setText(bundle.getString("itmSave"));
		itemSaveAs.setText(bundle.getString("itmSaveAs"));
		itemLearnSolutionXMLFiles.setText(bundle.getString("itmLearnSolutionXMLFiles"));
		itemFemBinaryFiles.setText(bundle.getString("itmFemBinFiles"));
		itemPostpXMLFiles.setText(bundle.getString("itmPostpXMLFiles"));
		itemGfemXMLFiles.setText(bundle.getString("itmGfemXMLFiles"));
		itemAnsysToInsaneFiles.setText(bundle.getString("itemAnsysToInsaneFiles"));
		itemImportSettings.setText(bundle.getString("itmImportSettings"));
		itemLoadFemBinFiles.setText(bundle.getString("itmLoadFemBinFiles"));
		itemLoadPostpXMLFile.setText(bundle.getString("itmLoadPostpXMLFiles"));
		itemOpenLinearAnalysisResults.setText(bundle.getString("itmOpenLinearAnalysisResults"));
		itemOpenNonLinearAnalysisResults.setText(bundle.getString("itmOpenNonLinearAnalysisResults"));
		itemOpenModalAnalysisResults.setText(bundle.getString("itmOpenModalAnalysisResults"));
		itemOpenInfluenceLine.setText(bundle.getString("itmOpenInfluenceLine"));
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
		itemOpen.setMnemonic(KeyEvent.VK_O);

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
		
		menuOpen.add(itemOpenAttributes);
		itemOpenAttributes.removeListeners();
		itemOpenAttributes.addActionListener(this);
		itemOpenAttributes.setMnemonic(KeyEvent.VK_A);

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
		
		menuImport.removeAll();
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

		menuImport.add(itemGfemXMLFiles);
		itemGfemXMLFiles.removeListeners();
		itemGfemXMLFiles.addActionListener(this);
		itemGfemXMLFiles.setMnemonic(KeyEvent.VK_P);

		menuImport.add(itemAnsysToInsaneFiles);
		itemAnsysToInsaneFiles.removeListeners();
		itemAnsysToInsaneFiles.addActionListener(this);
		itemAnsysToInsaneFiles.setMnemonic(KeyEvent.VK_A);

		menuImport.add(itemImportSettings);
		itemImportSettings.removeListeners();
		itemImportSettings.addActionListener(this);
		itemImportSettings.setMnemonic(KeyEvent.VK_I);
		
		menuOpen.add(menuLoad);
		menuLoad.addActionListener(this);
		menuLoad.setMnemonic(KeyEvent.VK_L);

		menuResults.add(itemLoadFemBinFiles);
		itemLoadFemBinFiles.removeListeners();
		itemLoadFemBinFiles.addActionListener(this);
		itemLoadFemBinFiles.setMnemonic(KeyEvent.VK_T);

		menuResults.add(itemLoadPostpXMLFile);
		itemLoadPostpXMLFile.removeListeners();
		itemLoadPostpXMLFile.addActionListener(this);
		itemLoadPostpXMLFile.setMnemonic(KeyEvent.VK_X);
		
		menuResults.add(itemOpenLinearAnalysisResults);
		itemOpenLinearAnalysisResults.removeListeners();
		itemOpenLinearAnalysisResults.addActionListener(this);
		itemOpenLinearAnalysisResults.setMnemonic(KeyEvent.VK_L);
		
		menuResults.add(itemOpenNonLinearAnalysisResults);
		itemOpenNonLinearAnalysisResults.removeListeners();
		itemOpenNonLinearAnalysisResults.addActionListener(this);
		itemOpenNonLinearAnalysisResults.setMnemonic(KeyEvent.VK_N);
		
		menuResults.add(itemOpenInfluenceLine);
		itemOpenInfluenceLine.removeListeners();
		itemOpenInfluenceLine.addActionListener(this);
		itemOpenInfluenceLine.setMnemonic(KeyEvent.VK_I);
		
		menuResults.add(itemOpenModalAnalysisResults);
		itemOpenModalAnalysisResults.removeListeners();
		itemOpenModalAnalysisResults.addActionListener(this);
		itemOpenModalAnalysisResults.setMnemonic(KeyEvent.VK_O);
		
		menuOpen.add(menuResults);
		menuResults.addActionListener(this);
		menuResults.setMnemonic(KeyEvent.VK_R);

		menuFile.add(menuImport);
		menuImport.addActionListener(this);
		menuImport.setMnemonic(KeyEvent.VK_I);

		menuFile.add(itemPostpModelList);
		itemPostpModelList.removeListeners();
		itemPostpModelList.addActionListener(this);
		itemPostpModelList.setMnemonic(KeyEvent.VK_M);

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
	 * @return The Help menu
	 */
	private JMenu initMenuFEM() {	
		menuStaticLinearAnalysis.add(itemPlaneFrame);
		itemPlaneFrame.removeListeners();
		itemPlaneFrame.addActionListener(this);

		menuFEM.add(menuStaticLinearAnalysis);

		return menuFEM;
	}

	/**
	 * Makes the Help menu with its components.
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
	 * Returns the FEM menu.
	 * @return the FEm menu
	 */
	private JMenu getMenuFEM() {
		return menuFEM;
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
	 * Returns the Load menu.
	 * @return the Load menu
	 */
	public JMenu getMenuLoad() {
		return menuLoad;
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
	 * Returns the itemOpenAttributes CmdMenu.
	 * @return the itemOpenAttributes CmdMenu
	 */
	public CmdMenu getItemOpenAttributes() {
		return itemOpenAttributes;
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
	 * Returns itemGfemXMLFiles.
	 * @return itemGfemXMLFiles
	 */
	public CmdMenu getItemGfemXMLFiles() {
		return itemGfemXMLFiles;
	}

	/**
	 * Sets itemPostpXMLFiles.
	 * @param itemPostpXMLFiles itemPostpXMLFiles
	 */
	public void setItemGfemXMLFiles(CmdMenu itemGfemXMLFiles) {
		InsaneInterface.itemGfemXMLFiles = itemGfemXMLFiles;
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

	/**
	 * The method return the isSolved.
	 * @return the isSolved
	 */
	public boolean isSolved() {
		return isSolved;
	}

	/**
	 * The method sets the boolean.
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

	/**
	 * The method return the getItemOpenCrossSection.
	 * @return the itemOpenCrossSection
	 */
	public CmdMenu getItemOpenCrossSection() {
		return itemOpenCrossSection;
	}

	/**
	 * The method return the getItemOpenJOGLResults.
	 * @return the itemOpenJOGLResults
	 */
	public CmdMenu getItemOpenJOGLResults() {
		return itemOpenJOGLResults;
	}
	
	/**
	 * The method return the item OpenLinearAnalysisResults.
	 * @return the OpenLinearAnalysisResults
	 */
	public CmdMenu getItemOpenLinearAnalysisResults() {
		return itemOpenLinearAnalysisResults;
	}
	
	/**
	 * The method return the item OpenNonLinearAnalysisResults.
	 * @return the OpenNonLinearAnalysisResults
	 */
	public CmdMenu getItemOpenNonLinearAnalysisResults() {
		return itemOpenNonLinearAnalysisResults;
	}
	
	/**
	 * The method return the item OpenModalAnalysisResults.
	 * @return the OpenModalAnalysisResults
	 */
	public CmdMenu getItemOpenModalAnalysisResults() {
		return itemOpenModalAnalysisResults;
	}

	/**
	 * The method return the item OpenInfluenceLine.
	 * @return the OpenInfluenceLine
	 */
	public CmdMenu getItemOpenInfluenceLine() {
		return itemOpenInfluenceLine;
	}

	/**
	 * Return the itemOpen.
	 * @return the itemOpen
	 */
	public CmdMenu getItemOpen() {
		return itemOpen;
	}

	/**
	 * @return the toolFrameModels
	 */
	public CmdMenu getToolLinearFrameModels() {
		return toolLinearFrameModels;
	}

	/**
	 * @return the toolPlaneModels
	 */
	public CmdMenu getToolLinearPlaneModels() {
		return toolLinarPlaneModels;
	}

	/**
	 * @return the toolSolverFromFile
	 */
	public CmdMenu getToolSolverFromFile() {
		return toolSolverFromFile;
	}

	/**
	 * @return the toolPosFromFile
	 */
	public CmdMenu getToolPosFromFile() {
		return toolPosFromFile;
	}

	/**
	 * @return the toolPlateModels
	 */
	public CmdMenu getToolLinearPlateModels() {
		return toolLinearPlateModels;
	}

	/**
	 * @return the toolShellModels
	 */
	public CmdMenu getToolLinearShellModels() {
		return toolLinearShellModels;
	}

	/**
	 * @return the toolSolidModels
	 */
	public CmdMenu getToolLinearSolidModels() {
		return toolLinearSolidModels;
	}

	/**
	 * @return the toolCrossSection
	 */
	public CmdMenu getToolCrossSection() {
		return toolCrossSection;
	}

	/**
	 * @return the toolMesh
	 */
	public CmdMenu getToolMesh() {
		return toolMesh;
	}

	/**
	 * @return the toolLearn
	 */
	public CmdMenu getToolLearn() {
		return toolLearn;
	}

	/**
	 * @return the toolLinarPlaneModels
	 */
	public CmdMenu getToolLinarPlaneModels() {
		return toolLinarPlaneModels;
	}

	/**
	 * @return the toolPhyNonLinearFrameModels
	 */
	public CmdMenu getToolPhyNonLinearFrameModels() {
		return toolPhyNonLinearFrameModels;
	}

	/**
	 * @return the toolPhyNonLinarPlaneModels
	 */
	public CmdMenu getToolPhyNonLinarPlaneModels() {
		return toolPhyNonLinarPlaneModels;
	}

	/**
	 * @return the toolPhyNonLinearPlateModels
	 */
	public CmdMenu getToolPhyNonLinearPlateModels() {
		return toolPhyNonLinearPlateModels;
	}

	/**
	 * @return the toolPhyNonLinearShellModels
	 */
	public CmdMenu getToolPhyNonLinearShellModels() {
		return toolPhyNonLinearShellModels;
	}

	/**
	 * @return the toolPhyNonLinearSolidModels
	 */
	public CmdMenu getToolPhyNonLinearSolidModels() {
		return toolPhyNonLinearSolidModels;
	}

	/**
	 * @return the toolGeoNonLinearFrameModels
	 */
	public CmdMenu getToolGeoNonLinearFrameModels() {
		return toolGeoNonLinearFrameModels;
	}

	/**
	 * @return the toolGeoNonLinarPlaneModels
	 */
	public CmdMenu getToolGeoNonLinarPlaneModels() {
		return toolGeoNonLinarPlaneModels;
	}

	/**
	 * @return the toolGeoNonLinearPlateModels
	 */
	public CmdMenu getToolGeoNonLinearPlateModels() {
		return toolGeoNonLinearPlateModels;
	}

	/**
	 * @return the toolGeoNonLinearShellModels
	 */
	public CmdMenu getToolGeoNonLinearShellModels() {
		return toolGeoNonLinearShellModels;
	}

	/**
	 * @return the toolGeoNonLinearSolidModels
	 */
	public CmdMenu getToolGeoNonLinearSolidModels() {
		return toolGeoNonLinearSolidModels;
	}

	/**
	 * @return the toolDynamicLinearFrameModels
	 */
	public CmdMenu getToolDynamicLinearFrameModels() {
		return toolDynamicLinearFrameModels;
	}

	/**
	 * @return the toolDynamicLinarPlaneModels
	 */
	public CmdMenu getToolDynamicLinearPlaneModels() {
		return toolDynamicLinarPlaneModels;
	}

	/**
	 * @return the toolDynamicLinearPlateModels
	 */
	public CmdMenu getToolDynamicLinearPlateModels() {
		return toolDynamicLinearPlateModels;
	}

	/**
	 * @return the toolDynamicLinearShellModels
	 */
	public CmdMenu getToolDynamicLinearShellModels() {
		return toolDynamicLinearShellModels;
	}

	/**
	 * @return the toolDynamicLinearSolidModels
	 */
	public CmdMenu getToolDynamicLinearSolidModels() {
		return toolDynamicLinearSolidModels;
	}

	public CmdMenu getItemPlaneFrame() {
		return itemPlaneFrame;
	}

	public CmdMenu getItemAnsysToInsaneFiles() {
		return itemAnsysToInsaneFiles;
	}

	public void setItemAnsysToInsaneFiles(CmdMenu itemAnsysToInsaneFiles) {
		InsaneInterface.itemAnsysToInsaneFiles = itemAnsysToInsaneFiles;
	}
}
