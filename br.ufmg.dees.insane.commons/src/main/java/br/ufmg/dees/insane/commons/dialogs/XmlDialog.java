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
import javax.swing.JProgressBar;
import javax.swing.WindowConstants;

/**
 * The dialog to warn the user that the mesh is being generated and to cancel
 * the process with desired.
 * 
 * @author Gabriel Neves Alves Ferreira, Roque Luiz da Silva Pitangueira, Samuel
 *         Silva Penna.
 * @since March, 2015.
 */
public class XmlDialog extends JDialog implements ActionListener, Runnable {

  private static final long serialVersionUID = 1L;

  private Thread thread;
  private InternalInterface intFrame;
  private Boolean isLoad = false;
  private Boolean isSave = false;

  /**
   * Default constructor.
   * 
   * @param parent
   * @param thread
   * @param modal
   */
  public XmlDialog(InternalInterface parent, Thread thread, boolean modal) {
    super(parent.getOwner(), modal);
    this.intFrame = parent;
    this.thread = thread;
  }

  /**
   * The run method.
   */
  public void run() {
    try {
      initComponents();
    } catch (Exception e) {
      setEnabled(true);
      setVisible(true);
      this.setAlwaysOnTop(true);

      throw new RuntimeException();
    }
  }

  // labels
  private JLabel label1;

  // buttons
  private JButton cancelButton;

  // bars
  private JProgressBar progressBar;

  /**
   * Initializes the dialog's components.
   */
  public void initComponents() {

    Image ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);

    Dimension dim = new Dimension(300, 165);
    this.setSize(dim);
    this.setPreferredSize(dim);
    this.setMaximumSize(dim);
    this.setMinimumSize(dim);

    this.setResizable(false);

    if (isSave) {
      this.setTitle("Save");
    }

    if (isLoad) {
      this.setTitle("Load");
    }

    this.setLocationRelativeTo(this.intFrame.getOwner());
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    getContentPane().setLayout(null);

    // label 1
    label1 = new JLabel();
    label1.setText("Processing...");
    label1.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(label1);
    label1.setBounds(20, 30, 150, 25);

    // progress bar
    progressBar = new JProgressBar();
    progressBar.setIndeterminate(true);
    progressBar.setBounds(60, 65, 180, 15);
    getContentPane().add(progressBar);

    // close button
    cancelButton = new JButton();
    cancelButton.setText("Cancel");
    cancelButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(cancelButton);
    cancelButton.setBounds(110, 105, 80, 25);
    cancelButton.addActionListener(new ActionListener() {

      @SuppressWarnings("deprecation")
      public void actionPerformed(ActionEvent event) {
        thread.stop();
        clearAll();
        close();
      }
    });

    throw new RuntimeException();

  }

  /**
   * Set if the action is a loading one.
   * 
   * @param isLoad if it's load.
   */
  public void setIsLoad(Boolean isLoad) {
    this.isLoad = isLoad;
  }

  /**
   * Set if the action is a saving one.
   * 
   * @param isSave if it's save.
   */
  public void setIsSave(Boolean isSave) {
    this.isSave = isSave;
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
    thread = null;
  }

  /**
   * @param e
   */
  public void actionPerformed(ActionEvent e) {
    // TODO Auto-generated method stub

  }
}