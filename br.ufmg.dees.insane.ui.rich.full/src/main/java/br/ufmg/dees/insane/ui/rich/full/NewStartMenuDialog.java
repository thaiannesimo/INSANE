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

import java.awt.Color;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.Toolkit;
import java.util.ResourceBundle;

import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.WindowConstants;

import br.ufmg.dees.insane.commons.CmdMenu;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.ui.rich.attributes.view.command.OpenBuildUpCommand;
import br.ufmg.dees.insane.ui.rich.crossSection.view.command.OpenCrossSectionCommand;
import br.ufmg.dees.insane.ui.rich.postpJOGL.view.command.ImportPostpXMLCommandJOGL;
import br.ufmg.dees.insane.ui.rich.postpJOGL.view.command.LoadPostpXMLCommand;
import br.ufmg.dees.insane.ui.rich.solution.view.command.LoadSolverCommand;
import br.ufmg.dees.insane.xyzPlotJOGL.view.command.LoadXYZPlotCommand;

/**
 * @author Samuel Silva Penna
 *
 */
public class NewStartMenuDialog extends JFrame {

	private static final long serialVersionUID = 1L;

	// INSANE tools
	private final CmdMenu toolCrossSection = new CmdMenu("Cross Section");
	private final CmdMenu toolMesh = new CmdMenu("FEM Mesh");
	private final CmdMenu toolSolverFromFile = new CmdMenu("Solver");
	private final CmdMenu toolPosFromFile = new CmdMenu("View Results");
	private final CmdMenu toolXYZPlot = new CmdMenu("XYZPlot");

	// INSANE Models
	private final CmdMenu toolLinearFrameModels = new CmdMenu("Frames");
	private final CmdMenu toolLinarPreDefModels = new CmdMenu("Predefined Models");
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
	private InsaneInterface frame;
	private ResourceBundle bundle;
	private JPanel panel;

	/**
	 * The default constructor.
	 * @param frame the InsaneInterface.
	 */
	public NewStartMenuDialog(InsaneInterface frame) {
		this.frame = frame;
		this.setResizable(true);
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", frame.getLocale());
		initComponents();
	}

