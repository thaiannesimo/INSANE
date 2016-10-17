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

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.ZoomExtentsCommand;
import br.ufmg.dees.insane.commons.controller.Controller;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.jogl.DrawingArea;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.commons.view.jogl.ViewState;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructVertex;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.InitHEDS;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.Insets;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

/**
 * 
 * @author Nassrrlh, Jale Peterson.
 * @since 03/03/2011
 */
public class DrawBuildedUpGridDialog extends JDialog implements ActionListener {

  private static final long serialVersionUID = 1L;
  // labels
  private JLabel labelBasePointID;
  private JLabel labelBasePointCoordX;
  private JLabel labelBasePointCoordY;
  private JLabel labelBasePointCoordZ;
  private JLabel labelLx;
  private JLabel labelLz;
  private JLabel labelPartsX;
  private JLabel labelPartsZ;

  // fields
  private DecimalField fieldBasePointID;
  private DecimalField fieldBasePointCoordX;
  private DecimalField fieldBasePointCoordY;
  private DecimalField fieldBasePointCoordZ;
  private DecimalField fieldLx;
  private DecimalField fieldLz;
  private DecimalField fieldPartsX;
  private DecimalField fieldPartsZ;

  // buttons
  private JButton okButton;
  private JButton closeButton;

  // check box

  private JCheckBox keepPointsCheckBox;

  // radio buttons
  private JRadioButton existingBasePointRadioButton;
  private JRadioButton newBasePointRadioButton;
  private JRadioButton openGridRadioButton;
  private JRadioButton closedGridRadioButton;

  // panels
  private JPanel panelBasePoint;
  private JPanel panelGrid;

  private InsaneInterface frame;
  private InternalInterface intFrame;
  private HalfEdgeDataStructure dataStructure;
  private Controller controller;
  private DrawingArea da;
  private ViewState state;
  private ResourceBundle bundle;
  private boolean owner = false;
  private boolean accepted = false;
  private Command cmdExtents;

  private String basePointID;
  private IPoint3d basePointCoords;
  private Vertex v1;
  private IPoint3d finalPointCoords;
  // private Vertex v2;
  private ArrayList<Vertex> vLxList = new ArrayList<Vertex>();
  private ArrayList<Vertex> vLzList = new ArrayList<Vertex>();
  private ArrayList<Edge> eList = new ArrayList<Edge>();

