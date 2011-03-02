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
package br.ufmg.dees.insane.xyzPlotJOGL.view;

import java.awt.Color;
import java.io.Serializable;
import java.util.ArrayList;

import br.ufmg.dees.insane.commons.visualizable.AxisVisualizable;
import br.ufmg.dees.insane.drawingAreaJOGL.view.ViewStateJOGL;

/**
 * A class representing the state of the model.
 * @author Samuel Silva Penna
 * @since 03/06/2010
 */
public class XYZPlotViewStateJOGL extends ViewStateJOGL implements Serializable {

	private static final long serialVersionUID = 1L;

	private AxisVisualizable xAxisViewState = new AxisVisualizable();
	private AxisVisualizable yAxisViewState = new AxisVisualizable();
	private AxisVisualizable zAxisViewState = new AxisVisualizable();

	private ArrayList<SequenceVisualizable> sequencesView = new ArrayList<SequenceVisualizable>();

	private GridVisualizable gridVisualizable = new GridVisualizable();
	private TitleVisualizable titleViewState = new TitleVisualizable();
	private CaptionVisualizable captionState = new CaptionVisualizable();

	private char decimalSeparator = ',';

	/**
	 * The class constructor.
	 */
	public XYZPlotViewStateJOGL() {

	}

	/**
	 * Return the AxisVisualizable.
	 * @return the xAxisViewState the AxisVisualizable.
	 */
	public AxisVisualizable getxAxisViewState() {
		return xAxisViewState;
	}

	/**
	 * Set the AxisVisualizable to xAxisViewState.
	 * @param xAxisViewState the xAxisViewState to set
	 */
	public void setxAxisViewState(AxisVisualizable xAxisViewState) {
		this.xAxisViewState = xAxisViewState;
	}

	/**
	 * Return the AxisVisualizable.
	 * @return the yAxisViewState the AxisVisualizable.
	 */
	public AxisVisualizable getyAxisViewState() {
		return yAxisViewState;
	}

	/**
	 * Set the AxisVisualizable to yAxisViewState.
	 * @param yAxisViewState the yAxisViewState to set
	 */
	public void setyAxisViewState(AxisVisualizable yAxisViewState) {
		this.yAxisViewState = yAxisViewState;
	}

	/**
	 * Return the AxisVisualizable.
	 * @return the zAxisViewState the AxisVisualizable.
	 */
	public AxisVisualizable getzAxisViewState() {
		return zAxisViewState;
	}

	/**
	 * Set the AxisVisualizable to zAxisViewState.
	 * @param zAxisViewState the zAxisViewState to set
	 */
	public void setzAxisViewState(AxisVisualizable zAxisViewState) {
		this.zAxisViewState = zAxisViewState;
	}

	/**
	 * Return the GridVisualizable.
	 * @return the gridVisualizable the GridVisualizable.
	 */
	public GridVisualizable getGridVisualizable() {
		return gridVisualizable;
	}

	/**
	 * Set the GridVisualizable to gridVisualizable.
	 * @param gridVisualizable the gridVisualizable to set
	 */
	public void setGridVisualizable(GridVisualizable gridVisualizable) {
		this.gridVisualizable = gridVisualizable;
	}

	/**
	 * Return the TitleViewState.
	 * @return the titleViewState the TitleViewState.
	 */
	public TitleVisualizable getTitleViewState() {
		return titleViewState;
	}

	/**
	 * Set the TitleViewState to titleViewState.
	 * @param titleViewState the titleViewState to set
	 */
	public void setTitleViewState(TitleVisualizable titleViewState) {
		this.titleViewState = titleViewState;
	}

	/**
	 * Return the CaptionState.
	 * @return the captionState the CaptionState.
	 */
	public CaptionVisualizable getCaptionState() {
		return captionState;
	}

