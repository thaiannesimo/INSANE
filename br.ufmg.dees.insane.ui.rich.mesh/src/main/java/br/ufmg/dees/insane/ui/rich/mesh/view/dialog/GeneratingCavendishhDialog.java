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

import br.ufmg.dees.insane.commons.view.InternalInterface;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.WindowConstants;

/**
 * A class to perform let the user know that he mesh is being generated..
 * 
 * @author Gabriel Neves Alves Ferreira, Roque Luiz da Silva Pitangueira, Samuel
 *         Silva Penna.
 * @since April, 2015.
 */
public class GeneratingCavendishhDialog extends JDialog implements ActionListener, Runnable {

  private static final long serialVersionUID = 1L;
  private CavendishDialog dlg;
  private InternalInterface intFrame;
  // private ResourceBundle bundle;

  /**
   * Default constructor.
   * 
   * @param parent The InternalInterfaceGeo
   * @param dlg .
   * @param modal .
   */
  public GeneratingCavendishhDialog(InternalInterface parent, CavendishDialog dlg, boolean modal) {
    super(parent.getOwner(), modal);
    this.intFrame = parent;
    this.dlg = dlg;
    // this.bundle =
    // ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.DrawingAreaJogl",
    // intFrame.getOwner().getLocale());
  }

  /**
   * The ren method.
   */
  public void run() {
    initComponents();
  }

  // labels
  private JLabel label1;

  // buttons
  private JButton cancelButton;

  /**
   * 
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

    this.setResizable(false);
    this.setTitle("");
    this.setLocationRelativeTo(this.intFrame.getOwner());
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    getContentPane().setLayout(null);

    // label 1
    label1 = new JLabel();
    label1.setText("Generating Mesh...");
    label1.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(label1);
    label1.setBounds(20, 30, 150, 25);

    // close button
    cancelButton = new JButton();
    cancelButton.setText("Cancel");
    cancelButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(cancelButton);
    cancelButton.setBounds(107, 105, 80, 25);
    cancelButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        dlg.cancel();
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
    // bundle = null;

  }

  /**
   * @param e
   */
  public void actionPerformed(ActionEvent e) {
    // TODO Auto-generated method stub

  }

}
