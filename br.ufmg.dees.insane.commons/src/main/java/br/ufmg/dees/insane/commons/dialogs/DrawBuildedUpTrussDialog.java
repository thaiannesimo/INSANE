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
import br.ufmg.dees.insane.commons.command.OffsetObjectCommand;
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
 * A dialog to draw a circle. <br>
 * 
 * @author Vilela, Carlos Henrique Belem
 * @since 19 nov 2008
 */
public class DrawBuildedUpTrussDialog extends JDialog implements ActionListener {

  private static final long serialVersionUID = 1L;
  // labels
  private JLabel labelBasePointID;
  private JLabel labelBasePointCoordX;
  private JLabel labelBasePointCoordY;
  private JLabel labelBasePointCoordZ;
  private JLabel labelPanelNumber;
  private JLabel labelPanelWidth;
  private JLabel labelPanelHeight;

  // fields
  private DecimalField fieldBasePointID;
  private DecimalField fieldBasePointCoordX;
  private DecimalField fieldBasePointCoordY;
  private DecimalField fieldBasePointCoordZ;
  private DecimalField fieldPanelNumber;
  private DecimalField fieldPanelWidth;
  private DecimalField fieldPanelHeight;

  // buttons
  private JButton okButton;
  private JButton closeButton;

  // check box

  private JCheckBox triangShappedCheckBox;
  private JCheckBox retangShappedCheckBox;
  private JCheckBox copy3DCheckBox;

  // radio buttons
  private JRadioButton existingBasePointRadioButton;
  private JRadioButton newBasePointRadioButton;
  private JRadioButton howeTrussRadioButton;
  private JRadioButton prattTrussRadioButton;
  private JRadioButton warrenTrussRadioButton;

  // panels
  private JPanel panelBasePoint;
  private JPanel panelTruss;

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
  private Command cmdOffSet;

  private String basePointID;
  private IPoint3d basePointCoords;
  private Vertex v1;
  private IPoint3d finalPointCoords;
  private ArrayList<Vertex> vWidthList = new ArrayList<Vertex>();
  private ArrayList<Vertex> vHeightList = new ArrayList<Vertex>();
  private ArrayList<Edge> eList = new ArrayList<Edge>();
  private ArrayList<Vertex> eVertex = new ArrayList<Vertex>();

