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
package br.ufmg.dees.insane.xyplot.view.dialog;

import java.awt.Toolkit;

import br.ufmg.dees.insane.commons.dialogs.TabbedDialog;
import br.ufmg.dees.insane.commons.view.ViewState;
import br.ufmg.dees.insane.xyplot.controller.XYPlotController;
import br.ufmg.dees.insane.xyplot.view.InternalInterfaceXYPlot;
import br.ufmg.dees.insane.xyplot.view.XYPlotViewState;

/**
 * @author Samuel Silva Penna, Flavio Fonseca
 * @since June 2005, last modified October 2007
 */
public class SequenceSettingsDialog extends TabbedDialog {

	private static final long serialVersionUID = 1L;
	private final InternalInterfaceXYPlot parent;
	private SequenceDialog[] seqDialog;
	private final XYPlotViewState state;

	/**
	 * Constructor method, calling super with the especific title.
	 * @param parent The parent of the class.
	 * @param s view state
	 */
	public SequenceSettingsDialog(InternalInterfaceXYPlot parent, ViewState s) {
		this.parent = parent;
		state = (XYPlotViewState) s;
		seqDialog = new SequenceDialog[state.getNumberOfSequencesViewStates()];
		for (int i = 0; i < state.getNumberOfSequencesViewStates(); i++) {
			seqDialog[i] = new SequenceDialog("Sequence");
			seqDialog[i].getSequenceTitleField().setText(((XYPlotController) parent.getView().getController()).getModel().getSequence(i).getLabel());
			seqDialog[i].setSizeFontSequenceTitle(state.getSequenceState(i).getTitleFontSize());
			seqDialog[i].setTitleColor(state.getSequenceState(i).getTitleColor());
			seqDialog[i].setMarkColor(state.getSequenceState(i).getMarkColor());
			seqDialog[i].setLineColor(state.getSequenceState(i).getLineColor());
			seqDialog[i].setLineWidth((float) state.getSequenceState(i).getLineWidth());
			seqDialog[i].setMarkFontSize(state.getSequenceState(i).getMarkTextSize());
			if (parent.getModel().getSequence(i).getLabel() != null) {
				this.addTab(parent.getModel().getSequence(i).getLabel(), seqDialog[i].addSequenceTable(parent.getModel().getSequence(i).getLabel()));
			} else {
				this.addTab("Sequence " + (i + 1), seqDialog[i].addSequenceTable("Sequence " + (i + 1) + ":"));
			}
			seqDialog[i].getMarkSizeDecimalField().setValue(state.getSequenceState(i).getMarkSize());
			seqDialog[i].getMarkNumberDecimalField().setValue(state.getSequenceState(i).getMarkNumber());
			seqDialog[i].getTitleFontCombo().setSelectedItem(state.getSequenceState(i).getTitleFont());
			seqDialog[i].getTitleStyleCombo().setSelectedIndex(state.getSequenceState(i).getTitleStyle());
			seqDialog[i].getMarksTypeCombo().setSelectedIndex(state.getSequenceState(i).getMarkType());
			seqDialog[i].getLineTypeCombo().setSelectedIndex(state.getSequenceState(i).getLineType());

//			seqDialog[i].getXInfLimitDecimalField().setValue(parent.getModel().getSequencesList().get(i).getInfLimit().getX());
//			seqDialog[i].getYInfLimitDecimalField().setValue(parent.getModel().getSequencesList().get(i).getInfLimit().getY());
//
//			seqDialog[i].getXSupLimitDecimalField().setValue(parent.getModel().getSequencesList().get(i).getSupLimit().getX());
//			seqDialog[i].getYSupLimitDecimalField().setValue(parent.getModel().getSequencesList().get(i).getSupLimit().getY());

		}
	}

	/**
	 * Shows dialog.
	 * @return an integer
	 */
	public int showDialog() {
		return super.showDialog(parent, "Sequences Settings");
	}

	/** {@inheritDoc} */
	public void approvedPerform() {
		try {
			for (int j = 0; j < state.getNumberOfSequencesViewStates(); j++) {
				this.seqDialog[j].approvedPerform();
			}
			for (int i = 0; i < state.getNumberOfSequencesViewStates(); i++) {
				((XYPlotController) parent.getView().getController()).getModel().getSequence(i).setLabel(seqDialog[i].getSequenceTitleField().getText());
				state.getSequenceState(i).setTitleFont((String) seqDialog[i].getTitleFontCombo().getSelectedItem());
				state.getSequenceState(i).setTitleFontSize((int) seqDialog[i].getSequenceTitleSizeDecimalField().getValue());
				state.getSequenceState(i).setTitleStyle((byte) seqDialog[i].getTitleStyleCombo().getSelectedIndex());
				state.getSequenceState(i).setTitleColor(seqDialog[i].getSeqTitleColorField().getBackground());
				state.getSequenceState(i).setLineColor(seqDialog[i].getLineColorField().getBackground());
				state.getSequenceState(i).setMarkColor(seqDialog[i].getMarksColorField().getBackground());
				state.getSequenceState(i).setLineWidth(seqDialog[i].getLineWidthDecimalField().getValue());
				if (seqDialog[i].getMarksTypeIndex() == 10) {
					state.getSequenceState(i).setMarksOn(false);
				} else {
					state.getSequenceState(i).setMarksOn(true);
				}
				state.getSequenceState(i).setMarkType((byte) seqDialog[i].getMarksTypeIndex());
				if (seqDialog[i].getTextMarksIndex() == 4) {
					state.getSequenceState(i).setMarkTextOn(false);
				} else {
					state.getSequenceState(i).setMarkTextOn(true);
				}
				state.getSequenceState(i).setMarkTextFont(seqDialog[i].getMarksTypeChosen()[seqDialog[i].getTextMarksIndex()]);
				state.getSequenceState(i).setMarkTextFont((String) seqDialog[i].getTitleFontCombo().getSelectedItem());
				state.getSequenceState(i).setMarkTextSize((int) seqDialog[i].getMarkFontSizeDecimalField().getValue());
				state.getSequenceState(i).setMarkSize((int) seqDialog[i].getMarkSizeDecimalField().getValue());
				state.getSequenceState(i).setMarkNumber((int) seqDialog[i].getMarkNumberDecimalField().getValue());
				state.getSequenceState(i).setLineType((byte) seqDialog[i].getLineTypeCombo().getSelectedIndex());
				
//				parent.getModel().getSequencesList().get(i).getInfLimit().setX(seqDialog[i].getXInfLimitDecimalField().getValue());
//				parent.getModel().getSequencesList().get(i).getInfLimit().setY(seqDialog[i].getYInfLimitDecimalField().getValue());
//				parent.getModel().getSequencesList().get(i).getSupLimit().setX(seqDialog[i].getXSupLimitDecimalField().getValue());
//				parent.getModel().getSequencesList().get(i).getSupLimit().setY(seqDialog[i].getYSupLimitDecimalField().getValue());
				
				
			}
			this.setVisible(false);
			(parent.getView()).getController().compose();
			(parent.getView()).getDrawingArea().repaint();
		} catch (Exception err) {
			Toolkit.getDefaultToolkit().beep();
			this.setVisible(false);
		}
	}

	/**
	 * @return the seqDialog
	 */
	public SequenceDialog[] getSeqDialog() {
		return seqDialog;
	}

	/**
	 * @param seqDialog the seqDialog to set
	 */
	public void setSeqDialog(SequenceDialog[] seqDialog) {
		this.seqDialog = seqDialog;
	}

}
