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
import java.awt.Color;
import java.awt.ComponentOrientation;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JColorChooser;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JInternalFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;
import br.ufmg.dees.insane.ui.rich.prep.view.PrepViewState;

/**
 * A class representing a dialog to settings.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 22/08/2007
 */
public class MeshSettingsDialog extends JDialog implements ActionListener {

	private static final long		serialVersionUID	= 1L;
	private JButton					btnCancel, btnOk, btnApply;
	private JCheckBox				chkVertexId			= null;
	private JCheckBox				chkCoords			= null;
	private JCheckBox				chkEdgeId			= null;
	private JCheckBox				chkCtrlPt			= null;
	private JCheckBox				chkFaceId			= null;
	private JCheckBox				chkVertexSel		= null;
	private JCheckBox				chkEdgeSel			= null;
	private JCheckBox				chkFaceSel			= null;
	private JButton					btnColorV			= null;
	private JButton					btnColorE			= null;
	private JButton					btnColorF			= null;
	private JTextField				txtfFontV			= null;
	private JTextField				txtfFontE			= null;
	private JTextField				txtfFontF			= null;
	private JTextField				txtfSizeV			= null;
	private JLabel					lblFontV			= null;
	private JLabel					lblFontE			= null;
	private JLabel					lblFontF			= null;
	private JLabel					lblFillType			= null;
	private JLabel					lblSizeV			= null;
	private JComboBox				cmbFillType;
	private Container				container;
	private InternalInterface		intFrame;
	private PrepViewState			state;
	private static final Dimension	DIMPANEL = new Dimension(170, 70);
	private ResourceBundle			bundle;


// ****************************************************************************

	
	/**
	 * Default constructor.
	 * @param parent The InternalInterface
	 */
	public MeshSettingsDialog(JInternalFrame parent) {
		this.intFrame = (InternalInterface) parent;
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
		this.state = (PrepViewState) this.intFrame.getView().getViewState();
		initialize();
		this.setTitle(bundle.getString("dlgVEF_msg0"));
		int w = 540;
		int h = 250;
		this.setSize(w, h);
		this.setPreferredSize(new Dimension(w, h));
		this.setMinimumSize(new Dimension(w, h));
		this.setMaximumSize(new Dimension(w, h));
		this.setLocationRelativeTo(this.intFrame.getOwner());
		this.setVisible(true);
		this.setResizable(false);
		this.setModal(true);
		this.validate();
		this.setAlwaysOnTop(true);
	}

// ****************************************************************************

