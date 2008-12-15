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

package br.ufmg.dees.insane.drawingAreaJOGL.view;

import java.awt.Cursor;
import java.awt.Event;
import java.awt.Point;
import java.awt.Shape;
import java.awt.event.MouseEvent;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.text.NumberFormat;

import javax.media.opengl.GL;
import javax.media.opengl.GLAutoDrawable;
import javax.media.opengl.GLCapabilities;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * @author Samuel Penna, Roque Pitangueira.
 * @since October 2008.
 */
public class DrawingAreaJOGL extends PrintableGridCanvasJOGL {

	private static final long serialVersionUID = 1L;

	private IViewJOGL view;

	private Command mouseMovedCmd;
	private Command mouseDraggedCmd;
	private Command mouseWheelDraggedCmd;
	private Command mouseRightDraggedCmd;
	private Command mouseClickedCmd;
	private Command wheelMouseClickedCmd;
	private Command rigthMouseClickedCmd;
	private Command mouseEnteredCmd;
	private Command mouseExitedCmd;
	private Command mousePressedCmd;
	private Command wheelMousePressedCmd;
	private Command rigthMousePressedCmd;
	private Command mouseReleasedCmd;
	private Command mouseWheelReleasedCmd;
	private Command mouseRightReleasedCmd;
	private Command mouseWheelMovedCmd;

	private boolean repainting = false;
	private boolean centralized = true;
	private boolean isLimitsReset = false;
	private boolean first = true;

	private Shape shp;

	// mouse wheel rotation (1 for Down or -1 for UP)
	private int wheelRotantion;

	// mouse cursor dragged coords
	private int dCX;
	private int dCY;
	// mouse cursor pressed coords
	private int pCX;
	private int pCY;
	// mouse cursor released coords
	private int rCX;
	private int rCY;

	// World dimesions
	private double xDim;
	private double yDim;
	private double zDim;
	// World origin
	private double oX;
	private double oY;
	private double oZ;
	// World max and min coords ;
	private double xMin;
	private double xMax;
	private double yMin;
	private double yMax;
	private double zMin;
	private double zMax;

	/**
	 * The constructor method.
	 * @param v IView
	 * @param caps capabilities
	 */
	public DrawingAreaJOGL(IViewJOGL v, GLCapabilities caps) {
		super(caps, v);
		view = v;
	}

	/**
	 * Sets wheel command.
	 * @param cmd command
	 */
	public void setWheelCommand(Command cmd) {
		mouseWheelMovedCmd = cmd;
		setRepainting(false);
		setShape(null);
		this.repaint();
	}

	/**
	 * Sets wheel moved command.
	 * @param cmd command
	 */
	public void setMovedCommand(Command cmd) {
		mouseMovedCmd = cmd;
		setRepainting(false);
		setShape(null);
		this.repaint();
	}

	/**
	 * Sets dragged command.
	 * @param cmd command
	 */
	public void setDraggedCommand(Command cmd) {
		mouseDraggedCmd = cmd;
		setRepainting(false);
		setShape(null);
		this.repaint();
	}

	/**
	 * Sets clicked command.
	 * @param cmd command
	 */
	public void setClickedCommand(Command cmd) {
		mouseClickedCmd = cmd;
		setRepainting(false);
		setShape(null);
	}

	/**
	 * Returns clicked command.
	 * @return clicked command
	 */
	public Command getClickedCommand() {
		return mouseClickedCmd;
	}

	/**
	 * Sets right clicked command.
	 * @param cmd command
	 */
	public void setRightClickedCommand(Command cmd) {
		rigthMouseClickedCmd = cmd;
		setRepainting(false);
		setShape(null);
		this.repaint();
	}

	/**
	 * Sets whell clicked command.
	 * @param cmd command
	 */
	public void setWheelClickedCommand(Command cmd) {
		wheelMouseClickedCmd = cmd;
		setRepainting(false);
		setShape(null);
		this.repaint();
	}

	/**
	 * Sets entered command.
	 * @param cmd command
	 */
	public void setEnteredCommand(Command cmd) {
		mouseEnteredCmd = cmd;
		setRepainting(false);
		setShape(null);
		this.repaint();
	}

	/**
	 * Sets exited command.
	 * @param cmd command
	 */
	public void setExitedCommand(Command cmd) {
		mouseExitedCmd = cmd;
		setRepainting(false);
		setShape(null);
		this.repaint();
	}

