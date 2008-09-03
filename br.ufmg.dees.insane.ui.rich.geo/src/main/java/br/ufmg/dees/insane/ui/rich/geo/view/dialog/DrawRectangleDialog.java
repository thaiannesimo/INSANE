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
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import br.ufmg.dees.insane.commons.view.InsaneInterface;

/**
 * A dialog to imput the rectangle dimension. <br>
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 24/07/2007
 * @version 24/07/2007
 */
public class DrawRectangleDialog extends JDialog implements ActionListener {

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
	private JTextField			txtf_w, txtf_h;
	private JLabel				lbl_w, lbl_h;
	private double				rw, rh;

// -----------------------------------------------------------------------------
// Construtor
// -----------------------------------------------------------------------------

	/** The default Constructor. */
	public DrawRectangleDialog(JFrame owner) {
		super(owner, null, true);

		this.frame = (InsaneInterface) owner;
		bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", frame.getLocale());
		this.setTitle(bundle.getString("dlgRectangle_msg1"));
		this.setDimensionComponent(this, new Dimension(240, 130));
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

		txtf_w = new JTextField("4.0");
		this.setDimensionComponent(txtf_w, dimTxtFields);

		txtf_h = new JTextField("2.0");
		this.setDimensionComponent(txtf_h, dimTxtFields);

		// ----------------------------------------------------------------------
		// Labels
		lbl_w = new JLabel(bundle.getString("dlgRectangle_msg3"));
		this.setDimensionComponent(lbl_w, new Dimension(50, 25));

		lbl_h = new JLabel(bundle.getString("dlgRectangle_msg4"));
		this.setDimensionComponent(lbl_h, new Dimension(50, 25));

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
		// panel Radius
		JPanel panelDimRec = new JPanel();
		panelDimRec.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgRectangle_msg2")));
		panelDimRec.setLayout(new FlowLayout(FlowLayout.CENTER));
		this.setDimensionComponent(panelDimRec, new Dimension(240, 45));
		panelDimRec.add(lbl_w);
		panelDimRec.add(txtf_w);
		panelDimRec.add(lbl_h);
		panelDimRec.add(txtf_h);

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
		container.add(BorderLayout.CENTER, panelDimRec);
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
				rw = Double.valueOf(this.txtf_w.getText());
				rh = Double.valueOf(this.txtf_h.getText());
				this.option_Button = OK_OPTION;
				this.setVisible(false);
			} catch (Exception exc) {
				String msg = bundle.getString("dlgAlertMsg2");
				JOptionPane.showMessageDialog(this, msg, bundle.getString("dlgAlertMsg1"), JOptionPane.INFORMATION_MESSAGE);
				txtf_w.requestFocus();
			}
		} else {
			this.option_Button = CANCEL_OPTION;
			this.setVisible(false);
		}
	}

// ****************************************************************************

	/**
	 * @return the width of the rectangle.
	 */
	public double getRecWidth() {
		return rw;
	}

// ****************************************************************************

	/**
	 * @return the heigth of the rectangle.
	 */
	public double getRecHeigth() {
		return rh;
	}

// ****************************************************************************

	/** Return the button (Ok or Cancel) that was pressed. */
	public int getOptionButton() {
		return this.option_Button;
	}

// ****************************************************************************
} // end

