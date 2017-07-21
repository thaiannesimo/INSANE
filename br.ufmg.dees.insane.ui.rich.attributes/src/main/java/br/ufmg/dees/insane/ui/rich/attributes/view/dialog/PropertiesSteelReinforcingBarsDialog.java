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

package br.ufmg.dees.insane.ui.rich.attributes.view.dialog;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.util.LinkedList;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

import br.ufmg.dees.insane.commons.controller.Controller;
import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;

/**
 * The dialog to choose the refining method and start the mesh generation.
 * 
 * @author Pamela Nogueira and Leandro Lopes and Roque Pitangueira
 * @since 21 July 2017
 */
public class PropertiesSteelReinforcingBarsDialog extends JDialog implements ActionListener {
  
  private LinkedList<Edge> selectedBar;
  
  private static final long serialVersionUID = 1L;

  // labels
  private JLabel label1;
  private JLabel label2;

  // fields
  private DecimalField fieldArea;
  private DecimalField fieldElasticity;

  // buttons
  private JButton okButton;
  private JButton closeButton;

  // panel
  private JPanel panelCenterDecision;

  private InternalInterface intFrame;

  private Controller controller;
  
  private JCheckBox isWithBondSlip;
  private Font font= new Font("Arial", Font.PLAIN, 11);
  
  /**
   * The constructor of this class.
   * 
   * @param parent The parent.
   * @param modal The modal
   */
  public PropertiesSteelReinforcingBarsDialog(InternalInterface parent,LinkedList<Edge> selectedBar, boolean modal) {
    super(parent.getOwner(), modal);
    clearAll();
    this.intFrame = parent;
    this.controller = (Controller) ((IView) intFrame.getView()).getController();
    
    this.selectedBar = selectedBar;
    
    initComponents();
    
  }

  /**
   * Initializes the dialog's components.
   */
  public void initComponents() {
    Image ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);

    Dimension dim = new Dimension(250, 270);
    this.setSize(dim);
    this.setPreferredSize(dim);
    this.setMaximumSize(dim);
    this.setMinimumSize(dim);

    this.setResizable(false);
    this.setTitle("Steel reinforcing bars");
    this.setLocationRelativeTo(this.intFrame.getOwner());
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    getContentPane().setLayout(null);

    // panel center decision
    panelCenterDecision = new JPanel();
    panelCenterDecision.setLayout(null);
    panelCenterDecision.setBorder(BorderFactory.createTitledBorder(null, "Define properties:", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelCenterDecision.setBounds(5, 5, 240, 120);
    getContentPane().add(panelCenterDecision);

    // field area
    fieldArea = new DecimalField();
    
    if (selectedBar.get(0).getValues().containsKey(Degeneration.AREA)) {
      fieldArea.setText((String) Double.toString((double) selectedBar.get(0).getValues().get(Degeneration.AREA)));
    } else {
      fieldArea.setText("0.0");
    }
    
    fieldArea.setFont(font);
    getContentPane().add(fieldArea);
    fieldArea.setBounds(85, 30, 50, 20);
    panelCenterDecision.add(fieldArea);

    fieldArea.addFocusListener(new FocusListener() {

      public void focusGained(FocusEvent e) {
        fieldArea.setSelectionStart(0);
        fieldArea.setSelectionEnd(fieldArea.getText().length());
      }

      public void focusLost(FocusEvent e) {
        // TODO Auto-generated method stub
      }

    });

    // field elasticity
    fieldElasticity = new DecimalField();
    
    if (selectedBar.get(0).getValues().containsKey(Material.ELASTICITY)) {
      fieldElasticity.setText((String) Double.toString((double) selectedBar.get(0).getValues().get(Material.ELASTICITY)));
    } else {
      fieldElasticity.setText("0.0");
      
    }
    
    fieldElasticity.setFont(font);
    getContentPane().add(fieldElasticity);
    fieldElasticity.setBounds(85, 60, 50, 20);
    panelCenterDecision.add(fieldElasticity);

    fieldElasticity.addFocusListener(new FocusListener() {

      public void focusGained(FocusEvent e) {
        fieldElasticity.setSelectionStart(0);
        fieldElasticity.setSelectionEnd(fieldElasticity.getText().length());
      }

      public void focusLost(FocusEvent e) {
        // TODO Auto-generated method stub
      }

    });

    // label 1
    label1 = new JLabel();
    label1.setText("Area: ");
    label1.setFont(font);
    getContentPane().add(label1);
    label1.setBounds(20, 30, 50, 20);
    panelCenterDecision.add(label1);

    // label 2
    label2 = new JLabel();
    label2.setText("Elasticity: ");
    label2.setFont(font);
    getContentPane().add(label2);
    label2.setBounds(20, 60, 70, 20);
    panelCenterDecision.add(label2);
    
    // check analysis with bond-slip
    JPanel checkBondSlipPanel = new JPanel();
    checkBondSlipPanel.setLayout(new BoxLayout(checkBondSlipPanel, BoxLayout.X_AXIS));
    TitledBorder border = BorderFactory.createTitledBorder("Include bond-slip");
    border.setTitleFont(font);
    checkBondSlipPanel.setBorder(border);
    checkBondSlipPanel.setBounds(5, 135, 240, 50);
    checkBondSlipPanel.setFont(font);
    
    isWithBondSlip = new JCheckBox();
    isWithBondSlip.setText("On / Off");
    isWithBondSlip.setBounds(10, 120, 30, 20);
    isWithBondSlip.setFont(font);
    
    checkBondSlipPanel.add(isWithBondSlip);
    getContentPane().add(checkBondSlipPanel);

    // ok button
    okButton = new JButton();
    okButton.setText("OK");
    okButton.setFont(font);
    getContentPane().add(okButton);
    okButton.setBounds(40, 200, 80, 25);

    okButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {

        double area = Double.parseDouble(fieldArea.getText());
        double e = Double.parseDouble(fieldElasticity.getText());
      
        for (int i = 0; i < selectedBar.size(); i++) {
          selectedBar.get(i).setValue(Degeneration.AREA, area);
          selectedBar.get(i).setValue(Material.ELASTICITY, e);
        }
        
        controller.deSelectAll();
        clearAll();
        close();

      }
    });

    // close button
    closeButton = new JButton();
    closeButton.setText("Close");
    closeButton.setFont(font);
    getContentPane().add(closeButton);
    closeButton.setBounds(130, 200, 80, 25);
    closeButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        controller.deSelectAll();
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
  }

  /**
   * @param e The e
   */
  public void actionPerformed(ActionEvent e) {
    // TODO Auto-generated method stub

  }

}