	/**
	 * Sets pressed command.
	 * @param cmd command
	 */
	public void setPressedCommand(Command cmd) {
		mousePressedCmd = cmd;
		setRepainting(false);
		setShape(null);
		this.repaint();
	}

	/**
	 * Sets whell mouse pressed command.
	 * @param cmd command
	 */
	public void setWheelMousePressedCommand(Command cmd) {
		wheelMousePressedCmd = cmd;
		setRepainting(false);
		setShape(null);
		this.repaint();
	}

	/**
	 * Sets released command.
	 * @param cmd command
	 */
	public void setReleasedCommand(Command cmd) {
		mouseReleasedCmd = cmd;
		setRepainting(false);
		setShape(null);
		this.repaint();
	}

	/**
	 * Removes all commands.
	 */
	public void removeAllCommands() {
		mouseMovedCmd = null;
		mouseDraggedCmd = null;
		mouseRightDraggedCmd = null;
		mouseRightReleasedCmd = null;
		rigthMousePressedCmd = null;
		rigthMouseClickedCmd = null;
		mouseClickedCmd = null;
		mouseEnteredCmd = null;
		mouseExitedCmd = null;
		mousePressedCmd = null;
		mouseReleasedCmd = null;
		setRepainting(false);
		setShape(null);
		this.repaint();
	}

	/**
	 * Returns mouse released command.
	 * @return mouse released command
	 */
	public Command getMouseReleasedCmd() {
		return mouseReleasedCmd;
	}

	/**
	 * sets mouse released command.
	 * @param mouseReleasedCmd command
	 */
	public void setMouseReleasedCmd(Command mouseReleasedCmd) {
		this.mouseReleasedCmd = mouseReleasedCmd;
	}

	/**
	 * Return mouse dragged command.
	 * @return mouse dragged command
	 */
	public Command getMouseDraggedCmd() {
		return mouseDraggedCmd;
	}

	/**
	 * Sets mouse dragged command.
	 * @param mouseDraggedCmd command
	 */
	public void setMouseDraggedCmd(Command mouseDraggedCmd) {
		this.mouseDraggedCmd = mouseDraggedCmd;
	}

	/**
	 * Sets cursor.
	 */
	public void setCursor() {
		this.setCursor(new Cursor(Cursor.CROSSHAIR_CURSOR));
	}

	/**
	 * Sets user cursor.
	 * @param userCursor The integer that represents a user cursor
	 */
	public void setUserCursor(Cursor userCursor) {
		this.setCursor(userCursor);
	}

	/** {@inheritDoc} */
	@Override
	public void recompose() {
		try {
			view.getControllerJOGL().compose();
		} catch (NullPointerException e) {
			System.out.println("Null Controller");
		}
		this.display();
	}

	/**
	 * Gets the mouse coords, transform and sets the message field on Interface (The parent) status
	 * bar according to that.
	 * @param e The mouse event.
	 */
	public void mouseMoved(MouseEvent e) {
		if (mouseMovedCmd != null) {
			mouseMovedCmd.execute();
		}
		this.setViewPoint(new Point(e.getX(), e.getY()));
		//Point p = new Point(e.getX(), e.getY());
		//System.out.println("X: " + getWorldPoint(p).getX() + " Y: " + getWorldPoint(p).getY());

		NumberFormat nf = NumberFormat.getNumberInstance();
		nf.setMinimumFractionDigits((this.view.getViewStateJOGL()).getPrecision());
		nf.setMaximumFractionDigits((this.view.getViewStateJOGL()).getPrecision());
		this.repaint();
	}

