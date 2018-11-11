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

package br.ufmg.dees.insane.ui.rich.crosssection.view.dialog;

import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.ui.rich.crosssection.InternalInterfaceCrossSection;
import br.ufmg.dees.insane.ui.rich.crosssection.controller.CrossSectionController;
import br.ufmg.dees.insane.ui.rich.crosssection.model.GenericPolygonCrossSectionGeometricModel;
import br.ufmg.dees.insane.ui.rich.crosssection.view.CrossSectionViewState;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

/**
 * This is the dialog box for the DrawPolygonCommand. This dialog allows the
 * user to draw a polygon by giving it's points in the counter-clock-wise sense.
 * 
 * @author Debora Cordeiro
 * @since 2008
 */
public class DrawPolygonDialog extends JDialog {

  // Variables declaration
  private static final long serialVersionUID = 1L;
  private ResourceBundle bundle;
  // fields
  private DecimalField fieldForX;
  private DecimalField fieldForY;
  private DecimalField fieldForZ;
  // labels
  private JLabel labelX;
  private JLabel labelY;
  private JLabel labelZ;
  // buttons
  private JButton addPointButton;
  private JButton okButton;
  private JButton cancelButton;

  private JPanel panel;
  private InternalInterfaceCrossSection intFrame;
  private CrossSectionViewState state;

  private ArrayList<IPoint3d> pointList = new ArrayList<IPoint3d>();

  /**
   * The Constructor method for this class.
   * 
   * @param parent the parent
   * @param modal the modal
   */
  public DrawPolygonDialog(InternalInterfaceCrossSection parent, boolean modal) {
    super(parent.getOwner(), modal);
    this.intFrame = parent;
    this.state = (CrossSectionViewState) ((IView) intFrame.getView()).getViewState();
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.ui.rich.crosssection.langpack.UiRichCrosssection",
        intFrame.getOwner().getLocale());

    initComponents();
  }

  /**
   * This method initializes the dialog.
   */
  private void initComponents() {
    Image ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));

    this.setIconImage(ico);

    this.setSize(new Dimension(250, 190));
    this.setPreferredSize(new Dimension(250, 190));
    this.setMaximumSize(new Dimension(250, 190));
    this.setMinimumSize(new Dimension(250, 190));

    this.setResizable(false);
    this.setTitle(bundle.getString("dlgDPTitle"));
    this.setLocationRelativeTo(this.intFrame.getOwner());
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    getContentPane().setLayout(null);

    panel = new JPanel();
    panel.setLayout(null);
    panel.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgDPPPanel"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 8)));
    panel.setBounds(5, 5, 100, 115);
    getContentPane().add(panel);

    // labels
    // x
    labelX = new JLabel();
    labelX.setText("X");
    labelX.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(labelX);
    labelX.setBounds(10, 20, 20, 25);
    // y
    labelY = new JLabel();
    labelY.setText("Y");
    labelY.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(labelY);
    labelY.setBounds(10, 50, 20, 25);
    // z
    labelZ = new JLabel();
    labelZ.setText("Z");
    labelZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(labelZ);
    labelZ.setBounds(10, 80, 20, 25);

    // fields
    fieldForX = new DecimalField();
    fieldForX.setText("0.0");
    fieldForX.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(fieldForX);
    fieldForX.setBounds(30, 20, 50, 25);

    fieldForY = new DecimalField();
    fieldForY.setText("0.0");
    fieldForY.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(fieldForY);
    fieldForY.setBounds(30, 50, 50, 25);

    fieldForZ = new DecimalField();
    fieldForZ.setText("0.0");
    if (state.isZLocked()) {
      fieldForZ.setText("" + state.getZ());
    }
    fieldForZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(fieldForZ);
    fieldForZ.setBounds(30, 80, 50, 25);

    // addPoint button
    addPointButton = new JButton();

    addPointButton.setText(bundle.getString("dlgDPBtnAddPoint"));
    addPointButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(addPointButton);
    addPointButton.setBounds(15, 125, 80, 25);
    addPointButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {

        IPoint3d p = new IPoint3d(Double.parseDouble(fieldForX.getText()), Double.parseDouble(fieldForY.getText()),
            Double.parseDouble(fieldForZ.getText()));
        pointList.add(p);

        fieldForX.setText("0.0");
        fieldForY.setText("0.0");
        fieldForZ.setText("0.0");

        if (state.isZLocked()) {
          fieldForZ.setText("" + state.getZ());
        }

        fieldForX.repaint();

      }
    });

    // OK button
    okButton = new JButton();

    okButton.setText(bundle.getString("dlgDPBtnOk"));
    okButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(okButton);
    okButton.setBounds(125, 40, 80, 25);
    okButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        ((CrossSectionController) ((IView) intFrame.getView()).getController()).clearCs();

        GenericPolygonCrossSectionGeometricModel cS = new GenericPolygonCrossSectionGeometricModel(pointList);

        if (state.isZLocked()) {
          for (int i = 0; i < cS.getDataStructure().getVerticesList().size(); i++) {
            cS.getDataStructure().getVerticesList().get(i).getCoords().setZ(state.getZ());
          }
        }

        ((CrossSectionController) ((IView) intFrame.getView()).getController()).setCrossSection(cS);
        ((CrossSectionController) ((IView) intFrame.getView()).getController()).getEdgesComposer().setCrossSection(cS);
        ((CrossSectionController) ((IView) intFrame.getView()).getController()).getFacesComposer().setCrossSection(cS);
        ((CrossSectionController) ((IView) intFrame.getView()).getController()).getVertexComposer().setCrossSection(cS);

        ((CrossSectionController) ((IView) intFrame.getView()).getController()).fit();
        ((IView) intFrame.getView()).getDrawingArea().recompose();

        close();

      }
    });

    // Cancel button
    cancelButton = new JButton();
    cancelButton.setText(bundle.getString("dlgDPBtnCancel"));
    cancelButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(cancelButton);
    cancelButton.setBounds(125, 80, 80, 25);
    cancelButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        close();
      }
    });

  } // end of initComponents

  /**
   * The method disposes this dialog.
   */
  private void close() {
    this.dispose();
  }

  /**
   * Returns the state.
   * @return the state
   */
  public CrossSectionViewState getState() {
    return state;
  }

  /**
   * Sets the state.
   * @param state the state to set
   */
  public void setState(CrossSectionViewState state) {
    this.state = state;
  }

}
