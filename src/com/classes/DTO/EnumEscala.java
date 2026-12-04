package com.classes.DTO;

public enum EnumEscala {

	CB(-7),
	GB(-6),
	DB(-5),
	AB(-4),
	EB(-3),
	BB(-2),
	F(-1),
	C(0),
	G(1),
	D(2),
	A(3),
	E(4),
	B(5),
	FS(6),
	CS(7);

	private final int acidentes;

	EnumEscala(int acidentes) {
		this.acidentes = acidentes;
	}

	public int getAcidentes() {
		return acidentes;
	}

	public static EnumEscala deAcidentes(int acidentes) {
		return values()[acidentes + 7];
	}
}
