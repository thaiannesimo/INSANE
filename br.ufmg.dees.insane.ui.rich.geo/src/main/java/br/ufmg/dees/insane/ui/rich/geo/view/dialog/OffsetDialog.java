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
package br.ufmg.dees.insane.ui.rich.geo.view.dialog;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowEvent;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import br.ufmg.dees.insane.commons.view.InternalInterface;

/**
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 08/03/2007
 * @version 12/07/2007
 */
public class OffsetDialog extends JDialog implements ActionListener {

	private static final long	serialVersionUID	= 1L;
	public static final int		OK_OPTION			= 0;
	public static final int		CANCEL_OPTION		= 1;

	private JPanel				paneMain			= null;
	private JPanel				paneRadioBtn		= null;
	private JPanel				panelImput			= null;
	private JPanel				panelButtons		= null;

	private JRadioButton		rbtnAxisX			= null;
	private JRadioButton		rbtnAxisY			= null;
	private JRadioButton		rbtnAxisZ			= null;

	private JTextField			txtfNumCopies		= null;
	private JTextField			txtfDistance		= null;

	private JButton				btnOk				= null;
	private JButton				btnCancel			= null;
	private int					option_Button		= CANCEL_OPTION;

	private JLabel				lblNumCopy			= null;
	private JLabel				lblDistance			= null;

	private int					ncopy;
	private String				axisDir;
	private double				dist;

	private ResourceBundle		bundle;

	private InternalInterface	intFrame;

// ****************************************************************************

	/** The default constructor. */
	public OffsetDialog(InternalInterface parent) {
		this.intFrame = parent;
		this.axisDir = "Z";
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
		initialize();
	}

	/**
	 * This method initializes this
	 * @return void
	 */
	private void initialize() {
		// {"dlgOffSet_msg1", "Cópia Paralela"},
		this.setTitle(bundle.getString("dlgOffSet_msg1"));
		this.setResizable(false);
		this.setModal(true);
		this.setPreferredSize(new Dimension(200, 200));
		this.setBounds(new Rectangle(0, 0, 200, 200));
		// **** this.setName("dlgCopias");
		this.setMinimumSize(new Dimension(200, 180));
		this.setMaximumSize(new Dimension(200, 180));
		this.setContentPane(getPaneMain());
		this.setLocationRelativeTo(intFrame);
		this.validate();
		this.setVisible(true);
		this.setAlwaysOnTop(true);
	}

	/**
	 * This method initializes paneMain
	 * @return javax.swing.JPanel
	 */
	private JPanel getPaneMain() {
		if (paneMain == null) {
			paneMain = new JPanel();
			paneMain.setLayout(new BoxLayout(getPaneMain(), BoxLayout.Y_AXIS));
			paneMain.setPreferredSize(new Dimension(200, 200));
			paneMain.add(getPaneRadioBtn(), null);
			paneMain.add(getPanelImput(), null);
			paneMain.add(getPanelButtons(), null);
		}
		return paneMain;
	}

	/**
	 * This method initializes paneRadioBtn
	 * @return javax.swing.JPanel
	 */
	private JPanel getPaneRadioBtn() {
		if (paneRadioBtn == null) {
			FlowLayout flowLayout = new FlowLayout();
			flowLayout.setHgap(25);
			flowLayout.setVgap(0);
			paneRadioBtn = new JPanel();
			paneRadioBtn.setPreferredSize(new Dimension(150, 30));
			paneRadioBtn.setLayout(flowLayout);
			// {"dlgOffSet_msg8", "Eixo"},
			paneRadioBtn.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgOffSet_msg8")));
			ButtonGroup btn_grupo = new ButtonGroup();
			btn_grupo.add(getRbtnAxisX());
			btn_grupo.add(getRbtnAxisY());
			btn_grupo.add(getRbtnAxisZ());
			paneRadioBtn.add(getRbtnAxisX(), null);
			paneRadioBtn.add(getRbtnAxisY(), null);
			paneRadioBtn.add(getRbtnAxisZ(), null);
		}
		return paneRadioBtn;
	}

	/**
	 * This method initializes rbtnAxisX
	 * @return javax.swing.JRadioButton
	 */
	private JRadioButton getRbtnAxisX() {
		if (rbtnAxisX == null) {
			rbtnAxisX = new JRadioButton();
			rbtnAxisX.setText("X");
			rbtnAxisX.addActionListener(this);
		}
		return rbtnAxisX;
	}

	/**
	 * This method initializes rbtnAxisY
	 * @return javax.swing.JRadioButton
	 */
	private JRadioButton getRbtnAxisY() {
		if (rbtnAxisY == null) {
			rbtnAxisY = new JRadioButton();
			rbtnAxisY.setText("Y");
			rbtnAxisY.addActionListener(this);
		}
		return rbtnAxisY;
	}

	/**
	 * This method initializes rbtnAxisZ
	 * @return javax.swing.JRadioButton
	 */
	private JRadioButton getRbtnAxisZ() {
		if (rbtnAxisZ == null) {
			rbtnAxisZ = new JRadioButton();
			rbtnAxisZ.setText("Z");
			rbtnAxisZ.addActionListener(this);
			rbtnAxisZ.setSelected(true);
		}
		return rbtnAxisZ;
	}

