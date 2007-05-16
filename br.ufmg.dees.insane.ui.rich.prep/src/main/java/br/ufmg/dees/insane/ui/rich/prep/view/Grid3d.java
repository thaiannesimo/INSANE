/*
 * > /*
>  * INSANE - Interactive Structural Analysis Environment
>  *
>  * Copyright (C) 2003-2004
>  * Universidade Federal de Minas Gerais
>  * Escola de Engenharia
>  * Departamento de Engenharia de Estruturas
>  *
>  * Author's email :     insane@dees.ufmg.br
>  * Author's Website :   http://www.dees.ufmg.br/insane
>  *
>  * This program is free software; you can redistribute it and/or
>  * modify it under the terms of the GNU General Public License
>  * as published by the Free Software Foundation; either version 2
>  * of the License, or any later version.
>  *
>  * This program is distributed in the hope that it will be useful,
>  * but WITHOUT ANY WARRANTY; without even the implied warranty of
>  * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
>  * GNU General Public License for more details.
>  *
>  * You should have received a copy of the GNU General Public License
>  * along with this program; if not, write to the Free Software
>  * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-
> 1307, USA.
 *
 */

package br.ufmg.dees.insane.ui.rich.prep.view;

import java.util.ArrayList;

import br.ufmg.dees.insane.util.IPoint3d;

/**
 *
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 28/04/2007
 */
public class Grid3d {
	
    private ArrayList<IPoint3d> gridPoints3d;
    private ArrayList<GridLines> gridLines;
    private IPoint3d[][][] arrayPoints3d;
    private int npx, npy, npz;
    
//  ****************************************************************************
    
    /** The default constructor. */
    public Grid3d()
    {
    	IPoint3d p3d;
    	gridPoints3d = new ArrayList<IPoint3d>();
    	
    	npx = 10; 		    npy = 10; 		    npz = 10;
    	double lx  = 1.0; 	double ly  = 1.0; 	double lz  = 1.0;
    	double x0  = 0.0; 	double y0  = 0.0; 	double z0  = 0.0;
    	
    	arrayPoints3d = new IPoint3d[npx][npy][npz];

    	for (int zp=0; zp<npz; zp++)
    	{
    		for (int l=0; l<npy; l++)
    		{
    			for (int c=0; c<npx; c++)
    			{
    				p3d = new IPoint3d( (x0 + c*lx), (y0 + l*ly), z0 + zp*lz);
    				gridPoints3d.add(p3d);	
    				arrayPoints3d[c][l][zp] = p3d;
    			}// for c		
    		}// for l
    	}// for zp	
    	
    	this.makeGridLinesList();
    }
    
//  ****************************************************************************
    
    /** Return the grid points. */
    public ArrayList<IPoint3d> getGridPoints()
    {
    	return this.gridPoints3d;
    }
    
//  ****************************************************************************
    
    /** Return the grid lines. */
    public ArrayList<GridLines> getGridLines()
    {
    	return this.gridLines;
    }
    
//  ****************************************************************************
    
    /** Make the grid lines. */
    private void makeGridLinesList()
    {
    	GridLines line; 
    	gridLines = new ArrayList<GridLines>();
    	
		// Make the horizontal lines
		for (int zp=0; zp<npz; zp++)
		{	
			for (int l=1; l<npy; l++)
			{
				for (int c=0; c<npx-1; c++)
				{
					line = new GridLines(arrayPoints3d[l][c][zp],arrayPoints3d[l][c+1][zp]);
					gridLines.add(line);
				}		
			}
		}

		// Make the vertical lines
		for (int zp=0; zp<npz; zp++)
		{
			for (int l=0; l<npy-1; l++)
			{
				for (int c=0; c<npx; c++)
				{
					line = new GridLines(arrayPoints3d[l][c][zp],arrayPoints3d[l+1][c][zp]);
					gridLines.add(line);
				}		
			} 
		}
		
		// Make the lines in Z plane
		for (int zp=0; zp<npz-1; zp++)
		{
			for (int l=1; l<npy; l++)
			{
				for (int c=0; c<npx; c++)
				{
					line = new GridLines(arrayPoints3d[l][c][zp],arrayPoints3d[l][c][zp+1]);
					gridLines.add(line);
				}		
			} 
		}	   	
    	
    }
    
//	****************************************************************************  
}