  /**
   * The Constructor method for this class.
   * 
   * @param parent the parent
   * @param modal the modal
   */
  public DrawBuildedUpTrussDialog(InternalInterface parent, boolean modal) {
    super(parent.getOwner(), modal);
    this.intFrame = parent;
    this.controller = (Controller) ((IView) intFrame.getView()).getController();
    this.da = ((IView) intFrame.getView()).getDrawingArea();
    this.dataStructure = ((Controller) ((IView) parent.getView()).getController()).getModel();
    this.state = ((IView) this.intFrame.getView()).getViewState();
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.UiRichPrep",
        intFrame.getOwner().getLocale());
    cmdExtents = new ZoomExtentsCommand(parent);
    cmdOffSet = new OffsetObjectCommand(parent);
    initComponents();
  }

  /**
   * The Constructor method for this class.
   * 
   * @param parent the InsaneInterface
   * @param modal the modal
   */
  public DrawBuildedUpTrussDialog(InsaneInterface parent, boolean modal) {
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
    cmdExtents = new ZoomExtentsCommand(intFrame);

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
    this.setTitle(bundle.getString("dlgTrussGen_msg1"));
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
    panelTruss = new JPanel();
    panelTruss.setLayout(null);
    panelTruss.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgTrussGen_msg6"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelTruss.setBounds(150, 30, 180, 170);
    getContentPane().add(panelTruss);

    // label Panel Number
    labelPanelNumber = new JLabel();
    labelPanelNumber.setText(bundle.getString("dlgTrussGen_msg2"));
    labelPanelNumber.setFont(new Font("Arial", Font.PLAIN, 11));
    panelTruss.add(labelPanelNumber);
    labelPanelNumber.setBounds(10, 18, 110, 25);

    // field Panel Number
    fieldPanelNumber = new DecimalField();
    fieldPanelNumber.setText("0");
    fieldPanelNumber.setFont(new Font("Arial", Font.PLAIN, 11));
    panelTruss.add(fieldPanelNumber);
    fieldPanelNumber.setBounds(120, 18, 50, 25);

    // label Panel Width
    labelPanelWidth = new JLabel();
    labelPanelWidth.setText(bundle.getString("dlgTrussGen_msg3"));
    labelPanelWidth.setFont(new Font("Arial", Font.PLAIN, 11));
    panelTruss.add(labelPanelWidth);
    labelPanelWidth.setBounds(10, 43, 110, 25);

    // field Panel Width
    fieldPanelWidth = new DecimalField();
    fieldPanelWidth.setText("0");
    fieldPanelWidth.setFont(new Font("Arial", Font.PLAIN, 11));
    panelTruss.add(fieldPanelWidth);
    fieldPanelWidth.setBounds(120, 43, 50, 25);

    // label Panel Height
    labelPanelHeight = new JLabel();
    labelPanelHeight.setText(bundle.getString("dlgTrussGen_msg4"));
    labelPanelHeight.setFont(new Font("Arial", Font.PLAIN, 11));
    panelTruss.add(labelPanelHeight);
    labelPanelHeight.setBounds(10, 68, 110, 25);

    // Field Panel Height
    fieldPanelHeight = new DecimalField();
    fieldPanelHeight.setText("0");
    fieldPanelHeight.setFont(new Font("Arial", Font.PLAIN, 11));
    panelTruss.add(fieldPanelHeight);
    fieldPanelHeight.setBounds(120, 68, 50, 25);

    // ok button
    okButton = new JButton();
    okButton.setText("OK");
    okButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(okButton);
    okButton.setBounds(45, 230, 80, 25);
    okButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {

        double panelNumber = Double.parseDouble(fieldPanelNumber.getText());
        double panelWidth = Double.parseDouble(fieldPanelWidth.getText());
        double panelHeight = Double.parseDouble(fieldPanelHeight.getText());

        if (existingBasePointRadioButton.isSelected()) {

          v1 = null;
          basePointID = fieldBasePointID.getText().trim();
          v1 = dataStructure.getVertex(basePointID);
          v1.getCoords();

          if (retangShappedCheckBox.isSelected()) {
            if (howeTrussRadioButton.isSelected()) {

              for (int i = 0; i <= (panelNumber); i++) {

                finalPointCoords = new IPoint3d((v1.getCoords().getX() + panelWidth * i), v1.getCoords().getY(),
                    v1.getCoords().getZ());
                Vertex vWidth = makeVertex(finalPointCoords);
                vWidthList.add(vWidth);

                if (i > 0) {
                  makeEdges(vWidthList.get(vWidthList.size() - 2), vWidth);
                  if (i < panelNumber) {
                    IPoint3d pointHeight = new IPoint3d(vWidth.getCoords().getX(),
                        (vWidth.getCoords().getY() + panelHeight), vWidth.getCoords().getZ());
                    Vertex vHeight = makeVertex(pointHeight);
                    vHeightList.add(vHeight);
                    makeEdges(vWidth, vHeight);
                    if (vHeightList.size() > 1) {
                      makeEdges(vHeightList.get(vHeightList.size() - 2), vHeight);
                    }
                  }

                  if (i == 1) {
                    makeEdges(vWidthList.get(vWidthList.size() - 2), vHeightList.get(vHeightList.size() - 1));
                  } else if ((i > ((panelNumber / 2) + 0.5) && i < panelNumber)) {
                    // makeEdges(vWidthList.get(vWidthList.size()-2),vHeightList.get(vHeightList.size()-1));
                    makeEdges(vWidthList.get(vWidthList.size() - 1), vHeightList.get(vHeightList.size() - 2));
                  } else if (i <= (panelNumber / 2)) {
                    // makeEdges(vWidthList.get(vWidthList.size()-1),vHeightList.get(vHeightList.size()-2));
                    makeEdges(vWidthList.get(vWidthList.size() - 2), vHeightList.get(vHeightList.size() - 1));
                  } else if (i == ((panelNumber / 2) + 0.5)) {
                    makeEdges(vWidthList.get(vWidthList.size() - 2), vHeightList.get(vHeightList.size() - 1));
                    makeEdges(vWidthList.get(vWidthList.size() - 1), vHeightList.get(vHeightList.size() - 2));
                  } else if (i == panelNumber) {
                    makeEdges(vWidthList.get(vWidthList.size() - 1), vHeightList.get(vHeightList.size() - 1));
                  }

                }

              }
            } else if (prattTrussRadioButton.isSelected()) {

              for (int i = 0; i <= (panelNumber); i++) {

                finalPointCoords = new IPoint3d((v1.getCoords().getX() + panelWidth * i), v1.getCoords().getY(),
                    v1.getCoords().getZ());
                Vertex vWidth = makeVertex(finalPointCoords);
                vWidthList.add(vWidth);

                if (i > 0) {
                  makeEdges(vWidthList.get(vWidthList.size() - 2), vWidth);
                  if (i < panelNumber) {
                    IPoint3d pointHeight = new IPoint3d(vWidth.getCoords().getX(),
                        (vWidth.getCoords().getY() + panelHeight), vWidth.getCoords().getZ());
                    Vertex vHeight = makeVertex(pointHeight);
                    vHeightList.add(vHeight);
                    makeEdges(vWidth, vHeight);
                    if (vHeightList.size() > 1) {
                      makeEdges(vHeightList.get(vHeightList.size() - 2), vHeight);
                    }
                  }

                  if (i == 1 || (i > ((panelNumber / 2) + 0.5) && i < panelNumber)) {
                    makeEdges(vWidthList.get(vWidthList.size() - 2), vHeightList.get(vHeightList.size() - 1));
                  } else if (i <= (panelNumber / 2)) {
                    makeEdges(vWidthList.get(vWidthList.size() - 1), vHeightList.get(vHeightList.size() - 2));
                  } else if (i == ((panelNumber / 2) + 0.5)) {
                    makeEdges(vWidthList.get(vWidthList.size() - 2), vHeightList.get(vHeightList.size() - 1));
                    makeEdges(vWidthList.get(vWidthList.size() - 1), vHeightList.get(vHeightList.size() - 2));
                  } else if (i == panelNumber) {
                    makeEdges(vWidthList.get(vWidthList.size() - 1), vHeightList.get(vHeightList.size() - 1));
                  }

                }

              }

            } else if (warrenTrussRadioButton.isSelected()) {

              int modCount = 0;
              for (int i = 0; i <= (panelNumber); i++) {

                finalPointCoords = new IPoint3d((v1.getCoords().getX() + panelWidth * i), v1.getCoords().getY(),
                    v1.getCoords().getZ());
                Vertex vWidth = makeVertex(finalPointCoords);
                vWidthList.add(vWidth);

                if (i > 0) {
                  makeEdges(vWidthList.get(vWidthList.size() - 2), vWidth);
                  if (i < panelNumber) {
                    IPoint3d pointHeight = new IPoint3d(vWidth.getCoords().getX(),
                        (vWidth.getCoords().getY() + panelHeight), vWidth.getCoords().getZ());
                    Vertex vHeight = makeVertex(pointHeight);
                    vHeightList.add(vHeight);
                    makeEdges(vWidth, vHeight);
                    if (vHeightList.size() > 1) {
                      makeEdges(vHeightList.get(vHeightList.size() - 2), vHeight);
                    }
                  }

                  if (i != panelNumber) {
                    // Warren
                    if (modCount == 0) {
                      makeEdges(vWidthList.get(vWidthList.size() - 2), vHeightList.get(vHeightList.size() - 1));
                      modCount = 1;
                    } else if (modCount == 1) {
                      makeEdges(vWidth, vHeightList.get(vHeightList.size() - 2));
                      modCount = 0;
                    }
                  } else if (i == panelNumber) {
                    makeEdges(vWidth, vHeightList.get(vHeightList.size() - 1));
                  }
                }

              }

            }
          } else if (triangShappedCheckBox.isSelected()) {
            if (howeTrussRadioButton.isSelected()) {

              for (int i = 0; i <= (panelNumber); i++) {

                finalPointCoords = new IPoint3d((v1.getCoords().getX() + panelWidth * i), v1.getCoords().getY(),
                    v1.getCoords().getZ());
                Vertex vWidth = makeVertex(finalPointCoords);
                vWidthList.add(vWidth);

                if (i > 0) {
                  makeEdges(vWidthList.get(vWidthList.size() - 2), vWidth);
                  if (i < panelNumber) {

                    Vertex vHeight;
                    if (i <= panelNumber / 2) {
                      IPoint3d pointHeight = new IPoint3d(vWidth.getCoords().getX(),
                          (vWidth.getCoords().getY() + (2 * panelHeight * i / panelNumber)), vWidth.getCoords().getZ());
                      vHeight = makeVertex(pointHeight);
                    } else {
                      IPoint3d pointHeight = new IPoint3d(vWidth.getCoords().getX(),
                          (vWidth.getCoords().getY() + (2 * panelHeight * (panelNumber - i) / panelNumber)),
                          vWidth.getCoords().getZ());
                      vHeight = makeVertex(pointHeight);
                    }

                    vHeightList.add(vHeight);
                    makeEdges(vWidth, vHeight);
                    if (vHeightList.size() > 1) {
                      makeEdges(vHeightList.get(vHeightList.size() - 2), vHeight);
                    }
                  }

                  if (i == 1) {
                    makeEdges(vWidthList.get(vWidthList.size() - 2), vHeightList.get(vHeightList.size() - 1));
                  } else if ((i > ((panelNumber / 2) + 0.5) && i < panelNumber)) {

                    makeEdges(vWidthList.get(vWidthList.size() - 1), vHeightList.get(vHeightList.size() - 2));
                  } else if (i <= (panelNumber / 2)) {

                    makeEdges(vWidthList.get(vWidthList.size() - 2), vHeightList.get(vHeightList.size() - 1));
                  } else if (i == ((panelNumber / 2) + 0.5)) {
                    makeEdges(vWidthList.get(vWidthList.size() - 2), vHeightList.get(vHeightList.size() - 1));
                    makeEdges(vWidthList.get(vWidthList.size() - 1), vHeightList.get(vHeightList.size() - 2));
                  } else if (i == panelNumber) {
                    makeEdges(vWidthList.get(vWidthList.size() - 1), vHeightList.get(vHeightList.size() - 1));
                  }

                }

              }
            } else if (prattTrussRadioButton.isSelected()) {

              for (int i = 0; i <= (panelNumber); i++) {

                finalPointCoords = new IPoint3d((v1.getCoords().getX() + panelWidth * i), v1.getCoords().getY(),
                    v1.getCoords().getZ());
                Vertex vWidth = makeVertex(finalPointCoords);
                vWidthList.add(vWidth);

                if (i > 0) {
                  makeEdges(vWidthList.get(vWidthList.size() - 2), vWidth);
                  if (i < panelNumber) {

                    Vertex vHeight;
                    if (i <= panelNumber / 2) {
                      IPoint3d pointHeight = new IPoint3d(vWidth.getCoords().getX(),
                          (vWidth.getCoords().getY() + (2 * panelHeight * i / panelNumber)), vWidth.getCoords().getZ());
                      vHeight = makeVertex(pointHeight);
                    } else {
                      IPoint3d pointHeight = new IPoint3d(vWidth.getCoords().getX(),
                          (vWidth.getCoords().getY() + (2 * panelHeight * (panelNumber - i) / panelNumber)),
                          vWidth.getCoords().getZ());
                      vHeight = makeVertex(pointHeight);
                    }
                    vHeightList.add(vHeight);
                    makeEdges(vWidth, vHeight);
                    if (vHeightList.size() > 1) {
                      makeEdges(vHeightList.get(vHeightList.size() - 2), vHeight);
                    }
                  }

                  if (i == 1 || (i > ((panelNumber / 2) + 0.5) && i < panelNumber)) {
                    makeEdges(vWidthList.get(vWidthList.size() - 2), vHeightList.get(vHeightList.size() - 1));
                  } else if (i <= (panelNumber / 2)) {
                    makeEdges(vWidthList.get(vWidthList.size() - 1), vHeightList.get(vHeightList.size() - 2));
                  } else if (i == ((panelNumber / 2) + 0.5)) {
                    makeEdges(vWidthList.get(vWidthList.size() - 2), vHeightList.get(vHeightList.size() - 1));
                    makeEdges(vWidthList.get(vWidthList.size() - 1), vHeightList.get(vHeightList.size() - 2));
                  } else if (i == panelNumber) {
                    makeEdges(vWidthList.get(vWidthList.size() - 1), vHeightList.get(vHeightList.size() - 1));
                  }

                }

              }
            } else if (warrenTrussRadioButton.isSelected()) {

              int modCount = 0;
              for (int i = 0; i <= (panelNumber); i++) {

                finalPointCoords = new IPoint3d((v1.getCoords().getX() + panelWidth * i), v1.getCoords().getY(),
                    v1.getCoords().getZ());
                Vertex vWidth = makeVertex(finalPointCoords);
                vWidthList.add(vWidth);

                if (i > 0) {
                  makeEdges(vWidthList.get(vWidthList.size() - 2), vWidth);
                  if (i < panelNumber) {
                    Vertex vHeight;
                    if (i <= panelNumber / 2) {
                      IPoint3d pointHeight = new IPoint3d(vWidth.getCoords().getX(),
                          (vWidth.getCoords().getY() + (2 * panelHeight * i / panelNumber)), vWidth.getCoords().getZ());
                      vHeight = makeVertex(pointHeight);
                    } else {
                      IPoint3d pointHeight = new IPoint3d(vWidth.getCoords().getX(),
                          (vWidth.getCoords().getY() + (2 * panelHeight * (panelNumber - i) / panelNumber)),
                          vWidth.getCoords().getZ());
                      vHeight = makeVertex(pointHeight);
                    }

                    vHeightList.add(vHeight);
                    makeEdges(vWidth, vHeight);
                    if (vHeightList.size() > 1) {
                      makeEdges(vHeightList.get(vHeightList.size() - 2), vHeight);
                    }
                  }

                  if (i != panelNumber) {
                    // Warren
                    if (modCount == 0) {
                      makeEdges(vWidthList.get(vWidthList.size() - 2), vHeightList.get(vHeightList.size() - 1));
                      modCount = 1;
                    } else if (modCount == 1) {
                      makeEdges(vWidth, vHeightList.get(vHeightList.size() - 2));
                      modCount = 0;
                    }
                  } else if (i == panelNumber) {
                    makeEdges(vWidth, vHeightList.get(vHeightList.size() - 1));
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

          if (retangShappedCheckBox.isSelected()) {
            if (howeTrussRadioButton.isSelected()) {

              for (int i = 0; i <= (panelNumber); i++) {

                finalPointCoords = new IPoint3d((v1.getCoords().getX() + panelWidth * i), v1.getCoords().getY(),
                    v1.getCoords().getZ());
                Vertex vWidth = makeVertex(finalPointCoords);
                vWidthList.add(vWidth);

                if (i > 0) {
                  makeEdges(vWidthList.get(vWidthList.size() - 2), vWidth);
                  if (i < panelNumber) {
                    IPoint3d pointHeight = new IPoint3d(vWidth.getCoords().getX(),
                        (vWidth.getCoords().getY() + panelHeight), vWidth.getCoords().getZ());
                    Vertex vHeight = makeVertex(pointHeight);
                    vHeightList.add(vHeight);
                    makeEdges(vWidth, vHeight);
                    if (vHeightList.size() > 1) {
                      makeEdges(vHeightList.get(vHeightList.size() - 2), vHeight);
                    }
                  }

                  if (i == 1) {
                    makeEdges(vWidthList.get(vWidthList.size() - 2), vHeightList.get(vHeightList.size() - 1));
                  } else if ((i > ((panelNumber / 2) + 0.5) && i < panelNumber)) {
                    // makeEdges(vWidthList.get(vWidthList.size()-2),vHeightList.get(vHeightList.size()-1));
                    makeEdges(vWidthList.get(vWidthList.size() - 1), vHeightList.get(vHeightList.size() - 2));
                  } else if (i <= (panelNumber / 2)) {
                    // makeEdges(vWidthList.get(vWidthList.size()-1),vHeightList.get(vHeightList.size()-2));
                    makeEdges(vWidthList.get(vWidthList.size() - 2), vHeightList.get(vHeightList.size() - 1));
                  } else if (i == ((panelNumber / 2) + 0.5)) {
                    makeEdges(vWidthList.get(vWidthList.size() - 2), vHeightList.get(vHeightList.size() - 1));
                    makeEdges(vWidthList.get(vWidthList.size() - 1), vHeightList.get(vHeightList.size() - 2));
                  } else if (i == panelNumber) {
                    makeEdges(vWidthList.get(vWidthList.size() - 1), vHeightList.get(vHeightList.size() - 1));
                  }

                }

              }
            } else if (prattTrussRadioButton.isSelected()) {

              for (int i = 0; i <= (panelNumber); i++) {

                finalPointCoords = new IPoint3d((v1.getCoords().getX() + panelWidth * i), v1.getCoords().getY(),
                    v1.getCoords().getZ());
                Vertex vWidth = makeVertex(finalPointCoords);
                vWidthList.add(vWidth);

                if (i > 0) {
                  makeEdges(vWidthList.get(vWidthList.size() - 2), vWidth);
                  if (i < panelNumber) {
                    IPoint3d pointHeight = new IPoint3d(vWidth.getCoords().getX(),
                        (vWidth.getCoords().getY() + panelHeight), vWidth.getCoords().getZ());
                    Vertex vHeight = makeVertex(pointHeight);
                    vHeightList.add(vHeight);
                    makeEdges(vWidth, vHeight);
                    if (vHeightList.size() > 1) {
                      makeEdges(vHeightList.get(vHeightList.size() - 2), vHeight);
                    }
                  }

                  if (i == 1 || (i > ((panelNumber / 2) + 0.5) && i < panelNumber)) {
                    makeEdges(vWidthList.get(vWidthList.size() - 2), vHeightList.get(vHeightList.size() - 1));
                  } else if (i <= (panelNumber / 2)) {
                    makeEdges(vWidthList.get(vWidthList.size() - 1), vHeightList.get(vHeightList.size() - 2));
                  } else if (i == ((panelNumber / 2) + 0.5)) {
                    makeEdges(vWidthList.get(vWidthList.size() - 2), vHeightList.get(vHeightList.size() - 1));
                    makeEdges(vWidthList.get(vWidthList.size() - 1), vHeightList.get(vHeightList.size() - 2));
                  } else if (i == panelNumber) {
                    makeEdges(vWidthList.get(vWidthList.size() - 1), vHeightList.get(vHeightList.size() - 1));
                  }

                }

              }
            } else if (warrenTrussRadioButton.isSelected()) {

              int modCount = 0;
              for (int i = 0; i <= (panelNumber); i++) {

                finalPointCoords = new IPoint3d((v1.getCoords().getX() + panelWidth * i), v1.getCoords().getY(),
                    v1.getCoords().getZ());
                Vertex vWidth = makeVertex(finalPointCoords);
                vWidthList.add(vWidth);

                if (i > 0) {
                  makeEdges(vWidthList.get(vWidthList.size() - 2), vWidth);
                  if (i < panelNumber) {
                    IPoint3d pointHeight = new IPoint3d(vWidth.getCoords().getX(),
                        (vWidth.getCoords().getY() + panelHeight), vWidth.getCoords().getZ());
                    Vertex vHeight = makeVertex(pointHeight);
                    vHeightList.add(vHeight);
                    makeEdges(vWidth, vHeight);
                    if (vHeightList.size() > 1) {
                      makeEdges(vHeightList.get(vHeightList.size() - 2), vHeight);
                    }
                  }

                  if (i != panelNumber) {
                    // Warren
                    if (modCount == 0) {
                      makeEdges(vWidthList.get(vWidthList.size() - 2), vHeightList.get(vHeightList.size() - 1));
                      modCount = 1;
                    } else if (modCount == 1) {
                      makeEdges(vWidth, vHeightList.get(vHeightList.size() - 2));
                      modCount = 0;
                    }
                  } else if (i == panelNumber) {
                    makeEdges(vWidth, vHeightList.get(vHeightList.size() - 1));
                  }
                }

              }

            }
          } else if (triangShappedCheckBox.isSelected()) {
            if (howeTrussRadioButton.isSelected()) {

              for (int i = 0; i <= (panelNumber); i++) {

                finalPointCoords = new IPoint3d((v1.getCoords().getX() + panelWidth * i), v1.getCoords().getY(),
                    v1.getCoords().getZ());
                Vertex vWidth = makeVertex(finalPointCoords);
                vWidthList.add(vWidth);

                if (i > 0) {
                  makeEdges(vWidthList.get(vWidthList.size() - 2), vWidth);
                  if (i < panelNumber) {

                    Vertex vHeight;
                    if (i <= panelNumber / 2) {
                      IPoint3d pointHeight = new IPoint3d(vWidth.getCoords().getX(),
                          (vWidth.getCoords().getY() + (2 * panelHeight * i / panelNumber)), vWidth.getCoords().getZ());
                      vHeight = makeVertex(pointHeight);
                    } else {
                      IPoint3d pointHeight = new IPoint3d(vWidth.getCoords().getX(),
                          (vWidth.getCoords().getY() + (2 * panelHeight * (panelNumber - i) / panelNumber)),
                          vWidth.getCoords().getZ());
                      vHeight = makeVertex(pointHeight);
                    }

                    vHeightList.add(vHeight);
                    makeEdges(vWidth, vHeight);
                    if (vHeightList.size() > 1) {
                      makeEdges(vHeightList.get(vHeightList.size() - 2), vHeight);
                    }
                  }

                  if (i == 1) {
                    makeEdges(vWidthList.get(vWidthList.size() - 2), vHeightList.get(vHeightList.size() - 1));
                  } else if ((i > ((panelNumber / 2) + 0.5) && i < panelNumber)) {

                    makeEdges(vWidthList.get(vWidthList.size() - 1), vHeightList.get(vHeightList.size() - 2));
                  } else if (i <= (panelNumber / 2)) {

                    makeEdges(vWidthList.get(vWidthList.size() - 2), vHeightList.get(vHeightList.size() - 1));
                  } else if (i == ((panelNumber / 2) + 0.5)) {
                    makeEdges(vWidthList.get(vWidthList.size() - 2), vHeightList.get(vHeightList.size() - 1));
                    makeEdges(vWidthList.get(vWidthList.size() - 1), vHeightList.get(vHeightList.size() - 2));
                  } else if (i == panelNumber) {
                    makeEdges(vWidthList.get(vWidthList.size() - 1), vHeightList.get(vHeightList.size() - 1));
                  }

                }

              }
            } else if (prattTrussRadioButton.isSelected()) {

              for (int i = 0; i <= (panelNumber); i++) {

                finalPointCoords = new IPoint3d((v1.getCoords().getX() + panelWidth * i), v1.getCoords().getY(),
                    v1.getCoords().getZ());
                Vertex vWidth = makeVertex(finalPointCoords);
                vWidthList.add(vWidth);

                if (i > 0) {
                  makeEdges(vWidthList.get(vWidthList.size() - 2), vWidth);
                  if (i < panelNumber) {

                    Vertex vHeight;
                    if (i <= panelNumber / 2) {
                      IPoint3d pointHeight = new IPoint3d(vWidth.getCoords().getX(),
                          (vWidth.getCoords().getY() + (2 * panelHeight * i / panelNumber)), vWidth.getCoords().getZ());
                      vHeight = makeVertex(pointHeight);
                    } else {
                      IPoint3d pointHeight = new IPoint3d(vWidth.getCoords().getX(),
                          (vWidth.getCoords().getY() + (2 * panelHeight * (panelNumber - i) / panelNumber)),
                          vWidth.getCoords().getZ());
                      vHeight = makeVertex(pointHeight);
                    }
                    vHeightList.add(vHeight);
                    makeEdges(vWidth, vHeight);
                    if (vHeightList.size() > 1) {
                      makeEdges(vHeightList.get(vHeightList.size() - 2), vHeight);
                    }
                  }

                  if (i == 1 || (i > ((panelNumber / 2) + 0.5) && i < panelNumber)) {
                    makeEdges(vWidthList.get(vWidthList.size() - 2), vHeightList.get(vHeightList.size() - 1));
                  } else if (i <= (panelNumber / 2)) {
                    makeEdges(vWidthList.get(vWidthList.size() - 1), vHeightList.get(vHeightList.size() - 2));
                  } else if (i == ((panelNumber / 2) + 0.5)) {
                    makeEdges(vWidthList.get(vWidthList.size() - 2), vHeightList.get(vHeightList.size() - 1));
                    makeEdges(vWidthList.get(vWidthList.size() - 1), vHeightList.get(vHeightList.size() - 2));
                  } else if (i == panelNumber) {
                    makeEdges(vWidthList.get(vWidthList.size() - 1), vHeightList.get(vHeightList.size() - 1));
                  }

                }

              }
            } else if (warrenTrussRadioButton.isSelected()) {

              int modCount = 0;
              for (int i = 0; i <= (panelNumber); i++) {

                finalPointCoords = new IPoint3d((v1.getCoords().getX() + panelWidth * i), v1.getCoords().getY(),
                    v1.getCoords().getZ());
                Vertex vWidth = makeVertex(finalPointCoords);
                vWidthList.add(vWidth);

                if (i > 0) {
                  makeEdges(vWidthList.get(vWidthList.size() - 2), vWidth);
                  if (i < panelNumber) {
                    Vertex vHeight;
                    if (i <= panelNumber / 2) {
                      IPoint3d pointHeight = new IPoint3d(vWidth.getCoords().getX(),
                          (vWidth.getCoords().getY() + (2 * panelHeight * i / panelNumber)), vWidth.getCoords().getZ());
                      vHeight = makeVertex(pointHeight);
                    } else {
                      IPoint3d pointHeight = new IPoint3d(vWidth.getCoords().getX(),
                          (vWidth.getCoords().getY() + (2 * panelHeight * (panelNumber - i) / panelNumber)),
                          vWidth.getCoords().getZ());
                      vHeight = makeVertex(pointHeight);
                    }

                    vHeightList.add(vHeight);
                    makeEdges(vWidth, vHeight);
                    if (vHeightList.size() > 1) {
                      makeEdges(vHeightList.get(vHeightList.size() - 2), vHeight);
                    }
                  }

                  if (i != panelNumber) {
                    // Warren
                    if (modCount == 0) {
                      makeEdges(vWidthList.get(vWidthList.size() - 2), vHeightList.get(vHeightList.size() - 1));
                      modCount = 1;
                    } else if (modCount == 1) {
                      makeEdges(vWidth, vHeightList.get(vHeightList.size() - 2));
                      modCount = 0;
                    }
                  } else if (i == panelNumber) {
                    makeEdges(vWidth, vHeightList.get(vHeightList.size() - 1));
                  }
                }

              }

            }

          }

        }

        if (!owner) {
          cmdExtents.execute();
        }
        accepted = true;
        if (copy3DCheckBox.isSelected()) {
          eVertex.addAll(getvWidthList());
          eVertex.addAll(vHeightList);
          controller.setSelectedVerticesList(eVertex);
          controller.setSelectedEdgesList(eList);
          cmdOffSet.execute();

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

    triangShappedCheckBox = new JCheckBox();
    triangShappedCheckBox.setText(bundle.getString("dlgTrussGen_msg8"));
    triangShappedCheckBox.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(triangShappedCheckBox);
    triangShappedCheckBox.setBounds(10, 200, 100, 25);
    triangShappedCheckBox.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (triangShappedCheckBox.isSelected()) {
          retangShappedCheckBox.setSelected(false);
        }
        if (!triangShappedCheckBox.isSelected()) {
          retangShappedCheckBox.setSelected(true);
        }
      }
    });

    retangShappedCheckBox = new JCheckBox();
    retangShappedCheckBox.setText(bundle.getString("dlgTrussGen_msg9"));
    retangShappedCheckBox.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(retangShappedCheckBox);
    retangShappedCheckBox.setBounds(110, 200, 100, 25);
    retangShappedCheckBox.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (retangShappedCheckBox.isSelected()) {
          triangShappedCheckBox.setSelected(false);
        }
        if (!retangShappedCheckBox.isSelected()) {
          triangShappedCheckBox.setSelected(true);
        }
      }
    });

    copy3DCheckBox = new JCheckBox();
    copy3DCheckBox.setText("Copy 3D...");
    copy3DCheckBox.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(copy3DCheckBox);
    copy3DCheckBox.setBounds(210, 200, 100, 25);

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
    newBasePointRadioButton
        .setText("Create New Vertex"/*
                                     * bundle.getString( "dlgCreateNew")
                                     */);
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

    // Howe Truss
    howeTrussRadioButton = new JRadioButton();
    howeTrussRadioButton.setText(bundle.getString("dlgTrussGen_msg10"));
    howeTrussRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    howeTrussRadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    howeTrussRadioButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (howeTrussRadioButton.isSelected()) {
          prattTrussRadioButton.setSelected(false);
          warrenTrussRadioButton.setSelected(false);
          labelPanelNumber.setEnabled(true);
          fieldPanelNumber.setEnabled(true);
          labelPanelWidth.setEnabled(true);
          fieldPanelWidth.setEnabled(true);
          labelPanelHeight.setEnabled(true);
          fieldPanelHeight.setEnabled(true);

        } else if (!prattTrussRadioButton.isSelected()) {
          howeTrussRadioButton.setSelected(true);
        }
      }
    });
    howeTrussRadioButton.setMargin(new Insets(0, 0, 0, 0));
    getContentPane().add(howeTrussRadioButton);
    howeTrussRadioButton.setBounds(10, 5, 110, 20);

    // Pratt Truss
    prattTrussRadioButton = new JRadioButton();
    prattTrussRadioButton.setText(bundle.getString("dlgTrussGen_msg11"));
    prattTrussRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    prattTrussRadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    prattTrussRadioButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (prattTrussRadioButton.isSelected()) {
          howeTrussRadioButton.setSelected(false);
          warrenTrussRadioButton.setSelected(false);
          labelPanelNumber.setEnabled(true);
          fieldPanelNumber.setEnabled(true);
          labelPanelWidth.setEnabled(true);
          fieldPanelWidth.setEnabled(true);
          labelPanelHeight.setEnabled(true);
          fieldPanelHeight.setEnabled(true);

        } else if (!howeTrussRadioButton.isSelected()) {
          prattTrussRadioButton.setSelected(true);
        }
      }
    });
    prattTrussRadioButton.setMargin(new Insets(0, 0, 0, 0));
    getContentPane().add(prattTrussRadioButton);
    prattTrussRadioButton.setBounds(125, 5, 110, 20);

    // Warren Truss
    warrenTrussRadioButton = new JRadioButton();
    warrenTrussRadioButton.setText(bundle.getString("dlgTrussGen_msg5"));
    warrenTrussRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    warrenTrussRadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    warrenTrussRadioButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (warrenTrussRadioButton.isSelected()) {
          prattTrussRadioButton.setSelected(false);
          howeTrussRadioButton.setSelected(false);
          labelPanelNumber.setEnabled(true);
          fieldPanelNumber.setEnabled(true);
          labelPanelWidth.setEnabled(true);
          fieldPanelWidth.setEnabled(true);
          labelPanelHeight.setEnabled(true);
          fieldPanelHeight.setEnabled(true);

        } else if (!warrenTrussRadioButton.isSelected()) {
          howeTrussRadioButton.setSelected(true);
        }
      }
    });
    warrenTrussRadioButton.setMargin(new Insets(0, 0, 0, 0));
    getContentPane().add(warrenTrussRadioButton);
    warrenTrussRadioButton.setBounds(235, 5, 110, 20);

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

    howeTrussRadioButton.setSelected(true);
    labelPanelNumber.setEnabled(true);
    fieldPanelNumber.setEnabled(true);
    labelPanelWidth.setEnabled(true);
    fieldPanelWidth.setEnabled(true);
    labelPanelHeight.setEnabled(true);
    fieldPanelHeight.setEnabled(true);

    prattTrussRadioButton.setSelected(false);
    warrenTrussRadioButton.setSelected(false);
    triangShappedCheckBox.setSelected(true);
    retangShappedCheckBox.setSelected(false);
    copy3DCheckBox.setSelected(false);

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
   * @return vertex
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
    fieldPanelNumber.setText("0");
    fieldPanelWidth.setText("0.0");
    fieldPanelHeight.setText("0.0");

    fieldBasePointCoordX.repaint();
    fieldBasePointCoordY.repaint();
    fieldBasePointCoordZ.repaint();
    fieldBasePointID.repaint();
    fieldPanelNumber.repaint();
    fieldPanelWidth.repaint();
    fieldPanelHeight.repaint();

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
    vWidthList = new ArrayList<Vertex>();
    vHeightList = new ArrayList<Vertex>();

    eList = new ArrayList<Edge>();
  }

  /**
   * @return true or false.
   */
  public boolean isAccepted() {
    return accepted;
  }

  /**
   * @return array.
   */
  public ArrayList<Vertex> getvWidthList() {
    return vWidthList;
  }

  /**
   * @param vWidthList array.
   */
  public void setvWidthList(ArrayList<Vertex> vWidthList) {
    this.vWidthList = vWidthList;
  }

}
