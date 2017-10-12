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
import br.ufmg.dees.insane.commons.view.jogl.ViewState;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructVertex;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.InitHeds;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.Insets;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.util.LinkedList;
import java.util.ListIterator;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

/**
 * A dialog to input a line. <br>
 * 
 * @author Vilela, Carlos Henrique Belem
 * @since 21 out 2008
 */
public class DrawRectangleDialog extends JDialog implements ActionListener {

  private static final long serialVersionUID = 1L;
  // labels
  private JLabel labelV1Id;
  private JLabel labelV1CoordX;
  private JLabel labelV1CoordY;
  private JLabel labelV1CoordZ;
  private JLabel labelV2Id;
  private JLabel labelV2CoordX;
  private JLabel labelV2CoordY;
  private JLabel labelV2CoordZ;
  private JLabel warning;

  // fields
  private DecimalField fieldV1Id;
  private DecimalField fieldV1CoordX;
  private DecimalField fieldV1CoordY;
  private DecimalField fieldV1CoordZ;
  private DecimalField fieldV2Id;
  private DecimalField fieldV2CoordX;
  private DecimalField fieldV2CoordY;
  private DecimalField fieldV2CoordZ;

  // buttons
  private JButton okButton;
  private JButton closeButton;

  // radio buttons
  private JRadioButton existingV1RadioButton;
  private JRadioButton newV1RadioButton;
  private JRadioButton existingV2RadioButton;
  private JRadioButton newV2RadioButton;

  // panels
  private JPanel panelVertex1;
  private JPanel panelVertex2;

  private InternalInterface intFrame;
  private HalfEdgeDataStructure dataStructure;
  private Controller controller;
  private DrawingArea da;
  private ViewState state;
  private ResourceBundle bundle;

  private String v1Id;
  private IPoint3d v1Coords;
  private Vertex v1;
  private String v2Id;
  private IPoint3d v2Coords;
  private Vertex v2;
  private double x1;
  private double x2;
  private double y1;
  private double y2;
  private double z1;
  private double z2;

