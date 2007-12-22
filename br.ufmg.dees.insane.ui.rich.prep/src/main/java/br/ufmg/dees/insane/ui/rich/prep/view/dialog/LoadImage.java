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
package br.ufmg.dees.insane.ui.rich.prep.view.dialog;

import java.awt.Canvas;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.MediaTracker;
import java.awt.Toolkit;
import java.net.URL;
import java.net.URLClassLoader;

/**
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 11/04/2007
 */
public class LoadImage extends Canvas {

	private static final long	serialVersionUID	= 1L;
	private Image				image;
	private int					width, height;

// ****************************************************************************

	/**
	 * Default constructor.
	 * @param imgNome The name of the image.
	 */
	public LoadImage(String imgNome) {
		URLClassLoader urlLoader = (URLClassLoader) this.getClass().getClassLoader();
		URL fileLoc = urlLoader.findResource("br/ufmg/dees/insane/images/" + imgNome);
		image = Toolkit.getDefaultToolkit().getImage(fileLoc);

		MediaTracker traker = new MediaTracker(this);
		traker.addImage(image, 0);
		try {
			traker.waitForID(0);
		} catch (Exception e) {
			e.printStackTrace();
		}

		width = image.getWidth(this);
		height = image.getHeight(this);
		setSize(width, height);
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void paint(Graphics g) {
		g.drawImage(image, 0, 0, width, height, this);
	}

// ****************************************************************************
}
