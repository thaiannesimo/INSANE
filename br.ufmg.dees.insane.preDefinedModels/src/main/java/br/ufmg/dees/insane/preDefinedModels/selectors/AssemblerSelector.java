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

package br.ufmg.dees.insane.preDefinedModels.selectors;


import br.ufmg.dees.insane.assembler.BemAssembler;
import br.ufmg.dees.insane.assembler.BemExplicit;
import br.ufmg.dees.insane.assembler.BemImplicit;
import br.ufmg.dees.insane.preDefinedModels.main.Solver;

/** */
public class AssemblerSelector {

    public static final String EXPLICIT = "EA";
    public static final String IMPLICIT = "IA";

    /**@return A BemAssembler. */
    public static BemAssembler create() {

        if (Solver.ASSEMBLER.equals(EXPLICIT)) { return new BemExplicit(); }
        if (Solver.ASSEMBLER.equals(IMPLICIT)) { return new BemImplicit(); }

        System.out.print("\n\nUndefined BemAssembler. \n\n");
        throw new UnsupportedOperationException();

    }

}
