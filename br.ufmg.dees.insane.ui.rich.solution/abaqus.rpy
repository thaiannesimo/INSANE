# -*- coding: mbcs -*-
#
# Abaqus/CAE Release 6.14-1 replay file
# Internal Version: 2014_06_04-19.11.02 134264
# Run by tulio on Tue Dec 03 17:48:02 2024
#

# from driverUtils import executeOnCaeGraphicsStartup
# executeOnCaeGraphicsStartup()
#: Executing "onCaeGraphicsStartup()" in the site directory ...
from abaqus import *
from abaqusConstants import *
session.Viewport(name='Viewport: 1', origin=(1.25915, 1.26302), width=185.347, 
    height=125.292)
session.viewports['Viewport: 1'].makeCurrent()
from driverUtils import executeOnCaeStartup
executeOnCaeStartup()
execfile(
    'C:/Users/tulio/Desktop/Mestrado/Modelos-GLI/Portico-2-mesos/Pasta-processamento/2024-12-03 17h42m34s - MONOLITHIC - 1E-05 - DYNAMIC - 1.000/temp/Abaqus_getDisplacements.py', 
    __main__.__dict__)
#: Model: C:/Users/tulio/Desktop/Mestrado/Modelos-GLI/Portico-2-mesos/Pasta-processamento/2024-12-03 17h42m34s - MONOLITHIC - 1E-05 - DYNAMIC - 1.000/temp/global.odb
#: Number of Assemblies:         1
#: Number of Assembly instances: 0
#: Number of Part instances:     1
#: Number of Meshes:             1
#: Number of Element Sets:       1
#: Number of Node Sets:          4
#: Number of Steps:              1
print 'RT script done'
#: RT script done
