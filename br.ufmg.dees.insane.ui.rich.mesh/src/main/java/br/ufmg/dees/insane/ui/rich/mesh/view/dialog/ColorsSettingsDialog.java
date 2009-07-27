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
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JColorChooser;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;

import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;
import br.ufmg.dees.insane.ui.rich.prep.view.PrepViewState;

/**
 * A dialog to set the colors. <br>
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 01/06/2007
 * @version 04/10/2007
 */
public class ColorsSettingsDialog extends JDialog implements ActionListener {

	// -----------------------------------------------------------------------------
	// Campos
	// -----------------------------------------------------------------------------

	private static final long			serialVersionUID	= 1L;
	private JButton						btnClose;
	private Container					container;
	private final InsaneInterface		frame;
	private final InternalInterfaceMesh	intFrame;
	private final ResourceBundle		bundle;
	private final PrepViewState			state;
	private final String				dlgColorTitle;
	private JButton						btnColorV, btnColorE, btnColorF, btnColorOpenF;
	private JButton                     btnColorFid, btnColorGrid, btnColorDA;
	private JButton                     btnColorCtrl, btnColorSelect;

	
// -----------------------------------------------------------------------------
// Construtor
// -----------------------------------------------------------------------------

	/**
	 * Default constructor.
	 * @param parent The InternalInterfaceMesh
	 */
	public ColorsSettingsDialog(InternalInterfaceMesh parent) {
		this.intFrame = parent;
		this.frame = (InsaneInterface) intFrame.getOwner();
		this.state = (PrepViewState) this.intFrame.getView().getViewState();
		bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", frame.getLocale());
		this.setTitle(bundle.getString("dlgColors_msg1"));
		dlgColorTitle = bundle.getString("dlgColors_msg2");

		initialize();

		this.setDimensionComponent(this, new Dimension(280, 405));
		this.setLocationRelativeTo(this.intFrame.getOwner());
		this.setResizable(false);
		this.setVisible(true);
		this.validate();
	}

// ****************************************************************************

