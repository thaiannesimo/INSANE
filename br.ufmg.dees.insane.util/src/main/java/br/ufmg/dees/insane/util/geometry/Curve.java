package br.ufmg.dees.insane.util.geometry;

import java.io.Serializable;

import br.ufmg.dees.insane.util.IPoint3d;

/**
 * A class representing a curve.
 * @author	Ferreira, Reginaldo & Pitangueira, Roque
 * @since   28/04/2007
 * @version 16/08/2007
 */
public class Curve implements Serializable {/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private IPoint3d[] discrete;
	private int nParts = 1;
	
//  ****************************************************************************
	
	/** The default constructor. */
	public Curve() {
	}

//  ****************************************************************************
	
	/** Sets the number of parts to discrete this curve. */
	public void setNParts(int np) 
	{
		this.nParts = np;
	}
	
//  ****************************************************************************
	
	/** It returns the number of parts to discrete this curve. */
	public int getNParts( ) 
	{
		return nParts;
	}
	
//  ****************************************************************************
	
	/** Sets the discrete of this curve. 
	 * @param discret: a array of IPoint3d.
	 */
	public void setDiscrete(IPoint3d[] discret) 
	{
		this.discrete = new IPoint3d[this.getNParts()+1];
		this.discrete = discret;
	}	
	
//  ****************************************************************************
	
	/** It returns an array of IPoint3d with the discrete points of this curve. */
	public IPoint3d[] getDiscrete( ) 
	{
		return discrete;
	}
	
//  ****************************************************************************
}
