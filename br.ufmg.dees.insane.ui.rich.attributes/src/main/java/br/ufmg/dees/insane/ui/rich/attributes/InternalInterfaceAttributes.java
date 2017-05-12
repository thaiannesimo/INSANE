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

package br.ufmg.dees.insane.ui.rich.attributes;

import br.ufmg.dees.insane.commons.view.InsaneInternalInterface;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.parser.combinations.Combinable;
import br.ufmg.dees.insane.parser.combinations.FramedDynamicLinearModalAnalysis;
import br.ufmg.dees.insane.parser.combinations.FramedStaticGeometricallyNonLinearAnalysis;
import br.ufmg.dees.insane.parser.combinations.FramedStaticLinearAnalysis;
import br.ufmg.dees.insane.parser.combinations.FramedStaticPhisicallyNonLinearAnalysis;
import br.ufmg.dees.insane.parser.combinations.PlaneStaticAnalysis;
import br.ufmg.dees.insane.solution.Solution;

import javax.swing.JComponent;
import javax.swing.event.InternalFrameListener;

/**
 * InternalInterfaceAttributes class.
 * @author Samuel Silva Penna
 * @since march 2011 (02/03/2011)
 */
public abstract class InternalInterfaceAttributes extends InsaneInternalInterface implements InternalFrameListener {

  private FemModel femModel;
  private Solution solution;
  private int currentProcessing;

  private static final long serialVersionUID = 1L;

  /**
   * A method to return an instance of the InternalInterfaceMeshJOGL according
   * to the Combinable type.
   * 
   * @param combinable The Combinable instance
   * @return the InternalInterfaceMeshJOGL instance
   */
  public static InternalInterfaceAttributes createInstance(Combinable combinable) {
    InternalInterfaceAttributes in = new GeneralInternalInterfaceAttributes();

    if (combinable instanceof FramedStaticLinearAnalysis) {
      //TODO
    } else if (combinable instanceof FramedStaticPhisicallyNonLinearAnalysis) {
      //TODO
    } else if (combinable instanceof FramedDynamicLinearModalAnalysis) {
      //TODO
    } else if (combinable instanceof FramedStaticGeometricallyNonLinearAnalysis) {
      //TODO
    } else if (combinable instanceof FramedStaticGeometricallyNonLinearAnalysis) {
      //TODO
    } else if (combinable instanceof PlaneStaticAnalysis) {
      in = new GfemInternalInterfaceAttributes();
    } else {
      in = new GfemInternalInterfaceAttributes();
    }

    return in;
  }

  /**
   * Sets Coord.
   * @param x coord x
   * @param y coor y
   */
  public void setCoord(String x, String y) {
  }

  @Override
  public void setModel(HalfEdgeDataStructure dataStructure) {
  }

  /**
   * Returns BtnExportXmlFem.
   * @return BtnExportXmlFem
   */
  public JComponent getBtnExportXmlFem() {
    // TODO Auto-generated method stub
    return null;
  }

  /**
   * Returns getItemExportFem.
   * @return getItemExportFem
   */
  public JComponent getItemExportFem() {
    // TODO Auto-generated method stub
    return null;
  }

  /**
   * Sets FemModel.
   * @param model the model to set
   */
  public void setFemModel(FemModel model) {
    this.femModel = model;
  }

  /**
   * Returns the femModel.
   * @return the femModel
   */
  public FemModel getFemModel() {
    return femModel;
  }

  /**
   * Sets Solution.
   * @param solution the solution to set
   */
  public void setSolution(Solution solution) {
    this.solution = solution;
  }

  /**
   * Returns Solution.
   * @return the solution
   */
  public Solution getSolution() {
    return solution;
  }

  /**
   * Returns the current processing.
   * @return the current processing
   */
  public int getCurrentProcessing() {
    return currentProcessing;
  }

  /**
   * Sets current processing.
   * @param currentProcessing The current processing
   *
   */
  public void setCurrentProcessing(int currentProcessing) {
    this.currentProcessing = currentProcessing;
  }

}