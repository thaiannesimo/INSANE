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
package br.ufmg.dees.insane.commons.view;

import java.awt.BasicStroke;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.awt.geom.Point2D;
import java.text.NumberFormat;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.util.IPoint3d;

/**
 * @author Flavio Fonseca, Marco Brugiolo, Roque Pitangueira, Samuel Penna
 * @since January 2004
 */
public class DrawingArea extends PrintableGridCanvas {

	private static final long serialVersionUID = 1L;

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
	private Shape shp;
	// mouse cursor dragged coords
	private int dCX;
	private int dCY;
	// mouse cursor pressed coords
	private int pCX;
	private int pCY;
	// mouse cursor released coords
	private int rCX;
	private int rCY;
	// mouse wheel rotation (1 for Down or -1 for UP)
	private int wheelRotantion;
	// variables to control the work plane
	private int workPlane = 1; // XY Plane
	private double fixedCoord = 0.0; // X or Y or Z

	/**
	 * The constructor method.
	 * @param v IView
	 */
	public DrawingArea(IView v) {
		this.setIView(v);
	}

	/**
	 * Sets repainting.
	 * @param on repainting
	 */
	public void setRepainting(boolean on) {
		repainting = on;
	}

	/**
	 * Returns if is repainting.
	 * @return if is repainting
	 */
	public boolean isRepainting() {
		return repainting;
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
	 * Sets whell command.
	 * @param cmd command
	 */
	public void setWheelCommand(Command cmd) {
		mouseWheelMovedCmd = cmd;
		setRepainting(false);
		setShape(null);
		this.repaint();
	}

	/**
	 * Sets whell moved command.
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
		this.repaint();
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
			this.getIView().getController().compose();
		} catch (NullPointerException e) {

		}
		this.repaint();
	}

	/** {@inheritDoc} */
	@Override
	public synchronized void paintComponent(Graphics g) {
		super.paintComponent(g);
		Graphics2D g2 = (Graphics2D) g;
		if (shp != null) {
			g2.setStroke(new BasicStroke(0.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g2.draw(shp);
		}
		this.getIView().getController().draw(g2);
	}


	/** {@inheritDoc} */
	@Override
	public void mouseMoved(MouseEvent e) {
		super.mouseMoved(e);
		if (isRepainting()) {
			repaint();
		}
		if (mouseMovedCmd != null) {
			mouseMovedCmd.execute();
		}
		NumberFormat nf = NumberFormat.getNumberInstance();
		nf.setMinimumFractionDigits((this.getIView().getViewState()).getPrecision());
		nf.setMaximumFractionDigits((this.getIView().getViewState()).getPrecision());

		this.getIView().setCoord("" + nf.format(getWorldPoint().getX()), "" + nf.format(getWorldPoint().getY()));
	}

	/**
	 * A method necessary from implementation. It must be overwrited by
	 * subclasses.
	 * @param e The mouse event.
	 */
	public void mouseEntered(MouseEvent e) {
		if (mouseEnteredCmd != null) {
			mouseEnteredCmd.execute();
		}
	}

	/**
	 * A method necessary from implementation. It must be overwrited by
	 * subclasses.
	 * @param e The mouse event.
	 */
	public void mouseExited(MouseEvent e) {
		if (mouseExitedCmd != null) {
			mouseExitedCmd.execute();
		}
	}

	/**
	 * A method necessary from implementation. It must be overwrited by
	 * subclasses.
	 * @param e The mouse event.
	 */
	public void mouseDragged(MouseEvent e) {
		dCX = e.getX();
		dCY = e.getY();
		if (e.getModifiers() == 16) {
			if (mouseDraggedCmd != null) {
				mouseDraggedCmd.execute();
			}
		}
		if (e.getModifiers() == 8) {
			if (mouseWheelDraggedCmd != null) {
				mouseWheelDraggedCmd.execute();
			}
		}
		if (e.getModifiers() == 4) {
			if (mouseRightDraggedCmd != null) {
				mouseRightDraggedCmd.execute();
			}
		}
	}

	/**
	 * A method necessary from implementation. It must be overwrited by
	 * subclasses.
	 * @param e The mouse event.
	 */
	public void mouseClicked(MouseEvent e) {
		if (e.getButton() == MouseEvent.BUTTON1) {
			if (mouseClickedCmd != null) {
				mouseClickedCmd.execute();
			}
		}
		if (e.getButton() == MouseEvent.BUTTON2) {
			if (wheelMouseClickedCmd != null) {
				wheelMouseClickedCmd.execute();
			}
		}
		if (e.getButton() == MouseEvent.BUTTON3) {
			if (rigthMouseClickedCmd != null) {
				rigthMouseClickedCmd.execute();
			}
		}
	}

	/**
	 * A method necessary from implementation. It must be overwrited by
	 * subclasses.
	 * @param e The mouse event.
	 */
	public void mousePressed(MouseEvent e) {
		pCX = e.getX();
		pCY = e.getY();
		if (e.getButton() == MouseEvent.BUTTON1) {
			if (mousePressedCmd != null) {
				mousePressedCmd.execute();
			}
		}
		if (e.getButton() == MouseEvent.BUTTON2) {
			if (wheelMousePressedCmd != null) {
				wheelMousePressedCmd.execute();
			}
		}
		if (e.getButton() == MouseEvent.BUTTON3) {
			if (rigthMousePressedCmd != null) {
				rigthMousePressedCmd.execute();
			}
		}
	}

	/**
	 * A method necessary from implementation. It must be overwrited by
	 * subclasses.
	 * @param e The mouse event.
	 */
	public void mouseReleased(MouseEvent e) {
		rCX = e.getX();
		rCY = e.getY();
		if (e.getButton() == MouseEvent.BUTTON1) {
			if (mouseReleasedCmd != null) {
				mouseReleasedCmd.execute();
			}
		}
		if (e.getButton() == MouseEvent.BUTTON2) {
			if (mouseWheelReleasedCmd != null) {
				mouseWheelReleasedCmd.execute();
			}
		}
		if (e.getButton() == MouseEvent.BUTTON3) {
			if (mouseRightReleasedCmd != null) {
				mouseRightReleasedCmd.execute();
			}
		}
	}

	/**
	 * A method necessary from implementation. It must be overwrited by
	 * subclasses.
	 * @param e The mouse event.
	 */
	public void mouseWheelMoved(MouseWheelEvent e) {
		wheelRotantion = e.getWheelRotation();
		if (mouseWheelMovedCmd != null) {
			mouseWheelMovedCmd.execute();
		}
	}

	/**
	 * Return mouse dragged command.
	 * @return mouse dragged command
	 */
	public Command getMouseDraggedCmd() {
		return mouseDraggedCmd;
	}

	/**
	 * Sets mouse whell moved command.
	 * @param mouseWheelMovedCmd command
	 */
	public void setMouseWheelMovedCmd(Command mouseWheelMovedCmd) {
		this.mouseWheelMovedCmd = mouseWheelMovedCmd;
	}

	/**
	 * Returns mouse wheel moved command.
	 * @return mouse wheel moved command
	 */
	public Command getMouseWheelMovedCmd() {
		return mouseWheelMovedCmd;
	}

	/**
	 * Sets mouse dragged command.
	 * @param mouseDraggedCmd command
	 */
	public void setMouseDraggedCmd(Command mouseDraggedCmd) {
		this.mouseDraggedCmd = mouseDraggedCmd;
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
	 * Return whell rotation.
	 * @return whell rotation
	 */
	public int getWheelRotation() {
		return wheelRotantion;
	}

	/**
	 * Returns mouse whell dragged command.
	 * @return mouse whell dragged command
	 */
	public Command getMouseWheelDraggedCmd() {
		return mouseWheelDraggedCmd;
	}

	/**
	 * Sets mouse whell dragged command.
	 * @param mouseWheelDraggedCmd command
	 */
	public void setMouseWheelDraggedCmd(Command mouseWheelDraggedCmd) {
		this.mouseWheelDraggedCmd = mouseWheelDraggedCmd;
	}

	/**
	 * Returns mouse right dragged command.
	 * @return mouse right dragged command
	 */
	public Command getMouseRightDraggedCmd() {
		return mouseRightDraggedCmd;
	}

	/**
	 * Sets mouse right dragged command.
	 * @param mouseRightDraggedCmd command
	 */
	public void setMouseRightDraggedCmd(Command mouseRightDraggedCmd) {
		this.mouseRightDraggedCmd = mouseRightDraggedCmd;
	}

	/**
	 * Returns mouse wheel released command.
	 * @return mouse wheel released command
	 */
	public Command getMouseWheelReleasedCmd() {
		return mouseWheelReleasedCmd;
	}

	/**
	 * Sets mouse whell released command.
	 * @param mouseWheelReleasedCmd command
	 */
	public void setMouseWheelReleasedCmd(Command mouseWheelReleasedCmd) {
		this.mouseWheelReleasedCmd = mouseWheelReleasedCmd;
	}

	/**
	 * Return mouse right released command.
	 * @return mouse right released command
	 */
	public Command getMouseRightReleasedCmd() {
		return mouseRightReleasedCmd;
	}

	/**
	 * Sets mouse right released command.
	 * @param mouseRightReleasedCmd command
	 */
	public void setMouseRightReleasedCmd(Command mouseRightReleasedCmd) {
		this.mouseRightReleasedCmd = mouseRightReleasedCmd;
	}

	/**
	 * @return the fixedCoord
	 */
	public double getFixedCoord() {
		return fixedCoord;
	}

	/**
	 * @param fixedCoord the fixedCoord to set
	 */
	public void setFixedCoord(double fixedCoord) {
		this.fixedCoord = fixedCoord;
	}

	/**
	 * @return the workPlane
	 */
	public int getWorkPlane() {
		return workPlane;
	}

	/**
	 * @param workPlane the workPlane to set
	 */
	public void setWorkPlane(int workPlane) {
		this.workPlane = workPlane;
	}

	/**
	 * Its returns a 3d worldPoint.
	 * @return an IPoint3d
	 */
	public IPoint3d getSpacePoint() {
		IPoint3d wP3d = null;
		Point2D p2d = this.getWorldPoint();

		switch (this.getWorkPlane()) {
		case 1: // work plane = XY / Z = constant
			wP3d = new IPoint3d(p2d.getX(), p2d.getY(), this.fixedCoord);
			break;
		case 2: // work plane = XZ / Y = constant
			wP3d = new IPoint3d(p2d.getX(), this.fixedCoord, p2d.getY());
			break;
		case 3: // work plane = YZ / X = constant
			wP3d = new IPoint3d(this.fixedCoord, p2d.getY(), -1 * p2d.getX());
			break;
		default:
			break;
		}

		return wP3d;
	}

}
