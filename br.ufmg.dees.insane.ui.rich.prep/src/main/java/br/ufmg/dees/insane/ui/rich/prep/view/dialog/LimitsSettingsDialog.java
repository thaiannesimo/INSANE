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
package br.ufmg.dees.insane.ui.rich.prep.view.dialog;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.geom.Rectangle2D;
import java.text.NumberFormat;
import java.util.Locale;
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

import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.ui.rich.prep.view.PrepViewState;

/**
 * A dialog to Grid Command.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 22/06/2007
 * @version 27/12/2007
 */
public class LimitsSettingsDialog extends JDialog implements ActionListener {

// -----------------------------------------------------------------------------
// Campos
// -----------------------------------------------------------------------------

	private static final long	serialVersionUID	= 1L;
	public static final int		OK_OPTION			= 0;
	public static final int		CANCEL_OPTION		= 1;
	private JButton				btnOk, btnCancel, btnBackground, btnGridColor;
	private int					optionButton		= CANCEL_OPTION;
	private Container			container;
	private InternalInterface	intFrame;
	private InsaneInterface		frame;
	private ResourceBundle		bundle;
	private JTextField			txtfX0, txtfY0, txtfW, txtfH, txtfGw, txtfGh;
	private JLabel				lblX0, lblY0, lblW, lblH, lblGw, lblGh, lblColor1, lblColor2;
	private double				gridw, gridh;
	private PrepViewState		state;
	private Rectangle2D.Double	limits				= new Rectangle2D.Double();

// -----------------------------------------------------------------------------
// Constructor
// -----------------------------------------------------------------------------

	/**
	 * Default constructor.
	 * @param parent A JInternalFrame.
	 */
	public LimitsSettingsDialog(JInternalFrame parent) {
		this.intFrame = (InternalInterface) parent;
		this.frame = (InsaneInterface) intFrame.getOwner();
		this.state = (PrepViewState) this.intFrame.getView().getViewState();
		bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", frame.getLocale());
		this.setTitle(bundle.getString("dlgLimDialog_msg0"));

		initialize();

		this.setDimensionComponent(this, new Dimension(240, 310));
		this.setLocationRelativeTo(this.intFrame.getOwner());
		this.setAlwaysOnTop(true);
		this.setResizable(false);
		this.setVisible(true);
		this.validate();
	}

// ****************************************************************************

	/** Initializes the components of the dialog. */
	public void initialize() {
		NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.UK);
		numberFormat.setMaximumFractionDigits(3);
		limits.setRect(state.getInitialLimits());

		// ----------------------------------------------------------------------
		// TextFields
		Dimension dimTxtFields = new Dimension(30, 25);

		txtfX0 = new JTextField(numberFormat.format(limits.x));
		this.setDimensionComponent(txtfX0, dimTxtFields);

		txtfY0 = new JTextField(numberFormat.format(limits.y));
		this.setDimensionComponent(txtfY0, dimTxtFields);

		txtfW = new JTextField(numberFormat.format(limits.width));
		this.setDimensionComponent(txtfW, dimTxtFields);

		txtfH = new JTextField(numberFormat.format(limits.height));
		this.setDimensionComponent(txtfH, dimTxtFields);

		txtfGw = new JTextField("" + state.getGridXInc());
		this.setDimensionComponent(txtfGw, dimTxtFields);

		txtfGh = new JTextField("" + state.getGridYInc());
		this.setDimensionComponent(txtfGh, dimTxtFields);

		// ----------------------------------------------------------------------
		// Labels

		Dimension dimLbl = new Dimension(50, 25);

		lblX0 = new JLabel(bundle.getString("dlgLimDialog_msg2"));
		this.setDimensionComponent(lblX0, dimLbl);

		lblY0 = new JLabel(bundle.getString("dlgLimDialog_msg3"));
		this.setDimensionComponent(lblY0, dimLbl);

		lblW = new JLabel(bundle.getString("dlgLimDialog_msg4"));
		this.setDimensionComponent(lblW, dimLbl);

		lblH = new JLabel(bundle.getString("dlgLimDialog_msg5"));
		this.setDimensionComponent(lblH, dimLbl);

