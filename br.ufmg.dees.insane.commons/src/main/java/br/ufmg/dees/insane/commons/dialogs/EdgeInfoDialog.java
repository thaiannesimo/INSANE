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
  private JLabel labelEnterId;
  private JLabel labelVStart;
  private JLabel labelVEnd;
  private JLabel labelEnterVStart;
  private JLabel labelEnterVEnd;
  private JLabel labelId;

  // fields
  private DecimalField fieldEnterId;
  private DecimalField fieldEnterVStart;
  private DecimalField fieldEnterVEnd;

  // buttons
  private JButton getVerticesButton;
  private JButton swapVerticesButton;
  private JButton getEdgeIdButton;
  private JButton closeButton;

  // panels
  private JPanel panelVertices;
  private JPanel panelEdgeId;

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
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.DrawingAreaJogl",
        intFrame.getOwner().getLocale());
    initComponents();
  }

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

    // enter vertex Id label
    labelEnterId = new JLabel();
    labelEnterId.setText("       Id");
    labelEnterId.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertices.add(labelEnterId);
    labelEnterId.setBounds(10, 15, 50, 25);

    // enter vertex Id field
    fieldEnterId = new DecimalField();
    fieldEnterId.setText("0");
    fieldEnterId.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertices.add(fieldEnterId);
    fieldEnterId.setBounds(65, 15, 30, 25);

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
          int edgeIdNum = (int) (Double.parseDouble(fieldEnterId.getText()));
          String edgeId = (String) (edgeIdNum + "");

          for (int i = 0; i < dataStructure.getEdgesList().size(); i++) {
            if ((dataStructure.getEdgesList().get(i).getId().trim()).equals(edgeId.trim())) {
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
        int edgeIdNum = (int) (Double.parseDouble(fieldEnterId.getText()));
        String edgeId = (String) (edgeIdNum + "");

        for (int i = 0; i < dataStructure.getEdgesList().size(); i++) {
          if ((dataStructure.getEdgesList().get(i).getId().trim()).equals(edgeId.trim())) {
            edge = dataStructure.getEdgesList().get(i);
            Vertex auxVs = edge.getVEnd();
            Vertex auxVe = edge.getVStart();
            HalfEdge auxHeR = edge.getLeftHalfEdge();
            HalfEdge auxHeL = edge.getRightHalfEdge();
            dataStructure.getEdgesList().get(i).setVEnd(auxVe);
            dataStructure.getEdgesList().get(i).setVStart(auxVs);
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

    // edge Id panel
    panelEdgeId = new JPanel();
    panelEdgeId.setLayout(null);
    panelEdgeId.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgEdgeId"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelEdgeId.setBounds(140, 5, 130, 160);
    getContentPane().add(panelEdgeId);

    // enter vertex start Id label
    labelEnterVStart = new JLabel();
    labelEnterVStart.setText(bundle.getString("dlgEIFirstVId"));
    labelEnterVStart.setFont(new Font("Arial", Font.PLAIN, 11));
    panelEdgeId.add(labelEnterVStart);
    labelEnterVStart.setBounds(10, 15, 80, 25);

    // enter vertex start Id field
    fieldEnterVStart = new DecimalField();
    fieldEnterVStart.setText("0");
    fieldEnterVStart.setFont(new Font("Arial", Font.PLAIN, 11));
    panelEdgeId.add(fieldEnterVStart);
    fieldEnterVStart.setBounds(90, 15, 30, 25);

    // enter vertex final Id label
    labelEnterVEnd = new JLabel();
    labelEnterVEnd.setText(bundle.getString("dlgEISecVId"));
    labelEnterVEnd.setFont(new Font("Arial", Font.PLAIN, 11));
    panelEdgeId.add(labelEnterVEnd);
    labelEnterVEnd.setBounds(10, 40, 80, 25);

    // enter vertex final Id field
    fieldEnterVEnd = new DecimalField();
    fieldEnterVEnd.setText("0");
    fieldEnterVEnd.setFont(new Font("Arial", Font.PLAIN, 11));
    panelEdgeId.add(fieldEnterVEnd);
    fieldEnterVEnd.setBounds(90, 40, 30, 25);

    // get edge Id button
    getEdgeIdButton = new JButton();
    getEdgeIdButton.setText(bundle.getString("dlgEIGetEId"));
    getEdgeIdButton.setFont(new Font("Arial", Font.PLAIN, 11));
    panelEdgeId.add(getEdgeIdButton);
    getEdgeIdButton.setBounds(5, 70, 120, 25);
    getEdgeIdButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        edge = null;
        boolean aux = false;
        String id = "";
        try {
          String vStartId = fieldEnterVStart.getText().trim();
          String vEndId = fieldEnterVEnd.getText().trim();

          int f = 0;
          for (int i = 0; i < dataStructure.getEdgesList().size(); i++) {
            if (((dataStructure.getEdgesList().get(i).getVStart().getId().trim()).equals(vStartId.trim())
                & (dataStructure.getEdgesList().get(i).getVEnd().getId().trim()).equals(vEndId.trim()))
                | ((dataStructure.getEdgesList().get(i).getVEnd().getId().trim()).equals(vStartId.trim())
                    & (dataStructure.getEdgesList().get(i).getVStart().getId().trim()).equals(vEndId.trim()))) {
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
          labelId.setText("Id: " + id);
          labelId.repaint();
        } else {
          JOptionPane.showMessageDialog(intFrame, bundle.getString("dlgEIError1"), bundle.getString("dlgEIError"), 2);
          labelId.setText("Id: " + bundle.getString("dlgNull"));
          labelId.repaint();
        }

      }
    });

    // Id label
    labelId = new JLabel();
    labelId.setText("Id: " + bundle.getString("dlgNull"));
    labelId.setFont(new Font("Arial", Font.PLAIN, 11));
    panelEdgeId.add(labelId);
    labelId.setBounds(15, 117, 100, 25);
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

  }

  /**
   * The method disposes this dialog.
   */
  private void close() {
    this.dispose();
  }

  @Override
  public void actionPerformed(ActionEvent e) {
    // TODO Auto-generated method stub
  }

}