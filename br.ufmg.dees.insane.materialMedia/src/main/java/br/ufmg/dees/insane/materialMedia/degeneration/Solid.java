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
package br.ufmg.dees.insane.materialMedia.degeneration;

import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;

/** A class representing Solid Degeneration
 * @author CENOURA!!!
 * @since 02/12/2005
 */
public class Solid extends Degeneration {

    private static final long serialVersionUID = 1L;

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.degeneration.Degeneration#init()
     */
    @Override
	public void init() {
	// TODO Auto-generated method stub
	super.init();
    }
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.degeneration.Degeneration#mountC()
     */
    @Override
	public IMatrix mountC() throws Exception {
	// TODO Auto-generated method stub
	return super.mountC();
    }
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.degeneration.Degeneration#mountCs()
     */
    @Override
	public IMatrix mountCs() throws Exception {
	// TODO Auto-generated method stub
	return super.mountCs();
    }
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.degeneration.Degeneration#mountCt()
     */
    @Override
	public IMatrix mountCt() throws Exception {
	// TODO Auto-generated method stub
	return super.mountCt();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.degeneration.Degeneration#mountDualInternalVariableVector(br.ufmg.dees.insane.util.IVector)
     */
    @Override
	public IVector mountDualInternalVariableVector(IVector v) throws Exception {
	// TODO Auto-generated method stub
	return super.mountDualInternalVariableVector(v);
    }
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.degeneration.Degeneration#update()
     */
    @Override
	public void update() {
	// TODO Auto-generated method stub
	super.update();
    }
}
