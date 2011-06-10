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
package br.ufmg.dees.insane.ui.rich.full;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Toolkit;
import java.io.File;
import java.io.FileInputStream;
import java.lang.reflect.Field;
import java.util.Locale;
import java.util.Properties;

import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.SplashScreen;
import br.ufmg.dees.insane.ui.rich.crossSection.view.command.OpenCrossSectionCommand;
import br.ufmg.dees.insane.ui.rich.geo.view.command.NewGeoModelCommand;
import br.ufmg.dees.insane.ui.rich.geo.view.command.OpenGeometryCommand;
import br.ufmg.dees.insane.ui.rich.geoJOGL.view.command.OpenGeoJOGLCommand;
import br.ufmg.dees.insane.ui.rich.learn.view.command.ImportLearnCommand;
import br.ufmg.dees.insane.ui.rich.mesh.view.command.OpenMeshModuleCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.ImportFemBinCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.ImportSettingsCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.LoadFemModelBinCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.ModelSelectionCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.OpenResultsCommand;
import br.ufmg.dees.insane.ui.rich.postpJOGL.view.command.ImportPostpXMLCommandJOGL;
import br.ufmg.dees.insane.ui.rich.postpJOGL.view.command.LoadPostpXMLCommand;
import br.ufmg.dees.insane.ui.rich.solution.view.command.LoadSolverCommand;
import br.ufmg.dees.insane.ui.rich.solution.view.command.OpenSolutionCommand;

/**
 * This is the main class of INSANE. Sets Look and Feel, validates and centers interface.
 * 
 * @author Flavio Fonseca, Roque Pitangueira, Samuel Penna
 * @since November 2003
 */
public class Insane {

	private static SplashScreen splash;

	/**
	 * Constructor method. <br>
	 * Validates and centers interface
	 * @param currentLocale the current Locale
	 */
	Insane(Locale currentLocale) {
		InsaneInterface frame = new InsaneInterface(currentLocale);
		initMenuFileCommands(frame);
		initInitialInterfaceCommands(frame);
		frame.setAllLabels();
		frame.setInitialInterface();
//		frame.setDesktopInterface();
		frame.validate();

		// Centers the window
		Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
		Dimension frameSize = frame.getSize();
		if (frameSize.height > screenSize.height) {
			frameSize.height = screenSize.height;
		}
		if (frameSize.width > screenSize.width) {
			frameSize.width = screenSize.width;
		}
		frame.setLocation((screenSize.width - frameSize.width) / 2, (screenSize.height - frameSize.height) / 2);
		frame.setExtendedState(InsaneInterface.MAXIMIZED_BOTH);
		frame.setVisible(true);
	}

