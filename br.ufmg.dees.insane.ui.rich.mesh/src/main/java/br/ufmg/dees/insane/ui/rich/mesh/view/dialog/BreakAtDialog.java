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
import java.awt.ComponentOrientation;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import br.ufmg.dees.insane.commons.view.InternalInterface;

/**
 * Thios class represents a dialog to the Break At Command. <br>
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since October/2007
 */
public class BreakAtDialog extends JDialog implements ActionListener {

	private static final long	serialVersionUID	= 1L;
	public static final int		OK_OPTION			= 0;
	public static final int		CANCEL_OPTION		= 1;

	private JPanel				mainPanel			= null;
	private JPanel				panelBarInfo		= null;
	private JPanel				panelFeatures		= null;
	private JPanel				panelButtons		= null;
	private JPanel				panelInfo1			= null;
	private JPanel				panelInfo2			= null;
	private JPanel				panelInfo3			= null;
	private JPanel				panelDistance		= null;
	private JPanel				panelRelative		= null;

	private JButton				btnOk				= null;
	private JButton				btnCancel			= null;

	private int					optionButton		= CANCEL_OPTION;

	private JLabel				lblLenght			= null;
	private JLabel				lblStart			= null;
	private JLabel				lblEnd				= null;
	private JLabel				lblDistance			= null;
	private JLabel				lblRelative			= null;

	private JTextField			txtfLenght			= null;
	private JTextField			txtfStart			= null;
	private JTextField			txtfEnd				= null;
	private JTextField			txtfDistance		= null;

	private JCheckBox			chkMidPoint			= null;

	private JRadioButton		rdbVStart			= null;
	private JRadioButton		rdbVEnd				= null;

	private InternalInterface	intFrame;

	private int					vertexReference		= 1;

	private double				dist;

	private ResourceBundle		bundle;

/**
 * 
 * Default constructor.
 * @param parent The InternalInterface
 */
	public BreakAtDialog(InternalInterface parent) {
		this.intFrame = parent;
		bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
		initialize();
		txtfDistance.requestFocus();
	}

	/**
	 * This method initializes this dialog.
	 */
	private void initialize() {
		this.setSize(300, 270);
		this.setModal(true);
		this.setPreferredSize(new Dimension(300, 270));
		this.setMinimumSize(new Dimension(300, 270));
		this.setMaximumSize(new Dimension(300, 270));

		// {"dlgBreakAt_msg1", "Inserir"},
		this.setTitle(bundle.getString("dlgBreakAt_msg1"));
		this.setContentPane(getMainPanel());
		this.setLocationRelativeTo(intFrame);
		this.validate();
		this.setAlwaysOnTop(true);
	}

	/**
	 * This method initializes mainPanel.
	 * @return javax.swing.JPanel
	 */
	private JPanel getMainPanel() {
		if (mainPanel == null) {
			mainPanel = new JPanel();
			mainPanel.setLayout(new BorderLayout());
			mainPanel.add(getPanelBarInfo(), BorderLayout.NORTH);
			mainPanel.add(getPanelFeatures(), BorderLayout.CENTER);
			mainPanel.add(getPanelButtons(), BorderLayout.SOUTH);
		}
		return mainPanel;
	}

	/**
	 * This method initializes panelBarInfo.
	 * @return javax.swing.JPanel
	 */
	private JPanel getPanelBarInfo() {
		if (panelBarInfo == null) {
			panelBarInfo = new JPanel();
			panelBarInfo.setLayout(new BoxLayout(getPanelBarInfo(), BoxLayout.Y_AXIS));
			panelBarInfo.setPreferredSize(new Dimension(300, 115));
			// {"dlgBreakAt_msg2", "Informa��es sobre a aresta"},
			panelBarInfo.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgBreakAt_msg2")));
			panelBarInfo.add(getPanelInfo1(), null);
			panelBarInfo.add(getPanelInfo2(), null);
			panelBarInfo.add(getPanelInfo3(), null);
		}
		return panelBarInfo;
	}

