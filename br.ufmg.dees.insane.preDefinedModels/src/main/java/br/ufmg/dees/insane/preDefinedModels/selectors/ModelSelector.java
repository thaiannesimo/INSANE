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

/** */
public class ModelSelector {

	// ---------------
	// ----- FEM -----
	// ---------------

	// - Plane Elasticity

	public static final String FEM_PERFORATED_STRIP_4 = "FEM_PERFORATED_STRIP_4";
	public static final String FEM_CIRCULAR_NOTCHED_STRIP_4 = "FEM_CYLINDRICAL_NOTCHED_BAR_4";
	public static final String FEM_THREE_POINT_BENDING_2 = "FEM_THREE_POINT_BENDING_2";
	public static final String FEM_THREE_POINT_BENDING_TYPE1 = "FEM_THREE_POINT_BENDING_TYPE1";
	public static final String FEM_THREE_POINT_BENDING_TYPE2 = "FEM_THREE_POINT_BENDING_TYPE2";
	public static final String FEM_THREE_POINT_BENDING_TYPE3 = "FEM_THREE_POINT_BENDING_TYPE3";
	public static final String FEM_FOUR_POINT_BENDING_TYPE1 = "FEM_FOUR_POINT_BENDING_TYPE1";
	public static final String FEM_TENSION_TEST_SPECIMEN_4 = "FEM_TENSION_TEST_SPECIMEN_4";

	// ---------------
	// ----- BEM -----
	// ---------------

	// - Plates

	public static final String BEM_REISSNER_RECTANGULAR_PLATE = "BEM_REISSNER_RECTANGULAR_PLATE";
	public static final String BEM_REISSNER_PSEUDOMUSHROOM_PLATEI = "BEM_REISSNER_PSEUDOMUSHROOM_PLATEI";
	public static final String BEM_REISSNER_PSEUDOMUSHROOM_PLATEII = "BEM_REISSNER_PSEUDOMUSHROOM_PLATEII";
	public static final String BEM_REISSNER_PSEUDOMUSHROOM_PLATEIII = "BEM_REISSNER_PSEUDOMUSHROOM_PLATEIII";
	public static final String BEM_REISSNER_PSEUDOMUSHROOM_PLATEIV = "BEM_REISSNER_PSEUDOMUSHROOM_PLATEIV";

	// - 2D Potential

	public static final String BEM_POTENTIAL_RECTANGULAR_STRIP = "BEM_POTENTIAL_RECTANGULAR_STRIP";

	// - 3D Potential

	public static final String BEM_POTENTIAL_3D_BAR = "BEM_POTENTIAL_3D_BAR";

	// - 2D Elasticity

	public static final String BEM_PERFORATED_STRIP_1 = "BEM_PERFORATED_STRIP_1";
	public static final String BEM_PERFORATED_STRIP_2_DOMAIN_TYPE_I = "BEM_PERFORATED_STRIP_2_DOMAIN_TYPE_I";
	public static final String BEM_PERFORATED_STRIP_2_DOMAIN_TYPE_II = "BEM_PERFORATED_STRIP_2_DOMAIN_TYPE_II";
	public static final String BEM_PERFORATED_STRIP_4 = "BEM_PERFORATED_STRIP_4";
	public static final String BEM_RECTANGULAR_STRIP_1 = "BEM_RECTANGULAR_STRIP_1";
	public static final String BEM_RECTANGULAR_STRIP_4 = "BEM_RECTANGULAR_STRIP_4";
	public static final String BEM_PRESSURIZED_CYLINDER_4 = "BEM_PRESSURIZED_CYLINDER_4";
	public static final String BEM_STRIP_MULTIPLE_HOLES_4 = "BEM_STRIP_MULTIPLE_HOLES_4";
	public static final String BEM_VNOTCHED_STRIP_2 = "BEM_VNOTCHED_STRIP_2";
	public static final String BEM_MODELVI = "BEM_MODELVI";
	public static final String BEM_MODELIX = "BEM_MODELIX";
	public static final String BEM_TENSION_TEST_SPECIMEN_4 = "BEM_TENSION_TEST_SPECIMEN_4";

	// - 2D Elasticity Infinite Domain

	public static final String BEM_I_TUNNEL1 = "BEM_I_TUNNEL1";
	public static final String BEM_I_CIRCULAR_TUNNEL = "BEM_I_CIRCULAR_TUNNEL";
	public static final String BEM_I_CIRCULAR_TUNNEL_4 = "BEM_I_CIRCULAR_TUNNEL_4";
	public static final String BEM_I_CIRCULAR_TUNNEL_REGIONSWELLING = "BEM_I_CIRCULAR_TUNNEL_REGIONSWELLING";

	// - 3D Elasticity

	public static final String BEM_3D_RECTANGULAR_STRIP_8 = "BEM_3D_RECTANGULAR_STRIP_8";
	public static final String BEM_3D_PERFORATED_STRIP_8 = "BEM_3D_PERFORATED_STRIP_8";
	public static final String BEM_3D_PRESSURIZED_CYLINDER_4 = "BEM_3D_PRESSURIZED_CYLINDER_4";

}
