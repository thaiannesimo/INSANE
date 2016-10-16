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

import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.ui.rich.crosssection.InternalInterfaceDiscreteCrossSection;
import br.ufmg.dees.insane.ui.rich.crosssection.controller.DiscreteCrossSectionController;
import br.ufmg.dees.insane.ui.rich.crosssection.model.DiscreteCrossSectionModel;
import br.ufmg.dees.insane.ui.rich.crosssection.view.DiscreteCrossSectionViewState;
import br.ufmg.dees.insane.util.geometricproperties.DomainDiscretizedGeometricProperties;
import br.ufmg.dees.insane.util.geometricproperties.IGeometricPoint;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.IVolume;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.TextField;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

/**
 * This is the dialog box for the DiscreteCrossSectionPropertiesCommand.
 * 
 * @author Débora Cordeiro
 * @since 2008
 */
public class DiscreteCrossSectionPropertiesDialog extends JDialog {

  // Variables declaration

  private static final long serialVersionUID = 1L;
  private ResourceBundle bundle;

  // fields
  private TextField fieldForArea;
  private TextField fieldForIZ;
  private TextField fieldForIY;
  private TextField fieldForIX;
  private TextField fieldForICZ;
  private TextField fieldForICY;
  private TextField fieldForICX;
  private TextField fieldForFormFactorY;
  private TextField fieldForFormFactorX;

  // labels
  private JLabel labelArea;
  private JLabel labelOrigin;
  private JLabel labelZ;
  private JLabel labelY;
  private JLabel labelX;
  private JLabel labelCentroid1;
  private JLabel labelCentroid2;
  private JLabel labelCZ;
  private JLabel labelCY;
  private JLabel labelCX;
  private JLabel labelFormFactorY;
  private JLabel labelFormFactorX;

  // buttons
  private JButton okButton;

  // panels
  private JPanel panelArea;
  private JPanel panelInertia;
  private JPanel panelFormFactors;

  private InternalInterfaceDiscreteCrossSection intFrame;
  private DiscreteCrossSectionViewState state;