	/**
	 * This method initializes panelImput
	 * @return javax.swing.JPanel
	 */
	private JPanel getPanelImput() {
		if (panelImput == null) {
			GridLayout gridLayout = new GridLayout();
			gridLayout.setRows(2);
			gridLayout.setHgap(5);
			gridLayout.setVgap(5);
			gridLayout.setColumns(2);
			lblDistance = new JLabel();
			// {"dlgOffSet_msg2", "Distância (+/-)"},
			lblDistance.setText(bundle.getString("dlgOffSet_msg2"));
			lblDistance.setHorizontalAlignment(SwingConstants.LEFT);
			lblDistance.setHorizontalTextPosition(SwingConstants.LEFT);
			lblDistance.setPreferredSize(new Dimension(80, 20));
			lblNumCopy = new JLabel();
			// {"dlgOffSet_msg3", "Num. de cópias"},
			lblNumCopy.setText(bundle.getString("dlgOffSet_msg3"));
			lblNumCopy.setPreferredSize(new Dimension(80, 20));
			lblNumCopy.setHorizontalAlignment(SwingConstants.LEFT);
			lblNumCopy.setHorizontalTextPosition(SwingConstants.LEFT);
			lblNumCopy.setVisible(true);
			panelImput = new JPanel();
			panelImput.setLayout(gridLayout);
			panelImput.setPreferredSize(new Dimension(150, 55));
			// {"dlgOffSet_msg4", "Características"},
			panelImput.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgOffSet_msg4")));
			panelImput.setForeground(Color.black);
			panelImput.add(lblNumCopy, null);
			panelImput.add(getTxtfNumCopies(), null);
			panelImput.add(lblDistance, null);
			panelImput.add(getTxtfDistance(), null);
		}
		return panelImput;
	}

	/**
	 * This method initializes txtfNumCopies
	 * @return javax.swing.JTextField
	 */
	private JTextField getTxtfNumCopies() {
		if (txtfNumCopies == null) {
			txtfNumCopies = new JTextField();
			txtfNumCopies.setPreferredSize(new Dimension(80, 20));
			txtfNumCopies.setText("1");
		}
		return txtfNumCopies;
	}

	/**
	 * This method initializes panelButtons
	 * @return javax.swing.JPanel
	 */
	private JPanel getPanelButtons() {
		if (panelButtons == null) {
			FlowLayout flowLayout1 = new FlowLayout();
			flowLayout1.setHgap(10);
			flowLayout1.setVgap(5);
			panelButtons = new JPanel();
			panelButtons.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
			panelButtons.setPreferredSize(new Dimension(150, 15));
			panelButtons.setLayout(flowLayout1);
			panelButtons.add(getBtnOk(), null);
			panelButtons.add(getBtnCancel(), null);
		}
		return panelButtons;
	}

	/**
	 * This method initializes btnOk
	 * @return javax.swing.JButton
	 */
	private JButton getBtnOk() {
		if (btnOk == null) {
			btnOk = new JButton();
			btnOk.setText(bundle.getString("btnOk"));
			btnOk.setPreferredSize(new Dimension(85, 25));
			btnOk.addActionListener(this);
			getRootPane().setDefaultButton(btnOk);
		}
		return btnOk;
	}

	/**
	 * This method initializes btnCancel
	 * @return javax.swing.JButton
	 */
	private JButton getBtnCancel() {
		if (btnCancel == null) {
			btnCancel = new JButton();
			btnCancel.setText(bundle.getString("btnCancel"));
			btnCancel.setPreferredSize(new Dimension(85, 25));
			btnCancel.addActionListener(this);
		}
		return btnCancel;
	}

	/**
	 * This method initializes txtfDistance
	 * @return javax.swing.JTextField
	 */
	private JTextField getTxtfDistance() {
		if (txtfDistance == null) {
			txtfDistance = new JTextField();
			txtfDistance.setText("-3.0");
			txtfDistance.setPreferredSize(new Dimension(80, 20));
		}
		return txtfDistance;
	}

// ****************************************************************************

	public void actionPerformed(ActionEvent e) {

		if (e.getSource() == btnOk) {
			try {
				ncopy = Integer.valueOf(this.txtfNumCopies.getText());
				dist = Double.valueOf(this.txtfDistance.getText());
				this.option_Button = OK_OPTION;
				this.setVisible(false);
			} catch (Exception exc) {
				JOptionPane.showMessageDialog(this, bundle.getString("dlgAlertMsg2"), bundle.getString("dlgAlertMsg1"), JOptionPane.INFORMATION_MESSAGE);
				txtfNumCopies.requestFocus();
			}
		} else if (e.getSource() == rbtnAxisX) {
			this.axisDir = "X";
		} else if (e.getSource() == rbtnAxisY) {
			this.axisDir = "Y";
		} else if (e.getSource() == rbtnAxisZ) {
			this.axisDir = "Z";
		} else {
			this.option_Button = CANCEL_OPTION;
			this.ncopy = 0;
			this.dist = 0;
			this.setVisible(false);
		}
	}

// ****************************************************************************

	/** Return the button (Ok or Cancel) that was pressed. */
	public int getOptionButton() {
		return this.option_Button;
	}

// ****************************************************************************

	/** Closes the dialog. */
	public void windowClosing(WindowEvent e) {
		System.exit(0);
	}

// ****************************************************************************

	/** Return the number of copies. */
	public int getNumCopies() {
		return this.ncopy;
	}

	/** Return the distance between the copies. */
	public double getDistance() {
		return this.dist;
	}

	/** Return the axis direction of the copie. */
	public String getAxisDirecion() {
		return this.axisDir;
	}

// ****************************************************************************
}// end of this class
