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

package br.ufmg.dees.insane.ui.rich.postp;

import br.ufmg.dees.insane.commons.view.InsaneInternalInterface;
import br.ufmg.dees.insane.parser.combinations.Combinable;
import br.ufmg.dees.insane.parser.combinations.FramedDynamicLinearModalAnalysis;
import br.ufmg.dees.insane.parser.combinations.FramedStaticGeometricallyNonLinearAnalysis;
import br.ufmg.dees.insane.parser.combinations.FramedStaticLinearAnalysis;
import br.ufmg.dees.insane.parser.combinations.FramedStaticPhysicallyNonLinearAnalysis;

import javax.swing.event.InternalFrameListener;

/**
 * InternalInterfacePostp.
 * @author Samuel Penna, Roque Pitangueira
 * @since 29/10/2008
 */
public abstract class InternalInterfacePostp extends InsaneInternalInterface implements InternalFrameListener {

  /**
   * The default serial version ID.
   */
  private static final long serialVersionUID = 1L;

  /**
   * A method to return an instance of the InternalInterfaceMeshJOGL according
   * to the Combinable type.
   * 
   * @param combinable The Combinable instance
   * @return the InternalInterfaceMeshJOGL instance
   */
  public static InternalInterfacePostp createInstance(Combinable combinable) {
    InternalInterfacePostp in = new GeneralInternalInterfacePostp();

    if (combinable instanceof FramedStaticLinearAnalysis) {
      //does nothing?
    } else if (combinable instanceof FramedStaticPhysicallyNonLinearAnalysis) {
      //does nothing?
    } else if (combinable instanceof FramedDynamicLinearModalAnalysis) {
      //does nothing?
    } else if (combinable instanceof FramedStaticGeometricallyNonLinearAnalysis) {
      //does nothing?
    } else {
      in = new GeneralInternalInterfacePostp();
    }

    return in;
  }

} // end of this class
