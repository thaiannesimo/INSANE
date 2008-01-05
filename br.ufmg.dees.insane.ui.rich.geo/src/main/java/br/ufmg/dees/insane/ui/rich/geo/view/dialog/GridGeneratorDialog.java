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

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.ComponentOrientation;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JInternalFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.ui.rich.prep.view.dialog.ShowImageDialog;

/**
 * This class represents a dialog to input grid dimensions.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 30/03/2007
 * @version 03/01/2008
 */
public class GridGeneratorDialog extends JDialog implements ActionListener {

	private static final long	serialVersionUID	= 1L;
	public static final int		OK_OPTION			= 0;
	public static final int		CANCEL_OPTION		= 1;

	private JButton				btnCancel, btnOk, btnInfo, btnEsp;
	private JTextField			txtfLx, txtfLz, txtfNumEspX, txtfNumEspZ, txtfEspX, txtfEspZ;
	private JTextField			txtfX, txtfY, txtfZ;
	private JLabel				lblDimX, lblDimZ, lblNumEspX, lblNumEspZ, lblEspX, lblEspZ;
	private JLabel				lblX, lblY, lblZ;
	private Container			container;
	private InternalInterface	intFrame;
	private int					w;
	private int					optionButton = CANCEL_OPTION;
	private double				dimX, dimZ;
	private int					nEspX, nEspZ;
	private double				x0, y0, z0;
	private NumberFormat		numberFormat;
	private ResourceBundle		bundle;
	private JCheckBox 			chkMakeRegion;

// ****************************************************************************

	/**
	 * Default constructor.
	 * @param parent The JInternalFrame.
	 */
	public GridGeneratorDialog(JInternalFrame parent) {
		this.intFrame = (InternalInterface) parent;
		bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
		this.setTitle(bundle.getString("dlgGridGen_msg1"));
		w = 355;
		initialize();
		this.setDimensionComponent(this, new Dimension(w, 245));
		this.setLocationRelativeTo(this.intFrame);
		this.setResizable(false);
		this.setModal(true);
		this.validate();
		this.setAlwaysOnTop(true);
	}

// ****************************************************************************

	/** Initializes the components of the dialog. */
	public void initialize() {
		numberFormat = (DecimalFormat) NumberFormat.getNumberInstance(Locale.UK);
		numberFormat.setMaximumFractionDigits(3);
		numberFormat.setMinimumFractionDigits(3);

		// ----------------------------------------------------------------------
		// Buttons
		Dimension dimButtons = new Dimension(85, 25);

		btnOk = new JButton(bundle.getString("btnOk"));
		this.setDimensionComponent(btnOk, dimButtons);
		btnOk.setPreferredSize(new Dimension(75, 25));
		btnOk.addActionListener(this);
		getRootPane().setDefaultButton(btnOk);

		btnCancel = new JButton(bundle.getString("btnCancel"));
		this.setDimensionComponent(btnCancel, dimButtons);
		btnCancel.addActionListener(this);

		btnInfo = new JButton(bundle.getString("btnExample"));
		this.setDimensionComponent(btnInfo, dimButtons);
		btnInfo.addActionListener(this);
		
		// ----------------------------------------------------------------------
		// Labels
		Dimension dimLabels1 = new Dimension(20, 25);

		lblDimX = new JLabel();
		lblDimX.setText(bundle.getString("dlgGridGen_msg4"));
		this.setDimensionComponent(lblDimX, dimLabels1);
		lblDimX.setHorizontalAlignment(SwingConstants.LEFT);

		lblDimZ = new JLabel();
		lblDimZ.setText(bundle.getString("dlgGridGen_msg5"));
		this.setDimensionComponent(lblDimZ, dimLabels1);
		lblDimZ.setHorizontalAlignment(SwingConstants.LEFT);

		Dimension dimLabels2 = new Dimension(55, 25);

		lblNumEspX = new JLabel();
		lblNumEspX.setText(bundle.getString("dlgGridGen_msg2"));
		this.setDimensionComponent(lblNumEspX, dimLabels2);
		lblNumEspX.setHorizontalAlignment(SwingConstants.LEFT);

		lblNumEspZ = new JLabel();
		lblNumEspZ.setText(bundle.getString("dlgGridGen_msg3"));
		this.setDimensionComponent(lblNumEspZ, dimLabels2);
		lblNumEspZ.setHorizontalAlignment(SwingConstants.LEFT);

		Dimension dimLabels3 = new Dimension(90, 25);

		lblEspX = new JLabel();
		lblEspX.setText(bundle.getString("dlgGridGen_msg8"));
		this.setDimensionComponent(lblEspX, dimLabels3);
		lblEspX.setHorizontalAlignment(SwingConstants.LEFT);

		lblEspZ = new JLabel();
		lblEspZ.setText(bundle.getString("dlgGridGen_msg9"));
		this.setDimensionComponent(lblEspZ, dimLabels3);
		lblEspZ.setHorizontalAlignment(SwingConstants.LEFT);

		Dimension dimLabels4 = new Dimension(25, 25);

		lblX = new JLabel();
		lblX.setText("X=");
		this.setDimensionComponent(lblX, dimLabels4);
		lblX.setHorizontalAlignment(SwingConstants.LEFT);

		lblY = new JLabel();
		lblY.setText(" Y=");
		this.setDimensionComponent(lblY, dimLabels4);
		lblY.setHorizontalAlignment(SwingConstants.LEFT);

		lblZ = new JLabel();
		lblZ.setText(" Z=");
		this.setDimensionComponent(lblZ, dimLabels4);
		lblZ.setHorizontalAlignment(SwingConstants.LEFT);

		// ----------------------------------------------------------------------
		// TextFields
		Dimension dimTxtf = new Dimension(35, 25);

		txtfLx = new JTextField("3.0");
		this.setDimensionComponent(txtfLx, dimTxtf);
		txtfLx.setHorizontalAlignment(SwingConstants.LEFT);
		txtfLx.setComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);
		txtfLx.addActionListener(this);

