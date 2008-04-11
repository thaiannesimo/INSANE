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
package br.ufmg.dees.insane.xyplot.view;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;

import br.ufmg.dees.insane.commons.view.ViewState;

/**
 * A class representing the state of the model.
 * @author Samuel Penna, Roque Pitangueira
 * @see xyplot_view.InternalInterfaceXYPlot
 * @see xyplot_view.DrawingArea
 * @since April 2005
 */
public class XYPlotViewState extends ViewState implements Serializable {

	private static final long serialVersionUID = 1L;
	
	private TitleViewState titleViewState = new TitleViewState();
	private AxisViewState xAxisViewState = new AxisViewState();
	private AxisViewState yAxisViewState = new AxisViewState();
    
	private GridVisualizable gridVisualizable = new GridVisualizable();
	
	private CaptionState captionState = new CaptionState();
	private TextBoxState textBoxState = new TextBoxState();
	private ArrayList<AxisViewState> axisView = new ArrayList<AxisViewState>();
	private ArrayList<SequenceViewState> sequencesView = new ArrayList<SequenceViewState>();

	private char decimalSeparator = ',';
	
	/**
	 * The class constructor.
	 */
	public XYPlotViewState() {
		axisView.add(xAxisViewState);
		axisView.add(yAxisViewState);
	}

	/**
	 * @return  Returns the titleViewState.
	 */
	public TitleViewState getTitleViewState() {
		return this.titleViewState;
	}

	/**
	 * @return  Returns the xAxisViewState.
	 */
	public AxisViewState getXAxisViewState() {
		return this.axisView.get(0);
	}

	/**
	 * @return  Returns the captionState.
	 */
	public CaptionState getCaptionState() {
		return captionState;
	}

	/**
	 * @param captionState  The captionState to set.
	 */
	public void setCaptionState(CaptionState captionState) {
		this.captionState = captionState;
	}

	/**
	 * @return  Returns the yAxisViewState.
	 */
	public AxisViewState getYAxisViewState() {
		return this.axisView.get(1);
	}

	/**
	 * @param i axis index
	 * @return axis view state
	 */
	public AxisViewState getAxisState(int i) {
		return this.axisView.get(i);
	}

	/**
	 * @param i sequence index
	 * @return sequence view state
	 */
	public SequenceViewState getSequenceState(int i) {
		return this.sequencesView.get(i);
	}

	/**
	 * @param tvs The titleViewState to set.
	 */
	public void setTitleViewState(TitleViewState tvs) {
		this.titleViewState = tvs;
	}

	/**
	 * @param xvs The xAxisViewState to set.
	 */
	public void setXAxisViewState(AxisViewState xvs) {
		this.xAxisViewState = xvs;
		this.axisView.remove(0);
		this.axisView.add(0, xvs);
	}

	/**
	 * @param yvs The yAxisViewState to set.
	 */
	public void setYAxisViewState(AxisViewState yvs) {
		this.yAxisViewState = yvs;
		this.axisView.remove(1);
		this.axisView.add(1, yvs);
	}

	/**
	 * Adds an axis view state.
	 * @param axvs axis view state
	 */
	public void addAxisState(AxisViewState axvs) {
		this.axisView.add(axvs);
	}

	/** 
	 * Add a axis view state in specifeid positon axisView list.
	 * @param axvs The axis view state which will be add.
	 * @param index The position of the axis which will be add the view state.
	 */
	public void add(int index, AxisViewState axvs) {
		this.axisView.add(index, axvs);
	}

	/** 
	 * Returns the list of axis view states.
	 * @return The list of axis view states.
	 */
	public List<AxisViewState> getAxisViewList() {
		return axisView;
	}

	/** 
	 * Sets the list of axis view states.
	 * @param axvs The list of axis view states.
	 */
	public void setAxisViewList(ArrayList<AxisViewState> axvs) {
		axisView = axvs;
	}

	/** 
	 * Returns the number of axis view states.
	 * @return The number of axis view states.
	 */
	public int getNumberOfAxisViewStates() {
		return (axisView.size());
	}

	/** 
	 * Removes a axis view state of this Sequence.
	 * @param axvs The axis view state which will be removed.
	 */
	public void remove(AxisViewState axvs) {
		AxisViewState vs;
		ListIterator<AxisViewState> axsState = axisView.listIterator();
		while (axsState.hasNext()) {
			vs = axsState.next();
			if (vs.equals(axvs)) {
				axsState.remove();
			}
		}
	}

	/** 
	 * Removes a axisView at the specified position of this list.
	 * @param index The position of the axisView which will be removed.
	 */
	public void removeAxisView(int index) {
		sequencesView.remove(index);
	}

