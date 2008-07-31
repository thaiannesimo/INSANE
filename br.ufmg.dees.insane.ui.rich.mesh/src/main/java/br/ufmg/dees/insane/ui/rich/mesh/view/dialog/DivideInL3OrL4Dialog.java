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
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JRadioButton;

import br.ufmg.dees.insane.commons.view.InternalInterface;

/**
 * This class represents a dialog to choose the type of element (L3 or L4).
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 08/11/2007
 * @version 08/11/2007
 */
public class DivideInL3OrL4Dialog extends JDialog implements ActionListener {

	private static final long	serialVersionUID	= 1L;
	public static final int		OK_OPTION			= 0;
	public static final int		CANCEL_OPTION		= 1;

	private JPanel				panelMain			= null;
	private JPanel				panelButtons		= null;

	private JButton				btnOk				= null;
	private JButton				btnCancel			= null;
	private int					optionButton		= CANCEL_OPTION;

	private JRadioButton		rdbL3, rdbL4;

	private int					nParts;

	private InternalInterface	intFrame;

	private ResourceBundle		bundle;

// ****************************************************************************

	/**
	 * Default constructor.
	 * @param parent The InternalInterface
	 */
	public DivideInL3OrL4Dialog(InternalInterface parent) {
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
		this.setTitle(bundle.getString("dlgL3OrL4_msg1"));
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
			panelMain.add(getPanelFeatures(), BorderLayout.CENTER);
			panelMain.add(getPanelButtons(), BorderLayout.SOUTH);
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
		JPanel panelFeatures = new JPanel();
		panelFeatures.setPreferredSize(new Dimension(150, 120));
		panelFeatures.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgL3OrL4_msg2")));
		panelFeatures.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 0));

		rdbL3 = new JRadioButton(bundle.getString("dlgL3OrL4_msg3"));
		rdbL3.setSelected(true);
		rdbL4 = new JRadioButton(bundle.getString("dlgL3OrL4_msg4"));

		ButtonGroup btnGrupo = new ButtonGroup();
		btnGrupo.add(rdbL3);
		btnGrupo.add(rdbL4);

		panelFeatures.add(rdbL3);
		panelFeatures.add(rdbL4);

		return panelFeatures;
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void actionPerformed(ActionEvent e) {

		if (e.getSource() == btnOk) {
			if (rdbL3.isSelected()) {
				nParts = 2;
			} else {
				nParts = 3;
			}

			this.optionButton = OK_OPTION;
			this.setVisible(false);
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
} // end of this class