  /**
   * The Constructor method for this class.
   * 
   * @param parent the parent
   * @param modal the modal
   */
  public DiscreteCrossSectionPropertiesDialog(InternalInterfaceDiscreteCrossSection parent,
      boolean modal) {
    super(parent.getOwner(), modal);
    this.intFrame = parent;
    this.state = (DiscreteCrossSectionViewState) ((IView) intFrame.getView()).getViewState();
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.ui.rich.crosssection.langpack.UiRichCrosssection",
        intFrame.getOwner().getLocale());
    initComponents();
  }

  /**
   * The method initializes this dialog.
   */
  private void initComponents() {

    DiscreteCrossSectionModel model = ((DiscreteCrossSectionController) ((IView) intFrame.getView())
        .getController()).getDiscreteCrossSectionModel();

    HalfEdgeDataStructure data = model.getDiscreteDataStructure();

    ArrayList<IGeometricPoint> newGeoPoints = new ArrayList<IGeometricPoint>();

    for (int i = 0; i < data.getFacesList().size(); i++) {
      Face face = data.getFacesList().get(i);
      IPoint3d p = (IPoint3d) face.getValue("point");
      double dx = (Double) face.getValue("dx");
      double dy = (Double) face.getValue("dy");
      double dz = (Double) face.getValue("dz");

      IGeometricPoint newGeoP = new IGeometricPoint(new IPoint3d(-p.getZ(), p.getY(), -p.getX()),
          new IVolume(dz, dy, dx));

      newGeoPoints.add(newGeoP);

    }

    DomainDiscretizedGeometricProperties domainDiscretizedGeoProp = new DomainDiscretizedGeometricProperties(
        newGeoPoints);

    double a = domainDiscretizedGeoProp.getArea();
    double ix = domainDiscretizedGeoProp.getInertiaZ();
    double iy = domainDiscretizedGeoProp.getInertiaY();
    double iz = domainDiscretizedGeoProp.getInertiaX();
    double fy = domainDiscretizedGeoProp.getFormFactorY();
    double fx = domainDiscretizedGeoProp.getFormFactorZ();

    double dA = (Double) data.getFacesList().get(0).getValue("dx")
        * (Double) data.getFacesList().get(0).getValue("dy");
    double auxQy = 0.0;
    double auxQx = 0.0;

    for (int i = 0; i < data.getFacesList().size(); i++) {
      double x = ((IPoint3d) data.getFacesList().get(i).getValue("point")).getX();
      double y = ((IPoint3d) data.getFacesList().get(i).getValue("point")).getY();

      auxQy += dA * x;
      auxQx += dA * y;

    }

    double xC = auxQy / a;
    double yC = auxQx / a;

    model.setCentroid(new IPoint3d(xC, yC, 0.0));

    // Moment of inertia (xC, yC)
    // applying Parallel Axis Theorem... (iC = i - area * d * d)
    double iCX = ix - a * yC * yC;
    double iCY = iy - a * xC * xC;

    Image ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);
    this.setSize(new Dimension(250, 475));
    this.setPreferredSize(new Dimension(250, 475));
    this.setMaximumSize(new Dimension(250, 475));
    this.setMinimumSize(new Dimension(250, 475));

    this.setResizable(false);
    this.setTitle(bundle.getString("dlgDCSPTitle"));
    this.setLocationRelativeTo(this.intFrame.getOwner());
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    getContentPane().setLayout(null);

    // panel area
    panelArea = new JPanel();
    panelArea.setLayout(null);
    panelArea.setBorder(BorderFactory.createTitledBorder(null,
        bundle.getString("dlgDCSPPPanelArea"), TitledBorder.DEFAULT_JUSTIFICATION,
        TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelArea.setBounds(5, 5, 230, 60);
    getContentPane().add(panelArea);

    // panel inertia
    panelInertia = new JPanel();
    panelInertia.setLayout(null);
    panelInertia.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgCSPInertia"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION,
        new Font("Arial", 0, 11)));
    panelInertia.setBounds(5, 70, 230, 240);
    getContentPane().add(panelInertia);

    // panel form factors
    panelFormFactors = new JPanel();
    panelFormFactors.setLayout(null);
    panelFormFactors.setBorder(BorderFactory.createTitledBorder(null,
        bundle.getString("dlgDCSPPPanelFormFactors"), TitledBorder.DEFAULT_JUSTIFICATION,
        TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelFormFactors.setBounds(5, 315, 230, 90);
    getContentPane().add(panelFormFactors);

    // area
    labelArea = new JLabel();
    labelArea.setText(bundle.getString("dlgDCSPLLabelArea"));
    labelArea.setFont(new Font("Arial", Font.PLAIN, 11));
    panelArea.add(labelArea);
    labelArea.setBounds(10, 20, 50, 25);

    fieldForArea = new TextField();
    fieldForArea.setText("" + a);
    fieldForArea.setFont(new Font("Arial", Font.PLAIN, 11));
    panelArea.add(fieldForArea);
    fieldForArea.setBounds(60, 20, 130, 25);
    fieldForArea.setEditable(false);

    labelOrigin = new JLabel();
    labelOrigin.setText("I) x & y ");
    labelOrigin.setFont(new Font("Arial", Font.PLAIN, 11));
    panelInertia.add(labelOrigin);
    labelOrigin.setBounds(10, 10, 230, 20);

    // inertia
    // Ix
    labelX = new JLabel();
    labelX.setText("Ix: ");
    labelX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelInertia.add(labelX);
    labelX.setBounds(10, 30, 50, 25);

    fieldForIX = new TextField();
    fieldForIX.setText("" + ix);
    fieldForIX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelInertia.add(fieldForIX);
    fieldForIX.setBounds(60, 30, 130, 25);
    fieldForIX.setEditable(false);

    // Iy
    labelY = new JLabel();
    labelY.setText("Iy: ");
    labelY.setFont(new Font("Arial", Font.PLAIN, 11));
    panelInertia.add(labelY);
    labelY.setBounds(10, 60, 50, 25);

    fieldForIY = new TextField();
    fieldForIY.setText("" + iy);
    fieldForIY.setFont(new Font("Arial", Font.PLAIN, 11));
    panelInertia.add(fieldForIY);
    fieldForIY.setBounds(60, 60, 130, 25);
    fieldForIY.setEditable(false);

    // Iz
    labelZ = new JLabel();
    labelZ.setText("Iz: ");
    labelZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelInertia.add(labelZ);
    labelZ.setBounds(10, 90, 50, 25);

    fieldForIZ = new TextField();
    fieldForIZ.setText("" + iz);
    fieldForIZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelInertia.add(fieldForIZ);
    fieldForIZ.setBounds(60, 90, 130, 25);
    fieldForIZ.setEditable(false);

    labelCentroid1 = new JLabel();
    labelCentroid1.setText(bundle.getString("dlgCSPCentroidals"));
    labelCentroid1.setFont(new Font("Arial", Font.PLAIN, 11));
    panelInertia.add(labelCentroid1);
    labelCentroid1.setBounds(10, 115, 230, 20);

    // Icx
    labelCX = new JLabel();
    labelCX.setText("ICx: ");
    labelCX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelInertia.add(labelCX);
    labelCX.setBounds(10, 135, 50, 25);

    fieldForICX = new TextField();
    fieldForICX.setText("" + iCX);
    fieldForICX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelInertia.add(fieldForICX);
    fieldForICX.setBounds(60, 135, 130, 25);
    fieldForICX.setEditable(false);

    // ICy
    labelCY = new JLabel();
    labelCY.setText("ICy: ");
    labelCY.setFont(new Font("Arial", Font.PLAIN, 11));
    panelInertia.add(labelCY);
    labelCY.setBounds(10, 165, 50, 25);

    fieldForICY = new TextField();
    fieldForICY.setText("" + iCY);
    fieldForICY.setFont(new Font("Arial", Font.PLAIN, 11));
    panelInertia.add(fieldForICY);
    fieldForICY.setBounds(60, 165, 130, 25);
    fieldForICY.setEditable(false);

    // Iz
    labelCZ = new JLabel();
    labelCZ.setText("ICz: ");
    labelCZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelInertia.add(labelCZ);
    labelCZ.setBounds(10, 195, 50, 25);

    fieldForICZ = new TextField();
    fieldForICZ.setText("" + (iCY + iCX));
    fieldForICZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelInertia.add(fieldForICZ);
    fieldForICZ.setBounds(60, 195, 130, 25);
    fieldForICZ.setEditable(false);

    NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.UK);
    numberFormat.setMaximumFractionDigits(3);

    labelCentroid2 = new JLabel();
    labelCentroid2.setText(
        bundle.getString("dlgCSPCentroid") + "(" + numberFormat.format(model.getCentroid().getX())
            + ", " + numberFormat.format(model.getCentroid().getY()) + ", "
            + numberFormat.format(model.getCentroid().getZ()) + ")");
    labelCentroid2.setFont(new Font("Arial", Font.PLAIN, 11));
    panelInertia.add(labelCentroid2);
    labelCentroid2.setBounds(10, 220, 230, 25);

    // form factors
    // Y
    labelFormFactorY = new JLabel();
    labelFormFactorY.setText("Y: ");
    labelFormFactorY.setFont(new Font("Arial", Font.PLAIN, 11));
    panelFormFactors.add(labelFormFactorY);
    labelFormFactorY.setBounds(10, 20, 50, 25);

    fieldForFormFactorY = new TextField();
    fieldForFormFactorY.setText("" + fy);
    fieldForFormFactorY.setFont(new Font("Arial", Font.PLAIN, 11));
    panelFormFactors.add(fieldForFormFactorY);
    fieldForFormFactorY.setBounds(60, 20, 130, 25);
    fieldForFormFactorY.setEditable(false);

    // X
    labelFormFactorX = new JLabel();
    labelFormFactorX.setText("X: ");
    labelFormFactorX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelFormFactors.add(labelFormFactorX);
    labelFormFactorX.setBounds(10, 50, 50, 25);

    fieldForFormFactorX = new TextField();
    fieldForFormFactorX.setText("" + fx);
    fieldForFormFactorX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelFormFactors.add(fieldForFormFactorX);
    fieldForFormFactorX.setBounds(60, 50, 130, 25);
    fieldForFormFactorX.setEditable(false);

    // OK button
    okButton = new JButton();
    okButton.setText(bundle.getString("dlgDCSPBtnOk"));
    okButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(okButton);
    okButton.setBounds(85, 415, 80, 25);
    okButton.addActionListener(new ActionListener() {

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
   * @return the state
   */
  public DiscreteCrossSectionViewState getState() {
    return state;
  }

  /**
   * @param state the state to set
   */
  public void setState(DiscreteCrossSectionViewState state) {
    this.state = state;
  }

}