  /**
   * The Constructor method for this class.
   * 
   * @param parent the parent
   * @param modal the modal
   */
  public DrawRectangleDialog(InternalInterface parent, boolean modal) {
    super(parent.getOwner(), modal);
    this.intFrame = parent;
    this.controller = (Controller) ((IView) intFrame.getView()).getController();
    this.da = ((IView) intFrame.getView()).getDrawingArea();
    this.dataStructure = ((Controller) ((IView) parent.getView()).getController()).getModel();
    this.state = ((IView) this.intFrame.getView()).getViewState();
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

    Dimension dim = new Dimension(305, 260);
    this.setSize(dim);
    this.setPreferredSize(dim);
    this.setMaximumSize(dim);
    this.setMinimumSize(dim);

    this.setResizable(false);
    this.setTitle(bundle.getString("dlgDRTitle"));
    this.setLocationRelativeTo(this.intFrame.getOwner());
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    getContentPane().setLayout(null);

    // panel vertex 1
    panelVertex1 = new JPanel();
    panelVertex1.setLayout(null);
    panelVertex1.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgDRFPanelV1"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelVertex1.setBounds(5, 5, 140, 170);
    getContentPane().add(panelVertex1);

    // label vertex 1 Id
    labelV1Id = new JLabel();
    labelV1Id.setText(bundle.getString("dlgVertexId"));
    labelV1Id.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex1.add(labelV1Id);
    labelV1Id.setBounds(10, 38, 85, 25);

    // field vertex 1 Id
    fieldV1Id = new DecimalField();
    fieldV1Id.setText("0");
    fieldV1Id.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex1.add(fieldV1Id);
    fieldV1Id.setBounds(100, 38, 30, 25);
    fieldV1Id.addFocusListener(new FocusListener() {

      public void focusGained(FocusEvent e) {
        fieldV1Id.setSelectionStart(0);
        fieldV1Id.setSelectionEnd(fieldV1Id.getText().length());
      }

      public void focusLost(FocusEvent e) {
        // TODO Auto-generated method stub
      }

    });

    // label vertex 1 coordinate X
    labelV1CoordX = new JLabel();
    labelV1CoordX.setText(bundle.getString("dlgCoordX2"));
    labelV1CoordX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex1.add(labelV1CoordX);
    labelV1CoordX.setBounds(10, 85, 65, 25);

    // field vertex 1 coordinate X
    fieldV1CoordX = new DecimalField();
    fieldV1CoordX.setText("0.0");
    fieldV1CoordX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex1.add(fieldV1CoordX);
    fieldV1CoordX.setBounds(80, 85, 50, 25);
    fieldV1CoordX.addFocusListener(new FocusListener() {

      public void focusGained(FocusEvent e) {
        fieldV1CoordX.setSelectionStart(0);
        fieldV1CoordX.setSelectionEnd(fieldV1CoordX.getText().length());
      }

      public void focusLost(FocusEvent e) {
        // TODO Auto-generated method stub
      }

    });

    // label vertex 1 coordinate Y
    labelV1CoordY = new JLabel();
    labelV1CoordY.setText(bundle.getString("dlgCoordY2"));
    labelV1CoordY.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex1.add(labelV1CoordY);
    labelV1CoordY.setBounds(10, 110, 65, 25);

    // field vertex 1 coordinate Y
    fieldV1CoordY = new DecimalField();
    fieldV1CoordY.setText("0.0");
    fieldV1CoordY.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex1.add(fieldV1CoordY);
    fieldV1CoordY.setBounds(80, 110, 50, 25);
    fieldV1CoordY.addFocusListener(new FocusListener() {

      public void focusGained(FocusEvent e) {
        fieldV1CoordY.setSelectionStart(0);
        fieldV1CoordY.setSelectionEnd(fieldV1CoordY.getText().length());
      }

      public void focusLost(FocusEvent e) {
        // TODO Auto-generated method stub
      }

    });

    // label vertex 1 coordinate Z
    labelV1CoordZ = new JLabel();
    labelV1CoordZ.setText(bundle.getString("dlgCoordZ2"));
    labelV1CoordZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex1.add(labelV1CoordZ);
    labelV1CoordZ.setBounds(10, 135, 65, 25);

    // field vertex 1 coordinate Z
    fieldV1CoordZ = new DecimalField();
    fieldV1CoordZ.setText("0.0");
    if (state.isZLocked()) {
      fieldV1CoordZ.setText("" + state.getZ());
    }
    fieldV1CoordZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex1.add(fieldV1CoordZ);
    fieldV1CoordZ.setBounds(80, 135, 50, 25);
    fieldV1CoordZ.addFocusListener(new FocusListener() {

      public void focusGained(FocusEvent e) {
        fieldV1CoordZ.setSelectionStart(0);
        fieldV1CoordZ.setSelectionEnd(fieldV1CoordZ.getText().length());
      }

      public void focusLost(FocusEvent e) {
        // TODO Auto-generated method stub
      }

    });

    // panel vertex 2
    panelVertex2 = new JPanel();
    panelVertex2.setLayout(null);
    panelVertex2.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgDRFPanelV2"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelVertex2.setBounds(150, 5, 140, 170);
    getContentPane().add(panelVertex2);

    // label vertex 2 Id
    labelV2Id = new JLabel();
    labelV2Id.setText(bundle.getString("dlgVertexId"));
    labelV2Id.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex2.add(labelV2Id);
    labelV2Id.setBounds(10, 38, 85, 25);

    // field vertex 2 Id
    fieldV2Id = new DecimalField();
    fieldV2Id.setText("0");
    fieldV2Id.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex2.add(fieldV2Id);
    fieldV2Id.setBounds(100, 38, 30, 25);
    fieldV2Id.addFocusListener(new FocusListener() {

      public void focusGained(FocusEvent e) {
        fieldV2Id.setSelectionStart(0);
        fieldV2Id.setSelectionEnd(fieldV2Id.getText().length());
      }

      public void focusLost(FocusEvent e) {
        // TODO Auto-generated method stub
      }

    });

    // label vertex 2 coordinate X
    labelV2CoordX = new JLabel();
    labelV2CoordX.setText(bundle.getString("dlgCoordX2"));
    labelV2CoordX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex2.add(labelV2CoordX);
    labelV2CoordX.setBounds(10, 85, 65, 25);

    // field vertex 2 coordinate X
    fieldV2CoordX = new DecimalField();
    fieldV2CoordX.setText("0.0");
    fieldV2CoordX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex2.add(fieldV2CoordX);
    fieldV2CoordX.setBounds(80, 85, 50, 25);
    fieldV2CoordX.addFocusListener(new FocusListener() {

      public void focusGained(FocusEvent e) {
        fieldV2CoordX.setSelectionStart(0);
        fieldV2CoordX.setSelectionEnd(fieldV2CoordX.getText().length());
      }

      public void focusLost(FocusEvent e) {
        // TODO Auto-generated method stub
      }

    });

    // label vertex 2 coordinate Y
    labelV2CoordY = new JLabel();
    labelV2CoordY.setText(bundle.getString("dlgCoordY2"));
    labelV2CoordY.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex2.add(labelV2CoordY);
    labelV2CoordY.setBounds(10, 110, 65, 25);

    // field vertex 2 coordinate Y
    fieldV2CoordY = new DecimalField();
    fieldV2CoordY.setText("0.0");
    fieldV2CoordY.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex2.add(fieldV2CoordY);
    fieldV2CoordY.setBounds(80, 110, 50, 25);
    fieldV2CoordY.addFocusListener(new FocusListener() {

      public void focusGained(FocusEvent e) {
        fieldV2CoordY.setSelectionStart(0);
        fieldV2CoordY.setSelectionEnd(fieldV2CoordY.getText().length());
      }

      public void focusLost(FocusEvent e) {
        // TODO Auto-generated method stub
      }

    });

    // label vertex 2 coordinate Z
    labelV2CoordZ = new JLabel();
    labelV2CoordZ.setText(bundle.getString("dlgCoordZ2"));
    labelV2CoordZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex2.add(labelV2CoordZ);
    labelV2CoordZ.setBounds(10, 135, 65, 25);

    // field vertex 2 coordinate Z
    fieldV2CoordZ = new DecimalField();
    fieldV2CoordZ.setText("0.0");
    if (state.isZLocked()) {
      fieldV2CoordZ.setText("" + state.getZ());
    }
    fieldV2CoordZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex2.add(fieldV2CoordZ);
    fieldV2CoordZ.setBounds(80, 135, 50, 25);
    fieldV2CoordZ.addFocusListener(new FocusListener() {

      public void focusGained(FocusEvent e) {
        fieldV2CoordZ.setSelectionStart(0);
        fieldV2CoordZ.setSelectionEnd(fieldV2CoordZ.getText().length());
      }

      public void focusLost(FocusEvent e) {
        // TODO Auto-generated method stub
      }

    });

    // ok button
    okButton = new JButton();
    okButton.setText("OK");
    okButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(okButton);
    okButton.setBounds(35, 180, 80, 25);
    okButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        boolean ac = true;
        try {
          if (existingV1RadioButton.isSelected()) {
            v1 = null;
            v1Id = fieldV1Id.getText().trim();
            v1 = dataStructure.getVertex(v1Id);
            x1 = v1.getCoords().getX();
            y1 = v1.getCoords().getY();
            z1 = v1.getCoords().getZ();
          }
          if (existingV2RadioButton.isSelected()) {
            v2 = null;
            v2Id = fieldV2Id.getText().trim();
            v2 = dataStructure.getVertex(v2Id);
            x2 = v2.getCoords().getX();
            y2 = v2.getCoords().getY();
            z2 = v2.getCoords().getZ();
          }
          if (newV1RadioButton.isSelected()) {
            x1 = Double.parseDouble(fieldV1CoordX.getText());
            y1 = Double.parseDouble(fieldV1CoordY.getText());
            z1 = Double.parseDouble(fieldV1CoordZ.getText());
          }
          if (newV2RadioButton.isSelected()) {
            x2 = Double.parseDouble(fieldV2CoordX.getText());
            y2 = Double.parseDouble(fieldV2CoordY.getText());
            z2 = Double.parseDouble(fieldV2CoordZ.getText());
          }
        } catch (NumberFormatException nfe) {
          x1 = 0;
          x2 = 0;
          y1 = 0;
          y2 = 0;
          z1 = 0;
          z2 = 0;
          ac = false;
        } catch (NullPointerException npe) {
          x1 = 0;
          x2 = 0;
          y1 = 0;
          y2 = 0;
          z1 = 0;
          z2 = 0;
          ac = false;
        }

        if (ac) {
          if (((x1 == x2) & (y1 == y2)) || ((x1 == x2) & (z1 == z2)) || ((y1 == y2) & (z1 == z2))
              || ((x1 != x2) & (y1 != y2) & (z1 != z2))) {
            JOptionPane.showMessageDialog(intFrame, bundle.getString("dlgDRError3"), bundle.getString("dlgDRError"), 2);
          } else {
            v1Coords = new IPoint3d(x1, y1, z1);
            v2Coords = new IPoint3d(x2, y2, z2);
            boolean aux = true;
            if (dataStructure.getFacesList().size() != 0) {
              if ((dataStructure.getFacesList().getFirst().getId()) == null) {
                dataStructure.getFacesList().removeFirst();
              }
            } else {
              if (dataStructure.verifyVertex(v1Coords)) {
                aux = false;
                InitHeds opMvFs = new InitHeds(dataStructure);
                opMvFs.addVertex(v1Coords);
                v1 = dataStructure.getVerticesList().getLast();
              }
            }

            if (aux) {
              if (dataStructure.verifyVertex(v1Coords)) {
                ConstructVertex opMv = new ConstructVertex(dataStructure);
                opMv.addVertex(v1Coords);
                v1 = dataStructure.getVerticesList().getLast();
              } else {
                if (newV1RadioButton.isSelected()) {
                  ConstructVertex opMv = new ConstructVertex(dataStructure);
                  opMv.addVertex(v1Coords);
                  v1 = dataStructure.getVerticesList().getLast();
                } else {
                  if (dataStructure.getVertex(v1Id).isCtrlVertex()) {
                    ConstructVertex opMv = new ConstructVertex(dataStructure);
                    opMv.addVertex(v1Coords);
                    v1 = dataStructure.getVerticesList().getLast();
                  } else {
                    v1 = dataStructure.getVertex(v1Id);
                  }
                }
              }
            }

            if (dataStructure.verifyVertex(v2Coords)) {
              ConstructVertex opMv = new ConstructVertex(dataStructure);
              opMv.addVertex(v2Coords);
              v2 = dataStructure.getVerticesList().getLast();
            } else {
              if (newV2RadioButton.isSelected()) {
                ConstructVertex opMv = new ConstructVertex(dataStructure);
                opMv.addVertex(v2Coords);
                v2 = dataStructure.getVerticesList().getLast();
              } else {
                if (dataStructure.getVertex(v2Id).isCtrlVertex()) {
                  ConstructVertex opMv = new ConstructVertex(dataStructure);
                  opMv.addVertex(v2Coords);
                  v2 = dataStructure.getVerticesList().getLast();
                } else {
                  v2 = dataStructure.getVertex(v2Id);
                }
              }
            }

            if (dataStructure.getFacesList().size() != 0) {
              if ((dataStructure.getFacesList().getFirst().getId()) == null) {
                dataStructure.getFacesList().removeFirst();
              }
            }
            create();
            clearAll();
            repaintAll();
          }
        } else {
          JOptionPane.showMessageDialog(intFrame, bundle.getString("dlgDRError1") + bundle.getString("dlgDRError2"),
              bundle.getString("dlgDRError"), 2);
        }
      }
    });
    getRootPane().setDefaultButton(okButton);

    // close button
    closeButton = new JButton();
    closeButton.setText(bundle.getString("dlgClose"));
    closeButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(closeButton);
    closeButton.setBounds(180, 180, 80, 25);
    closeButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        clearAll();
        close();
      }
    });

    // use existing vertex 1 radio button
    existingV1RadioButton = new JRadioButton();
    existingV1RadioButton.setText(bundle.getString("dlgExisting2"));
    existingV1RadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    existingV1RadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    existingV1RadioButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (existingV1RadioButton.isSelected()) {
          newV1RadioButton.setSelected(false);
          labelV1CoordX.setEnabled(false);
          fieldV1CoordX.setEnabled(false);
          labelV1CoordY.setEnabled(false);
          fieldV1CoordY.setEnabled(false);
          labelV1CoordZ.setEnabled(false);
          fieldV1CoordZ.setEnabled(false);
          labelV1Id.setEnabled(true);
          fieldV1Id.setEnabled(true);
        } else if (!newV1RadioButton.isSelected()) {
          existingV1RadioButton.setSelected(true);
        }
      }
    });
    existingV1RadioButton.setMargin(new Insets(0, 0, 0, 0));
    panelVertex1.add(existingV1RadioButton);
    existingV1RadioButton.setBounds(5, 15, 130, 20);

    // create new vertex 1 radio button
    newV1RadioButton = new JRadioButton();
    newV1RadioButton.setText(bundle.getString("dlgCreateNew"));
    newV1RadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    newV1RadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    newV1RadioButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (newV1RadioButton.isSelected()) {
          existingV1RadioButton.setSelected(false);
          labelV1Id.setEnabled(false);
          fieldV1Id.setEnabled(false);
          labelV1CoordX.setEnabled(true);
          fieldV1CoordX.setEnabled(true);
          labelV1CoordY.setEnabled(true);
          fieldV1CoordY.setEnabled(true);
          labelV1CoordZ.setEnabled(true);
          fieldV1CoordZ.setEnabled(true);
        } else if (!existingV1RadioButton.isSelected()) {
          newV1RadioButton.setSelected(true);
        }
      }
    });
    newV1RadioButton.setMargin(new Insets(0, 0, 0, 0));
    panelVertex1.add(newV1RadioButton);
    newV1RadioButton.setBounds(5, 65, 130, 20);

    // use existing vertex 2 radio button
    existingV2RadioButton = new JRadioButton();
    existingV2RadioButton.setText(bundle.getString("dlgExisting2"));
    existingV2RadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    existingV2RadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    existingV2RadioButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (existingV2RadioButton.isSelected()) {
          newV2RadioButton.setSelected(false);
          labelV2CoordX.setEnabled(false);
          fieldV2CoordX.setEnabled(false);
          labelV2CoordY.setEnabled(false);
          fieldV2CoordY.setEnabled(false);
          labelV2CoordZ.setEnabled(false);
          fieldV2CoordZ.setEnabled(false);
          labelV2Id.setEnabled(true);
          fieldV2Id.setEnabled(true);
        } else if (!newV2RadioButton.isSelected()) {
          existingV2RadioButton.setSelected(true);
        }
      }
    });
    existingV2RadioButton.setMargin(new Insets(0, 0, 0, 0));
    panelVertex2.add(existingV2RadioButton);
    existingV2RadioButton.setBounds(5, 15, 130, 20);

    // create new vertex 2 radio button
    newV2RadioButton = new JRadioButton();
    newV2RadioButton.setText(bundle.getString("dlgCreateNew"));
    newV2RadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    newV2RadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    newV2RadioButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (newV2RadioButton.isSelected()) {
          existingV2RadioButton.setSelected(false);
          labelV2Id.setEnabled(false);
          fieldV2Id.setEnabled(false);
          labelV2CoordX.setEnabled(true);
          fieldV2CoordX.setEnabled(true);
          labelV2CoordY.setEnabled(true);
          fieldV2CoordY.setEnabled(true);
          labelV2CoordZ.setEnabled(true);
          fieldV2CoordZ.setEnabled(true);
        } else if (!existingV2RadioButton.isSelected()) {
          newV2RadioButton.setSelected(true);
        }
      }
    });
    newV2RadioButton.setMargin(new Insets(0, 0, 0, 0));
    panelVertex2.add(newV2RadioButton);
    newV2RadioButton.setBounds(5, 65, 130, 20);

    // initial selection on "existing vertices"
    newV1RadioButton.setSelected(false);
    labelV1CoordX.setEnabled(false);
    fieldV1CoordX.setEnabled(false);
    labelV1CoordY.setEnabled(false);
    fieldV1CoordY.setEnabled(false);
    labelV1CoordZ.setEnabled(false);
    fieldV1CoordZ.setEnabled(false);
    existingV1RadioButton.setSelected(true);
    labelV1Id.setEnabled(true);
    fieldV1Id.setEnabled(true);

    newV2RadioButton.setSelected(false);
    labelV2CoordX.setEnabled(false);
    fieldV2CoordX.setEnabled(false);
    labelV2CoordY.setEnabled(false);
    fieldV2CoordY.setEnabled(false);
    labelV2CoordZ.setEnabled(false);
    fieldV2CoordZ.setEnabled(false);
    existingV2RadioButton.setSelected(true);
    labelV2Id.setEnabled(true);
    fieldV2Id.setEnabled(true);

    // warnings
    warning = new JLabel();
    warning.setText(bundle.getString("dlgDRFMsg"));
    warning.setFont(new Font("Arial", Font.ITALIC, 9));
    getContentPane().add(warning);
    warning.setBounds(5, 210, 300, 25);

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

  /**
   * This method creates the new rectangle.
   */
  private void create() {
    // creates the vertices of the rectangle
    LinkedList<Vertex> vList = new LinkedList<Vertex>();
    ConstructVertex opMv = new ConstructVertex(dataStructure);
    IPoint3d p2;
    IPoint3d p4;

    if (z1 == z2) {
      p2 = new IPoint3d(x2, y1, z1);
      p4 = new IPoint3d(x1, y2, z1);
      vList.add(v1);

      if (dataStructure.verifyVertex(p2)) {
        opMv.addVertex(p2);
        vList.add(dataStructure.getVerticesList().getLast());
      } else {
        Vertex v = getVertex(p2);
        if (v == null) {
          opMv.addVertex(p2);
          vList.add(dataStructure.getVerticesList().getLast());
          controller.setModel(dataStructure);
        } else {
          vList.add(v);
        }
      }

      vList.add(v2);

      if (dataStructure.verifyVertex(p4)) {
        opMv.addVertex(p4);
        vList.add(dataStructure.getVerticesList().getLast());
      } else {
        Vertex v = getVertex(p4);
        if (v == null) {
          opMv.addVertex(p4);
          vList.add(dataStructure.getVerticesList().getLast());
          controller.setModel(dataStructure);
        } else {
          vList.add(v);
        }
      }
    }

    if (y1 == y2) {
      p2 = new IPoint3d(x2, y1, z1);
      p4 = new IPoint3d(x1, y1, z2);
      vList.add(v1);

      if (dataStructure.verifyVertex(p2)) {
        opMv.addVertex(p2);
        vList.add(dataStructure.getVerticesList().getLast());
      } else {
        Vertex v = getVertex(p2);
        if (v == null) {
          opMv.addVertex(p2);
          vList.add(dataStructure.getVerticesList().getLast());
          controller.setModel(dataStructure);
        } else {
          vList.add(v);
        }
      }

      vList.add(v2);

      if (dataStructure.verifyVertex(p4)) {
        opMv.addVertex(p4);
        vList.add(dataStructure.getVerticesList().getLast());
      } else {
        Vertex v = getVertex(p4);
        if (v == null) {
          opMv.addVertex(p4);
          vList.add(dataStructure.getVerticesList().getLast());
          controller.setModel(dataStructure);
        } else {
          vList.add(v);
        }
      }
    }

    if (x1 == x2) {
      p2 = new IPoint3d(x1, y2, z1);
      p4 = new IPoint3d(x1, y1, z2);
      vList.add(v1);

      if (dataStructure.verifyVertex(p2)) {
        opMv.addVertex(p2);
        vList.add(dataStructure.getVerticesList().getLast());
      } else {
        Vertex v = getVertex(p2);
        if (v == null) {
          opMv.addVertex(p2);
          vList.add(dataStructure.getVerticesList().getLast());
          controller.setModel(dataStructure);
        } else {
          vList.add(v);
        }
      }

      vList.add(v2);

      if (dataStructure.verifyVertex(p4)) {
        opMv.addVertex(p4);
        vList.add(dataStructure.getVerticesList().getLast());
      } else {
        Vertex v = getVertex(p4);
        if (v == null) {
          opMv.addVertex(p4);
          vList.add(dataStructure.getVerticesList().getLast());
          controller.setModel(dataStructure);
        } else {
          vList.add(v);
        }
      }
    }

    // creates the edges
    ConstructEdge opMe = new ConstructEdge(dataStructure);
    opMe.addEdge(vList.get(0), vList.get(1));
    opMe.addEdge(vList.get(1), vList.get(2));
    opMe.addEdge(vList.get(2), vList.get(3));
    opMe.addEdge(vList.get(3), vList.get(0));
    controller.setModel(dataStructure);
  }

  /**
   * Returns the vertex. If there is only control vertex, null is returned.
   * 
   * @param p3dn the vertex coordinates
   * @return vertex
   */
  public Vertex getVertex(IPoint3d p3dn) {
    double tolerance = 0.0000001;
    ListIterator<Vertex> itr = dataStructure.getVerticesList().listIterator();
    while (itr.hasNext()) {
      Vertex v = itr.next();
      IPoint3d p3de = v.getCoords();
      if ((p3de.getX() == p3dn.getX()) && (p3de.getY() == p3dn.getY()) && (p3de.getZ() == p3dn.getZ())) {
        if (!v.isCtrlVertex()) {
          return v;
        }
      }
      if (Math.abs(p3de.getX() - p3dn.getX()) <= tolerance && Math.abs(p3de.getY() - p3dn.getY()) <= tolerance
          && Math.abs(p3de.getZ() - p3dn.getZ()) <= tolerance) {
        if (!v.isCtrlVertex()) {
          return v;
        }
      }
    }
    return null;
  }

  /**
   * Clears and repaints all fields.
   */
  private void repaintAll() {
    fieldV1CoordX.setText("0.0");
    fieldV1CoordY.setText("0.0");
    fieldV1CoordZ.setText("0.0");
    if (state.isZLocked()) {
      fieldV1CoordZ.setText("" + state.getZ());
    }
    fieldV1Id.setText("0");
    fieldV2CoordX.setText("0.0");
    fieldV2CoordY.setText("0.0");
    fieldV2CoordZ.setText("0.0");
    if (state.isZLocked()) {
      fieldV2CoordZ.setText("" + state.getZ());
    }
    fieldV2Id.setText("0");

    fieldV1CoordX.repaint();
    fieldV1CoordY.repaint();
    fieldV1CoordZ.repaint();
    fieldV1Id.repaint();
    fieldV2CoordX.repaint();
    fieldV2CoordY.repaint();
    fieldV2CoordZ.repaint();
    fieldV2Id.repaint();

    da.recompose();
    da.display();
  }

  /**
   * Clears the initial variables.
   */
  private void clearAll() {
    v1Coords = null;
    v2Coords = null;
    v1 = null;
    v2 = null;
    x1 = 0;
    y1 = 0;
    z1 = 0;
    x2 = 0;
    y2 = 0;
    z2 = 0;
  }

}