	/**
	 *  Initialize the components.
	 */
	public void initialize() {
		// ComboBox
		cmbFillType = new JComboBox();
		cmbFillType.addItem(bundle.getString("dlgVEF_msg8"));
		cmbFillType.addItem(bundle.getString("dlgVEF_msg9"));
		cmbFillType.addItem(bundle.getString("dlgVEF_msg10"));

		int selIndex = 1;
		String fillType = state.getFaceVisualizable().getFillType();
		if (fillType.equals("NONE")) {
			selIndex = 0;
		}
		if (fillType.equals("TRANSPARENT")) {
			selIndex = 1;
		}
		if (fillType.equals("OPAQUE")) {
			selIndex = 2;
		}

		cmbFillType.setSelectedIndex(selIndex);

		cmbFillType.setPreferredSize(new Dimension(75, 20));
		cmbFillType.add(new Container());

		// ----------------------------------------------------------------------
		// CheckBox
		chkVertexId = new JCheckBox();
		chkVertexId.setSelected(state.getVertexVisualizable().isLabelOn());
		chkVertexId.setPreferredSize(new Dimension(85, 20));
		chkVertexId.setText(bundle.getString("dlgVEF_msg4"));

		chkCoords = new JCheckBox();
		chkCoords.setSelected(state.getVertexVisualizable().isCoordsOn());
		chkCoords.setPreferredSize(new Dimension(150, 20));
		chkCoords.setText(bundle.getString("dlgVEF_msg5"));

		chkEdgeId = new JCheckBox();
		chkEdgeId.setSelected(state.getEdgeVisualizable().isLabelOn());
		chkEdgeId.setPreferredSize(new Dimension(85, 20));
		chkEdgeId.setText(bundle.getString("dlgVEF_msg4"));

		chkFaceId = new JCheckBox();
		chkFaceId.setSelected(state.getFaceVisualizable().isLabelOn());
		chkFaceId.setPreferredSize(new Dimension(85, 20));
		chkFaceId.setText(bundle.getString("dlgVEF_msg4"));

		chkVertexSel = new JCheckBox();
		chkVertexSel.setSelected(state.getVertexVisualizable().isSelectable());
		chkVertexSel.setPreferredSize(new Dimension(100, 20));
		chkVertexSel.setText(bundle.getString("dlgVEF_msg6"));

		chkEdgeSel = new JCheckBox();
		chkEdgeSel.setSelected(state.getEdgeVisualizable().isSelectable());
		chkEdgeSel.setPreferredSize(new Dimension(100, 20));
		chkEdgeSel.setText(bundle.getString("dlgVEF_msg6"));

		chkFaceSel = new JCheckBox();
		chkFaceSel.setSelected(state.getFaceVisualizable().isSelectable());
		chkFaceSel.setPreferredSize(new Dimension(100, 20));
		chkFaceSel.setText(bundle.getString("dlgVEF_msg6"));

		chkCtrlPt = new JCheckBox();
		chkCtrlPt.setSelected(state.getVertexVisualizable().isCtrlPtsOn());
		chkCtrlPt.setPreferredSize(new Dimension(170, 20));
		chkCtrlPt.setText(bundle.getString("dlgVEF_msg7"));

		// ----------------------------------------------------------------------
		// Buttons
		btnOk = new JButton(bundle.getString("btnOk"));
		btnOk.setPreferredSize(new Dimension(85, 25));
		btnOk.addActionListener(this);
		getRootPane().setDefaultButton(btnOk);

		btnCancel = new JButton(bundle.getString("btnCancel"));
		btnCancel.setPreferredSize(new Dimension(85, 25));
		btnCancel.addActionListener(this);

		btnApply = new JButton(bundle.getString("btnApply"));
		btnApply.setPreferredSize(new Dimension(85, 25));
		btnApply.addActionListener(this);

		btnColorV = new JButton();
		btnColorV.setPreferredSize(new Dimension(70, 20));
		btnColorV.setBackground(state.getVertexVisualizable().getColor());
		btnColorV.addActionListener(this);

		btnColorE = new JButton();
		btnColorE.setPreferredSize(new Dimension(70, 20));
		btnColorE.setBackground(state.getEdgeVisualizable().getColor());
		btnColorE.addActionListener(this);

		btnColorF = new JButton();
		btnColorF.setPreferredSize(new Dimension(70, 20));
		btnColorF.setBackground(state.getFaceVisualizable().getColor());
		btnColorF.addActionListener(this);
		
		// ----------------------------------------------------------------------
		// TextFields
		int w1 = 30;
		int h1 = 20;

		txtfFontV = new JTextField("" + state.getVertexVisualizable().getLabelSize());
		txtfFontV.setMinimumSize(new Dimension(w1, h1));
		txtfFontV.setPreferredSize(new Dimension(w1, h1));
		txtfFontV.setHorizontalAlignment(SwingConstants.LEFT);
		txtfFontV.setComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);