	/**
	 * Set the CaptionState to captionState.
	 * @param captionState the captionState to set
	 */
	public void setCaptionState(CaptionVisualizable captionState) {
		this.captionState = captionState;
	}

	/**
	 * Return the char.
	 * @return the decimalSeparator the char.
	 */
	public char getDecimalSeparator() {
		return decimalSeparator;
	}

	/**
	 * Set the char to decimalSeparator.
	 * @param decimalSeparator the decimalSeparator to set
	 */
	public void setDecimalSeparator(char decimalSeparator) {
		this.decimalSeparator = decimalSeparator;
	}

	/**
	 * Return the ArrayList<SequenceViewState>.
	 * @return the sequencesView the ArrayList<SequenceViewState>.
	 */
	public ArrayList<SequenceVisualizable> getSequencesView() {
		return sequencesView;
	}

	/**
	 * Set the ArrayList<SequenceViewState> to sequencesView.
	 * @param sequencesView the sequencesView to set
	 */
	public void setSequencesView(ArrayList<SequenceVisualizable> sequencesView) {
		this.sequencesView = sequencesView;
	}

	/**
	 * Return the ArrayList<SequenceViewState>.
	 * @param i int
	 * @return the sequencesView the ArrayList<SequenceViewState>.
	 */
	public SequenceVisualizable getSequencesVisualizable(int i) {
		SequenceVisualizable visualizable;
		if (this.sequencesView.size() > 0) {
			visualizable = this.sequencesView.get(i);
		} else {
			visualizable = new SequenceVisualizable();
			this.sequencesView.add(i, visualizable);
		}
		return visualizable;
	}

	/**
	 * Set the ArrayList<SequenceViewState> to sequencesView.
	 * @param i int
	 * @param visualizable the sequencesView to set.
	 */
	public void setSequenceVisualizable(int i, SequenceVisualizable visualizable) {
		this.sequencesView.add(i, visualizable);
	}

	/**
	 * Set the ArrayList<SequenceViewState> to sequencesView.
	 * @param visualizable the sequencesView to set
	 */
	public void addSequenceVisualizable(SequenceVisualizable visualizable) {
		this.sequencesView.add(visualizable);
	}

	/**
	 * Default.
	 */
	public void setDefaultView() {
		this.xAxisViewState.setIsOn(true);
		this.xAxisViewState.setColor(Color.GRAY);
		this.xAxisViewState.setMainMarksOn(true);
		this.xAxisViewState.setSecondaryMarksOn(true);

		this.yAxisViewState.setIsOn(true);
		this.yAxisViewState.setColor(Color.GRAY);
		this.yAxisViewState.setMainMarksOn(true);
		this.yAxisViewState.setSecondaryMarksOn(true);

		this.zAxisViewState.setIsOn(true);
		this.zAxisViewState.setColor(Color.GRAY);
		this.zAxisViewState.setMainMarksOn(true);
		this.zAxisViewState.setSecondaryMarksOn(true);

		this.gridVisualizable.setIsOn(true);
		this.gridVisualizable.setColor(Color.GRAY);
		this.gridVisualizable.setXMainLinesOn(true);
		this.gridVisualizable.setXSecondaryLineColor(Color.GREEN);
		this.gridVisualizable.setXSecondaryLinesOn(true);
		this.gridVisualizable.setYMainLinesOn(true);
		this.gridVisualizable.setYSecondaryLineColor(Color.GREEN);
		this.gridVisualizable.setYSecondaryLinesOn(true);
		this.gridVisualizable.setBoundaryLineColor(Color.GRAY);
		this.gridVisualizable.setBoundaryOn(true);

		for (int i = 0; i < 20; i++) {
			SequenceVisualizable visualizable = new SequenceVisualizable();
			visualizable.setLineOn(true);
			visualizable.setLineColor(ColorSelection.colorList()[i]);

			visualizable.setMarksOn(true);
			visualizable.setMarkColor(ColorSelection.colorList()[i]);
		}
	}

}
