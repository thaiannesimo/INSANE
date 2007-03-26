<?xml version="1.0" encoding="ISO-8859-1" standalone="no"?>
<!DOCTYPE helpset 
  PUBLIC "-//Sun Microsystems Inc.//DTD JavaHelp HelpSet Version 1.0//EN" 
         "http://java.sun.com/products/javahelp/helpset_1_0.dtd">
<helpset version="1.0">
  <!-- O title será exibido na barra de título -->
  <title>Java Magazine</title>
  <!-- 
   O <homeID> define o nome do tópico default que será exibido. 
   O <mapref>, define o nome do arquivo de mapeamento.
   -->
  <maps>
    <homeID>indice</homeID>
    <mapref location="map.xml"/>
  </maps>
  <!-- 
   Cada elemento <view> corresponde a uma tab no painel de navegação.
   <name>  Nome da view 
   <label> Texto ou ToolTip do botão
   <type>  Por padrão, pode ser:
           javax.help.TOCView
           javax.help.IndexView
           javax.help.SearchView
           javax.help.GlossaryView
           javax.help.FavoritiesView
   <data>  Aponta para o arquivo de dados correspondente
   <image> Atributo opcional que, se fornecido, substitui o ícone default para a tab.
   -->
  <view>
    <name>viewConteudo</name>
    <label>Contéudo</label>
    <type>javax.help.TOCView</type>
    <data>toc.xml</data>
  </view>
  <view>
    <name>viewIndice</name>
    <label>Índice</label>
    <type>javax.help.IndexView</type>
    <data>index.xml</data>
  </view>
  <view>
    <name>viewPesquisar</name>
    <label>Pesquisar</label>
    <type>javax.help.SearchView</type>
    <data engine="com.sun.java.help.search.DefaultSearchEngine">JavaHelpSearch</data>
    <image>ico_procurar</image>
  </view>
  <presentation default="true" displayviewimages="true">
    <name>ajudaPrincipal</name>
    <size width="640" height="480" />
    <location x="100" y="100" />
    <title>Java Magazine - JavaHelp na Prática</title>
    <image>ico_ajuda</image>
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
 