	/** 
	 * Sets the SequenceViewState at the specified position in this list.
	 * @param index The SequenceViewState of the point which will be set.
	 * @param axvs The SequenceViewState of this list.
	 */
	public void setAxisViewState(int index, AxisViewState axvs) {
		axisView.set(index, axvs);
	}

	/** 
	 * Returns the position of a specified SequenceViewState in this list.
	 * @param axs The SequenceViewState.
	 * @return the position of a specified SequenceViewState in this list
	 */
	public int indexOf(AxisViewState axs) {
		int index = -1;
		AxisViewState st;
		ListIterator<AxisViewState> ist = axisView.listIterator();
		while (ist.hasNext()) {
			st = ist.next();
			if (st.equals(axs)) {
				index = axisView.indexOf(st);
			}
		}
		return index;
	}

	/** 
	 * Removes all axis from this list.
	 */
	public void clearAxis() {
		axisView.clear();
	}

	/**
	 * Adds a sequence view state.
	 * @param svs sequence view state
	 */
	public void addSequenceState(SequenceViewState svs) {
		this.sequencesView.add(svs);
	}

	/** 
	 * Adds a sequence view state in specifeid positon sequenceView list.
	 * @param svs The sequence view state which will be add.
	 * @param index The position of the sequence which will be add the view state.
	 */
	public void add(int index, SequenceViewState svs) {
		this.sequencesView.add(index, svs);
	}

	/** 
	 * Returns the list of sequences view states.
	 * @return The list of sequence view states.
	 */
	public List<SequenceViewState> getSequencesViewList() {
		return sequencesView;
	}

	/** 
	 * Sets the list of sequences view states.
	 * @param svs The list of sequences view states.
	 */
	public void setSequencesViewList(ArrayList<SequenceViewState> svs) {
		sequencesView = svs;
	}

	/** 
	 * Returns the number of sequences view states.
	 * @return The number of sequence view states.
	 */
	public int getNumberOfSequencesViewStates() {
		return (sequencesView.size());
	}

	/**
	 * Removes a sequence view state of this Sequence.
	 * @param svs The sequence view state which will be removed.
	 */
	public void remove(SequenceViewState svs) {
		SequenceViewState vs;
		ListIterator<SequenceViewState> seqState = sequencesView.listIterator();
		while (seqState.hasNext()) {
			vs = seqState.next();
			if (vs.equals(svs)) {
				seqState.remove();
			}
		}
	}

	/** 
	 * Removes a sequenceViewState at the specified position of this list.
	 * @param index The position of the sequenceViewState which will be removed.
	 */
	public void remove(int index) {
		sequencesView.remove(index);
	}

	/** 
	 * Sets the SequenceViewState at the specified position in this list.
	 * @param index The SequenceViewState of the point which will be set.
	 * @param svs The SequenceViewState of this list.
	 */
	public void setSequenceViewState(int index, SequenceViewState svs) {
		sequencesView.set(index, svs);
	}

	/** 
	 * Returns the position of a specified SequenceViewState in this list.
	 * @param ss The SequenceViewState.
	 * @return the position of a specified SequenceViewState in this list
	 */
	public int indexOf(SequenceViewState ss) {
		int index = -1;
		SequenceViewState st;
		ListIterator<SequenceViewState> ist = sequencesView.listIterator();
		while (ist.hasNext()) {
			st = ist.next();
			if (st.equals(ss)) {
				index = sequencesView.indexOf(st);
			}
		}
		return index;
	}

	/** 
	 * Removes all sequences from this list.
	 */
	public void clearSequences() {
		sequencesView.clear();
	}

	/**
	 * @return  the textBoxState.
	 */
	public TextBoxState getTextBoxState() {
		return textBoxState;
	}

	/**
	 * @param textBoxState The textBoxState to set.
	 */
	public void setTextBoxState(TextBoxState textBoxState) {
		this.textBoxState = textBoxState;
	}

	/**The method return the getGridVisualizable.
	 * @return the gridVisualizable
	 */
	public GridVisualizable getGridVisualizable() {
		return gridVisualizable;
	}

	/**The method sets the GridVisualizable.
	 * @param gridVisualizable the gridVisualizable to set
	 */
	public void setGridVisualizable(GridVisualizable gridVisualizable) {
		this.gridVisualizable = gridVisualizable;
	}

	/**The method return the getDecimalSeparetor.
	 * @return the decimalSeparetor
	 */
	public char getDecimalSeparator() {
		return decimalSeparator;
	}

	/**The method sets the String.
	 * @param decimalSeparetor the decimalSeparetor to set
	 */
	public void setDecimalSeparator(char decimalSeparetor) {
		this.decimalSeparator = decimalSeparetor;
	}

}
