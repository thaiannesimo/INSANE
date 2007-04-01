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
package br.ufmg.dees.insane.ui.rich.full_old.command;

import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.ListIterator;

import javax.swing.JInternalFrame;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.controller.Controller;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.model.geo.GControlPoint;
import br.ufmg.dees.insane.model.geo.GCubicCurve;
import br.ufmg.dees.insane.model.geo.GPoint;
import br.ufmg.dees.insane.ui.rich.full_old.InsaneInternalInterface;
import br.ufmg.dees.insane.ui.rich.full_old.controller.GeometricController;

/** The AddCubicMouse command.
 *
 * @author Fonseca, Flavio & Pitangueira, Roque
 * @since February 2004
 */
public class AddCubicMouseCommand implements Command, Cloneable {

	private InsaneInternalInterface parent;
	private Controller controller;
	private DrawingArea da;
	private int clicks = 0;
	private GPoint ini;
	private GPoint ctrl1;
	private GPoint ctrl2;
	private GPoint fin;
	private GCubicCurve c;
	private ArrayList<GPoint> newPoints = new ArrayList<GPoint>();
	private ArrayList<GPoint> newCtrlPoints = new ArrayList<GPoint>();
	
//*****************************************************************************
	
	/** Constructor method. */
	public AddCubicMouseCommand(JInternalFrame parent) {
		this.parent = (InsaneInternalInterface)parent;
		controller = this.parent.getController();
		da = this.parent.getDrawing();
	}
	
//*****************************************************************************
	
	/** Execute command. */
public void execute() {
		
		Point2D po = da.getWorldPoint();
		AddControlPointCommand cpc = new AddControlPointCommand(parent);
		
		clicks ++;
		
		if (clicks % 4 == 1){
			if (!controller.contains(po)){
				GPoint p = new GPoint(po);
				controller.add(p);
				da.repaint();
				newPoints.add((GPoint)controller.get(po));
				ini = (GPoint)controller.get(po);
				newPoints.add(ini);
				parent.addOutputText(parent.getResourceBundle().getString("cmIniPointCreated") + " " + ini.getX() + ", " + ini.getY());
			}else{
				ini = (GPoint)controller.get(po);
				parent.addOutputText(parent.getResourceBundle().getString("cmIniPointChosen") + " " + ini.getX() + ", " + ini.getY());
			}
			PreviewLineCommand pl = new PreviewLineCommand(parent);
			pl.setInitialPoint(da.getViewPoint(ini));
			da.setMovedCommand(pl);
			da.setRepainting(true);
			da.repaint();
			parent.getConsole().setLastPoint(new Point2D.Double(ini.getX(), ini.getY()));
			parent.addOutputText(parent.getResourceBundle().getString("cmSpecFirstControlPoint"));
		}else if (clicks % 4 == 2){
			if (!((GeometricController)controller).contains(po)){
				cpc.execute();
				ctrl1 = (GPoint)controller.get(po);
				newCtrlPoints.add(ctrl1);
				parent.addOutputText(parent.getResourceBundle().getString("cmFirstControlPointCreated") + " " + ctrl1.getX() + ", " + ctrl1.getY());
			}else{
				ctrl1 = (GPoint)controller.get(po);
				parent.addOutputText(parent.getResourceBundle().getString("cmFirstControlPointChosen") + " " + ctrl1.getX() + ", " + ctrl1.getY());
			}
			PreviewQuadCommand pq = new PreviewQuadCommand(parent);
			pq.setInitialPoint(da.getViewPoint(ini));
			pq.setCtrlPoint(da.getViewPoint(ctrl1));
			da.setMovedCommand(pq);
			da.setRepainting(true);
			da.repaint();
			parent.getConsole().setLastPoint(new Point2D.Double(ctrl1.getX(), ctrl1.getY()));
			parent.addOutputText(parent.getResourceBundle().getString("cmSpecSecondControlPoint"));
		}else if (clicks % 4 == 3){
			if (!((GeometricController)controller).contains(po)){
				cpc.execute();
				ctrl2 = (GPoint)controller.get(po);
				newCtrlPoints.add(ctrl2);
				parent.addOutputText(parent.getResourceBundle().getString("cmSecondControlPointCreated") + " " + ctrl2.getX() + ", " + ctrl2.getY());
			}else{
				ctrl2 = (GPoint)controller.get(po);
				parent.addOutputText(parent.getResourceBundle().getString("cmSecondControlPointChosen") + " " + ctrl2.getX() + ", " + ctrl2.getY());
			}
			PreviewCubicCommand pcb = new PreviewCubicCommand(parent);
			pcb.setInitialPoint(da.getViewPoint(ini));
			pcb.setCtrlPoint1(da.getViewPoint(ctrl1));
			pcb.setCtrlPoint2(da.getViewPoint(ctrl2));
			da.setMovedCommand(pcb);
			da.setRepainting(true);
			da.repaint();
			parent.getConsole().setLastPoint(new Point2D.Double(ctrl2.getX(), ctrl2.getY()));
			parent.addOutputText(parent.getResourceBundle().getString("cmSpecFinalPoint"));
		}else{
			if(po.getX()!=ini.getX() || po.getY()!=ini.getY()) {
				if (!controller.contains(po)){
					GPoint p = new GPoint(po);
					controller.add(p);
					da.repaint();
					newPoints.add((GPoint)controller.get(po));
					fin = (GPoint)controller.get(po);
					newPoints.add(fin);
					parent.addOutputText(parent.getResourceBundle().getString("cmFinalPointCreated") + " " + fin.getX() + ", " + fin.getY());
				}else{
					fin = (GPoint)controller.get(po);
					parent.addOutputText(parent.getResourceBundle().getString("cmFinalPointChosen") + " " + fin.getX() + ", " + fin.getY());
				}
				da.setMovedCommand(null);
				da.setRepainting(false);
				da.setShape(null);
				c = new GCubicCurve(ini, ctrl1, ctrl2, fin);
				controller.add(c);
				da.repaint();
				parent.getConsole().setLastPoint(new Point2D.Double(fin.getX(), fin.getY()));
				parent.addToUndo((Command)this.clone());
				newCtrlPoints.clear();
				newPoints.clear();
				parent.addOutputText(parent.getResourceBundle().getString("cmSpecifyIniPoint"));
			}else {
				parent.addOutputText(parent.getResourceBundle().getString("cmMustBeDifferent"));
				parent.addOutputText(parent.getResourceBundle().getString("cmSpecFinalPoint"));
				clicks--;
			}
		}
	}
	
//*****************************************************************************
	
