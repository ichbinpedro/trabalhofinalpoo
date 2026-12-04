package com.classes.DTO;

public enum EnumNotas {

	C(0), CS(1), D(2), DS(3), E(4), F(5),
	FS(6), G(7), GS(8), A(9), AS(10), B(11);

	private final int semitom;

	EnumNotas(int semitom) {
		this.semitom = semitom;
	}

	public int getSemitom() {
		return semitom;
	}

	public static EnumNotas deSemitom(int semitom) {
		return values()[semitom];
	}
}
