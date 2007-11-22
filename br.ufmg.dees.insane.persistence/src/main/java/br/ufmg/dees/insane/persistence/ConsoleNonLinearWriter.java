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
package br.ufmg.dees.insane.persistence;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Observable;
import java.util.Observer;

import br.ufmg.dees.insane.solution.StaticEquilibriumPath;

/** 
 * A class representing ConsoleNonLinearWriter.
 * @author Marcos Fonseca
 * @since 18/11/2005, last modified October 2007
 */
public class ConsoleNonLinearWriter implements Observer {

	/** {@inheritDoc} */
	@Override
	public void update(Observable o, Object arg) {

		DecimalFormat fmt = new DecimalFormat();
		DecimalFormatSymbols fsym = new DecimalFormatSymbols();
		fsym.setDecimalSeparator('.');
		fmt.setDecimalFormatSymbols(fsym);
		fmt.applyPattern("0.000E00");
		DecimalFormat fmt2 = new DecimalFormat();
		fmt2.applyPattern("000");

		String s = "STEP-" + String.valueOf(fmt2.format(((StaticEquilibriumPath) arg).getStep().getLabel()))
			+ "\tLOAD_FACTOR=" + String.valueOf(fmt.format(((StaticEquilibriumPath) arg).getStep().getLoadFactorTotal()))
				+ "\tINTERACTION-" + String.valueOf(fmt2.format(((StaticEquilibriumPath) arg).getStep().getCurrentIteration()))
					+ "\tERROR=" + String.valueOf(fmt.format(((StaticEquilibriumPath) arg).getStep().getCurrentError()));

		if (((StaticEquilibriumPath) arg).getStep().getConvergence()) {
			s += "\t***CONVERGENCE***\n";
		}
		System.out.println(s);
	}
}
