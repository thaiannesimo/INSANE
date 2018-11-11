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
import br.ufmg.dees.insane.commons.view.jogl.DrawingArea;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructFace;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructVertex;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.RemoveEdge;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.Insets;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Locale;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

/**
 * A dialog to break edges at a specific distance.
 * 
 * @author Vilela, Carlos Henrique Belem
 * @since 24 abr 2009
 */
public class BreakEdgeRelativeDialog extends JDialog implements ActionListener {

  private static final long serialVersionUID = 1L;

  // fields
  private JTextField fieldLenght;
  private JTextField fieldStart;
  private JTextField fieldEnd;
  private JTextField fieldDistance;

  // labels
  private JLabel labelLenght;
  private JLabel labelStart;
  private JLabel labelEnd;
  private JLabel labelReference;
  private JLabel labelDistance;

  // buttons
  private JButton buttonOk;
  private JButton buttonCancel;

  // radio buttons
  private JRadioButton radioStart;
  private JRadioButton radioEnd;

  // check box
  private JCheckBox checkHalf;

  // panels
  private JPanel panelInfo;
  private JPanel panelFeatures;

  private InternalInterface intFrame;
  private Controller controller;
  private DrawingArea da;
  private ResourceBundle bundle;
  private HalfEdgeDataStructure dataStructure;

  private Edge edge;
  private Vertex vS;
  private Vertex vE;

  private double distX;
  private double distY;
  private double distZ;
  private double lenght;

  /**
   * The Constructor method for this class.
   * 
   * @param parent the parent
   * @param modal the modal
   */
  public BreakEdgeRelativeDialog(InternalInterface parent, boolean modal) {
    super(parent.getOwner(), modal);
    this.intFrame = parent;
    this.controller = (Controller) ((IView) parent.getView()).getController();
    this.da = (DrawingArea) ((IView) parent.getView()).getDrawingArea();
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.DrawingAreaJogl",
        intFrame.getOwner().getLocale());
    this.dataStructure = controller.getModel();
    this.edge = controller.getSelectedEdgesList().get(0);
    this.vS = edge.getVStart();
    this.vE = edge.getVEnd();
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

    Dimension dim = new Dimension(242, 255);
    this.setSize(dim);
    this.setPreferredSize(dim);
    this.setMaximumSize(dim);
    this.setMinimumSize(dim);

    this.setResizable(false);
    this.setTitle(bundle.getString("dlgBERTitle"));
    this.setLocationRelativeTo(this.intFrame.getOwner());
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    getContentPane().setLayout(null);

    distX = Math.abs((vS.getCoords().getX() - vE.getCoords().getX()));
    distY = Math.abs((vS.getCoords().getY() - vE.getCoords().getY()));
    distZ = Math.abs((vS.getCoords().getZ() - vE.getCoords().getZ()));
    lenght = Math.abs(Math.sqrt((distX * distX) + (distY * distY) + (distZ * distZ)));

    // panel information
    panelInfo = new JPanel();
    panelInfo.setLayout(null);
    panelInfo.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgBERPanelInfo"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelInfo.setBounds(5, 5, 228, 105);
    getContentPane().add(panelInfo);

    // label lenght
    labelLenght = new JLabel();
    labelLenght.setText(bundle.getString("dlgBERLenght"));
    labelLenght.setFont(new Font("Arial", Font.PLAIN, 11));
    panelInfo.add(labelLenght);
    labelLenght.setBounds(10, 15, 70, 25);