		lblGw = new JLabel(bundle.getString("dlgGrid_msg4"));
		this.setDimensionComponent(lblGw, new Dimension(50, 25));

		lblGh = new JLabel(bundle.getString("dlgGrid_msg5"));
		this.setDimensionComponent(lblGh, new Dimension(50, 25));

		lblColor1 = new JLabel(bundle.getString("dlgLimDialog_msg7"));
		this.setDimensionComponent(lblColor1, new Dimension(70, 25));

		lblColor2 = new JLabel(bundle.getString("dlgLimDialog_msg8"));
		this.setDimensionComponent(lblColor2, new Dimension(70, 25));

		// ----------------------------------------------------------------------
		// Buttons
		Dimension dimButtons = new Dimension(85, 25);

		btnOk = new JButton(bundle.getString("btnOk"));
		this.setDimensionComponent(btnOk, dimButtons);
		btnOk.addActionListener(this);

		btnCancel = new JButton(bundle.getString("btnCancel"));
		this.setDimensionComponent(btnCancel, dimButtons);
		btnCancel.addActionListener(this);
		getRootPane().setDefaultButton(btnCancel);

		btnBackground = new JButton();
		this.setDimensionComponent(btnBackground, new Dimension(100, 25));
		btnBackground.setBackground(state.getBgcolor());
		btnBackground.addActionListener(this);

		btnGridColor = new JButton();
		this.setDimensionComponent(btnGridColor, new Dimension(100, 25));
		btnGridColor.setBackground(state.getGridColor());
		btnGridColor.addActionListener(this);

		// ----------------------------------------------------------------------
		// panel Limits
		FlowLayout layout = new FlowLayout(FlowLayout.CENTER);
		layout.setHgap(15);

		JPanel panelLimits = new JPanel();
		panelLimits.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgLimDialog_msg1")));
		panelLimits.setLayout(new BoxLayout(panelLimits, BoxLayout.Y_AXIS));
		this.setDimensionComponent(panelLimits, new Dimension(240, 90));

		JPanel panelln1 = new JPanel();
		panelln1.setLayout(layout);
		this.setDimensionComponent(panelln1, new Dimension(240, 30));
		panelln1.add(lblX0);
		panelln1.add(txtfX0);
		panelln1.add(lblY0);
		panelln1.add(txtfY0);

		JPanel panelln2 = new JPanel();
		panelln2.setLayout(layout);
		this.setDimensionComponent(panelln2, new Dimension(240, 30));
		panelln2.add(lblW);
		panelln2.add(txtfW);
		panelln2.add(lblH);
		panelln2.add(txtfH);

		panelLimits.add(panelln1);
		panelLimits.add(panelln2);

		// ----------------------------------------------------------------------
		// panel GridSpacing
		FlowLayout layout1 = new FlowLayout(FlowLayout.CENTER);
		layout1.setHgap(15);

		JPanel panelGridSpacing = new JPanel();
		panelGridSpacing.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgGrid_msg2")));
		panelGridSpacing.setLayout(layout1);
		this.setDimensionComponent(panelGridSpacing, new Dimension(240, 60));
		panelGridSpacing.add(lblGw);
		panelGridSpacing.add(txtfGw);
		panelGridSpacing.add(lblGh);
		panelGridSpacing.add(txtfGh);

		// ----------------------------------------------------------------------
		// panel Color
		FlowLayout layout2 = new FlowLayout(FlowLayout.CENTER);
		layout2.setHgap(15);

		JPanel panelColor = new JPanel();
		panelColor.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgLimDialog_msg6")));
		panelColor.setLayout(new BoxLayout(panelColor, BoxLayout.Y_AXIS));
		this.setDimensionComponent(panelColor, new Dimension(240, 90));

		JPanel panelGridColor = new JPanel();
		panelGridColor.setLayout(layout2);
		this.setDimensionComponent(panelGridColor, new Dimension(240, 30));
		panelGridColor.add(lblColor1);
		panelGridColor.add(btnGridColor);

		JPanel pabelBackground = new JPanel();
		pabelBackground.setLayout(layout2);
		this.setDimensionComponent(pabelBackground, new Dimension(240, 30));
		pabelBackground.add(lblColor2);
		pabelBackground.add(btnBackground);

