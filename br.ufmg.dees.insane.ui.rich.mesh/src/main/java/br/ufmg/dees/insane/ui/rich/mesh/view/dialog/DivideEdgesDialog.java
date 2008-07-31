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
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Point;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import br.ufmg.dees.insane.commons.view.InternalInterface;

/**
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 08/03/2007
 * @version 22/08/2007
 */
public class DivideEdgesDialog extends JDialog implements ActionListener {

	private static final long	serialVersionUID	= 1L;
	public static final int		OK_OPTION			= 0;
	public static final int		CANCEL_OPTION		= 1;

	private JPanel				panelMain			= null;
	private JPanel				panelButtons		= null;
	private JPanel				panelFeatures		= null;
	private JPanel				panelDivide			= null;

	private JButton				btnOk				= null;
	private JButton				btnCancel			= null;
	private int					optionButton		= CANCEL_OPTION;

	private JLabel				lblDivide			= null;
	private JLabel				lblSegments			= null;

	private JTextField			txtfParts			= null;

	private int					nParts;

	private InternalInterface	intFrame;

	private ResourceBundle		bundle;

// ****************************************************************************

	/**
	 * Default constructor.
	 * @param parent The InternalInterface
	 */
	public DivideEdgesDialog(InternalInterface parent) {
		this.intFrame = parent;
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
		initialize();
	}

	/**
	 * This method initializes this.
	 */
	private void initialize() {
		this.setResizable(false);
		this.setSize(new Dimension(210, 120));
		this.setLocation(new Point(0, 0));
		this.setModal(true);
		// {"dlgDivide_msg1", "Dividir"},
		this.setTitle(bundle.getString("dlgDivide_msg1"));
		this.setMaximumSize(new Dimension(210, 120));
		this.setPreferredSize(new Dimension(210, 120));
		this.setMinimumSize(new Dimension(210, 120));
		this.setContentPane(getPanelMain());
		this.setLocationRelativeTo(intFrame);
		this.validate();
		this.setVisible(true);
		this.setAlwaysOnTop(true);
	}

	/**
	 * This method initializes panelMain.
	 * @return javax.swing.JPanel
	 */
	private JPanel getPanelMain() {
		if (panelMain == null) {
			panelMain = new JPanel();
			panelMain.setPreferredSize(new Dimension(150, 150));
			panelMain.setLayout(new BorderLayout());
			panelMain.add(getPanelButtons(), BorderLayout.SOUTH);
			panelMain.add(getPanelFeatures(), BorderLayout.CENTER);
		}
		return panelMain;
	}

	/**
	 * This method initializes panelButtons.
	 * @return javax.swing.JPanel
	 */
	private JPanel getPanelButtons() {
		if (panelButtons == null) {
			FlowLayout flowLayout = new FlowLayout();
			flowLayout.setHgap(15);
			panelButtons = new JPanel();
			panelButtons.setLayout(flowLayout);
			panelButtons.setPreferredSize(new Dimension(150, 35));
			panelButtons.add(getBtnOk(), null);
			panelButtons.add(getBtnCancel(), null);
		}
		return panelButtons;
	}

	/**
	 * This method initializes btnOk.
	 * @return javax.swing.JButton
	 */
	private JButton getBtnOk() {
		if (btnOk == null) {
			btnOk = new JButton();
			btnOk.setPreferredSize(new Dimension(85, 25));
			btnOk.setText(bundle.getString("btnOk"));
			btnOk.addActionListener(this);
			getRootPane().setDefaultButton(btnOk);
		}
		return btnOk;
	}

	/**
	 * This method initializes btnCancel.
	 * @return javax.swing.JButton
	 */
	private JButton getBtnCancel() {
		if (btnCancel == null) {
			btnCancel = new JButton();
			btnCancel.setPreferredSize(new Dimension(85, 25));
			btnCancel.setText(bundle.getString("btnCancel"));
			btnCancel.addActionListener(this);
		}
		return btnCancel;
	}

	/**
	 * This method initializes panelFeatures.
	 * @return javax.swing.JPanel
	 */
	private JPanel getPanelFeatures() {
		if (panelFeatures == null) {
			lblSegments = new JLabel();
			// {"dlgDivide_msg2", "Segmentos"},
			lblSegments.setText(bundle.getString("dlgDivide_msg2"));
			lblSegments.setPreferredSize(new Dimension(70, 20));
			lblDivide = new JLabel();
			// {"dlgDivide_msg3", "Dividir em"},
			lblDivide.setText(bundle.getString("dlgDivide_msg3"));
			lblDivide.setPreferredSize(new Dimension(65, 20));
			panelFeatures = new JPanel();
			panelFeatures.setPreferredSize(new Dimension(150, 120));
			// {"dlgDivide_msg4", "Caracter�sticas"},
			panelFeatures.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgDivide_msg4")));
			panelFeatures.setLayout(new BoxLayout(getPanelFeatures(), BoxLayout.Y_AXIS));
			panelFeatures.add(getPanelDivide(), null);
		}
		return panelFeatures;
	}

	/**
	 * This method initializes txtfParts.
	 * @return javax.swing.JTextField
	 */
	private JTextField getTxtfParts() {
		if (txtfParts == null) {
			txtfParts = new JTextField();
			txtfParts.setText("4");
			txtfParts.setPreferredSize(new Dimension(35, 20));
		}
		return txtfParts;
	}

	/**
	 * This method initializes panelDivide.
	 * @return javax.swing.JPanel
	 */
	private JPanel getPanelDivide() {
		if (panelDivide == null) {
			FlowLayout flowLayout1 = new FlowLayout();
			flowLayout1.setAlignment(FlowLayout.CENTER);
			flowLayout1.setVgap(5);
			panelDivide = new JPanel();
			panelDivide.setPreferredSize(new Dimension(150, 25));
			panelDivide.setLayout(flowLayout1);
			panelDivide.add(lblDivide, null);
			panelDivide.add(getTxtfParts(), null);
			panelDivide.add(lblSegments, null);
		}
		return panelDivide;
	}

// ****************************************************************************

	
	/** {@inheritDoc} */
	public void actionPerformed(ActionEvent e) {

		if (e.getSource() == btnOk) {
			try {
				nParts = Integer.valueOf(this.txtfParts.getText());
				this.optionButton = OK_OPTION;
				this.setVisible(false);
			} catch (Exception exc) {
				String msg = bundle.getString("dlgAlertMsg7");
				JOptionPane.showMessageDialog(this, msg, bundle.getString("dlgAlertMsg1"), JOptionPane.INFORMATION_MESSAGE);
				txtfParts.requestFocus();
			}
		} else {
			this.optionButton = CANCEL_OPTION;
			this.nParts = 0;
			this.setVisible(false);
		}
	}

// ****************************************************************************

	/** 
	 * Return the button (Ok or Cancel) that was pressed. 
	 * @return optionButton
	 */
	public int getOptionButton() {
		return this.optionButton;
	}

// ****************************************************************************

	/** 
	 * Return the number of divisions.
	 * @return nParts
	 */
	public int getNumDivisions() {
		return this.nParts;
	}

// ****************************************************************************

	/** 
	 * The main method to test this dialog.
	 * @param args The String
	 */
	public static void main(String[] args) {
		DivideEdgesDialog app = new DivideEdgesDialog(null);
		app.validate();
		app.setVisible(true);
	}

// ****************************************************************************
} // end of this class
