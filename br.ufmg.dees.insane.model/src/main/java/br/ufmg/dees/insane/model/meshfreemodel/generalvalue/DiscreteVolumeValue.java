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

package br.ufmg.dees.insane.model.meshfreemodel.generalvalue;

import java.util.ArrayList;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.util.values.PointValue;

/**
 * A class representing a field value in a volume.
 * @author Lapo Gori
 * @since april 2017
 *
 */
public class DiscreteVolumeValue extends DiscreteFieldValue {

  /**
   * Default empty constructor.
   */
  public DiscreteVolumeValue() {
    super();
  }

  /**
   * Construct a volume value, set its integration cell, its set of values, and 
   * its integration order.
   * @param value the set of values
   * @param integrationOrder the integration order
   */
  public DiscreteVolumeValue(ArrayList<PointValue> value, int[] integrationOrder) {
    super(value, integrationOrder);
    // TODO Set the initialization of the integration cell
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.meshfreemodel.generalvalue.DomainValue#init(int)
   */
  @Override
  public void init() {
    // TODO Auto-generated method stub

  }

}
