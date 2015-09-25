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

import br.ufmg.dees.insane.commons.CmdButton;
import br.ufmg.dees.insane.commons.CmdMenu;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.ui.rich.attributes.view.command.OpenBuildUpCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.LoadPostpXMLCommand;
import br.ufmg.dees.insane.ui.rich.solution.view.command.LoadSolverCommand;
import br.ufmg.dees.insane.xyzPlot.view.command.LoadXYZPlotCommand;

/**
 * @author Samuel Silva Penna
 */
public class NewStartMenuDialog extends JFrame {

	private static final long serialVersionUID = 1L;

	private Color background = new Color(245, 245, 245);
	
	// INSANE Models
	private final CmdMenu toolLinearFrameModels = new CmdMenu("");
	private final CmdMenu toolLinarPreDefModels = new CmdMenu("Predefined Models");
	private final CmdMenu toolLinearPlaneModels = new CmdMenu("Planes");
	
	// INSANE tools
	private final CmdMenu toolSolverFromFile = new CmdMenu("Solver");
	private final CmdMenu toolPosFromFile = new CmdMenu("View Results");
	private final CmdMenu toolXYZPlot = new CmdMenu("XYZPlot");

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
		getContentPane().setBackground(background);

		// panel
		panel = new JPanel();
		panel.setLayout(null);
		panel.setBounds(15, 5, 740, 490);
		getContentPane().add(panel);
		panel.setBackground(background);

		// Static Linear Analysis of:
		JLabel title1 = new JLabel("Analysis Options:");
		title1.setBounds(5, 5, 200, 20);
		Font toolFont = new Font(Font.SERIF, Font.ITALIC, 12);
		title1.setBackground(background);
		Font titleFont = new Font(Font.SERIF, Font.BOLD, 12);
		title1.setFont(titleFont);
		panel.add(title1);

		// Frames
		ImageIcon img11 = new ImageIcon(Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/frameBeamModel.gif")));
		JLabel ico11 = new JLabel();
		ico11.setIcon(img11);
		ico11.setBounds(5, 30, 50, 50);
		this.panel.add(ico11);

		this.toolLinearFrameModels.setBounds(60, 30, 90, 30);
		this.toolLinearFrameModels.setText("Frames");
		this.toolLinearFrameModels.setBackground(background);
		this.toolLinearFrameModels.setBorderPainted(false);
		this.toolLinearFrameModels.setFont(toolFont);
		this.toolLinearFrameModels.removeListeners();
		this.toolLinearFrameModels.addActionListener(this.frame);
		this.toolLinearFrameModels.setCommand(new NewJOGLFrameModelCommand(frame, this));
		this.panel.add(this.toolLinearFrameModels);

		// Planes
		ImageIcon img13 = new ImageIcon(Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/frameBeamModel.gif")));
		JLabel ico13 = new JLabel();
		ico13.setIcon(img13);
		ico13.setBounds(155, 30, 50, 50);
		this.panel.add(ico13);
		
		this.toolLinearPlaneModels.setBounds(210, 30, 90, 30);
		this.toolLinearPlaneModels.setText("Planes");
		this.toolLinearPlaneModels.setBackground(background);
		this.toolLinearPlaneModels.setBorderPainted(false);
		this.toolLinearPlaneModels.setFont(toolFont);
		this.toolLinearPlaneModels.removeListeners();
		this.toolLinearPlaneModels.addActionListener(frame);
		this.toolSolverFromFile.setEnabled(true);
		this.toolLinearPlaneModels.setCommand(new OpenNewPlaneGeoModelCommand(frame));
		this.panel.add(this.toolLinearPlaneModels);

		// Pre defined Models
		ImageIcon img12 = new ImageIcon(Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/frameBeamModel.gif")));
		JLabel ico12 = new JLabel();
		ico12.setIcon(img12);
		ico12.setBounds(305, 30, 50, 50);
		this.panel.add(ico12);

		this.toolLinarPreDefModels.setBounds(360, 30, 95, 30);
		this.toolLinearPlaneModels.setText("Planes");
		this.toolLinarPreDefModels.setBackground(background);
		this.toolLinarPreDefModels.setBorderPainted(false);
		this.toolLinarPreDefModels.setFont(toolFont);
		this.toolLinarPreDefModels.removeListeners();
		this.toolLinarPreDefModels.addActionListener(frame);
		this.toolSolverFromFile.setEnabled(true);
		this.toolLinarPreDefModels.setCommand(new OpenBuildUpCommand(frame, this));
		this.panel.add(this.toolLinarPreDefModels);
		
		// Others INSANE Tools:
		JLabel title5 = new JLabel("Tools:");
		title5.setBounds(5, 90, 300, 20);
		title5.setBackground(background);
		title5.setFont(titleFont);
		this.panel.add(title5);

		// Solver from File
		ImageIcon img53 = new ImageIcon(Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/frameBeamModel.gif")));
		JLabel ico53 = new JLabel();
		ico53.setIcon(img53);
		ico53.setBounds(5, 115, 50, 50);
		this.panel.add(ico53);

		this.toolSolverFromFile.setBounds(60, 115, 90, 30);
		this.toolSolverFromFile.setBackground(background);
		this.toolSolverFromFile.setBorderPainted(false);
		this.toolSolverFromFile.setFont(toolFont);
		this.toolSolverFromFile.removeListeners();
		this.toolSolverFromFile.addActionListener(frame);
		this.toolSolverFromFile.setEnabled(true);
		this.toolSolverFromFile.setCommand(new LoadSolverCommand(frame));
		this.panel.add(this.toolSolverFromFile);

		// Post Processor from File
		ImageIcon img54 = new ImageIcon(Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/frameBeamModel.gif")));
		JLabel ico54 = new JLabel();
		ico54.setIcon(img54);
		ico54.setBounds(155, 115, 50, 50);
		this.panel.add(ico54);

		this.toolPosFromFile.setBounds(210, 115, 90, 30);
		this.toolPosFromFile.setBackground(background);
		this.toolPosFromFile.setBorderPainted(false);
		this.toolPosFromFile.setFont(toolFont);
		this.toolPosFromFile.removeListeners();
		this.toolPosFromFile.addActionListener(frame);
		this.toolPosFromFile.setEnabled(true);
		this.toolPosFromFile.setCommand(new LoadPostpXMLCommand(frame));
		this.panel.add(this.toolPosFromFile);

		// XYZPlot
		ImageIcon img55 = new ImageIcon(Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/frameBeamModel.gif")));
		JLabel ico55 = new JLabel();
		ico55.setIcon(img55);
		ico55.setBounds(305, 115, 50, 50);
		this.panel.add(ico55);

		this.toolXYZPlot.setBounds(360, 115, 90, 30);
		this.toolXYZPlot.setBackground(background);
		this.toolXYZPlot.setBorderPainted(false);
		this.toolXYZPlot.setFont(toolFont);
		this.toolXYZPlot.removeListeners();
		this.toolXYZPlot.addActionListener(frame);
		this.toolXYZPlot.setEnabled(true);
		this.toolXYZPlot.setCommand(new LoadXYZPlotCommand(frame));
		this.panel.add(this.toolXYZPlot);

	}

	
}
