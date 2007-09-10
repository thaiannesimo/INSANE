/*
* INSANE - Interactive Structural Analysis Environment
*
* Copyright (C) 2003-2005
* Universidade Federal de Minas Gerais
* Escola de Engenharia
* Departamento de Engenharia de Estruturas
* 
* Author's email :    insane@dees.ufmg.br
* Author's website :  http://www.dees.ufmg.br/insane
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
package br.ufmg.dees.insane.materialMedia.constitutiveModel;

import java.util.HashMap;

import junit.framework.TestCase;
import br.ufmg.dees.insane.continuousPointModel.ContinuousPointModel;
import br.ufmg.dees.insane.continuousPointModel.TimoPoint;
import br.ufmg.dees.insane.materialMedia.material.LinearElasticIsotropic;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.IVector;

/** A class representing OnePointConstModelTest
 * @author CENOURA!!!
 * @since 02/07/2005
 */
public class SmearedCrackingConstModelTest extends TestCase {

    private IVector e;
    private SmearedCrackingConstModel cm = new SmearedCrackingConstModel();
        
    /*
     * @see TestCase#setUp()
     */
    protected void setUp() throws Exception {
       
        e = new IVector (6);
        e.setElement(0,5);
        e.setElement(1,3);
        e.setElement(2,3);
        e.setElement(3,-1);
        e.setElement(4,-1);
        e.setElement(5,1);
        
    }
   
   
  

    /*
     * Class under test for IVector mountDualInternalVariableVector()
     */
    public void testMountDualInternalVariableVector() throws Exception {
        IVector resp = new IVector(3);
        resp.setElement(0,2.0);
        resp.setElement(1,3.0);
        resp.setElement(2,6.0);
        assertEquals("error", resp.getElement(0), cm.mountDualInternalVariableVector(e, null, null,null, null).getElement(0), 0.0001);
        assertEquals("error", resp.getElement(1), cm.mountDualInternalVariableVector(e, null, null,null, null).getElement(1), 0.0001);
        assertEquals("error", resp.getElement(2), cm.mountDualInternalVariableVector(e, null, null,null, null).getElement(2), 0.0001);
    }

   
}
