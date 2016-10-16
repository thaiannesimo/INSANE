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

import br.ufmg.dees.insane.commons.controller.Controller;
import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.ui.rich.crosssection.model.MeshConstructor;
import br.ufmg.dees.insane.util.geometry.Circle;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.util.ResourceBundle;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.WindowConstants;

/**
 * The dialog associated to the random mesh.
 * 
 * @author Gabriel Neves Alves Ferreira, Roque Luiz da Silva Pitangueira, Samuel
 *         Silva Penna.
 * @since March, 2015.
 */
public class CavendishDialogDegeneration extends JDialog implements ActionListener {

  private static final long serialVersionUID = 1L;

  // labels
  private JLabel label1;

  // fields
  private DecimalField fieldSizeCoefficient;

  // buttons
  private JButton okButton;
  private JButton closeButton;

  private InternalInterface intFrame;
  private Controller controller;
  private ResourceBundle bundle;
  private double sizeCoefficient;
  private double elementSize;

  /**
   * The default constructor.
   * 
   * @param parent The parent to be set.
   * @param modal The modal to be set.
   */
  public CavendishDialogDegeneration(InternalInterface parent, boolean modal) {
    super(parent.getOwner(), modal);
    clearAll();
    this.intFrame = parent;
    this.controller = (Controller) ((IView) intFrame.getView()).getController();
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.UiRichPrep",
        intFrame.getOwner().getLocale());
    initComponents();
  }

  /**
   * Initializes the dialog's components.
   */
  public void initComponents() {

    Image ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);

    Dimension dim = new Dimension(300, 175);
    this.setSize(dim);
    this.setPreferredSize(dim);
    this.setMaximumSize(dim);
    this.setMinimumSize(dim);
    this.setAlwaysOnTop(true);

    this.setResizable(false);
    this.setTitle("Random Node Generation");
    this.setLocationRelativeTo(this.intFrame.getOwner());
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    getContentPane().setLayout(null);

    // label 1
    label1 = new JLabel();
    label1.setText("Size coefficient: ");
    label1.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(label1);
    label1.setBounds(20, 30, 150, 25);

    // field element size
    fieldSizeCoefficient = new DecimalField();
    fieldSizeCoefficient.setText("0.05");
    fieldSizeCoefficient.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(fieldSizeCoefficient);
    fieldSizeCoefficient.setBounds(120, 55, 100, 25);
    fieldSizeCoefficient.addFocusListener(new FocusListener() {

      public void focusGained(FocusEvent e) {
        fieldSizeCoefficient.setSelectionStart(0);
        fieldSizeCoefficient.setSelectionEnd(fieldSizeCoefficient.getText().length());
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
    okButton.setBounds(35, 105, 80, 25);
    okButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {

        boolean ok = true;
        try {
          sizeCoefficient = Double.parseDouble(fieldSizeCoefficient.getText());
        } catch (Exception e) {
          sizeCoefficient = 0;
          ok = false;
        }
        try {
          if (ok) {

            HalfEdgeDataStructure original = new HalfEdgeDataStructure();
            //
            // if
            // (controller.getModel().getValues().containsKey("originalDataStructure"))
            // {
            // original = (HalfEdgeDataStructure)
            // controller.getModel().getValue("originalDataStructure");
            // } else {
            // original = controller.getModel();
            // }

            original = controller.getModel();

            // intFrame.getView().getViewStateJOGL().getVertexVisualizable().setIsOn(true);

            controller.deSelectAll();

            // Method to establish the value of elementSize
            double xMin = original.getVerticesList().getFirst().getCoords().getX();
            double xMax = original.getVerticesList().getFirst().getCoords().getX();
            double yMin = original.getVerticesList().getFirst().getCoords().getY();
            double yMax = original.getVerticesList().getFirst().getCoords().getY();

            // For circle faces
            if (original.getFacesList().getFirst().getLoopList().getFirst().getHalfEdgeList().get(0)
                .getEdge().getShapeCurve() instanceof Circle) {
              xMax = ((Circle) original.getFacesList().getFirst().getLoopList().getFirst()
                  .getHalfEdgeList().get(0).getEdge().getShapeCurve()).getRadius();

              // yMax = original.getVerticesList().getLast().getCoords().getY();

              // double deltaX2 = Math.pow((xMax - xMin), 2);
              // double deltaY2 = Math.pow((yMax - yMin), 2);
              // double radius = Math.sqrt(deltaX2 + deltaY2);
              double area = Math.pow(xMax, 2) * Math.PI;
              elementSize = Math.sqrt(area) * sizeCoefficient;

            } else {

              // For polygons
              for (int i = 0; i < original.getVerticesList().size(); i++) {
                if (original.getVerticesList().get(i).getCoords().getX() < xMin) {
                  xMin = original.getVerticesList().get(i).getCoords().getX();
                }

                if (original.getVerticesList().get(i).getCoords().getX() > xMax) {
                  xMax = original.getVerticesList().get(i).getCoords().getX();
                }

                if (original.getVerticesList().get(i).getCoords().getY() < yMin) {
                  yMin = original.getVerticesList().get(i).getCoords().getY();
                }

                if (original.getVerticesList().get(i).getCoords().getY() > yMax) {
                  yMax = original.getVerticesList().get(i).getCoords().getY();
                }
              }

              double deltaX = xMax - xMin;
              double deltaY = yMax - yMin;
              double area = deltaX * deltaY;
              elementSize = Math.sqrt(area) * sizeCoefficient;
            }

            MeshConstructor meshConstructor = new MeshConstructor(controller, original,
                elementSize);
            Thread threadMesh = new Thread(meshConstructor);

            GeneratingMeshDialog dlg = new GeneratingMeshDialog(intFrame, threadMesh, false);
            meshConstructor.setDlg(dlg);

            threadMesh.start();

            // controller.setModel(rm.getNewDataStructure());
            //
            // controller.getView().getDrawingAreaJOGL().recompose();
            // controller.getView().getDrawingAreaJOGL().display();
            //
            setVisible(false);

            // PhysicalProperties propriedade = new
            // PhysicalProperties(controller.getModel());
            // propriedade.calcule();

            clearAll();
            close();
            dispose();
          }

        } catch (Exception e) {
          close();
          JOptionPane.showMessageDialog(intFrame, "You need to have at least one face to proceed.");
        }

      }
    });

    // close button
    closeButton = new JButton();
    closeButton.setText(bundle.getString("dlgClose"));
    closeButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(closeButton);
    closeButton.setBounds(180, 105, 80, 25);
    closeButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        clearAll();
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

  /**
   * Clears the initial variables.
   */
  private void clearAll() {
    intFrame = null;
    controller = null;
    bundle = null;
    sizeCoefficient = 0;

  }

  /**
   * Cancel the dialog.
   */
  public void cancel() {
    clearAll();
    close();
  }

  /**
   * @param e
   */
  public void actionPerformed(ActionEvent e) {
    // TODO Auto-generated method stub

  }
}
