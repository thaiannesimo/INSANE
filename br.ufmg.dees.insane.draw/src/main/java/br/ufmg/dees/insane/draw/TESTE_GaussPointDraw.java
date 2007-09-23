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
package br.ufmg.dees.insane.draw;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.geom.Ellipse2D;
import java.util.Vector;

import br.ufmg.dees.insane.commons.view.GeometricTransformation;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IPoint3d;

/**
 * @author Moreira, Renata & Pitangueira, Roque
 * @since July 2005
 */
public class TESTE_GaussPointDraw extends Draw{
	
    private Object	owner;
    private boolean labelOn = false;
	private String 	label;
	private byte 	labelPlace;
	private int 	labelSize;
	private byte  	labelStyle;
	private String 	labelFont;
	private Color 	labelColor = Color.RED;
	private Color 	gaussColor = Color.RED;
	
	private IView view;
	private GeometricTransformation geoTransform;
	private IPoint3d vo;
	
    public TESTE_GaussPointDraw(IPoint3d loc, Object represents, Object owner, IView view, GeometricTransformation geoTransform ) {
        this.vo = loc;
        this.setRepresents(represents);
        this.setOwner(owner);
        this.view = view;
        this.geoTransform = geoTransform;
        
        this.gaussColor = this.view.getViewState().getGaussViewState().getGaussColor();
        this.setSize(this.view.getViewState().getGaussViewState().getGaussSize());
        this.labelOn = this.view.getViewState().getGaussViewState().isLabelOn();
        this.labelPlace = this.view.getViewState().getGaussViewState().getLabelPlace();
        this.labelSize = this.view.getViewState().getGaussViewState().getLabelSize();
        this.labelStyle = this.view.getViewState().getGaussViewState().getLabelStyle();
        this.labelFont = this.view.getViewState().getGaussViewState().getLabelFont();
        this.labelColor = this.view.getViewState().getGaussViewState().getLabelColor();
		
    }
    
//*****************************************************************************
	
    @Override
	public Vector<Object> getShapes() {
        return null;
    }
    
//*****************************************************************************
	
    /**
     * Draws in a given Graphics.
     *
     * @see   java.awt.Graphics
     */
    @Override
	public void draw(Graphics2D g2) {
    	IMatrix m = geoTransform.getMatrix();
    	
    	IMatrix pt = new IMatrix(1, 4);
        pt.setElement(0, 0, vo.x);
        pt.setElement(0, 1, vo.y);
        pt.setElement(0, 2, vo.z);
        pt.setElement(0, 3, 1);
        pt.mul(m);
        double x1 = pt.getElement(0, 0);
        double y1 = pt.getElement(0, 1);
        Point p0 = new Point(view.getDrawingArea().getViewPoint(x1, y1));
    	
        int x = p0.x;
        int y = p0.y;
        
        int width = this.getSize().width;
        int height = this.getSize().height;
        double scale = this.getScale();
        
        int W = (int)(width * scale);
        int H = (int)(height * scale); 
        
        g2.fill(new Ellipse2D.Double((x - W/2), (y - H/2), W, H));
        
        //drawing the label
		if(this.labelOn){
			g2.setColor(labelColor);
			g2.setFont(new Font(this.labelFont, this.labelStyle, this.labelSize));
			FontMetrics metrics = g2.getFontMetrics();
			int txtWidth = metrics.stringWidth(this.label);
			int txtHeight = metrics.getHeight();
			switch (this.labelPlace){
			case 1:{
				g2.drawString(label, x+txtWidth/2, y-3*height);
				break;
			}
			case 2:{
				g2.drawString(label, x-txtWidth/2, y+height+txtHeight);
				break;
			}
			case 3:{
				g2.drawString(label, x+width, y);
				break;
			}
			case 4:{
				g2.drawString(label, x-width-txtWidth, y);
				break;
			}
			}
		}
        
        Color currentColor = this.getGaussColor();
        
        if (isSelected()) {
            g2.setColor(new Color(255, 0, 0));
            g2.draw(getBounds());
        }
        
        g2.setColor(currentColor);
    } 
    
//*****************************************************************************
	
    /**
     * Returns the draw bounds in device units.
     *
     * @return the draw bounds
     */
    @Override
	public Rectangle getBounds() {
        
        int x = this.getLocation().x;
        int y = this.getLocation().y;
        int width = this.getSize().width;
        int height = this.getSize().height;
        double scale = this.getScale();
		
        int W = (int)(4 + width * scale);
        int H = (int)(4+ height * scale); 
        return new Rectangle((x - W/2), (y - H/2), W, H);
    }
	
    /**
     * @return Returns the owner.
     */
    public Object getOwner() {
        return owner;
    }
    
    /**
     * @param owner The owner to set.
     */
    public void setOwner(Object owner) {
        this.owner = owner;
    }

	public boolean isLabelOn() {
		return labelOn;
	}

	public void setLabelOn(boolean labelOn) {
		this.labelOn = labelOn;
	}

	public String getLabel() {
		return label;
	}

	public void setLabel(String label) {
		this.label = label;
	}

	public byte getLabelPlace() {
		return labelPlace;
	}

	public void setLabelPlace(byte labelPlace) {
		this.labelPlace = labelPlace;
	}

	public int getLabelSize() {
		return labelSize;
	}

	public void setLabelSize(int labelSize) {
		this.labelSize = labelSize;
	}

	public byte getLabelStyle() {
		return labelStyle;
	}

	public void setLabelStyle(byte labelStyle) {
		this.labelStyle = labelStyle;
	}

	public String getLabelFont() {
		return labelFont;
	}

	public void setLabelFont(String labelFont) {
		this.labelFont = labelFont;
	}

	public Color getLabelColor() {
		return labelColor;
	}

	public void setLabelColor(Color labelColor) {
		this.labelColor = labelColor;
	}

	public Color getGaussColor() {
		return gaussColor;
	}

	public void setGaussColor(Color gaussColor) {
		this.gaussColor = gaussColor;
	}
}

