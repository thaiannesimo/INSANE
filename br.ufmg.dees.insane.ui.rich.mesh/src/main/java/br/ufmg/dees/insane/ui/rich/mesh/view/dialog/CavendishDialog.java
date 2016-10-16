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
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.ui.rich.mesh.constructors.RandomMeshConstructor;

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
 * The dialog associated to the random mesh.
 * 
 * @author Gabriel Neves Alves Ferreira, Roque Luiz da Silva Pitangueira, Samuel
 *         Silva Penna.
 * @since March, 2015.
 */
public class CavendishDialog extends JDialog implements ActionListener {

  private static final long serialVersionUID = 1L;

  // labels
  private JLabel label1;

  // fields
  private DecimalField fieldElementSize;

  // buttons
  private JButton okButton;
  private JButton closeButton;

  private InternalInterface intFrame;
  private Controller controller;
  private ResourceBundle bundle;
  private double elementSize;

  /**
   * The default constructor.
   * 
   * @param parent The parent to be set.
   * @param modal The modal to be set.
   */
  public CavendishDialog(InternalInterface parent, boolean modal) {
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
    label1.setText("Average element size: ");
    label1.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(label1);
    label1.setBounds(20, 30, 150, 25);

    // field element size
    fieldElementSize = new DecimalField();
    fieldElementSize.setText("1.0");
    fieldElementSize.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(fieldElementSize);
    fieldElementSize.setBounds(120, 55, 100, 25);
    fieldElementSize.addFocusListener(new FocusListener() {

      public void focusGained(FocusEvent e) {
        fieldElementSize.setSelectionStart(0);
        fieldElementSize.setSelectionEnd(fieldElementSize.getText().length());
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
          elementSize = Double.parseDouble(fieldElementSize.getText());
        } catch (Exception e) {
          elementSize = 0;
          ok = false;
        }

        if (ok) {

          HalfEdgeDataStructure original = new HalfEdgeDataStructure();

          if (controller.getModel().getValues().containsKey("originalDataStructure")) {
            original = (HalfEdgeDataStructure) controller.getModel()
                .getValue("originalDataStructure");
          } else {
            original = controller.getModel();
          }

          // intFrame.getView().getViewStateJOGL().getVertexVisualizable().setIsOn(true);
          controller.deSelectAll();

          RandomMeshConstructor meshConstructor = new RandomMeshConstructor(controller, original,
              elementSize);
          Thread threadMesh = new Thread(meshConstructor);

          GeneratingMeshDialog dlg = new GeneratingMeshDialog(intFrame, threadMesh, false);
          meshConstructor.setDlg(dlg);

          threadMesh.start();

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
    elementSize = 0;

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