	/**
	 * Inits the menu file.
	 * @param frame the containing frame
	 */
	private void initMenuFileCommands(InsaneInterface frame) {
		frame.getItemNew().setCommand(new NewGeoModelCommand(frame));
		//frame.getItemNew().setCommand(new NewJOGLModelCommand(frame));
		frame.getItemOpen().setCommand(new OpenCommand(frame));
		frame.getItemOpenGeometry().setCommand(new OpenGeometryCommand(frame));
		frame.getItemOpenGeometryJOGL().setCommand(new OpenGeoJOGLCommand(frame));
		frame.getItemOpenSolution().setCommand(new OpenSolutionCommand(frame));
		frame.getItemOpenResults().setCommand(new OpenResultsCommand(frame));
		frame.getItemOpenMesh().setCommand(new OpenMeshModuleCommand(frame));
		frame.getItemOpenCrossSection().setCommand(new OpenCrossSectionCommand(frame));
		frame.getItemOpenJOGLResults().setCommand(new ImportPostpXMLCommandJOGL(frame));

		frame.getitemLearnSolutionXMLFiles().setCommand(new ImportLearnCommand(frame));
		frame.getItemFemBinaryFiles().setCommand(new ImportFemBinCommand(frame));
		frame.getItemPostpXMLFiles().setCommand(new ImportPostpXMLCommandJOGL(frame));
		frame.getItemImportSettings().setCommand(new ImportSettingsCommand(frame));

		frame.getItemLoadFemBinFiles().setCommand(new LoadFemModelBinCommand(frame));
		frame.getItemLoadPostpXMLFile().setCommand(new LoadPostpXMLCommand(frame));

		frame.getItemPostpModelList().setCommand(new ModelSelectionCommand(frame));

//		frame.getStatusBar().getMeshBtn().setCommand(new NewMeshJOGLModelCommand(frame));
		frame.getStatusBar().getMeshBtn().setCommand(new NewMeshModelCommand(frame));
		frame.getStatusBar().getAttributesBtn().setCommand(new AttributesCommand(frame));
		frame.getStatusBar().getProcessorBtn().setCommand(new NewProcessorCommandJOGL(frame));
		//frame.getStatusBar().getProcessorBtn().setCommand(new ProcessorCommand(frame));
		frame.getStatusBar().getPostBtn().setCommand(new PostProcessorCommandJOGL(frame));
	}

	
	private void initInitialInterfaceCommands(InsaneInterface frame) {
		
		frame.getToolLinearFrameModels().setCommand(new NewFrameGeoModelCommand(frame));
		frame.getToolLinearPlaneModels().setCommand(null);
		frame.getToolLinearPlateModels().setCommand(null);
		frame.getToolLinearShellModels().setCommand(null);
		frame.getToolLinearSolidModels().setCommand(null);
		
		frame.getToolPhyNonLinearFrameModels().setCommand(null);
		frame.getToolPhyNonLinarPlaneModels().setCommand(null);
		frame.getToolPhyNonLinearPlateModels().setCommand(null);
		frame.getToolPhyNonLinearShellModels().setCommand(null);
		frame.getToolPhyNonLinearSolidModels().setCommand(null);
		
		frame.getToolGeoNonLinearFrameModels().setCommand(null);
		frame.getToolGeoNonLinarPlaneModels().setCommand(null);
		frame.getToolGeoNonLinearPlateModels().setCommand(null);
		frame.getToolGeoNonLinearShellModels().setCommand(null);
		frame.getToolGeoNonLinearSolidModels().setCommand(null);
		
		frame.getToolDynamicLinearFrameModels().setCommand(null);
		frame.getToolDynamicLinearPlaneModels().setCommand(null);
		frame.getToolDynamicLinearPlateModels().setCommand(null);
		frame.getToolDynamicLinearShellModels().setCommand(null);
		frame.getToolDynamicLinearSolidModels().setCommand(null);
		
		frame.getToolSolverFromFile().setCommand(new LoadSolverCommand(frame));
		frame.getToolCrossSection().setCommand(new OpenCrossSectionCommand(frame));
		frame.getToolPosFromFile().setCommand(new ImportPostpXMLCommandJOGL(frame));
		frame.getToolPosFromFile().setCommand(new LoadPostpXMLCommand(frame));
		frame.getToolLearn().setCommand(null);
		frame.getToolMesh().setCommand(null);
	}
	