	/**
	 * A method necessary from implementation. It must be overwrote by subclasses.
	 * @param e The mouse event.
	 */
	public void mouseDragged(MouseEvent e) {
		Point p = new Point(e.getX(), e.getY());
		@SuppressWarnings("unused")
		double xw = 0;
		@SuppressWarnings("unused")
		double yw = 0;
		if (this.getBounds().width <= this.getBounds().height) {
			xw = (p.x - this.getBounds().getMinX()) * ((this.xMax - this.xMin) / (this.getBounds().getMaxX() - this.getBounds().getMinX())) + (this.xMin);
			yw = -(this.getBounds().getHeight() / this.getBounds().getWidth()) * ((p.y - this.getBounds().getMinY()) * ((this.yMax - this.yMin) / (this.getBounds().getMaxY() - this.getBounds().getMinY())) + (this.yMin));
		} else {
			xw = (this.getBounds().getWidth() / this.getBounds().getHeight()) * ((p.x - this.getBounds().getMinX()) * ((this.xMax - this.xMin) / (this.getBounds().getMaxX() - this.getBounds().getMinX())) + (this.xMin));
			yw = -((p.y - this.getBounds().getMinY()) * ((this.yMax - this.yMin) / (this.getBounds().getMaxY() - this.getBounds().getMinY())) + (this.yMin));
		}
		if (mouseDraggedCmd != null) {
			dCX = e.getX();
			dCY = e.getY();
			mouseDraggedCmd.execute();
		}
		dCX = e.getX();
		dCY = e.getY();
		System.out.println("Xd: " + dCX + " Yd: " + dCY);
		System.out.println("Xe: " + e.getX() + " Ye: " + e.getY());
		//System.out.println("X: " + getWorldPoint(p).getX() + " Y: " + getWorldPoint(p).getY());
	}

	/**
	 * @return the world point.
	 */
	public Point2D getWorldPoint() {
		Point p = new Point(pCX, pCY);
		double xw = 0;
		double yw = 0;
		if (this.getBounds().width <= this.getBounds().height) {
			xw = (p.x - this.getBounds().getMinX()) * ((this.xMax - this.xMin) / (this.getBounds().getMaxX() - this.getBounds().getMinX())) + (this.xMin);
			yw = -(this.getBounds().getHeight() / this.getBounds().getWidth()) * ((p.y - this.getBounds().getMinY()) * ((this.yMax - this.yMin) / (this.getBounds().getMaxY() - this.getBounds().getMinY())) + (this.yMin));
		} else {
			xw = (this.getBounds().getWidth() / this.getBounds().getHeight()) * ((p.x - this.getBounds().getMinX()) * ((this.xMax - this.xMin) / (this.getBounds().getMaxX() - this.getBounds().getMinX())) + (this.xMin));
			yw = -((p.y - this.getBounds().getMinY()) * ((this.yMax - this.yMin) / (this.getBounds().getMaxY() - this.getBounds().getMinY())) + (this.yMin));
		}
		return new Point2D.Double(xw, yw);
	}

	/**
	 * @param p the view point.
	 * @return the world point.
	 */
	public Point2D getWorldPoint(Point p) {
		double xw = 0;
		double yw = 0;
		if (this.getBounds().width <= this.getBounds().height) {
			xw = (p.x - this.getBounds().getMinX()) * ((this.xMax - this.xMin) / (this.getBounds().getMaxX() - this.getBounds().getMinX())) + (this.xMin);
			yw = -(this.getBounds().getHeight() / this.getBounds().getWidth()) * ((p.y - this.getBounds().getMinY()) * ((this.yMax - this.yMin) / (this.getBounds().getMaxY() - this.getBounds().getMinY())) + (this.yMin));
		} else {
			xw = (this.getBounds().getWidth() / this.getBounds().getHeight()) * ((p.x - this.getBounds().getMinX()) * ((this.xMax - this.xMin) / (this.getBounds().getMaxX() - this.getBounds().getMinX())) + (this.xMin));
			yw = -((p.y - this.getBounds().getMinY()) * ((this.yMax - this.yMin) / (this.getBounds().getMaxY() - this.getBounds().getMinY())) + (this.yMin));
		}
		return new Point2D.Double(xw, yw);
	}

	/**
	 * @param pw the world point.
	 * @return the view point.
	 */
	public Point getViewPoint(IPoint3d pw) {
		int xv = 0;
		int yv = 0;

		double xmn = 0.0;
		double xmx = 0.0;
		double ymn = 0.0;
		double ymx = 0.0;

		if (this.getBounds().width <= this.getBounds().height) {
			xmn = this.xMin;
			xmx = this.xMax;
			ymn = this.yMin * this.getBounds().height / this.getBounds().width;
			ymx = this.yMax * this.getBounds().height / this.getBounds().width;
		} else {
			xmn = this.xMin * this.getBounds().width / this.getBounds().height;
			xmx = this.xMax * this.getBounds().width / this.getBounds().height;
			ymn = this.yMin;
			ymx = this.yMax;
		}

		xv = (int) ((pw.getX() - xmn) * ((this.getBounds().getMaxX() - this.getBounds().getMinX()) / (xmx - xmn)) + (this.getBounds().getMinX()));
		yv = -((int) ((pw.getY() - ymn) * ((this.getBounds().getMaxY() - this.getBounds().getMinY()) / (ymx - ymn)) + (this.getBounds().getMinY())) - this.getBounds().height);

		return new Point(xv, yv);
	}

