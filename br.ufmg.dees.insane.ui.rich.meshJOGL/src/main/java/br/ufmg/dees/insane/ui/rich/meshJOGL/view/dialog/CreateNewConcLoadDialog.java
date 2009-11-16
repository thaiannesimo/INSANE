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
package br.ufmg.dees.insane.ui.rich.meshJOGL.view.dialog;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.ResourceBundle;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.util.loads.PontualLoad;

/**
 * A dialog to create a new concentrated load on the element. <br>
 * @author Cordeiro, Debora 
 */
public class CreateNewConcLoadDialog extends JDialog implements ActionListener {

	private static final long	serialVersionUID	= 1L;
	public static final int		OK_OPTION			= 0;
	public static final int		CANCEL_OPTION		= 1;
	private JButton				btnOk, btnCancel;
	private boolean				existName;
	private int					optionButton		= CANCEL_OPTION;
	private JTextField			txtfName;
	private Container			container;
	private ResourceBundle		bundle;
	private LoadingElementsConcentratedDialog	dlg;
	private ArrayList<String>	loadNames;
	private JComboBox           concLoads;
	private JComboBox           loadings;
	
	private HashMap<String, ArrayList<PontualLoad>> map;

	/**
	 * Default constructor.
	 * @param intFrame The InsaneInterface
	 * @param dlg the dialog
	 */
	public CreateNewConcLoadDialog(InternalInterface intFrame, LoadingElementsConcentratedDialog dlg) {
		this.dlg = dlg;
		this.concLoads = dlg.getConcLoads();
		this.map = dlg.getConcLoadMap();
		this.loadNames = new ArrayList<String>();
		this.loadings = dlg.getLoadings();
		if (map.get(loadings.getSelectedItem()) != null) {
			for (int i = 0; i < map.get(loadings.getSelectedItem()).size(); i++) {
			loadNames.add(map.get(loadings.getSelectedItem()).get(i).getId());
			}
		}
				
		bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getLocale());
		this.setTitle("Concentrated Load");
		initialize();
		this.setLocationRelativeTo(intFrame);
		this.setDimensionComponent(this, new Dimension(290, 100));
		this.validate();
		this.setVisible(true);
	}

// ****************************************************************************

	/** Initializes the components of the dialog. */
	public void initialize() {
		Dimension dimPanel = new Dimension(290, 35);
		Dimension dimButtons = new Dimension(85, 25);
		Dimension dimTxtFields = new Dimension(200, 20);
		Dimension dimLabels = new Dimension(50, 20);
		
		Image ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		this.setIconImage(ico);

		// ----------------------------------------------------------------------
		// Labels
		JLabel lblName = new JLabel(bundle.getString("dlgMaterial_msg9"));
		this.setDimensionComponent(lblName, dimLabels);

		// ----------------------------------------------------------------------
		// TextFields
		int next = (loadNames.size() + 1);
		txtfName = new JTextField("ConcLoad" + next);
		this.setDimensionComponent(txtfName, dimTxtFields);

		// ----------------------------------------------------------------------
		// Buttons
		btnOk = new JButton(bundle.getString("btnOk"));
		this.setDimensionComponent(btnOk, dimButtons);
		btnOk.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				if (!nameExist()) {
					
					if (concLoads != null) {
						loadNames.clear();
						
						map.get((String) loadings.getSelectedItem()).add(new PontualLoad(txtfName.getText()));
						
						for (int i = 0; i < map.get(loadings.getSelectedItem()).size(); i++) {
							 loadNames.add(map.get(loadings.getSelectedItem()).get(i).getId());
						}
						
					
						concLoads.removeAllItems();
					
						for (int i = 0; i < loadNames.size(); i++) {
							concLoads.addItem(loadNames.get(i));
						}
						
						concLoads.setSelectedItem(txtfName.getText());
						concLoads.repaint();
					}
									
					
					dispose();
				} 
			}
		});

		btnCancel = new JButton(bundle.getString("btnCancel"));
		this.setDimensionComponent(btnCancel, dimButtons);
		btnCancel.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				dispose();
			}
		});
		getRootPane().setDefaultButton(btnCancel);

		// ----------------------------------------------------------------------
		// Panels
		JPanel panel1 = new JPanel();
		panel1.setLayout(new FlowLayout(FlowLayout.LEFT));
		this.setDimensionComponent(panel1, dimPanel);
		panel1.add(lblName);
		panel1.add(txtfName);

		JPanel panelButtons = new JPanel();
		panelButtons.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 0));
		this.setDimensionComponent(panelButtons, dimPanel);
		panelButtons.add(btnOk);
		panelButtons.add(btnCancel);

		// ----------------------------------------------------------------------
		// The Container
		container = getContentPane();
		container.setLayout(new BorderLayout());
		container.add(BorderLayout.CENTER, panel1);
		container.add(BorderLayout.SOUTH, panelButtons);
	}

// ****************************************************************************

	/** 
	 * Sets the dimensions for the components.
	 * @param comp The Component
	 * @param dim The Dimension
	 */
	private void setDimensionComponent(Component comp, Dimension dim) {
		comp.setSize(dim);
		comp.setPreferredSize(dim);
		comp.setMinimumSize(dim);
		comp.setMaximumSize(dim);
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public String getName() {
		return this.txtfName.getText();
	}

// ****************************************************************************

	/** 
	 * Returns the option_button.
	 * @return optionButton
	 */
	public int getOptionButton() {
		return this.optionButton;
	}

// ****************************************************************************

	
	

	/** 
	 * Verify if the name of the model already exist.
	 * @return existName
	 */
	private boolean nameExist() {
		this.existName = false;

		if (loadNames.size() != 0) {
			for (int i = 0; i < loadNames.size(); i++) {
				String name = loadNames.get(i);

				if (name.equalsIgnoreCase(txtfName.getText())) {

					String message = "There is already another concentraded load with this name.";
					JOptionPane.showMessageDialog(this, message, bundle.getString("dlgInfoMsg"), JOptionPane.INFORMATION_MESSAGE);
					existName = true;
				}
			} // end for
		}
		return this.existName;

	}
	/** 
	 * 
	 * @param e the event
	 */
	public void actionPerformed(ActionEvent e) {
		// TODO Auto-generated method stub
		
	}

} // end