		txtfSizeV = new JTextField("" + state.getVertexVisualizable().getMarkSize());
		txtfSizeV.setMinimumSize(new Dimension(w1, h1));
		txtfSizeV.setPreferredSize(new Dimension(w1, h1));
		txtfSizeV.setHorizontalAlignment(SwingConstants.LEFT);
		txtfSizeV.setComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);

		txtfFontE = new JTextField("" + state.getEdgeVisualizable().getLabelSize());
		txtfFontE.setMinimumSize(new Dimension(w1, h1));
		txtfFontE.setPreferredSize(new Dimension(w1, h1));
		txtfFontE.setHorizontalAlignment(SwingConstants.LEFT);
		txtfFontE.setComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);

		txtfFontF = new JTextField("" + state.getFaceVisualizable().getLabelSize());
		txtfFontF.setMinimumSize(new Dimension(w1, h1));
		txtfFontF.setPreferredSize(new Dimension(w1, h1));
		txtfFontF.setHorizontalAlignment(SwingConstants.LEFT);
		txtfFontF.setComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);

		// ----------------------------------------------------------------------
		// Labels
		int lblW = 80;
		int lblH = 20;

		lblFontV = new JLabel();
		lblFontV.setText(bundle.getString("dlgVEF_msg11"));
		lblFontV.setMinimumSize(new Dimension(lblW, lblH));
		lblFontV.setPreferredSize(new Dimension(lblW, lblH));
		lblFontV.setHorizontalAlignment(SwingConstants.LEFT);

		lblSizeV = new JLabel();
		lblSizeV.setText(bundle.getString("dlgVEF_msg12"));
		lblSizeV.setMinimumSize(new Dimension(lblW, lblH));
		lblSizeV.setPreferredSize(new Dimension(lblW, lblH));
		lblSizeV.setHorizontalAlignment(SwingConstants.LEFT);

		lblFontE = new JLabel();
		lblFontE.setText(bundle.getString("dlgVEF_msg11"));
		lblFontE.setMinimumSize(new Dimension(lblW, lblH));
		lblFontE.setPreferredSize(new Dimension(lblW, lblH));
		lblFontE.setHorizontalAlignment(SwingConstants.LEFT);

		lblFontF = new JLabel();
		lblFontF.setText(bundle.getString("dlgVEF_msg11"));
		lblFontF.setMinimumSize(new Dimension(lblW, lblH));
		lblFontF.setPreferredSize(new Dimension(lblW, lblH));
		lblFontF.setHorizontalAlignment(SwingConstants.LEFT);

		lblFillType = new JLabel();
		lblFillType.setText(bundle.getString("dlgVEF_msg13"));
		lblFillType.setMinimumSize(new Dimension(lblW, lblH));
		lblFillType.setPreferredSize(new Dimension(lblW, lblH));
		lblFillType.setHorizontalAlignment(SwingConstants.LEFT);

		// ----------------------------------------------------------------------
		// Container
		container = getContentPane();
		container.add(BorderLayout.CENTER, this.getPanelMain());
		container.add(BorderLayout.SOUTH, this.getPanelButtons());
	}

// ****************************************************************************

	/**
	 * @return panelButtons
	 */
	private JPanel getPanelButtons() {
		JPanel panelButtons = new JPanel();
		FlowLayout flow1 = new FlowLayout();
		flow1.setAlignment(FlowLayout.CENTER);
		flow1.setHgap(15);
		panelButtons.setLayout(flow1);
		panelButtons.add(btnApply);
		panelButtons.add(btnOk);
		panelButtons.add(btnCancel);

		return panelButtons;
	}

// ****************************************************************************

	
	/**
	 * @return panelVertex
	 */
	private JPanel getPanelVertex() {
		JPanel panelVertex = new JPanel();
		panelVertex.setLayout(new BoxLayout(panelVertex, BoxLayout.Y_AXIS));
		panelVertex.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgVEF_msg1")));
		panelVertex.setPreferredSize(DIMPANEL);

		FlowLayout flow1 = new FlowLayout();
		flow1.setAlignment(FlowLayout.LEFT);
		flow1.setHgap(0);
		flow1.setVgap(0);

		JPanel pVertexRow1 = new JPanel();
		pVertexRow1.setLayout(flow1);
		pVertexRow1.add(chkVertexId);
		pVertexRow1.add(btnColorV);

		JPanel pVertexRow2 = new JPanel();
		pVertexRow2.setLayout(flow1);
		pVertexRow2.add(chkVertexSel);

		JPanel pVertexRow3 = new JPanel();
		pVertexRow3.setLayout(flow1);
		pVertexRow3.add(lblFontV);
		pVertexRow3.add(txtfFontV);

		JPanel pVertexRow4 = new JPanel();
		pVertexRow4.setLayout(flow1);
		pVertexRow4.add(lblSizeV);
		pVertexRow4.add(txtfSizeV);

		JPanel pVertexRow5 = new JPanel();
		pVertexRow5.setLayout(flow1);
		pVertexRow5.add(chkCoords);

		panelVertex.add(pVertexRow1);
		panelVertex.add(pVertexRow2);
		panelVertex.add(pVertexRow3);
		panelVertex.add(pVertexRow4);
		panelVertex.add(pVertexRow5);

		return panelVertex;
	}

