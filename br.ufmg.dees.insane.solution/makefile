all:
	javac	-h	.	src/main/java/br/ufmg/dees/insane/solution/step/PetscJNI.java
	cp -f br_ufmg_dees_insane_solution_step_PetscJNI.h jni
	cp -f jni/insanepetsc.c .
	$(PETSC_DIR)/arch-linux-c-debug/bin/mpicc -I$(JAVA_HOME)/include	-I$(JAVA_HOME)/include/linux	\
	-Wall	-Wwrite-strings	-Wno-strict-aliasing	-Wno-unknown-pragmas	-fstack-protector	\
	-fvisibility=hidden	-g3	-fPIC	-Wall	-Wwrite-strings	-Wno-strict-aliasing	\
	-Wno-unknown-pragmas	-fstack-protector	-fvisibility=hidden	-g3	\
	-I$(PETSC_DIR)/include	-I$(PETSC_DIR)/arch-linux-c-debug/include	\
	-shared	-o	libinsanepetsc.so	insanepetsc.c	\
	-Wl,-rpath,$(PETSC_DIR)/arch-linux-c-debug/lib	\
	-L$(PETSC_DIR)/arch-linux-c-debug/lib	\
	-Wl,-rpath,/lib/x86_64-linux-gnu/openblas-pthread	-L/lib/x86_64-linux-gnu/openblas-pthread	\
	-Wl,-rpath,$(PETSC_DIR)/arch-linux-c-debug/lib	-L$(PETSC_DIR)/arch-linux-c-debug/lib	\
	-Wl,-rpath,/usr/lib/gcc/x86_64-linux-gnu/11	-L/usr/lib/gcc/x86_64-linux-gnu/11	-lpetsc	-lopenblas	\
	-lm	-lstdc++	-ldl	-lmpifort	-lmpi	-lgfortran	-lm	-lgfortran	\
	-lm	-lgcc_s	-lquadmath	-lstdc++	-ldl
	cp -f libinsanepetsc.so jni
	cp -f libinsanepetsc.so /home/matheus/.insane/jni
	rm br_ufmg_dees_insane_solution_step_PetscJNI.h
	rm libinsanepetsc.so
	rm insanepetsc.c
	
	
	