	/** Undo method. */
	public void undo() {
		controller.remove(c);
		ListIterator<GPoint> newCP = newCtrlPoints.listIterator();
		while (newCP.hasNext()) {
			GControlPoint ncp = (GControlPoint) newCP.next();
			controller.remove(ncp);
		}
		ListIterator<GPoint> newP = newPoints.listIterator();
		while (newP.hasNext()) {
			GPoint np = newP.next();
			controller.remove(np);
		}
	}
	
//*****************************************************************************
	
	/** Redo method. */
	public void redo() {
		ListIterator<GPoint> newP = newPoints.listIterator();
		while (newP.hasNext()) {
			GPoint np = newP.next();
			controller.add(np);
		}
		ListIterator<GPoint> newCP = newCtrlPoints.listIterator();
		while (newCP.hasNext()) {
			GControlPoint ncp = (GControlPoint) newCP.next();
			controller.add(ncp);
		}
		controller.add(c);
	}
	
//*****************************************************************************
	
	/** Clone method. */
	@SuppressWarnings("unchecked")
	public Object clone() {
		try {
			AddCubicMouseCommand cmd = (AddCubicMouseCommand)super.clone();
			cmd.c = (GCubicCurve)c.clone();
			cmd.newCtrlPoints = (ArrayList<GPoint>)newCtrlPoints.clone();
			cmd.newPoints = (ArrayList<GPoint>)newPoints.clone();
			return cmd;
		}catch (CloneNotSupportedException e) {
			throw new Error("Clonning ERROR - This should never happen!");
		}
	}
	
//*****************************************************************************
	