	/** Initializes the components of the dialog. */
	public void initComponents() {
		Image ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		this.setIconImage(ico);

		Dimension dim = new Dimension(770, 540);
		this.setSize(dim);
		this.setPreferredSize(dim);
		this.setMaximumSize(dim);
		this.setMinimumSize(dim);

		this.setResizable(false);
		this.setTitle(bundle.getString("dlgNSMDTitle"));
		this.setLocationRelativeTo(this.frame);
		setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

		getContentPane().setLayout(null);

		// panel
		panel = new JPanel();
		panel.setLayout(null);
		panel.setBounds(15, 5, 740, 490);
		getContentPane().add(panel);

		// Static Linear Analysis of:
		JLabel title1 = new JLabel("Static Linear Analysis of:");
		title1.setBounds(5, 5, 200, 20);
		Font toolFont = new Font(Font.SERIF, Font.ITALIC, 12);
		Color backColor = new Color(240, 240, 240);
		title1.setBackground(backColor);
		Font titleFont = new Font(Font.SERIF, Font.BOLD, 12);
		title1.setFont(titleFont);
		panel.add(title1);

		// Frames
		ImageIcon img11 = new ImageIcon(Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/frameBeamModel.gif")));
		JLabel ico11 = new JLabel();
		ico11.setIcon(img11);
		ico11.setBounds(5, 25, 50, 50);
		this.panel.add(ico11);

		this.getToolLinearFrameModels().setBounds(60, 25, 90, 30);
		this.getToolLinearFrameModels().setBackground(backColor);
		this.getToolLinearFrameModels().setBorderPainted(false);
		this.getToolLinearFrameModels().setFont(toolFont);
		this.getToolLinearFrameModels().removeListeners();
		this.getToolLinearFrameModels().addActionListener(this.frame);
		this.getToolLinearFrameModels().setCommand(new NewJOGLFrameModelCommand(frame, this));
		this.getToolSolverFromFile().setCommand(new LoadSolverCommand(frame));
		this.getToolCrossSection().setCommand(new OpenCrossSectionCommand(frame));
		this.getToolPosFromFile().setCommand(new ImportPostpXMLCommandJOGL(frame));
		this.getToolPosFromFile().setCommand(new LoadPostpXMLCommand(frame));
		this.getPanel().add(this.getToolLinearFrameModels());

		// Planes
		ImageIcon img12 = new ImageIcon(Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/frameBeamModel.gif")));
		JLabel ico12 = new JLabel();
		ico12.setIcon(img12);
		ico12.setBounds(155, 25, 50, 50);
		this.getPanel().add(ico12);

		this.getToolLinearPreDefModels().setBounds(210, 25, 90, 30);
		this.getToolLinearPreDefModels().setBackground(backColor);
		this.getToolLinearPreDefModels().setBorderPainted(false);
		this.getToolLinearPreDefModels().setFont(toolFont);
		this.getToolLinearPreDefModels().removeListeners();
		this.getToolLinearPreDefModels().addActionListener(frame);
		this.getToolLinearPreDefModels().setCommand(new OpenBuildUpCommand(frame, this));
		this.getPanel().add(this.getToolLinearPreDefModels());

		// Planes
		ImageIcon img13 = new ImageIcon(Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/frameBeamModel.gif")));
		JLabel ico13 = new JLabel();
		ico13.setIcon(img13);
		ico13.setBounds(305, 25, 50, 50);
		this.getPanel().add(ico13);

		this.getToolLinearPlaneModels().setBounds(360, 25, 90, 30);
		this.getToolLinearPlaneModels().setBackground(backColor);
		this.getToolLinearPlaneModels().setBorderPainted(false);
		this.getToolLinearPlaneModels().setFont(toolFont);
		this.getToolLinearPlaneModels().removeListeners();
		this.getToolLinearPlaneModels().addActionListener(frame);
		this.getToolLinearPlaneModels().setEnabled(true);
		this.getToolLinearPlaneModels().setCommand(new OpenNewPlaneGeoModelCommand(frame));
		this.getPanel().add(this.getToolLinearPlaneModels());

		// Shells
		ImageIcon img14 = new ImageIcon(Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/frameBeamModel.gif")));
		JLabel ico14 = new JLabel();
		ico14.setIcon(img14);
		ico14.setBounds(455, 25, 50, 50);
		this.getPanel().add(ico14);

		this.getToolLinearShellModels().setBounds(510, 25, 90, 30);
		this.getToolLinearShellModels().setBackground(backColor);
		this.getToolLinearShellModels().setBorderPainted(false);
		this.getToolLinearShellModels().setFont(toolFont);
		this.getToolLinearShellModels().removeListeners();
		this.getToolLinearShellModels().addActionListener(frame);
		this.getToolLinearShellModels().setEnabled(false);
		this.getPanel().add(this.getToolLinearShellModels());

		// Solids
		ImageIcon img15 = new ImageIcon(Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/frameBeamModel.gif")));
		JLabel ico15 = new JLabel();
		ico15.setIcon(img15);
		ico15.setBounds(605, 25, 50, 50);
		this.getPanel().add(ico15);

		this.getToolLinearSolidModels().setBounds(660, 25, 90, 30);
		this.getToolLinearSolidModels().setBackground(backColor);
		this.getToolLinearSolidModels().setBorderPainted(false);
		this.getToolLinearSolidModels().setFont(toolFont);
		this.getToolLinearSolidModels().removeListeners();
		this.getToolLinearSolidModels().addActionListener(frame);
		this.getToolLinearSolidModels().setEnabled(false);
		this.getPanel().add(this.getToolLinearSolidModels());

		// Static Physically Nonlinear Analysis of:
		JLabel title2 = new JLabel("Static Physically Nonlinear Analysis of:");
		title2.setBounds(5, 105, 300, 20);
		title2.setBackground(backColor);
		title2.setFont(titleFont);
		this.getPanel().add(title2);

		// Frames
		ImageIcon img21 = new ImageIcon(Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/frameBeamModel.gif")));
		JLabel ico21 = new JLabel();
		ico21.setIcon(img21);
		ico21.setBounds(5, 125, 50, 50);
		this.getPanel().add(ico21);

		this.getToolPhyNonLinearFrameModels().setBounds(60, 125, 90, 30);
		this.getToolPhyNonLinearFrameModels().setBackground(backColor);
		this.getToolPhyNonLinearFrameModels().setBorderPainted(false);
		this.getToolPhyNonLinearFrameModels().setFont(toolFont);
		this.getToolPhyNonLinearFrameModels().removeListeners();
		this.getToolPhyNonLinearFrameModels().addActionListener(frame);
		this.getToolPhyNonLinearFrameModels().setEnabled(false);
		this.getPanel().add(this.getToolPhyNonLinearFrameModels());

		// Planes
		ImageIcon img22 = new ImageIcon(Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/frameBeamModel.gif")));
		JLabel ico22 = new JLabel();
		ico22.setIcon(img22);
		ico22.setBounds(155, 125, 50, 50);
		this.getPanel().add(ico22);

		this.getToolPhyNonLinarPlaneModels().setBounds(210, 125, 90, 30);
		this.getToolPhyNonLinarPlaneModels().setBackground(backColor);
		this.getToolPhyNonLinarPlaneModels().setBorderPainted(false);
		this.getToolPhyNonLinarPlaneModels().setFont(toolFont);
		this.getToolPhyNonLinarPlaneModels().removeListeners();
		this.getToolPhyNonLinarPlaneModels().addActionListener(frame);
		this.getToolPhyNonLinarPlaneModels().setEnabled(false);
		this.getPanel().add(this.getToolPhyNonLinarPlaneModels());

		// Plates
		ImageIcon img23 = new ImageIcon(Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/frameBeamModel.gif")));
		JLabel ico23 = new JLabel();
		ico23.setIcon(img23);
		ico23.setBounds(305, 125, 50, 50);
		this.getPanel().add(ico23);

		this.getToolPhyNonLinearPlateModels().setBounds(360, 125, 90, 30);
		this.getToolPhyNonLinearPlateModels().setBackground(backColor);
		this.getToolPhyNonLinearPlateModels().setBorderPainted(false);
		this.getToolPhyNonLinearPlateModels().setFont(toolFont);
		this.getToolPhyNonLinearPlateModels().removeListeners();
		this.getToolPhyNonLinearPlateModels().addActionListener(frame);
		this.getToolPhyNonLinearPlateModels().setEnabled(false);
		this.getPanel().add(this.getToolPhyNonLinearPlateModels());

		// Shells
		ImageIcon img24 = new ImageIcon(Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/frameBeamModel.gif")));
		JLabel ico24 = new JLabel();
		ico24.setIcon(img24);
		ico24.setBounds(455, 125, 50, 50);
		this.getPanel().add(ico24);

		this.getToolPhyNonLinearShellModels().setBounds(510, 125, 90, 30);
		this.getToolPhyNonLinearShellModels().setBackground(backColor);
		this.getToolPhyNonLinearShellModels().setBorderPainted(false);
		this.getToolPhyNonLinearShellModels().setFont(toolFont);
		this.getToolPhyNonLinearShellModels().removeListeners();
		this.getToolPhyNonLinearShellModels().addActionListener(frame);
		this.getToolPhyNonLinearShellModels().setEnabled(false);
		this.getPanel().add(this.getToolPhyNonLinearShellModels());

		// Solids
		ImageIcon img25 = new ImageIcon(Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/frameBeamModel.gif")));
		JLabel ico25 = new JLabel();
		ico25.setIcon(img25);
		ico25.setBounds(605, 125, 50, 50);
		this.getPanel().add(ico25);

		this.getToolPhyNonLinearSolidModels().setBounds(660, 125, 90, 30);
		this.getToolPhyNonLinearSolidModels().setBackground(backColor);
		this.getToolPhyNonLinearSolidModels().setBorderPainted(false);
		this.getToolPhyNonLinearSolidModels().setFont(toolFont);
		this.getToolPhyNonLinearSolidModels().removeListeners();
		this.getToolPhyNonLinearSolidModels().addActionListener(frame);
		this.getToolPhyNonLinearSolidModels().setEnabled(false);
		this.getPanel().add(this.getToolPhyNonLinearSolidModels());

		// Static Geometrically Nonlinear Analysis of:
		JLabel title3 = new JLabel("Static Geometrically Nonlinear Analysis of:");
		title3.setBounds(5, 205, 300, 20);
		title3.setBackground(backColor);
		title3.setFont(titleFont);
		this.getPanel().add(title3);

		// Frames
		ImageIcon img31 = new ImageIcon(Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/frameBeamModel.gif")));
		JLabel ico31 = new JLabel();
		ico31.setIcon(img31);
		ico31.setBounds(5, 225, 50, 50);
		this.getPanel().add(ico31);

		this.getToolGeoNonLinearFrameModels().setBounds(60, 225, 90, 30);
		this.getToolGeoNonLinearFrameModels().setBackground(backColor);
		this.getToolGeoNonLinearFrameModels().setBorderPainted(false);
		this.getToolGeoNonLinearFrameModels().setFont(toolFont);
		this.getToolGeoNonLinearFrameModels().removeListeners();
		this.getToolGeoNonLinearFrameModels().addActionListener(frame);
		this.getToolGeoNonLinearFrameModels().setEnabled(false);
		this.getPanel().add(this.getToolGeoNonLinearFrameModels());

		// Planes
		ImageIcon img32 = new ImageIcon(Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/frameBeamModel.gif")));
		JLabel ico32 = new JLabel();
		ico32.setIcon(img32);
		ico32.setBounds(155, 225, 50, 50);
		this.getPanel().add(ico32);

		this.getToolGeoNonLinarPlaneModels().setBounds(210, 225, 90, 30);
		this.getToolGeoNonLinarPlaneModels().setBackground(backColor);
		this.getToolGeoNonLinarPlaneModels().setBorderPainted(false);
		this.getToolGeoNonLinarPlaneModels().setFont(toolFont);
		this.getToolGeoNonLinarPlaneModels().removeListeners();
		this.getToolGeoNonLinarPlaneModels().addActionListener(frame);
		this.getToolGeoNonLinarPlaneModels().setEnabled(false);
		this.getPanel().add(this.getToolGeoNonLinarPlaneModels());

		// Plates
		ImageIcon img33 = new ImageIcon(Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/frameBeamModel.gif")));
		JLabel ico33 = new JLabel();
		ico33.setIcon(img33);
		ico33.setBounds(305, 225, 50, 50);
		this.getPanel().add(ico33);

		this.getToolGeoNonLinearPlateModels().setBounds(360, 225, 90, 30);
		this.getToolGeoNonLinearPlateModels().setBackground(backColor);
		this.getToolGeoNonLinearPlateModels().setBorderPainted(false);
		this.getToolGeoNonLinearPlateModels().setFont(toolFont);
		this.getToolGeoNonLinearPlateModels().removeListeners();
		this.getToolGeoNonLinearPlateModels().addActionListener(frame);
		this.getToolGeoNonLinearPlateModels().setEnabled(false);
		this.getPanel().add(this.getToolGeoNonLinearPlateModels());

		// Shells
		ImageIcon img34 = new ImageIcon(Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/frameBeamModel.gif")));
		JLabel ico34 = new JLabel();
		ico34.setIcon(img34);
		ico34.setBounds(455, 225, 50, 50);
		this.getPanel().add(ico34);

		this.getToolGeoNonLinearShellModels().setBounds(510, 225, 90, 30);
		this.getToolGeoNonLinearShellModels().setBackground(backColor);
		this.getToolGeoNonLinearShellModels().setBorderPainted(false);
		this.getToolGeoNonLinearShellModels().setFont(toolFont);
		this.getToolGeoNonLinearShellModels().removeListeners();
		this.getToolGeoNonLinearShellModels().addActionListener(frame);
		this.getToolGeoNonLinearShellModels().setEnabled(false);
		this.getPanel().add(this.getToolGeoNonLinearShellModels());

		// Solids
		ImageIcon img35 = new ImageIcon(Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/frameBeamModel.gif")));
		JLabel ico35 = new JLabel();
		ico35.setIcon(img35);
		ico35.setBounds(605, 225, 50, 50);
		this.getPanel().add(ico35);

		this.getToolGeoNonLinearSolidModels().setBounds(660, 225, 90, 30);
		this.getToolGeoNonLinearSolidModels().setBackground(backColor);
		this.getToolGeoNonLinearSolidModels().setBorderPainted(false);
		this.getToolGeoNonLinearSolidModels().setFont(toolFont);
		this.getToolGeoNonLinearSolidModels().removeListeners();
		this.getToolGeoNonLinearSolidModels().addActionListener(frame);
		this.getToolGeoNonLinearSolidModels().setEnabled(false);
		this.getPanel().add(this.getToolGeoNonLinearSolidModels());

		// Dynamic Linear Analysis of:
		JLabel title4 = new JLabel("Dynamic Linear Analysis of:");
		title4.setBounds(5, 305, 300, 20);
		title4.setBackground(backColor);
		title4.setFont(titleFont);
		this.getPanel().add(title4);

		// Frames
		ImageIcon img41 = new ImageIcon(Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/frameBeamModel.gif")));
		JLabel ico41 = new JLabel();
		ico41.setIcon(img41);
		ico41.setBounds(5, 325, 50, 50);
		this.getPanel().add(ico41);

		this.getToolDynamicLinearFrameModels().setBounds(60, 325, 90, 30);
		this.getToolDynamicLinearFrameModels().setBackground(backColor);
		this.getToolDynamicLinearFrameModels().setBorderPainted(false);
		this.getToolDynamicLinearFrameModels().setFont(toolFont);
		this.getToolDynamicLinearFrameModels().removeListeners();
		this.getToolDynamicLinearFrameModels().addActionListener(frame);
		this.getToolDynamicLinearFrameModels().setEnabled(false);
		this.getPanel().add(this.getToolDynamicLinearFrameModels());

		// Planes
		ImageIcon img42 = new ImageIcon(Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/frameBeamModel.gif")));
		JLabel ico42 = new JLabel();
		ico42.setIcon(img42);
		ico42.setBounds(155, 325, 50, 50);
		this.getPanel().add(ico42);

		this.getToolDynamicLinearPlaneModels().setBounds(210, 325, 90, 30);
		this.getToolDynamicLinearPlaneModels().setBackground(backColor);
		this.getToolDynamicLinearPlaneModels().setBorderPainted(false);
		this.getToolDynamicLinearPlaneModels().setFont(toolFont);
		this.getToolDynamicLinearPlaneModels().removeListeners();
		this.getToolDynamicLinearPlaneModels().addActionListener(frame);
		this.getToolDynamicLinearPlaneModels().setEnabled(false);
		this.getPanel().add(this.getToolDynamicLinearPlaneModels());

		// Plates
		ImageIcon img43 = new ImageIcon(Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/frameBeamModel.gif")));
		JLabel ico43 = new JLabel();
		ico43.setIcon(img43);
		ico43.setBounds(305, 325, 50, 50);
		this.getPanel().add(ico43);

		this.getToolDynamicLinearPlateModels().setBounds(360, 325, 90, 30);
		this.getToolDynamicLinearPlateModels().setBackground(backColor);
		this.getToolDynamicLinearPlateModels().setBorderPainted(false);
		this.getToolDynamicLinearPlateModels().setFont(toolFont);
		this.getToolDynamicLinearPlateModels().removeListeners();
		this.getToolDynamicLinearPlateModels().addActionListener(frame);
		this.getToolDynamicLinearPlateModels().setEnabled(false);
		this.getPanel().add(this.getToolDynamicLinearPlateModels());

		// Shells
		ImageIcon img44 = new ImageIcon(Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/frameBeamModel.gif")));
		JLabel ico44 = new JLabel();
		ico44.setIcon(img44);
		ico44.setBounds(455, 325, 50, 50);
		this.getPanel().add(ico44);

		this.getToolDynamicLinearShellModels().setBounds(510, 325, 90, 30);
		this.getToolDynamicLinearShellModels().setBackground(backColor);
		this.getToolDynamicLinearShellModels().setBorderPainted(false);
		this.getToolDynamicLinearShellModels().setFont(toolFont);
		this.getToolDynamicLinearShellModels().removeListeners();
		this.getToolDynamicLinearShellModels().addActionListener(frame);
		this.getToolDynamicLinearShellModels().setEnabled(false);
		this.getPanel().add(this.getToolDynamicLinearShellModels());

		// Solids
		ImageIcon img45 = new ImageIcon(Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/frameBeamModel.gif")));
		JLabel ico45 = new JLabel();
		ico45.setIcon(img45);
		ico45.setBounds(605, 325, 50, 50);
		this.getPanel().add(ico45);

		this.getToolDynamicLinearSolidModels().setBounds(660, 325, 90, 30);
		this.getToolDynamicLinearSolidModels().setBackground(backColor);
		this.getToolDynamicLinearSolidModels().setBorderPainted(false);
		this.getToolDynamicLinearSolidModels().setFont(toolFont);
		this.getToolDynamicLinearSolidModels().removeListeners();
		this.getToolDynamicLinearSolidModels().addActionListener(frame);
		this.getToolDynamicLinearSolidModels().setEnabled(false);
		this.getPanel().add(this.getToolDynamicLinearSolidModels());

		// Others INSANE Tools:
		JLabel title5 = new JLabel("Others INSANE Tools:");
		title5.setBounds(5, 395, 300, 20);
		title5.setBackground(backColor);
		title5.setFont(titleFont);
		this.getPanel().add(title5);

		// Cross section Editor
		ImageIcon img51 = new ImageIcon(Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/frameBeamModel.gif")));
		JLabel ico51 = new JLabel();
		ico51.setIcon(img51);
		ico51.setBounds(5, 415, 50, 50);
		this.getPanel().add(ico51);

		this.getToolCrossSection().setBounds(60, 415, 90, 30);
		this.getToolCrossSection().setBackground(backColor);
		this.getToolCrossSection().setBorderPainted(false);
		this.getToolCrossSection().setFont(toolFont);
		this.getToolCrossSection().removeListeners();
		this.getToolCrossSection().addActionListener(frame);
		this.getPanel().add(this.getToolCrossSection());

		// INSANE Mesh
		ImageIcon img52 = new ImageIcon(Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/frameBeamModel.gif")));
		JLabel ico52 = new JLabel();
		ico52.setIcon(img52);
		ico52.setBounds(155, 415, 50, 50);
		this.getPanel().add(ico52);

		this.getToolMesh().setBounds(210, 415, 90, 30);
		this.getToolMesh().setBackground(backColor);
		this.getToolMesh().setBorderPainted(false);
		this.getToolMesh().setFont(toolFont);
		this.getToolMesh().removeListeners();
		this.getToolMesh().addActionListener(frame);
		this.getToolMesh().setEnabled(false);
		this.getPanel().add(this.getToolMesh());

		// Solver from File
		ImageIcon img53 = new ImageIcon(Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/frameBeamModel.gif")));
		JLabel ico53 = new JLabel();
		ico53.setIcon(img53);
		ico53.setBounds(305, 415, 50, 50);
		this.getPanel().add(ico53);

		this.getToolSolverFromFile().setBounds(360, 415, 90, 30);
		this.getToolSolverFromFile().setBackground(backColor);
		this.getToolSolverFromFile().setBorderPainted(false);
		this.getToolSolverFromFile().setFont(toolFont);
		this.getToolSolverFromFile().removeListeners();
		this.getToolSolverFromFile().addActionListener(frame);
		this.getToolSolverFromFile().setEnabled(true);
		this.getPanel().add(this.getToolSolverFromFile());

		// Post Processor from File
		ImageIcon img54 = new ImageIcon(Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/frameBeamModel.gif")));
		JLabel ico54 = new JLabel();
		ico54.setIcon(img54);
		ico54.setBounds(455, 415, 50, 50);
		this.getPanel().add(ico54);

		this.getToolPosFromFile().setBounds(510, 415, 90, 30);
		this.getToolPosFromFile().setBackground(backColor);
		this.getToolPosFromFile().setBorderPainted(false);
		this.getToolPosFromFile().setFont(toolFont);
		this.getToolPosFromFile().removeListeners();
		this.getToolPosFromFile().addActionListener(frame);
		this.getToolPosFromFile().setEnabled(true);
		this.getPanel().add(this.getToolPosFromFile());

		// XYZPlot
		ImageIcon img55 = new ImageIcon(Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/frameBeamModel.gif")));
		JLabel ico55 = new JLabel();
		ico55.setIcon(img55);
		ico55.setBounds(605, 415, 50, 50);
		this.getPanel().add(ico55);

		this.getToolXYZPlot().setBounds(660, 415, 90, 30);
		this.getToolXYZPlot().setBackground(backColor);
		this.getToolXYZPlot().setBorderPainted(false);
		this.getToolXYZPlot().setFont(toolFont);
		this.getToolXYZPlot().removeListeners();
		this.getToolXYZPlot().addActionListener(frame);
		this.getToolXYZPlot().setEnabled(true);
		this.getToolXYZPlot().setCommand(new LoadXYZPlotCommand(frame));
		this.getPanel().add(this.getToolXYZPlot());

	}

	/**
	 * @return container.
	 */
	private Container getPanel() {
		return this.panel;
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
	public CmdMenu getToolLinearPreDefModels() {
		return toolLinarPreDefModels;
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
	public CmdMenu getToolLinearPlaneModels() {
		return toolLinearPlaneModels;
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
	 * @return the XYZPlot
	 */
	public CmdMenu getToolXYZPlot() {
		return toolXYZPlot;
	}

	/**
	 * @return the toolLinarPlaneModels
	 */
	public CmdMenu getToolLinarPlaneModels() {
		return toolLinarPreDefModels;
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
}
