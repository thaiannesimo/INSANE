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

package br.ufmg.dees.insane.model.postp;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * This class represent the basics structures of this PostpModel. The fields can
 * be initiate by a points list and a defined Boudaries, or a points list and
 * the respectives Patches, or just a points list.
 * 
 * @author Samuel Silva Penna
 * @since 13/06/2006
 */
public class PostpModel implements Serializable {

  private static final long serialVersionUID = 1L;

  public static final String GLOBAL_ANALYSIS_MODEL = "GLOBAL_ANALYSIS_MODEL";
  public static final String PROBLEM_DRIVER = "PROBLEM_DRIVER";

  /**
   * The label of this PostpModel.
   */
  private String label = "Postp-JOGL";

  /**
   * The patches list of this PostpModel.
   */
  private ArrayList<StepPostp> modelList;

  /**
   * The default constructor.
   */
  public PostpModel() {
    this.modelList = new ArrayList<StepPostp>();
  }

  /**
   * The method return the label.
   * 
   * @return Returns The label.
   */
  public String getLabel() {
    return label;
  }

  /**
   * The method set the field label from the parameter label.
   * 
   * @param label The label to set.
   */
  public void setLabel(String label) {
    this.label = label;
  }

  /**
   * Returns the ArrayList of HalfEdgeDataStructure.
   * 
   * @return the modelList the ArrayList of HalfEdgeDataStructure.
   */
  public ArrayList<StepPostp> getModelList() {
    return modelList;
  }

  /**
   * Sets the ArrayList of HalfEdgeDataStructure to modelList.
   * 
   * @param modelList the modelList to set
   */
  public void setModelList(ArrayList<StepPostp> modelList) {
    this.modelList = modelList;
  }

} // end of this class
