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
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.ui.rich.crosssection.InternalInterfaceCrossSection;
import br.ufmg.dees.insane.ui.rich.crosssection.controller.CrossSectionController;
import br.ufmg.dees.insane.ui.rich.crosssection.model.CrossSectionGeometricModel;
import br.ufmg.dees.insane.ui.rich.crosssection.view.CrossSectionViewState;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.TextField;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.NumberFormat;
import java.util.HashMap;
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
 * This is the dialog box for the DiscretizeCrossSectionCommand. It fills the
 * model's {@link PrescribedDegeneration}.
 * 
 * @author Débora Cordeiro
 * @since 2008
 */
public class CrossSectionPropertiesDialog extends JDialog {
  // Variables declaration

  private static final long serialVersionUID = 1L;
  private ResourceBundle bundle;

  // fields
  private TextField fieldForArea;
  private TextField fieldForIz;
  private TextField fieldForIy;
  private TextField fieldForIx;
  private TextField fieldForIcz;
  private TextField fieldForIcy;
  private TextField fieldForIcx;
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
  private JLabel labelCz;
  private JLabel labelCy;
  private JLabel labelCx;
  private JLabel labelFormFactorY;
  private JLabel labelFormFactorX;

  // buttons
  private JButton okButton;

  // panels
  private JPanel panelArea;
  private JPanel panelInertia;
  private JPanel panelFormFactors;

  private InternalInterfaceCrossSection intFrame;
  private CrossSectionViewState state;