		panelColor.add(pabelBackground);
		panelColor.add(panelGridColor);

		// ----------------------------------------------------------------------
		// panelNorth
		JPanel panelNorth = new JPanel();
		panelNorth.setLayout(new BoxLayout(panelNorth, BoxLayout.Y_AXIS));
		this.setDimensionComponent(panelNorth, new Dimension(240, 270));
		panelNorth.add(panelLimits);
		panelNorth.add(panelGridSpacing);
		panelNorth.add(panelColor);

		// ----------------------------------------------------------------------
		// panelButtons
		JPanel panelButtons = new JPanel();
		FlowLayout layout3 = new FlowLayout(FlowLayout.CENTER);
		layout3.setHgap(20);
		panelButtons.setLayout(layout3);
		this.setDimensionComponent(panelButtons, new Dimension(240, 35));
		panelButtons.add(btnOk);
		panelButtons.add(btnCancel);

		// ----------------------------------------------------------------------
		// The Container
		container = getContentPane();
		container.setLayout(new BorderLayout());
		container.add(BorderLayout.CENTER, panelNorth);
		container.add(BorderLayout.SOUTH, panelButtons);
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
			this.applySettings();
			this.optionButton = OK_OPTION;
			this.setVisible(false);
		} else if (e.getSource() == btnBackground) {
			btnBackground.setBackground(JColorChooser.showDialog(this, bundle.getString("dlgLimDialog_msg6"), btnBackground.getBackground()));
			this.applyColors();
		} else if (e.getSource() == btnGridColor) {
			btnGridColor.setBackground(JColorChooser.showDialog(this, bundle.getString("dlgLimDialog_msg6"), btnGridColor.getBackground()));
			this.applyColors();
		} else {
			this.optionButton = CANCEL_OPTION;
			this.setVisible(false);
		}
	}

// ****************************************************************************

	/** Apply the chooses. */
	private void applySettings() {
		try {
			gridw = Double.valueOf(this.txtfGw.getText());
			gridh = Double.valueOf(this.txtfGh.getText());
			state.setGridIncrements(gridw, gridh);
			intFrame.getView().getDrawingArea().setGridIncs(gridw, gridh);

			limits.x = Double.valueOf(this.txtfX0.getText());
			limits.y = Double.valueOf(this.txtfY0.getText());
			limits.width = Double.valueOf(this.txtfW.getText());
			limits.height = Double.valueOf(this.txtfH.getText());

			JInternalFrame[] desktopViews = frame.getDesktop().getAllFrames();
			int nViewsDtk = desktopViews.length;
			InternalInterface intF;

			for (int i = 0; i < nViewsDtk; i++) {
				intF = (InternalInterface) desktopViews[i];

				intF.getView().getViewState().setInitialLimits(limits);
				intF.getView().getViewState().setLimits(limits);
				intF.getView().getDrawingArea().setZoom(limits);
				intF.getView().getDrawingArea().repaint();
			}
		} catch (Exception exc) {
			String msg = bundle.getString("dlgAlertMsg2");
			JOptionPane.showMessageDialog(this, msg, bundle.getString("dlgAlertMsg1"), JOptionPane.INFORMATION_MESSAGE);
			txtfX0.requestFocus();
		}
	}

// ****************************************************************************

	/** Apply the colors. */
	private void applyColors() {
		JInternalFrame[] desktopViews = frame.getDesktop().getAllFrames();
		int nViewsDtk = desktopViews.length;
		InternalInterface intF;

		for (int i = 0; i < nViewsDtk; i++) {
			intF = (InternalInterface) desktopViews[i];
			
			((PrepViewState) intF.getView().getViewState()).setGridColor(btnGridColor.getBackground());
			intF.getView().getDrawingArea().setGridColor(btnGridColor.getBackground());

			((PrepViewState) intF.getView().getViewState()).setBgcolor(btnBackground.getBackground());
			intF.getView().getDrawingArea().setBackground(btnBackground.getBackground());

			intF.getView().getDrawingArea().repaint();
		}
	}

// ****************************************************************************
} // end