  /**
   * The Constructor method for this class.
   * 
   * @param parent the parent
   * @param modal the modal
   */
  public DrawBuildedUpGridDialog(InternalInterface parent, boolean modal) {
    super(parent.getOwner(), modal);
    this.intFrame = parent;
    this.controller = (Controller) ((IView) intFrame.getView()).getController();
    this.da = ((IView) intFrame.getView()).getDrawingArea();
    this.dataStructure = ((Controller) ((IView) parent.getView()).getController()).getModel();
    this.state = ((IView) this.intFrame.getView()).getViewState();
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.UiRichPrep",
        intFrame.getOwner().getLocale());
    cmdExtents = new ZoomExtentsCommand(parent);
    initComponents();
  }

  /**
   * The Constructor method for this class.
   * 
   * @param parent the InsaneInterface
   * @param modal the modal
   */
  public DrawBuildedUpGridDialog(InsaneInterface parent, boolean modal) {
    this.owner = true;
    this.frame = parent;
    this.intFrame = this.frame.getActiveInternalFrame();
    this.controller = ((IView) intFrame.getView()).getController();
    this.dataStructure = ((Controller) ((IView) intFrame.getView()).getController()).getModel();
    this.state = ((IView) this.intFrame.getView()).getViewState();
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.UiRichPrep", frame.getLocale());
    initComponents();
    this.setLocationRelativeTo(frame);
    this.setResizable(true);
    this.setModal(true);
    this.validate();
    this.setVisible(true);

  }

  /**
   * Initializes the components of the dialog.
   * 
   */
  public void initComponents() {
    Image ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);

    Dimension dim = new Dimension(340, 290);
    this.setSize(dim);
    this.setPreferredSize(dim);
    this.setMaximumSize(dim);
    this.setMinimumSize(dim);

    this.setResizable(false);
    this.setTitle(bundle.getString("dlgGridGen_msg1"));
    this.setLocationRelativeTo(this.intFrame.getOwner());
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    getContentPane().setLayout(null);

    // panel Base Point
    panelBasePoint = new JPanel();
    panelBasePoint.setLayout(null);
    panelBasePoint.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgGridGen_msg7"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelBasePoint.setBounds(5, 30, 140, 170);
    getContentPane().add(panelBasePoint);

    // label Base Point ID
    labelBasePointID = new JLabel();
    labelBasePointID.setText(bundle.getString("dlgBeamGen_msg3"));
    labelBasePointID.setFont(new Font("Arial", Font.PLAIN, 11));
    panelBasePoint.add(labelBasePointID);
    labelBasePointID.setBounds(10, 38, 65, 25);

    // field vertex 1 ID
    fieldBasePointID = new DecimalField();
    fieldBasePointID.setText("0");
    fieldBasePointID.setFont(new Font("Arial", Font.PLAIN, 11));
    panelBasePoint.add(fieldBasePointID);
    fieldBasePointID.setBounds(80, 38, 50, 25);

    // label vertex 1 coordinate X
    labelBasePointCoordX = new JLabel();
    labelBasePointCoordX.setText(bundle.getString("dlgBeamGen_msg4"));
    labelBasePointCoordX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelBasePoint.add(labelBasePointCoordX);
    labelBasePointCoordX.setBounds(10, 85, 65, 25);

    // field vertex 1 coordinate X
    fieldBasePointCoordX = new DecimalField();
    fieldBasePointCoordX.setText("0.0");
    fieldBasePointCoordX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelBasePoint.add(fieldBasePointCoordX);
    fieldBasePointCoordX.setBounds(80, 85, 50, 25);

    // label vertex 1 coordinate Y
    labelBasePointCoordY = new JLabel();
    labelBasePointCoordY.setText(bundle.getString("dlgBeamGen_msg5"));
    labelBasePointCoordY.setFont(new Font("Arial", Font.PLAIN, 11));
    panelBasePoint.add(labelBasePointCoordY);
    labelBasePointCoordY.setBounds(10, 110, 65, 25);

    // field vertex 1 coordinate Y
    fieldBasePointCoordY = new DecimalField();
    fieldBasePointCoordY.setText("0.0");
    fieldBasePointCoordY.setFont(new Font("Arial", Font.PLAIN, 11));
    panelBasePoint.add(fieldBasePointCoordY);
    fieldBasePointCoordY.setBounds(80, 110, 50, 25);

    // label vertex 1 coordinate Z
    labelBasePointCoordZ = new JLabel();
    labelBasePointCoordZ.setText(bundle.getString("dlgBeamGen_msg6"));
    labelBasePointCoordZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelBasePoint.add(labelBasePointCoordZ);
    labelBasePointCoordZ.setBounds(10, 135, 65, 25);

    // field vertex 1 coordinate Z
    fieldBasePointCoordZ = new DecimalField();
    fieldBasePointCoordZ.setText("0.0");
    if (state.isZLocked()) {
      fieldBasePointCoordZ.setText("" + state.getZ());
    }
    fieldBasePointCoordZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelBasePoint.add(fieldBasePointCoordZ);
    fieldBasePointCoordZ.setBounds(80, 135, 50, 25);

    // panel Grid
    panelGrid = new JPanel();
    panelGrid.setLayout(null);
    panelGrid.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgGridGen_msg6"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelGrid.setBounds(150, 30, 180, 170);
    getContentPane().add(panelGrid);

    // label Lx
    labelLx = new JLabel();
    labelLx.setText(bundle.getString("dlgGridGen_msg4"));
    labelLx.setFont(new Font("Arial", Font.PLAIN, 11));
    panelGrid.add(labelLx);
    labelLx.setBounds(10, 18, 110, 25);

    // field Lx
    fieldLx = new DecimalField();
    fieldLx.setText("0.0");
    fieldLx.setFont(new Font("Arial", Font.PLAIN, 11));
    panelGrid.add(fieldLx);
    fieldLx.setBounds(120, 18, 50, 25);

    // label Lz
    labelLz = new JLabel();
    labelLz.setText(bundle.getString("dlgGridGen_msg5"));
    labelLz.setFont(new Font("Arial", Font.PLAIN, 11));
    panelGrid.add(labelLz);
    labelLz.setBounds(10, 43, 110, 25);

    // field Lz
    fieldLz = new DecimalField();
    fieldLz.setText("0.0");
    fieldLz.setFont(new Font("Arial", Font.PLAIN, 11));
    panelGrid.add(fieldLz);
    fieldLz.setBounds(120, 43, 50, 25);

    // label Parts X
    labelPartsX = new JLabel();
    labelPartsX.setText(bundle.getString("dlgGridGen_msg8"));
    labelPartsX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelGrid.add(labelPartsX);
    labelPartsX.setBounds(10, 68, 110, 25);

    // Field Parts X
    fieldPartsX = new DecimalField();
    fieldPartsX.setText("0");
    fieldPartsX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelGrid.add(fieldPartsX);
    fieldPartsX.setBounds(120, 68, 50, 25);

    // label Parts Z
    labelPartsZ = new JLabel();
    labelPartsZ.setText(bundle.getString("dlgGridGen_msg9"));
    labelPartsZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelGrid.add(labelPartsZ);
    labelPartsZ.setBounds(10, 93, 110, 25);

    // field Parts Z
    fieldPartsZ = new DecimalField();
    fieldPartsZ.setText("0");
    fieldPartsZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelGrid.add(fieldPartsZ);
    fieldPartsZ.setBounds(120, 93, 50, 25);

    // ok button
    okButton = new JButton();
    okButton.setText("OK");
    okButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(okButton);
    okButton.setBounds(45, 230, 80, 25);
    okButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {

        double gridLxColumns = Double.parseDouble(fieldLx.getText());
        double gridLzLevels = Double.parseDouble(fieldLz.getText());
        double gridPartsX = Double.parseDouble(fieldPartsX.getText());
        double gridPartsZ = Double.parseDouble(fieldPartsZ.getText());

        if (existingBasePointRadioButton.isSelected()) {

          v1 = null;
          basePointID = fieldBasePointID.getText().trim();
          v1 = dataStructure.getVertex(basePointID);
          v1.getCoords();

          if (openGridRadioButton.isSelected()) {

            ArrayList<Vertex> vDeleteList = new ArrayList<Vertex>();

            for (int i = 0; i <= gridPartsX; i++) {

              finalPointCoords = new IPoint3d((v1.getCoords().getX() + gridLxColumns * i), v1.getCoords().getY(),
                  v1.getCoords().getZ());
              Vertex vLevel = makeVertex(finalPointCoords);
              vLxList.add(vLevel);

              for (int j = 1; j <= gridPartsZ; j++) {
                IPoint3d pointColumn = new IPoint3d((vLevel.getCoords().getX()), vLevel.getCoords().getY(),
                    (vLevel.getCoords().getZ() + gridLzLevels * j));

                Vertex vColumn = makeVertex(pointColumn);
                vLzList.add(vColumn);

                if (i > 0) {

                  if (i < gridPartsX) {
                    if (j == 1) {
                      makeEdges(vLevel, vColumn);
                    } else {
                      makeEdges(vLzList.get(vLzList.size() - 2), vColumn);
                    }
                  }

                  if (j < gridPartsZ) {
                    makeEdges(vLzList.get((int) (vLzList.size() - (gridPartsZ + 1))), vColumn);
                  }

                  if (i == gridPartsX && j == gridPartsZ) {
                    if (dataStructure.getEdges(vColumn).size() == 0) {
                      dataStructure.removeVertexList(vColumn);
                      vDeleteList.add(vColumn);
                    }
                  }
                } else if ((i == 0 && j == gridPartsZ)) {
                  if (dataStructure.getEdges(vColumn).size() == 0) {
                    dataStructure.removeVertexList(vColumn);
                    vDeleteList.add(vColumn);
                  }
                }

              }
              if (i == 0 || i == gridPartsX) {
                if (dataStructure.getEdges(vLevel).size() == 0) {
                  dataStructure.removeVertexList(vLevel);
                  vDeleteList.add(vLevel);
                }
              }
            }
          } else if (closedGridRadioButton.isSelected()) {

            for (int i = 0; i <= gridPartsX; i++) {

              finalPointCoords = new IPoint3d((v1.getCoords().getX() + gridLxColumns * i), v1.getCoords().getY(),
                  v1.getCoords().getZ());
              Vertex vLevel = makeVertex(finalPointCoords);
              vLxList.add(vLevel);

              for (int j = 1; j <= gridPartsZ; j++) {
                IPoint3d pointColumn = new IPoint3d((vLevel.getCoords().getX()), vLevel.getCoords().getY(),
                    (vLevel.getCoords().getZ() + gridLzLevels * j));

                Vertex vColumn = makeVertex(pointColumn);
                vLzList.add(vColumn);

                if (j == 1) {
                  makeEdges(vLevel, vColumn);
                } else {
                  makeEdges(vLzList.get(vLzList.size() - 2), vColumn);
                }

                if (i > 0) {
                  if (j == 1) {
                    makeEdges(vLxList.get(vLxList.size() - 2), vLevel);
                    makeEdges(vLzList.get((int) (vLzList.size() - (gridPartsZ + 1))), vColumn);
                  } else {
                    makeEdges(vLzList.get((int) (vLzList.size() - (gridPartsZ + 1))), vColumn);
                  }
                }
              }
            }

          }

        }

        if (newBasePointRadioButton.isSelected()) {
          double x1 = Double.parseDouble(fieldBasePointCoordX.getText());
          double y1 = Double.parseDouble(fieldBasePointCoordY.getText());
          double z1 = Double.parseDouble(fieldBasePointCoordZ.getText());

          basePointCoords = new IPoint3d(x1, y1, z1);

          v1 = makeVertex(basePointCoords);

          if (openGridRadioButton.isSelected()) {
            for (int i = 0; i <= gridPartsX; i++) {

              finalPointCoords = new IPoint3d((v1.getCoords().getX() + gridLxColumns * i), v1.getCoords().getY(),
                  v1.getCoords().getZ());
              Vertex vLevel = makeVertex(finalPointCoords);
              vLxList.add(vLevel);

              for (int j = 1; j <= gridPartsZ; j++) {
                IPoint3d pointColumn = new IPoint3d((vLevel.getCoords().getX()), (vLevel.getCoords().getY()),
                    (vLevel.getCoords().getZ() + gridLzLevels * j));

                Vertex vColumn = makeVertex(pointColumn);
                vLzList.add(vColumn);

                if (i > 0) {

                  if (i < gridPartsX) {
                    if (j == 1) {
                      makeEdges(vLevel, vColumn);
                    } else {
                      makeEdges(vLzList.get(vLzList.size() - 2), vColumn);
                    }
                  }

                  if (j < gridPartsZ) {
                    makeEdges(vLzList.get((int) (vLzList.size() - (gridPartsZ + 1))), vColumn);
                  }

                  if (i == gridPartsX && j == gridPartsZ) {
                    if (dataStructure.getEdges(vLevel).size() == 0) {
                      dataStructure.removeVertexList(vColumn);
                    }
                  }
                } else if ((i == 0 && j == gridPartsZ)) {
                  if (dataStructure.getEdges(vColumn).size() == 0) {
                    dataStructure.removeVertexList(vColumn);
                  }
                }

              }
              if (i == 0 || i == gridPartsX) {

                if (dataStructure.getEdges(vLevel).size() == 0) {
                  dataStructure.removeVertexList(vLevel);
                }
              }
            }
          } else if (closedGridRadioButton.isSelected()) {

            for (int i = 0; i <= gridPartsX; i++) {

              finalPointCoords = new IPoint3d((v1.getCoords().getX() + gridLxColumns * i), v1.getCoords().getY(),
                  v1.getCoords().getZ());
              Vertex vLevel = makeVertex(finalPointCoords);
              vLxList.add(vLevel);

              for (int j = 1; j <= gridPartsZ; j++) {
                IPoint3d pointColumn = new IPoint3d((vLevel.getCoords().getX()), vLevel.getCoords().getY(),
                    (vLevel.getCoords().getZ() + gridLzLevels * j));

                Vertex vColumn = makeVertex(pointColumn);
                vLzList.add(vColumn);

                if (j == 1) {
                  makeEdges(vLevel, vColumn);
                } else {
                  makeEdges(vLzList.get(vLzList.size() - 2), vColumn);
                }

                if (i > 0) {
                  if (j == 1) {
                    makeEdges(vLxList.get(vLxList.size() - 2), vLevel);
                    makeEdges(vLzList.get((int) (vLzList.size() - (gridPartsZ + 1))), vColumn);
                  } else {
                    makeEdges(vLzList.get((int) (vLzList.size() - (gridPartsZ + 1))), vColumn);
                  }
                }
              }
            }
          }
        }

        accepted = true;
        if (!owner) {
          cmdExtents.execute();
        }
        clearAll();
        repaintAll();
        dispose();
      }

    });

    // close button
    closeButton = new JButton();
    closeButton.setText("Close");
    closeButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(closeButton);
    closeButton.setBounds(215, 230, 80, 25);
    closeButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        clearAll();
        close();
      }
    });

    keepPointsCheckBox = new JCheckBox();
    keepPointsCheckBox.setText("Keep Base Point");
    keepPointsCheckBox.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(keepPointsCheckBox);
    keepPointsCheckBox.setBounds(10, 200, 250, 25);
    keepPointsCheckBox.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (keepPointsCheckBox.isSelected()) {
          keepPointsCheckBox.setEnabled(true);
        }
        if (!keepPointsCheckBox.isSelected()) {
          keepPointsCheckBox.setSelected(false);
        }
      }
    });

    // use existing vertex 1 radio button
    existingBasePointRadioButton = new JRadioButton();
    existingBasePointRadioButton.setText(/* bundle.getString("dlgExisting") */"Use Existing Vertex");
    existingBasePointRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    existingBasePointRadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    existingBasePointRadioButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (existingBasePointRadioButton.isSelected()) {
          newBasePointRadioButton.setSelected(false);
          labelBasePointCoordX.setEnabled(false);
          fieldBasePointCoordX.setEnabled(false);
          labelBasePointCoordY.setEnabled(false);
          fieldBasePointCoordY.setEnabled(false);
          labelBasePointCoordZ.setEnabled(false);
          fieldBasePointCoordZ.setEnabled(false);
          labelBasePointID.setEnabled(true);
          fieldBasePointID.setEnabled(true);
        } else if (!newBasePointRadioButton.isSelected()) {
          existingBasePointRadioButton.setSelected(true);
        }
      }
    });
    existingBasePointRadioButton.setMargin(new Insets(0, 0, 0, 0));
    panelBasePoint.add(existingBasePointRadioButton);
    existingBasePointRadioButton.setBounds(5, 15, 130, 20);

    // create new vertex 1 radio button
    newBasePointRadioButton = new JRadioButton();
    newBasePointRadioButton.setText("Create New Vertex");
    newBasePointRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    newBasePointRadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    newBasePointRadioButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (newBasePointRadioButton.isSelected()) {
          existingBasePointRadioButton.setSelected(false);
          labelBasePointID.setEnabled(false);
          fieldBasePointID.setEnabled(false);
          labelBasePointCoordX.setEnabled(true);
          fieldBasePointCoordX.setEnabled(true);
          labelBasePointCoordY.setEnabled(true);
          fieldBasePointCoordY.setEnabled(true);
          labelBasePointCoordZ.setEnabled(true);
          fieldBasePointCoordZ.setEnabled(true);
        } else if (!existingBasePointRadioButton.isSelected()) {
          newBasePointRadioButton.setSelected(true);
        }
      }
    });
    newBasePointRadioButton.setMargin(new Insets(0, 0, 0, 0));
    panelBasePoint.add(newBasePointRadioButton);
    newBasePointRadioButton.setBounds(5, 65, 120, 20);

    // Open Grid
    openGridRadioButton = new JRadioButton();
    openGridRadioButton.setText(bundle.getString("dlgGridGen_msg12"));
    openGridRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    openGridRadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    openGridRadioButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (openGridRadioButton.isSelected()) {
          closedGridRadioButton.setSelected(false);
          labelLx.setEnabled(true);
          fieldLx.setEnabled(true);
          labelLz.setEnabled(true);
          fieldLz.setEnabled(true);
          labelPartsX.setEnabled(true);
          fieldPartsX.setEnabled(true);
          labelPartsZ.setEnabled(true);
          fieldPartsZ.setEnabled(true);

        } else if (!closedGridRadioButton.isSelected()) {
          openGridRadioButton.setSelected(true);
        }
      }
    });
    openGridRadioButton.setMargin(new Insets(0, 0, 0, 0));
    getContentPane().add(openGridRadioButton);
    openGridRadioButton.setBounds(50, 5, 120, 20);

    // Closed Grid
    closedGridRadioButton = new JRadioButton();
    closedGridRadioButton.setText(bundle.getString("dlgGridGen_msg13"));
    closedGridRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    closedGridRadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    closedGridRadioButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (closedGridRadioButton.isSelected()) {
          openGridRadioButton.setSelected(false);
          labelLx.setEnabled(true);
          fieldLx.setEnabled(true);
          labelLz.setEnabled(true);
          fieldLz.setEnabled(true);
          labelPartsX.setEnabled(true);
          fieldPartsX.setEnabled(true);
          labelPartsZ.setEnabled(true);
          fieldPartsZ.setEnabled(true);

        } else if (!openGridRadioButton.isSelected()) {
          closedGridRadioButton.setSelected(true);
        }
      }
    });
    closedGridRadioButton.setMargin(new Insets(0, 0, 0, 0));
    getContentPane().add(closedGridRadioButton);
    closedGridRadioButton.setBounds(195, 5, 120, 20);

    // initial selection on "existing vertices"
    if (!owner) {
      newBasePointRadioButton.setSelected(false);
      labelBasePointCoordX.setEnabled(false);
      fieldBasePointCoordX.setEnabled(false);
      labelBasePointCoordY.setEnabled(false);
      fieldBasePointCoordY.setEnabled(false);
      labelBasePointCoordZ.setEnabled(false);
      fieldBasePointCoordZ.setEnabled(false);
      existingBasePointRadioButton.setSelected(true);
      labelBasePointID.setEnabled(true);
      fieldBasePointID.setEnabled(true);

    } else {
      newBasePointRadioButton.setSelected(true);
      labelBasePointCoordX.setEnabled(true);
      fieldBasePointCoordX.setEnabled(true);
      labelBasePointCoordY.setEnabled(true);
      fieldBasePointCoordY.setEnabled(true);
      labelBasePointCoordZ.setEnabled(true);
      fieldBasePointCoordZ.setEnabled(true);
      existingBasePointRadioButton.setSelected(false);
      existingBasePointRadioButton.setEnabled(false);
      labelBasePointID.setEnabled(false);
      fieldBasePointID.setEnabled(false);
    }
    panelBasePoint.setVisible(true);

    openGridRadioButton.setSelected(true);
    labelLx.setEnabled(true);
    fieldLx.setEnabled(true);
    labelLz.setEnabled(true);
    fieldLz.setEnabled(true);
    labelPartsX.setEnabled(true);
    fieldPartsX.setEnabled(true);
    labelPartsZ.setEnabled(true);
    fieldPartsZ.setEnabled(true);

    closedGridRadioButton.setSelected(false);
    keepPointsCheckBox.setSelected(false);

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

  /**
   * Draws the edges between two vertices.
   * 
   * @param v1 Vertex
   * @param v2 Vertex
   */
  private void makeEdges(Vertex v1, Vertex v2) {

    if ((v1 != v2) & (v1 != null) & (v2 != null)) {
      if (dataStructure.verifyEdge(v1, v2)) {
        ConstructEdge opME = new ConstructEdge(dataStructure);
        opME.addEdge(v1, v2);

        Edge edge = dataStructure.getEdgesList().getLast();
        eList.add(edge);

        controller.setModel(dataStructure);
      } else {
        // JOptionPane.showMessageDialog(intFrame, opME.getMessage(),
        // "Ooops...", 2);
      }
    }
  }

  /**
   * Transform IPoint3D into Vertex.
   * 
   * @param p IPoint3d
   * @return Vertex
   */
  private Vertex makeVertex(IPoint3d p) {

    IPoint3d point = p;
    Vertex v;

    if (dataStructure.getVerticesList().size() == 0) {
      InitHEDS opMVFS = new InitHEDS(dataStructure);
      opMVFS.addVertex(point);
      v = dataStructure.getVerticesList().getLast();
    } else {
      if (dataStructure.getFacesList().size() != 0) {
        if ((dataStructure.getFacesList().getFirst().getId()) == null) {
          dataStructure.getFacesList().removeFirst();
        }
      }

      if (dataStructure.verifyVertex(point)) {
        ConstructVertex opMV = new ConstructVertex(dataStructure);
        opMV.addVertex(point);
        v = dataStructure.getVerticesList().getLast();
      } else {

        v = dataStructure.getVertex(p);
      }
    }

    return v;
  }

  /**
   * Clears and repaints all fields.
   */
  private void repaintAll() {
    fieldBasePointCoordX.setText("0.0");
    fieldBasePointCoordY.setText("0.0");
    fieldBasePointCoordZ.setText("0.0");
    fieldBasePointID.setText("0");
    fieldLx.setText("0.0");
    fieldLz.setText("0.0");
    fieldPartsX.setText("0");
    fieldPartsZ.setText("0");

    fieldBasePointCoordX.repaint();
    fieldBasePointCoordY.repaint();
    fieldBasePointCoordZ.repaint();
    fieldBasePointID.repaint();
    fieldLx.repaint();
    fieldLz.repaint();
    fieldPartsX.repaint();
    fieldPartsZ.repaint();

    if (!owner) {
      da.recompose();
      da.display();
    }
  }

  /**
   * Clears the initial variables.
   */
  private void clearAll() {
    basePointCoords = null;
    finalPointCoords = null;
    v1 = null;
    vLxList = new ArrayList<Vertex>();
    vLzList = new ArrayList<Vertex>();

    eList = new ArrayList<Edge>();
  }

  /**
   * @return true or false.
   */
  public boolean isAccepted() {
    return accepted;
  }

}
