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

package br.ufmg.dees.insane.ui.rich.mesh.view.dialog;

import br.ufmg.dees.insane.commons.controller.Controller;
import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.jogl.DrawingArea;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.model.mesh.consistence.Divisions;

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
import javax.swing.WindowConstants;

/**
 * @author Gabriel Neves Alves Ferreira, Roque Luiz da Silva Pitangueira, Samuel
 *         Silva Penna.
 * @since September, 2014.
 */
public class SetTransfiniteReferenceDialog extends JDialog implements ActionListener {

  /**
   * The constructor.
   * 
   * @param parent
   * @param modal
   */
  public SetTransfiniteReferenceDialog(InternalInterface parent, boolean modal) {
    super(parent.getOwner(), modal);
    clearAll();
    this.intFrame = parent;
    this.controller = (Controller) ((IView) intFrame.getView()).getController();
    this.da = ((IView) intFrame.getView()).getDrawingArea();
    // this.dataStructure = ((Controller) ((IView)
    // parent.getView()).getController()).getModel();
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.UiRichPrep",
        intFrame.getOwner().getLocale());
    initComponents();
  }

  private static final long serialVersionUID = 1L;

  // labels
  private JLabel label1;
  // private JLabel label2;

  // fields
  private DecimalField fieldNumberOfDivisions;

  // buttons
  private JButton okButton;
  private JButton closeButton;

  private InternalInterface intFrame;
  // private HalfEdgeDataStructure dataStructure;
  // private Edge edge;
  private Controller controller;
  private DrawingArea da;
  private ResourceBundle bundle;
  private double ref;

  /**
   * 
   */
  public void initComponents() {
    Image ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);

    Dimension dim = new Dimension(300, 150);
    this.setSize(dim);
    this.setPreferredSize(dim);
    this.setMaximumSize(dim);
    this.setMinimumSize(dim);

    this.setResizable(false);
    this.setLocationRelativeTo(this.intFrame.getOwner());
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    getContentPane().setLayout(null);

    // label 1
    label1 = new JLabel();
    label1.setText("Refinig factor: ");
    label1.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(label1);
    label1.setBounds(20, 30, 150, 25);

    // label 2
    // label2 = new JLabel();
    // label2.setText("Define refinig factor: ");
    // label2.setFont(new Font("Arial", Font.PLAIN, 11));
    // getContentPane().add(label2);
    // label2.setBounds(225, 30, 50, 25);

    // field number of divisions
    fieldNumberOfDivisions = new DecimalField();
    fieldNumberOfDivisions.setText("0.2");
    fieldNumberOfDivisions.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(fieldNumberOfDivisions);
    fieldNumberOfDivisions.setBounds(120, 30, 100, 25);
    fieldNumberOfDivisions.addFocusListener(new FocusListener() {

      public void focusGained(FocusEvent e) {
        fieldNumberOfDivisions.setSelectionStart(0);
        fieldNumberOfDivisions.setSelectionEnd(fieldNumberOfDivisions.getText().length());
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
    okButton.setBounds(35, 80, 80, 25);
    okButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {

        boolean ok = true;
        try {
          ref = Double.parseDouble(fieldNumberOfDivisions.getText());
        } catch (Exception e) {
          ref = 1.0;
          ok = false;
        }

        if (ok) {
          for (int i = 0; i < controller.getSelectedEdgesList().size(); i++) {
            if (controller.getSelectedVerticesList().get(0)
                .isTheSame(controller.getSelectedEdgesList().get(i).getVStart())) {
              Divisions.setReferenceD1(controller.getSelectedEdgesList().get(i), ref);
            } else if (controller.getSelectedVerticesList().get(0)
                .isTheSame(controller.getSelectedEdgesList().get(i).getVEnd())) {
              Divisions.setReferenceDn(controller.getSelectedEdgesList().get(i), ref);
            }

            // Divisions.setNumberOfDivisions(controller.getSelectedEdgesList().get(i),
            // nDivisions);
            // Divisions.setReferences(controller.getSelectedEdgesList().get(i),
            // 1.0, 10.0);
          }
          intFrame.getView().getViewState().getEdgeVisualizable().setMarkOn(true);
          controller.deSelectAll();
          da.recompose();
          da.display();
          clearAll();
          close();
        }
      }
    });

    // close button
    closeButton = new JButton();
    closeButton.setText(bundle.getString("dlgClose"));
    closeButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(closeButton);
    closeButton.setBounds(180, 80, 80, 25);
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
    // dataStructure = null;
    // edge = null;
    controller = null;
    da = null;
    bundle = null;
    ref = 0;

  }

  /**
   * @param e
   */
  public void actionPerformed(ActionEvent e) {
    // TODO Auto-generated method stub

  }

}
