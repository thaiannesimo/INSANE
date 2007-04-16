<?xml version="1.0" encoding="ISO-8859-1" standalone="no"?>
<!DOCTYPE helpset 
  PUBLIC "-//Sun Microsystems Inc.//DTD JavaHelp HelpSet Version 1.0//EN" 
         "http://java.sun.com/products/javahelp/helpset_2_0.dtd">
<helpset version="2.0" xml:lang="pt">
  <!-- Title will be shown in title bar -->
  <title>Ajuda INSANE</title>
  <!-- 
   <homeID> defines the name for default topic to be shown. 
   <mapref> defines the map file.
   -->
  <maps>
    <homeID>index</homeID>
    <mapref location="pt/map.jhm"/>
  </maps>
  <!-- 
   Each <view> element corresponds to one tab in navigation pane.
   <name>  view name
   <label> Button text or tooltip
   <type>  By default, it can be:
           javax.help.TOCView
           javax.help.IndexView
           javax.help.SearchView
           javax.help.GlossaryView
           javax.help.FavoritiesView
   <data>  Points to the corresponding data file
   <image> Optional attribute that, if used, substitutes the default icon to the tab.
   -->
  <view>
    <name>viewContents</name>
    <label>Contéudo</label>
    <type>javax.help.TOCView</type>
    <data>pt/toc.xml</data>
  </view>
  <view>
    <name>viewIndex</name>
    <label>Índice</label>
    <type>javax.help.IndexView</type>
    <data>pt/index.xml</data>
  </view>
  <view>
    <name>viewSearch</name>
    <label>Pesquisar</label>
    <type>javax.help.SearchView</type>
    <data engine="com.sun.java.help.search.DefaultSearchEngine">JavaHelpSearch</data>
    <image>ico_search</image>
  </view>
  <presentation default="true" displayviewimages="true">
    <name>mainHelp</name>
    <size width="800" height="600" />
	<location x="0" y="0" />
    <title>Ajuda INSANE</title>
    <image>ico_help</image>
    <toolbar>
      <helpaction>javax.help.BackAction</helpaction>
      <helpaction>javax.help.ForwardAction</helpaction>
      <helpaction>javax.help.SeparatorAction</helpaction>
      <helpaction>javax.help.HomeAction</helpaction>
      <helpaction>javax.help.ReloadAction</helpaction>
      <helpaction>javax.help.SeparatorAction</helpaction>
      <helpaction>javax.help.PrintAction</helpaction>
      <helpaction>javax.help.PrintSetupAction</helpaction>
    </toolbar>
  </presentation>
</helpset>