	/**
	 * A method necessary from implementation. It must be overwrote by subclasses.
	 * @param e The mouse event.
	 */
	public void mouseClicked(MouseEvent e) {
		if ((e.getModifiers() & Event.META_MASK) != 0) {
			if (rigthMouseClickedCmd != null) {
				rigthMouseClickedCmd.execute();
			}
		} else {
			if (mouseClickedCmd != null) {
				mouseClickedCmd.execute();
			}
		}
		
	}

	/**
	 * A method necessary from implementation. It must be overwrited by subclasses.
	 * @param e The mouse event.
	 */
	public void mouseEntered(MouseEvent e) {
		if (mouseEnteredCmd != null) {
			mouseEnteredCmd.execute();
		}
	}

	/**
	 * A method necessary from implementation. It must be overwrited by subclasses.
	 * @param e The mouse event.
	 */
	public void mouseExited(MouseEvent e) {
		if (mouseExitedCmd != null) {
			mouseExitedCmd.execute();
		}
	}

	/**
	 * A method necessary from implementation. It must be overwrote by subclasses.
	 * @param e The mouse event.
	 */
	public void mousePressed(MouseEvent e) {
		pCX = e.getX();
		pCY = e.getY();
		if (mousePressedCmd != null) {
			mousePressedCmd.execute();
		}
		Point p = new Point(e.getX(), e.getY());
		IPoint3d ip = new IPoint3d(getWorldPoint(p));

		System.out.println("X: " + getWorldPoint(p).getX() + " Y: " + getWorldPoint(p).getY());
		System.out.println("vX: " + p.getX() + " vY: " + p.getY());
		System.out.println("tX: " + this.getViewPoint(ip).getX() + " tY: " + this.getViewPoint(ip).getY());
	}

	/**
	 * A method necessary from implementation. It must be overwrote by subclasses.
	 * @param e The mouse event.
	 */
	public void mouseReleased(MouseEvent e) {
		rCX = e.getX();
		rCY = e.getY();
		if (mouseReleasedCmd != null) {
			mouseReleasedCmd.execute();
		}
	}

	/**
	 * Returns dcx.
	 * @return dcx
	 */
	public int getDCX() {
		return dCX;
	}

	/**
	 * Returns dcy.
	 * @return dcy
	 */
	public int getDCY() {
		return dCY;
	}

	/**
	 * Returns pcx.
	 * @return pcx
	 */
	public int getPCX() {
		return pCX;
	}

	/**
	 * Returns pcy.
	 * @return pcy
	 */
	public int getPCY() {
		return pCY;
	}

	/**
	 * Returns rcx.
	 * @return rcx
	 */
	public int getRCX() {
		return rCX;
	}

	/**
	 * Returns rcy.
	 * @return rcy
	 */
	public int getRCY() {
		return rCY;
	}

	/**
	 * Returns if is repainting.
	 * @return if is repainting
	 */
	public boolean isRepainting() {
		return repainting;
	}

	/**
	 * Sets repainting.
	 * @param on repainting
	 */
	public void setRepainting(boolean on) {
		repainting = on;
	}

	/**
	 * Sets shape.
	 * @param s shape
	 */
	public void setShape(Shape s) {
		shp = s;
	}

	/**
	 * Returns shape.
	 * @return shape
	 */
	public Shape getShape() {
		return shp;
	}

	/**
	 * @return the mouseMovedCmd
	 */
	public Command getMouseMovedCmd() {
		return mouseMovedCmd;
	}

	/**
	 * @param mouseMovedCmd the mouseMovedCmd to set
	 */
	public void setMouseMovedCmd(Command mouseMovedCmd) {
		this.mouseMovedCmd = mouseMovedCmd;
	}

