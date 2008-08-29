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
package br.ufmg.dees.insane.continuousPointModel;


/** 
 * A class representing MicroplanePointModel to the micropolar continuum.
 * @author Jamile Fuina
 * @since 28/08/2008
 */
public class MicroplanePointMicropolar extends MicroplanePointMicrostretch {

	private static final long serialVersionUID = 1L;

	/**
	 * Constructs a Microplane Point Analysis Model to the micropolar continuum..
	 */
	public MicroplanePointMicropolar() {
	}

	/** {@inheritDoc} */ 
	@Override
	public int getNumberOfInternalVariables() {
		return 15;
	}

	/** {@inheritDoc} */ 
	@Override
	public int getNumberOfDualInternalVariables() {
		return 15;
	}
	
	/** {@inheritDoc} */ 
	@Override
	public String[] getInternalVariablesLabels() {
		//GAMMAv, GAMMAd, GAMMAtsym1, GAMMAtsym2, GAMMAtsym3, GAMMAtskw1, GAMMAtskw2, GAMMAtskw3, KAPPAn, KAPPAtsym1, KAPPAtsym2, KAPPAtsym3, KAPPAtskw1, KAPPAtskw2, KAPPAtskw3
		String[] dlabels = {"\u03b3v", "\u03b3d", "\u03b3tsym1", "\u03b3tsym2", "\u03b3tsym3", "\u03b3tskw1", "\u03b3tskw2", "\u03b3tskw3", "\u03ban", "\u03batsym1", "\u03batsym2", "\u03batsym3", "\u03batskw1", "\u03batskw2", "\u03batskw3"};
		return dlabels;
	}

	/** {@inheritDoc} */ 
	@Override
	public String[] getDualInternalVariablesLabels() {
		//SIGMAv, SIGMAd, SIGMAtsym1, SIGMAtsym2, SIGMAtsym3, SIGMAtskw1, SIGMAtskw2, SIGMAtskw3, MUn, MUtsym1, MUtsym2, MUtsym3, MUtskw1, MUtskw2, MUtskw3
		String[] tlabels =  {"\u03c3v", "\u03c3d", "\u03c3tsym1", "\u03c3tsym2", "\u03c3tsym3", "\u03c3tskw1", "\u03c3tskw2", "\u03c3tskw3", "\u03bcn", "\u03bctsym1", "\u03bctsym2", "\u03bctsym3", "\u03bctskw1", "\u03bctskw2", "\u03bctskw3"};
		return tlabels;
	}
	
	/** {@inheritDoc} */ 
	@Override
	public String getLabel() {
		return "MicroplanePointMicropolar";
	}
	
	}
