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

package br.ufmg.dees.insane.util.geometricProperties;

import java.util.ArrayList;

import junit.framework.TestCase;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.IVolume;

/** A class representing DomainDiscretizedGeometricPropertiesTest
* @author CENOURA!!!
* @since 18/02/2005
*/
public class DomainDiscretizedGeometricPropertiesTest extends TestCase {
	
	DomainDiscretizedGeometricProperties gps;
	ArrayList<IGeometricPoint> list;
	IVolume volume1;
	IVolume volume2;
	IPoint3d p1;
	IPoint3d p2;
	IPoint3d p3;
	IPoint3d p4;
	IPoint3d p5;
	IPoint3d p6;
	IPoint3d p7;
	IPoint3d p8;
	IPoint3d p9;
	IPoint3d p10;
	IPoint3d p11;
	IPoint3d p12;
	IPoint3d p13;
	IPoint3d p14;
	IPoint3d p15;
	IPoint3d p16;
	IPoint3d p17;
	IPoint3d p18;
	IPoint3d p19;
	IPoint3d p20;
	IPoint3d p21;
	IPoint3d p22;
	IPoint3d p23;
	IPoint3d p24;
	IPoint3d p25;
	IPoint3d p26;
	IPoint3d p27;
	IPoint3d p28;
	IPoint3d p29;
	IPoint3d p30;
	IPoint3d p31;
	IPoint3d p32;
	IPoint3d p33;
	IPoint3d p34;
	IPoint3d p35;
	IPoint3d p36;
	IPoint3d p37;
	IPoint3d p38;
	IPoint3d p39;
	IPoint3d p40;
	IPoint3d p41;
	IPoint3d p42;
	IPoint3d p43;
	IPoint3d p44;
	IPoint3d p45;
	IPoint3d p46;
	IPoint3d p47;
	IPoint3d p48;
	IPoint3d p49;
	IPoint3d p50;
	IPoint3d p51;
	IPoint3d p52;
	IPoint3d p53;
	IPoint3d p54;
	IPoint3d p55;
	IPoint3d p56;
	IPoint3d p57;
	IPoint3d p58;
	IPoint3d p59;
	IPoint3d p60;
	IGeometricPoint gp1;
	IGeometricPoint gp2;
	IGeometricPoint gp3;
	IGeometricPoint gp4;
	IGeometricPoint gp5;
	IGeometricPoint gp6;
	IGeometricPoint gp7;
	IGeometricPoint gp8;
	IGeometricPoint gp9;
	IGeometricPoint gp10;
	IGeometricPoint gp11;
	IGeometricPoint gp12;
	IGeometricPoint gp13;
	IGeometricPoint gp14;
	IGeometricPoint gp15;
	IGeometricPoint gp16;
	IGeometricPoint gp17;
	IGeometricPoint gp18;
	IGeometricPoint gp19;
	IGeometricPoint gp20;
	IGeometricPoint gp21;
	IGeometricPoint gp22;
	IGeometricPoint gp23;
	IGeometricPoint gp24;
	IGeometricPoint gp25;
	IGeometricPoint gp26;
	IGeometricPoint gp27;
	IGeometricPoint gp28;
	IGeometricPoint gp29;
	IGeometricPoint gp30;
	IGeometricPoint gp31;
	IGeometricPoint gp32;
	IGeometricPoint gp33;
	IGeometricPoint gp34;
	IGeometricPoint gp35;
	IGeometricPoint gp36;
	IGeometricPoint gp37;
	IGeometricPoint gp38;
	IGeometricPoint gp39;
	IGeometricPoint gp40;
	IGeometricPoint gp41;
	IGeometricPoint gp42;
	IGeometricPoint gp43;
	IGeometricPoint gp44;
	IGeometricPoint gp45;
	IGeometricPoint gp46;
	IGeometricPoint gp47;
	IGeometricPoint gp48;
	IGeometricPoint gp49;
	IGeometricPoint gp50;
	IGeometricPoint gp51;
	IGeometricPoint gp52;
	IGeometricPoint gp53;
	IGeometricPoint gp54;
	IGeometricPoint gp55;
	IGeometricPoint gp56;
	IGeometricPoint gp57;
	IGeometricPoint gp58;
	IGeometricPoint gp59;
	IGeometricPoint gp60;
	
