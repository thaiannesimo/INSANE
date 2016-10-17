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
 * DrawBuildedUpBeamDialog - Dialog to create a Beam.
 * 
 * @author Silveira, Marco Tulio
 * @since 15 February 2011
 */
public class DrawBuildedUpBeamDialog extends JDialog implements ActionListener {

  private static final long serialVersionUID = 1L;
  // labels
  private JLabel labelBasePointID;
  private JLabel labelBasePointCoordX;
  private JLabel labelBasePointCoordY;
  private JLabel labelBasePointCoordZ;
  private JLabel labelBeamLenght;
  private JLabel labelBeamDifferentLenght;
  private JLabel labelBeamOpeningsNumber;

  // fields
  private DecimalField fieldBasePointID;
  private DecimalField fieldBasePointCoordX;
  private DecimalField fieldBasePointCoordY;
  private DecimalField fieldBasePointCoordZ;
  private DecimalField fieldBeamLenght;
  private DecimalField fieldBeamDifferentLenght;
  private DecimalField fieldBeamOpeningsNumber;

  // buttons
  private JButton okButton;
  private JButton closeButton;
  private JButton resetButton;

  // radio buttons
  private JRadioButton existingBasePointRadioButton;
  private JRadioButton newBasePointRadioButton;
  private JRadioButton equalOpeningsRadioButton;
  private JRadioButton differentOpeningsRadioButton;

  // panels
  private JPanel panelBasePoint;
  private JPanel panelLenght;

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
  private Vertex v2;

  private int modCounter;

