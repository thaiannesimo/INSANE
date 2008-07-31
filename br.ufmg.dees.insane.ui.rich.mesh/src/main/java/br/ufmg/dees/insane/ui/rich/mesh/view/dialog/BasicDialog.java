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
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.ResourceBundle;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;

/**
 * This class represents a dialog to set nodal attributes.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 24/09/2007
 * @version 27/09/2007
 */
public class BasicDialog extends JDialog implements ActionListener {

	private static final long		serialVersionUID	= 1L;
	public static final int			OK_OPTION			= 0;
	public static final int			CANCEL_OPTION		= 1;
	private int						optionButton		= CANCEL_OPTION;
	private JButton					btnCancel;
	private JButton					btnOk;

	// private JLabel lbl_;
	// private JCheckBox ckb_;
	// private JTextField txtf_;

	@SuppressWarnings("unused")
	private InternalInterfaceMesh	intFrame;
	private int						w;
	private Container				container;
	private NumberFormat			nf;
	private ResourceBundle			bundle;
	// private FemModel femModel;

	//private static Dimension		dimPanelC1			= new Dimension(270, 190);
	// private static Dimension dimPanelC2 = new Dimension(70, 190);
	//private static Dimension		dimPanelImg			= new Dimension(160, 190);
	// private static Dimension dim_lbl = new Dimension(270,20);
	// private static Dimension dim_txtf = new Dimension(60,20);
	private static Dimension		dimButtons			= new Dimension(85, 25);

// ****************************************************************************

	/**
	 * Default constructor.
	 * @param parent The InternalInterfaceMesh
	 */
	public BasicDialog(InternalInterfaceMesh parent) {
		this.intFrame = parent;
		// this.femModel =
		// intFrame.getController().getMeshModel().getFemModel();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", getLocale());
		this.w = 520;
		init();
		this.setDimensionComponent(this, new Dimension(w, 290));
		this.setLocationRelativeTo(null);
		// this.setLocationRelativeTo((InsaneInterface)intFrame.getOwner());
		this.setResizable(false);
		this.setModal(true);
		this.validate();
		this.setAlwaysOnTop(true);
		this.setVisible(true);
	}

// ****************************************************************************

	/** Initializes the components of the dialog. */
	public void init() {
		nf = (DecimalFormat) NumberFormat.getNumberInstance(Locale.UK);
		nf.setMaximumFractionDigits(3);
		nf.setMinimumFractionDigits(3);

		// ----------------------------------------------------------------------

		container = getContentPane();
		// container.add(BorderLayout.CENTER, tabbedPane);
		container.add(BorderLayout.SOUTH, this.getPanelButtons());
	}

// ****************************************************************************

// ****************************************************************************

	/** Return the tab Restraints. */
//	private JPanel getPanel1() {
//		JPanel panelH = new JPanel();
//		panelH.setLayout(new BoxLayout(panelH, BoxLayout.X_AXIS));
//		this.setDimensionComponent(panelH, new Dimension(w, 190));
//
//		FlowLayout flow1;
//		flow1 = new FlowLayout();
//		flow1.setAlignment(FlowLayout.LEFT);
//		flow1.setHgap(10);
//		flow1.setVgap(10);
//
//		JPanel panelC1 = new JPanel();
//		this.setDimensionComponent(panelC1, dimPanelC1);
//		panelC1.setLayout(flow1);
//		// panelC1.add(null);
//
//		panelH.add(panelC1);
//
//		return panelH;
//	}

// ****************************************************************************

	/** Returns a panel with a image. */
//	private JPanel getImagePanel(ImageIcon img) {
//		JPanel panelImage = new JPanel();
//		this.setDimensionComponent(panelImage, dimPanelImg);
//		panelImage.setBorder(BorderFactory.createLoweredBevelBorder());
//		// panelImage.setBackground(Color.BLACK);
//		panelImage.setLayout(new GridLayout(1, 1, 2, 2));
//		panelImage.add(new JLabel(img));
//
//		return panelImage;
//	}

// ****************************************************************************

	
	/**
	 * @return panelButtons
	 */
	private JPanel getPanelButtons() {
		btnOk = new JButton(bundle.getString("btnOk"));
		this.setDimensionComponent(btnOk, dimButtons);
		btnOk.addActionListener(this);
		getRootPane().setDefaultButton(btnOk);

		btnCancel = new JButton(bundle.getString("btnCancel"));
		this.setDimensionComponent(btnCancel, dimButtons);
		btnCancel.addActionListener(this);

		FlowLayout flow = new FlowLayout();
		flow.setAlignment(FlowLayout.CENTER);
		flow.setHgap(15);

		JPanel panelButtons = new JPanel();
		this.setDimensionComponent(panelButtons, new Dimension(w, 35));
		panelButtons.setLayout(flow);

		panelButtons.add(btnOk);
		panelButtons.add(btnCancel);

		return panelButtons;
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
			try {
				this.optionButton = OK_OPTION;
				this.setVisible(false);
			} catch (Exception ex) {
				Toolkit.getDefaultToolkit().beep();
				String msg = bundle.getString("dlgAlertMsg2");
				JOptionPane.showMessageDialog(this, msg, bundle.getString("dlgAlertMsg1"), JOptionPane.INFORMATION_MESSAGE);
				this.setVisible(true);
			}
		} else {
			this.optionButton = CANCEL_OPTION;
			this.setVisible(false);
		}
	}

// ****************************************************************************

	/** 
	 * The main method to test this dialog.
	 * @param args The strings.
	 */
	public static void main(String[] args) {
		new BasicDialog(null);
	}

// ****************************************************************************
}