    // field lenght
    fieldLenght = new JTextField();
    NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.UK);
    numberFormat.setMinimumFractionDigits(4);
    numberFormat.setMaximumFractionDigits(4);
    fieldLenght.setText(numberFormat.format(lenght) + "");
    fieldLenght.setFont(new Font("Arial", Font.PLAIN, 11));
    panelInfo.add(fieldLenght);
    fieldLenght.setBounds(75, 15, 145, 20);
    fieldLenght.setEditable(false);

    // label start
    labelStart = new JLabel();
    labelStart.setText(bundle.getString("dlgStart"));
    labelStart.setFont(new Font("Arial", Font.PLAIN, 11));
    panelInfo.add(labelStart);
    labelStart.setBounds(10, 45, 70, 25);

    // field start
    fieldStart = new JTextField();
    numberFormat.setMaximumFractionDigits(2);
    fieldStart.setText("v1 ( " + numberFormat.format(vS.getCoords().getX()) + " , "
        + numberFormat.format(vS.getCoords().getY()) + " , " + numberFormat.format(vS.getCoords().getZ()) + " )");
    fieldStart.setFont(new Font("Arial", Font.PLAIN, 11));
    panelInfo.add(fieldStart);
    fieldStart.setBounds(75, 45, 145, 20);
    fieldStart.setEditable(false);

    // label end
    labelEnd = new JLabel();
    labelEnd.setText(bundle.getString("dlgEnd"));
    labelEnd.setFont(new Font("Arial", Font.PLAIN, 11));
    panelInfo.add(labelEnd);
    labelEnd.setBounds(10, 75, 70, 25);

    // field end
    fieldEnd = new JTextField();
    numberFormat.setMaximumFractionDigits(2);
    fieldEnd.setText("v2 ( " + numberFormat.format(vE.getCoords().getX()) + " , "
        + numberFormat.format(vE.getCoords().getY()) + " , " + numberFormat.format(vE.getCoords().getZ()) + " )");
    fieldEnd.setFont(new Font("Arial", Font.PLAIN, 11));
    panelInfo.add(fieldEnd);
    fieldEnd.setBounds(75, 75, 145, 20);
    fieldEnd.setEditable(false);

    // panel features
    panelFeatures = new JPanel();
    panelFeatures.setLayout(null);
    panelFeatures.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgBERPanelFeat"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelFeatures.setBounds(5, 110, 228, 80);
    getContentPane().add(panelFeatures);

    // label reference
    labelReference = new JLabel();
    labelReference.setText(bundle.getString("dlgBERRefV"));
    labelReference.setFont(new Font("Arial", Font.PLAIN, 11));
    panelFeatures.add(labelReference);
    labelReference.setBounds(10, 15, 120, 25);

    // radio button start vertex
    radioStart = new JRadioButton();
    radioStart.setText(bundle.getString("dlgBERStart"));
    radioStart.setFont(new Font("Arial", Font.PLAIN, 11));
    radioStart.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    radioStart.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (radioStart.isSelected()) {
          radioEnd.setSelected(false);
        } else if (!radioEnd.isSelected()) {
          radioStart.setSelected(true);
        }
      }
    });
    radioStart.setMargin(new Insets(0, 0, 0, 0));
    panelFeatures.add(radioStart);
    radioStart.setBounds(115, 15, 50, 25);
    radioStart.setSelected(true);

    // radio button end vertex
    radioEnd = new JRadioButton();
    radioEnd.setText(bundle.getString("dlgBEREnd"));
    radioEnd.setFont(new Font("Arial", Font.PLAIN, 11));
    radioEnd.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    radioEnd.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (radioEnd.isSelected()) {
          radioStart.setSelected(false);
        } else if (!radioStart.isSelected()) {
          radioEnd.setSelected(true);
        }
      }
    });
    radioEnd.setMargin(new Insets(0, 0, 0, 0));
    panelFeatures.add(radioEnd);
    radioEnd.setBounds(170, 15, 45, 25);

    // label distance
    labelDistance = new JLabel();
    labelDistance.setText(bundle.getString("dlgBERDist"));
    labelDistance.setFont(new Font("Arial", Font.PLAIN, 11));
    panelFeatures.add(labelDistance);
    labelDistance.setBounds(10, 45, 55, 25);

    // field distance
    fieldDistance = new JTextField();
    fieldDistance.setText("1.0");
    fieldDistance.setFont(new Font("Arial", Font.PLAIN, 11));
    panelFeatures.add(fieldDistance);
    fieldDistance.setBounds(70, 45, 65, 20);

    // check button half
    checkHalf = new JCheckBox();
    checkHalf.setText(bundle.getString("dlgBERHalf"));
    checkHalf.setFont(new Font("Arial", Font.PLAIN, 11));
    panelFeatures.add(checkHalf);
    checkHalf.setBounds(145, 45, 70, 25);
    checkHalf.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (checkHalf.isSelected()) {
          NumberFormat format = NumberFormat.getNumberInstance(Locale.UK);
          format.setMaximumFractionDigits(5);
          format.setMinimumFractionDigits(5);
          fieldDistance.setText(format.format(lenght / 2) + "");
          fieldDistance.setEditable(false);
          radioStart.setEnabled(false);
          radioEnd.setEnabled(false);
        } else {
          fieldDistance.setText("1.0");
          fieldDistance.setEditable(true);
          radioStart.setEnabled(true);
          radioEnd.setEnabled(true);
        }
      }
    });

    // ok button
    buttonOk = new JButton();
    buttonOk.setText("OK");
    buttonOk.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(buttonOk);
    buttonOk.setBounds(25, 195, 80, 25);
    buttonOk.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        boolean aux = false;
        double d = 0;
        try {
          // the distance informed by the user
          d = Double.parseDouble(fieldDistance.getText());
          aux = true;
        } catch (NumberFormatException nfe) {
          aux = false;
          d = 0;
        }

        if (aux & (d <= lenght) & (d > 0)) {
          if (d != lenght) {
            // the deltas to add to the coordinates
            double deltaX = d * (distX / lenght);
            double deltaY = d * (distY / lenght);
            double deltaZ = d * (distZ / lenght);

            // creating the new point
            double x = 0;
            double y = 0;
            double z = 0;

            if (radioStart.isSelected()) {
              if (vS.getCoords().getX() > vE.getCoords().getX()) {
                x = vS.getCoords().getX() - deltaX;
              } else {
                x = vS.getCoords().getX() + deltaX;
              }
              if (vS.getCoords().getY() > vE.getCoords().getY()) {
                y = vS.getCoords().getY() - deltaY;
              } else {
                y = vS.getCoords().getY() + deltaY;
              }
              if (vS.getCoords().getZ() > vE.getCoords().getZ()) {
                z = vS.getCoords().getZ() - deltaZ;
              } else {
                z = vS.getCoords().getZ() + deltaZ;
              }
            }

            if (radioEnd.isSelected()) {
              if (vE.getCoords().getX() > vS.getCoords().getX()) {
                x = vE.getCoords().getX() - deltaX;
              } else {
                x = vE.getCoords().getX() + deltaX;
              }
              if (vE.getCoords().getY() > vS.getCoords().getY()) {
                y = vE.getCoords().getY() - deltaY;
              } else {
                y = vE.getCoords().getY() + deltaY;
              }
              if (vE.getCoords().getZ() > vS.getCoords().getZ()) {
                z = vE.getCoords().getZ() - deltaZ;
              } else {
                z = vE.getCoords().getZ() + deltaZ;
              }
            }

            IPoint3d p = new IPoint3d(x, y, z);
            ConstructVertex opMv = new ConstructVertex(dataStructure);
            opMv.addVertex(p);
            Vertex v = dataStructure.getVerticesList().getLast();

            // removing the original edge
            final ArrayList<Face> facesList = dataStructure.getFacesWithTheEdge(edge);
            RemoveEdge opKe = new RemoveEdge(dataStructure);
            opKe.removeEdge(edge.getId());

            // making the two new edges
            ConstructEdge opMe = new ConstructEdge(dataStructure);
            opMe.addEdge(vS, v);
            Edge e1 = dataStructure.getEdgesList().getLast();
            opMe.addEdge(v, vE);
            Edge e2 = dataStructure.getEdgesList().getLast();

            // recreating the faces that use the broken edge (if they exist)
            for (int j = 0; j < facesList.size(); j++) {

              // getting the original edges, without the divided edge
              ArrayList<Edge> eList = new ArrayList<Edge>();
              final String id = facesList.get(j).getId();
              for (int k = 0; k < facesList.get(j).getLoopList().size(); k++) {
                for (int l = 0; l < facesList.get(j).getLoopList().get(k).getHalfEdgeList().size(); l++) {
                  Edge edgeOld = facesList.get(j).getLoopList().get(k).getHalfEdgeList().get(l).getEdge();
                  double edgeOldId = Double.parseDouble(edgeOld.getId().trim());
                  double edgeId = Double.parseDouble(edge.getId().trim());
                  if (edgeOldId != edgeId) {
                    eList.add(edgeOld);
                  }
                }
              }

              // adding the new edges
              eList.add(e1);
              eList.add(e2);

              // recreating the old face
              LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
              heList = dataStructure.getHalfEdgesToFace(eList);
              ConstructFace opMf = new ConstructFace(dataStructure);
              opMf.addFace(heList);
              dataStructure.getFacesList().getLast().setIndex(id);

            } // end of "for j"

            da.recompose();
            da.display();
            controller.deSelectAll();
            close();
          }
        } else {
          JOptionPane.showMessageDialog(intFrame, bundle.getString("cmdBERError1"), bundle.getString("cmdBERError"), 2);
        }
      }
    });

    // cancel button
    buttonCancel = new JButton();
    buttonCancel.setText(bundle.getString("dlgClose"));
    buttonCancel.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(buttonCancel);
    buttonCancel.setBounds(130, 195, 80, 25);
    buttonCancel.addActionListener(new ActionListener() {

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