  /**
   * The Constructor method for this class.
   * 
   * @param parent the parent
   * @param modal the modal
   */
  public DrawBuildedUpBeamDialog(InternalInterface parent, boolean modal) {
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
  public DrawBuildedUpBeamDialog(InsaneInterface parent, boolean modal) {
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

    Dimension dim = new Dimension(305, 238);
    this.setSize(dim);
    this.setPreferredSize(dim);
    this.setMaximumSize(dim);
    this.setMinimumSize(dim);

    this.setResizable(false);
    this.setTitle(bundle.getString("dlgBeamGen_msg1"));
    this.setLocationRelativeTo(this.intFrame.getOwner());
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    getContentPane().setLayout(null);

    // panel Base Point
    panelBasePoint = new JPanel();
    panelBasePoint.setLayout(null);
    panelBasePoint.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgBeamGen_msg2"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelBasePoint.setBounds(5, 5, 140, 170);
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

    // panel Length
    panelLenght = new JPanel();
    panelLenght.setLayout(null);
    panelLenght.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgBeamGen_msg7"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelLenght.setBounds(150, 5, 140, 170);
    getContentPane().add(panelLenght);

    // label Length
    labelBeamLenght = new JLabel();
    labelBeamLenght.setText(bundle.getString("dlgBeamGen_msg7"));
    labelBeamLenght.setFont(new Font("Arial", Font.PLAIN, 11));
    panelLenght.add(labelBeamLenght);
    labelBeamLenght.setBounds(10, 38, 65, 25);

    // field Lenght
    fieldBeamLenght = new DecimalField();
    fieldBeamLenght.setText("0.0");
    fieldBeamLenght.setFont(new Font("Arial", Font.PLAIN, 11));
    panelLenght.add(fieldBeamLenght);
    fieldBeamLenght.setBounds(80, 38, 50, 25);

    // label Different Lenght
    labelBeamDifferentLenght = new JLabel();
    labelBeamDifferentLenght.setText(bundle.getString("dlgBeamGen_msg7"));
    labelBeamDifferentLenght.setFont(new Font("Arial", Font.PLAIN, 11));
    panelLenght.add(labelBeamDifferentLenght);
    labelBeamDifferentLenght.setBounds(10, 118, 65, 25);

    // field Different Lenght
    fieldBeamDifferentLenght = new DecimalField();
    fieldBeamDifferentLenght.setText("0.0");
    fieldBeamDifferentLenght.setFont(new Font("Arial", Font.PLAIN, 11));
    panelLenght.add(fieldBeamDifferentLenght);
    fieldBeamDifferentLenght.setBounds(80, 118, 50, 25);

    // label Beam Openings
    labelBeamOpeningsNumber = new JLabel();
    labelBeamOpeningsNumber.setText(bundle.getString("dlgBeamGen_msg8"));
    labelBeamOpeningsNumber.setFont(new Font("Arial", Font.PLAIN, 11));
    panelLenght.add(labelBeamOpeningsNumber);
    labelBeamOpeningsNumber.setBounds(10, 63, 65, 25);

    // Field Beam Openings
    fieldBeamOpeningsNumber = new DecimalField();
    fieldBeamOpeningsNumber.setText("0");
    fieldBeamOpeningsNumber.setFont(new Font("Arial", Font.PLAIN, 11));
    panelLenght.add(fieldBeamOpeningsNumber);
    fieldBeamOpeningsNumber.setBounds(80, 63, 50, 25);

    // ok button
    okButton = new JButton();
    okButton.setText("OK");
    okButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(okButton);
    okButton.setBounds(25, 180, 80, 25);
    okButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {

        double lenghtBeam = Double.parseDouble(fieldBeamLenght.getText());
        double openingsNumber = Double.parseDouble(fieldBeamOpeningsNumber.getText());
        double lenghtBeamDifferent = Double.parseDouble(fieldBeamDifferentLenght.getText());

        if (existingBasePointRadioButton.isSelected()) {

          if (modCounter != 0) {

            v1 = dataStructure.getVerticesList().getLast();
            v1.getCoords();

          } else {
            // v1 = null;
            basePointID = fieldBasePointID.getText().trim();
            v1 = dataStructure.getVertex(basePointID);
            v1.getCoords();
          }

          if (equalOpeningsRadioButton.isSelected()) {
            if (openingsNumber != 0) {
              for (int i = 0; i < openingsNumber; i++) {

                finalPointCoords = new IPoint3d((v1.getCoords().getX() + lenghtBeam), v1.getCoords().getY(),
                    v1.getCoords().getZ());

                v2 = makeVertex(finalPointCoords);
                create();
                basePointCoords = finalPointCoords;
                v1 = makeVertex(basePointCoords);

              }

            } else {
              finalPointCoords = new IPoint3d((v1.getCoords().getX() + lenghtBeam), v1.getCoords().getY(),
                  v1.getCoords().getZ());
            }
            clearAll();
          } else if (differentOpeningsRadioButton.isSelected()) {

            finalPointCoords = new IPoint3d((v1.getCoords().getX() + lenghtBeamDifferent), v1.getCoords().getY(),
                v1.getCoords().getZ());

            v2 = makeVertex(finalPointCoords);
            create();

            basePointCoords = finalPointCoords;
            v1 = makeVertex(basePointCoords);

            modCounter++;

          }

        }

        if (newBasePointRadioButton.isSelected()) {

          if (modCounter == 0) {
            double x1 = Double.parseDouble(fieldBasePointCoordX.getText());
            double y1 = Double.parseDouble(fieldBasePointCoordY.getText());
            double z1 = Double.parseDouble(fieldBasePointCoordZ.getText());

            basePointCoords = new IPoint3d(x1, y1, z1);

            v1 = makeVertex(basePointCoords);
            // v1 = dataStructure.getVerticesList().getLast();
          } else {
            v1 = dataStructure.getVerticesList().getLast();
          }
          if (equalOpeningsRadioButton.isSelected()) {
            if (openingsNumber != 0) {
              for (int i = 0; i < openingsNumber; i++) {

                finalPointCoords = new IPoint3d((basePointCoords.getX() + lenghtBeam), basePointCoords.getY(),
                    basePointCoords.getZ());
                v2 = makeVertex(finalPointCoords);
                create();
                basePointCoords = finalPointCoords;
                v1 = makeVertex(basePointCoords);

              }

            } else {
              finalPointCoords = new IPoint3d((basePointCoords.getX() + lenghtBeam), basePointCoords.getY(),
                  basePointCoords.getZ());
            }
            clearAll();
          } else if (differentOpeningsRadioButton.isSelected()) {

            finalPointCoords = new IPoint3d((v1.getCoords().getX() + lenghtBeamDifferent), v1.getCoords().getY(),
                v1.getCoords().getZ());
            v2 = makeVertex(finalPointCoords);
            create();
            basePointCoords = finalPointCoords;
            v1 = makeVertex(basePointCoords);

            modCounter++;

          }

        }

        // create();
        // clearAll();
        accepted = true;
        repaintAll();
        if (!owner) {
          cmdExtents.execute();
        }
        dispose();
      }

    });