		txtfLz = new JTextField("2.40");
		this.setDimensionComponent(txtfLz, dimTxtf);
		txtfLz.setHorizontalAlignment(SwingConstants.LEFT);
		txtfLz.setComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);
		txtfLz.addActionListener(this);

		txtfNumEspX = new JTextField("5");
		this.setDimensionComponent(txtfNumEspX, dimTxtf);
		txtfNumEspX.setHorizontalAlignment(SwingConstants.LEFT);
		txtfNumEspX.setComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);
		txtfNumEspX.addActionListener(this);

		txtfNumEspZ = new JTextField("4");
		this.setDimensionComponent(txtfNumEspZ, dimTxtf);
		txtfNumEspZ.setHorizontalAlignment(SwingConstants.LEFT);
		txtfNumEspZ.setComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);
		txtfNumEspZ.addActionListener(this);

		txtfEspX = new JTextField("0.600");
		this.setDimensionComponent(txtfEspX, dimTxtf);
		txtfEspX.setHorizontalAlignment(SwingConstants.LEFT);
		txtfEspX.setComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);
		txtfEspX.setEditable(false);

		txtfEspZ = new JTextField("0.600");
		this.setDimensionComponent(txtfEspZ, dimTxtf);
		txtfEspZ.setHorizontalAlignment(SwingConstants.LEFT);
		txtfEspZ.setComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);
		txtfEspZ.setEditable(false);

		txtfX = new JTextField("2.0");
		this.setDimensionComponent(txtfX, dimTxtf);
		txtfX.setHorizontalAlignment(SwingConstants.LEFT);
		txtfX.setComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);

		txtfY = new JTextField("3.0");
		this.setDimensionComponent(txtfY, dimTxtf);
		txtfY.setHorizontalAlignment(SwingConstants.LEFT);
		txtfY.setComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);

		txtfZ = new JTextField("0.0");
		this.setDimensionComponent(txtfZ, dimTxtf);
		txtfZ.setHorizontalAlignment(SwingConstants.LEFT);
		txtfZ.setComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);
		
		// ---------------------------------------------------------------------
		// Container
		container = getContentPane();
		container.add(BorderLayout.NORTH, this.getPanelFeatures());
		container.add(BorderLayout.CENTER, this.getPanelStartAt());
		container.add(BorderLayout.SOUTH, this.getPanelButtons());
	}

