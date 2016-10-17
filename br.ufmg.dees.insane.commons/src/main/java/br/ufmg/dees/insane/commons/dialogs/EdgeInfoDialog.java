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
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdge;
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
 * A dialog to list information about the edges. <br>
 * 
 * @author Vilela, Carlos Henrique Belem
 * @since 07 nov 2008
 */
public class EdgeInfoDialog extends JDialog implements ActionListener {

  private static final long serialVersionUID = 1L;
  // labels
  private JLabel labelEnterID;
  private JLabel labelVStart;
  private JLabel labelVEnd;
  private JLabel labelEnterVStart;
  private JLabel labelEnterVEnd;
  private JLabel labelID;

  // fields
  private DecimalField fieldEnterID;
  private DecimalField fieldEnterVStart;
  private DecimalField fieldEnterVEnd;

  // buttons
  private JButton getVerticesButton;
  private JButton swapVerticesButton;
  private JButton getEdgeIDButton;
  private JButton closeButton;

  // panels
  private JPanel panelVertices;
  private JPanel panelEdgeID;

  private IPoint3d zero = new IPoint3d();
  private Vertex vertex = new Vertex(null, zero);
  private Edge edge = new Edge(vertex, vertex);

  private InternalInterface intFrame;
  private HalfEdgeDataStructure dataStructure;
  private ResourceBundle bundle;