// ****************************************************************************

	
	/**
	 * @return panelEdge
	 */
	private JPanel getPanelEdge() {
		JPanel panelEdge = new JPanel();
		panelEdge.setLayout(new BoxLayout(panelEdge, BoxLayout.Y_AXIS));
		panelEdge.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgVEF_msg2")));
		panelEdge.setPreferredSize(DIMPANEL);

		FlowLayout flow2 = new FlowLayout();
		flow2.setAlignment(FlowLayout.LEFT);
		flow2.setHgap(0);
		flow2.setVgap(0);

		JPanel pEdgeRow1 = new JPanel();
		pEdgeRow1.setLayout(flow2);
		pEdgeRow1.add(chkEdgeId);
		pEdgeRow1.add(btnColorE);

		JPanel pEdgeRow2 = new JPanel();
		pEdgeRow2.setLayout(flow2);
		pEdgeRow2.add(chkEdgeSel);

		JPanel pEdgeRow3 = new JPanel();
		pEdgeRow3.setLayout(flow2);
		pEdgeRow3.add(lblFontE);
		pEdgeRow3.add(txtfFontE);

		JPanel pEdgeRow4 = new JPanel();
		pEdgeRow4.setLayout(flow2);
		pEdgeRow4.add(new JLabel(" "));

		JPanel pEdgeRow5 = new JPanel();
		pEdgeRow5.setLayout(flow2);
		pEdgeRow5.add(chkCtrlPt);

		panelEdge.add(pEdgeRow1);
		panelEdge.add(pEdgeRow2);
		panelEdge.add(pEdgeRow3);
		panelEdge.add(pEdgeRow4);
		panelEdge.add(pEdgeRow5);

		return panelEdge;
	}

// ****************************************************************************

	
	/**
	 * @return panelFace
	 */
	private JPanel getPanelFace() {
		JPanel panelFace = new JPanel();
		panelFace.setLayout(new BoxLayout(panelFace, BoxLayout.Y_AXIS));
		panelFace.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgVEF_msg3")));
		panelFace.setPreferredSize(DIMPANEL);

		FlowLayout flow3 = new FlowLayout();
		flow3.setAlignment(FlowLayout.LEFT);
		flow3.setHgap(0);
		flow3.setVgap(0);

		JPanel pFaceRow1 = new JPanel();
		pFaceRow1.setLayout(flow3);
		pFaceRow1.add(chkFaceId);
		pFaceRow1.add(btnColorF);

		JPanel pFaceRow2 = new JPanel();
		pFaceRow2.setLayout(flow3);
		pFaceRow2.add(chkFaceSel);

		JPanel pFaceRow3 = new JPanel();
		pFaceRow3.setLayout(flow3);
		pFaceRow3.add(lblFontF);
		pFaceRow3.add(txtfFontF);

		JPanel pFaceRow4 = new JPanel();
		pFaceRow4.setLayout(flow3);
		pFaceRow4.add(lblFillType);
		pFaceRow4.add(cmbFillType);

		JPanel pFaceRow5 = new JPanel();
		pFaceRow5.setLayout(flow3);
		pFaceRow5.add(new JLabel(" "));

		panelFace.add(pFaceRow1);
		panelFace.add(pFaceRow2);
		panelFace.add(pFaceRow3);
		panelFace.add(pFaceRow4);
		panelFace.add(pFaceRow5);

		return panelFace;
	}