// ****************************************************************************

	/**
	 * @return panelButtons
	 */
	private JPanel getPanelButtons() {
		JPanel panelButtons = new JPanel();
		FlowLayout flow = new FlowLayout();
		flow.setAlignment(FlowLayout.CENTER);
		flow.setHgap(15);
		this.setDimensionComponent(panelButtons, new Dimension(w, 35));
		panelButtons.setLayout(flow);
		panelButtons.add(btnOk);
		panelButtons.add(btnCancel);
		panelButtons.add(btnInfo);

		return panelButtons;
	}

// ****************************************************************************
	
	/**
	 * @return panelFeatures
	 */
	private JPanel getPanelFeatures() {
		JPanel panelFeatures = new JPanel();
		panelFeatures.setLayout(new BoxLayout(panelFeatures, BoxLayout.Y_AXIS));
		panelFeatures.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgGridGen_msg6")));
		this.setDimensionComponent(panelFeatures, new Dimension(w, 120));

		JPanel panelRow1 = new JPanel();
		this.setDimensionComponent(panelRow1, new Dimension(w, 30));
		panelRow1.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 5));
		panelRow1.add(lblDimX);
		panelRow1.add(txtfLx);
		panelRow1.add(lblNumEspX);
		panelRow1.add(txtfNumEspX);
		panelRow1.add(lblEspX);
		panelRow1.add(txtfEspX);

		
		//----------------------------------------------------------------------
		JPanel panelRow2 = new JPanel();
		this.setDimensionComponent(panelRow2, new Dimension(w, 30));
		panelRow2.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 5));
		panelRow2.add(lblDimZ);
		panelRow2.add(txtfLz);
		panelRow2.add(lblNumEspZ);
		panelRow2.add(txtfNumEspZ);
		panelRow2.add(lblEspZ);
		panelRow2.add(txtfEspZ);
		
		
		//----------------------------------------------------------------------
		JPanel panelRow3 = new JPanel();
		this.setDimensionComponent(panelRow3, new Dimension(w, 30));
		panelRow3.setLayout(new FlowLayout(FlowLayout.LEFT, 5, 5));
		
		btnEsp = new JButton(bundle.getString("dlgGridGen_msg11"));
		this.setDimensionComponent(btnEsp, new Dimension(120, 20));
		btnEsp.addActionListener(this);
		
		chkMakeRegion = new JCheckBox();
		chkMakeRegion.setPreferredSize(new Dimension(200, 25));
		chkMakeRegion.setText(bundle.getString("dlgGridGen_msg10"));
		chkMakeRegion.setSelected(false);
		
		panelRow3.add(chkMakeRegion);
		panelRow3.add(btnEsp);
		
		//----------------------------------------------------------------------
		
		panelFeatures.add(panelRow1);
		panelFeatures.add(panelRow2);
		panelFeatures.add(panelRow3);

		return panelFeatures;
	}