	/**
	 * @return the mouseWheelDraggedCmd
	 */
	public Command getMouseWheelDraggedCmd() {
		return mouseWheelDraggedCmd;
	}

	/**
	 * @param mouseWheelDraggedCmd the mouseWheelDraggedCmd to set
	 */
	public void setMouseWheelDraggedCmd(Command mouseWheelDraggedCmd) {
		this.mouseWheelDraggedCmd = mouseWheelDraggedCmd;
	}

	/**
	 * Return whell rotation.
	 * @return whell rotation
	 */
	public int getWheelRotation() {
		return wheelRotantion;
	}

	/**
	 * @return the mouseRightDraggedCmd
	 */
	public Command getMouseRightDraggedCmd() {
		return mouseRightDraggedCmd;
	}

	/**
	 * @param mouseRightDraggedCmd the mouseRightDraggedCmd to set
	 */
	public void setMouseRightDraggedCmd(Command mouseRightDraggedCmd) {
		this.mouseRightDraggedCmd = mouseRightDraggedCmd;
	}

	/**
	 * @return the mouseClickedCmd
	 */
	public Command getMouseClickedCmd() {
		return mouseClickedCmd;
	}

	/**
	 * @param mouseClickedCmd the mouseClickedCmd to set
	 */
	public void setMouseClickedCmd(Command mouseClickedCmd) {
		this.mouseClickedCmd = mouseClickedCmd;
	}

	/**
	 * @return the wheelMouseClickedCmd
	 */
	public Command getWheelMouseClickedCmd() {
		return wheelMouseClickedCmd;
	}

	/**
	 * @param wheelMouseClickedCmd the wheelMouseClickedCmd to set
	 */
	public void setWheelMouseClickedCmd(Command wheelMouseClickedCmd) {
		this.wheelMouseClickedCmd = wheelMouseClickedCmd;
	}

	/**
	 * @return the rigthMouseClickedCmd
	 */
	public Command getRigthMouseClickedCmd() {
		return rigthMouseClickedCmd;
	}

	/**
	 * @param rigthMouseClickedCmd the rigthMouseClickedCmd to set
	 */
	public void setRigthMouseClickedCmd(Command rigthMouseClickedCmd) {
		this.rigthMouseClickedCmd = rigthMouseClickedCmd;
	}

	/**
	 * @return the mouseEnteredCmd
	 */
	public Command getMouseEnteredCmd() {
		return mouseEnteredCmd;
	}

	/**
	 * @param mouseEnteredCmd the mouseEnteredCmd to set
	 */
	public void setMouseEnteredCmd(Command mouseEnteredCmd) {
		this.mouseEnteredCmd = mouseEnteredCmd;
	}

	/**
	 * @return the mouseExitedCmd
	 */
	public Command getMouseExitedCmd() {
		return mouseExitedCmd;
	}

	/**
	 * @param mouseExitedCmd the mouseExitedCmd to set
	 */
	public void setMouseExitedCmd(Command mouseExitedCmd) {
		this.mouseExitedCmd = mouseExitedCmd;
	}

	/**
	 * @return the mousePressedCmd
	 */
	public Command getMousePressedCmd() {
		return mousePressedCmd;
	}

	/**
	 * @param mousePressedCmd the mousePressedCmd to set
	 */
	public void setMousePressedCmd(Command mousePressedCmd) {
		this.mousePressedCmd = mousePressedCmd;
	}

	/**
	 * @return the wheelMousePressedCmd
	 */
	public Command getWheelMousePressedCmd() {
		return wheelMousePressedCmd;
	}

	/**
	 * @param wheelMousePressedCmd the wheelMousePressedCmd to set
	 */
	public void setWheelMousePressedCmd(Command wheelMousePressedCmd) {
		this.wheelMousePressedCmd = wheelMousePressedCmd;
	}

	/**
	 * @return the rigthMousePressedCmd
	 */
	public Command getRigthMousePressedCmd() {
		return rigthMousePressedCmd;
	}

	/**
	 * @param rigthMousePressedCmd the rigthMousePressedCmd to set
	 */
	public void setRigthMousePressedCmd(Command rigthMousePressedCmd) {
		this.rigthMousePressedCmd = rigthMousePressedCmd;
	}

	/**
	 * @return the mouseWheelReleasedCmd
	 */
	public Command getMouseWheelReleasedCmd() {
		return mouseWheelReleasedCmd;
	}

