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

package br.ufmg.dees.insane.assembler;

import org.junit.runner.RunWith;
import org.junit.runners.Suite;
import org.junit.runners.Suite.SuiteClasses;

/** A class to execute all BemAssembler tests.
 * @author Filipe Emanuel.
 * @since January 2012
 */

@RunWith(Suite.class)
@SuiteClasses({
	BEM2DElasticLinearTest1.class,
	BEM2DElasticLinearTest2.class,
	BEM2DElasticPCQ012Test1.class,
	BEM2DElasticPCQ012Test2.class,
	BEM2DElasticPCQ024Test.class,
	BEM2DElasticPCQ048Test.class,
	BEM2DPotentialLinearTest.class,
	BEM2DPotentialQuadraticTest.class
})
public class BEM2DTestsBundle {

}
