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
package br.ufmg.dees.insane.langPack;

import java.util.ListResourceBundle;

/**
 * Class containig localized settings for package br.dees.ufmg.insane.geometry<br>
 * Portuguese version.
 * 
 * @author Vilela, Carlos Henrique Belem
 * @since 30 mar 09
 */
public class Geometry_pt extends ListResourceBundle {

	/** {@inheritDoc} */
	@Override
	protected Object[][] getContents() {
		return CONTENTS;
	}

	static final Object[][] CONTENTS = {

		// Half Edge Data Structure
		
		// Euler Operator MV
		{"eulerMV1", "O v\u00e9rtice ("},
		{"eulerMV2", ") j\u00e1 existe!"},

		// Euler Operator ME
		{"eulerME1", "A aresta cujos v\u00e9rtices s\u00e3o ("},
		{"eulerME2", ") e ("},
		{"eulerME3", ") j\u00e1 existe!"},

		// Half Edge Data Structure
		{"summary1", "Subdivis\u00e3o Planar"},
		{"summary2", "V\u00e9rtices"},
		{"summary3", "Arestas"},
		{"summary4", "Os v\u00e9rtices"},
		{"summary5", "V\u00e9rtice"},
		{"summary6", "As arestas"},
		{"summary7", "Aresta"},
		{"summary8", "As faces"},

	};

}