// ****************************************************************************

	/**
	 * @return panelMain
	 */
	private JPanel getPanelMain() {
		JPanel panelMain = new JPanel();
		panelMain.setLayout(new BoxLayout(panelMain, BoxLayout.X_AXIS));
		panelMain.add(this.getPanelVertex());
		panelMain.add(this.getPanelEdge());
		panelMain.add(this.getPanelFace());

		return panelMain;
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void actionPerformed(ActionEvent e) {

		if (e.getSource() == btnOk) {
			this.applySettings();
			this.setVisible(false);
		} else if (e.getSource() == btnApply) {
			this.applySettings();
			this.setVisible(true);
		} else if (e.getSource() == btnColorV) {
			btnColorV.setBackground(JColorChooser.showDialog(this, bundle.getString("dlgVEF_msg14"), btnColorV.getBackground()));
		} else if (e.getSource() == btnColorE) {
			btnColorE.setBackground(JColorChooser.showDialog(this, bundle.getString("dlgVEF_msg15"), btnColorE.getBackground()));
		} else if (e.getSource() == btnColorF) {
			btnColorF.setBackground(JColorChooser.showDialog(this, bundle.getString("dlgVEF_msg16"), btnColorF.getBackground()));
		} else {
			this.setVisible(false);
		}
	} // fim do m�todo actionPerformed

// ****************************************************************************

	
	/**
	 *  Applies the settings.
	 */
	private void applySettings() {
		try {
			state.getVertexVisualizable().setSelectable(chkVertexSel.isSelected());
			state.getVertexVisualizable().setCtrlPtsOn(chkCtrlPt.isSelected());
			state.getVertexVisualizable().setLabelOn(chkVertexId.isSelected());
			state.getVertexVisualizable().setCoordsOn(chkCoords.isSelected());
			state.getVertexVisualizable().setLabelColor(btnColorV.getBackground());
			state.getVertexVisualizable().setColor(btnColorV.getBackground());
			state.getVertexVisualizable().setLabelSize(Integer.valueOf(txtfFontV.getText()));
			state.getVertexVisualizable().setMarkSize(Integer.valueOf(txtfSizeV.getText()));

			state.getEdgeVisualizable().setSelectable(chkEdgeSel.isSelected());
			state.getEdgeVisualizable().setLabelOn(chkEdgeId.isSelected());
			state.getEdgeVisualizable().setLabelColor(btnColorE.getBackground());
			state.getEdgeVisualizable().setColor(btnColorE.getBackground());
			state.getEdgeVisualizable().setLabelSize(Integer.valueOf(txtfFontE.getText()));

			state.getFaceVisualizable().setSelectable(chkFaceSel.isSelected());
			state.getFaceVisualizable().setLabelOn(chkFaceId.isSelected());
			state.getFaceVisualizable().setColor(btnColorF.getBackground());
			state.getFaceVisualizable().setLabelSize(Integer.valueOf(txtfFontF.getText()));

			int selIndex = cmbFillType.getSelectedIndex();
			if (selIndex == 0) {
				state.getFaceVisualizable().setFillType("NONE");
			}
			if (selIndex == 1) {
				state.getFaceVisualizable().setFillType("TRANSPARENT");
			}
			if (selIndex == 2) {
				state.getFaceVisualizable().setFillType("OPAQUE");
			}
			
			
			// Updates the show buttons
			Color c = new Color(238, 238, 238);
			if (this.state.getVertexVisualizable().isLabelOn()) {
				InternalInterfaceMesh.getShowNodesLabelButton().setBackground(Color.cyan);
			} else {
				InternalInterfaceMesh.getShowNodesLabelButton().setBackground(c);
			}
			
			if (this.state.getVertexVisualizable().isCoordsOn()) {
				InternalInterfaceMesh.getShowNodesCoordsButton().setBackground(Color.cyan);
			} else {
				InternalInterfaceMesh.getShowNodesCoordsButton().setBackground(c);
			}
			
			if (this.state.getFaceVisualizable().isLabelOn()) {
				InternalInterfaceMesh.getShowElementsLabelsButton().setBackground(Color.cyan);
			} else {
				InternalInterfaceMesh.getShowElementsLabelsButton().setBackground(c);
			}

			// Composing and repainting
			intFrame.getView().getController().compose();
			intFrame.getView().getDrawingArea().repaint();
		} catch (Exception exc) {
			String message = bundle.getString("dlgVEF_msg17");
			JOptionPane.showMessageDialog(intFrame.getOwner(), message, bundle.getString("dlgAlertMsg1"), JOptionPane.WARNING_MESSAGE);
		}
	}

// ****************************************************************************
}

