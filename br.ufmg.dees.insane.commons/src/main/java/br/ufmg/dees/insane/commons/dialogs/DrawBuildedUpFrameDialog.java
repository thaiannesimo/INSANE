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
import br.ufmg.dees.insane.commons.view.InsaneInternalInterface;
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
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

/**
 * DrawBuildedUpFrameDialog - Dialog to create a Frame.
 * 
 * @author Silveira, Marco Tulio
 * @since 15 February 2011
 */

public class DrawBuildedUpFrameDialog extends JDialog implements ActionListener {

  private static final long serialVersionUID = 1L;
  // labels
  private JLabel labelBasePointID;
  private JLabel labelBasePointCoordX;
  private JLabel labelBasePointCoordY;
  private JLabel labelBasePointCoordZ;
  private JLabel labelFrameColumns;
  private JLabel labelFrameLevels;
  private JLabel labelFrameZPlanes;
  private JLabel labelFrameWidth;
  private JLabel labelFrameHeight;
  private JLabel labelFrameDeep;

  // fields
  private DecimalField fieldBasePointID;
  private DecimalField fieldBasePointCoordX;
  private DecimalField fieldBasePointCoordY;
  private DecimalField fieldBasePointCoordZ;
  private DecimalField fieldFrameColumns;
  private DecimalField fieldFrameLevels;
  private DecimalField fieldFrameZPlanes;
  private DecimalField fieldFrameWidth;
  private DecimalField fieldFrameHeight;
  private DecimalField fieldFrameDeep;

  // buttons
  private JButton okButton;
  private JButton closeButton;

  // radio buttons
  private JRadioButton existingBasePointRadioButton;
  private JRadioButton newBasePointRadioButton;
  private JRadioButton planeFrameRadioButton;
  private JRadioButton spaceFrameRadioButton;

  // panels
  private JPanel panelBasePoint;
  private JPanel panelFrame;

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
  private ArrayList<Vertex> vLevelList = new ArrayList<Vertex>();
  private ArrayList<Vertex> vColumnList = new ArrayList<Vertex>();
  private ArrayList<Vertex> vDeepList = new ArrayList<Vertex>();
  private ArrayList<Edge> eList = new ArrayList<Edge>();

