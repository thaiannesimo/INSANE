/*
* INSANE - Interactive Structural Analysis Environment
*
* Copyright (C) 2003-2004
* Universidade Federal de Minas Gerais
* Escola de Engenharia
* Departamento de Engenharia de Estruturas
*
* Author's email :     insane@dees.ufmg.br
* Author's Website :   http://www.dees.ufmg.br/insane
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
*
*/

package br.ufmg.dees.insane.drawingAreaJOGL.view;

import java.awt.Color;
import java.awt.geom.Rectangle2D;
import java.io.Serializable;


/**
 * A class representing the state of the view.
 * @author  	Penna, Samuel & Pitangueira, Roque
 * @see xyplot_view.InterfaceXYPlot
 * @see xyplot_view.DrawingArea
 * @since    april 2005
 */
public class ViewStateJOGL implements Serializable {
	
	/**
	 * Comment for <code>serialVersionUID</code>
	 */
	private static final long serialVersionUID = 1L;

	private String name = new String("untitled.isn");
	//the model file path
    private transient String path = new String();
    
    //  The number view precision
    private int precision = 2;

    //  The limits of the view
    private double vx = 0;
    private double vy = 0;
    private double vz = 0;
    private double vwidth = 10;
    private double vheight = 10;
    private double vdepth = 10;
    private double[] limits = new double[6];
	private boolean limitsHasChanged = false;

    //The limits and increments of the grid
    private double gx = 1;
    private double gy = 1;
    private double gz = 1;
    private double gwidth = 10;
    private double gheight = 10; 
    private double gdepth = 10;
    private double gxInc = 2;
    private double gyInc = 2;
    private double gzInc = 2;
    public double gridLineWidth = 0.5;
    
    //The snap, grid and boundary existence
    private boolean snap = true;
    private boolean grid = true;
    private boolean distort = true;
    protected boolean boundary = false;
    
    public double boundaryLineWidth = 1.0;
    
    //  The view background color
    public Color bgcolor   = Color.WHITE;    

    //The grid and boundary color
    public Color gridColor = Color.darkGray;   
    public Color boundaryColor = gridColor;   
    
    public ViewStateJOGL() {
    }
     
    /**
	 * @param  s
	 * @uml.property  name="path"
	 */
    public void setPath(String s) {
        path = s;
    }
    
    /**
	 * @return
	 * @uml.property  name="path"
	 */
    public String getPath() {
        return path;
    }
 
    /**
	 * @param  i
	 * @uml.property  name="precision"
	 */
    public void setPrecision(int i) {
        precision = i;
    }
	
    /**
	 * @return
	 * @uml.property  name="precision"
	 */
    public int getPrecision() {
        return precision;
    }
  
    /**
     * @param lim
     */
    public void setLimits(double oX,double oY,double oZ,double width,double height,double depth) {
        vx = oX;
        vy = oY;
        vz = oZ;
        vwidth = width;
        vheight = height;
        vdepth = depth;
        limits[0] = oX;
        limits[1] = oY;
        limits[2] = oZ;
        limits[3] = width;
        limits[4] = height;
        limits[5] = depth;
        System.out.println(" oX: " + oX + " oY: " + oY );
    }
    
    /**
     * @param x
     * @param y
     */
    public void setLimits(double width,double height,double depth) {
        vwidth = width;
        vheight = height;
        vdepth = depth;
        vx = -width/2.0;
        vy = -height/2.0;
        vz = -depth/2.0;
        limits[0] = vx;
        limits[1] = vy;
        limits[2] = vz;
        limits[3] = width;
        limits[4] = height;
        limits[5] = depth;
        
    }
    
    /**
     * @param lim
     */
    public void setLimits(double[] limits) {
        vx = limits[0];
        vy = limits[1];
        vz = limits[2];
        vwidth = limits[3];
        vheight = limits[4];
        vdepth = limits[5];
        this.limits = limits;
    }
    
    /**
     * @param lim
     */
    public double[] getLimits() {
        return limits;
    }
  
    /**
     * @param lim
     */
    public void setCurrentZoom(Rectangle2D lim) {
       
    }
    
	
    /**
     * @return
     */
    public Rectangle2D.Double getCurrentZoom() {
        
        return null;
    }
   
    /**
	 * @param  is_on
	 * @uml.property  name="grid"
	 */
    public void setGrid(boolean is_on) {
        grid = is_on;
    }
    
    /**
     * @return
     */
    public boolean isGridOn() {
        return grid;
    }
    
     /**
	 * @param boundary  The boundary to set.
	 * @uml.property  name="boundary"
	 */
    public void setBoundary(boolean is_on) {
         boundary = is_on;
     }
     
     
     public boolean isBoundaryOn() {
         return boundary;
     }

    /**
     * @param lim
     */
    public void setGridLimits(Rectangle2D lim) {
        Rectangle2D.Double limits = new Rectangle2D.Double();
        limits.setRect(lim);
        gx = limits.x;
        gy = limits.y;
        gwidth = limits.width;
        gheight = limits.height;
    }
    
    /**
     * @return
     */
    public Rectangle2D.Double getGridLimits() {
        Rectangle2D.Double limits = new Rectangle2D.Double();
        limits.x = gx;
        limits.y = gy;
        limits.width = gwidth;
        limits.height = gheight;
        return limits;
    }   
  
    /**
     * @param x
     * @param y
     */
    public void setGridIncrements(double x, double y) {
        gxInc = x;
        gyInc = y;
    }
    
    /**
     * @return
     */
   public double getGridXInc() {
        return gxInc;
    }
    
    /**
     * @return
     */
    public double getGridYInc() {
        return gyInc;
    }
    
    /**
	 * @param  b
	 * @uml.property  name="snap"
	 */
    public void setSnap(boolean b) {
        snap = b;
    }
    
    /**
     * @return
     */
    public boolean isSnapOn() {
        return snap;
    }

	/**
	 * The method return the name.
	 * @return Returns The name.
	 */
	public String getName() {
		return name;
	}

	/**
	 * The method set the field name from the parameter name.
	 * @param name The name to set.
	 */
	public void setName(String name) {
		this.name = name;
	}

	public boolean isDistort() {
		return distort;
	}

	public void setDistort(boolean distort) {
		this.distort = distort;
	}

	/**
	 * @return the limitsHasChanged
	 */
	public boolean isLimitsHasChanged() {
		return limitsHasChanged;
	}

	/**
	 * @param limitsHasChanged the limitsHasChanged to set
	 */
	public void setLimitsHasChanged(boolean limitsHasChanged) {
		this.limitsHasChanged = limitsHasChanged;
	}

	/**
	 * @return the vwidth
	 */
	public double getWidth() {
		return vwidth;
	}

	/**
	 * @param vwidth the vwidth to set
	 */
	public void setWidth(double vwidth) {
		this.vwidth = vwidth;
	}

	/**
	 * @return the vheight
	 */
	public double getHeight() {
		return vheight;
	}

	/**
	 * @param vheight the vheight to set
	 */
	public void setHeight(double vheight) {
		this.vheight = vheight;
	}

	/**
	 * @return the vdepth
	 */
	public double getDepth() {
		return vdepth;
	}

	/**
	 * @param vdepth the vdepth to set
	 */
	public void setDepth(double vdepth) {
		this.vdepth = vdepth;
	}
	
}