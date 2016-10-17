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

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

/**
 * A dialog to list the number of vertices, edges and faces in the planar
 * subdivision. <br>
 * 
 * @author Vilela, Carlos Henrique Belem
 * @since 05 nov 2008
 */
public class ObjectsInfoDialog extends JDialog implements ActionListener {

  private static final long serialVersionUID = 1L;
  // labels
  private JLabel labelVertices;
  private JLabel labelEdges;
  private JLabel labelFaces;

  // buttons
  private JButton vertexInfoButton;
  private JButton edgeInfoButton;
  private JButton faceInfoButton;
  private JButton refreshButton;
  private JButton renumberObjectsButton;
  private JButton closeButton;

  // panel
  private JPanel panel;

  private InternalInterface intFrame;
  private HalfEdgeDataStructure dataStructure;
  private ResourceBundle bundle;

  /**
   * The Constructor method for this class.
   * 
   * @param parent the parent
   * @param modal the modal
   * @param hasFaces a boolean indicating whether the model has faces or not
   */
  public ObjectsInfoDialog(InternalInterface parent, boolean modal, boolean hasFaces) {
    super(parent.getOwner(), modal);
    this.intFrame = parent;
    this.dataStructure = ((Controller) ((IView) parent.getView()).getController()).getModel();
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.DrawingAreaJOGL",
        intFrame.getOwner().getLocale());
    if (hasFaces) {
      initComponents1();
    } else {
      initComponents2();
    }
  }

  // ****************************************************************************

  /**
   * Initializes the components of the dialog if the model has faces.
   * 
   */
  public void initComponents1() {
    Image ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);

    Dimension dim = new Dimension(300, 165);
    this.setSize(dim);
    this.setPreferredSize(dim);
    this.setMaximumSize(dim);
    this.setMinimumSize(dim);

    this.setResizable(false);
    this.setTitle(bundle.getString("dlgOITitle"));
    this.setLocationRelativeTo(this.intFrame.getOwner());
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    getContentPane().setLayout(null);

    // panel
    panel = new JPanel();
    panel.setLayout(null);
    panel.setBorder(BorderFactory.createTitledBorder(null, "", TitledBorder.DEFAULT_JUSTIFICATION,
        TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panel.setBounds(5, 5, 282, 130);
    getContentPane().add(panel);

    // number of vertices label
    labelVertices = new JLabel();
    labelVertices.setText(bundle.getString("dlgOINumberV") + dataStructure.getVerticesList().size());
    labelVertices.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(labelVertices);
    labelVertices.setBounds(10, 5, 170, 25);

    // number of edges label
    labelEdges = new JLabel();
    labelEdges.setText(bundle.getString("dlgOINumberE") + dataStructure.getEdgesList().size());
    labelEdges.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(labelEdges);
    labelEdges.setBounds(10, 35, 170, 25);

    // number of faces label
    labelFaces = new JLabel();
    labelFaces.setText(bundle.getString("dlgOINumberF") + dataStructure.getFacesList().size());
    labelFaces.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(labelFaces);
    labelFaces.setBounds(10, 65, 170, 25);

    // vertex info button
    vertexInfoButton = new JButton();
    vertexInfoButton.setText(bundle.getString("dlgVITitle"));
    vertexInfoButton.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(vertexInfoButton);
    vertexInfoButton.setBounds(170, 5, 100, 25);
    vertexInfoButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        VertexInfoDialog dlg = new VertexInfoDialog(intFrame, false);
        dlg.setVisible(true);
      }
    });

    // edge info button
    edgeInfoButton = new JButton();
    edgeInfoButton.setText(bundle.getString("dlgEITitle"));
    edgeInfoButton.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(edgeInfoButton);
    edgeInfoButton.setBounds(170, 35, 100, 25);
    edgeInfoButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        EdgeInfoDialog dlg = new EdgeInfoDialog(intFrame, false);
        dlg.setVisible(true);
      }
    });

    // face info button
    faceInfoButton = new JButton();
    faceInfoButton.setText(bundle.getString("dlgFITitle"));
    faceInfoButton.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(faceInfoButton);
    faceInfoButton.setBounds(170, 65, 100, 25);
    faceInfoButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        FaceInfoDialog dlg = new FaceInfoDialog(intFrame, false);
        dlg.setVisible(true);
      }
    });

    // refresh button
    refreshButton = new JButton();
    refreshButton.setIcon(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SpinIcon.gif")));
    refreshButton.setToolTipText(bundle.getString("dlgOIRefreshPanel"));
    refreshButton.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(refreshButton);
    refreshButton.setBounds(10, 100, 25, 25);
    refreshButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        labelVertices.setText(bundle.getString("dlgOINumberV") + dataStructure.getVerticesList().size());
        labelVertices.repaint();
        labelEdges.setText(bundle.getString("dlgOINumberE") + dataStructure.getEdgesList().size());
        labelEdges.repaint();
        labelFaces.setText(bundle.getString("dlgOINumberF") + dataStructure.getFacesList().size());
        labelFaces.repaint();
      }
    });

    // close button
    closeButton = new JButton();
    closeButton.setText(bundle.getString("dlgClose"));
    closeButton.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(closeButton);
    closeButton.setBounds(87, 100, 80, 25);
    closeButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        close();
      }
    });

    // renumber objects button
    renumberObjectsButton = new JButton();
    renumberObjectsButton
        .setIcon(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Redraw16.gif")));
    renumberObjectsButton.setToolTipText(bundle.getString("dlgOIRenumber"));
    renumberObjectsButton.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(renumberObjectsButton);
    renumberObjectsButton.setBounds(215, 100, 25, 25);
    renumberObjectsButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {

        for (int i = 0; i < dataStructure.getVerticesList().size(); i++) {
          dataStructure.getVerticesList().get(i).setId((i + 1) + "");
        }
        for (int i = 0; i < dataStructure.getEdgesList().size(); i++) {
          dataStructure.getEdgesList().get(i).setId((i + 1) + "");
        }
        for (int i = 0; i < dataStructure.getFacesList().size(); i++) {
          dataStructure.getFacesList().get(i).setIndex((i + 1) + "");
        }
      }
    });
  } // end of initComponents1

  /**
   * Initializes the components of the dialog if the model has not faces.
   * 
   */
  public void initComponents2() {
    Image ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);

    Dimension dim = new Dimension(312, 140);
    this.setSize(dim);
    this.setPreferredSize(dim);
    this.setMaximumSize(dim);
    this.setMinimumSize(dim);

    this.setResizable(false);
    this.setTitle(bundle.getString("dlgOITitle"));
    this.setLocationRelativeTo(this.intFrame.getOwner());
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    getContentPane().setLayout(null);

    // panel
    panel = new JPanel();
    panel.setLayout(null);
    panel.setBorder(BorderFactory.createTitledBorder(null, "", TitledBorder.DEFAULT_JUSTIFICATION,
        TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panel.setBounds(5, 5, 300, 100);
    getContentPane().add(panel);

    // number of vertices label
    labelVertices = new JLabel();
    labelVertices.setText(bundle.getString("dlgOINumberV") + dataStructure.getVerticesList().size());
    labelVertices.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(labelVertices);
    labelVertices.setBounds(10, 5, 165, 25);

    // number of edges label
    labelEdges = new JLabel();
    labelEdges.setText(bundle.getString("dlgOINumberE") + dataStructure.getEdgesList().size());
    labelEdges.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(labelEdges);
    labelEdges.setBounds(10, 35, 165, 25);

    // vertex info button
    vertexInfoButton = new JButton();
    vertexInfoButton.setText(bundle.getString("dlgVITitle"));
    vertexInfoButton.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(vertexInfoButton);
    vertexInfoButton.setBounds(180, 5, 110, 25);
    vertexInfoButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        VertexInfoDialog dlg = new VertexInfoDialog(intFrame, false);
        dlg.setVisible(true);
      }
    });

    // edge info button
    edgeInfoButton = new JButton();
    edgeInfoButton.setText(bundle.getString("dlgEITitle"));
    edgeInfoButton.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(edgeInfoButton);
    edgeInfoButton.setBounds(180, 35, 110, 25);
    edgeInfoButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        EdgeInfoDialog dlg = new EdgeInfoDialog(intFrame, false);
        dlg.setVisible(true);
      }
    });

    // refresh button
    refreshButton = new JButton();
    refreshButton.setIcon(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SpinIcon.gif")));
    refreshButton.setToolTipText(bundle.getString("dlgOIRefreshPanel"));
    refreshButton.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(refreshButton);
    refreshButton.setBounds(40, 70, 25, 25);
    refreshButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        labelVertices.setText(bundle.getString("dlgOINumberV") + dataStructure.getVerticesList().size());
        labelVertices.repaint();
        labelEdges.setText(bundle.getString("dlgOINumberE") + dataStructure.getEdgesList().size());
        labelEdges.repaint();
        labelFaces.setText(bundle.getString("dlgOINumberF") + dataStructure.getFacesList().size());
        labelFaces.repaint();
      }
    });

    // close button
    closeButton = new JButton();
    closeButton.setText(bundle.getString("dlgClose"));
    closeButton.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(closeButton);
    closeButton.setBounds(107, 70, 80, 25);
    closeButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        close();
      }
    });

    // renumber objects button
    renumberObjectsButton = new JButton();
    renumberObjectsButton
        .setIcon(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Redraw16.gif")));
    renumberObjectsButton.setToolTipText(bundle.getString("dlgOIRenumber"));
    renumberObjectsButton.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(renumberObjectsButton);
    renumberObjectsButton.setBounds(235, 70, 25, 25);
    renumberObjectsButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {

        for (int i = 0; i < dataStructure.getVerticesList().size(); i++) {
          dataStructure.getVerticesList().get(i).setId((i + 1) + "");
        }
        for (int i = 0; i < dataStructure.getEdgesList().size(); i++) {
          dataStructure.getEdgesList().get(i).setId((i + 1) + "");
        }
        for (int i = 0; i < dataStructure.getFacesList().size(); i++) {
          dataStructure.getFacesList().get(i).setIndex((i + 1) + "");
        }
      }
    });
  } // end of initComponents2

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
