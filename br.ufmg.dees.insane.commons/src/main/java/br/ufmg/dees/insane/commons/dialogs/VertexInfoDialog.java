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

package br.ufmg.dees.insane.commons.dialogs;

import br.ufmg.dees.insane.commons.controller.Controller;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

/**
 * A dialog to list information about the vertices. <br>
 * 
 * @author Vilela, Carlos Henrique Belem
 * @since 07 nov 2008
 */
public class VertexInfoDialog extends JDialog implements ActionListener {

  private static final long serialVersionUID = 1L;
  // labels
  private JLabel labelEnterID;
  private JLabel labelX;
  private JLabel labelY;
  private JLabel labelZ;
  private JLabel labelEnterX;
  private JLabel labelEnterY;
  private JLabel labelEnterZ;
  private JLabel labelID;

  // fields
  private DecimalField fieldEnterID;
  private DecimalField fieldEnterX;
  private DecimalField fieldEnterY;
  private DecimalField fieldEnterZ;

  // buttons
  private JButton getVertexCoordsButton;
  private JButton getVertexIDButton;
  private JButton closeButton;

  // panels
  private JPanel panelVertexCoords;
  private JPanel panelVertexID;

  private IPoint3d zero = new IPoint3d();
  private Vertex vertex = new Vertex(null, zero);

  private InternalInterface intFrame;
  private HalfEdgeDataStructure dataStructure;
  private ResourceBundle bundle;

