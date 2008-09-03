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

/**
 * Criado em 14/07/2005 Revisado em 20/04/2007
 * @author Reginaldo Lopes Ferreira
 */

package br.ufmg.dees.insane.ui.rich.geo.view.dialog;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextField;

import br.ufmg.dees.insane.commons.view.InsaneInterface;

/**
 * A dialog to imput a circle radius. <br>
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 23/07/2007
 * @version 11/08/2007
 */
public class DrawCircleDialog extends JDialog implements ActionListener {

// -----------------------------------------------------------------------------
// Campos
// -----------------------------------------------------------------------------

	private static final long	serialVersionUID	= 1L;
	public static final int		OK_OPTION			= 0;
	public static final int		CANCEL_OPTION		= 1;
	private JButton				btn_Ok, btn_Cancel;
	private int					option_Button		= CANCEL_OPTION;
	private Container			container;
	private InsaneInterface		frame;
	private ResourceBundle		bundle;
	private JTextField			txtf_Radius;
	private JLabel				lbl_Radius;
	private double				radius;
	private JRadioButton		rdbPlaneXY, rdbPlaneXZ, rdbPlaneYZ;
	private int					workPlane			= 1;

// -----------------------------------------------------------------------------
// Construtor
// -----------------------------------------------------------------------------

	/** The default Constructor. */
	public DrawCircleDialog(JFrame owner) {
		super(owner, null, true);

		this.frame = (InsaneInterface) owner;
		bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", frame.getLocale());
		this.setTitle(bundle.getString("dlgCircle_msg1"));
		this.setDimensionComponent(this, new Dimension(240, 180));
		this.setLocationRelativeTo(frame);
		this.setAlwaysOnTop(true);
		this.setResizable(false);
		initialize();
		this.setVisible(true);
	}

// ****************************************************************************

	/** Initializes the components of the dialog. */
	public void initialize() {
		// ----------------------------------------------------------------------
		// TextFields
		Dimension dimTxtFields = new Dimension(45, 25);

		txtf_Radius = new JTextField("1.0");
		this.setDimensionComponent(txtf_Radius, dimTxtFields);

		// ----------------------------------------------------------------------
		// Labels
		lbl_Radius = new JLabel(bundle.getString("dlgCircle_msg2"));
		this.setDimensionComponent(lbl_Radius, new Dimension(50, 25));

		// ----------------------------------------------------------------------
		// Buttons
		Dimension dimButtons = new Dimension(85, 25);

		btn_Ok = new JButton(bundle.getString("btnOk"));
		this.setDimensionComponent(btn_Ok, dimButtons);
		btn_Ok.addActionListener(this);

		btn_Cancel = new JButton(bundle.getString("btnCancel"));
		this.setDimensionComponent(btn_Cancel, dimButtons);
		btn_Cancel.addActionListener(this);
		getRootPane().setDefaultButton(btn_Cancel);

		// ----------------------------------------------------------------------
		// Radio Buttons
		Dimension dimRadioBtn = new Dimension(65, 25);

		rdbPlaneXY = new JRadioButton();
		this.setDimensionComponent(rdbPlaneXY, dimRadioBtn);
		rdbPlaneXY.setText("XY");
		rdbPlaneXY.setSelected(true);
		rdbPlaneXY.addActionListener(this);

		rdbPlaneXZ = new JRadioButton();
		this.setDimensionComponent(rdbPlaneXZ, dimRadioBtn);
		rdbPlaneXZ.setText("XZ");
		rdbPlaneXZ.setSelected(false);
		rdbPlaneXZ.addActionListener(this);

		rdbPlaneYZ = new JRadioButton();
		this.setDimensionComponent(rdbPlaneXZ, dimRadioBtn);
		rdbPlaneYZ.setText("YZ");
		rdbPlaneYZ.setSelected(false);
		rdbPlaneYZ.addActionListener(this);

		ButtonGroup radioGroup1 = new ButtonGroup();
		radioGroup1.add(rdbPlaneXY);
		radioGroup1.add(rdbPlaneXZ);
		radioGroup1.add(rdbPlaneYZ);

		// ----------------------------------------------------------------------
		// panelRadioGroup1
		JPanel panelRadioGroup1 = new JPanel();
		panelRadioGroup1.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgWorkPlane_msg3")));
		panelRadioGroup1.setLayout(new FlowLayout(FlowLayout.CENTER));
		this.setDimensionComponent(panelRadioGroup1, new Dimension(240, 55));
		panelRadioGroup1.add(rdbPlaneXY);
		panelRadioGroup1.add(rdbPlaneXZ);
		panelRadioGroup1.add(rdbPlaneYZ);

		// ----------------------------------------------------------------------
		// panel Radius
		JPanel panelDimCircle = new JPanel();
		panelDimCircle.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgCircle_msg3")));
		panelDimCircle.setLayout(new FlowLayout(FlowLayout.CENTER));
		this.setDimensionComponent(panelDimCircle, new Dimension(240, 45));
		panelDimCircle.add(lbl_Radius);
		panelDimCircle.add(txtf_Radius);

		// ----------------------------------------------------------------------
		// panelButtons
		JPanel panelButtons = new JPanel();
		FlowLayout layout = new FlowLayout(FlowLayout.CENTER);
		layout.setHgap(20);
		panelButtons.setLayout(layout);
		this.setDimensionComponent(panelButtons, new Dimension(240, 35));
		panelButtons.add(btn_Ok);
		panelButtons.add(btn_Cancel);

		// ----------------------------------------------------------------------
		// The Container
		container = getContentPane();
		container.setLayout(new BorderLayout());
		container.add(BorderLayout.NORTH, panelRadioGroup1);
		container.add(BorderLayout.CENTER, panelDimCircle);
		container.add(BorderLayout.SOUTH, panelButtons);
	}

// ****************************************************************************

	/** Sets the dimensions for the components. */
	private void setDimensionComponent(Component comp, Dimension dim) {
		comp.setSize(dim);
		comp.setPreferredSize(dim);
		comp.setMinimumSize(dim);
		comp.setMaximumSize(dim);
	}

// ****************************************************************************

	/** The actionPerformed method. */
	public void actionPerformed(ActionEvent e) {

		if (e.getSource() == btn_Ok) {
			try {
				radius = Double.valueOf(this.txtf_Radius.getText());
				this.option_Button = OK_OPTION;
				this.setVisible(false);
			} catch (Exception exc) {
				String msg = bundle.getString("dlgAlertMsg2");
				JOptionPane.showMessageDialog(this, msg, bundle.getString("dlgAlertMsg1"), JOptionPane.INFORMATION_MESSAGE);
				txtf_Radius.requestFocus();
			}
		} else if (e.getSource() == rdbPlaneXY) {
			workPlane = 1;
		} else if (e.getSource() == rdbPlaneXZ) {
			workPlane = 2;
		} else if (e.getSource() == rdbPlaneYZ) {
			workPlane = 3;
		} else {
			this.option_Button = CANCEL_OPTION;
			this.setVisible(false);
		}
	}

// ****************************************************************************

	/**
	 * @return the radius
	 */
	public double getRadius() {
		return radius;
	}

// ****************************************************************************

	/** Return the button (Ok or Cancel) that was pressed. */
	public int getOptionButton() {
		return this.option_Button;
	}

// ****************************************************************************

	/**
	 * @return the workPlane
	 */
	public int getWorkPlane() {
		return workPlane;
	}

// ****************************************************************************
} // end

