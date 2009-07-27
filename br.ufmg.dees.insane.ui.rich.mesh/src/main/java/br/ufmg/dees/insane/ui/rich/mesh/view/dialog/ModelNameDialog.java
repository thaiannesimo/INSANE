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

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.ResourceBundle;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.prep.ModelList;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;

/**
 * A dialog to read the model name. <br>
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since november 2006
 * @version 22/08/2007
 */
public class ModelNameDialog extends JDialog implements ActionListener {

// -----------------------------------------------------------------------------
// Campos
// -----------------------------------------------------------------------------

	private static final long	serialVersionUID	= 1L;
	public static final int		OK_OPTION			= 0;
	public static final int		CANCEL_OPTION		= 1;
	private JButton				btnOk, btnCancel;
	private boolean				existModel;
	private int					optionButton		= CANCEL_OPTION;
	private JTextField			txtfModel;
	private Container			container;
	private InsaneInterface		frame;
	private ResourceBundle		bundle;

// -----------------------------------------------------------------------------
// Construtor
// -----------------------------------------------------------------------------
	/**
	 * Default constructor.
	 * @param owner The JFrame
	 */
	public ModelNameDialog(JFrame owner) {
		super(owner, null, true);
		this.frame = (InsaneInterface) owner;
		bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", frame.getLocale());
		this.setTitle(bundle.getString("dlgModelName_msg0"));
		initialize();
		this.setDimensionComponent(this, new Dimension(240, 100));
		this.setLocationRelativeTo(null);
		this.setVisible(true);
	}

// ****************************************************************************

	/** Initializes the components of the dialog. */
	public void initialize() {
		Dimension dimPanel = new Dimension(240, 35);
		Dimension dimButtons = new Dimension(85, 25);
		Dimension dimTxtFields = new Dimension(30, 20);
		Dimension dimLabels = new Dimension(40, 20);

		int nmdl = ModelList.getMeshModelList().size() + 1;

		// ----------------------------------------------------------------------
		// TextFields
		txtfModel = new JTextField(bundle.getString("dlgModelName_msg4") + nmdl, 15);
		this.setDimensionComponent(txtfModel, dimTxtFields);

		// ----------------------------------------------------------------------
		// Labels
		JLabel lblModel = new JLabel(bundle.getString("dlgModelName_msg2"));
		this.setDimensionComponent(lblModel, dimLabels);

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
		panel1.add(lblModel);
		panel1.add(txtfModel);

		JPanel panelButtons = new JPanel();
		panelButtons.setLayout(new FlowLayout(FlowLayout.CENTER));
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

	/**
	 * @return txtfModel.getText()
	 */
	public String getModelName() {
		return this.txtfModel.getText();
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
			if (!modelNameExist()) {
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

	/** Verify if the name of the model already exist. 
	 * @return existModel
	 */
	private boolean modelNameExist() {
		this.existModel = false;
		ArrayList<MeshPrepModel> lista = ModelList.getMeshModelList();

		if (lista.size() != 0) {
			for (int i = 0; i < lista.size(); i++) {
				MeshPrepModel mdl = (MeshPrepModel) ModelList.getMeshModelList().get(i);

				if (mdl.getName().equalsIgnoreCase(txtfModel.getText())) {

					String message = bundle.getString("dlgModelName_msg3");
					JOptionPane.showMessageDialog(frame, message, bundle.getString("dlgInfoMsg"), JOptionPane.INFORMATION_MESSAGE);
					existModel = true;
				}
			} // end for
		}
		return this.existModel;

	} // end modelNameExist()

// ****************************************************************************
} // end

