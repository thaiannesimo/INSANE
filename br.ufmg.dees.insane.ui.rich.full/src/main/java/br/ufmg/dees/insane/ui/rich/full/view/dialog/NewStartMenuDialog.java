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

package br.ufmg.dees.insane.ui.rich.full.view.dialog;

import br.ufmg.dees.insane.commons.CmdButton;
import br.ufmg.dees.insane.commons.command.DoesNothingCommand;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.ui.rich.attributes.view.command.OpenBuiltUpCommand;
import br.ufmg.dees.insane.ui.rich.crosssection.view.command.OpenCrossSectionCommand;
import br.ufmg.dees.insane.ui.rich.full.view.command.LoadMeshfreeCommand;
import br.ufmg.dees.insane.ui.rich.full.view.command.NewJoglFrameModelCommand;
import br.ufmg.dees.insane.ui.rich.full.view.command.OpenNewPlaneGeoModelCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.LoadPostpXmlCommand;
import br.ufmg.dees.insane.ui.rich.solution.view.command.LoadSolverCommand;
import br.ufmg.dees.insane.xyzplot.view.command.LoadXyzPlotCommand;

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

/**
 * NewStartMenuDialog class.
 * @author Samuel Silva Penna
 */
public class NewStartMenuDialog extends JFrame {

  private static final long serialVersionUID = 1L;

  private Color background = new Color(245, 245, 245);

  // INSANE Models
  private final CmdButton toolLinearFrameModels = new CmdButton();
  private final CmdButton toolLinearPlaneModels = new CmdButton();
  private final CmdButton toolLinarPreDefModels = new CmdButton();
  private final CmdButton toolLinarDegenerationModels = new CmdButton();

  // INSANE tools
  private final CmdButton toolSolverFromFile = new CmdButton();
  private final CmdButton toolSolveMeshfreeFromFile = new CmdButton();
  private final CmdButton toolPosFromFile = new CmdButton();
  private final CmdButton toolXyzPlot = new CmdButton();
  private final CmdButton logoAbout = new CmdButton();

  private InsaneInterface frame;
  private ResourceBundle bundle;
  private JPanel panel;

  /**
   * The default constructor.
   * 
   * @param frame the InsaneInterface.
   */
  public NewStartMenuDialog(InsaneInterface frame) {
    this.frame = frame;
    this.setResizable(true);
    this.bundle = ResourceBundle.getBundle("UiRichPrep", frame.getLocale());
    initComponents();
  }

  /** Initializes the components of the dialog. */
  public void initComponents() {
    Image ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);

    Dimension dim = new Dimension(690, 300);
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
    panel.setBounds(0, 0, 690, 300);
    getContentPane().add(panel);
    panel.setBackground(background);

    // Static Linear Analysis of:
    JLabel title1 = new JLabel("Analysis options:");
    title1.setBounds(10, 5, 200, 20);
    
    title1.setBackground(background);
    Font titleFont = new Font(Font.SERIF, Font.BOLD, 12);
    title1.setFont(titleFont);
    panel.add(title1);

