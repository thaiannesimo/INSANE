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

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ResourceBundle;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import br.ufmg.dees.insane.commons.view.InsaneInterface;

/**
 * A dialog to read the material name. <br>
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 29/09/2007
 * @version 04/10/2007
 */
public class MaterialNameDialog extends JDialog implements ActionListener {

// -----------------------------------------------------------------------------
// Fields
// -----------------------------------------------------------------------------

	private static final long	serialVersionUID	= 1L;
	public static final int		OK_OPTION			= 0;
	public static final int		CANCEL_OPTION		= 1;
	private JButton				btnOk, btnCancel;
	private boolean				existName;
	private int					optionButton		= CANCEL_OPTION;
	private JTextField			txtfName;
	private Container			container;
	private ResourceBundle		bundle;
	private String[]			materialNames;
	private String				currentMatMedia;

// -----------------------------------------------------------------------------
// Constructor
// -----------------------------------------------------------------------------

	/**
	 * Default constructor.
	 * @param frame The InsaneInterface
	 * @param dlg  The JDialog
	 * @param materialNames The vector of String
	 * @param matType The String
	 */
	public MaterialNameDialog(InsaneInterface frame, JDialog dlg, String[] materialNames, String matType) {
		super(dlg, null, true);
		this.materialNames = materialNames;
		this.currentMatMedia = matType;
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", frame.getLocale());
		this.setTitle(bundle.getString("dlgMaterial_msg8"));
		initialize();
		this.setDimensionComponent(this, new Dimension(290, 100));
		this.setLocationRelativeTo(dlg);
		this.setVisible(true);
	}

// ****************************************************************************

	/** Initializes the components of the dialog. */
	public void initialize() {
		Dimension dimPanel = new Dimension(290, 35);
		Dimension dimButtons = new Dimension(85, 25);
		Dimension dimTxtFields = new Dimension(200, 20);
		Dimension dimLabels = new Dimension(50, 20);

		// ----------------------------------------------------------------------
		// Labels
		JLabel lblName = new JLabel(bundle.getString("dlgMaterial_msg9"));
		this.setDimensionComponent(lblName, dimLabels);

		// ----------------------------------------------------------------------
		// TextFields
		int next = (materialNames.length + 1);
		txtfName = new JTextField("M" + next + "-" + currentMatMedia);
		this.setDimensionComponent(txtfName, dimTxtFields);

		// ----------------------------------------------------------------------
		// Buttons
		btnOk = new JButton(bundle.getString("btnOk"));
		this.setDimensionComponent(btnOk, dimButtons);
		btnOk.addActionListener(this);

		btnCancel = new JButton(bundle.getString("btnCancel"));
		this.setDimensionComponent(btnCancel, dimButtons);
		btnCancel.addActionListener(this);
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

	/** {@inheritDoc} */
	public void actionPerformed(ActionEvent e) {

		if (e.getSource() == btnOk) {
			if (!nameExist()) {
				this.setVisible(false);
				this.optionButton = OK_OPTION;
			} else {
				this.setVisible(true);
			}
		} else {
			this.setVisible(false);
			this.optionButton = CANCEL_OPTION;
		}
	}

// ****************************************************************************

	/** 
	 * Verify if the name of the model already exist.
	 * @return existName
	 */
	private boolean nameExist() {
		this.existName = false;

		if (materialNames.length != 0) {
			for (int i = 0; i < materialNames.length; i++) {
				String name = materialNames[i];

				if (name.equalsIgnoreCase(txtfName.getText())) {

					String message = bundle.getString("dlgMaterial_msg10");
					JOptionPane.showMessageDialog(this, message, bundle.getString("dlgInfoMsg"), JOptionPane.INFORMATION_MESSAGE);
					existName = true;
				}
			} // end for
		}
		return this.existName;

	}

// ****************************************************************************
} // end