	/**
	 * @param mouseWheelReleasedCmd the mouseWheelReleasedCmd to set
	 */
	public void setMouseWheelReleasedCmd(Command mouseWheelReleasedCmd) {
		this.mouseWheelReleasedCmd = mouseWheelReleasedCmd;
	}

	/**
	 * @return the mouseRightReleasedCmd
	 */
	public Command getMouseRightReleasedCmd() {
		return mouseRightReleasedCmd;
	}

	/**
	 * @param mouseRightReleasedCmd the mouseRightReleasedCmd to set
	 */
	public void setMouseRightReleasedCmd(Command mouseRightReleasedCmd) {
		this.mouseRightReleasedCmd = mouseRightReleasedCmd;
	}

	/**
	 * @return the mouseWheelMovedCmd
	 */
	public Command getMouseWheelMovedCmd() {
		return mouseWheelMovedCmd;
	}

	/**
	 * @param mouseWheelMovedCmd the mouseWheelMovedCmd to set
	 */
	public void setMouseWheelMovedCmd(Command mouseWheelMovedCmd) {
		this.mouseWheelMovedCmd = mouseWheelMovedCmd;
	}

	/**
	 * @return the limits.
	 */
	public double[] getLimits() {
		double[] limits = new double[6];
		limits[0] = oX;
		limits[1] = oY;
		limits[2] = oZ;
		limits[3] = xDim;
		limits[4] = yDim;
		limits[5] = zDim;
		return limits;
	}

	/** {@inheritDoc} */
	public void display(GLAutoDrawable dr) {
		//transform.setView(this.getBounds());
		GL gl = dr.getGL();
//
//		if (isLimitsReset) {
//			if (this.getBounds().width <= this.getBounds().height) {
//				double xmn = this.xMin;
//				double xmx = this.xMax;
//				double ymn = this.yMin * this.getBounds().height / this.getBounds().width;
//				double ymx = this.yMax * this.getBounds().height / this.getBounds().width;
//				double zmn = this.zMin;
//				double zmx = this.zMax;
//				gl.glOrtho(xmn, xmx, ymn, ymx, zmn, zmx);
//			} else {
//				double xmn = this.xMin * this.getBounds().width / this.getBounds().height;
//				double xmx = this.xMax * this.getBounds().width / this.getBounds().height;
//				double ymn = this.yMin;
//				double ymx = this.yMax;
//				double zmn = this.zMin;
//				double zmx = this.zMax;
//				gl.glOrtho(xmn, xmx, ymn, ymx, zmn, zmx);
//			}
//		} else {
//
//		}
//
//		if (this.view.getViewStateJOGL().isTranslating()) {
//			this.view.getViewStateJOGL().setTranslating(false);
//			float xMov = (float) this.view.getViewStateJOGL().getMovX();
//			float yMov = (float) this.view.getViewStateJOGL().getMovY();
//			float zMov = (float) this.view.getViewStateJOGL().getMovZ();
//			gl.glTranslatef(xMov, yMov, zMov);
//		}

		this.view.getControllerJOGL().display(dr);
	}

	/** {@inheritDoc} */
	public void displayChanged(GLAutoDrawable e, boolean arg1, boolean arg2) {

	}

	/**
	 * @param oX x origin.
	 * @param oY y origin.
	 * @param oZ z origin.
	 * @param xDim x dimension.
	 * @param yDim y dimension.
	 * @param zDim z dimension.
	 */
	public void setLimits(double oX, double oY, double oZ, double xDim, double yDim, double zDim) {
		this.oX = oX;
		this.oY = oY;
		this.oZ = oZ;
		this.xDim = xDim;
		this.yDim = yDim;
		this.zDim = zDim;

		xMin = oX - xDim / 2.0;
		xMax = oX + xDim / 2.0;
		yMin = oY - yDim / 2.0;
		yMax = oY + yDim / 2.0;
		zMin = oZ - zDim / 2.0;
		zMax = oZ + zDim / 2.0;
	}