	/**
	 * Sets Look And Feel. Starts Application
	 * @param args The arguments
	 */
	// public static void exec(Locale currentLocale) {
	public static void main(String[] args) {
//		System.setProperty("java.library.path", System.getProperty("java.library.path") + ";" + new File("").getAbsolutePath() + File.separator + "lib");
//	    System.setProperty("java.class.path", new File("").getAbsolutePath() + File.separator + "jre6" + File.separator + "bin");
		Locale currentLocale = getLocale();
		try {
			splash = SplashScreen.getInstance();
			splash.setLocale(currentLocale);
			splash.openSplash();

			UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
			Font fontCurrent = UIManager.getFont("Button.font");
			String name = fontCurrent.getName();

			Thread.sleep(1000);

			// Creates similar font with the specified style and size
			FontUIResource fontResourceNew = new FontUIResource(name, Font.PLAIN, 12);

			// Sets all items fonts
			UIManager.put("Button.font", fontResourceNew);
			UIManager.put("CheckBox.font", fontResourceNew);
			UIManager.put("CheckBoxMenuItem.font", fontResourceNew);
			UIManager.put("ColorChooser.font", fontResourceNew);
			UIManager.put("ComboBox.font", fontResourceNew);
			UIManager.put("DesktopIcon.font", fontResourceNew);
			UIManager.put("EditorPane.font", fontResourceNew);
			UIManager.put("InternalFrame.font", fontResourceNew);
			UIManager.put("Label.font", fontResourceNew);
			UIManager.put("List.font", fontResourceNew);
			UIManager.put("MenuBar.font", fontResourceNew);
			UIManager.put("Menu.font", fontResourceNew);
			UIManager.put("MenuItem.font", fontResourceNew);
			UIManager.put("OptionPane.font", fontResourceNew);
			UIManager.put("PasswordField.font", fontResourceNew);
			UIManager.put("PopupMenu.font", fontResourceNew);
			UIManager.put("ProgressBar.font", fontResourceNew);
			UIManager.put("RadioButton.font", fontResourceNew);
			UIManager.put("RadioButtonMenuItem.font", fontResourceNew);
			UIManager.put("ScrollPane.font", fontResourceNew);
			UIManager.put("TabbedPane.font", fontResourceNew);
			UIManager.put("TableHeader.font", fontResourceNew);
			UIManager.put("TextArea.font", fontResourceNew);
			UIManager.put("TextField.font", fontResourceNew);
			UIManager.put("TextPane.font", fontResourceNew);
			UIManager.put("TitledBorder.font", fontResourceNew);
			UIManager.put("ToggleButton.font", fontResourceNew);
			UIManager.put("ToolBar.font", fontResourceNew);
			UIManager.put("ToolTip.font", fontResourceNew);
			UIManager.put("Tree.font", fontResourceNew);
			UIManager.put("Viewport.font", fontResourceNew);

			// Internationalizing Swing Elements for portuguese
			if (currentLocale.getLanguage().equals(new Locale("pt", "", "").getLanguage())) {
				// ColorChooser
				UIManager.put("ColorChooser.sampleText", "Texto Exemplo");
				UIManager.put("ColorChooser.swatchesNameText", "Escolher");
				UIManager.put("ColorChooser.resetText", "Restaurar");
				UIManager.put("ColorChooser.previewText", "Pr\u00e9-Visualizar");
				UIManager.put("ColorChooser.cancelText", "Cancelar");
				UIManager.put("ColorChooser.swatchesRecentText", "Recentes:");
				UIManager.put("ColorChooser.rgbBlueText", "Azul");
				UIManager.put("ColorChooser.rgbGreenText", "Verde");
				UIManager.put("ColorChooser.rgbRedText", "Vermelho");
				// OptionPane
				UIManager.put("OptionPane.cancelButtonText", "Cancelar");
				UIManager.put("OptionPane.noButtonText", "N\u00e3o");
				UIManager.put("OptionPane.okButtonText", "OK");
				UIManager.put("OptionPane.yesButtonText", "Sim");
				// FileChooser
				UIManager.put("FileChooser.acceptAllFileFilterText", "Todos os Arquivos (*.*)");
				UIManager.put("FileChooser.cancelButtonText", "Cancelar");
				UIManager.put("FileChooser.cancelButtonToolTipText", "Abortar di\u00e1logo de escolha de arquivos");
				UIManager.put("FileChooser.detailsViewButtonAccessibleName", "Detalhes");
				UIManager.put("FileChooser.detailsViewButtonToolTipText", "Detalhes");
				UIManager.put("FileChooser.directoryDescriptionText", "Diret\u00f3rio");
				UIManager.put("FileChooser.fileDescriptionText", "Arquivo Gen\u00e9rico");
				UIManager.put("FileChooser.fileNameLabelText", "Nome do Arquivo:");
				UIManager.put("FileChooser.filesOfTypeLabelText", "Arquivos do tipo:");
				UIManager.put("FileChooser.helpButtonText", "Ajuda");
				UIManager.put("FileChooser.helpButtonToolTipText", "Ajuda do di\u00e1logo de escolha de arquivo");
				UIManager.put("FileChooser.homeFolderAccessibleName", "Home");
				UIManager.put("FileChooser.homeFolderToolTipText", "Home");
				UIManager.put("FileChooser.listViewButtonAccessibleName", "Listar");
				UIManager.put("FileChooser.listViewButtonToolTipText", "Listar");
				UIManager.put("FileChooser.lookInLabelText", "Procurar em:");
				UIManager.put("FileChooser.saveInLabelText", "Salvar em:");
				UIManager.put("FileChooser.newFolderAccessibleNam", "Nova Pasta");
				UIManager.put("FileChooser.newFolderErrorText", "Erro ao criar nova pasta:");
				UIManager.put("FileChooser.newFolderToolTipText", "Criar Nova Pasta");
				UIManager.put("FileChooser.openButtonText", "Abrir");
				UIManager.put("FileChooser.openButtonToolTipText", "Abrir arquivo selecionado");
				UIManager.put("FileChooser.saveButtonText", "Salvar");
				UIManager.put("FileChooser.saveButtonToolTipText", "Salvar arquivo selecionado");
				UIManager.put("FileChooser.updateButtonText", "Atualizar");
				UIManager.put("FileChooser.updateButtonToolTipText", "Atualizar lista de diret\u00f3rios");
				UIManager.put("FileChooser.upFolderAccessibleName", "Acima");
				UIManager.put("FileChooser.upFolderToolTipText", "Um n\u00edvel acima");
			}
		} catch (Exception e) {
		}
		System.setProperty("sun.java2d.noddraw", "true" );
		System.setProperty("sun.java2d.ddforcevram","false");

		
		 //Get the jvm heap size.
        long heapSize = Runtime.getRuntime().totalMemory();
        long maxheapSize = Runtime.getRuntime().maxMemory();
 
        //Print the jvm heap size.
//        System.out.println("Heap Size = " + heapSize);
//        System.out.println("Max Heap Size = " + maxheapSize);
//		
//        System.out.println("sun.java2d.noddraw: "+System.getProperty("sun.java2d.noddraw"));
        
//        settingLibraryPath();

  
		new Insane(currentLocale);
	}