	/**
	 * This method initializes panelFeatures.
	 * @return javax.swing.JPanel
	 */
	private JPanel getPanelFeatures() {
		if (panelFeatures == null) {
			panelFeatures = new JPanel();
			panelFeatures.setLayout(new BoxLayout(getPanelFeatures(), BoxLayout.Y_AXIS));
			panelFeatures.setPreferredSize(new Dimension(300, 60));
			// {"dlgBreakAt_msg3", "Caracter�sticas"},
			panelFeatures.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgBreakAt_msg3")));
			panelFeatures.add(getPanelDistance(), null);
			panelFeatures.add(getPanelRelative(), null);
		}
		return panelFeatures;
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
			panelButtons.setPreferredSize(new Dimension(300, 35));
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
	 * This method initializes panelInfo1.
	 * @return javax.swing.JPanel
	 */
	private JPanel getPanelInfo1() {
		if (panelInfo1 == null) {
			FlowLayout flowLayout1 = new FlowLayout();
			flowLayout1.setAlignment(FlowLayout.LEFT);
			lblLenght = new JLabel();
			// {"dlgBreakAt_msg4", "Comprimento"},
			lblLenght.setText(bundle.getString("dlgBreakAt_msg4"));
			lblLenght.setPreferredSize(new Dimension(80, 20));
			lblLenght.setHorizontalAlignment(SwingConstants.LEFT);
			panelInfo1 = new JPanel();
			panelInfo1.setLayout(flowLayout1);
			panelInfo1.setPreferredSize(new Dimension(300, 30));
			panelInfo1.add(lblLenght, null);
			panelInfo1.add(getTxtfLenght(), null);
		}
		return panelInfo1;
	}

	/**
	 * This method initializes panelInfo2.
	 * @return javax.swing.JPanel
	 */
	private JPanel getPanelInfo2() {
		if (panelInfo2 == null) {
			FlowLayout flowLayout2 = new FlowLayout();
			flowLayout2.setAlignment(FlowLayout.LEFT);
			lblStart = new JLabel();
			// {"dlgBreakAt_msg5", "In�cio"},
			lblStart.setText(bundle.getString("dlgBreakAt_msg5"));
			lblStart.setPreferredSize(new Dimension(80, 20));
			lblStart.setHorizontalAlignment(SwingConstants.LEFT);
			panelInfo2 = new JPanel();
			panelInfo2.setLayout(flowLayout2);
			panelInfo2.setPreferredSize(new Dimension(300, 30));
			panelInfo2.add(lblStart, null);
			panelInfo2.add(getTxtfStart(), null);
		}
		return panelInfo2;
	}

	/**
	 * This method initializes panelInfo3.
	 * @return javax.swing.JPanel
	 */
	private JPanel getPanelInfo3() {
		if (panelInfo3 == null) {
			FlowLayout flowLayout3 = new FlowLayout();
			flowLayout3.setAlignment(FlowLayout.LEFT);
			lblEnd = new JLabel();
			// {"dlgBreakAt_msg6", "Fim"},
			lblEnd.setText(bundle.getString("dlgBreakAt_msg6"));
			lblEnd.setPreferredSize(new Dimension(80, 20));
			lblEnd.setHorizontalAlignment(SwingConstants.LEFT);
			panelInfo3 = new JPanel();
			panelInfo3.setLayout(flowLayout3);
			panelInfo3.setPreferredSize(new Dimension(300, 30));
			panelInfo3.add(lblEnd, null);
			panelInfo3.add(getTxtfEnd(), null);
		}
		return panelInfo3;
	}

	/**
	 * This method initializes panelDistance.
	 * @return javax.swing.JPanel
	 */
	private JPanel getPanelDistance() {
		if (panelDistance == null) {
			lblDistance = new JLabel();
			// {"dlgBreakAt_msg7", "Dist�ncia"}
			lblDistance.setText(bundle.getString("dlgBreakAt_msg7"));
			lblDistance.setPreferredSize(new Dimension(60, 20));
			FlowLayout flowLayout4 = new FlowLayout();
			flowLayout4.setAlignment(FlowLayout.LEFT);
			flowLayout4.setVgap(5);
			panelDistance = new JPanel();
			panelDistance.setLayout(flowLayout4);
			panelDistance.setPreferredSize(new Dimension(300, 30));
			panelDistance.add(lblDistance, null);
			panelDistance.add(getTxtfDistance(), null);
			panelDistance.add(getChkMidPoint(), null);
		}
		return panelDistance;
	}

	/**
	 * This method initializes chkMidPoint.
	 * @return javax.swing.JCheckBox
	 */
	private JCheckBox getChkMidPoint() {
		if (chkMidPoint == null) {
			chkMidPoint = new JCheckBox();
			chkMidPoint.setPreferredSize(new Dimension(100, 20));
			// {"dlgBreakAt_msg8", "Meio"}
			chkMidPoint.setText(bundle.getString("dlgBreakAt_msg8"));
			chkMidPoint.setMnemonic(KeyEvent.VK_UNDEFINED);
			chkMidPoint.setSelected(false);
			chkMidPoint.addActionListener(this);
		}
		return chkMidPoint;
	}

	/**
	 * This method initializes panelRelative.
	 * @return javax.swing.JPanel
	 */
	private JPanel getPanelRelative() {
		if (panelRelative == null) {
			FlowLayout flowLayout5 = new FlowLayout();
			flowLayout5.setAlignment(FlowLayout.LEFT);
			lblRelative = new JLabel();
			// {"dlgBreakAt_msg9", "Relativo a"},
			lblRelative.setText(bundle.getString("dlgBreakAt_msg9"));
			lblRelative.setPreferredSize(new Dimension(70, 20));
			panelRelative = new JPanel();
			panelRelative.setLayout(flowLayout5);
			panelRelative.setPreferredSize(new Dimension(300, 30));
			panelRelative.add(lblRelative, null);
			ButtonGroup btnGrupo = new ButtonGroup();
			btnGrupo.add(getRdbVStart());
			btnGrupo.add(getRdbVEnd());
			panelRelative.add(getRdbVStart(), null);
			panelRelative.add(getRdbVEnd(), null);
		}
		return panelRelative;
	}

	/**
	 * This method initializes txtfLenght.
	 * @return javax.swing.JTextField
	 */
	private JTextField getTxtfLenght() {
		if (txtfLenght == null) {
			txtfLenght = new JTextField();
			txtfLenght.setPreferredSize(new Dimension(180, 20));
			txtfLenght.setHorizontalAlignment(SwingConstants.LEFT);
			txtfLenght.setComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);
			txtfLenght.setEditable(false);
		}
		return txtfLenght;
	}