	DomainDiscretizedGeometricProperties gps2;
	ArrayList<IGeometricPoint> list2;
	IVolume volume3;
	IVolume volume4;
	IPoint3d pt1;
	IPoint3d pt2;
	IPoint3d pt3;
	IPoint3d pt4;
	IPoint3d pt5;
	IPoint3d pt6;
	IPoint3d pt7;
	IPoint3d pt8;
	IGeometricPoint gpt1;
	IGeometricPoint gpt2;
	IGeometricPoint gpt3;
	IGeometricPoint gpt4;
	IGeometricPoint gpt5;
	IGeometricPoint gpt6;
	IGeometricPoint gpt7;
	IGeometricPoint gpt8;

	protected void setUp() throws Exception {
		volume1 = new IVolume(1,1,1);
		volume2 = new IVolume(1,1,15);
		p1 = new IPoint3d(0, 14.5, 7.5);
		p2 = new IPoint3d(0, 13.5, 14.5);
		p3 = new IPoint3d(0, 13.5, -14.5);
		p4 = new IPoint3d(0, 12.5, 14.5);
		p5 = new IPoint3d(0, 12.5, -14.5);
		p6 = new IPoint3d(0, 11.5, 14.5);
		p7 = new IPoint3d(0, 11.5, -14.5);
		p8 = new IPoint3d(0, 10.5, 14.5);
		p9 = new IPoint3d(0, 10.5, -14.5);
		p10 = new IPoint3d(0, 9.5, 14.5);
		p11 = new IPoint3d(0, 9.5, -14.5);
		p12 = new IPoint3d(0, 8.5, 14.5);
		p13 = new IPoint3d(0, 8.5, -14.5);
		p14 = new IPoint3d(0, 7.5, 14.5);
		p15 = new IPoint3d(0, 7.5, -14.5);
		p16 = new IPoint3d(0, 6.5, 14.5);
		p17 = new IPoint3d(0, 6.5, -14.5);
		p18 = new IPoint3d(0, 5.5, 14.5);
		p19 = new IPoint3d(0, 5.5, -14.5);
		p20 = new IPoint3d(0, 4.5, 14.5);
		p21 = new IPoint3d(0, 4.5, -14.5);
		p22 = new IPoint3d(0, 3.5, 14.5);
		p23 = new IPoint3d(0, 3.5, -14.5);
		p24 = new IPoint3d(0, 2.5, 14.5);
		p25 = new IPoint3d(0, 2.5, -14.5);
		p26 = new IPoint3d(0, 1.5, 14.5);
		p27 = new IPoint3d(0, 1.5, -14.5);
		p28 = new IPoint3d(0, 0.5, 14.5);
		p29 = new IPoint3d(0, 0.5, -14.5);
		p30 = new IPoint3d(0, -13.5, 14.5);
		p31 = new IPoint3d(0, -13.5, -14.5);
		p32 = new IPoint3d(0, -12.5, 14.5);
		p33 = new IPoint3d(0, -12.5, -14.5);
		p34 = new IPoint3d(0, -11.5, 14.5);
		p35 = new IPoint3d(0, -11.5, -14.5);
		p36 = new IPoint3d(0, -10.5, 14.5);
		p37 = new IPoint3d(0, -10.5, -14.5);
		p38 = new IPoint3d(0, -9.5, 14.5);
		p39 = new IPoint3d(0, -9.5, -14.5);
		p40 = new IPoint3d(0, -8.5, 14.5);
		p41 = new IPoint3d(0, -8.5, -14.5);
		p42 = new IPoint3d(0, -7.5, 14.5);
		p43 = new IPoint3d(0, -7.5, -14.5);
		p44 = new IPoint3d(0, -6.5, 14.5);
		p45 = new IPoint3d(0, -6.5, -14.5);
		p46 = new IPoint3d(0, -5.5, 14.5);
		p47 = new IPoint3d(0, -5.5, -14.5);
		p48 = new IPoint3d(0, -4.5, 14.5);
		p49 = new IPoint3d(0, -4.5, -14.5);
		p50 = new IPoint3d(0, -3.5, 14.5);
		p51 = new IPoint3d(0, -3.5, -14.5);
		p52 = new IPoint3d(0, -2.5, 14.5);
		p53 = new IPoint3d(0, -2.5, -14.5);
		p54 = new IPoint3d(0, -1.5, 14.5);
		p55 = new IPoint3d(0, -1.5, -14.5);
		p56 = new IPoint3d(0, -0.5, 14.5);
		p57 = new IPoint3d(0, -0.5, -14.5);
		p58 = new IPoint3d(0, -14.5, 7.5);
		p59 = new IPoint3d(0, -14.5, -7.5);
		p60 = new IPoint3d(0, 14.5, -7.5);
		gp1 = new IGeometricPoint(p1, volume2);
		gp2 = new IGeometricPoint(p2, volume1);
		gp3 = new IGeometricPoint(p3, volume1);
		gp4 = new IGeometricPoint(p4, volume1);
		gp5 = new IGeometricPoint(p5, volume1);
		gp6 = new IGeometricPoint(p6, volume1);
		gp7 = new IGeometricPoint(p7, volume1);
		gp8 = new IGeometricPoint(p8, volume1);
		gp9 = new IGeometricPoint(p9, volume1);
		gp10 = new IGeometricPoint(p10, volume1);
		gp11 = new IGeometricPoint(p11, volume1);
		gp12 = new IGeometricPoint(p12, volume1);
		gp13 = new IGeometricPoint(p13, volume1);
		gp14 = new IGeometricPoint(p14, volume1);
		gp15 = new IGeometricPoint(p15, volume1);
		gp16 = new IGeometricPoint(p16, volume1);
		gp17 = new IGeometricPoint(p17, volume1);
		gp18 = new IGeometricPoint(p18, volume1);
		gp19 = new IGeometricPoint(p19, volume1);
		gp20 = new IGeometricPoint(p20, volume1);
		gp21 = new IGeometricPoint(p21, volume1);
		gp22 = new IGeometricPoint(p22, volume1);
		gp23 = new IGeometricPoint(p23, volume1);
		gp24 = new IGeometricPoint(p24, volume1);
		gp25 = new IGeometricPoint(p25, volume1);
		gp26 = new IGeometricPoint(p26, volume1);
		gp27 = new IGeometricPoint(p27, volume1);
		gp28 = new IGeometricPoint(p28, volume1);
		gp29 = new IGeometricPoint(p29, volume1);
		gp30 = new IGeometricPoint(p30, volume1);
		gp31 = new IGeometricPoint(p31, volume1);
		gp32 = new IGeometricPoint(p32, volume1);
		gp33 = new IGeometricPoint(p33, volume1);
		gp34 = new IGeometricPoint(p34, volume1);
		gp35 = new IGeometricPoint(p35, volume1);
		gp36 = new IGeometricPoint(p36, volume1);
		gp37 = new IGeometricPoint(p37, volume1);
		gp38 = new IGeometricPoint(p38, volume1);
		gp39 = new IGeometricPoint(p39, volume1);
		gp40 = new IGeometricPoint(p40, volume1);
		gp41 = new IGeometricPoint(p41, volume1);
		gp42 = new IGeometricPoint(p42, volume1);
		gp43 = new IGeometricPoint(p43, volume1);
		gp44 = new IGeometricPoint(p44, volume1);
		gp45 = new IGeometricPoint(p45, volume1);
		gp46 = new IGeometricPoint(p46, volume1);
		gp47 = new IGeometricPoint(p47, volume1);
		gp48 = new IGeometricPoint(p48, volume1);
		gp49 = new IGeometricPoint(p49, volume1);
		gp50 = new IGeometricPoint(p50, volume1);
		gp51 = new IGeometricPoint(p51, volume1);
		gp52 = new IGeometricPoint(p52, volume1);
		gp53 = new IGeometricPoint(p53, volume1);
		gp54 = new IGeometricPoint(p54, volume1);
		gp55 = new IGeometricPoint(p55, volume1);
		gp56 = new IGeometricPoint(p56, volume1);
		gp57 = new IGeometricPoint(p57, volume1);
		gp58 = new IGeometricPoint(p58, volume2);
		gp59 = new IGeometricPoint(p59, volume2);
		gp60 = new IGeometricPoint(p60, volume2);
		list = new ArrayList<IGeometricPoint>();
		list.add(gp1);
		list.add(gp2);
		list.add(gp3);
		list.add(gp4);
		list.add(gp5);
		list.add(gp6);
		list.add(gp7);
		list.add(gp8);
		list.add(gp9);
		list.add(gp10);
		list.add(gp11);
		list.add(gp12);
		list.add(gp13);
		list.add(gp14);
		list.add(gp15);
		list.add(gp16);
		list.add(gp17);
		list.add(gp18);
		list.add(gp19);
		list.add(gp20);
		list.add(gp21);
		list.add(gp22);
		list.add(gp23);
		list.add(gp24);
		list.add(gp25);
		list.add(gp26);
		list.add(gp27);
		list.add(gp28);
		list.add(gp29);
		list.add(gp30);
		list.add(gp31);
		list.add(gp32);
		list.add(gp33);
		list.add(gp34);
		list.add(gp35);
		list.add(gp36);
		list.add(gp37);
		list.add(gp38);
		list.add(gp39);
		list.add(gp40);
		list.add(gp41);
		list.add(gp42);
		list.add(gp43);
		list.add(gp44);
		list.add(gp45);
		list.add(gp46);
		list.add(gp47);
		list.add(gp48);
		list.add(gp49);
		list.add(gp50);
		list.add(gp51);
		list.add(gp52);
		list.add(gp53);
		list.add(gp54);
		list.add(gp55);
		list.add(gp56);
		list.add(gp57);
		list.add(gp58);
		list.add(gp59);
		list.add(gp60);
		gps = new DomainDiscretizedGeometricProperties();
		gps.setGeomPoints(list);
		
		volume3 = new IVolume(1,1,14);
		volume4 = new IVolume(1,1,15);
		pt1 = new IPoint3d(0, 14.5, 7.5);
		pt2 = new IPoint3d(0, 14.5, -7.5);
		pt3 = new IPoint3d(0, 7, -14.5);
		pt4 = new IPoint3d(0, 7, 14.5);
		pt5 = new IPoint3d(0, -7, -14.5);
		pt6 = new IPoint3d(0, -7, 14.5);
		pt7 = new IPoint3d(0, -14.5, 7.5);
		pt8 = new IPoint3d(0, -14.5, -7.5);
		gpt1 = new IGeometricPoint(pt1, volume4);
		gpt2 = new IGeometricPoint(pt2, volume4);
		gpt3 = new IGeometricPoint(pt3, volume3);
		gpt4 = new IGeometricPoint(pt4, volume3);
		gpt5 = new IGeometricPoint(pt5, volume3);
		gpt6 = new IGeometricPoint(pt6, volume3);
		gpt7 = new IGeometricPoint(pt7, volume4);
		gpt8 = new IGeometricPoint(pt8, volume4);
		list2 = new ArrayList<IGeometricPoint>();
		list2.add(gpt1);
		list2.add(gpt2);
		list2.add(gpt3);
		list2.add(gpt4);
		list2.add(gpt5);
		list2.add(gpt6);
		list2.add(gpt7);
		list2.add(gpt8);
		gps2 = new DomainDiscretizedGeometricProperties();
		gps.setGeomPoints(list2);
	}