    // Frames
    ImageIcon img11 = new ImageIcon(Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/initialdialog/frames.gif")));
    this.toolLinearFrameModels.setIcon(img11);
    this.toolLinearFrameModels.setToolTipText("Frame");
    this.toolLinearFrameModels.setBounds(30, 30, 70, 70);
    this.toolLinearFrameModels.setBackground(background);
    this.toolLinearFrameModels.setBorderPainted(true);
    // this.toolLinearFrameModels.setFocusable(false);
    Font toolFont = new Font(Font.SERIF, Font.ITALIC, 12);
    this.toolLinearFrameModels.setFont(toolFont);
    this.toolLinearFrameModels.removeListeners();
    this.toolLinearFrameModels.addActionListener(this.frame);
    this.toolLinearFrameModels.setCommand(new NewJoglFrameModelCommand(frame, this));
    this.panel.add(this.toolLinearFrameModels);

    JLabel lb1 = new JLabel("Frame");
    lb1.setBounds(30, 75, 150, 70);
    this.panel.add(lb1);

    // Planes
    ImageIcon img13 = new ImageIcon(Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/initialdialog/Planes.gif")));
    this.toolLinearPlaneModels.setIcon(img13);
    this.toolLinearPlaneModels.setToolTipText("Plane");
    this.toolLinearPlaneModels.setBounds(145, 30, 70, 70);
    this.toolLinearPlaneModels.setBackground(background);
    this.toolLinearPlaneModels.setBorderPainted(true);
    // this.toolLinearFrameModels.setFocusable(false);
    this.toolLinearPlaneModels.setFont(toolFont);
    this.toolLinearPlaneModels.removeListeners();
    this.toolLinearPlaneModels.addActionListener(frame);
    this.toolLinearPlaneModels.setEnabled(true);
    this.toolLinearPlaneModels.setCommand(new OpenNewPlaneGeoModelCommand(frame, this)); // frame
    this.panel.add(this.toolLinearPlaneModels);

    JLabel lb2 = new JLabel("Plane");
    lb2.setBounds(145, 75, 150, 70);
    this.panel.add(lb2);

    // Predefined models
    ImageIcon img12 = new ImageIcon(Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/frameBeamModel.gif")));
    this.toolLinarPreDefModels.setIcon(img12);
    this.toolLinarPreDefModels.setToolTipText("Predefined");
    this.toolLinarPreDefModels.setBounds(260, 30, 70, 70);
    this.toolLinarPreDefModels.setBackground(background);
    this.toolLinarPreDefModels.setBorderPainted(true);
    // this.toolLinarPreDefModels.setFocusable(false);
    this.toolLinarPreDefModels.setFont(toolFont);
    this.toolLinarPreDefModels.removeListeners();
    this.toolLinarPreDefModels.addActionListener(frame);
    this.toolLinarPreDefModels.setEnabled(true);
    this.toolLinarPreDefModels.setCommand(new OpenBuiltUpCommand(frame, this));
    this.panel.add(this.toolLinarPreDefModels);

    JLabel lb3 = new JLabel("Predefined");
    lb3.setBounds(260, 75, 150, 70);
    this.panel.add(lb3);

    // Other INSANE Tools:
    JLabel title5 = new JLabel("Tools:");
    title5.setBounds(10, 140, 300, 20);
    title5.setBackground(background);
    title5.setFont(titleFont);
    this.panel.add(title5);

    // Solver from File
    ImageIcon img53 = new ImageIcon(Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/initialdialog/ConsoleSolver.gif")));
    this.toolSolverFromFile.setIcon(img53);
    this.toolSolverFromFile.setToolTipText("Solver by file");
    this.toolSolverFromFile.setBounds(30, 170, 70, 70);
    this.toolSolverFromFile.setBackground(background);
    this.toolSolverFromFile.setBorderPainted(true);
    // this.toolSolverFromFile.setFocusable(false);
    this.toolSolverFromFile.setFont(toolFont);
    this.toolSolverFromFile.removeListeners();
    this.toolSolverFromFile.addActionListener(frame);
    this.toolSolverFromFile.setEnabled(true);
    this.toolSolverFromFile.setCommand(new LoadSolverCommand(frame));
    this.panel.add(this.toolSolverFromFile);

    JLabel lb4 = new JLabel("Solver by file");
    lb4.setBounds(30, 215, 150, 70);
    this.panel.add(lb4);
    
 // Meshfree Solver from File
    this.toolSolveMeshfreeFromFile.setIcon(img53);
    this.toolSolveMeshfreeFromFile.setToolTipText("Solve meshfree by file");
    this.toolSolveMeshfreeFromFile.setBounds(490, 170, 70, 70);
    this.toolSolveMeshfreeFromFile.setBackground(background);
    this.toolSolveMeshfreeFromFile.setBorderPainted(true);
    // this.toolSolverFromFile.setFocusable(false);
    this.toolSolveMeshfreeFromFile.setFont(toolFont);
    this.toolSolveMeshfreeFromFile.removeListeners();
    this.toolSolveMeshfreeFromFile.addActionListener(frame);
    this.toolSolveMeshfreeFromFile.setEnabled(true);
    this.toolSolveMeshfreeFromFile.setCommand(new LoadMeshfreeCommand(frame));
    this.panel.add(this.toolSolveMeshfreeFromFile);

    JLabel lb8 = new JLabel("Solve meshfree by file");
    lb8.setBounds(490, 215, 150, 70);
    this.panel.add(lb8);

    // Post Processor from File
    ImageIcon img54 = new ImageIcon(Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/initialdialog/ViewRes.gif")));
    this.toolPosFromFile.setIcon(img54);
    this.toolPosFromFile.setToolTipText("View results");
    this.toolPosFromFile.setBounds(145, 170, 70, 70);
    this.toolPosFromFile.setBackground(background);
    this.toolPosFromFile.setBorderPainted(true);
    // this.toolPosFromFile.setFocusable(false);
    this.toolPosFromFile.setFont(toolFont);
    this.toolPosFromFile.removeListeners();
    this.toolPosFromFile.addActionListener(frame);
    this.toolPosFromFile.setEnabled(true);
    this.toolPosFromFile.setCommand(new LoadPostpXmlCommand(frame));
    this.panel.add(this.toolPosFromFile);

    JLabel lb5 = new JLabel("View results");
    lb5.setBounds(145, 215, 150, 70);
    this.panel.add(lb5);

    // XYZPlot
    ImageIcon img55 = new ImageIcon(Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/initialdialog/XYZPlotTool.gif")));
    this.toolXyzPlot.setIcon(img55);
    this.toolXyzPlot.setToolTipText("XYZPlot");
    this.toolXyzPlot.setBounds(260, 170, 70, 70);
    this.toolXyzPlot.setBackground(background);
    this.toolXyzPlot.setBorderPainted(true);
    // this.toolXYZPlot.setFocusable(false);
    this.toolXyzPlot.setFont(toolFont);
    this.toolXyzPlot.removeListeners();
    this.toolXyzPlot.addActionListener(frame);
    this.toolXyzPlot.setEnabled(true);
    this.toolXyzPlot.setCommand(new LoadXyzPlotCommand(frame));
    this.panel.add(this.toolXyzPlot);

    JLabel lb6 = new JLabel("XYZPlot");
    lb6.setBounds(260, 215, 150, 70);
    this.panel.add(lb6);

    // Degeneration Models
    ImageIcon img16 = new ImageIcon(
        Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/DEGicon.gif")));
    // ImageIcon img16 = new
    // ImageIcon(Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Degeneration.gif")));
    this.toolLinarDegenerationModels.setIcon(img16);
    this.toolLinarDegenerationModels.setToolTipText("Degeneration models");
    this.toolLinarDegenerationModels.setBounds(375, 170, 70, 70);
    this.toolLinarDegenerationModels.setBackground(background);
    this.toolLinarDegenerationModels.setBorderPainted(true);
    // this.toolLinarDegenerationModels.setFocusable(false);
    this.toolLinarDegenerationModels.setFont(toolFont);
    this.toolLinarDegenerationModels.removeListeners();
    this.toolLinarDegenerationModels.addActionListener(frame);
    this.toolLinarDegenerationModels.setEnabled(true);
    this.toolLinarDegenerationModels.setCommand(new OpenCrossSectionCommand(frame, this));
    this.panel.add(this.toolLinarDegenerationModels);

    JLabel lb7 = new JLabel("Cross section");
    lb7.setBounds(375, 215, 150, 70);
    this.panel.add(lb7);

    // Font font = new Font(Font.MONOSPACED, Font.PLAIN, 10);
    // JLabel lb7 = new JLabel("Universidade Federal de Minas Gerias");
    // lb7.setFont(font);
    // lb7.setBounds(340, 15, 250, 70);
    // this.panel.add(lb7);

    ImageIcon img56 = new ImageIcon(Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/initialdialog/logoInit.gif")));
    this.logoAbout.setIcon(img56);
    // this.logoAbout.setToolTipText("About");
    this.logoAbout.setBounds(375, 30, 90, 90);
    this.logoAbout.setBackground(background);
    this.logoAbout.setBorderPainted(false);
    this.logoAbout.setFocusable(false);
    this.logoAbout.setFont(toolFont);
    this.logoAbout.removeListeners();
    this.logoAbout.addActionListener(frame);
    this.logoAbout.setEnabled(true);
    this.logoAbout.setCommand(new DoesNothingCommand());
    this.panel.add(this.logoAbout);

  }

}