	/**
	 * This method initializes txtfStart.
	 * @return javax.swing.JTextField
	 */
	private JTextField getTxtfStart() {
		if (txtfStart == null) {
			txtfStart = new JTextField();
			txtfStart.setPreferredSize(new Dimension(180, 20));
			txtfStart.setComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);
			txtfStart.setEditable(false);
		}
		return txtfStart;
	}

	/**
	 * This method initializes txtfEnd.
	 * @return javax.swing.JTextField
	 */
	private JTextField getTxtfEnd() {
		if (txtfEnd == null) {
			txtfEnd = new JTextField();
			txtfEnd.setPreferredSize(new Dimension(180, 20));
			txtfEnd.setComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);
			txtfEnd.setEditable(false);
		}
		return txtfEnd;
	}

	/**
	 * This method initializes txtfDistance.
	 * @return javax.swing.JTextField
	 */
	private JTextField getTxtfDistance() {
		if (txtfDistance == null) {
			txtfDistance = new JTextField();
			txtfDistance.setPreferredSize(new Dimension(80, 20));
			txtfDistance.setHorizontalAlignment(SwingConstants.LEFT);
			txtfDistance.setComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);
			txtfDistance.setText("1.0");
		}
		return txtfDistance;
	}

	/**
	 * This method initializes rdbVStart.
	 * @return javax.swing.JRadioButton
	 */
	private JRadioButton getRdbVStart() {
		if (rdbVStart == null) {
			rdbVStart = new JRadioButton();
			// {"dlgBreakAt_msg10", "V�rtice Inicial"},
			rdbVStart.setText(bundle.getString("dlgBreakAt_msg10"));
			rdbVStart.setSelected(true);
			rdbVStart.addActionListener(this);
		}
		return rdbVStart;
	}

	/**
	 * This method initializes rdbVEnd.
	 * @return javax.swing.JRadioButton
	 */
	private JRadioButton getRdbVEnd() {
		if (rdbVEnd == null) {
			rdbVEnd = new JRadioButton();
			// {"dlgBreakAt_msg11", "V�rtice Final"},
			rdbVEnd.setText(bundle.getString("dlgBreakAt_msg11"));
			rdbVEnd.addActionListener(this);
		}
		return rdbVEnd;
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void actionPerformed(ActionEvent e) {

		if (e.getSource() == btnOk) {
			try {
				dist = Double.valueOf(this.txtfDistance.getText());
				double max = Double.valueOf(this.txtfLenght.getText());
				if (dist > max) {
					this.setVisible(true);
					// {"dlgBreakAt_msg12", "Dist�ncia relativa > comprimento
					// da aresta."},
					String msg = bundle.getString("dlgBreakAt_msg12");
					JOptionPane.showMessageDialog(this, msg, bundle.getString("dlgAlertMsg1"), JOptionPane.INFORMATION_MESSAGE);
					txtfDistance.requestFocus();
				} else {
					this.optionButton = OK_OPTION;
					this.setVisible(false);
				}

			} catch (Exception exc) {
				// {"dlgBreakAt_msg13", "O valor n�o � v�lido.
				// Verifique."},
				String msg = bundle.getString("dlgBreakAt_msg13");
				JOptionPane.showMessageDialog(this, msg, bundle.getString("dlgAlertMsg1"), JOptionPane.INFORMATION_MESSAGE);
				txtfDistance.requestFocus();
			}
		} else if (e.getSource() == rdbVStart) {
			this.vertexReference = 1;
		} else if (e.getSource() == rdbVEnd) {
			this.vertexReference = 2;
		} else if (e.getSource() == chkMidPoint) {
			if (chkMidPoint.isSelected()) {
				double mid = Double.valueOf(this.txtfLenght.getText()) / 2;
				txtfDistance.setText(Double.toString(mid));
			} else {
				txtfDistance.setText("1.0");
			}
		} else {
			this.optionButton = CANCEL_OPTION;
			this.setVisible(false);
		}
	}

// ****************************************************************************

	/** 
	 * Return the relative distance.
	 * @return dist
	 */
	public double getRelativeDistance() {
		return this.dist;
	}

// ****************************************************************************

	/** 
	 * Return the reference vertex option. 
	 * @return vertexReference
	 */
	public int getReferenceVertex() {
		return this.vertexReference;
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
	 * Return the break option.
	 * @return chkMidPoint
	 */
	public JCheckBox getMidPointOption() {
		return this.chkMidPoint;
	}

// ****************************************************************************

	/**
	 * @param len The string Lenght.
	 */
	public void setEdgeLenght(String len) {
		this.txtfLenght.setText(len);
	}

// ****************************************************************************

	/**
	 * @param vS The string vS.
	 */
	public void setEdgeVStart(String vS) {
		this.txtfStart.setText(vS);
	}

// ****************************************************************************

	/**
	 * @param vE The string vE.
	 */
	public void setEdgeVEnd(String vE) {
		this.txtfEnd.setText(vE);
	}

// ****************************************************************************

	/**
	 * @param args xxx
	 */
	public static void main(String[] args) {
		BreakAtDialog dlg = new BreakAtDialog(null);
		dlg.setVisible(true);
	}

// ****************************************************************************
}