	/** Returns the initial point of the curve being created.<br>
	* It's used to allow the use of both methods of inputing data (mouse and keyboard).
	* @return The initial point of the curve being created.
	*/
	public GPoint getInitialPoint() {
		return ini;
	}
	
//*****************************************************************************
	
	/** Sets the initial point of the curve being created.<br>
	* It's used to avoid errors when mixing both methods of inputing data (mouse and keyboard).
	* @param a The initial point of the curve being created.
	*/
	public void setInitialPoint(GPoint a) {
		ini = a;
	}
	
//*****************************************************************************
	
	/** Sets the final point of the curve being created.<br>
	* It's used to avoid errors when mixing both methods of inputing data (mouse and keyboard).
	*@param a The final point of the curve being created.
	*/
	public void setFinalPoint(GPoint a) {
		fin = a;
	}
	
//*****************************************************************************
	
	/** Returns the final point of the curve being created.<br>
	* It's used to avoid errors when mixing both methods of inputing data (mouse and keyboard).
	*@return The final point of the curve being created.
	*/
	public GPoint getFinalPoint() {
		return fin;
	}
	
//*****************************************************************************
	
	/** Sets the first control point of the curve being created.<br>
	* It's used to avoid errors when mixing both methods of inputing data (mouse and keyboard).
	*@param a The first control point of the curve being created.
	*/
	public void setControlPoint1(GPoint a) {
		ctrl1 = a;
	}
	
//*****************************************************************************
	
	/** Returns the first control point of the curve being created.<br>
	* It's used to avoid errors when mixing both methods of inputing data (mouse and keyboard).
	*@return The first control point of the curve being created.
	*/
	public GPoint getControlPoint1() {
		return ctrl1;
	}
	
	
	/** Sets the first control point of the curve being created.<br>
	* It's used to avoid errors when mixing both methods of inputing data (mouse and keyboard).
	*@param a The first control point of the curve being created.
	*/
	public void setControlPoint2(GPoint a) {
		ctrl2 = a;
	}
	
//*****************************************************************************
	
	/** Returns the first control point of the curve being created.<br>
	* It's used to avoid errors when mixing both methods of inputing data (mouse and keyboard).
	*@return The first control point of the curve being created.
	*/
	public GPoint getControlPoint2() {
		return ctrl2;
	}
	
//*****************************************************************************
	
	/** Sets the curve being created.<br>
	* It's used to avoid errors when mixing both methods of inputing data (mouse and keyboard).
	*@param a The curve being created.
	*/
	public void setCurve(GCubicCurve a) {
		c = a;
	}
	
//*****************************************************************************
	
	/** Returns the curve being created.<br>
	* It's used to avoid errors when mixing both methods of inputing data (mouse and keyboard).
	*@return The curve being created.
	*/
	public GCubicCurve getCurve() {
		return c;
	}
//*****************************************************************************
	
	/** Sets the value of Clicks.
	*@param a The value of Clicks to be set.
	*/
	public void setClicks(int a) {
		clicks = a;
	}
	
//*****************************************************************************
	
	/** Returns the value of Clicks.
	*@return The value of Clicks.
	*/
	public int getClicks() {
		return clicks;
	}
	
//*****************************************************************************
	
	/** Adds a GPoint to the newPoints ArrayList.
	*@param a The GPoint to be added.
	*/
	public void addNewPoint(GPoint a) {
		newPoints.add(a);
	}
	
//*****************************************************************************
	
	/** Clears the newPoints ArrayList.*/
	public void clearNewPoints() {
		newPoints.clear();
	}
	
//*****************************************************************************
	
	/** Adds a GPoint to the newCtrlPoints ArrayList.
	*@param a The GPoint to be added.
	*/
	public void addNewCtrlPoint(GPoint a) {
		newCtrlPoints.add(a);
	}
	
//*****************************************************************************
	
	/** Clears the newCtrlPoints ArrayList.*/
	public void clearNewCtrlPoints() {
		newCtrlPoints.clear();
	}
	
//*****************************************************************************
}