  /**
   * The Constructor method for this class.
   * 
   * @param parent the parent
   * @param modal the modal
   */
  public CrossSectionPropertiesDialog(InternalInterfaceCrossSection parent, boolean modal) {
    super(parent.getOwner(), modal);
    this.intFrame = parent;
    this.state = (CrossSectionViewState) ((IView) intFrame.getView()).getViewState();
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.ui.rich.crosssection.langpack.UiRichCrosssection",
        intFrame.getOwner().getLocale());
    initComponents();
  }

  /**
   * The method initializes this dialog.
   */
  private void initComponents() {

    Image ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);
    this.setSize(new Dimension(250, 475));
    this.setPreferredSize(new Dimension(250, 475));
    this.setMaximumSize(new Dimension(250, 475));
    this.setMinimumSize(new Dimension(250, 475));

    this.setResizable(false);
    this.setTitle(bundle.getString("dlgCSPTitle"));
    this.setLocationRelativeTo(this.intFrame.getOwner());
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    getContentPane().setLayout(null);

    // panel area
    panelArea = new JPanel();
    panelArea.setLayout(null);
    panelArea.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgCSPPPanelArea"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelArea.setBounds(5, 5, 230, 60);
    getContentPane().add(panelArea);

    // panel inertia
    panelInertia = new JPanel();
    panelInertia.setLayout(null);
    panelInertia.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgCSPInertia"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelInertia.setBounds(5, 70, 230, 240);
    getContentPane().add(panelInertia);

    // panel form factors
    panelFormFactors = new JPanel();
    panelFormFactors.setLayout(null);
    panelFormFactors.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgDCSPPPanelFormFactors"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelFormFactors.setBounds(5, 315, 230, 90);
    getContentPane().add(panelFormFactors);

    // area
    labelArea = new JLabel();
    labelArea.setText(bundle.getString("dlgCSPLLabelArea"));
    labelArea.setFont(new Font("Arial", Font.PLAIN, 11));
    panelArea.add(labelArea);
    labelArea.setBounds(10, 20, 50, 25);
    
    CrossSectionGeometricModel model = ((CrossSectionController) ((IView) intFrame.getView()).getController()).getCrossSection();
    HashMap<String, Double> map = model.calculateProperties();
    
    fieldForArea = new TextField();
    
    fieldForArea.setText("" + map.get("AREA"));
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

    fieldForIx = new TextField();
    fieldForIx.setText("" + map.get("Ix"));
    fieldForIx.setFont(new Font("Arial", Font.PLAIN, 11));
    panelInertia.add(fieldForIx);
    fieldForIx.setBounds(60, 30, 130, 25);
    fieldForIx.setEditable(false);

    // Iy
    labelY = new JLabel();
    labelY.setText("Iy: ");
    labelY.setFont(new Font("Arial", Font.PLAIN, 11));
    panelInertia.add(labelY);
    labelY.setBounds(10, 60, 50, 25);

    fieldForIy = new TextField();
    fieldForIy.setText("" + map.get("Iy"));
    fieldForIy.setFont(new Font("Arial", Font.PLAIN, 11));
    panelInertia.add(fieldForIy);
    fieldForIy.setBounds(60, 60, 130, 25);
    fieldForIy.setEditable(false);

    // Iz
    labelZ = new JLabel();
    labelZ.setText("Iz: ");
    labelZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelInertia.add(labelZ);
    labelZ.setBounds(10, 90, 50, 25);

    fieldForIz = new TextField();
    fieldForIz.setText("" + map.get("Iz"));
    fieldForIz.setFont(new Font("Arial", Font.PLAIN, 11));
    panelInertia.add(fieldForIz);
    fieldForIz.setBounds(60, 90, 130, 25);
    fieldForIz.setEditable(false);

    labelCentroid1 = new JLabel();
    labelCentroid1.setText(bundle.getString("dlgCSPCentroidals"));
    labelCentroid1.setFont(new Font("Arial", Font.PLAIN, 11));
    panelInertia.add(labelCentroid1);
    labelCentroid1.setBounds(10, 115, 230, 20);

    // Icx
    labelCx = new JLabel();
    labelCx.setText("ICx: ");
    labelCx.setFont(new Font("Arial", Font.PLAIN, 11));
    panelInertia.add(labelCx);
    labelCx.setBounds(10, 135, 50, 25);

    fieldForIcx = new TextField();
    fieldForIcx.setText("" + map.get("Icx"));
    fieldForIcx.setFont(new Font("Arial", Font.PLAIN, 11));
    panelInertia.add(fieldForIcx);
    fieldForIcx.setBounds(60, 135, 130, 25);
    fieldForIcx.setEditable(false);

    // ICy
    labelCy = new JLabel();
    labelCy.setText("ICy: ");
    labelCy.setFont(new Font("Arial", Font.PLAIN, 11));
    panelInertia.add(labelCy);
    labelCy.setBounds(10, 165, 50, 25);

    fieldForIcy = new TextField();
    fieldForIcy.setText("" + map.get("Icy"));
    fieldForIcy.setFont(new Font("Arial", Font.PLAIN, 11));
    panelInertia.add(fieldForIcy);
    fieldForIcy.setBounds(60, 165, 130, 25);
    fieldForIcy.setEditable(false);

    // Iz
    labelCz = new JLabel();
    labelCz.setText("ICz: ");
    labelCz.setFont(new Font("Arial", Font.PLAIN, 11));
    panelInertia.add(labelCz);
    labelCz.setBounds(10, 195, 50, 25);

    fieldForIcz = new TextField();
    fieldForIcz.setText("" + (map.get("Icx") + map.get("Icy")));
    fieldForIcz.setFont(new Font("Arial", Font.PLAIN, 11));
    panelInertia.add(fieldForIcz);
    fieldForIcz.setBounds(60, 195, 130, 25);
    fieldForIcz.setEditable(false);

    NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.UK);
    numberFormat.setMaximumFractionDigits(3);

    labelCentroid2 = new JLabel();
    labelCentroid2.setText(bundle.getString("dlgCSPCentroid") + "(" + numberFormat.format(model.getCentroid().getX())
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
    fieldForFormFactorY.setText("" + map.get("FormFactorY"));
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
    double fx = 0.0;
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