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
import br.ufmg.dees.insane.commons.view.jogl.ViewState;
import br.ufmg.dees.insane.commons.visualizable.EdgeVisualizable;
import br.ufmg.dees.insane.commons.visualizable.FaceVisualizable;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Loop;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.ui.rich.crosssection.InternalInterfaceCrossSection;
import br.ufmg.dees.insane.ui.rich.crosssection.InternalInterfaceDiscreteCrossSection;
import br.ufmg.dees.insane.ui.rich.crosssection.controller.CrossSectionController;
import br.ufmg.dees.insane.ui.rich.crosssection.controller.DiscreteCrossSectionController;
import br.ufmg.dees.insane.ui.rich.crosssection.model.CrossSectionGeometricModel;
import br.ufmg.dees.insane.ui.rich.crosssection.model.DiscreteCrossSectionModel;
import br.ufmg.dees.insane.ui.rich.crosssection.view.DiscretizationVisualizable;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.TextField;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.geom.GeneralPath;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

/**
 * This is the dialog box for the DiscretizeCrossSectionCommand.
 * 
 * @author Débora Cordeiro
 * @since 2008
 */
public class DiscretizeCrossSectionDialog extends JDialog {

  // Variables declaration
  private static final long serialVersionUID = 1L;
  private ResourceBundle bundle;

  // fields
  private TextField fieldForX;
  private TextField fieldForY;
  private TextField fieldForZ;
  // labels
  private JLabel labelX;
  private JLabel labelY;
  private JLabel labelZ;
  // buttons
  private JButton okButton;
  private JButton cancelButton;

  private JPanel panel;
  private InternalInterfaceCrossSection intFrame;
  private ViewState state;

