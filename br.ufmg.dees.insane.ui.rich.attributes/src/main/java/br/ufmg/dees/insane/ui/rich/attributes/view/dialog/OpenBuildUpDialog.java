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

package br.ufmg.dees.insane.ui.rich.attributes.view.dialog;

import br.ufmg.dees.insane.commons.CmdButton;
import br.ufmg.dees.insane.commons.view.InsaneInterface;

import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JDialog;
import javax.swing.JPanel;

/**
 * A dialog to choose a predefined framed structure.
 * 
 * @author Rodrigo Aragao, Samuel Silva Penna
 * @since 10 October 2012 last modification 201509225
 * 
 */
public class OpenBuildUpDialog extends JDialog implements ActionListener {

  private InsaneInterface parent;
  private JPanel panel = new JPanel();

  // Create the buttons
  private static CmdButton btnPlaneFrame = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Frame.gif")));
  private static CmdButton btnSpaceFrame = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SpaceFrame.gif")));
  private static CmdButton btnGrid = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Grid16.gif")));
  private static CmdButton btnBeam = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/VigaCont16.gif")));
  private static CmdButton btnPrattTruss = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/PrattTruss.png")));
  private static CmdButton btnRPrattTruss = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/RectangularPrattTruss1.png")));
  private static CmdButton btnHoweTruss = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/HoweTruss.png")));
  private static CmdButton btnRHoweTruss = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/RectangularHoweTruss1.png")));
  private static CmdButton btnFSphericalDome = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SphericalDome.gif")));
  private static CmdButton btnFCylindricalShell = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/FrameCylindricalShell.gif")));

  private static final long serialVersionUID = 1L;

  /**
   * This constructor default.
   * 
   * @param parent the parent
   */
  public OpenBuildUpDialog(InsaneInterface parent) {
    this.parent = parent;
    initComponents();
  }

  /**
   * Initializes the components of the dialog.
   */
  public void initComponents() {

    // Creates the dialog
    panel.add(btnBeam);
    panel.add(btnPlaneFrame);
    panel.add(btnSpaceFrame);
    panel.add(btnGrid);
    panel.add(btnPrattTruss);
    panel.add(btnRPrattTruss);
    panel.add(btnHoweTruss);
    panel.add(btnRHoweTruss);
    panel.add(btnFSphericalDome);
    panel.add(btnFCylindricalShell);

    panel.setLayout(new GridLayout(5, 2, 30, 30));
    panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

    this.setSize(400, 450);
    this.add(panel);
    this.setLocationRelativeTo(null);
    this.setTitle("Modelos Pre-definidos");
    this.setDefaultCloseOperation(DISPOSE_ON_CLOSE);

    // Creates the buttons
    btnBeam.setVisible(true);
    btnBeam.setText("Beam");
    btnBeam.removeListeners();
    btnBeam.addActionListener(this);

    btnPlaneFrame.setVisible(true);
    btnPlaneFrame.setText("Plane Frame");
    btnPlaneFrame.removeListeners();
    btnPlaneFrame.addActionListener(this);

    btnSpaceFrame.setText("Space Frame");
    btnSpaceFrame.setVisible(true);
    btnSpaceFrame.removeListeners();
    btnSpaceFrame.addActionListener(this);

    btnGrid.setText("Grid");
    btnGrid.setVisible(true);
    btnGrid.removeListeners();
    btnGrid.addActionListener(this);

    btnPrattTruss.setText("Pratt Truss");
    btnPrattTruss.setVisible(true);
    btnPrattTruss.removeListeners();
    btnPrattTruss.addActionListener(this);

    btnRPrattTruss.setText("RPratt Truss");
    btnRPrattTruss.setVisible(true);
    btnRPrattTruss.removeListeners();
    btnRPrattTruss.addActionListener(this);

    btnHoweTruss.setText("Howe Truss");
    btnHoweTruss.setVisible(true);
    btnHoweTruss.removeListeners();
    btnHoweTruss.addActionListener(this);

    btnRHoweTruss.setText("RHowe Truss");
    btnRHoweTruss.setVisible(true);
    btnRHoweTruss.removeListeners();
    btnRHoweTruss.addActionListener(this);

    btnFSphericalDome.setText("FSpherical Dome");
    btnFSphericalDome.setVisible(true);
    btnFSphericalDome.removeListeners();
    btnFSphericalDome.addActionListener(this);

    btnFCylindricalShell.setText("FCylindrical Shell");
    btnFCylindricalShell.setVisible(true);
    btnFCylindricalShell.removeListeners();
    btnFCylindricalShell.addActionListener(this);
  }

  /** {@inheritDoc} */
  public void actionPerformed(ActionEvent e) {
    if (e.getSource() == btnBeam) {
      DrawBuildUpBeamDialog deg = new DrawBuildUpBeamDialog(parent);
      deg.setVisible(true);
      this.dispose();
    }
    if (e.getSource() == btnPlaneFrame) {
      DrawBuildUpPlaneFrameDialog deg = new DrawBuildUpPlaneFrameDialog(parent);
      deg.setVisible(true);
      this.dispose();
    }
    if (e.getSource() == btnSpaceFrame) {
      DrawBuildUpSpaceFrameDialog deg = new DrawBuildUpSpaceFrameDialog(parent);
      deg.setVisible(true);
      this.dispose();
    }
    if (e.getSource() == btnGrid) {
      DrawBuildUpGridDialog deg = new DrawBuildUpGridDialog(parent);
      deg.setVisible(true);
      this.dispose();
    }
    if (e.getSource() == btnPrattTruss) {
      DrawBuildUpPrattTrussDialog deg = new DrawBuildUpPrattTrussDialog(parent);
      deg.setVisible(true);
      this.dispose();
    }
    if (e.getSource() == btnRPrattTruss) {
      DrawBuildUpRPrattTrussDialog deg = new DrawBuildUpRPrattTrussDialog(parent);
      deg.setVisible(true);
      this.dispose();
    }
    if (e.getSource() == btnHoweTruss) {
      DrawBuildUpHoweTrussDialog deg = new DrawBuildUpHoweTrussDialog(parent);
      deg.setVisible(true);
      this.dispose();
    }
    if (e.getSource() == btnRHoweTruss) {
      DrawBuildUpRHoweTrussDialog deg = new DrawBuildUpRHoweTrussDialog(parent);
      deg.setVisible(true);
      this.dispose();
    }
    if (e.getSource() == btnFSphericalDome) {
      DrawBuildUpFSphericalDomeDialog deg = new DrawBuildUpFSphericalDomeDialog(parent);
      deg.setVisible(true);
      this.dispose();
    }
    if (e.getSource() == btnFCylindricalShell) {
      DrawBuildUpFCylindricalShellDialog deg = new DrawBuildUpFCylindricalShellDialog(parent);
      deg.setVisible(true);
      this.dispose();
    }
  }
}