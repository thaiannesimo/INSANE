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

package br.ufmg.dees.insane.model.mfreeModel.weight;

import junit.framework.TestCase;
import br.ufmg.dees.insane.model.mfreeModel.influenceDomain.Brick;
import br.ufmg.dees.insane.model.mfreeModel.influenceDomain.Circle;
import br.ufmg.dees.insane.model.mfreeModel.influenceDomain.InfluenceDomain;
import br.ufmg.dees.insane.model.mfreeModel.influenceDomain.Rectangle;
import br.ufmg.dees.insane.model.mfreeModel.influenceDomain.Sphere;
import br.ufmg.dees.insane.model.mfreeModel.node.MfreeNode;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/** 
 * Unit test for class InfluenceDomain.
 * @author Ramon Silva, Roque Pitangueira
 * @since April 2008, last modified September 2009
 **/

public class InfluenceDomainTest extends TestCase {
    
    /** {@inheritDoc} */    
    @Override
	protected void setUp() throws Exception {
		super.setUp();
	}


	/** 
	 * Unit test for class isInside::Rectangle.
	 **/
	public final void testIsInsideRectangle() {
		MfreeNode node;							// a node
		IPoint3d coord;							// node Cartesian coordinates
		InfluenceDomain id;						// influence domain
		
		System.out.println("Test isInside (Rectangle)");

		node = new MfreeNode();
		node.setLabel("1");
		node.setPoint(new IPoint3d(0.0, 0.0, 0.0));
		id = new Rectangle(1.0, 1.0);
		node.setInfluenceDomain(id);
		
		// test inside
		coord = new IPoint3d(0.5, 0.5, 0.0);
		assertEquals("** Error: it should be inside ***", true, node.isInside(coord));

		// test outside
		coord.setX(1.5);
		coord.setY(1.5);
		assertEquals("** Error: it should be outside ***", false, node.isInside(coord));

		// test inline
		coord.setX(1.0);
		coord.setY(1.0);
		assertEquals("** Error: it should be inside ***", true, node.isInside(coord));
	}
	
	/** 
	 * Unit test for class isInside::Brick.
	 **/
	public final void testIsInsideBrick() {
		MfreeNode node;							// a node
		IPoint3d coord;							// node Cartesian coordinates
		InfluenceDomain id;						// influence domain
		
		System.out.println("Test isInside (Brick)");

		node = new MfreeNode();
		node.setLabel("1");
		node.setPoint(new IPoint3d(0.0, 0.0, 0.0));
		id = new Brick(1.0, 1.0, 1.0);
		node.setInfluenceDomain(id);
		
		// test inside
		coord = new IPoint3d(0.5, 0.5, 0.5);
		assertEquals("** Error: it should be inside ***", true, node.isInside(coord));

		// test outside
		coord.setX(1.5);
		coord.setY(1.5);
		coord.setZ(1.5);
		assertEquals("** Error: it should be outside ***", false, node.isInside(coord));

	}
	
	/** 
	 * Unit test for class isInside::Circle.
	 **/
	public final void testIsInsideCircle() {
		MfreeNode node;							// a node
		IPoint3d coord;							// node Cartesian coordinates
		InfluenceDomain id;						// influence domain
		
		System.out.println("Test isInside (Circle)");

		node = new MfreeNode();
		node.setLabel("1");
		node.setPoint(new IPoint3d(0.0, 0.0, 0.0));
		id = new Circle(1.0);
		node.setInfluenceDomain(id);
		
		// test inside
		coord = new IPoint3d(0.5, 0.5, 0.0);
		assertEquals("** Error: it should be inside ***", true, node.isInside(coord));

		// test outside
		coord.setX(1.5);
		coord.setY(1.5);
		assertEquals("** Error: it should be outside ***", false, node.isInside(coord));

		// test on perimeter
		double a = Math.sqrt(2.0) / 2.0;
		coord.setX(a);
		coord.setY(a);
		assertEquals("** Error: it should be inside ***", true, node.isInside(coord));
	}
	
	/** 
	 * Unit test for class isInside::Sphere.
	 **/
	public final void testIsInsideSphere() {
		MfreeNode node;							// a node
		IPoint3d coord;							// node Cartesian coordinates
		InfluenceDomain id;						// influence domain
		
		System.out.println("Test isInside (Sphere)");

		node = new MfreeNode();
		node.setLabel("1");
		node.setPoint(new IPoint3d(0.0, 0.0, 0.0));
		id = new Sphere(1.0);
		node.setInfluenceDomain(id);
		
		// test inside
		coord = new IPoint3d(0.5, 0.5, 0.5);
		assertEquals("** Error: it should be inside ***", true, node.isInside(coord));

		// test outside
		coord.setX(1.5);
		coord.setY(1.5);
		coord.setZ(1.5);
		assertEquals("** Error: it should be outside ***", false, node.isInside(coord));

		// test on surface
		double a = Math.sqrt(2.0) / 2.0;
		coord.setX(a);
		coord.setY(a);
		coord.setZ(0.0);
		assertEquals("** Error: it should be inside ***", true, node.isInside(coord));
	}
}
