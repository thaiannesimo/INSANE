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

package br.ufmg.dees.insane.xyzplot.view;

import br.ufmg.dees.insane.commons.view.jogl.ViewState;
import br.ufmg.dees.insane.commons.visualizable.AxisVisualizable;

import java.awt.Color;
import java.io.Serializable;
import java.util.ArrayList;

/**
 * A class representing the state of the model.
 * 
 * @author Samuel Silva Penna
 * @since 03/06/2010
 */
public class XyzPlotViewState extends ViewState implements Serializable {

  private static final long serialVersionUID = 1L;

  private AxisVisualizable xaxisViewState = new AxisVisualizable();
  private AxisVisualizable yaxisViewState = new AxisVisualizable();
  private AxisVisualizable zaxisViewState = new AxisVisualizable();

  private ArrayList<SequenceVisualizable> sequencesView = new ArrayList<SequenceVisualizable>();

  private GridVisualizable gridVisualizable = new GridVisualizable();
  private TitleVisualizable titleViewState = new TitleVisualizable();
  private CaptionVisualizable captionState = new CaptionVisualizable();
  
  
  
  
  private char decimalSeparator = ',';

  /**
   * The class constructor.
   */
  public XyzPlotViewState() {

  }

  /**
   * Return the AxisVisualizable.
   * 
   * @return the xAxisViewState the AxisVisualizable.
   */
  public AxisVisualizable getxAxisViewState() {
    return xaxisViewState;
  }

  /**
   * Set the AxisVisualizable to xAxisViewState.
   * 
   * @param xaxisViewState the xAxisViewState to set
   */
  public void setxAxisViewState(AxisVisualizable xaxisViewState) {
    this.xaxisViewState = xaxisViewState;
  }

  /**
   * Return the AxisVisualizable.
   * 
   * @return the yAxisViewState the AxisVisualizable.
   */
  public AxisVisualizable getyAxisViewState() {
    return yaxisViewState;
  }

  /**
   * Set the AxisVisualizable to yAxisViewState.
   * 
   * @param yaxisViewState the yAxisViewState to set
   */
  public void setyAxisViewState(AxisVisualizable yaxisViewState) {
    this.yaxisViewState = yaxisViewState;
  }

  /**
   * Return the AxisVisualizable.
   * 
   * @return the zAxisViewState the AxisVisualizable.
   */
  public AxisVisualizable getzAxisViewState() {
    return zaxisViewState;
  }

  /**
   * Set the AxisVisualizable to zAxisViewState.
   * 
   * @param zaxisViewState the zAxisViewState to set
   */
  public void setzAxisViewState(AxisVisualizable zaxisViewState) {
    this.zaxisViewState = zaxisViewState;
  }

  /**
   * Return the GridVisualizable.
   * 
   * @return the gridVisualizable the GridVisualizable.
   */
  public GridVisualizable getGridVisualizable() {
    return gridVisualizable;
  }

  /**
   * Set the GridVisualizable to gridVisualizable.
   * 
   * @param gridVisualizable the gridVisualizable to set
   */
  public void setGridVisualizable(GridVisualizable gridVisualizable) {
    this.gridVisualizable = gridVisualizable;
  }

  /**
   * Return the TitleViewState.
   * 
   * @return the titleViewState the TitleViewState.
   */
  public TitleVisualizable getTitleViewState() {
    return titleViewState;
  }

  /**
   * Set the TitleViewState to titleViewState.
   * 
   * @param titleViewState the titleViewState to set
   */
  public void setTitleViewState(TitleVisualizable titleViewState) {
    this.titleViewState = titleViewState;
  }

  /**
   * Return the CaptionState.
   * 
   * @return the captionState the CaptionState.
   */
  public CaptionVisualizable getCaptionState() {
    return captionState;
  }

  /**
   * Set the CaptionState to captionState.
   * 
   * @param captionState the captionState to set
   */
  public void setCaptionState(CaptionVisualizable captionState) {
    this.captionState = captionState;
  }

  /**
   * Return the char.
   * 
   * @return the decimalSeparator the char.
   */
  public char getDecimalSeparator() {
    return decimalSeparator;
  }

  /**
   * Set the char to decimalSeparator.
   * 
   * @param decimalSeparator the decimalSeparator to set
   */
  public void setDecimalSeparator(char decimalSeparator) {
    this.decimalSeparator = decimalSeparator;
  }

  /**
   * Return the ArrayList of SequenceViewState.
   * 
   * @return the sequencesView the ArrayList of SequenceViewState.
   */
  public ArrayList<SequenceVisualizable> getSequencesView() {
    return sequencesView;
  }

  /**
   * Set the ArrayList of SequenceViewState to sequencesView.
   * 
   * @param sequencesView the sequencesView to set
   */
  public void setSequencesView(ArrayList<SequenceVisualizable> sequencesView) {
    this.sequencesView = sequencesView;
  }

  /**
   * Return the ArrayList of SequenceViewState.
   * 
   * @param seq int
   * @return the sequencesView the ArrayList of SequenceViewState.
   */
  public SequenceVisualizable getSequencesVisualizable(int seq) {
    SequenceVisualizable visualizable;
    if (this.sequencesView.size() > 0) {
      visualizable = this.sequencesView.get(seq);
    } else {
      visualizable = new SequenceVisualizable();
      this.sequencesView.add(seq, visualizable);
    }
    return visualizable;
  }

  /**
   * Set the ArrayList of SequenceViewState.
   * 
   * @param seq int
   * @param visualizable the sequencesView to set.
   */
  public void setSequenceVisualizable(int seq, SequenceVisualizable visualizable) {
    this.sequencesView.add(seq, visualizable);
  }
  
  /**
   * Set the ArrayList of SequenceViewState.
   * 
   * @param seq int
   * @param visualizable the sequencesView to set.
   */
  public void setSequenceVisualizable(ArrayList<SequenceVisualizable> visualizables) {
    this.sequencesView = visualizables;
  }

  /**
   * Set the ArrayList of SequenceViewState.
   * 
   * @param visualizable the sequencesView to set
   */
  public void addSequenceVisualizable(SequenceVisualizable visualizable) {
    this.sequencesView.add(visualizable);
  }

  /**
   * Default.
   */
  public void setDefaultView() {
    this.xaxisViewState.setIsOn(true);
    this.xaxisViewState.setColor(Color.GRAY);
    this.xaxisViewState.setMainMarksOn(true);
    this.xaxisViewState.setSecondaryMarksOn(true);

    this.yaxisViewState.setIsOn(true);
    this.yaxisViewState.setColor(Color.GRAY);
    this.yaxisViewState.setMainMarksOn(true);
    this.yaxisViewState.setSecondaryMarksOn(true);

    this.zaxisViewState.setIsOn(true);
    this.zaxisViewState.setColor(Color.GRAY);
    this.zaxisViewState.setMainMarksOn(true);
    this.zaxisViewState.setSecondaryMarksOn(true);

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