  /**
   * The Constructor method for this class.
   * 
   * @param parent the parent
   * @param modal the modal
   */
  public VertexInfoDialog(InternalInterface parent, boolean modal) {
    super(parent.getOwner(), modal);
    this.intFrame = parent;
    this.dataStructure = ((Controller) ((IView) parent.getView()).getController()).getModel();
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.DrawingAreaJOGL",
        intFrame.getOwner().getLocale());
    initComponents();
  }

  // ****************************************************************************

  /**
   * Initializes the components of the dialog.
   * 
   */
  public void initComponents() {
    Image ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);

    Dimension dim = new Dimension(280, 220);
    this.setSize(dim);
    this.setPreferredSize(dim);
    this.setMaximumSize(dim);
    this.setMinimumSize(dim);

    this.setResizable(false);
    this.setTitle(bundle.getString("dlgVITitle"));
    this.setLocationRelativeTo(this.intFrame.getOwner());
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    getContentPane().setLayout(null);

    // vertex coords panel
    panelVertexCoords = new JPanel();
    panelVertexCoords.setLayout(null);
    panelVertexCoords.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgDMPanelVCoords"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelVertexCoords.setBounds(5, 5, 130, 150);
    getContentPane().add(panelVertexCoords);

    // enter vertex ID label
    labelEnterID = new JLabel();
    labelEnterID.setText("       ID");
    labelEnterID.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertexCoords.add(labelEnterID);
    labelEnterID.setBounds(10, 15, 50, 25);

    // enter ID field
    fieldEnterID = new DecimalField();
    fieldEnterID.setText("0");
    fieldEnterID.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertexCoords.add(fieldEnterID);
    fieldEnterID.setBounds(65, 15, 30, 25);

    // get coords button
    getVertexCoordsButton = new JButton();
    getVertexCoordsButton.setText(bundle.getString("dlgVIGetCoords"));
    getVertexCoordsButton.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertexCoords.add(getVertexCoordsButton);
    getVertexCoordsButton.setBounds(5, 45, 120, 25);
    getVertexCoordsButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        vertex = null;
        boolean aux = false;
        try {
          vertex = dataStructure.getVertex(fieldEnterID.getText().trim());
          labelX.setText("X: " + vertex.getCoords().getX());
          labelY.setText("Y: " + vertex.getCoords().getY());
          labelZ.setText("Z: " + vertex.getCoords().getZ());
          labelX.repaint();
          labelY.repaint();
          labelZ.repaint();
          aux = true;
        } catch (NumberFormatException nfe) {
          aux = false;
          labelX.setText("X: " + bundle.getString("dlgNull"));
          labelY.setText("Y: " + bundle.getString("dlgNull"));
          labelZ.setText("Z: " + bundle.getString("dlgNull"));
          labelX.repaint();
          labelY.repaint();
          labelZ.repaint();
        } catch (NullPointerException npe) {
          aux = false;
          labelX.setText("X: " + bundle.getString("dlgNull"));
          labelY.setText("Y: " + bundle.getString("dlgNull"));
          labelZ.setText("Z: " + bundle.getString("dlgNull"));
          labelX.repaint();
          labelY.repaint();
          labelZ.repaint();
        }

        if (!aux) {
          JOptionPane.showMessageDialog(intFrame, bundle.getString("dlgVIError1"), bundle.getString("dlgVIError"), 2);
        }

      }
    });

    // X coordinate label
    labelX = new JLabel();
    labelX.setText("X: " + bundle.getString("dlgNull"));
    labelX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertexCoords.add(labelX);
    labelX.setBounds(15, 75, 100, 25);
    panelVertexCoords.updateUI();

    // Y coordinate label
    labelY = new JLabel();
    labelY.setText("Y: " + bundle.getString("dlgNull"));
    labelY.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertexCoords.add(labelY);
    labelY.setBounds(15, 100, 100, 25);
    panelVertexCoords.updateUI();

    // Z coordinate label
    labelZ = new JLabel();
    labelZ.setText("Z: " + bundle.getString("dlgNull"));
    labelZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertexCoords.add(labelZ);
    labelZ.setBounds(15, 125, 100, 25);
    panelVertexCoords.updateUI();

    // vertex ID panel
    panelVertexID = new JPanel();
    panelVertexID.setLayout(null);
    panelVertexID.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgVertexID"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelVertexID.setBounds(140, 5, 130, 150);
    getContentPane().add(panelVertexID);

    // enter coord X label
    labelEnterX = new JLabel();
    labelEnterX.setText(bundle.getString("dlgCoordX2"));
    labelEnterX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertexID.add(labelEnterX);
    labelEnterX.setBounds(10, 15, 50, 25);

    // enter coord X field
    fieldEnterX = new DecimalField();
    fieldEnterX.setText("0.0");
    fieldEnterX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertexID.add(fieldEnterX);
    fieldEnterX.setBounds(70, 15, 50, 25);

    // enter coord Y label
    labelEnterY = new JLabel();
    labelEnterY.setText(bundle.getString("dlgCoordY2"));
    labelEnterY.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertexID.add(labelEnterY);
    labelEnterY.setBounds(10, 40, 50, 25);

    // enter coord Y field
    fieldEnterY = new DecimalField();
    fieldEnterY.setText("0.0");
    fieldEnterY.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertexID.add(fieldEnterY);
    fieldEnterY.setBounds(70, 40, 50, 25);

    // enter coord Z label
    labelEnterZ = new JLabel();
    labelEnterZ.setText(bundle.getString("dlgCoordZ2"));
    labelEnterZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertexID.add(labelEnterZ);
    labelEnterZ.setBounds(10, 65, 55, 25);

    // enter coord Z field
    fieldEnterZ = new DecimalField();
    fieldEnterZ.setText("0.0");
    fieldEnterZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertexID.add(fieldEnterZ);
    fieldEnterZ.setBounds(70, 65, 50, 25);

    // get vertex ID button
    getVertexIDButton = new JButton();
    getVertexIDButton.setText(bundle.getString("dlgVIGetVID"));
    getVertexIDButton.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertexID.add(getVertexIDButton);
    getVertexIDButton.setBounds(5, 95, 120, 25);
    getVertexIDButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        boolean aux;
        String id = "";
        double x, y, z;
        try {
          x = Double.parseDouble(fieldEnterX.getText());
          y = Double.parseDouble(fieldEnterY.getText());
          z = Double.parseDouble(fieldEnterZ.getText());

          IPoint3d coords = new IPoint3d(x, y, z);

          int f = 0;
          for (int i = 0; i < dataStructure.getVerticesList().size(); i++) {
            if ((dataStructure.getVerticesList().get(i).getCoords()).equals(coords)) {
              if (f == 0) {
                id += dataStructure.getVerticesList().get(i).getId();
                f = 1;
              } else {
                id += ", " + dataStructure.getVerticesList().get(i).getId();
              }
            }
          }
          aux = true;
          if (f == 0) {
            aux = false;
          }
        } catch (NumberFormatException nfe) {
          aux = false;
        } catch (NullPointerException npe) {
          aux = false;
        }

        if (aux) {
          labelID.setText("ID: " + id);
          labelID.repaint();
        } else {
          JOptionPane.showMessageDialog(intFrame, bundle.getString("dlgVIError2"), bundle.getString("dlgVIError"), 2);
          labelID.setText("ID: " + bundle.getString("dlgNull"));
          labelID.repaint();
        }

      }
    });

    // ID label
    labelID = new JLabel();
    labelID.setText("ID : " + bundle.getString("dlgNull"));
    labelID.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertexID.add(labelID);
    labelID.setBounds(15, 125, 100, 25);
    panelVertexCoords.updateUI();

    // close button
    closeButton = new JButton();
    closeButton.setText(bundle.getString("dlgClose"));
    closeButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(closeButton);
    closeButton.setBounds(95, 160, 80, 25);
    closeButton.addActionListener(new ActionListener() {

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

  /** {@inheritDoc} */
  public void actionPerformed(ActionEvent e) {
  }

} // end