	/*
	 * Test method for 'br.ufmg.dees.insane.util.GeometricProperties.getArea()'
	 */
	public void testGetArea() {
		assertEquals("error", 116.0, gps.getArea(),0.0001);
	}
	
//	public void testGetArea2() {
//		assertEquals("error", 116.0, gps2.getArea(),0.0001);
//	}

	/*
	 * Test method for 'br.ufmg.dees.insane.util.GeometricProperties.getInertiaY()'
	 */
//	public void testGetInertiaY() {
//		assertEquals("error", 16259.0, gps.getInertiaY(),0.0001);
//	}
//	
//	public void testGetInertiaY2() {
//		assertEquals("error", 16259.0, gps2.getInertiaY(),0.0001);
//	}

	/*
	 * Test method for 'br.ufmg.dees.insane.util.GeometricProperties.getInertiaZ()'
	 */
	
//	public void testGetInertiaZ() {
//		assertEquals("error", 16269.0, gps.getInertiaZ(),0.0001);
//	}
	
//	public void testGetInertiaZ2() {
//		assertEquals("error", 16259.0, gps2.getInertiaZ(),0.0001);
//	}

	/*
	 * Test method for 'br.ufmg.dees.insane.util.GeometricProperties.getInertiaPolar()'
	 */
	public void testGetInertiaPolar() {

	}

	/*
	 * Test method for 'br.ufmg.dees.insane.util.GeometricProperties.getThickness()'
	 */
	public void testGetThickness() {

	}

}