  /**
   * The Constructor method for this class.
   * 
   * @param parent the parent
   * @param modal the modal
   */
  public EdgeInfoDialog(InternalInterface parent, boolean modal) {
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

    Dimension dim = new Dimension(276, 230);
    this.setSize(dim);
    this.setPreferredSize(dim);
    this.setMaximumSize(dim);
    this.setMinimumSize(dim);

    this.setResizable(false);
    this.setTitle(bundle.getString("dlgEITitle"));
    this.setLocationRelativeTo(this.intFrame.getOwner());
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    getContentPane().setLayout(null);

    // initial and final vertices panel
    panelVertices = new JPanel();
    panelVertices.setLayout(null);
    panelVertices.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgEIPanelIFV"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelVertices.setBounds(5, 5, 130, 160);
    getContentPane().add(panelVertices);

    // enter vertex ID label
    labelEnterID = new JLabel();
    labelEnterID.setText("       ID");
    labelEnterID.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertices.add(labelEnterID);
    labelEnterID.setBounds(10, 15, 50, 25);

    // enter vertex ID field
    fieldEnterID = new DecimalField();
    fieldEnterID.setText("0");
    fieldEnterID.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertices.add(fieldEnterID);
    fieldEnterID.setBounds(65, 15, 30, 25);

    // get vertices button
    getVerticesButton = new JButton();
    getVerticesButton.setText(bundle.getString("dlgEIGetV"));
    getVerticesButton.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertices.add(getVerticesButton);
    getVerticesButton.setBounds(5, 45, 120, 25);
    getVerticesButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        edge = null;
        boolean aux = false;
        try {
          int edgeIDNum = (int) (Double.parseDouble(fieldEnterID.getText()));
          String edgeID = (String) (edgeIDNum + "");

          for (int i = 0; i < dataStructure.getEdgesList().size(); i++) {
            if ((dataStructure.getEdgesList().get(i).getId().trim()).equals(edgeID.trim())) {
              edge = dataStructure.getEdgesList().get(i);
              labelVStart.setText(bundle.getString("dlgEIIniV") + edge.getVStart().getId());
              labelVEnd.setText(bundle.getString("dlgEIFinV") + edge.getVEnd().getId());
              labelVStart.repaint();
              labelVEnd.repaint();
              aux = true;
            }
          }
        } catch (NumberFormatException nfe) {
          aux = false;
        } catch (NullPointerException npe) {
          aux = false;
        }

        if (!aux) {
          labelVStart.setText(bundle.getString("dlgEIIniV") + bundle.getString("dlgNull"));
          labelVEnd.setText(bundle.getString("dlgEIFinV") + bundle.getString("dlgNull"));
          labelVStart.repaint();
          labelVEnd.repaint();
          JOptionPane.showMessageDialog(intFrame, bundle.getString("dlgEIError1"), bundle.getString("dlgEIError"), 2);
        }
      }
    });

    // vertex start label
    labelVStart = new JLabel();
    labelVStart.setText(bundle.getString("dlgEIIniV") + bundle.getString("dlgNull"));
    labelVStart.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertices.add(labelVStart);
    labelVStart.setBounds(10, 75, 125, 25);
    panelVertices.updateUI();

    // vertex end label
    labelVEnd = new JLabel();
    labelVEnd.setText(bundle.getString("dlgEIFinV") + bundle.getString("dlgNull"));
    labelVEnd.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertices.add(labelVEnd);
    labelVEnd.setBounds(10, 100, 125, 25);
    panelVertices.updateUI();

    // swap vertices button
    swapVerticesButton = new JButton();
    swapVerticesButton.setText(bundle.getString("dlgEISwap"));
    swapVerticesButton.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertices.add(swapVerticesButton);
    swapVerticesButton.setBounds(5, 130, 120, 25);
    swapVerticesButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        edge = null;
        int edgeIDNum = (int) (Double.parseDouble(fieldEnterID.getText()));
        String edgeID = (String) (edgeIDNum + "");

        for (int i = 0; i < dataStructure.getEdgesList().size(); i++) {
          if ((dataStructure.getEdgesList().get(i).getId().trim()).equals(edgeID.trim())) {
            edge = dataStructure.getEdgesList().get(i);
            Vertex auxVS = edge.getVEnd();
            Vertex auxVE = edge.getVStart();
            HalfEdge auxHeR = edge.getLeftHalfEdge();
            HalfEdge auxHeL = edge.getRightHalfEdge();
            dataStructure.getEdgesList().get(i).setVEnd(auxVE);
            dataStructure.getEdgesList().get(i).setVStart(auxVS);
            dataStructure.getEdgesList().get(i).setLeftHalfEdge(auxHeL);
            dataStructure.getEdgesList().get(i).setLeftHalfEdge(auxHeR);
          }
        }

        if (edge == null) {
          labelVStart.setText(bundle.getString("dlgEIIniV") + bundle.getString("dlgNull"));
          labelVEnd.setText(bundle.getString("dlgEIFinV") + bundle.getString("dlgNull"));
          labelVStart.repaint();
          labelVEnd.repaint();
        } else {
          labelVStart.setText(bundle.getString("dlgEIIniV") + edge.getVStart().getId());
          labelVEnd.setText(bundle.getString("dlgEIFinV") + edge.getVEnd().getId());
          labelVStart.repaint();
          labelVEnd.repaint();
        }
      }
    });

    // edge ID panel
    panelEdgeID = new JPanel();
    panelEdgeID.setLayout(null);
    panelEdgeID.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgEdgeID"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelEdgeID.setBounds(140, 5, 130, 160);
    getContentPane().add(panelEdgeID);

    // enter vertex start ID label
    labelEnterVStart = new JLabel();
    labelEnterVStart.setText(bundle.getString("dlgEIFirstVID"));
    labelEnterVStart.setFont(new Font("Arial", Font.PLAIN, 11));
    panelEdgeID.add(labelEnterVStart);
    labelEnterVStart.setBounds(10, 15, 80, 25);

    // enter vertex start ID field
    fieldEnterVStart = new DecimalField();
    fieldEnterVStart.setText("0");
    fieldEnterVStart.setFont(new Font("Arial", Font.PLAIN, 11));
    panelEdgeID.add(fieldEnterVStart);
    fieldEnterVStart.setBounds(90, 15, 30, 25);

    // enter vertex final ID label
    labelEnterVEnd = new JLabel();
    labelEnterVEnd.setText(bundle.getString("dlgEISecVID"));
    labelEnterVEnd.setFont(new Font("Arial", Font.PLAIN, 11));
    panelEdgeID.add(labelEnterVEnd);
    labelEnterVEnd.setBounds(10, 40, 80, 25);

    // enter vertex final ID field
    fieldEnterVEnd = new DecimalField();
    fieldEnterVEnd.setText("0");
    fieldEnterVEnd.setFont(new Font("Arial", Font.PLAIN, 11));
    panelEdgeID.add(fieldEnterVEnd);
    fieldEnterVEnd.setBounds(90, 40, 30, 25);

    // get edge ID button
    getEdgeIDButton = new JButton();
    getEdgeIDButton.setText(bundle.getString("dlgEIGetEID"));
    getEdgeIDButton.setFont(new Font("Arial", Font.PLAIN, 11));
    panelEdgeID.add(getEdgeIDButton);
    getEdgeIDButton.setBounds(5, 70, 120, 25);
    getEdgeIDButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        edge = null;
        boolean aux = false;
        String id = "";
        try {
          String vStartID = fieldEnterVStart.getText().trim();
          String vEndID = fieldEnterVEnd.getText().trim();

          int f = 0;
          for (int i = 0; i < dataStructure.getEdgesList().size(); i++) {
            if (((dataStructure.getEdgesList().get(i).getVStart().getId().trim()).equals(vStartID.trim())
                & (dataStructure.getEdgesList().get(i).getVEnd().getId().trim()).equals(vEndID.trim()))
                | ((dataStructure.getEdgesList().get(i).getVEnd().getId().trim()).equals(vStartID.trim())
                    & (dataStructure.getEdgesList().get(i).getVStart().getId().trim()).equals(vEndID.trim()))) {
              if (f == 0) {
                id += dataStructure.getEdgesList().get(i).getId();
                f = 1;
                aux = true;
              } else {
                id += ", " + dataStructure.getEdgesList().get(i).getId();
              }
            }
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
          JOptionPane.showMessageDialog(intFrame, bundle.getString("dlgEIError1"), bundle.getString("dlgEIError"), 2);
          labelID.setText("ID: " + bundle.getString("dlgNull"));
          labelID.repaint();
        }

      }
    });

    // ID label
    labelID = new JLabel();
    labelID.setText("ID: " + bundle.getString("dlgNull"));
    labelID.setFont(new Font("Arial", Font.PLAIN, 11));
    panelEdgeID.add(labelID);
    labelID.setBounds(15, 117, 100, 25);
    panelVertices.updateUI();

    // close button
    closeButton = new JButton();
    closeButton.setText(bundle.getString("dlgClose"));
    closeButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(closeButton);
    closeButton.setBounds(95, 170, 80, 25);
    closeButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        close();
      }
    });

    // panel.updateUI();

  } // end of initComponents

  /**
   * The method disposes this dialog.
   */
  private void close() {
    this.dispose();
  }

  /** {@inheritDoc} */
  public void actionPerformed(ActionEvent e) {
    // TODO Auto-generated method stub

  }

} // end