	/** Initializes the components of the dialog. */
	public void initialize() {
		// ----------------------------------------------------------------------
		// Button
		Dimension dimButtons = new Dimension(85, 25);

		btnClose = new JButton(bundle.getString("btnClose"));
		this.setDimensionComponent(btnClose, dimButtons);
		btnClose.addActionListener(this);
		getRootPane().setDefaultButton(btnClose);

		Dimension dimBtnColors = new Dimension(100, 25);

		btnColorV = new JButton();
		btnColorV.setBackground(state.getVertexVisualizable().getColor());
		this.setDimensionComponent(btnColorV, dimBtnColors);
		btnColorV.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				btnColorV.setBackground(JColorChooser.showDialog(intFrame, dlgColorTitle, btnColorV.getBackground()));
				state.getVertexVisualizable().setColor(btnColorV.getBackground());
				state.getVertexVisualizable().setLabelColor(btnColorV.getBackground());
				intFrame.getView().getDrawingArea().repaint();
				setVisible(true);
			}
		});

		btnColorCtrl = new JButton();
		btnColorCtrl.setBackground(state.getVertexVisualizable().getCtrlPtsColor());
		this.setDimensionComponent(btnColorCtrl, dimBtnColors);
		btnColorCtrl.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				btnColorCtrl.setBackground(JColorChooser.showDialog(intFrame, dlgColorTitle, btnColorCtrl.getBackground()));
				state.getVertexVisualizable().setCtrlPtsColor(btnColorCtrl.getBackground());
				intFrame.getView().getDrawingArea().repaint();
				setVisible(true);
			}
		});
		btnColorE = new JButton();
		btnColorE.setBackground(state.getEdgeVisualizable().getColor());
		this.setDimensionComponent(btnColorE, dimBtnColors);
		btnColorE.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				btnColorE.setBackground(JColorChooser.showDialog(intFrame, dlgColorTitle, btnColorE.getBackground()));
				state.getEdgeVisualizable().setColor(btnColorE.getBackground());
				state.getEdgeVisualizable().setLabelColor(btnColorE.getBackground());
				intFrame.getView().getDrawingArea().repaint();
				setVisible(true);
			}
		});

		btnColorF = new JButton();
		btnColorF.setBackground(state.getFaceVisualizable().getColor());
		this.setDimensionComponent(btnColorF, dimBtnColors);
		btnColorF.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				btnColorF.setBackground(JColorChooser.showDialog(intFrame, dlgColorTitle, btnColorF.getBackground()));
				state.getFaceVisualizable().setColor(btnColorF.getBackground());
				intFrame.getView().getDrawingArea().repaint();
				setVisible(true);
			}
		});
		
		btnColorOpenF = new JButton();
		btnColorOpenF.setBackground(state.getFaceVisualizable().getOpenFaceColor());
		this.setDimensionComponent(btnColorOpenF, dimBtnColors);
		btnColorOpenF.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				btnColorOpenF.setBackground(JColorChooser.showDialog(intFrame, dlgColorTitle, btnColorOpenF.getBackground()));
				state.getFaceVisualizable().setOpenFaceColor(btnColorOpenF.getBackground());
				intFrame.getView().getDrawingArea().repaint();
				setVisible(true);
			}
		});
		
		
		btnColorSelect = new JButton();
		btnColorSelect.setBackground(state.getGeneralVisualizable().getSelectColor());
		this.setDimensionComponent(btnColorSelect, dimBtnColors);
		btnColorSelect.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				btnColorSelect.setBackground(JColorChooser.showDialog(intFrame, dlgColorTitle, btnColorSelect.getBackground()));
				state.getGeneralVisualizable().setSelectColor(btnColorSelect.getBackground());
				intFrame.getView().getDrawingArea().repaint();
				setVisible(true);
			}
		});

		btnColorFid = new JButton();
		btnColorFid.setBackground(state.getFaceVisualizable().getLabelColor());
		this.setDimensionComponent(btnColorFid, dimBtnColors);
		btnColorFid.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				btnColorFid.setBackground(JColorChooser.showDialog(intFrame, dlgColorTitle, btnColorFid.getBackground()));
				state.getFaceVisualizable().setLabelColor(btnColorFid.getBackground());
				intFrame.getView().getDrawingArea().repaint();
				setVisible(true);
			}
		});

		btnColorDA = new JButton();
		btnColorDA.setBackground(state.getBgcolor());
		this.setDimensionComponent(btnColorDA, dimBtnColors);
		btnColorDA.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				btnColorDA.setBackground(JColorChooser.showDialog(intFrame, dlgColorTitle, btnColorDA.getBackground()));
				state.setBgcolor(btnColorDA.getBackground());
				intFrame.getView().getDrawingArea().setBackground(btnColorDA.getBackground());
				intFrame.getView().getDrawingArea().repaint();
				setVisible(true);
			}
		});
		
		
		btnColorGrid = new JButton();
		btnColorGrid.setBackground(state.getGridColor());
		this.setDimensionComponent(btnColorGrid, dimBtnColors);
		btnColorGrid.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				btnColorGrid.setBackground(JColorChooser.showDialog(intFrame, dlgColorTitle, btnColorGrid.getBackground()));
				state.setGridColor(btnColorGrid.getBackground());
				intFrame.getView().getDrawingArea().setGridColor(btnColorGrid.getBackground());
				intFrame.getView().getDrawingArea().repaint();
				setVisible(true);
			}
		});
		
	
		// ----------------------------------------------------------------------
		// panel ScaleFactor
		JPanel panelColors = new JPanel();
		panelColors.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgColors_msg3")));
		panelColors.setLayout(new GridLayout(9, 2, 0, 5));
		this.setDimensionComponent(panelColors, new Dimension(305, 330));

		panelColors.add(new JLabel(bundle.getString("dlgColors_msg4")));
		panelColors.add(btnColorV);

		panelColors.add(new JLabel(bundle.getString("dlgColors_msg5")));
		panelColors.add(btnColorCtrl);

		panelColors.add(new JLabel(bundle.getString("dlgColors_msg6")));
		panelColors.add(btnColorE);

		panelColors.add(new JLabel(bundle.getString("dlgColors_msg12")));
		panelColors.add(btnColorOpenF);
		
		panelColors.add(new JLabel(bundle.getString("dlgColors_msg7")));
		panelColors.add(btnColorF);

		panelColors.add(new JLabel(bundle.getString("dlgColors_msg8")));
		panelColors.add(btnColorFid);

		panelColors.add(new JLabel(bundle.getString("dlgColors_msg9")));
		panelColors.add(btnColorDA);

		panelColors.add(new JLabel(bundle.getString("dlgColors_msg10")));
		panelColors.add(btnColorGrid);
		
		panelColors.add(new JLabel(bundle.getString("dlgColors_msg11")));
		panelColors.add(btnColorSelect);

		// ----------------------------------------------------------------------
		// panelNorth
		JPanel panelNorth = new JPanel();
		panelNorth.setLayout(new BoxLayout(panelNorth, BoxLayout.Y_AXIS));
		this.setDimensionComponent(panelNorth, new Dimension(305, 330));
		panelNorth.add(panelColors);

		// ----------------------------------------------------------------------
		// panelButtons
		JPanel panelButtons = new JPanel();
		FlowLayout layout2 = new FlowLayout(FlowLayout.CENTER);
		layout2.setHgap(20);
		panelButtons.setLayout(layout2);
		this.setDimensionComponent(panelButtons, new Dimension(280, 35));
		panelButtons.add(btnClose);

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

	/** {@inheritDoc} */
	public void actionPerformed(ActionEvent e) {

		if (e.getSource() == btnClose) {
			this.setVisible(false);
		}
	}

	// ****************************************************************************
} // end