    // reset button
    resetButton = new JButton();
    resetButton.setText("Reset");
    resetButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(resetButton);
    resetButton.setBounds(110, 180, 80, 25);
    resetButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {

        clearAll();
        repaintAll();

      }
    });

    // close button
    closeButton = new JButton();
    closeButton.setText(/* bundle.getString("dlgClose") */"Close");
    closeButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(closeButton);
    closeButton.setBounds(195, 180, 80, 25);
    closeButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        clearAll();
        close();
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

    // Create Equal Openings
    equalOpeningsRadioButton = new JRadioButton();
    equalOpeningsRadioButton
        .setText("Equal Openings"/*
                                  * bundle.getString( "dlgCreateNew")
                                  */);
    equalOpeningsRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    equalOpeningsRadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    equalOpeningsRadioButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (equalOpeningsRadioButton.isSelected()) {
          differentOpeningsRadioButton.setSelected(false);
          labelBeamLenght.setEnabled(true);
          fieldBeamLenght.setEnabled(true);
          labelBeamOpeningsNumber.setEnabled(true);
          fieldBeamOpeningsNumber.setEnabled(true);
          labelBeamDifferentLenght.setEnabled(false);
          fieldBeamDifferentLenght.setEnabled(false);
        } else if (!differentOpeningsRadioButton.isSelected()) {
          equalOpeningsRadioButton.setSelected(true);
        }
      }
    });
    equalOpeningsRadioButton.setMargin(new Insets(0, 0, 0, 0));
    panelLenght.add(equalOpeningsRadioButton);
    equalOpeningsRadioButton.setBounds(15, 15, 120, 20);

    // Create different Openings
    differentOpeningsRadioButton = new JRadioButton();
    differentOpeningsRadioButton.setText("Different Openings");
    differentOpeningsRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    differentOpeningsRadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    differentOpeningsRadioButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (differentOpeningsRadioButton.isSelected()) {
          equalOpeningsRadioButton.setSelected(false);
          labelBeamLenght.setEnabled(false);
          fieldBeamLenght.setEnabled(false);
          labelBeamOpeningsNumber.setEnabled(false);
          fieldBeamOpeningsNumber.setEnabled(false);
          labelBeamDifferentLenght.setEnabled(true);
          fieldBeamDifferentLenght.setEnabled(true);

        } else if (!equalOpeningsRadioButton.isSelected()) {
          differentOpeningsRadioButton.setSelected(true);
        }
      }
    });
    differentOpeningsRadioButton.setMargin(new Insets(0, 0, 0, 0));
    panelLenght.add(differentOpeningsRadioButton);
    differentOpeningsRadioButton.setBounds(15, 95, 120, 20);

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

    equalOpeningsRadioButton.setSelected(true);
    labelBeamLenght.setEnabled(true);
    fieldBeamLenght.setEnabled(true);
    labelBeamOpeningsNumber.setEnabled(true);
    fieldBeamOpeningsNumber.setEnabled(true);

    differentOpeningsRadioButton.setSelected(false);
    labelBeamDifferentLenght.setEnabled(false);
    fieldBeamDifferentLenght.setEnabled(false);

    // fieldBeamLenght.setText("0.0");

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
   * This method creates the new edge.
   */
  private void create() {

    if ((v1 != v2) & (v1 != null) & (v2 != null)) {
      if (dataStructure.verifyEdge(v1, v2)) {
        ConstructEdge opME = new ConstructEdge(dataStructure);
        opME.addEdge(v1, v2);
        controller.setModel(dataStructure);
        if (!owner) {
          da.recompose();
          da.display();
        }
        // controller.fit();
      } else {
        // JOptionPane.showMessageDialog(intFrame, opME.getMessage(),
        // "Ooops...", 2);
      }
    }
  }

  /**
   * Clears and repaints all fields.
   */
  private void repaintAll() {
    fieldBasePointCoordX.setText("0.0");
    fieldBasePointCoordY.setText("0.0");
    fieldBasePointCoordZ.setText("0.0");
    fieldBasePointID.setText("0");
    fieldBeamLenght.setText("0.0");
    fieldBeamDifferentLenght.setText("0.0");
    fieldBeamOpeningsNumber.setText("0");

    fieldBasePointCoordX.repaint();
    fieldBasePointCoordY.repaint();
    fieldBasePointCoordZ.repaint();
    fieldBasePointID.repaint();
    fieldBeamLenght.repaint();
    fieldBeamDifferentLenght.repaint();
    fieldBeamOpeningsNumber.repaint();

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
    v2 = null;
    modCounter = 0;
  }

  /**
   * @return true or false.
   */
  public boolean isAccepted() {
    return accepted;
  }

}
