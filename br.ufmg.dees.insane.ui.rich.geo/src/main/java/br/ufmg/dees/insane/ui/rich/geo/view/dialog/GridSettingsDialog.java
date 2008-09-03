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
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JColorChooser;
import javax.swing.JDialog;
import javax.swing.JInternalFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.ui.rich.prep.view.PrepViewState;

/**
 * A dialog to Grid Commanad <br>
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 22/06/2007
 * @version 22/06/2007
 */
public class GridSettingsDialog extends JDialog implements ActionListener {

	// -----------------------------------------------------------------------------
	// Campos
	// -----------------------------------------------------------------------------

	private static final long		serialVersionUID	= 1L;
	public static final int			OK_OPTION			= 0;
	public static final int			CANCEL_OPTION		= 1;
	private JButton					btn_Ok, btn_Cancel, btn_GridColor;
	private int						option_Button		= CANCEL_OPTION;
	private Container				container;
	private final InternalInterface	intFrame;
	private final ResourceBundle	bundle;
	private JTextField				txtf_gw, txtf_gh;
	private JLabel					lbl_gw, lbl_gh;
	private double					gridw, gridh;
	private final PrepViewState		state;

	// -----------------------------------------------------------------------------
	// Construtor
	// -----------------------------------------------------------------------------

	/** The default Constructor. */
	public GridSettingsDialog(JInternalFrame parent) {
		this.intFrame = (InternalInterface) parent;
		this.state = (PrepViewState) this.intFrame.getView().getViewState();
		bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
		this.setTitle(bundle.getString("dlgGrid_msg1"));

		initialize();

		this.setDimensionComponent(this, new Dimension(240, 190));
		this.setLocationRelativeTo(this.intFrame.getOwner());
		this.setAlwaysOnTop(true);
		this.setResizable(false);
		this.setVisible(true);
		this.validate();
	}

	// ****************************************************************************

	/** Initializes the components of the dialog. */
	public void initialize() {
		// ----------------------------------------------------------------------
		// TextFields
		Dimension dimTxtFields = new Dimension(30, 25);

		txtf_gw = new JTextField("" + state.getGridXInc());
		this.setDimensionComponent(txtf_gw, dimTxtFields);

		txtf_gh = new JTextField("" + state.getGridYInc());
		this.setDimensionComponent(txtf_gh, dimTxtFields);

		// ----------------------------------------------------------------------
		// Labels

		lbl_gw = new JLabel(bundle.getString("dlgGrid_msg4"));
		this.setDimensionComponent(lbl_gw, new Dimension(45, 25));

		lbl_gh = new JLabel(bundle.getString("dlgGrid_msg5"));
		this.setDimensionComponent(lbl_gh, new Dimension(40, 25));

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

		btn_GridColor = new JButton();
		this.setDimensionComponent(btn_GridColor, new Dimension(190, 25));
		btn_GridColor.setBackground(state.getGridColor());
		btn_GridColor.addActionListener(this);

		// ----------------------------------------------------------------------
		// panel GridSpacing
		FlowLayout layout1 = new FlowLayout(FlowLayout.CENTER);
		layout1.setHgap(15);

		JPanel panelGridSpacing = new JPanel();
		panelGridSpacing.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgGrid_msg2")));
		panelGridSpacing.setLayout(layout1);
		this.setDimensionComponent(panelGridSpacing, new Dimension(240, 60));
		panelGridSpacing.add(lbl_gw);
		panelGridSpacing.add(txtf_gw);
		panelGridSpacing.add(lbl_gh);
		panelGridSpacing.add(txtf_gh);

		// ----------------------------------------------------------------------
		// panel GridColor
		JPanel panelGridColor = new JPanel();
		panelGridColor.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgGrid_msg3")));
		panelGridColor.setLayout(new FlowLayout(FlowLayout.CENTER));
		this.setDimensionComponent(panelGridColor, new Dimension(240, 60));
		panelGridColor.add(btn_GridColor);

		// ----------------------------------------------------------------------
		// panelNorth
		JPanel panelNorth = new JPanel();
		panelNorth.setLayout(new BoxLayout(panelNorth, BoxLayout.Y_AXIS));
		this.setDimensionComponent(panelNorth, new Dimension(240, 150));
		panelNorth.add(panelGridSpacing);
		panelNorth.add(panelGridColor);

		// ----------------------------------------------------------------------
		// panelButtons
		JPanel panelButtons = new JPanel();
		FlowLayout layout2 = new FlowLayout(FlowLayout.CENTER);
		layout2.setHgap(20);
		panelButtons.setLayout(layout2);
		this.setDimensionComponent(panelButtons, new Dimension(240, 35));
		panelButtons.add(btn_Ok);
		panelButtons.add(btn_Cancel);

		// ----------------------------------------------------------------------
		// The Container
		container = getContentPane();
		container.setLayout(new BorderLayout());
		container.add(BorderLayout.CENTER, panelNorth);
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

	/** Returns the option_button. */
	public int getOptionButton() {
		return this.option_Button;
	}

	// ****************************************************************************

	/** The actionPerformed method. */
	public void actionPerformed(ActionEvent e) {

		if (e.getSource() == btn_Ok) {
			this.applySettings();
			this.option_Button = OK_OPTION;
			this.setVisible(false);
		} else if (e.getSource() == btn_GridColor) {
			btn_GridColor.setBackground(JColorChooser.showDialog(this, "Color", btn_GridColor.getBackground()));
			state.setGridColor(btn_GridColor.getBackground());
			intFrame.getView().getDrawingArea().setGridColor(btn_GridColor.getBackground());
			intFrame.getView().getDrawingArea().repaint();
		} else {
			this.option_Button = CANCEL_OPTION;
			this.setVisible(false);
		}
	}

	// ****************************************************************************

	/** Apply the chooses. */
	private void applySettings() {
		try {
			gridw = Double.valueOf(this.txtf_gw.getText());
			gridh = Double.valueOf(this.txtf_gh.getText());
			state.setGridIncrements(gridw, gridh);
			intFrame.getView().getDrawingArea().setGridIncs(gridw, gridh);
			intFrame.getView().getDrawingArea().repaint();
		} catch (Exception exc) {
			String msg = bundle.getString("dlgAlertMsg2");
			JOptionPane.showMessageDialog(this, msg, bundle.getString("dlgAlertMsg1"), JOptionPane.INFORMATION_MESSAGE);
			txtf_gw.requestFocus();
		}
	}

	// ****************************************************************************
} // end