	/**
	 * @param limits the limits origin and dimensions.
	 */
	public void setLimits(double[] limits) {
		this.oX = limits[0];
		this.oY = limits[1];
		this.oZ = limits[2];
		this.xDim = limits[3];
		this.yDim = limits[4];
		this.zDim = limits[5];

		xMin = oX - xDim / 2.0;
		xMax = oX + xDim / 2.0;
		yMin = oY - yDim / 2.0;
		yMax = oY + yDim / 2.0;
		zMin = oZ - zDim / 2.0;
		zMax = oZ + zDim / 2.0;
	}

	/**
	 * @param xDim x limits.
	 * @param yDim y limits
	 * @param zDim z limits
	 */
	public void setLimits(double xDim, double yDim, double zDim) {
		this.xDim = xDim;
		this.yDim = yDim;
		this.zDim = zDim;
		if (xDim / 2 > yDim / 2) {
			xMin = -xDim / 2;
			xMax = xDim / 2;
			yMin = -xDim / 2;
			yMax = xDim / 2;
			zMin = -zDim / 2;
			zMax = zDim / 2;
			setZoom(new Rectangle2D.Double(xMin, yMin, xDim, xDim));
		} else {
			xMin = -yDim / 2;
			xMax = yDim / 2;
			yMin = -yDim / 2;
			yMax = yDim / 2;
			zMin = -zDim / 2;
			zMax = zDim / 2;
			setZoom(new Rectangle2D.Double(xMin, yMin, yDim, yDim));
		}
	}

	/** {@inheritDoc} */
	public void init(GLAutoDrawable drawable) {
		GL gl = drawable.getGL();

//		if (first) {
//			first = false;
			gl.glClearColor(0, 0, 0, 0);
			gl.glMatrixMode(GL.GL_PROJECTION);
			gl.glLoadIdentity();
			gl.glViewport(0, 0, this.getBounds().width, this.getBounds().height);
			if (this.getBounds().width <= this.getBounds().height) {
				double xmn = this.xMin;
				double xmx = this.xMax;
				double ymn = this.yMin * this.getBounds().height / this.getBounds().width;
				double ymx = this.yMax * this.getBounds().height / this.getBounds().width;
				double zmn = this.zMin;
				double zmx = this.zMax;
				gl.glOrtho(xmn, xmx, ymn, ymx, zmn, zmx);
			} else {
				double xmn = this.xMin * this.getBounds().width / this.getBounds().height;
				double xmx = this.xMax * this.getBounds().width / this.getBounds().height;
				double ymn = this.yMin;
				double ymx = this.yMax;
				double zmn = this.zMin;
				double zmx = this.zMax;
				gl.glOrtho(xmn, xmx, ymn, ymx, zmn, zmx);
			}
	//	}

	}

	/** {@inheritDoc} */
	public void reshape(GLAutoDrawable dr, int arg1, int arg2, int arg3, int arg4) {
		GL gl = dr.getGL();
		this.centralized = true;
		gl.glMatrixMode(GL.GL_PROJECTION);
		gl.glLoadIdentity();
		gl.glViewport(0, 0, this.getBounds().width, this.getBounds().height);
		if (this.getBounds().width <= this.getBounds().height) {
			double xmn = this.xMin;
			double xmx = this.xMax;
			double ymn = this.yMin * this.getBounds().height / this.getBounds().width;
			double ymx = this.yMax * this.getBounds().height / this.getBounds().width;
			double zmn = this.zMin;
			double zmx = this.zMax;
			gl.glOrtho(xmn, xmx, ymn, ymx, zmn, zmx);
		} else {
			double xmn = this.xMin * this.getBounds().width / this.getBounds().height;
			double xmx = this.xMax * this.getBounds().width / this.getBounds().height;
			double ymn = this.yMin;
			double ymx = this.yMax;
			double zmn = this.zMin;
			double zmx = this.zMax;
			gl.glOrtho(xmn, xmx, ymn, ymx, zmn, zmx);
		}
	}

	/**
	 * @return true or false.
	 */
	public boolean isCentralized() {
		return centralized;
	}

	/**
	 * @param centralized sets true or false.
	 */
	public void setCentralized(boolean centralized) {
		this.centralized = centralized;
	}

	/**
	 * @return true or false.
	 */
	public boolean isLimitsReset() {
		return isLimitsReset;
	}

	/**
	 * @param isLimitsReset sets true or false.
	 */
	public void setLimitsReset(boolean isLimitsReset) {
		this.isLimitsReset = isLimitsReset;
	}

} // End of the Class