  /**
   * The Constructor method for this class.
   * 
   * @param parent the parent
   * @param modal the modal
   */
  public DiscretizeCrossSectionDialog(InternalInterfaceCrossSection parent, boolean modal) {
    super(parent.getOwner(), modal);
    this.intFrame = parent;
    this.state = (ViewState) ((IView) intFrame.getView()).getViewState();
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
    this.setSize(new Dimension(250, 190));
    this.setPreferredSize(new Dimension(250, 190));
    this.setMaximumSize(new Dimension(250, 190));
    this.setMinimumSize(new Dimension(250, 190));

    this.setResizable(false);
    this.setTitle(bundle.getString("dlgDCSTitle"));
    this.setLocationRelativeTo(this.intFrame.getOwner());
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    getContentPane().setLayout(null);

    panel = new JPanel();
    panel.setLayout(null);
    panel.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgDCSPPanel"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION,
        new Font("Arial", 0, 11)));
    panel.setBounds(5, 5, 230, 115);
    getContentPane().add(panel);

    // labels
    // x
    labelX = new JLabel();
    labelX.setText(bundle.getString("dlgDCSLLabelX"));
    labelX.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(labelX);
    labelX.setBounds(10, 20, 100, 25);
    // y
    labelY = new JLabel();
    labelY.setText(bundle.getString("dlgDCSLLabelY"));
    labelY.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(labelY);
    labelY.setBounds(10, 50, 100, 25);
    // z
    labelZ = new JLabel();
    labelZ.setText(bundle.getString("dlgDCSLLabelZ"));
    labelZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(labelZ);
    labelZ.setBounds(10, 80, 100, 25);

    // fields
    fieldForX = new TextField();
    fieldForX.setText("10");
    fieldForX.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(fieldForX);
    fieldForX.setBounds(110, 20, 50, 25);

    fieldForY = new TextField();
    fieldForY.setText("10");
    fieldForY.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(fieldForY);
    fieldForY.setBounds(110, 50, 50, 25);

    fieldForZ = new TextField();
    fieldForZ.setText("1");
    fieldForZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(fieldForZ);
    fieldForZ.setBounds(110, 80, 50, 25);

    // OK button
    okButton = new JButton();

    okButton.setText(bundle.getString("dlgDCSBtnOk"));
    okButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(okButton);
    okButton.setBounds(30, 130, 80, 25);
    okButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {

        // ArrayList<MaterialPoint> materialPointList = new
        // ArrayList<MaterialPoint>();

        HalfEdgeDataStructure dataStructure = new HalfEdgeDataStructure();

        ArrayList<IPoint3d> pointList = new ArrayList<IPoint3d>();

        CrossSectionGeometricModel crossSection = ((CrossSectionController) ((IView) intFrame
            .getView()).getController()).getCrossSection();

        pointList = crossSection.getPointsList();

        double maxX = ((CrossSectionController) ((IView) intFrame.getView()).getController())
            .calculeMaxX(pointList);
        double minX = ((CrossSectionController) ((IView) intFrame.getView()).getController())
            .calculeMinX(pointList);

        double deltaX = Math.abs(maxX - minX);

        int divX = Integer.parseInt(fieldForX.getText());

        double dx = deltaX / divX;

        double maxY = ((CrossSectionController) ((IView) intFrame.getView()).getController())
            .calculeMaxY(pointList);
        double minY = ((CrossSectionController) ((IView) intFrame.getView()).getController())
            .calculeMinY(pointList);

        double deltaY = Math.abs(maxY - minY);

        int divY = Integer.parseInt(fieldForY.getText());

        double dy = deltaY / divY;

        double dz = 1.0;

        LinkedList<Edge> edgesList = new LinkedList<Edge>();

        for (int g = 0; g < crossSection.getDataStructure().getFacesList().size(); g++) {
          Face f = crossSection.getDataStructure().getFacesList().get(g);

          ArrayList<GeneralPath> gPs = crossSection.getGeneralPathsForFace(f);

          double z = crossSection.getDataStructure().getFacesList().get(g).getLoopList().getFirst()
              .getHalfEdgeList().get(0).getVertex().getCoords().getZ();

          // Vertices
          LinkedList<Vertex> vList = new LinkedList<Vertex>();
          int auxIDVertex = 1;
          for (int i = 0; i <= divX; i++) {
            for (int j = 0; j <= divY; j++) {
              vList.add(
                  new Vertex("" + (auxIDVertex), new IPoint3d(minX + dx * i, minY + dy * j, z)));
              auxIDVertex++;
            }
          }

          LinkedList<Edge> eList = new LinkedList<Edge>();
          int auxIDEdge = 1;

          // Vertical Edges
          for (int i = 0; i <= divX; i++) {
            for (int j = 0; j < divY; j++) {

              eList.add(new Edge("" + (auxIDEdge), vList.get(j + (divY + 1) * i),
                  vList.get((j + 1) + (divY + 1) * i)));

              // System.out.println("Edge: V " + auxIDEdge + " vi: " +
              // vList.get(j + (divY + 1) * i).getId() + " vf: " + vList.get(((j
              // + 1) + (divY + 1) * i)).getId());
              auxIDEdge++;

            }
          }

          // Horizontal Edges
          for (int j = 0; j <= divY; j++) {
            for (int i = 0; i < divX; i++) {
              eList.add(new Edge("" + (auxIDEdge), vList.get(j + (divY + 1) * i),
                  vList.get(j + (divY + 1) * (i + 1))));

              // System.out.println("Edge: H " + auxIDEdge + " vi: " +
              // vList.get(j + (divY + 1) * i).getId() + " vf: " + vList.get(j +
              // (divY + 1) * (i + 1)).getId());
              auxIDEdge++;

            }
          }

          LinkedList<Face> fList = new LinkedList<Face>();
          LinkedList<Vertex> verticesList = new LinkedList<Vertex>();

          int aux2 = 0;
          for (int i = 0; i < divX; i++) {
            for (int j = 0; j < divY; j++) {
              // MaterialPoint matPointP = new MaterialPoint();
              IPoint3d p = new IPoint3d(minX + dx / 2 + i * dx, minY + dy / 2 + j * dy, z);
              // matPointP.setPoint(p);
              // matPointP.setVolume(dx, dy, dz);
              // matPointP.setLabel("" + (aux2 + 1));

              // if control is false, p is not part of the face;
              boolean control = false;
              if (gPs.get(0).contains(p.getX(), p.getY())) {
                control = true;

                // checks if p is at one of the holes
                if (gPs.size() > 1) {
                  for (int k = 1; k < gPs.size(); k++) {
                    if (gPs.get(k).contains(p.getX(), p.getY())) {
                      control = false;
                    }
                  }
                }

              }

              if (control) {
                LinkedList<HalfEdge> halfEdgeList = new LinkedList<HalfEdge>();

                eList.add(new Edge("" + (auxIDEdge), vList.get(j + (divY + 1) * i),
                    vList.get((j + 1) + (divY + 1) * i)));

                Edge e1 = eList.get(((divX + 1) * divY + i + divX * j));
                Edge e2 = eList.get(j + divY * (i + 1));
                Edge e3 = eList.get(((divX + 1) * divY + i + divX * j) + divX);
                Edge e4 = eList.get(j + divY * i);

                // System.out.println("--------------------------------");
                // System.out.println("Edge:" + " " + e1.getId() + " v: " +
                // e1.getRightHalfEdge().getVertex().getId());
                // System.out.println("Edge:" + " " + e2.getId() + " v: " +
                // e2.getRightHalfEdge().getVertex().getId());
                // System.out.println("Edge:" + " " + e3.getId() + " v: " +
                // e3.getLeftHalfEdge().getVertex().getId());
                // System.out.println("Edge:" + " " + e4.getId() + " v: " +
                // e4.getLeftHalfEdge().getVertex().getId());

                halfEdgeList.add(e1.getRightHalfEdge());
                halfEdgeList.add(e2.getRightHalfEdge());
                halfEdgeList.add(e3.getLeftHalfEdge());
                halfEdgeList.add(e4.getLeftHalfEdge());

                e1.getValues().put("isIn", true);
                e2.getValues().put("isIn", true);
                e3.getValues().put("isIn", true);
                e4.getValues().put("isIn", true);

                e1.getRightHalfEdge().getVertex().getValues().put("isIn", true);
                e2.getRightHalfEdge().getVertex().getValues().put("isIn", true);
                e3.getLeftHalfEdge().getVertex().getValues().put("isIn", true);
                e4.getLeftHalfEdge().getVertex().getValues().put("isIn", true);

                Loop loop = new Loop();
                loop.setHalfEdgeList(halfEdgeList);
                Face face = new Face("" + (aux2 + 1), loop);
                face.setValue("point", p);
                face.setValue("dx", dx);
                face.setValue("dy", dy);
                face.setValue("dz", dz);

                fList.add(face);

                // materialPointList.add(matPointP);
                // matPointP.setMaterial(((Material)
                // crossSection.getDataStructure().getFacesList().get(g).getValue("material")));

                aux2++;
              }
            }

            for (int h = 0; h < eList.size(); h++) {
              if (eList.get(h).getValues().get("isIn") != null) {
                if (!edgesList.contains(eList.get(h))) {
                  edgesList.add(eList.get(h));
                }
              }
            }

            for (int d = 0; d < vList.size(); d++) {
              if (vList.get(d).getValues().get("isIn") != null) {
                if (!verticesList.contains(vList.get(d))) {
                  verticesList.add(vList.get(d));
                }

              }
            }

          }

          for (int i = 0; i < fList.size(); i++) {
            // fList.get(i).setValue("material", ((Material)
            // crossSection.getDataStructure().getFacesList().get(g).getValue("material")));
            fList.get(i).setValue("materialLabel",
                crossSection.getDataStructure().getFacesList().get(g).getValue("materialLabel"));
          }

          dataStructure.getFacesList().addAll(fList);
          dataStructure.setEdgesList(edgesList);
          dataStructure.setVerticesList(verticesList);
        }

        DiscreteCrossSectionModel dCS = new DiscreteCrossSectionModel();
        // dCS.getDg().setMaterialPoints(materialPointList);

        dCS.setDiscreteDataStructure(dataStructure);
        dCS.getMap().put("Points", pointList);

        // Setting the material list...

        InternalInterfaceDiscreteCrossSection discreteIntFrame = new InternalInterfaceDiscreteCrossSection();
        discreteIntFrame.setCombinable(intFrame.getCombinable());
        discreteIntFrame.setPath(intFrame.getPath());
        discreteIntFrame.setModelName(intFrame.getModelName());
        ((IView) discreteIntFrame.getView()).getViewState()
            .setLimits(((IView) intFrame.getView()).getViewState().getLimits());

        discreteIntFrame.setModel(dCS);

        // Setting the HashMap...
        ((DiscretizationVisualizable) ((DiscreteCrossSectionController) ((IView) discreteIntFrame
            .getView()).getController()).getDiscretizationComposer().getVisualizable())
                .setColorBodyList(
                    ((FaceVisualizable) ((CrossSectionController) ((IView) intFrame.getView())
                        .getController()).getFacesComposer().getVisualizable()).getColorBodyList());
        // Setting the line color...
        ((DiscretizationVisualizable) ((DiscreteCrossSectionController) ((IView) discreteIntFrame
            .getView()).getController()).getDiscretizationComposer().getVisualizable())
                .setColorLine(
                    ((EdgeVisualizable) ((CrossSectionController) ((IView) intFrame.getView())
                        .getController()).getEdgesComposer().getVisualizable()).getColor());

        ((IView) discreteIntFrame.getView()).getViewState().setLimitsHasChanged(true);
        ((IView) discreteIntFrame.getView()).getDrawingArea().recompose();

        close();

        intFrame.getOwner().addInternalFrame(discreteIntFrame);

      }
    });

    // Cancel button
    cancelButton = new JButton();
    cancelButton.setText(bundle.getString("dlgDCSBtnCancel"));
    cancelButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(cancelButton);
    cancelButton.setBounds(140, 130, 80, 25);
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
   * @return the state
   */
  public ViewState getState() {
    return state;
  }

  /**
   * @param state the state to set
   */
  public void setState(ViewState state) {
    this.state = state;
  }

}
