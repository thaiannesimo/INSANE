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

package br.ufmg.dees.insane.model.femmodel.load;

import br.ufmg.dees.insane.model.femmodel.shape.Q16;
import br.ufmg.dees.insane.model.femmodel.shape.Q4;
import br.ufmg.dees.insane.model.femmodel.shape.Q8;
import br.ufmg.dees.insane.model.femmodel.shape.Q9;
import br.ufmg.dees.insane.model.femmodel.shape.T10;
import br.ufmg.dees.insane.model.femmodel.shape.T3;
import br.ufmg.dees.insane.model.femmodel.shape.T6;

/**
 * A class representing a distributed load.<br>
 * It may be a constant distributed load, a trapezoidal distributed load or a triangular distributed load.
 * @author Flavio Fonseca, Roque Pitangueira
 * @since September 2003, modified August 2007
 */
public class ElementAreaLoad extends ElementLoad implements java.io.Serializable {

  private static final long serialVersionUID = 1L;

  /**
   * Constructs a new ElementLoad.
   */
  public ElementAreaLoad() {
    super();
  }

  /**
   * Constructs a new ElementLoad as a copy of the given one.
   * @param el the ElementLoad to be copied
   */
  public ElementAreaLoad(ElementLoad el) {
    super(el);
    this.initShape();
  }

  /**
   * Return the shape for line loads.
   */
  public void initShape() {
    switch (this.getNumberOfLoads()) {
      case 3:
        this.setShape(new T3());
        break;
      case 4:
        this.setShape(new Q4());
        break;
      case 6:
        this.setShape(new T6());
        break;
      case 8:
        this.setShape(new Q8());
        break;
      case 9:
        this.setShape(new Q9());
        break;
      case 10:
        this.setShape(new T10());
        break;
      case 11:
        this.setShape(new Q16());
        break;
      default:
        break;
    }
  }

  @Override
  public int getGeometricDominion() {    
    return 2;
  }

}