// ****************************************************************************

	/**
	 * @return panelStartAt
	 */
	private JPanel getPanelStartAt() {
		JPanel panelStartAt = new JPanel();
		panelStartAt.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 0));
		panelStartAt.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgGridGen_msg7")));
		this.setDimensionComponent(panelStartAt, new Dimension(w, 55));
		panelStartAt.add(lblX);
		panelStartAt.add(txtfX);
		panelStartAt.add(lblY);
		panelStartAt.add(txtfY);
		panelStartAt.add(lblZ);
		panelStartAt.add(txtfZ);

		return panelStartAt;
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void actionPerformed(ActionEvent e) {

		if (e.getSource() == btnOk) {
			try {
				dimX = Double.valueOf(this.txtfLx.getText());
				dimZ = Double.valueOf(this.txtfLz.getText());
				nEspX = Integer.valueOf(this.txtfNumEspX.getText());
				nEspZ = Integer.valueOf(this.txtfNumEspZ.getText());
				x0 = Double.valueOf(this.txtfX.getText());
				y0 = Double.valueOf(this.txtfY.getText());
				z0 = Double.valueOf(this.txtfZ.getText());
				this.optionButton = OK_OPTION;
				this.setVisible(false);
			} catch (Exception exc) {
				String msg = bundle.getString("dlgAlertMsg2");
				JOptionPane.showMessageDialog(this, msg, bundle.getString("dlgAlertMsg1"), JOptionPane.INFORMATION_MESSAGE);
			}
		} else if ((e.getSource() == txtfNumEspX) || (e.getSource() == txtfLx)) {
			try {
				dimX = Double.valueOf(this.txtfLx.getText());
				dimZ = Double.valueOf(this.txtfLz.getText());
				nEspX = Integer.valueOf(this.txtfNumEspX.getText());
				nEspZ = Integer.valueOf(this.txtfNumEspZ.getText());
				txtfEspX.setText(numberFormat.format(dimX / nEspX));
			} catch (Exception exc) {
				String msg = bundle.getString("dlgAlertMsg2");
				JOptionPane.showMessageDialog(this, msg, bundle.getString("dlgAlertMsg1"), JOptionPane.INFORMATION_MESSAGE);
			}
		} else if ((e.getSource() == txtfNumEspZ) || (e.getSource() == txtfLz)) {
			try {
				dimX = Double.valueOf(this.txtfLx.getText());
				dimZ = Double.valueOf(this.txtfLz.getText());
				nEspX = Integer.valueOf(this.txtfNumEspX.getText());
				nEspZ = Integer.valueOf(this.txtfNumEspZ.getText());
				txtfEspZ.setText(numberFormat.format(dimZ / nEspZ));
			} catch (Exception exc) {
				String msg = bundle.getString("dlgAlertMsg2");
				JOptionPane.showMessageDialog(this, msg, bundle.getString("dlgAlertMsg1"), JOptionPane.INFORMATION_MESSAGE);
			}
		} else if (e.getSource() == btnEsp) {
			dimX = Double.valueOf(this.txtfLx.getText());
			dimZ = Double.valueOf(this.txtfLz.getText());
			nEspX = Integer.valueOf(this.txtfNumEspX.getText());
			nEspZ = Integer.valueOf(this.txtfNumEspZ.getText());
			txtfEspX.setText(numberFormat.format(dimX / nEspX));
			txtfEspZ.setText(numberFormat.format(dimZ / nEspZ));
		} else if (e.getSource() == btnInfo) {
			String titulo = "Grid";
			String fig = "Grid-Ex.gif";
			new ShowImageDialog(this, titulo, fig);
		} else {
			this.optionButton = CANCEL_OPTION;
			this.setVisible(false);
		}
	}

// ****************************************************************************

	/** Return the button (Ok or Cancel) that was pressed.
	 * @return optionButton
	 */
	public int getOptionButton() {
		return this.optionButton;
	}

// ****************************************************************************

	/**
	 * @return the dimX
	 */
	public double getDimX() {
		return dimX;
	}

	/**
	 * @return the dimZ
	 */
	public double getDimZ() {
		return dimZ;
	}

	/**
	 * @return the nEspX
	 */
	public int getNEspX() {
		return nEspX;
	}

	/**
	 * @return the nEspZ
	 */
	public int getNEspZ() {
		return nEspZ;
	}
	
	/**
	 * @return the x0
	 */
	public double getX0() {
		return x0;
	}

	/**
	 * @return the y0
	 */
	public double getY0() {
		return y0;
	}

	/**
	 * @return the z0
	 */
	public double getZ0() {
		return z0;
	}
	
	/**
	 * @return the chkMakeRegion
	 */
	public JCheckBox getChkMakeRegion() {
		return chkMakeRegion;
	}	

// ****************************************************************************
	
	/** 
	 * Sets the dimensions for the components.
	 * @param comp The Component.
	 * @param dim The Dimension.
	 */
	private void setDimensionComponent(Component comp, Dimension dim) {
		comp.setSize(dim);
		comp.setPreferredSize(dim);
		comp.setMinimumSize(dim);
		comp.setMaximumSize(dim);
	}

// ****************************************************************************
}

