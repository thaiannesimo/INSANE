<?xml version="1.0" encoding="ISO-8859-1"?>
<xsl:stylesheet xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
	version="1.0">
	<xsl:output method="html" indent="yes" />

	<!-- ************************* Main Module *************************  -->
	<xsl:template match="/">
		<div id="contentText">
			<h1>Insane Web Report</h1>
			<div id="model">
				<xsl:apply-templates select="Insane/Model" />
			</div>
			<p />
			<div id="loadingList">
				<xsl:apply-templates select="Insane/LoadingList" />
			</div>
			<p />
			<div id="solution">
				<xsl:apply-templates select="Insane/Solution" />
			</div>
			<p />
			<div id="loadCombinations">
				<xsl:apply-templates select="Insane/LoadCombinations" />
			</div>
		</div>
	</xsl:template>

	<!-- *********************************************************************** -->
	<!-- ************************* Solution Template *************************** -->
	<xsl:template match="Insane/Solution">
		<h2>SOLUTION</h2>
		<xsl:if test="count(child::*)=0">
			<b>
				SOLUTION CLASS: </b>
				<xsl:value-of select="@class" />
		</xsl:if>
		<xsl:if test="count(child::*)&gt;0">
			<table border="1">
				<thead>
					<tr>
						<td colspan="2"><b>
							SOLUTION: <xsl:value-of select="@class" />
							</b>
						</td>
					</tr>
				</thead>
				<xsl:for-each select="child::*">
				<xsl:if test="not(name()='Step') and not(name()='IterativeStrategyList')">
					<tr>
						<xsl:call-template name="SimpleChildTd" />
					</tr>
				</xsl:if>
				</xsl:for-each>
		</table>
		<xsl:variable name="totalStep">
				<xsl:value-of select="count(child::Step)" />
			</xsl:variable>
			<!-- Since there is not a StepList element, handle Steps here -->
			<xsl:if test="count(child::Step)&gt;0">
				<h3>STEP LIST</h3>
				<b>Number of Steps: </b>  <xsl:value-of select="$totalStep" />
			</xsl:if>
			<xsl:for-each select="child::*">
				<xsl:choose>
					<xsl:when test="name()='Step'">
						<xsl:call-template name="Step">
							<xsl:with-param name="total">
								<xsl:value-of select="$totalStep" />
							</xsl:with-param>
						</xsl:call-template>
					</xsl:when>
					<xsl:when test="name()='IterativeStrategyList'">
						<xsl:call-template name="IterativeStrategyList" />
					</xsl:when>
				</xsl:choose>
			</xsl:for-each>
		</xsl:if>
	</xsl:template>
	
	<!-- Step Template -->
	<xsl:template name="Step">
		<xsl:param name="totalS" />
		<table border="1">
			<thead>
				<tr>
					<td colspan="2"><b>
						STEP
						<xsl:if test="$totalS&gt;1">
							<xsl:number />
						</xsl:if>: <xsl:value-of select="@class" />
						</b>
					</td>
				</tr>
			</thead>
			<xsl:for-each select="child::*">
				<tr>
					<xsl:call-template name="SimpleChildTd" />
				</tr>
			</xsl:for-each>
		</table>		
	</xsl:template>
	
	<!-- IterativeStrategyList Template -->
	<xsl:template name="IterativeStrategyList">
		<h3>ITERATIVE STRATEGY LIST</h3>
			<xsl:variable name="totalChild">
					<xsl:value-of select="count(child::*)" />
				</xsl:variable>	
			<b>Number of Iterative Strategies: </b>  <xsl:value-of select="$totalChild" /><p/>
			<xsl:for-each select="child::*">
				<xsl:call-template name="IterativeStrategy">
					<xsl:with-param name="total">
						<xsl:value-of select="$totalChild"/>  						
					</xsl:with-param>
				</xsl:call-template>
				<xsl:if test="not (position()=last())">
               <br/>	
          </xsl:if> 				 
			</xsl:for-each>
	</xsl:template>
	
	<!-- IterativeStrategy Template -->
	<xsl:template name="IterativeStrategy">
	 <xsl:param name="total"/>  
	 <table border="1">
			<thead>
				<tr>
					<td colspan="2"><b>
						ITERATIVE STRATEGY
						<xsl:if test="$total&gt;1">
							<xsl:number />
						</xsl:if>: <xsl:value-of select="@class" />
						</b>
					</td>
				</tr>
			</thead>
			<tr><td>LoadFactor</td><td><xsl:value-of select="@LoadFactor" /> </td></tr>
			<xsl:for-each select="child::*">
				<tr>
					<xsl:call-template name="SimpleChildTd" />
				</tr>
			</xsl:for-each>
		</table>	
	</xsl:template>
	
	<!-- *********************************************************************** -->
	<!--  ************************** Model Template  *************************** -->
	<xsl:template match="Insane/Model">
		<h2>MODEL</h2>
		<table border="1">
				<thead>
					<tr>
						<td colspan="2"><b>
							MODEL CLASS: <xsl:value-of select="@class" />
							</b>
						</td>
					</tr>
				</thead>
				<xsl:for-each select="child::*">
					<xsl:if test="not(name()='MaterialList') and not(name()='DegenerationList') and not(name()='NodeList') and not(name()='ElementList')">
						<tr>
							<xsl:call-template name="SimpleChildTd" />
						</tr>
					</xsl:if>
				</xsl:for-each>
		</table>
		<xsl:for-each select="child::*">
			<xsl:choose>
				<xsl:when test="name()='MaterialList'">
					<xsl:call-template name="MaterialList" />
				</xsl:when>
				<xsl:when test="name()='DegenerationList'">
					<xsl:call-template name="DegenerationList" />
				</xsl:when>
				<xsl:when test="name()='NodeList'">
					<xsl:call-template name="NodeList" />
				</xsl:when>
				<xsl:when test="name()='ElementList'">
					<xsl:call-template name="ElementList" />
				</xsl:when>
			</xsl:choose>
		</xsl:for-each>
	</xsl:template>

	<!-- MaterialList Template -->
	<xsl:template name="MaterialList">
	<h3>MATERIAL LIST</h3>
			<xsl:variable name="totalMat">
				<xsl:value-of select="count(child::*)" />
			</xsl:variable>
			<b>Number of Materials: </b>  <xsl:value-of select="$totalMat" /><p/>
			<xsl:for-each select="child::*">
				<xsl:call-template name="Material">
					<xsl:with-param name="total">
						<xsl:value-of select="$totalMat" />
					</xsl:with-param>
				</xsl:call-template>
				<xsl:if test="not (position()=last())">
					<br />
				</xsl:if>
			</xsl:for-each>
	</xsl:template>
	
	<!-- Material Template -->
	<xsl:template name="Material">
		<xsl:param name="total" />
		<table border="1">
			<thead>
				<tr>
					<td colspan="2"><b>
						MATERIAL
						<xsl:if test="$total&gt;1">
							<xsl:number />
						</xsl:if>: <xsl:value-of select="@label" />
						</b>
					</td>
				</tr>
			</thead>
			<tr>
				<td>Class</td>
				<td>
					<xsl:value-of select="@class" />
				</td>
			</tr>
			<xsl:for-each select="child::*">
				<tr>
					<xsl:call-template name="SimpleChildTd" />
				</tr>
			</xsl:for-each>
		</table>
	</xsl:template>

	<!-- DegenerationList Template -->
	<xsl:template name="DegenerationList">
	<h3>DEGENERATION LIST</h3>
			<xsl:variable name="totalDeg">
				<xsl:value-of select="count(child::*)" />
			</xsl:variable>
			<b>Number of Degenerations:</b>
			<xsl:value-of select="$totalDeg" />
			<xsl:for-each select="child::Degeneration">
				<xsl:call-template name="Degeneration">
					<xsl:with-param name="total">
						<xsl:value-of select="$totalDeg" />
					</xsl:with-param>
				</xsl:call-template>
				<xsl:if test="not (position()=last())">
					<br />
				</xsl:if>
			</xsl:for-each>
	</xsl:template>
	
	<!-- Degeneration Template -->
	<xsl:template name="Degeneration">
		<xsl:param name="total" />
		<table border="1">
			<thead>
				<tr>
					<td colspan="2"><b>
						DEGENERATION 
						<xsl:if test="$total&gt;1">
							<xsl:number />
						</xsl:if>: <xsl:value-of select="@label" />
						</b>
					</td>
				</tr>
			</thead>
			<tr>
				<td>Class</td>
				<td>
					<xsl:value-of select="@class"/> 
				</td>
			</tr>
			<xsl:for-each select="child::*">
			<xsl:variable name="totalDegP">
				<xsl:value-of select="count(child::DegenerationPoint)" />
			</xsl:variable>
			<xsl:variable name="totalGP">
				<xsl:value-of select="count(child::GeometricProperties)" />
			</xsl:variable>
			<tr>
			<xsl:choose>
				<xsl:when test="name()='DegenerationPoint'">
					<td colspan="2">
						<xsl:call-template name="DegenerationPoint">
							<xsl:with-param name="totalDP">
								<xsl:value-of select="$totalDegP" />
							</xsl:with-param>
						</xsl:call-template>
					</td>
				</xsl:when>
				<xsl:when test="name()='GeometricProperties'">
					<td colspan="2">
						<xsl:call-template name="GeometricProperties">
							<xsl:with-param name="totalGP">
								<xsl:value-of select="$totalGP" />
							</xsl:with-param>
						</xsl:call-template>
					</td>
				</xsl:when>
				<xsl:otherwise>
					<xsl:call-template name="SimpleChildTd" />
					<xsl:if test="not (position()=last())">
               <br/>	
          </xsl:if>
				</xsl:otherwise>
			</xsl:choose>
			</tr>
			</xsl:for-each>
		</table>
	</xsl:template>
	
	<!-- DegenerationPoint Template -->
	<xsl:template name="DegenerationPoint">
	<xsl:param name="totalDP" />
	<div id="degPointTable">
		<table border="1">
			<thead>
				<tr>
					<td colspan="2"><b>
						DegenerationPoint<xsl:if test="$totalDP&gt;1">
							   <xsl:number />
						</xsl:if> :  <xsl:value-of select="@label" />
						</b>
					</td>
				</tr>
			</thead>
			<xsl:for-each select="child::PointMaterial">
				<tr>
						<td>
						<xsl:value-of select="name()" />
					</td>
					<td>
						<xsl:call-template name="tableInvisible">
							<xsl:with-param name="txt">
								<xsl:value-of select="." />
							</xsl:with-param>
						</xsl:call-template>
					</td>
				</tr> 
			</xsl:for-each>
			<tr>
				<td>SectionCoord</td>
				<td>
					<xsl:call-template name="tableInvisible">
							<xsl:with-param name="txt">
								<xsl:value-of select="@SectionCoord" />
							</xsl:with-param>
						</xsl:call-template>
				</td>
			</tr>
			<xsl:for-each select="child::Area">
				<tr>
					<td>
						<xsl:value-of select="name()" />
					</td>
					<td>
						<xsl:call-template name="tableInvisible">
							<xsl:with-param name="txt">
								<xsl:value-of select="." />
							</xsl:with-param>
						</xsl:call-template>
					</td>
				</tr>
			</xsl:for-each>
		</table>
	</div>
	</xsl:template>
	
	<!-- GeometricProperties Template -->
	<xsl:template name="GeometricProperties">
	<xsl:param name="totalGP" />
	<div id="degPointTable">
		<table border="1">
			<thead>
				<tr>
					<td colspan="2"><b>
						GeometricProperties<xsl:if test="$totalGP&gt;1">
						   	<xsl:number />
						</xsl:if> 
						</b>
					</td>
				</tr>
			</thead>
			<xsl:for-each select="child::*">
				<tr>
					<xsl:call-template name="SimpleChildTd" />
				</tr>
			</xsl:for-each>
		</table>
	</div>
	</xsl:template>
	
	<!-- NodeList Template -->
	<xsl:template name="NodeList">
	<h3>NODE LIST</h3>
			<xsl:variable name="totalNodes">
				<xsl:value-of select="count(child::*)" />
			</xsl:variable>
			<b>Number of Nodes: </b><xsl:value-of select="$totalNodes" /><p/>
			<h4><b>NODE COORDINATES</b></h4>
			<table border="1" cellpadding="5">
			<thead>
				<tr><td><b>Node</b></td><td><b>X</b></td><td><b>Y</b></td><td><b>Z</b></td></tr>
			</thead>
				<xsl:for-each select="child::Node">
				<tr>
					<td><b><xsl:value-of select="@label" /></b></td>
					<xsl:call-template name="StrSplitTd">
						<xsl:with-param name="str">
								<xsl:value-of select="concat(normalize-space(Coord),' ')" />
							</xsl:with-param>
					</xsl:call-template>	
				</tr>
				</xsl:for-each>
			</table>				
			<xsl:if test="count(child::Node/NodeValues)&gt;0">
				<xsl:variable name="DOFLabels">
					<xsl:value-of select="Node/NodeValues/DOFLabels[1]" />
				</xsl:variable>
				<xsl:if
					test="count(child::Node/NodeValues/Restraints)&gt;0">
					<p />
					<h4><b>NODE RESTRAINTS</b></h4>
					<table border="1" cellpadding="5">
						<thead>
							<tr>
								<td>
									<b>Node</b>
								</td>
								<xsl:call-template name="StrSplitTd">
									<xsl:with-param name="str">
									<xsl:value-of select="concat(normalize-space($DOFLabels),' ')" />
									</xsl:with-param>
								</xsl:call-template>
							</tr>
						</thead>
						<xsl:for-each select="child::Node">
							<xsl:if	test="count(child::NodeValues/Restraints)&gt;0">
								<tr>
									<td><b><xsl:value-of select="@label" /></b></td>
									<xsl:call-template name="StrSplitTd">
										<xsl:with-param name="str">
										<xsl:value-of select="concat(normalize-space(NodeValues/Restraints),' ')" />
											</xsl:with-param>
									</xsl:call-template>	
								</tr>
							</xsl:if>
						</xsl:for-each>
					</table>
				</xsl:if><!-- end of Node/NodeValues/Restraints>0 -->
				<xsl:if
					test="count(child::Node/NodeValues/PreDisplacements)&gt;0">
					<p />
					<h4><b>NODE PREDISPLACEMENTS</b></h4>
					<table border="1" cellpadding="5">
						<thead>
							<tr>
								<td>
									<b>Node</b>
								</td>
								<xsl:call-template name="StrSplitTd">
									<xsl:with-param name="str">
									<xsl:value-of select="concat(normalize-space($DOFLabels),' ')" />
									</xsl:with-param>
								</xsl:call-template>
							</tr>
						</thead>
						<xsl:for-each select="child::Node">
							<xsl:if	test="count(child::NodeValues/PreDisplacements)&gt;0">
								<tr>
									<td><b><xsl:value-of select="@label" /></b></td>
									<xsl:call-template name="StrSplitTd">
										<xsl:with-param name="str">
										<xsl:value-of select="concat(normalize-space(NodeValues/PreDisplacements),' ')" />												
											</xsl:with-param>
									</xsl:call-template>	
								</tr>
							</xsl:if>
						</xsl:for-each>
					</table>
				</xsl:if><!-- end of Node/NodeValues/PreDisplacements>0 -->				
				<xsl:if
					test="count(child::Node/NodeValues/Coeficients)&gt;0">
					<p />
					<h4><b>NODE COEFICIENTS</b></h4>
					<table border="1" cellpadding="5">
						<thead>
							<tr>
								<td>
									<b>Node</b>
								</td>
								<xsl:call-template name="StrSplitTd">
									<xsl:with-param name="str">									
										<xsl:value-of select="concat(normalize-space($DOFLabels),' ')" />		
									</xsl:with-param>
								</xsl:call-template>
							</tr>
						</thead>
						<xsl:for-each select="child::Node">
							<xsl:if	test="count(child::NodeValues/Coeficients)&gt;0">
								<tr>
									<td><b><xsl:value-of select="@label" /></b></td>
									<xsl:call-template name="StrSplitTd">
										<xsl:with-param name="str">
										<xsl:value-of select="concat(normalize-space(NodeValues/Coeficients),' ')" />		
											</xsl:with-param>
									</xsl:call-template>	
								</tr>
							</xsl:if>
						</xsl:for-each>
					</table>
				</xsl:if><!-- end of Node/NodeValues/Coeficients>0 -->
				
			</xsl:if><!-- end of Node/NodeValues>0 -->
	</xsl:template>	<!-- end of NodeList -->
	
	<!-- ElementList Template -->
	<xsl:template name="ElementList">
	<h3>ELEMENT LIST</h3>
			<xsl:variable name="totalElem">
				<xsl:value-of select="count(child::Element)" />
			</xsl:variable>
			<b>Number of Elements: </b><xsl:value-of select="$totalElem" /><p/>
			<h4><b>ELEMENT GENERAL DATA </b></h4>
			<table border="1" cellpadding="3">
				<thead>
					<tr><td><b>Element</b></td> <td><b>Class</b></td> 
							<td><b>AnalysisModel</b></td> 
					</tr>
				</thead>
				<xsl:for-each select="child::Element">
					<tr>
						<td><xsl:value-of select="@label" /></td>
						<td><xsl:value-of select="@class" /></td>
						<td><xsl:value-of select="AnalysisModel" /></td>					
					</tr>
				</xsl:for-each>
			</table>
			<xsl:if	test="count(child::Element/ConstitutiveModel)&gt;0">
				<p/>
				<h4><b>ELEMENT CONSTITUTIVE MODEL </b></h4>
				<table border="1" cellpadding="2">
					<thead>
						<tr>
							<td><b>Element</b></td> <td><b>ConstitutiveModel</b></td>
						</tr>
					</thead>
					<xsl:for-each select="child::Element">
						<tr>
							<td><xsl:value-of select="@label" /></td>
							<td><xsl:value-of select="ConstitutiveModel" /></td>						
						</tr>
					</xsl:for-each>
				</table>
			</xsl:if>
			<p/><h4><b>ELEMENT INCIDENCE</b></h4>
			<table border="1" cellpadding="5">
				<thead>
					<tr><td><b>Element</b></td> <td><b>Incidence</b></td> </tr>
				</thead>
				<xsl:for-each select="child::Element">
					<tr>
						<td><xsl:value-of select="@label" /></td>						
						<td>
						<xsl:call-template name="tableInvisible">
							<xsl:with-param name="txt">
								<xsl:value-of select="Incidence" />
							</xsl:with-param>
						</xsl:call-template>
						</td>						
					</tr>
				</xsl:for-each>
			</table>
			<xsl:if	test="count(child::Element/IntegrationOrder)&gt;0">
				<p />
				<h4><b>ELEMENT INTEGRATION ORDER</b></h4>
				<table border="1" cellpadding="5">
					<thead>
						<tr>
							<td><b>Element</b></td><td><b>IntegrationOrder</b></td>
						</tr>
					</thead>
					<xsl:for-each	select="child::Element">
						<xsl:if	test="count(child::IntegrationOrder)&gt;0">
							<tr>
								<td><xsl:value-of select="@label" /></td>
								<td>
									<xsl:call-template
										name="tableInvisible">
										<xsl:with-param name="txt">
											<xsl:value-of
												select="IntegrationOrder" />
										</xsl:with-param>
									</xsl:call-template>
								</td>
							</tr>
						</xsl:if>
					</xsl:for-each>
				</table>
			</xsl:if><!-- end of Element/IntegrationOrder>0 -->
			
			<!-- ELEMENT DEGENERATIONS: Roque said not to display it -->		
			
	</xsl:template>	<!-- end of ElementList -->
	
	<!-- *********************************************************************** -->
	<!-- ************************* LoadingList Template *************************** -->
	<xsl:template match="LoadingList">
	<h2>LOADING LIST</h2>
			<xsl:variable name="totalLoad">
				<xsl:value-of select="count(child::Loading)" />
			</xsl:variable>
			<b>Number of Loadings: </b><xsl:value-of select="$totalLoad" /><p/>
			<xsl:for-each	select="child::Loading">
				<h3>LOADING: <xsl:value-of select="@label" /></h3>				
				<xsl:if	test="count(child::NodeLoad[node()])&gt;0">
					<xsl:variable name="totalNl">
						<xsl:value-of select="count(child::NodeLoad)" />
					</xsl:variable>
					<b>Number of Node Loads: </b><xsl:value-of select="$totalNl" /><p/>
					<xsl:variable name="DOFLabels">
						<xsl:value-of select="/Insane/Model/NodeList/Node/NodeValues/DOFLabels[1]" />
					</xsl:variable>
					<p />
					<h4><b>NODE LOADS</b></h4>
					<table border="1" cellpadding="5">
						<thead>
							<tr>
								<td><b>Node</b></td> 
								<xsl:call-template name="StrSplitTdTitles">
									<xsl:with-param name="str">
									<xsl:value-of select="concat(normalize-space($DOFLabels),' ')" />
										</xsl:with-param>
								</xsl:call-template>	
							</tr>
						</thead>
						<xsl:for-each	select="child::NodeLoad">
							<tr>
									<td><xsl:value-of select="@node" /></td>
									<xsl:call-template name="StrSplitTd">
									<xsl:with-param name="str">									
									<xsl:value-of select="concat(normalize-space(.),' ')" />
										</xsl:with-param>
								</xsl:call-template>	
								</tr>
						</xsl:for-each>
					</table>
				</xsl:if>
		</xsl:for-each>	
	</xsl:template><!-- end of LoadingList -->
	
	<!-- *********************************************************************** -->
	<!-- ************************* LoadCombinations Template *************************** -->
	<xsl:template match="LoadCombinations">
	<!-- each combination result is saved in a separated file - for each can be removed -->
	<xsl:for-each	select="child::LoadCombination">
				<h2>LOAD COMBINATION: <xsl:value-of select="@label" /></h2>				
				<xsl:if	test="count(child::LoadCase)&gt;0">
					<xsl:variable name="totalLC">
						<xsl:value-of select="count(child::LoadCase)" />
					</xsl:variable>
					<b>Number of Load Cases: </b><xsl:value-of select="$totalLC" /><p/>					
					<p />
					<h4><b>LOAD CASES</b></h4>
					<table border="1" cellpadding="5">
						<thead>
							<tr>
								<td><b>Load Case</b></td> <td><b>Factor</b></td> <td><b>Inc</b></td> <td><b>Loading</b></td>								
							</tr>
						</thead>
						<xsl:for-each	select="child::LoadCase">
							<tr>
									<td><xsl:number/> </td>
									<td><xsl:value-of select="@factor" /></td>
									<td><xsl:value-of select="@inc" /></td>
									<td><xsl:value-of select="@loading" /></td>
								</tr>
						</xsl:for-each>
					</table>
				</xsl:if>
		</xsl:for-each>	<!-- end of for-each	select="child::LoadCombination -->
		<!-- NODE results display  -->
		<h3> NODE RESULTS </h3>				
		<xsl:variable name="DOFLabels">
					<xsl:value-of select="/Insane/Model/NodeList/Node/NodeValues/DOFLabels[1]" />
				</xsl:variable>
		<xsl:if
					test="count(/Insane/Model/NodeList/Node/NodeValues/Displacements)&gt;0">
					<p />
					<h4><b>NODE DISPLACEMENTS</b></h4>
					<table border="1" cellpadding="5">
						<thead>
							<tr>
								<td>
									<b>Node</b>
								</td>
								<xsl:call-template name="StrSplitTd">
									<xsl:with-param name="str">
									<xsl:value-of select="concat(normalize-space($DOFLabels),' ')" />
									</xsl:with-param>
								</xsl:call-template>
							</tr>
						</thead>
						<xsl:for-each select="/Insane/Model/NodeList/Node">
							<tr>
								<td><b><xsl:value-of select="@label" /></b></td>
								<xsl:call-template name="StrSplitTd">
									<xsl:with-param name="str">
									<xsl:value-of select="concat(normalize-space(NodeValues/Displacements),' ')" />
										</xsl:with-param>
								</xsl:call-template>	
							</tr>
						</xsl:for-each>
					</table>
				</xsl:if><!-- end of Node/NodeValues/Displacements>0 -->
				<xsl:if
					test="count(/Insane/Model/NodeList/Node/NodeValues/Reactions)&gt;0">
					<p />
					<h4><b>NODE REACTIONS</b></h4>
					<table border="1" cellpadding="5">
						<thead>
							<tr>
								<td>
									<b>Node</b>
								</td>
								<xsl:call-template name="StrSplitTd">
									<xsl:with-param name="str">
									<xsl:value-of select="concat(normalize-space($DOFLabels),' ')" />
									</xsl:with-param>
								</xsl:call-template>
							</tr>
						</thead>
						<xsl:for-each select="/Insane/Model/NodeList/Node">
							<tr>
								<td><b><xsl:value-of select="@label" /></b></td>
								<xsl:call-template name="StrSplitTd">
									<xsl:with-param name="str">
									<xsl:value-of select="concat(normalize-space(NodeValues/Reactions),' ')" />
										</xsl:with-param>
								</xsl:call-template>	
							</tr>
						</xsl:for-each>
					</table>
				</xsl:if><!-- end of Node/NodeValues/Reactions>0 -->
				
				<!-- ELEMENT results display  -->
				<xsl:if	test="count(/Insane/Model/ElementList/Element/ElmDegenerationList/ElmDegeneration)&gt;0">				
				<h3> ELEMENT RESULTS </h3>
					<xsl:if	test="count(/Insane/Model/ElementList/Element/ElmDegenerationList/ElmDegeneration/IPCoord)&gt;0">				
					<p />
					<h4><b>IP COORD</b></h4>
					<table border="1" cellpadding="5">
						<thead>
							<tr>
								<td><b>Element</b></td> 
								<td><b>Degeneration</b></td> 
								<td><b>X</b></td> 
								<td><b>Y</b></td> 
								<td><b>Z</b></td> 
							</tr>
						</thead>
						<xsl:for-each	select="/Insane/Model/ElementList/Element/ElmDegenerationList/ElmDegeneration">
							<tr>
									<td><xsl:value-of select="../../@label" /></td>
									<td><xsl:value-of select="@label" /></td>
									<xsl:call-template name="StrSplitTd">
										<xsl:with-param name="str">
									<xsl:value-of select="concat(normalize-space(IPCoord),' ')" />
										</xsl:with-param>
									</xsl:call-template>
							</tr>
						</xsl:for-each>
					</table>
					</xsl:if>
					<p />
					<xsl:for-each	select="/Insane/Model/ElementList/Element">							
						<h4><b>ELEMENT <xsl:value-of select="@label" /> - GENERALIZED STRAINS</b></h4>
						<table border="1" cellpadding="5">
							<thead>
								<tr>
									<td><b>Degeneration</b></td> 
									<xsl:call-template name="StrSplitTd">
										<xsl:with-param name="str">
									<xsl:value-of select="concat(normalize-space(IntVarLabels),' ')" />
										</xsl:with-param>
									</xsl:call-template>
								</tr>
							</thead>
							<xsl:for-each	select="child::ElmDegenerationList/ElmDegeneration">
								<tr>
										<td><xsl:value-of select="@label" /></td>
										<xsl:call-template name="StrSplitTd">
											<xsl:with-param name="str">
												<xsl:value-of select="concat(normalize-space(GeneralizedStrains),' ')" />
											</xsl:with-param>
										</xsl:call-template>
								</tr>
							</xsl:for-each>
						</table>
						<xsl:if test="not (position()=last())">
	               <br/>	
	          </xsl:if>
					</xsl:for-each><!-- end of for-each	ElementList/Element"> -->
					<p />
					<xsl:for-each	select="/Insane/Model/ElementList/Element">							
						<h4><b>ELEMENT <xsl:value-of select="@label" /> - GENERALIZED STRESSES</b></h4>
						<table border="1" cellpadding="5">
							<thead>
								<tr>
									<td><b>Degeneration</b></td> 
									<xsl:call-template name="StrSplitTd">
										<xsl:with-param name="str">
												<xsl:value-of select="concat(normalize-space(DualIntVarLabels),' ')" />
										</xsl:with-param>
									</xsl:call-template>
								</tr>
							</thead>
							<xsl:for-each	select="child::ElmDegenerationList/ElmDegeneration">
								<tr>
										<td><xsl:value-of select="@label" /></td>
										<xsl:call-template name="StrSplitTd">
											<xsl:with-param name="str">
												<xsl:value-of select="concat(normalize-space(GeneralizedStresses),' ')" />
											</xsl:with-param>
										</xsl:call-template>
								</tr>
							</xsl:for-each>
						</table>
						<xsl:if test="not (position()=last())">
	               <br/>	
	          </xsl:if>
					</xsl:for-each><!-- end of for-each	ElementList/Element"> -->
					<xsl:if	test="count(/Insane/Model/ElementList/Element/ElmDegenerationList/ElmDegeneration/SectionPoint)&gt;0">				
					<p />
					<xsl:for-each	select="/Insane/Model/ElementList/Element/ElmDegenerationList/ElmDegeneration">							
						<h4><b>ELEMENT <xsl:value-of select="../../@label" /> ( Degeneration: <xsl:value-of select="@label" /> )
						- SECTION POINTS STRAINS</b></h4>
						<table border="1" cellpadding="5">
							<thead>
								<tr>
									<td><b>Section Point</b></td> 
									<xsl:call-template name="StrSplitTd">
										<xsl:with-param name="str">
											<xsl:value-of
												select="concat(normalize-space(MPIntVarLabels),' ')" />
										</xsl:with-param>
									</xsl:call-template>
								</tr>
							</thead>
							<xsl:for-each	select="child::SectionPoint">
								<tr>
										<td><xsl:value-of select="@label" /></td>
										<xsl:call-template name="StrSplitTd">
											<xsl:with-param name="str">
												<xsl:value-of select="Strains" />
											</xsl:with-param>
										</xsl:call-template>
								</tr>
							</xsl:for-each>
						</table>
						<xsl:if test="not (position()=last())">
	               <br/>	
	          </xsl:if>
					</xsl:for-each><!-- end of for-each	ElementList/Element"> -->
					<p />
					<xsl:for-each	select="/Insane/Model/ElementList/Element/ElmDegenerationList/ElmDegeneration">							
						<h4><b>ELEMENT <xsl:value-of select="../../@label" /> 
						( Degeneration: <xsl:value-of select="@label" /> ) - SECTION POINTS STRESSES</b></h4>
						<table border="1" cellpadding="5">
							<thead>
								<tr>
									<td><b>Section Point</b></td> 
									<xsl:call-template name="StrSplitTd">
										<xsl:with-param name="str">
											<xsl:value-of
												select="concat(normalize-space(MPDualIntVarLabels),' ')" />
										</xsl:with-param>
									</xsl:call-template>
								</tr>
							</thead>
							<xsl:for-each	select="child::SectionPoint">
								<tr>
										<td><xsl:value-of select="@label" /></td>
										<xsl:call-template name="StrSplitTd">
											<xsl:with-param name="str">
												<xsl:value-of select="concat(normalize-space(Stresses),' ')" />
											</xsl:with-param>
										</xsl:call-template>
								</tr>
							</xsl:for-each>
						</table>
						<xsl:if test="not (position()=last())">
	               <br/>	
	          </xsl:if>
					</xsl:for-each><!-- end of for-each	ElementList/Element"> -->
					</xsl:if>
				</xsl:if><!-- end of ElmDegenerationList/ElmDegeneration>0 -->			
	</xsl:template><!-- end of LoadCombinations -->
	

	<!-- *********************************************************************** -->
	<!-- *********************** Utils for common use ************************** -->
	<!-- SimpleChild Template: Shows the pair name-value -->
	<xsl:template name="SimpleChild">
		<b><xsl:value-of select="name()"/><xsl:text>:  </xsl:text> </b>
		<xsl:value-of select="." />
	</xsl:template>
	
	<!-- SimpleChildTd Template: Shows the pair name-value -->
	<xsl:template name="SimpleChildTd">
		<td><xsl:value-of select="name()"/>  </td>
		<td><xsl:value-of select="." /></td>
	</xsl:template>
	
	<!-- StrSplitTd Template: Split a string by space into <td></td> -->
	<xsl:template name="StrSplitTd">
		<xsl:param name="str" />
		<xsl:variable name="first">
      <xsl:if test="$str!=' '">
        <xsl:value-of select="substring-before($str, ' ')"/>
      </xsl:if>
    </xsl:variable>
		<td><xsl:value-of select="$first" /></td>
		<xsl:variable name="rest" select="substring-after($str, ' ')"/>
    <xsl:if test="contains($rest, ' ')">
    	<xsl:call-template name="StrSplitTd">
						<xsl:with-param name="str">
								<xsl:value-of select="$rest" />
							</xsl:with-param>
					</xsl:call-template>      
    </xsl:if>
	</xsl:template>
	
	<!-- StrSplitTdTitles Template: Split a string(last letter) by space into <td></td> -->
	<xsl:template name="StrSplitTdTitles">
		<xsl:param name="str" />
		<xsl:variable name="first">
      <xsl:if test="$str!=' '">
        <xsl:value-of select="substring(substring-before($str, ' '),string-length(substring-before($str, ' ')),1)"/>
      </xsl:if>
    </xsl:variable>
		<td><b><xsl:value-of select="$first" /></b></td>
		<xsl:variable name="rest" select="substring-after($str, ' ')"/>
    <xsl:if test="contains($rest, ' ')">
    	<xsl:call-template name="StrSplitTdTitles">
						<xsl:with-param name="str">
								<xsl:value-of select="$rest" />
							</xsl:with-param>
					</xsl:call-template>      
    </xsl:if>
	</xsl:template>
	
	<!-- Creates an invisible table -->
	<xsl:template name="tableInvisible">
	<xsl:param name="txt" />
	 <div id="tableInvisible">
	 	<table border="0">
	 		<tr>
		 			<xsl:call-template name="StrSplitTd">
		 				<xsl:with-param name="str">
		 					<xsl:value-of select="concat($txt,' ')" />
		 				</xsl:with-param>
		 			</xsl:call-template>
	 		</tr>
	 	</table>
	 </div>
	</xsl:template>
	

</xsl:stylesheet>