	/**
	 * Reads the Insane.properties file and returns the specified Locale. If there is an error
	 * reading the file, returns the system default Locale.
	 * @return The Locale specified in the properties file.
	 */
	public static Locale getLocale() {
		Locale locale = Locale.getDefault();
		try {
			String userPath = System.getProperty("user.home");
			File insanePath = new File(userPath, ".insane");
			if (!insanePath.exists()) {
				insanePath.mkdir();
			}
			FileInputStream in = new FileInputStream(new File(insanePath, "Insane.properties"));
			Properties p = new Properties();
			p.load(in);
			String lang = p.getProperty("language");
			if (lang.equals("default")) {
				locale = Locale.getDefault();
			}
			if (lang.equals("english")) {
				locale = new Locale("", "", "");
			}
			if (lang.equals("portuguese")) {
				locale = new Locale("pt", "", "");
			}
		} catch (Exception e) {
			locale = Locale.getDefault();
		}
		return locale;
	}

	public static void settingLibraryPath(){
		System.out.println();
		System.out.println("JAVA SYSTEM INFORMATION PROGRAM");
		System.out.println();
		System.out.println("Java Runtime Information.");
		System.out.println(System.getProperty("java.runtime.name") + " version " + System.getProperty("java.runtime.version") + System.getProperty("java.vm.version") + " by " + System.getProperty("java.vm.vendor"));

		System.out.println(System.getProperty("sun.arch.data.model"));
		System.out.println(System.getProperty("java.home"));

		System.out.println("Execution Directory: " + System.getProperty("user.dir"));
		System.out.println();
		System.out.println("OS / Platform Information.");
		System.out.println("OS appears to be: " + System.getProperty("os.name") + " Version " + System.getProperty("os.version") + " on " + System.getProperty("os.arch") + " architechture");
		System.out.println("Number of (Logical) CPUs available: " + Runtime.getRuntime().availableProcessors());
		System.out.println();
		System.out.println("User Information.");
		System.out.println("User: " + System.getProperty("user.name") + " has a home directory at: " + System.getProperty("user.home"));
		System.out.println("Desktop environment appears to be: " + System.getProperty("sun.desktop"));
		File[] roots = File.listRoots();
		System.out.println("Filesystem Information.");
		System.out.println("Temp directory is: " + System.getProperty("java.io.tmpdir"));
		System.out.println();
		for (File root : roots) {
			System.out.println("File system root path: " + root.getAbsolutePath());
			System.out.println("Total space (Megabytes): " + root.getTotalSpace() / 1048576);
			System.out.println("Usable space (Megabytes): " + root.getUsableSpace() / 1048576);
			System.out.println();
		}

		System.out.println(System.getProperty("java.library.path"));
		System.out.println(System.getProperty("java.class.path"));
		System.out.println(System.getProperty("os.arch"));

		try {
			Class<ClassLoader> clazz = ClassLoader.class;
			Field field = clazz.getDeclaredField("sys_paths");

			boolean accessible = field.isAccessible();
			if (!accessible)
				field.setAccessible(true);
			Object original = field.get(clazz);

			field.set(clazz, null);
			try {
				System.setProperty("java.library.path", System.getProperty("java.library.path") + ";" + new File("").getAbsolutePath() + File.separator + "lib");

				System.setProperty("java.class.path", new File("").getAbsolutePath() + File.separator + "jre6" + File.separator + "bin");
				System.setProperty("java.home", new File("").getAbsolutePath() + File.separator + "jre6");

				// System.out.println (System.getProperty ("java.library.path"));
				System.out.println(System.getProperty("java.class.path"));
				System.out.println(System.getProperty("java.home"));
				System.loadLibrary("jogl");
			} finally {
				field.set(clazz, original);
				field.setAccessible(accessible);
			}
		} catch (SecurityException e) {
			e.printStackTrace();
		} catch (NoSuchFieldException e) {
			e.printStackTrace();
		} catch (IllegalArgumentException e) {
			e.printStackTrace();
		} catch (IllegalAccessException e) {
			e.printStackTrace();
		}
	}
	
	
}