  /**
   * The Constructor method for this class.
   * 
   * @param parent the parent
   * @param modal the modal
   */
  public DrawBuildedUpFrameDialog(InternalInterface parent, boolean modal) {
    super(parent.getOwner(), modal);
    this.intFrame = parent;
    this.frame = (InsaneInterface) intFrame.getOwner();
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
  public DrawBuildedUpFrameDialog(InsaneInterface parent, boolean modal) {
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
    this.setTitle(bundle.getString("dlgFrameGen_msg1"));
    this.setLocationRelativeTo(this.frame);
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    getContentPane().setLayout(null);

    // panel Base Point
    panelBasePoint = new JPanel();
    panelBasePoint.setLayout(null);
    panelBasePoint.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgFrameGen_msg9"),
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

    // panel Frame
    panelFrame = new JPanel();
    panelFrame.setLayout(null);
    panelFrame.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgFrameGen_msg8"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelFrame.setBounds(150, 30, 180, 180);
    getContentPane().add(panelFrame);

    // label Frame Columns
    labelFrameColumns = new JLabel();
    labelFrameColumns.setText(bundle.getString("dlgFrameGen_msg2"));
    labelFrameColumns.setFont(new Font("Arial", Font.PLAIN, 11));
    panelFrame.add(labelFrameColumns);
    labelFrameColumns.setBounds(10, 18, 110, 25);

    // field Frame Columns
    fieldFrameColumns = new DecimalField();
    fieldFrameColumns.setText("0");
    fieldFrameColumns.setFont(new Font("Arial", Font.PLAIN, 11));
    panelFrame.add(fieldFrameColumns);
    fieldFrameColumns.setBounds(120, 18, 50, 25);

    // label Frame Levels
    labelFrameLevels = new JLabel();
    labelFrameLevels.setText(bundle.getString("dlgFrameGen_msg3"));
    labelFrameLevels.setFont(new Font("Arial", Font.PLAIN, 11));
    panelFrame.add(labelFrameLevels);
    labelFrameLevels.setBounds(10, 43, 110, 25);

    // field Frame Levels
    fieldFrameLevels = new DecimalField();
    fieldFrameLevels.setText("0");
    fieldFrameLevels.setFont(new Font("Arial", Font.PLAIN, 11));
    panelFrame.add(fieldFrameLevels);
    fieldFrameLevels.setBounds(120, 43, 50, 25);

    // label Frame Z Planes
    labelFrameZPlanes = new JLabel();
    labelFrameZPlanes.setText(bundle.getString("dlgFrameGen_msg4"));
    labelFrameZPlanes.setFont(new Font("Arial", Font.PLAIN, 11));
    panelFrame.add(labelFrameZPlanes);
    labelFrameZPlanes.setBounds(10, 68, 110, 25);

    // Field Frame Z Planes
    fieldFrameZPlanes = new DecimalField();
    fieldFrameZPlanes.setText("0");
    fieldFrameZPlanes.setFont(new Font("Arial", Font.PLAIN, 11));
    panelFrame.add(fieldFrameZPlanes);
    fieldFrameZPlanes.setBounds(120, 68, 50, 25);

    // label Width
    labelFrameWidth = new JLabel();
    labelFrameWidth.setText(bundle.getString("dlgFrameGen_msg5"));
    labelFrameWidth.setFont(new Font("Arial", Font.PLAIN, 11));
    panelFrame.add(labelFrameWidth);
    labelFrameWidth.setBounds(10, 93, 65, 25);

    // field Width
    fieldFrameWidth = new DecimalField();
    fieldFrameWidth.setText("0.0");
    fieldFrameWidth.setFont(new Font("Arial", Font.PLAIN, 11));
    panelFrame.add(fieldFrameWidth);
    fieldFrameWidth.setBounds(80, 93, 50, 25);

    // label Height
    labelFrameHeight = new JLabel();
    labelFrameHeight.setText(bundle.getString("dlgFrameGen_msg6"));
    labelFrameHeight.setFont(new Font("Arial", Font.PLAIN, 11));
    panelFrame.add(labelFrameHeight);
    labelFrameHeight.setBounds(10, 118, 65, 25);

    // field Height
    fieldFrameHeight = new DecimalField();
    fieldFrameHeight.setText("0.0");
    fieldFrameHeight.setFont(new Font("Arial", Font.PLAIN, 11));
    panelFrame.add(fieldFrameHeight);
    fieldFrameHeight.setBounds(80, 118, 50, 25);

    // label Deep
    labelFrameDeep = new JLabel();
    labelFrameDeep.setText(bundle.getString("dlgFrameGen_msg7"));
    labelFrameDeep.setFont(new Font("Arial", Font.PLAIN, 11));
    panelFrame.add(labelFrameDeep);
    labelFrameDeep.setBounds(10, 143, 65, 25);

    // field Deep
    fieldFrameDeep = new DecimalField();
    fieldFrameDeep.setText("0.0");
    fieldFrameDeep.setFont(new Font("Arial", Font.PLAIN, 11));
    panelFrame.add(fieldFrameDeep);
    fieldFrameDeep.setBounds(80, 143, 50, 25);

    // ok button
    okButton = new JButton();
    okButton.setText("OK");
    okButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(okButton);
    okButton.setBounds(45, 230, 80, 25);
    okButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        createFrame();
        ((InsaneInternalInterface) intFrame).setModel(dataStructure);
        frame.addInternalFrame(intFrame);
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

    // use existing vertex 1 radio button
    existingBasePointRadioButton = new JRadioButton();
    existingBasePointRadioButton.setText("Use Existing Vertex");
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

    // Create Plane Frame
    planeFrameRadioButton = new JRadioButton();
    planeFrameRadioButton.setText(bundle.getString("dlgFrameGen_msg10"));
    planeFrameRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    planeFrameRadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    planeFrameRadioButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (planeFrameRadioButton.isSelected()) {
          spaceFrameRadioButton.setSelected(false);
          labelFrameColumns.setEnabled(true);
          fieldFrameColumns.setEnabled(true);
          labelFrameLevels.setEnabled(true);
          fieldFrameLevels.setEnabled(true);
          labelFrameWidth.setEnabled(true);
          fieldFrameWidth.setEnabled(true);
          labelFrameHeight.setEnabled(true);
          fieldFrameHeight.setEnabled(true);
          labelFrameZPlanes.setEnabled(false);
          fieldFrameZPlanes.setEnabled(false);
          labelFrameDeep.setEnabled(false);
          fieldFrameDeep.setEnabled(false);
        } else if (!spaceFrameRadioButton.isSelected()) {
          planeFrameRadioButton.setSelected(true);
        }
      }
    });
    planeFrameRadioButton.setMargin(new Insets(0, 0, 0, 0));
    getContentPane().add(planeFrameRadioButton);
    planeFrameRadioButton.setBounds(50, 5, 120, 20);

    // Create Space Frame
    spaceFrameRadioButton = new JRadioButton();
    spaceFrameRadioButton.setText(bundle.getString("dlgFrameGen_msg11"));
    spaceFrameRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    spaceFrameRadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    spaceFrameRadioButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (spaceFrameRadioButton.isSelected()) {
          planeFrameRadioButton.setSelected(false);
          labelFrameColumns.setEnabled(true);
          fieldFrameColumns.setEnabled(true);
          labelFrameLevels.setEnabled(true);
          fieldFrameLevels.setEnabled(true);
          labelFrameWidth.setEnabled(true);
          fieldFrameWidth.setEnabled(true);
          labelFrameHeight.setEnabled(true);
          fieldFrameHeight.setEnabled(true);
          labelFrameZPlanes.setEnabled(true);
          fieldFrameZPlanes.setEnabled(true);
          labelFrameDeep.setEnabled(true);
          fieldFrameDeep.setEnabled(true);
        } else if (!planeFrameRadioButton.isSelected()) {
          spaceFrameRadioButton.setSelected(true);
        }
      }
    });
    spaceFrameRadioButton.setMargin(new Insets(0, 0, 0, 0));
    getContentPane().add(spaceFrameRadioButton);
    spaceFrameRadioButton.setBounds(195, 5, 120, 20);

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
      panelBasePoint.setVisible(true);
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

    planeFrameRadioButton.setSelected(true);
    labelFrameColumns.setEnabled(true);
    fieldFrameColumns.setEnabled(true);
    labelFrameLevels.setEnabled(true);
    fieldFrameLevels.setEnabled(true);
    labelFrameWidth.setEnabled(true);
    fieldFrameWidth.setEnabled(true);
    labelFrameHeight.setEnabled(true);
    fieldFrameHeight.setEnabled(true);

    spaceFrameRadioButton.setSelected(false);
    labelFrameZPlanes.setEnabled(false);
    fieldFrameZPlanes.setEnabled(false);
    labelFrameDeep.setEnabled(false);
    fieldFrameDeep.setEnabled(false);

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
   * Create frame.
   */
  public void createFrame() {

    double frameColumns = Double.parseDouble(fieldFrameColumns.getText());
    double frameLevels = Double.parseDouble(fieldFrameLevels.getText());
    double frameZPlanes = Double.parseDouble(fieldFrameZPlanes.getText());
    double frameWidth = Double.parseDouble(fieldFrameWidth.getText());
    double frameHeight = Double.parseDouble(fieldFrameHeight.getText());
    double frameDeep = Double.parseDouble(fieldFrameDeep.getText());

    if (existingBasePointRadioButton.isSelected()) {

      v1 = null;
      basePointID = fieldBasePointID.getText().trim();
      v1 = dataStructure.getVertex(basePointID);
      v1.getCoords();

      if (planeFrameRadioButton.isSelected()) {
        if (frameLevels != 0) {
          for (int i = 0; i <= frameColumns; i++) {

            finalPointCoords = new IPoint3d((v1.getCoords().getX() + frameWidth * i), v1.getCoords().getY(),
                v1.getCoords().getZ());
            Vertex vLevel = makeVertex(finalPointCoords);

            vLevelList.add(vLevel);
            for (int j = 1; j <= frameLevels; j++) {
              IPoint3d pointColumn = new IPoint3d((vLevel.getCoords().getX()),
                  (vLevel.getCoords().getY() + frameHeight * j), vLevel.getCoords().getZ());

              Vertex vColumn = makeVertex(pointColumn);
              vColumnList.add(vColumn);

              if (j == 1) {
                makeEdges(vLevel, vColumn);
              } else {
                makeEdges(vColumnList.get(vColumnList.size() - 2), vColumn);
              }

              if (i > 0) {
                makeEdges(vColumnList.get((int) (vColumnList.size() - (frameLevels + 1))), vColumn);
              }

            }

          }

        }
      } else if (spaceFrameRadioButton.isSelected()) {
        if (frameLevels != 0) {
          for (int i = 0; i <= frameColumns; i++) {

            for (int j = 0; j <= frameLevels; j++) {

              if (j == 0) {
                finalPointCoords = new IPoint3d((v1.getCoords().getX() + frameWidth * i), v1.getCoords().getY(),
                    v1.getCoords().getZ());
                Vertex vLevel = makeVertex(finalPointCoords);

                vLevelList.add(vLevel);

              } else {

                Vertex vLevelIndex = (vLevelList.get(vLevelList.size() - 1));

                IPoint3d pointColumn = new IPoint3d((vLevelIndex.getCoords().getX()),
                    (vLevelIndex.getCoords().getY() + frameHeight * j), vLevelIndex.getCoords().getZ());

                Vertex vColumn = makeVertex(pointColumn);
                vColumnList.add(vColumn);

                if (j == 1) {
                  makeEdges(vLevelIndex, vColumn);
                } else {
                  makeEdges(vColumnList.get(vColumnList.size() - 2), vColumn);
                }

                if (i > 0) {
                  makeEdges(vColumnList.get((int) (vColumnList.size() - (frameLevels + 1))), vColumn);
                }
              }
              for (int k = 1; k <= frameZPlanes; k++) {
                if (j == 0) {
                  Vertex vLevelIndex = (vLevelList.get(vLevelList.size() - 1));
                  IPoint3d pointZPlane = new IPoint3d((vLevelIndex.getCoords().getX()),
                      (vLevelIndex.getCoords().getY()), (vLevelIndex.getCoords().getZ() + frameDeep * k));

                  Vertex vZPlane = makeVertex(pointZPlane);
                  vDeepList.add(vZPlane);
                } else if (j > 0) {
                  Vertex vColumnIndex = (vColumnList.get(vColumnList.size() - 1));
                  IPoint3d pointZPlane = new IPoint3d((vColumnIndex.getCoords().getX()),
                      (vColumnIndex.getCoords().getY()), (vColumnIndex.getCoords().getZ() + frameDeep * k));

                  Vertex vZPlane = makeVertex(pointZPlane);
                  vDeepList.add(vZPlane);

                  if (k == 1) {
                    makeEdges(vColumnIndex, vZPlane);
                    makeEdges(vDeepList.get((int) (vDeepList.size() - (frameZPlanes + 1))), vZPlane);
                  } else {
                    makeEdges(vDeepList.get(vDeepList.size() - 2), vZPlane);
                    makeEdges(vDeepList.get((int) (vDeepList.size() - (frameZPlanes + 1))), vZPlane);
                  }

                  if (i > 0) {
                    makeEdges(
                        vDeepList.get((int) (vDeepList.size() - ((frameZPlanes * frameLevels) + frameZPlanes + 1))),
                        vZPlane);
                  }

                }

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

      if (planeFrameRadioButton.isSelected()) {
        if (frameLevels != 0) {
          for (int i = 0; i <= frameColumns; i++) {

            finalPointCoords = new IPoint3d((v1.getCoords().getX() + frameWidth * i), v1.getCoords().getY(),
                v1.getCoords().getZ());
            Vertex vLevel = makeVertex(finalPointCoords);

            vLevelList.add(vLevel);
            for (int j = 1; j <= frameLevels; j++) {
              IPoint3d pointColumn = new IPoint3d((vLevel.getCoords().getX()),
                  (vLevel.getCoords().getY() + frameHeight * j), vLevel.getCoords().getZ());

              Vertex vColumn = makeVertex(pointColumn);
              vColumnList.add(vColumn);

              if (j == 1) {
                makeEdges(vLevel, vColumn);
              } else {
                makeEdges(vColumnList.get(vColumnList.size() - 2), vColumn);
              }

              if (i > 0) {
                makeEdges(vColumnList.get((int) (vColumnList.size() - (frameLevels + 1))), vColumn);
              }
            }
          }

        } else {

        }

      } else if (spaceFrameRadioButton.isSelected()) {

        if (frameLevels != 0) {
          for (int i = 0; i <= frameColumns; i++) {

            for (int j = 0; j <= frameLevels; j++) {

              if (j == 0) {
                finalPointCoords = new IPoint3d((v1.getCoords().getX() + frameWidth * i), v1.getCoords().getY(),
                    v1.getCoords().getZ());
                Vertex vLevel = makeVertex(finalPointCoords);

                vLevelList.add(vLevel);

              } else {

                Vertex vLevelIndex = (vLevelList.get(vLevelList.size() - 1));

                IPoint3d pointColumn = new IPoint3d((vLevelIndex.getCoords().getX()),
                    (vLevelIndex.getCoords().getY() + frameHeight * j), vLevelIndex.getCoords().getZ());

                Vertex vColumn = makeVertex(pointColumn);
                vColumnList.add(vColumn);

                if (j == 1) {
                  makeEdges(vLevelIndex, vColumn);
                } else {
                  makeEdges(vColumnList.get(vColumnList.size() - 2), vColumn);
                }

                if (i > 0) {
                  makeEdges(vColumnList.get((int) (vColumnList.size() - (frameLevels + 1))), vColumn);
                }
              }
              for (int k = 1; k <= frameZPlanes; k++) {
                if (j == 0) {
                  Vertex vLevelIndex = (vLevelList.get(vLevelList.size() - 1));
                  IPoint3d pointZPlane = new IPoint3d((vLevelIndex.getCoords().getX()),
                      (vLevelIndex.getCoords().getY()), (vLevelIndex.getCoords().getZ() + frameDeep * k));

                  Vertex vZPlane = makeVertex(pointZPlane);
                  vDeepList.add(vZPlane);
                } else if (j > 0) {
                  Vertex vColumnIndex = (vColumnList.get(vColumnList.size() - 1));
                  IPoint3d pointZPlane = new IPoint3d((vColumnIndex.getCoords().getX()),
                      (vColumnIndex.getCoords().getY()), (vColumnIndex.getCoords().getZ() + frameDeep * k));

                  Vertex vZPlane = makeVertex(pointZPlane);
                  vDeepList.add(vZPlane);

                  if (k == 1) {
                    makeEdges(vColumnIndex, vZPlane);
                    makeEdges(vDeepList.get((int) (vDeepList.size() - (frameZPlanes + 1))), vZPlane);
                  } else {
                    makeEdges(vDeepList.get(vDeepList.size() - 2), vZPlane);
                    makeEdges(vDeepList.get((int) (vDeepList.size() - (frameZPlanes + 1))), vZPlane);
                  }

                  if (i > 0) {
                    makeEdges(
                        vDeepList.get((int) (vDeepList.size() - ((frameZPlanes * frameLevels) + frameZPlanes + 1))),
                        vZPlane);
                  }

                }

              }

            }

          }

        }

      }

    }

    accepted = true;
    clearAll();
    repaintAll();
    if (!owner) {
      cmdExtents.execute();
    }
    dispose();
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
    fieldFrameLevels.setText("0");
    fieldFrameColumns.setText("0");
    fieldFrameZPlanes.setText("0");
    fieldFrameWidth.setText("0.0");
    fieldFrameHeight.setText("0.0");
    fieldFrameDeep.setText("0.0");

    fieldBasePointCoordX.repaint();
    fieldBasePointCoordY.repaint();
    fieldBasePointCoordZ.repaint();
    fieldBasePointID.repaint();
    fieldFrameLevels.repaint();
    fieldFrameColumns.repaint();
    fieldFrameZPlanes.repaint();
    fieldFrameWidth.repaint();
    fieldFrameHeight.repaint();
    fieldFrameDeep.repaint();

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
    vLevelList = new ArrayList<Vertex>();
    vColumnList = new ArrayList<Vertex>();
    vDeepList = new ArrayList<Vertex>();
    eList = new ArrayList<Edge>();
  }

  /**
   * @return true or false.
   */
  public boolean isAccepted() {
    return accepted;
  }

  /**
   * @return intFrame.
   */
  public InternalInterface getIntFrame() {
    return intFrame;
  }

  /**
   * @param intFrame intFrame.
   */
  public void setIntFrame(InternalInterface intFrame) {
    this.intFrame = intFrame;
  }

}
